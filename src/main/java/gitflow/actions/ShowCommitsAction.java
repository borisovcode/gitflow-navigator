package gitflow.actions;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.application.ApplicationManager;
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
import gitflow.ui.NotifyUtil;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;

/**
 * Shows the recent commits of a branch in a read-only dialog.
 */
public class ShowCommitsAction extends DumbAwareAction {

    private final Project project;
    private final GitRepository repository;
    private final String branchName;

    ShowCommitsAction(@NotNull GitRepository repository, @NotNull String branchName) {
        super("Show Commits...", "Show recent commits of '" + branchName + "'", null);
        this.repository = repository;
        this.project = repository.getProject();
        this.branchName = branchName;
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        new Task.Backgroundable(project, "Loading commits for " + branchName, false) {
            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                GitLineHandler handler = new GitLineHandler(project, repository.getRoot(), GitCommand.LOG);
                handler.setSilent(true);
                handler.addParameters(
                        "--max-count=50",
                        "--date=short",
                        "--format=%h  %ad  %s  (%an)",
                        "refs/heads/" + branchName);

                GitCommandResult result = Git.getInstance().runCommand(handler);
                if (!result.success()) {
                    NotifyUtil.notifyError(project, "Error", GitflowErrorParser.describe(result));
                    return;
                }

                List<String> lines = result.getOutput();
                if (lines.isEmpty()) {
                    lines = Collections.singletonList("No commits found.");
                }
                final List<String> content = lines;
                ApplicationManager.getApplication().invokeLater(() -> {
                    if (!project.isDisposed()) {
                        new GitflowCommitsDialog(project, branchName, content).show();
                    }
                }, project.getDisposed());
            }
        }.queue();
    }
}
