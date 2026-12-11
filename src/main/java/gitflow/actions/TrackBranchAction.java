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
import git4idea.repo.GitRepository;
import gitflow.GitflowErrorParser;
import gitflow.ui.NotifyUtil;
import org.jetbrains.annotations.NotNull;

/**
 * Makes the selected local branch track its remote counterpart.
 */
public class TrackBranchAction extends DumbAwareAction {

    private final Project project;
    private final GitRepository repository;
    private final String branchName;
    private final AbstractBranchAction.BranchType type;
    private final Git git = Git.getInstance();

    TrackBranchAction(@NotNull GitRepository repository,
                      @NotNull String branchName,
                      @NotNull AbstractBranchAction.BranchType type) {
        super("Track " + type.name(), "Track '" + branchName + "' from the remote", null);
        this.repository = repository;
        this.project = repository.getProject();
        this.branchName = branchName;
        this.type = type;
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        boolean alreadyTracked = repository.getBranchTrackInfo(branchName) != null;
        boolean hasRemote = GitflowBranchActionSupport.findRemoteBranch(repository, branchName) != null;
        e.getPresentation().setEnabledAndVisible(!alreadyTracked && hasRemote);
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        GitRemoteBranch remoteBranch = GitflowBranchActionSupport.findRemoteBranch(repository, branchName);
        if (remoteBranch == null) {
            Messages.showErrorDialog(project, "No remote branch found for '" + branchName + "'.",
                    "Track " + type.name());
            return;
        }

        new Task.Backgroundable(project, "Tracking " + branchName, false) {
            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                GitCommandResult result = git.setUpstream(repository, branchName, remoteBranch.getName());
                if (result.success()) {
                    NotifyUtil.notifySuccess(project, branchName,
                            "Branch '" + branchName + "' now tracks '" + remoteBranch.getName() + "'");
                } else {
                    NotifyUtil.notifyError(project, "Error", GitflowErrorParser.describe(result));
                }
                repository.update();
            }
        }.queue();
    }
}
