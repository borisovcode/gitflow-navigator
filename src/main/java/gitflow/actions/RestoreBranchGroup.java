package gitflow.actions;

import com.intellij.openapi.actionSystem.ActionGroup;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.DumbAwareAction;
import git4idea.repo.GitRepository;
import gitflow.GitflowRecentFinishes;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Lists branches deleted by recent {@code finish} operations and restores them on click.
 */
public class RestoreBranchGroup extends ActionGroup {

    private final GitRepository repository;

    RestoreBranchGroup(@NotNull GitRepository repository) {
        super("Restore Finished Branch", true);
        this.repository = repository;
    }

    @NotNull
    @Override
    public AnAction[] getChildren(@Nullable AnActionEvent e) {
        List<GitflowRecentFinishes.Entry> entries =
                GitflowRecentFinishes.getInstance(repository.getProject()).getEntries();

        if (entries.isEmpty()) {
            DumbAwareAction none = new DumbAwareAction("No finished branches yet") {
                @Override
                public void actionPerformed(@NotNull AnActionEvent event) {
                }

                @Override
                public void update(@NotNull AnActionEvent event) {
                    event.getPresentation().setEnabled(false);
                }
            };
            return new AnAction[]{none};
        }

        List<AnAction> actions = new ArrayList<>();
        for (GitflowRecentFinishes.Entry entry : entries) {
            actions.add(new RestoreBranchAction(repository, entry));
        }
        return actions.toArray(new AnAction[0]);
    }
}
