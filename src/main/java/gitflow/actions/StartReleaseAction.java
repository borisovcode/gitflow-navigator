package gitflow.actions;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import git4idea.commands.GitCommandResult;
import git4idea.repo.GitRepository;
import gitflow.GitflowErrorParser;
import gitflow.GitflowReleaseContext;
import gitflow.GitflowReleaseContextLoader;
import gitflow.GitflowReleaseFiles;
import gitflow.ui.GitflowStartReleaseDialog;
import gitflow.ui.NotifyUtil;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;

/**
 * Starts a release after showing the release cockpit: the suggested next
 * version, the commits included in the release, generated release notes and the
 * option to bump the version in common project files on the new branch.
 */
public class StartReleaseAction extends AbstractStartAction {

    StartReleaseAction() {
        super("Start Release");
    }

    StartReleaseAction(GitRepository repo) {
        super(repo, "Start Release");
    }

    @Override
    public void actionPerformed(AnActionEvent e) {
        super.actionPerformed(e);
        if (myProject == null || myRepo == null) {
            return;
        }
        prepareRelease();
    }

    private void prepareRelease() {
        new Task.Backgroundable(myProject, "Preparing release...", false) {
            private GitflowReleaseContext context = GitflowReleaseContext.empty();
            private List<GitflowReleaseFiles.Candidate> candidates = Collections.emptyList();

            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                indicator.setText("Reading release history...");
                context = GitflowReleaseContextLoader.load(myProject, myRepo);
                indicator.setText("Looking for version files...");
                candidates = GitflowReleaseFiles.load(myRepo);
            }

            @Override
            public void onSuccess() {
                if (myProject.isDisposed()) {
                    return;
                }
                GitflowStartReleaseDialog dialog =
                        new GitflowStartReleaseDialog(myProject, myRepo, context, candidates);
                if (!dialog.showAndGet()) {
                    return;
                }
                startRelease(dialog.getReleaseName(), dialog.getVersionFileRewrites());
            }

            @Override
            public void onThrowable(@NotNull Throwable error) {
                NotifyUtil.notifyError(myProject, "Error", new RuntimeException(error));
            }
        }.queue();
    }

    private void startRelease(@NotNull String releaseName,
                              @NotNull List<GitflowReleaseFiles.Rewrite> rewrites) {
        final GitflowErrorsListener errorLineHandler = new GitflowErrorsListener(myProject);

        new Task.Backgroundable(myProject, "Starting release " + releaseName, false) {
            private GitCommandResult result;

            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                result = myGitflow.startRelease(myRepo, releaseName, errorLineHandler);
            }

            @Override
            public void onSuccess() {
                if (myProject.isDisposed()) {
                    return;
                }
                if (result != null && result.success()) {
                    List<String> updated = GitflowReleaseFiles.apply(myProject, rewrites);
                    String message = String.format(
                            "A new release '%s%s' was created, based on '%s'",
                            branchUtil.getPrefixRelease(), releaseName, branchUtil.getBranchnameDevelop());
                    if (!updated.isEmpty()) {
                        message += " The version was updated in " + String.join(", ", updated)
                                + "; review and commit the change on the release branch.";
                    }
                    NotifyUtil.notifySuccess(myProject, releaseName, message);
                } else if (result != null) {
                    NotifyUtil.notifyError(myProject, "Error", GitflowErrorParser.describe(result));
                }
                myRepo.update();
            }

            @Override
            public void onThrowable(@NotNull Throwable error) {
                NotifyUtil.notifyError(myProject, "Error", new RuntimeException(error));
            }
        }.queue();
    }
}
