package gitflow.actions;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.ide.CopyPasteManager;
import com.intellij.openapi.project.DumbAwareAction;
import org.jetbrains.annotations.NotNull;

import java.awt.datatransfer.StringSelection;

/**
 * Copies a ready-to-use checkout command to the clipboard.
 */
public class CopyCheckoutCommandAction extends DumbAwareAction {

    private final String branchName;

    CopyCheckoutCommandAction(@NotNull String branchName) {
        super("Copy Checkout Command", "Copy 'git checkout " + branchName + "' to the clipboard", null);
        this.branchName = branchName;
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        CopyPasteManager.getInstance().setContents(new StringSelection("git checkout " + branchName));
    }
}
