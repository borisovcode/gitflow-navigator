package gitflow.actions;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.ide.CopyPasteManager;
import com.intellij.openapi.project.DumbAwareAction;
import org.jetbrains.annotations.NotNull;

import java.awt.datatransfer.StringSelection;

/**
 * Copies the branch name to the clipboard.
 */
public class CopyBranchNameAction extends DumbAwareAction {

    private final String branchName;

    CopyBranchNameAction(@NotNull String branchName) {
        super("Copy Branch Name", "Copy '" + branchName + "' to the clipboard", null);
        this.branchName = branchName;
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        CopyPasteManager.getInstance().setContents(new StringSelection(branchName));
    }
}
