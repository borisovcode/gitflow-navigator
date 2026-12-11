package gitflow.actions;

import com.intellij.openapi.actionSystem.ActionGroup;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.Separator;
import com.intellij.util.text.DateFormatUtil;
import git4idea.repo.GitRepository;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A branch entry in the "Branches..." submenu. Opening it reveals the branch
 * quick actions: checkout, track and delete.
 */
class GitflowBranchActionGroup extends ActionGroup {

    private final GitRepository repository;
    private final String branchName;
    private final AbstractBranchAction.BranchType type;

    GitflowBranchActionGroup(@NotNull GitRepository repository,
                             @NotNull String branchName,
                             @NotNull AbstractBranchAction.BranchType type,
                             @Nullable Long lastCommitTimestamp) {
        super(branchText(branchName, lastCommitTimestamp), true);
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
                new TrackBranchAction(repository, branchName, type),
                new Separator(),
                new DeleteBranchAction(repository, branchName)
        };
    }

    @NotNull
    private static String branchText(@NotNull String branchName, @Nullable Long lastCommitTimestamp) {
        if (lastCommitTimestamp == null || lastCommitTimestamp <= 0) {
            return branchName;
        }
        String date = DateFormatUtil.formatPrettyDateTime(lastCommitTimestamp * 1000L);
        return branchName + " — " + date;
    }
}
