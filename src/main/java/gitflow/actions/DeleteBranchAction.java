package gitflow.actions;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import git4idea.GitRemoteBranch;
import git4idea.commands.Git;
import git4idea.commands.GitCommand;
import git4idea.commands.GitCommandResult;
import git4idea.commands.GitLineHandler;
import git4idea.repo.GitRemote;
import git4idea.repo.GitRepository;
import gitflow.GitflowErrorParser;
import gitflow.ui.NotifyUtil;
import org.jetbrains.annotations.NotNull;

/**
 * Deletes a branch locally, optionally also deleting its remote counterpart.
 */
public class DeleteBranchAction extends DumbAwareAction {

    private final Project project;
    private final GitRepository repository;
    private final String branchName;
    private final Git git = Git.getInstance();

    DeleteBranchAction(@NotNull GitRepository repository, @NotNull String branchName) {
        super("Delete...", "Delete '" + branchName + "'", null);
        this.repository = repository;
        this.project = repository.getProject();
        this.branchName = branchName;
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        boolean isCurrent = repository.getCurrentBranch() != null
                && branchName.equals(repository.getCurrentBranch().getName());
        e.getPresentation().setEnabledAndVisible(!isCurrent);
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        final GitRemoteBranch remoteBranch = GitflowBranchActionSupport.findRemoteBranch(repository, branchName);
        final boolean deleteRemote;

        if (remoteBranch != null) {
            GitRemote remote = remoteBranch.getRemote();
            int answer = Messages.showYesNoCancelDialog(
                    project,
                    "Delete branch '" + branchName + "'?\n\n"
                            + "Yes — delete the local branch and its remote branch on " + remote.getName() + ".\n"
                            + "No — delete only the local branch.\n"
                            + "Cancel — keep both.",
                    "Delete Branch",
                    "Delete local and origin",
                    "Delete local only",
                    "Cancel",
                    Messages.getWarningIcon());
            if (answer == Messages.CANCEL) {
                return;
            }
            deleteRemote = answer == Messages.YES;
        } else {
            int answer = Messages.showYesNoDialog(
                    project,
                    "Delete local branch '" + branchName + "'?",
                    "Delete Branch",
                    Messages.getWarningIcon());
            if (answer != Messages.YES) {
                return;
            }
            deleteRemote = false;
        }

        new Task.Backgroundable(project, "Deleting " + branchName, false) {
            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                GitCommandResult localResult = git.branchDelete(repository, branchName, false);
                if (!localResult.success()) {
                    NotifyUtil.notifyError(project, "Error", GitflowErrorParser.describe(localResult));
                    repository.update();
                    return;
                }

                boolean remoteDeleted = true;
                if (deleteRemote && remoteBranch != null) {
                    GitCommandResult remoteResult = deleteRemoteBranch(remoteBranch);
                    if (!remoteResult.success()) {
                        remoteDeleted = false;
                        NotifyUtil.notifyError(project, "Error", GitflowErrorParser.describe(remoteResult));
                    }
                }

                if (remoteDeleted) {
                    String message = deleteRemote && remoteBranch != null
                            ? "Deleted branch '" + branchName + "' and its remote branch"
                            : "Deleted local branch '" + branchName + "'";
                    NotifyUtil.notifySuccess(project, branchName, message);
                }
                repository.update();
            }
        }.queue();
    }

    private GitCommandResult deleteRemoteBranch(@NotNull GitRemoteBranch remoteBranch) {
        GitRemote remote = remoteBranch.getRemote();
        GitLineHandler handler = new GitLineHandler(project, repository.getRoot(), GitCommand.PUSH);
        handler.setSilent(false);
        handler.addParameters(remote.getName(), "--delete", GitflowBranchActionSupport.remoteBranchShortName(remoteBranch));
        return git.runCommand(handler);
    }
}
