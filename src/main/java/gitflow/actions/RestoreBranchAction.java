package gitflow.actions;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.project.Project;
import git4idea.commands.Git;
import git4idea.commands.GitCommand;
import git4idea.commands.GitCommandResult;
import git4idea.commands.GitLineHandler;
import git4idea.repo.GitRepository;
import gitflow.GitflowErrorParser;
import gitflow.GitflowRecentFinishes;
import gitflow.ui.NotifyUtil;
import org.jetbrains.annotations.NotNull;

/**
 * Re-creates a branch that was deleted by a previous {@code finish}, at the commit it
 * pointed to when it was finished. History is not rewritten.
 */
public class RestoreBranchAction extends DumbAwareAction {

    private final GitRepository repository;
    private final GitflowRecentFinishes.Entry entry;

    RestoreBranchAction(@NotNull GitRepository repository, @NotNull GitflowRecentFinishes.Entry entry) {
        super(entry.branchName, "Restore '" + entry.branchName + "' at " + shorten(entry.revision), null);
        this.repository = repository;
        this.entry = entry;
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Project project = repository.getProject();
        GitflowRecentFinishes recentFinishes = GitflowRecentFinishes.getInstance(project);

        new Task.Backgroundable(project, "Restoring " + entry.branchName, false) {
            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                GitLineHandler handler = new GitLineHandler(project, repository.getRoot(), GitCommand.BRANCH);
                handler.addParameters(entry.branchName, entry.revision);
                GitCommandResult result = Git.getInstance().runCommand(handler);
                repository.update();

                if (result.success()) {
                    recentFinishes.forget(entry);
                    NotifyUtil.notifySuccess(project, entry.branchName,
                            "Branch '" + entry.branchName + "' was restored at " + shorten(entry.revision));
                } else {
                    NotifyUtil.notifyError(project, "Error", GitflowErrorParser.describe(result));
                }
            }
        }.queue();
    }

    private static String shorten(String revision) {
        return revision != null && revision.length() > 8 ? revision.substring(0, 8) : revision;
    }
}
