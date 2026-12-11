package gitflow.actions;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import git4idea.GitRemoteBranch;
import git4idea.commands.Git;
import git4idea.commands.GitCommandResult;
import git4idea.repo.GitBranchTrackInfo;
import git4idea.repo.GitRepository;
import gitflow.GitflowErrorParser;
import gitflow.ui.NotifyUtil;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Changes the upstream (tracked remote branch) of an already tracked branch.
 */
public class ChangeUpstreamAction extends DumbAwareAction {

    private final Project project;
    private final GitRepository repository;
    private final String branchName;
    private final Git git = Git.getInstance();

    ChangeUpstreamAction(@NotNull GitRepository repository, @NotNull String branchName) {
        super("Change Upstream...", "Change the upstream branch of '" + branchName + "'", null);
        this.repository = repository;
        this.project = repository.getProject();
        this.branchName = branchName;
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        GitBranchTrackInfo trackInfo = repository.getBranchTrackInfo(branchName);
        boolean tracked = trackInfo != null;
        boolean hasRemoteBranches = !repository.getBranches().getRemoteBranches().isEmpty();
        e.getPresentation().setEnabledAndVisible(tracked && hasRemoteBranches);
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        GitBranchTrackInfo trackInfo = repository.getBranchTrackInfo(branchName);
        if (trackInfo == null) {
            Messages.showErrorDialog(project, "Branch '" + branchName + "' is not tracked.",
                    "Change Upstream");
            return;
        }

        List<String> names = new ArrayList<>();
        for (GitRemoteBranch remoteBranch : repository.getBranches().getRemoteBranches()) {
            names.add(remoteBranch.getName());
        }
        if (names.isEmpty()) {
            Messages.showErrorDialog(project, "No remote branches found.", "Change Upstream");
            return;
        }

        String current = trackInfo.getRemoteBranch() == null ? null : trackInfo.getRemoteBranch().getName();
        int currentIndex = current == null ? 0 : Math.max(0, names.indexOf(current));
        int selected = Messages.showDialog(
                project,
                "Select the new upstream branch for '" + branchName + "':",
                "Change Upstream",
                names.toArray(new String[0]),
                currentIndex,
                Messages.getQuestionIcon());
        if (selected < 0) {
            return;
        }

        String upstream = names.get(selected);
        new Task.Backgroundable(project, "Changing upstream of " + branchName, false) {
            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                GitCommandResult result = git.setUpstream(repository, branchName, upstream);
                if (result.success()) {
                    NotifyUtil.notifySuccess(project, branchName,
                            "Branch '" + branchName + "' now tracks '" + upstream + "'");
                } else {
                    NotifyUtil.notifyError(project, "Error", GitflowErrorParser.describe(result));
                }
                repository.update();
            }
        }.queue();
    }
}
