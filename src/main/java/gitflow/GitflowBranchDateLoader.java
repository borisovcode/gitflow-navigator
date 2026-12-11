package gitflow;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import git4idea.commands.Git;
import git4idea.commands.GitCommand;
import git4idea.commands.GitCommandResult;
import git4idea.commands.GitLineHandler;
import git4idea.repo.GitRepository;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.Map;

/**
 * Reads the last commit timestamp of every local branch in one repository.
 *
 * <p>Must only run on a background thread: it starts a {@code git for-each-ref}
 * process. The caller (the project service) caches the result and the UI renders
 * it without any git access.</p>
 */
final class GitflowBranchDateLoader {

    private static final Logger LOG = Logger.getInstance(GitflowBranchDateLoader.class);

    private GitflowBranchDateLoader() {
    }

    @NotNull
    static Map<String, Long> load(@NotNull Project project, @NotNull GitRepository repository) {
        if (ApplicationManager.getApplication().isDispatchThread()) {
            throw new AssertionError("Branch dates must not be loaded on the EDT");
        }

        VirtualFile root = repository.getRoot();
        if (root == null || !root.isValid()) {
            return Collections.emptyMap();
        }

        try {
            GitLineHandler handler = new GitLineHandler(project, root, GitCommand.FOR_EACH_REF);
            handler.setSilent(true);
            handler.addParameters(
                    "--sort=-committerdate",
                    "--format=%(refname:short)\t%(committerdate:unix)",
                    "refs/heads");

            GitCommandResult result = Git.getInstance().runCommand(handler);
            if (!result.success()) {
                LOG.debug("Could not read branch dates in " + repository.getPresentableUrl()
                        + ": " + result.getErrorOutputAsJoinedString());
                return Collections.emptyMap();
            }
            return GitflowBranchDates.parseForEachRef(result.getOutput());
        } catch (Exception e) {
            LOG.warn("Could not read branch dates in " + repository.getPresentableUrl(), e);
            return Collections.emptyMap();
        }
    }
}
