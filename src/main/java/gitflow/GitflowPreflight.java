package gitflow;

import com.intellij.dvcs.repo.Repository;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vcs.changes.Change;
import com.intellij.openapi.vcs.changes.ChangeListManager;
import git4idea.repo.GitRepository;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

/**
 * Cheap checks that run before a {@code git flow} command is executed.
 *
 * <p>The CLI fails in the middle of an operation when the working tree is dirty, when a merge
 * is still in progress or when HEAD is detached. For {@code finish} that leaves the repository
 * in a half-merged state, so the plugin refuses to start such an operation and explains what
 * to fix instead of letting the CLI fail halfway through.</p>
 */
public final class GitflowPreflight {

    public enum Operation {
        INIT,
        START,
        FINISH,
        PUBLISH,
        TRACK
    }

    public static final class Problem {
        private final String title;
        private final String message;

        Problem(@NotNull String title, @NotNull String message) {
            this.title = title;
            this.message = message;
        }

        @NotNull
        public String getTitle() {
            return title;
        }

        @NotNull
        public String getMessage() {
            return message;
        }

        @NotNull
        @Override
        public String toString() {
            return title + ": " + message;
        }
    }

    private GitflowPreflight() {
    }

    /**
     * Returns the first blocking problem for the given repository and operation,
     * or {@code null} when the operation can proceed.
     */
    @Nullable
    public static Problem check(@NotNull GitRepository repository, @NotNull Operation operation) {
        if (operation == Operation.INIT) {
            return null;
        }

        String repositoryName = repository.getRoot().getName();
        Repository.State state = repository.getState();

        switch (state) {
            case MERGING:
                return new Problem("Merge in progress",
                        "Finish or abort the merge in '" + repositoryName + "' before running a git-flow operation.");
            case REBASING:
                return new Problem("Rebase in progress",
                        "Finish or abort the rebase in '" + repositoryName + "' before running a git-flow operation.");
            case REVERTING:
                return new Problem("Revert in progress",
                        "Finish or abort the revert in '" + repositoryName + "' before running a git-flow operation.");
            case GRAFTING:
                return new Problem("Operation in progress",
                        "Another Git operation is in progress in '" + repositoryName + "'. Finish it first.");
            default:
                break;
        }

        if (state == Repository.State.DETACHED || !repository.isOnBranch()) {
            return new Problem("Detached HEAD",
                    "The repository '" + repositoryName + "' is not on a branch. Check out a branch before running git-flow.");
        }

        if ((operation == Operation.PUBLISH || operation == Operation.TRACK)
                && repository.getRemotes().isEmpty()) {
            return new Problem("No remote repository",
                    "The repository '" + repositoryName + "' has no remotes configured. Add one with 'git remote add origin <url>'.");
        }

        if (operation == Operation.FINISH && hasUncommittedChanges(repository)) {
            return new Problem("Uncommitted changes",
                    "Commit or stash your changes in '" + repositoryName + "' before finishing a branch: "
                            + "git-flow merges, tags and deletes branches, so the working tree must be clean.");
        }

        return null;
    }

    private static boolean hasUncommittedChanges(@NotNull GitRepository repository) {
        Project project = repository.getProject();
        Collection<Change> changes = ChangeListManager.getInstance(project).getChangesIn(repository.getRoot());
        return !changes.isEmpty();
    }
}
