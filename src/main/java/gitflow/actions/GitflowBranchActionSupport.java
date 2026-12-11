package gitflow.actions;

import git4idea.GitRemoteBranch;
import git4idea.commands.Git;
import git4idea.commands.GitCommand;
import git4idea.commands.GitCommandResult;
import git4idea.commands.GitLineHandler;
import git4idea.repo.GitBranchTrackInfo;
import git4idea.repo.GitRemote;
import git4idea.repo.GitRepository;
import gitflow.GitflowBranchUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Shared helpers for the branch quick-action menu.
 */
final class GitflowBranchActionSupport {

    private GitflowBranchActionSupport() {
    }

    @Nullable
    static String prefix(@NotNull GitflowBranchUtil branchUtil, @NotNull AbstractBranchAction.BranchType type) {
        switch (type) {
            case Feature:
                return branchUtil.getPrefixFeature();
            case Release:
                return branchUtil.getPrefixRelease();
            case Hotfix:
                return branchUtil.getPrefixHotfix();
            case Bugfix:
                return branchUtil.getPrefixBugfix();
            default:
                return null;
        }
    }

    @Nullable
    static String shortName(@Nullable String branchName, @Nullable String prefix) {
        if (branchName == null || prefix == null || !branchName.startsWith(prefix)) {
            return null;
        }
        String name = branchName.substring(prefix.length());
        return name.isEmpty() ? null : name;
    }

    @Nullable
    static GitRemoteBranch findRemoteBranch(@NotNull GitRepository repository, @NotNull String branchName) {
        GitBranchTrackInfo trackInfo = repository.getBranchTrackInfo(branchName);
        if (trackInfo != null && trackInfo.getRemoteBranch() != null) {
            return trackInfo.getRemoteBranch();
        }
        for (GitRemoteBranch remoteBranch : repository.getBranches().getRemoteBranches()) {
            String name = remoteBranch.getName();
            if (name.equals(branchName) || name.endsWith("/" + branchName)) {
                return remoteBranch;
            }
        }
        return null;
    }

    @NotNull
    static String remoteBranchShortName(@NotNull GitRemoteBranch remoteBranch) {
        String name = remoteBranch.getName();
        String remote = remoteBranch.getRemote().getName();
        return name.startsWith(remote + "/") ? name.substring(remote.length() + 1) : name;
    }

    @NotNull
    static GitCommandResult pushBranch(@NotNull GitRepository repository,
                                       @NotNull GitRemote remote,
                                       @NotNull String localBranch,
                                       @NotNull String remoteBranch) {
        GitLineHandler handler = new GitLineHandler(repository.getProject(), repository.getRoot(), GitCommand.PUSH);
        handler.setSilent(false);
        handler.addParameters(remote.getName(), localBranch + ":" + remoteBranch);
        return Git.getInstance().runCommand(handler);
    }

    @NotNull
    static GitCommandResult deleteRemoteBranch(@NotNull GitRepository repository,
                                               @NotNull GitRemote remote,
                                               @NotNull String remoteBranch) {
        GitLineHandler handler = new GitLineHandler(repository.getProject(), repository.getRoot(), GitCommand.PUSH);
        handler.setSilent(false);
        handler.addParameters(remote.getName(), "--delete", remoteBranch);
        return Git.getInstance().runCommand(handler);
    }
}
