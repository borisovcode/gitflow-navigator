package gitflow;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vcs.VcsException;
import com.intellij.openapi.vfs.VirtualFile;
import git4idea.config.GitConfigUtil;
import git4idea.repo.GitRepository;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

/**
 * Reads the git-flow configuration of one repository. This must only run on a
 * background thread: it starts a {@code git config} process and never takes a
 * read/write action itself.
 */
final class GitflowConfigLoader {

    private static final Logger LOG = Logger.getInstance(GitflowConfigLoader.class);

    private GitflowConfigLoader() {
    }

    @NotNull
    static GitflowConfigSnapshot load(@NotNull Project project, @NotNull GitRepository repository) {
        if (ApplicationManager.getApplication().isDispatchThread()) {
            throw new AssertionError("Gitflow configuration must not be loaded on the EDT");
        }

        VirtualFile root = repository.getRoot();
        if (root == null || !root.isValid()) {
            return GitflowConfigSnapshot.EMPTY;
        }

        try {
            // One process per repository instead of one per gitflow key.
            Map<String, List<String>> raw =
                    GitConfigUtil.getValues(project, root, "^gitflow\\.");
            return GitflowConfigSnapshot.fromGitConfigMap(raw);
        } catch (VcsException e) {
            // `git config --get-regexp` exits with status 1 when nothing matches.
            // That is the normal "git-flow is not initialised" case, not an error
            // worth notifying the user about.
            String message = e.getMessage();
            if (message == null || message.isEmpty()) {
                LOG.debug("No gitflow configuration in " + repository.getPresentableUrl());
            } else {
                LOG.warn("Could not read gitflow configuration in "
                        + repository.getPresentableUrl() + ": " + message);
            }
            return GitflowConfigSnapshot.EMPTY;
        }
    }
}
