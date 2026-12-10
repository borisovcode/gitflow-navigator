/*
 * Copyright 2000-2010 JetBrains s.r.o.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package gitflow.ui;

import com.intellij.ide.BrowserUtil;
import com.intellij.ide.DataManager;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.MessageDialogBuilder;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import com.intellij.openapi.ui.popup.ListPopup;
import com.intellij.openapi.vcs.ProjectLevelVcsManager;
import com.intellij.openapi.vcs.VcsRoot;
import com.intellij.openapi.wm.IdeFocusManager;
import com.intellij.openapi.wm.StatusBar;
import com.intellij.openapi.wm.StatusBarWidget;
import com.intellij.openapi.wm.WindowManager;
import com.intellij.openapi.wm.impl.status.EditorBasedWidget;
import com.intellij.ui.awt.RelativePoint;
import com.intellij.util.concurrency.AppExecutorUtil;
import com.intellij.util.Consumer;
import com.intellij.util.messages.MessageBusConnection;
import git4idea.GitUtil;
import git4idea.GitVcs;
import git4idea.branch.GitBranchUtil;
import git4idea.repo.GitRepository;
import git4idea.repo.GitRepositoryChangeListener;
import git4idea.ui.branch.GitBranchWidget;
import gitflow.GitflowConfigListener;
import gitflow.GitflowConfigSnapshot;
import gitflow.GitflowProjectService;
import gitflow.GitflowVersionTester;
import gitflow.IDEAUtils;
import gitflow.actions.GitflowPopupGroup;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.JFrame;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.KeyboardFocusManager;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.MouseEvent;

/**
 * Status bar widget which displays actions for git flow
 *
 * @author Kirill Likhodedov, Opher Vishnia, Alexander von Bremen-Kühne
 */
public class GitflowWidget extends GitBranchWidget implements GitRepositoryChangeListener, StatusBarWidget.TextPresentation {
    private volatile String myText = "";
    private volatile String myTooltip = "";

    public GitflowWidget(@NotNull Project project) {
        super(project);

        MessageBusConnection connection = project.getMessageBus().connect(this);
        connection.subscribe(GitRepository.GIT_REPO_CHANGE, this);
        connection.subscribe(GitflowConfigListener.GITFLOW_CONFIG_CHANGED, this::updateAsync);

        GitflowProjectService service = GitflowProjectService.getInstance(project);
        if (service != null) {
            service.refreshAll();
        }
    }

    @Override
    public StatusBarWidget copy() {
        return new GitBranchWidget(getProject());
    }

    @NotNull
    @Override
    public String ID() {
        return getWidgetID();
    }

    @Override
    public WidgetPresentation getPresentation() {
        return this;
    }

    @Override
    public void repositoryChanged(@NotNull GitRepository repository) {
        initVersionCheck();
        GitflowProjectService service = GitflowProjectService.getInstance(getProject());
        if (service != null) {
            service.requestRefresh(repository);
        }
        updateAsync();
    }

    @Nullable
    private ListPopup createActionsPopup() {
        Project project = IDEAUtils.getActiveProject();
        if (project == null) {
            project = getProject();
        }
        if (project == null) {
            return null;
        }
        GitRepository repo = IDEAUtils.getCurrentRepository(project);
        if (repo == null) {
            return null;
        }

        Component focusOwner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        if (focusOwner == null) {
            IdeFocusManager focusManager = IdeFocusManager.getInstance(project);
            Window frame = focusManager.getLastFocusedIdeWindow();
            if (frame != null) {
                focusOwner = focusManager.getLastFocusedFor(frame);
            }
        }

        // Build the actions lazily, only when the user opens the popup.
        GitflowPopupGroup group = new GitflowPopupGroup(project, false);

        DataContext dataContext = DataManager.getInstance().getDataContext(focusOwner);
        return JBPopupFactory.getInstance().createActionGroupPopup(
                "Gitflow Actions", group.getActionGroup(), dataContext,
                JBPopupFactory.ActionSelectionAid.MNEMONICS, false);
    }

    @NotNull
    @Override
    public String getSelectedValue() {
        if (getHasVersionBeenTested() && !getIsSupportedVersion()) {
            return "Unsupported Git Flow Version";
        }
        return myText;
    }

    @Override
    public String getTooltipText() {
        if (!getIsSupportedVersion()) {
            return "Click for details";
        }
        return myTooltip;
    }

