package gitflow;

import com.intellij.openapi.project.Project;
import git4idea.repo.GitRepository;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Read-only facade over the last {@link GitflowConfigSnapshot} loaded by
 * {@link GitflowProjectService}.
 *
 * <p>This class never starts git processes and never blocks: the snapshot is
 * loaded on a background thread. If it is not available yet, the caller gets an
 * empty snapshot and a refresh is scheduled in the background.</p>
 *
 * @author Opher Vishnia / opherv.com / opherv@gmail.com
 */
public class GitflowConfigUtil {

    public static final String BRANCH_MASTER = "gitflow.branch.master";
    public static final String BRANCH_DEVELOP = "gitflow.branch.develop";
    public static final String PREFIX_FEATURE = "gitflow.prefix.feature";
    public static final String PREFIX_RELEASE = "gitflow.prefix.release";
    public static final String PREFIX_HOTFIX = "gitflow.prefix.hotfix";
    public static final String PREFIX_BUGFIX = "gitflow.prefix.bugfix";
    public static final String PREFIX_SUPPORT = "gitflow.prefix.support";
    public static final String PREFIX_VERSIONTAG = "gitflow.prefix.versiontag";

    private final Project project;
    private final GitRepository repo;

    public static GitflowConfigUtil getInstance(@NotNull Project project, @NotNull GitRepository repo) {
        return new GitflowConfigUtil(project, repo);
    }

    GitflowConfigUtil(Project project, GitRepository repo) {
        this.project = project;
        this.repo = repo;
    }

    /**
     * Returns the current snapshot or an empty one. The method is cheap and safe
     * to call on the EDT.
     */
    @NotNull
    public GitflowConfigSnapshot getSnapshot() {
        GitflowProjectService service = GitflowProjectService.getInstance(project);
        if (service != null) {
            GitflowConfigSnapshot snapshot = service.getSnapshot(repo);
            if (snapshot != null) {
                return snapshot;
            }
            service.requestRefresh(repo);
        }
        return GitflowConfigSnapshot.EMPTY;
    }

    @Nullable
    public String getMasterBranch() {
        return getSnapshot().getMasterBranch();
    }

    @Nullable
    public String getDevelopBranch() {
        return getSnapshot().getDevelopBranch();
    }

    @Nullable
    public String getFeaturePrefix() {
        return getSnapshot().getFeaturePrefix();
    }

    @Nullable
    public String getReleasePrefix() {
        return getSnapshot().getReleasePrefix();
    }

    @Nullable
    public String getHotfixPrefix() {
        return getSnapshot().getHotfixPrefix();
    }

    @Nullable
    public String getBugfixPrefix() {
        return getSnapshot().getBugfixPrefix();
    }

    @Nullable
    public String getSupportPrefix() {
        return getSnapshot().getSupportPrefix();
    }

    @Nullable
    public String getVersiontagPrefix() {
        return getSnapshot().getVersiontagPrefix();
    }

    public String getFeatureNameFromBranch(String branchName) {
        return nameFromBranch(branchName, getFeaturePrefix());
    }

    public String getReleaseNameFromBranch(String branchName) {
        return nameFromBranch(branchName, getReleasePrefix());
    }

    public String getHotfixNameFromBranch(String branchName) {
        return nameFromBranch(branchName, getHotfixPrefix());
    }

    public String getBugfixNameFromBranch(String branchName) {
        return nameFromBranch(branchName, getBugfixPrefix());
    }

    public String getRemoteNameFromBranch(String branchName) {
        return branchName.substring(0, branchName.indexOf("/"));
    }

    public String getBaseBranch(String branchName) {
        return getSnapshot().getBaseBranch(branchName);
    }

    private static String nameFromBranch(String branchName, @Nullable String prefix) {
        if (branchName == null) {
            return "";
        }
        if (prefix == null || prefix.isEmpty()) {
            int slash = branchName.indexOf('/');
            return slash >= 0 ? branchName.substring(slash + 1) : branchName;
        }
        int index = branchName.indexOf(prefix);
        if (index < 0) {
            return branchName;
        }
        return branchName.substring(index + prefix.length());
    }
}
