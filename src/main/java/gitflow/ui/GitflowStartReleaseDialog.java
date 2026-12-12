package gitflow.ui;

import com.intellij.openapi.ide.CopyPasteManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBList;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.JBTextArea;
import com.intellij.util.ui.FormBuilder;
import com.intellij.util.ui.JBUI;
import git4idea.repo.GitRepository;
import git4idea.validators.GitNewBranchNameValidator;
import gitflow.GitflowReleaseContext;
import gitflow.GitflowReleaseFiles;
import gitflow.GitflowReleaseNotes;
import gitflow.GitflowSemanticVersion;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The release cockpit shown before {@code git flow release start}.
 *
 * <p>It puts the whole release preparation in one place: the suggested next
 * version, the commits that will be included, a generated Markdown release-notes
 * section, and the version fields in common project files that can be bumped on
 * the new release branch.</p>
 */
public class GitflowStartReleaseDialog extends DialogWrapper {

    private final GitRepository repository;
    private final GitflowReleaseContext context;
    private final List<GitflowReleaseFiles.Candidate> candidates;

    private final JTextField versionField = new JTextField();
    private final JComboBox<BumpOption> bumpCombo = new JComboBox<>();
    private final JBTextArea notesArea = new JBTextArea();
    private final JCheckBox updateVersionFiles =
            new JCheckBox("Update the project version in these files after the branch is created");
    private final JBLabel versionFilesLabel = new JBLabel();

    private List<GitflowReleaseFiles.Rewrite> rewrites = Collections.emptyList();
    private boolean updatingVersion;
    private boolean updatingBump;
    private boolean versionFilesInitialized;

