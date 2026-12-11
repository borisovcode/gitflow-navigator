package gitflow.actions;

import com.intellij.openapi.actionSystem.ActionGroup;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.Separator;
import com.intellij.util.text.DateFormatUtil;
import git4idea.repo.GitRepository;
import gitflow.GitflowBranchInfo;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A branch entry in the "Branches..." submenu. Opening it reveals quick
 * actions for that branch.
 */
class GitflowBranchActionGroup extends ActionGroup {

    private final GitRepository repository;
    private final String branchName;
    private final AbstractBranchAction.BranchType type;

    GitflowBranchActionGroup(@NotNull GitRepository repository,
                             @NotNull String branchName,
                             @NotNull AbstractBranchAction.BranchType type,
                             @Nullable GitflowBranchInfo info) {
        super(branchText(branchName, type, info), true);
        this.repository = repository;
        this.branchName = branchName;
        this.type = type;
        getTemplatePresentation().setDescription("Quick actions for '" + branchName + "'");
    }

    @NotNull
    @Override
    public ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.EDT;
    }

    @NotNull
    @Override
    public AnAction[] getChildren(@Nullable AnActionEvent e) {
        return new AnAction[]{
                new CheckoutBranchAction(repository, branchName),
                new PublishBranchAction(repository, branchName, type),
                new RenameBranchAction(repository, branchName, type),
                new TrackBranchAction(repository, branchName, type),
                new ChangeUpstreamAction(repository, branchName),
                new Separator(),
                new CopyBranchNameAction(branchName),
                new CopyCheckoutCommandAction(branchName),
                new ShowCommitsAction(repository, branchName),
                new CompareWithBaseAction(repository, branchName, type),
                new Separator(),
                new DeleteBranchAction(repository, branchName)
        };
    }

    @NotNull
    private static String branchText(@NotNull String branchName,
                                     @NotNull AbstractBranchAction.BranchType type,
                                     @Nullable GitflowBranchInfo info) {
        if (info == null) {
            return branchName;
        }

        StringBuilder text = new StringBuilder(branchName);
        if (info.getLastCommit() > 0) {
            text.append(" — ").append(DateFormatUtil.formatPrettyDateTime(info.getLastCommit() * 1000L));
        }

        if (info.getAhead() > 0 || info.getBehind() > 0) {
            text.append("  ");
            if (info.getAhead() > 0) {
                text.append("↑").append(info.getAhead());
            }
            if (info.getAhead() > 0 && info.getBehind() > 0) {
                text.append(" ");
            }
            if (info.getBehind() > 0) {
                text.append("↓").append(info.getBehind());
            }
        }

        boolean merged = (type == AbstractBranchAction.BranchType.Release
                || type == AbstractBranchAction.BranchType.Hotfix)
                ? info.isMergedIntoMaster()
                : info.isMergedIntoDevelop();
        if (merged) {
            text.append("  · merged");
        }
        return text.toString();
    }
}
