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
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Loads branch metadata (date, upstream, ahead/behind and merged state) with
 * background git commands.
 */
final class GitflowBranchInfoLoader {

    private static final Logger LOG = Logger.getInstance(GitflowBranchInfoLoader.class);

    private GitflowBranchInfoLoader() {
    }

    @NotNull
    static Map<String, GitflowBranchInfo> load(@NotNull Project project,
                                               @NotNull GitRepository repository,
                                               @Nullable String develop,
                                               @Nullable String master) {
        if (ApplicationManager.getApplication().isDispatchThread()) {
            throw new AssertionError("Branch metadata must not be loaded on the EDT");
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
                    "--format=%(refname:short)\t%(committerdate:unix)\t%(upstream:short)\t%(upstream:track)",
                    "refs/heads");

            GitCommandResult result = Git.getInstance().runCommand(handler);
            if (!result.success()) {
                LOG.debug("Could not read branch metadata in " + repository.getPresentableUrl()
                        + ": " + result.getErrorOutputAsJoinedString());
                return Collections.emptyMap();
            }

            Map<String, GitflowBranchInfo> infos = GitflowBranchInfos.parseForEachRef(result.getOutput());
            if (infos.isEmpty()) {
                return infos;
            }
            Set<String> mergedIntoDevelop = loadMerged(project, root, develop);
            Set<String> mergedIntoMaster = loadMerged(project, root, master);
            return GitflowBranchInfos.applyMerged(infos, mergedIntoDevelop, mergedIntoMaster);
        } catch (Exception e) {
            LOG.warn("Could not read branch metadata in " + repository.getPresentableUrl(), e);
            return Collections.emptyMap();
        }
    }

    @NotNull
    private static Set<String> loadMerged(@NotNull Project project,
                                          @NotNull VirtualFile root,
                                          @Nullable String baseBranch) {
        if (baseBranch == null || baseBranch.isEmpty()) {
            return Collections.emptySet();
        }
        try {
            GitLineHandler handler = new GitLineHandler(project, root, GitCommand.FOR_EACH_REF);
            handler.setSilent(true);
            handler.addParameters(
                    "--merged=" + baseBranch,
                    "--format=%(refname:short)",
                    "refs/heads");
            GitCommandResult result = Git.getInstance().runCommand(handler);
            if (!result.success()) {
                LOG.debug("Could not read merged branches for '" + baseBranch + "': "
                        + result.getErrorOutputAsJoinedString());
                return Collections.emptySet();
            }
            return GitflowBranchInfos.parseRefNames(result.getOutput());
        } catch (Exception e) {
            LOG.warn("Could not read merged branches for '" + baseBranch + "'", e);
            return Collections.emptySet();
        }
    }
}
