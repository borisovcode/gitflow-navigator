package gitflow.actions;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import git4idea.branch.GitBrancher;
import git4idea.repo.GitRepository;
import gitflow.GitflowConfigSnapshot;
import gitflow.GitflowProjectService;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;

/**
 * Opens the standard Git comparison UI between the selected branch and its
 * develop/master base branch.
 */
public class CompareWithBaseAction extends DumbAwareAction {

    private final Project project;
    private final GitRepository repository;
    private final String branchName;
    private final AbstractBranchAction.BranchType type;

    CompareWithBaseAction(@NotNull GitRepository repository,
                          @NotNull String branchName,
                          @NotNull AbstractBranchAction.BranchType type) {
        super("Compare with Base...", "Compare '" + branchName + "' with its base branch", null);
        this.repository = repository;
        this.project = repository.getProject();
        this.branchName = branchName;
        this.type = type;
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        String baseBranch = getBaseBranch();
        if (baseBranch == null || baseBranch.isEmpty()) {
            Messages.showErrorDialog(project, "Cannot determine the base branch for '" + branchName + "'.",
                    "Compare Branches");
            return;
        }

        FileDocumentManager.getInstance().saveAllDocuments();
        GitBrancher.getInstance(project).compareAny(
                branchName, baseBranch, Collections.singletonList(repository));    }

    @Nullable
    private String getBaseBranch() {
        GitflowProjectService service = GitflowProjectService.getInstance(project);
        GitflowConfigSnapshot snapshot = service == null ? null : service.getSnapshot(repository);
        if (snapshot == null) {
            return null;
        }
        if (type == AbstractBranchAction.BranchType.Release
                || type == AbstractBranchAction.BranchType.Hotfix) {
            return snapshot.getMasterBranch();
        }
        return snapshot.getDevelopBranch();
    }
}
