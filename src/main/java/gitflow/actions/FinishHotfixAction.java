package gitflow.actions;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import git4idea.branch.GitBranchUtil;
import git4idea.commands.GitCommandResult;
import git4idea.repo.GitRepository;
import gitflow.GitflowConfigUtil;
import gitflow.GitflowConfigurable;
import gitflow.ui.NotifyUtil;
import org.jetbrains.annotations.NotNull;
import gitflow.GitflowErrorParser;

public class FinishHotfixAction extends AbstractBranchAction {

    public FinishHotfixAction() {
        super("Finish Hotfix", BranchType.Hotfix);
    }
    public FinishHotfixAction(GitRepository repo) {
        super(repo, "Finish Hotfix", BranchType.Hotfix);
    }

    @Override
    public void actionPerformed(AnActionEvent e) {
        super.actionPerformed(e);

        String currentBranchName = GitBranchUtil.getBranchNameOrRev(myRepo);


        if (currentBranchName.isEmpty() == false){

            GitflowConfigUtil gitflowConfigUtil = GitflowConfigUtil.getInstance(myProject, myRepo);
            //TODO HOTFIX NAME
            final String hotfixName = gitflowConfigUtil.getHotfixNameFromBranch(currentBranchName);

            final String tagMessage;
            String tagMessageTemplate = GitflowConfigurable.getOptionTextString(myProject, "HOTFIX_customHotfixCommitMessage").replace("%name%", hotfixName);

            if (GitflowConfigurable.isOptionActive(myProject, "HOTFIX_dontTag")) {
                tagMessage = "";
            }
            else {
                tagMessage = Messages.showInputDialog(myProject, "Enter the tag message:", "Finish Hotfix", Messages.getQuestionIcon(), tagMessageTemplate, null);
            }

            if (tagMessage == null) {
                return;
            }
            final String tagName = GitflowConfigurable.isOptionActive(myProject, "HOTFIX_dontTag")
                    ? null : hotfixName;
            if (!confirmFinish("Hotfix", branchUtil.getPrefixHotfix() + hotfixName, tagName,
                    isKeepBranchEnabled("Hotfix"))) {
                return;
            }
            this.runAction(e.getProject(), hotfixName, tagMessage);

        }

    }

    public void runAction(final Project project, final String hotfixName, final String tagMessage){
        super.runAction(project, null, hotfixName, null);

        final GitflowErrorsListener errorLineHandler = new GitflowErrorsListener(myProject);
        final String finishedTip = myRepo.getCurrentRevision();

        if (tagMessage!=null){
            new Task.Backgroundable(myProject,"Finishing hotfix "+hotfixName,false){
                @Override
                public void run(@NotNull ProgressIndicator indicator) {
                    GitCommandResult result=  myGitflow.finishHotfix(myRepo, hotfixName, tagMessage, errorLineHandler);

                    if (result.success()) {
                        String finishedHotfixMessage = String.format("The hotfix branch '%s%s' was merged into '%s' and '%s'", branchUtil.getPrefixHotfix(), hotfixName, branchUtil.getBranchnameDevelop(), branchUtil.getBranchnameMaster());
                        rememberFinishedBranch(branchUtil.getPrefixHotfix() + hotfixName, finishedTip);
                        NotifyUtil.notifySuccess(myProject, hotfixName, finishedHotfixMessage);
                    }
                    else {
                        NotifyUtil.notifyError(myProject, "Error", GitflowErrorParser.describe(result));
                    }

                    myRepo.update();

                }
            }.queue();
        }

    }

}