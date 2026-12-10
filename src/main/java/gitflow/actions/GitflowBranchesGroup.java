package gitflow.actions;

import com.intellij.openapi.actionSystem.ActionGroup;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.DefaultActionGroup;
import com.intellij.openapi.project.DumbAwareAction;
import git4idea.repo.GitRepository;
import gitflow.GitflowBranchUtil;
import gitflow.GitflowBranchUtilManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Lists the git-flow branches that exist in the repository, grouped by branch type.
 * Selecting a branch checks it out, which makes "continue working on feature/login"
 * a single menu click instead of a trip to the Git branches popup.
 */
public class GitflowBranchesGroup extends ActionGroup {

    private final GitRepository repository;

    GitflowBranchesGroup(@NotNull GitRepository repository) {
        super("Branches", true);
        this.repository = repository;
        getTemplatePresentation().setDescription("Existing git-flow branches");
    }

    @NotNull
    @Override
    public AnAction[] getChildren(@Nullable AnActionEvent e) {
        GitflowBranchUtil branchUtil = GitflowBranchUtilManager.getBranchUtil(repository);
        if (!branchUtil.hasGitflow()) {
            return new AnAction[0];
        }

        List<AnAction> groups = new ArrayList<>();
        addType(groups, branchUtil, "Feature", branchUtil.getPrefixFeature());
        addType(groups, branchUtil, "Release", branchUtil.getPrefixRelease());
        addType(groups, branchUtil, "Hotfix", branchUtil.getPrefixHotfix());
        addType(groups, branchUtil, "Bugfix", branchUtil.getPrefixBugfix());

        if (groups.isEmpty()) {
            DumbAwareAction none = new DumbAwareAction("No git-flow branches") {
                @Override
                public void actionPerformed(@NotNull AnActionEvent event) {
                }

                @Override
                public void update(@NotNull AnActionEvent event) {
                    event.getPresentation().setEnabled(false);
                }
            };
            groups.add(none);
        }

        return groups.toArray(new AnAction[0]);
    }

    private void addType(@NotNull List<AnAction> target,
                         @NotNull GitflowBranchUtil branchUtil,
                         @NotNull String typeName,
                         @Nullable String prefix) {
        if (prefix == null) {
            return;
        }
        ArrayList<String> branches = branchUtil.filterBranchListByPrefix(branchUtil.getLocalBranchNames(), prefix);
        if (branches.isEmpty()) {
            return;
        }

        DefaultActionGroup group = new DefaultActionGroup(typeName, true);
        for (String fullName : branches) {
            group.add(new CheckoutBranchAction(repository, fullName));
        }
        target.add(group);
    }
}