    @NotNull
    @Override
    public Consumer<MouseEvent> getClickConsumer() {
        return mouseEvent -> {
            if (getIsSupportedVersion()) {
                final ListPopup popup = createActionsPopup();
                if (popup == null) return;
                final Dimension dimension = popup.getContent().getPreferredSize();
                final Point at = new Point(0, -dimension.height);
                popup.show(new RelativePoint(mouseEvent.getComponent(), at));
            } else {
                MessageDialogBuilder.YesNo builder = MessageDialogBuilder.yesNo("Unsupported Git Flow version", "The Git Flow CLI version installed isn't supported by the Git Flow Integration plugin")
                        .yesText("More information (open browser)")
                        .noText("no");
                if (builder.ask(mouseEvent.getComponent())) {
                    BrowserUtil.browse("https://github.com/OpherV/gitflow4idea/blob/develop/GITFLOW_VERSION.md");
                }
            }
        };

    }

    public void updateAsync() {
        Project project = getProject();
        if (project == null || project.isDisposed()) {
            return;
        }
        ApplicationManager.getApplication().invokeLater(() -> {
            if (project.isDisposed()) {
                return;
            }
            update();
            if (myStatusBar != null) {
                myStatusBar.updateWidget(ID());
            }
        }, project.getDisposed());
    }

    /**
     * Renders the widget from the last loaded snapshot. Must never read the git
     * configuration, run git, or build the action popup.
     */
    private void update() {
        Project project = getProject();
        if (project == null || project.isDisposed()) {
            emptyTextAndTooltip();
            return;
        }

        GitRepository repo = IDEAUtils.getCurrentRepository(project);
        if (repo == null) { // the file is not under version control => display nothing
            emptyTextAndTooltip();
            return;
        }

        GitflowProjectService service = GitflowProjectService.getInstance(project);
        GitflowConfigSnapshot snapshot = service != null ? service.getSnapshot(repo) : null;

        if (snapshot == null) {
            // First load is still in progress. Show a neutral label instead of
            // a permanent "No Gitflow"; the service will notify us on the EDT
            // as soon as the snapshot is ready.
            if (service != null) {
                service.requestRefresh(repo);
            }
            myText = "Gitflow";
            myTooltip = "Loading git-flow configuration...";
            return;
        }

        myText = snapshot.hasGitflow() ? "Gitflow" : "No Gitflow";
        myTooltip = getDisplayableBranchTooltip(repo);
    }

    private void emptyTextAndTooltip() {
        myText = "";
        myTooltip = "";
    }

    @NotNull
    private static String getDisplayableBranchTooltip(GitRepository repo) {
        String text = GitBranchUtil.getDisplayableBranchText(repo);
        if (!GitUtil.justOneGitRepository(repo.getProject())) {
            return text + "\n" + "Root: " + repo.getRoot().getName();
        }
        return text;
    }

    @NotNull
    private static String getWidgetID() {
        return GitflowWidget.class.getName();
    }

    /**
     * This method looks up the widget instance for a specific project
     *
     * @param project The project for which the widget instance should be looked up
     * @return The widget instance for the provided project or null if no instance is available
     */
    @Nullable
    public static GitflowWidget findWidgetInstance(@Nullable Project project) {
        if (project != null) {
            StatusBar statusBar = WindowManager.getInstance().getStatusBar(project);

            if (statusBar != null) {
                StatusBarWidget possibleWidget = statusBar.getWidget(getWidgetID());
                if (possibleWidget instanceof GitflowWidget)
                    return (GitflowWidget) possibleWidget;
            }
        }

        return null;
    }

    /**
     * Shows the action popup of this widget in the center of the provided frame. If there are no
     * actions available for this widget, the popup will not be shown.
     *
     * @param frame The frame that will be used for display
     */
    public void showPopupInCenterOf(@NotNull JFrame frame) {
        ListPopup popupStep = createActionsPopup();
        if (popupStep != null)
            popupStep.showInCenterOf(frame);
    }

    @NotNull
    @Override
    public String getText() {
        return getSelectedValue();
    }

    @Override
    public float getAlignment() {
        return 0;
    }

    public boolean getIsSupportedVersion() {
        GitflowVersionTester versionTester = GitflowVersionTester.forProject(getProject());
        return versionTester.hasVersionBeenTested() && versionTester.isSupportedVersion();
    }

    public boolean getHasVersionBeenTested() {
        return GitflowVersionTester.forProject(getProject()).hasVersionBeenTested();
    }

    private void initVersionCheck() {
        Project project = getProject();
        if (project == null || project.isDisposed()) {
            return;
        }

        // The CLI version check runs a git process, so it must stay off the EDT.
        String version = GitflowVersionTester.forProject(project).getVersion();
        if (version == null) {
            AppExecutorUtil.getAppExecutorService().execute(() -> {
                if (project.isDisposed()) {
                    return;
                }
                VcsRoot[] vcsRoots = ProjectLevelVcsManager.getInstance(project).getAllVcsRoots();
                if (vcsRoots.length > 0 && vcsRoots[0].getVcs() instanceof GitVcs) {
                    GitflowVersionTester.forProject(project).init();
                    // Refresh the widget so the result of the version check
                    // (supported / unsupported) is reflected immediately.
                    updateAsync();
                }
            });
        }
    }
}
