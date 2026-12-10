package gitflow;

import git4idea.repo.GitRepository;
import org.jetbrains.annotations.Nullable;

/**
 * Creates {@link GitflowBranchUtil} instances on demand.
 *
 * <p>The old implementation cached them in a static map and recreated them from
 * a background update loop. The objects now only copy in-memory data from the
 * repository and the {@link GitflowProjectService} snapshot, so creating one is
 * cheap and cannot leak stale data between projects.</p>
 */
public final class GitflowBranchUtilManager {

    private GitflowBranchUtilManager() {
    }

    /**
     * @return a non-null util; for a {@code null} repository it is an empty util
     *         whose {@link GitflowBranchUtil#hasGitflow()} returns {@code false}.
     */
    public static GitflowBranchUtil getBranchUtil(@Nullable GitRepository repo) {
        if (repo == null) {
            return GitflowBranchUtil.empty();
        }
        return new GitflowBranchUtil(repo.getProject(), repo);
    }
}
