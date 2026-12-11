package gitflow.actions;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import git4idea.commands.GitCommandResult;
import git4idea.repo.GitRepository;
import gitflow.Gitflow;
import gitflow.GitflowBranchUtil;
import gitflow.GitflowBranchUtilManager;
import gitflow.GitflowErrorParser;
import gitflow.ui.NotifyUtil;
import org.jetbrains.annotations.NotNull;

/**
 * Publishes the selected branch to the remote.
 */
public class PublishBranchAction extends DumbAwareAction {

    private final Project project;
    private final GitRepository repository;
    private final String branchName;
    private final AbstractBranchAction.BranchType type;
    private final Gitflow gitflow = ApplicationManager.getApplication().getService(Gitflow.class);

    PublishBranchAction(@NotNull GitRepository repository,
                        @NotNull String branchName,
                        @NotNull AbstractBranchAction.BranchType type) {
        super("Publish " + type.name(), "Publish '" + branchName + "' to the remote", null);
        this.repository = repository;
        this.project = repository.getProject();
        this.branchName = branchName;
        this.type = type;
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        boolean alreadyPublished = GitflowBranchActionSupport.findRemoteBranch(repository, branchName) != null;
        boolean hasRemotes = !repository.getRemotes().isEmpty();
        e.getPresentation().setEnabledAndVisible(!alreadyPublished && hasRemotes);
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        GitflowBranchUtil branchUtil = GitflowBranchUtilManager.getBranchUtil(repository);
        String prefix = GitflowBranchActionSupport.prefix(branchUtil, type);
        String shortName = GitflowBranchActionSupport.shortName(branchName, prefix);
        if (shortName == null) {
            Messages.showErrorDialog(project, "Cannot determine the " + type.name().toLowerCase()
                    + " name from '" + branchName + "'.", "Publish " + type.name());
            return;
        }

        new Task.Backgroundable(project, "Publishing " + type.name().toLowerCase() + " " + shortName, false) {
            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                GitCommandResult result = publish(shortName);
                if (result.success()) {
                    NotifyUtil.notifySuccess(project, shortName,
                            String.format("A new remote branch '%s' was created", branchName));
                } else {
                    NotifyUtil.notifyError(project, "Error", GitflowErrorParser.describe(result));
                }
                repository.update();
            }
        }.queue();
    }

    private GitCommandResult publish(@NotNull String name) {
        GitflowErrorsListener listener = new GitflowErrorsListener(project);
        switch (type) {
            case Feature:
                return gitflow.publishFeature(repository, name, listener);
            case Release:
                return gitflow.publishRelease(repository, name, listener);
            case Hotfix:
                return gitflow.publishHotfix(repository, name, listener);
            case Bugfix:
                return gitflow.publishBugfix(repository, name, listener);
            default:
                throw new IllegalStateException("Unsupported branch type: " + type);
        }
    }
}
