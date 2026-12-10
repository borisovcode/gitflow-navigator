package gitflow.actions;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vcs.VcsException;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.util.concurrency.AppExecutorUtil;
import com.intellij.util.Consumer;
import git4idea.merge.GitMerger;
import git4idea.repo.GitRepository;
import gitflow.Gitflow;
import gitflow.GitflowBranchUtil;
import gitflow.GitflowBranchUtilManager;
import gitflow.IDEAUtils;
import gitflow.ui.NotifyUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;

public abstract class GitflowAction extends DumbAwareAction {

    private static final Logger LOG = Logger.getInstance(GitflowAction.class);

    Project myProject;
    Gitflow myGitflow = ApplicationManager.getApplication().getService(Gitflow.class);
    ArrayList<GitRepository> repos = new ArrayList<GitRepository>();
    GitRepository myRepo;
    GitflowBranchUtil branchUtil;

    VirtualFileManager virtualFileMananger;

    GitflowAction( String actionName){ super(actionName); }

    GitflowAction(GitRepository repo, String actionName){
        super(actionName);
        myRepo = repo;

        branchUtil = GitflowBranchUtilManager.getBranchUtil(myRepo);
    }

    @Override
    public void actionPerformed(AnActionEvent e) {
        Project project = IDEAUtils.getActiveProject();

        // if repo isn't set explicitly, such as in the case of starting from keyboard shortcut, infer it
        if (myRepo == null){
            myRepo = IDEAUtils.getCurrentRepository(project);
        }
        setup(project);
    }

    private void setup(Project project){
        myProject = project;
        virtualFileMananger = VirtualFileManager.getInstance();
        repos.add(myRepo);

        branchUtil= GitflowBranchUtilManager.getBranchUtil(myRepo);
    }

    public void runAction(final Project project, final String baseBranchName, final String branchName, @Nullable final Runnable callInAwtLater){
        setup(project);
    }

    /**
     * Refreshes the repository state off the EDT, then shows the merge tool and
     * asks the user whether the merge was resolved. The result is delivered via
     * {@code onFinished} on the EDT. No blocking wait or sleep is performed on
     * the EDT.
     */
    public void handleMerge(@NotNull final Project project, @NotNull Consumer<Boolean> onFinished) {
        AppExecutorUtil.getAppExecutorService().execute(() -> {
            refreshAndUpdateRepository();
            if (project.isDisposed()) {
                return;
            }

            ApplicationManager.getApplication().invokeLater(() -> {
                if (project.isDisposed()) {
                    return;
                }

                // The merge tool is modal and therefore belongs on the EDT.
                GitflowActions.runMergeTool(project);
                boolean merged = askUserForMergeSuccess(project);
                if (!merged) {
                    asyncRefreshFiles();
                    onFinished.consume(false);
                    return;
                }

                AppExecutorUtil.getAppExecutorService().execute(() -> {
                    commitMerge(project);
                    if (myRepo != null) {
                        myRepo.update();
                    }
                    asyncRefreshFiles();

                    if (project.isDisposed()) {
                        return;
                    }
                    ApplicationManager.getApplication().invokeLater(() -> {
                        if (!project.isDisposed()) {
                            onFinished.consume(true);
                        }
                    }, project.getDisposed());
                });
            }, project.getDisposed());
        });
    }

    private void refreshAndUpdateRepository() {
        try {
            if (virtualFileMananger != null) {
                virtualFileMananger.syncRefresh();
            }
            if (myRepo != null) {
                myRepo.update();
            }
        } catch (Exception e) {
            LOG.warn("Could not refresh the repository before showing the merge tool", e);
        }
    }

    private void asyncRefreshFiles() {
        if (virtualFileMananger != null) {
            virtualFileMananger.asyncRefresh();
        }
    }

    private static boolean askUserForMergeSuccess(Project project) {
        //if merge was completed successfully, finish the action
        //note that if it wasn't intellij is left in the "merging state", and git4idea provides no UI way to resolve it
        //merging can be done via intellij itself or any other util
        int answer = Messages.showYesNoDialog(project, "Was the merge completed succesfully?", "Merge", Messages.getQuestionIcon());
        if (answer == 0) {
            return true;
        }

        NotifyUtil.notifyInfo(project, "Merge incomplete", "To manually complete the merge choose VCS > Git > Resolve Conflicts.\n" +
                "Once done, commit the merged files.\n");
        return false;
    }

    private static void commitMerge(Project project) {
        GitMerger gitMerger = new GitMerger(project);

        try {
            gitMerger.mergeCommit(gitMerger.getMergingRoots());
        } catch (VcsException e) {
            LOG.error("Error committing merge result", e);
            ApplicationManager.getApplication().invokeLater(() -> {
                if (!project.isDisposed()) {
                    NotifyUtil.notifyError(project, "Error", "Error committing merge result");
                }
            }, project.getDisposed());
        }
    }
}
