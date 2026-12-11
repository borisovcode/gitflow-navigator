package gitflow.actions;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import git4idea.GitRemoteBranch;
import git4idea.commands.Git;
import git4idea.commands.GitCommandResult;
import git4idea.repo.GitRemote;
import git4idea.repo.GitRepository;
import git4idea.validators.GitNewBranchNameValidator;
import gitflow.GitflowBranchUtil;
import gitflow.GitflowBranchUtilManager;
import gitflow.GitflowErrorParser;
import gitflow.ui.NotifyUtil;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;

/**
 * Renames the selected branch locally and, optionally, on the remote.
 */
public class RenameBranchAction extends DumbAwareAction {

    private final Project project;
    private final GitRepository repository;
    private final String branchName;
    private final AbstractBranchAction.BranchType type;
    private final Git git = Git.getInstance();

    RenameBranchAction(@NotNull GitRepository repository,
                       @NotNull String branchName,
                       @NotNull AbstractBranchAction.BranchType type) {
        super("Rename...", "Rename '" + branchName + "'", null);
        this.repository = repository;
        this.project = repository.getProject();
        this.branchName = branchName;
        this.type = type;
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        e.getPresentation().setEnabledAndVisible(true);
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        GitflowBranchUtil branchUtil = GitflowBranchUtilManager.getBranchUtil(repository);
        String prefix = GitflowBranchActionSupport.prefix(branchUtil, type);
        String currentShortName = GitflowBranchActionSupport.shortName(branchName, prefix);
        if (prefix == null || currentShortName == null) {
            Messages.showErrorDialog(project, "Cannot determine the branch name from '" + branchName + "'.",
                    "Rename " + type.name());
            return;
        }

        String newShortName = Messages.showInputDialog(
                project,
                "New name for '" + branchName + "':",
                "Rename " + type.name(),
                Messages.getQuestionIcon(),
                currentShortName,
                GitNewBranchNameValidator.newInstance(Collections.singletonList(repository)));
        if (newShortName == null) {
            return;
        }
        newShortName = newShortName.trim();
        if (newShortName.isEmpty() || newShortName.equals(currentShortName)) {
            return;
        }

        final String newBranchName = prefix + newShortName;
        final GitRemoteBranch remoteBranch = GitflowBranchActionSupport.findRemoteBranch(repository, branchName);
        final boolean renameRemote;
        if (remoteBranch != null) {
            int answer = Messages.showYesNoCancelDialog(
                    project,
                    "Rename the remote branch '" + remoteBranch.getName() + "' too?\n\n"
                            + "Yes — push the new branch and delete the old one on " + remoteBranch.getRemote().getName() + ".\n"
                            + "No — rename only the local branch.\n"
                            + "Cancel — keep the current name.",
                    "Rename Branch",
                    "Rename on origin",
                    "Local only",
                    "Cancel",
                    Messages.getQuestionIcon());
            if (answer == Messages.CANCEL) {
                return;
            }
            renameRemote = answer == Messages.YES;
        } else {
            renameRemote = false;
        }

        new Task.Backgroundable(project, "Renaming " + branchName + " to " + newBranchName, false) {
            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                GitCommandResult localResult = git.renameBranch(repository, branchName, newBranchName,
                        new GitflowErrorsListener(project));
                if (!localResult.success()) {
                    NotifyUtil.notifyError(project, "Error", GitflowErrorParser.describe(localResult));
                    repository.update();
                    return;
                }

                boolean remoteOk = true;
                if (renameRemote && remoteBranch != null) {
                    remoteOk = renameOnRemote(remoteBranch, newBranchName);
                }

                if (remoteOk) {
                    String message = renameRemote && remoteBranch != null
                            ? "Renamed '" + branchName + "' to '" + newBranchName + "' locally and on origin"
                            : "Renamed '" + branchName + "' to '" + newBranchName + "'";
                    NotifyUtil.notifySuccess(project, newBranchName, message);
                }
                repository.update();
            }
        }.queue();
    }

    private boolean renameOnRemote(@NotNull GitRemoteBranch remoteBranch, @NotNull String newBranchName) {
        GitRemote remote = remoteBranch.getRemote();
        String oldRemoteBranch = GitflowBranchActionSupport.remoteBranchShortName(remoteBranch);

        GitCommandResult pushResult = GitflowBranchActionSupport.pushBranch(
                repository, remote, newBranchName, newBranchName);
        if (!pushResult.success()) {
            NotifyUtil.notifyError(project, "Error", GitflowErrorParser.describe(pushResult));
            return false;
        }

        if (!oldRemoteBranch.equals(newBranchName)) {
            GitCommandResult deleteResult = GitflowBranchActionSupport.deleteRemoteBranch(
                    repository, remote, oldRemoteBranch);
            if (!deleteResult.success()) {
                NotifyUtil.notifyError(project, "Error", GitflowErrorParser.describe(deleteResult));
                return false;
            }
        }

        GitCommandResult upstreamResult = git.setUpstream(
                repository, newBranchName, remote.getName() + "/" + newBranchName);
        if (!upstreamResult.success()) {
            NotifyUtil.notifyError(project, "Error", GitflowErrorParser.describe(upstreamResult));
            return false;
        }
        return true;
    }
}
