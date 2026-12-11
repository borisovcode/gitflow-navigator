package gitflow.actions;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.JBTextArea;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.Action;
import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

/**
 * Read-only dialog with recent commits of a branch.
 */
class GitflowCommitsDialog extends DialogWrapper {

    private final List<String> lines;

    GitflowCommitsDialog(@NotNull Project project,
                         @NotNull String branchName,
                         @NotNull List<String> lines) {
        super(project, false);
        this.lines = lines;
        setTitle("Commits — " + branchName);
        init();
    }

    @Nullable
    @Override
    protected JComponent createCenterPanel() {
        JBTextArea area = new JBTextArea(String.join("\n", lines));
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, area.getFont().getSize()));
        area.setCaretPosition(0);

        JBScrollPane scrollPane = new JBScrollPane(area);
        scrollPane.setPreferredSize(new Dimension(900, 500));
        return scrollPane;
    }

    @NotNull
    @Override
    protected Action[] createActions() {
        return new Action[]{getOKAction()};
    }
}
