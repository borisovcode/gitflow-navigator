package gitflow.actions;

import com.intellij.openapi.actionSystem.ActionGroup;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import git4idea.repo.GitRepository;
import gitflow.GitflowBranchInfo;
import gitflow.GitflowBranchInfos;
import gitflow.GitflowBranchUtil;
import gitflow.GitflowBranchUtilManager;
import gitflow.GitflowProjectService;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * A "Branches..." submenu for one git-flow branch type. It lists the existing
 * branches of that type, newest first by last commit date, and checks out the
 * selected branch.
 */
public class GitflowBranchesGroup extends ActionGroup {

    private final GitRepository repository;
    private final AbstractBranchAction.BranchType type;

    GitflowBranchesGroup(@NotNull GitRepository repository,
                         @NotNull AbstractBranchAction.BranchType type) {
        super("Branches...", true);
        this.repository = repository;
        this.type = type;
        getTemplatePresentation().setDescription("Existing " + type.name() + " branches");
    }

    @NotNull
    @Override
    public AnAction[] getChildren(@Nullable AnActionEvent e) {
        GitflowBranchUtil branchUtil = GitflowBranchUtilManager.getBranchUtil(repository);
        List<String> branches = getBranchNames(branchUtil);
        if (branches.isEmpty()) {
            return new AnAction[0];
        }

        Map<String, GitflowBranchInfo> infos = null;
        GitflowProjectService service = GitflowProjectService.getInstance(repository.getProject());
        if (service != null) {
            infos = service.getBranchInfos(repository);
            if (infos == null) {
                service.requestRefresh(repository);
            }
        }

        List<String> sorted = GitflowBranchInfos.sortByLastCommitDescending(branches, infos);
        List<AnAction> children = new ArrayList<>(sorted.size());
        for (String branchName : sorted) {
            GitflowBranchInfo info = infos == null ? null : infos.get(branchName);
            children.add(new GitflowBranchActionGroup(repository, branchName, type, info));
        }
        return children.toArray(new AnAction[0]);
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        GitflowBranchUtil branchUtil = GitflowBranchUtilManager.getBranchUtil(repository);
        e.getPresentation().setEnabledAndVisible(!getBranchNames(branchUtil).isEmpty());
    }

    @NotNull
    private List<String> getBranchNames(@NotNull GitflowBranchUtil branchUtil) {
        if (!branchUtil.hasGitflow()) {
            return Collections.emptyList();
        }
        String prefix = getPrefix(branchUtil);
        if (prefix == null) {
            return Collections.emptyList();
        }
        return branchUtil.filterBranchListByPrefix(branchUtil.getLocalBranchNames(), prefix);
    }

    @Nullable
    private String getPrefix(@NotNull GitflowBranchUtil branchUtil) {
        return GitflowBranchActionSupport.prefix(branchUtil, type);
    }
}
