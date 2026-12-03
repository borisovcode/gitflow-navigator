package gitflow.actions;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.ui.Messages;
import git4idea.repo.GitRepository;
import gitflow.GitflowConfigurable;
import gitflow.GitflowFinishPreview;
import gitflow.GitflowRecentFinishes;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractBranchAction extends GitflowAction {
    enum BranchType {
        Feature, Release, Bugfix, Hotfix
    }

    BranchType type;

    AbstractBranchAction(String actionName, BranchType type) {
        super(actionName);
        this.type = type;
    }

    AbstractBranchAction(GitRepository repo, String actionName, BranchType type) {
        super(repo, actionName);
        this.type = type;
    }


    @Override
    public void update(@NotNull AnActionEvent e) {
        if (branchUtil == null) {
            e.getPresentation().setEnabledAndVisible(false);
            return;
        }

        //Disable and hide when gitflow has not been setup
        if (branchUtil.hasGitflow() == false) {
            e.getPresentation().setEnabledAndVisible(false);
            return;
        }

        //Disable and hide when the branch-type is incorrect
        if (isActionAllowedForBranch() == false) {
            e.getPresentation().setEnabledAndVisible(false);
        } else {
            e.getPresentation().setEnabledAndVisible(true);
        }
    }

    protected boolean confirmFinish(@NotNull String kind,
                                    @NotNull String branchName,
                                    @Nullable String tagName,
                                    boolean keepBranch) {
        if (branchUtil == null) {
            return true;
        }
        String develop = branchUtil.getBranchnameDevelop();
        String master = branchUtil.getBranchnameMaster();
        String text = GitflowFinishPreview.describe(
                kind,
                branchName,
                develop != null ? develop : "develop",
                master != null ? master : "master",
                tagName,
                keepBranch);
        return Messages.showYesNoDialog(myProject, text, "Finish " + kind + " — " + branchName,
                Messages.getQuestionIcon()) == Messages.YES;
    }

    protected void rememberFinishedBranch(@NotNull String branchName, @Nullable String revision) {
        GitflowRecentFinishes.getInstance(myProject).record(branchName, revision);
    }

    protected boolean isKeepBranchEnabled(@NotNull String kind) {
        return GitflowConfigurable.isOptionActive(myProject, kind.toUpperCase(java.util.Locale.ROOT) + "_keepBranch");
    }

    protected boolean isDontTagEnabled(@NotNull String kind) {
        return GitflowConfigurable.isOptionActive(myProject, kind.toUpperCase(java.util.Locale.ROOT) + "_dontTag");
    }

    protected boolean isActionAllowedForBranch() {
        switch (type) {
            case Feature:
                return branchUtil.isCurrentBranchFeature();
            case Release:
                return branchUtil.isCurrentBranchRelease();
            case Bugfix:
                return branchUtil.isCurrentBranchBugfix();
            case Hotfix:
                return branchUtil.isCurrentBranchHotfix();
            default:
                return false;
        }
    }
}