    public GitflowStartReleaseDialog(@NotNull Project project,
                                     @NotNull GitRepository repository,
                                     @NotNull GitflowReleaseContext context,
                                     @NotNull List<GitflowReleaseFiles.Candidate> candidates) {
        super(project, true);
        this.repository = repository;
        this.context = context;
        this.candidates = candidates;

        setTitle("Start Release");
        setOKButtonText("Start Release");
        setModal(true);

        fillBumpOptions();
        updatingVersion = true;
        versionField.setText(context.getSuggestedVersion().toString());
        updatingVersion = false;

        versionField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                onVersionChanged();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                onVersionChanged();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                onVersionChanged();
            }
        });

        bumpCombo.addActionListener(e -> onBumpSelected());
        updateVersionFiles.addActionListener(e -> {
            if (!updateVersionFiles.isSelected()) {
                versionFilesInitialized = true;
            }
        });

        refreshPreview();
        init();
    }

    @NotNull
    public String getReleaseName() {
        return versionField.getText().trim();
    }

    @NotNull
    public List<GitflowReleaseFiles.Rewrite> getVersionFileRewrites() {
        return updateVersionFiles.isSelected() ? rewrites : Collections.emptyList();
    }

    @Nullable
    @Override
    public JComponent getPreferredFocusedComponent() {
        return versionField;
    }

    private void fillBumpOptions() {
        bumpCombo.removeAllItems();
        GitflowSemanticVersion latest = context.getLatestVersion();
        bumpCombo.addItem(new BumpOption("Manual", GitflowSemanticVersion.Bump.NONE));
        if (latest != null) {
            bumpCombo.addItem(new BumpOption("Patch — " + latest.next(GitflowSemanticVersion.Bump.PATCH),
                    GitflowSemanticVersion.Bump.PATCH));
            bumpCombo.addItem(new BumpOption("Minor — " + latest.next(GitflowSemanticVersion.Bump.MINOR),
                    GitflowSemanticVersion.Bump.MINOR));
            bumpCombo.addItem(new BumpOption("Major — " + latest.next(GitflowSemanticVersion.Bump.MAJOR),
                    GitflowSemanticVersion.Bump.MAJOR));
            bumpCombo.setSelectedIndex(indexOf(context.getSuggestedBump()));
        }
    }

    private static int indexOf(@NotNull GitflowSemanticVersion.Bump bump) {
        switch (bump) {
            case PATCH:
                return 1;
            case MINOR:
                return 2;
            case MAJOR:
                return 3;
            case NONE:
            default:
                return 0;
        }
    }

    private void onBumpSelected() {
        if (updatingBump) {
            return;
        }
        BumpOption option = (BumpOption) bumpCombo.getSelectedItem();
        GitflowSemanticVersion latest = context.getLatestVersion();
        if (option == null || option.bump == GitflowSemanticVersion.Bump.NONE || latest == null) {
            return;
        }
        updatingVersion = true;
        versionField.setText(latest.next(option.bump).toString());
        updatingVersion = false;
        refreshPreview();
    }

    private void onVersionChanged() {
        if (updatingVersion) {
            return;
        }
        selectManualBump();
        refreshPreview();
    }

    private void selectManualBump() {
        if (updatingBump) {
            return;
        }
        updatingBump = true;
        bumpCombo.setSelectedIndex(0);
        updatingBump = false;
    }

    private void refreshPreview() {
        String version = getReleaseName();
        boolean semver = GitflowSemanticVersion.parse(version) != null;
        if (semver) {
            notesArea.setText(GitflowReleaseNotes.render(version, context.getCommits()));
            notesArea.setCaretPosition(0);
        } else {
            notesArea.setText("Enter a semantic version such as 1.5.0 to generate release notes.\n");
            notesArea.setCaretPosition(0);
        }

        rewrites = semver
                ? GitflowReleaseFiles.plan(candidates, version)
                : Collections.emptyList();

        if (rewrites.isEmpty()) {
            versionFilesLabel.setText(semver
                    ? "No supported version files found in the repository root."
                    : "");
            updateVersionFiles.setEnabled(false);
            updateVersionFiles.setSelected(false);
        } else {
            versionFilesLabel.setText(describeRewrites(rewrites));
            updateVersionFiles.setEnabled(true);
            if (!versionFilesInitialized) {
                updateVersionFiles.setSelected(true);
                versionFilesInitialized = true;
            }
        }
    }

    @NotNull
    private static String describeRewrites(@NotNull List<GitflowReleaseFiles.Rewrite> rewrites) {
        List<String> parts = new ArrayList<>(rewrites.size());
        for (GitflowReleaseFiles.Rewrite rewrite : rewrites) {
            parts.add(rewrite.getFileName() + " (" + rewrite.getOldVersion() + " → " + rewrite.getNewVersion() + ")");
        }
        return String.join(", ", parts);
    }

    @Override
    protected JComponent createCenterPanel() {
        JPanel root = new JPanel(new BorderLayout(0, JBUI.scale(8)));

        JBLabel latestLabel = new JBLabel(latestLabelText());
        FormBuilder form = FormBuilder.createFormBuilder()
                .addLabeledComponent("Release version:", versionField)
                .addLabeledComponent("Suggested bump:", bumpCombo)
                .addLabeledComponent("Latest release:", latestLabel);
        root.add(form.getPanel(), BorderLayout.NORTH);

        JBList<String> commitList = new JBList<>(commitItems());
        commitList.setVisibleRowCount(10);
        commitList.setCellRenderer(new DefaultListCellRenderer());

        notesArea.setEditable(false);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setRows(14);
        notesArea.setColumns(50);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Commits (" + context.getCommits().size() + ")", new JBScrollPane(commitList));
        tabs.addTab("Release notes", new JBScrollPane(notesArea));
        root.add(tabs, BorderLayout.CENTER);

        JPanel filesPanel = new JPanel(new BorderLayout(0, JBUI.scale(2)));
        versionFilesLabel.setForeground(JBColor.GRAY);
        updateVersionFiles.setEnabled(!rewrites.isEmpty());
        updateVersionFiles.setSelected(!rewrites.isEmpty());
        versionFilesInitialized = !rewrites.isEmpty();
        filesPanel.add(updateVersionFiles, BorderLayout.NORTH);
        filesPanel.add(versionFilesLabel, BorderLayout.CENTER);
        root.add(filesPanel, BorderLayout.SOUTH);

        root.setPreferredSize(new Dimension(760, 560));
        return root;
    }

    @NotNull
    private String latestLabelText() {
        if (context.getLatestTag() == null) {
            return "No semantic version tag found — showing the last " + context.getCommits().size() + " commits";
        }
        return context.getLatestTag() + " — " + context.getCommits().size() + " commits since, "
                + context.getSuggestionReason().toLowerCase();
    }

    @NotNull
    private String[] commitItems() {
        if (context.getCommits().isEmpty()) {
            return new String[]{"No commits since the last release"};
        }
        String[] items = new String[context.getCommits().size()];
        for (int i = 0; i < context.getCommits().size(); i++) {
            GitflowReleaseNotes.Commit commit = context.getCommits().get(i);
            StringBuilder text = new StringBuilder();
            if (!commit.getHash().isEmpty()) {
                text.append(commit.getHash()).append("  ");
            }
            text.append(commit.getSubject());
            items[i] = text.toString();
        }
        return items;
    }

    @Override
    protected ValidationInfo doValidate() {
        String version = getReleaseName();
        if (version.isEmpty()) {
            return new ValidationInfo("Enter a release version", versionField);
        }

        GitNewBranchNameValidator validator =
                GitNewBranchNameValidator.newInstance(Collections.singletonList(repository));
        if (!validator.checkInput(version)) {
            return new ValidationInfo(validator.getErrorText(version), versionField);
        }

        if (GitflowSemanticVersion.parse(version) == null) {
            return new ValidationInfo(
                    "Not a semantic version: release notes and version-file updates are skipped. Use e.g. 1.5.0.",
                    versionField).asWarning();
        }
        return null;
    }

    @Override
    protected Action[] createLeftSideActions() {
        DialogWrapperAction copy = new DialogWrapperAction("Copy Release Notes") {
            @Override
            protected void doAction(ActionEvent e) {
                CopyPasteManager.getInstance().setContents(new StringSelection(notesArea.getText()));
            }
        };
        return new Action[]{copy};
    }

    private static final class BumpOption {
        private final String label;
        private final GitflowSemanticVersion.Bump bump;

        BumpOption(@NotNull String label, @NotNull GitflowSemanticVersion.Bump bump) {
            this.label = label;
            this.bump = bump;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
