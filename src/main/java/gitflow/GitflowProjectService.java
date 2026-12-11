package gitflow;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.openapi.vfs.newvfs.BulkFileListener;
import com.intellij.openapi.vfs.newvfs.events.VFileEvent;
import com.intellij.util.Alarm;
import git4idea.GitUtil;
import git4idea.repo.GitRepository;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Project-level cache of the git-flow configuration.
 *
 * <p>The service loads one immutable snapshot per repository on a pooled
 * thread, debounces changes, drops stale results and publishes a notification
 * on the EDT. Nobody blocks the EDT while a git process is running.</p>
 */
public class GitflowProjectService implements Disposable {

    private static final Logger LOG = Logger.getInstance(GitflowProjectService.class);
    private static final long DEBOUNCE_MILLIS = 400L;

    private final Project project;
    private final Alarm alarm;

    private final Object lock = new Object();
    private final Map<String, GitflowConfigSnapshot> snapshots = new HashMap<>();
    private final Map<String, Map<String, GitflowBranchInfo>> branchInfos = new HashMap<>();
    private final Map<String, Long> generations = new HashMap<>();
    private final Set<String> pendingRepositories = new LinkedHashSet<>();
    private boolean allRepositoriesPending = true;

    public GitflowProjectService(@NotNull Project project) {
        this.project = project;
        this.alarm = new Alarm(Alarm.ThreadToUse.POOLED_THREAD, this);

        project.getMessageBus().connect(this)
                .subscribe(GitRepository.GIT_REPO_CHANGE, this::requestRefresh);
        project.getMessageBus().connect(this)
                .subscribe(VirtualFileManager.VFS_CHANGES, new BulkFileListener() {
                    @Override
                    public void after(@NotNull List<? extends VFileEvent> events) {
                        for (VFileEvent event : events) {
                            if (isRepositoryConfigFile(event)) {
                                refreshAll();
                                return;
                            }
                        }
                    }
                });

        refreshAll();
    }

    @Nullable
    public static GitflowProjectService getInstance(@NotNull Project project) {
        return project.getService(GitflowProjectService.class);
    }

    /**
     * Returns the last loaded snapshot, or {@code null} while the first load is
     * still in progress. Never performs I/O.
     */
    @Nullable
    public GitflowConfigSnapshot getSnapshot(@Nullable GitRepository repository) {
        if (repository == null) {
            return null;
        }
        synchronized (lock) {
            return snapshots.get(repository.getPresentableUrl());
        }
    }

    /**
     * Returns metadata for every local branch, or {@code null} while the first
     * load is still in progress. Never performs I/O.
     */
    @Nullable
    public Map<String, GitflowBranchInfo> getBranchInfos(@Nullable GitRepository repository) {
        if (repository == null) {
            return null;
        }
        synchronized (lock) {
            return branchInfos.get(repository.getPresentableUrl());
        }
    }

    /**
     * Schedules a reload of all repositories. Non-blocking and debounced.
     */
    public void refreshAll() {
        synchronized (lock) {
            allRepositoriesPending = true;
        }
        scheduleRefresh();
    }

    /**
     * Schedules a reload of a single repository. Non-blocking and debounced.
     */
    public void requestRefresh(@NotNull GitRepository repository) {
        String url = repository.getPresentableUrl();
        synchronized (lock) {
            pendingRepositories.add(url);
            generations.merge(url, 1L, Long::sum);
        }
        scheduleRefresh();
    }

    private void scheduleRefresh() {
        if (project.isDisposed() || alarm.isDisposed()) {
            return;
        }
        alarm.cancelAllRequests();
        alarm.addRequest(this::loadPendingSnapshots, DEBOUNCE_MILLIS);
    }

    private void loadPendingSnapshots() {
        if (project.isDisposed()) {
            return;
        }

        List<GitRepository> repositories = GitUtil.getRepositoryManager(project).getRepositories();
        Map<String, Long> requested = new HashMap<>();

        synchronized (lock) {
            if (allRepositoriesPending) {
                allRepositoriesPending = false;
                for (GitRepository repository : repositories) {
                    String url = repository.getPresentableUrl();
                    pendingRepositories.add(url);
                    generations.merge(url, 1L, Long::sum);
                }
            }
            for (String url : pendingRepositories) {
                requested.put(url, generations.getOrDefault(url, 0L));
            }
            pendingRepositories.clear();
        }

        boolean changed = false;
        for (GitRepository repository : repositories) {
            if (project.isDisposed()) {
                return;
            }
            String url = repository.getPresentableUrl();
            Long generation = requested.get(url);
            if (generation == null) {
                continue;
            }

            GitflowConfigSnapshot snapshot;
            try {
                snapshot = GitflowConfigLoader.load(project, repository);
            } catch (Exception e) {
                LOG.warn("Could not load gitflow configuration for " + url, e);
                snapshot = GitflowConfigSnapshot.EMPTY;
            }

            Map<String, GitflowBranchInfo> infos;
            if (snapshot.hasGitflow()) {
                try {
                    infos = GitflowBranchInfoLoader.load(project, repository,
                            snapshot.getDevelopBranch(), snapshot.getMasterBranch());
                } catch (Exception e) {
                    LOG.warn("Could not load branch metadata for " + url, e);
                    infos = Collections.emptyMap();
                }
            } else {
                infos = Collections.emptyMap();
            }

            synchronized (lock) {
                if (Objects.equals(generations.getOrDefault(url, 0L), generation)) {
                    snapshots.put(url, snapshot);
                    branchInfos.put(url, infos);
                    changed = true;
                }
            }
        }

        if (changed) {
            notifyListeners();
        }
    }

    private void notifyListeners() {
        ApplicationManager.getApplication().invokeLater(() -> {
            if (project.isDisposed()) {
                return;
            }
            project.getMessageBus()
                    .syncPublisher(GitflowConfigListener.GITFLOW_CONFIG_CHANGED)
                    .gitflowConfigChanged();
        }, project.getDisposed());
    }

    private boolean isRepositoryConfigFile(@NotNull VFileEvent event) {
        String path = normalize(event.getPath());
        if (!path.endsWith("/config")) {
            return false;
        }
        for (GitRepository repository : GitUtil.getRepositoryManager(project).getRepositories()) {
            File configFile = repository.getRepositoryFiles().getConfigFile();
            if (configFile != null && normalize(configFile.getPath()).equals(path)) {
                return true;
            }
        }
        return false;
    }

    @NotNull
    private static String normalize(@NotNull String path) {
        return path.replace('\\', '/');
    }

    @Override
    public void dispose() {
        alarm.cancelAllRequests();
        alarm.dispose();
    }
}
