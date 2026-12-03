package gitflow.actions;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.project.Project;
import git4idea.commands.Git;
import git4idea.commands.GitCommandResult;
import git4idea.repo.GitRepository;
import gitflow.GitflowErrorParser;
import gitflow.ui.NotifyUtil;
import org.jetbrains.annotations.NotNull;

/**
 * Switches to an existing git-flow branch from the Gitflow Navigator menu.
 */
public class CheckoutBranchAction extends DumbAwareAction {

    private final Project project;
    private final GitRepository repository;
    private final String branchName;

    CheckoutBranchAction(@NotNull GitRepository repository, @NotNull String branchName) {
        super(branchName, "Check out '" + branchName + "'", null);
        this.repository = repository;
        this.project = repository.getProject();
        this.branchName = branchName;
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        new Task.Backgroundable(project, "Checking out " + branchName, false) {
            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                GitCommandResult result = Git.getInstance().checkout(repository, branchName, null, false, false);
                repository.update();
                if (result.success()) {
                    NotifyUtil.notifySuccess(project, branchName, "Switched to branch '" + branchName + "'");
                } else {
                    NotifyUtil.notifyError(project, "Error", GitflowErrorParser.describe(result));
                }
            }
        }.queue();
    }
}
