package gitflow;

import com.intellij.openapi.options.Configurable;
import com.intellij.openapi.options.ConfigurationException;
import com.intellij.openapi.project.Project;
import gitflow.settings.GitflowSettings;
import gitflow.ui.GitflowOptionsForm;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;

/**
 * Settings page for Gitflow Navigator.
 *
 * <p>All values are read from and written to {@link GitflowSettings} (project-level state) through
 * a single pair of accessors, so the form, the "Apply" button and the command builder can never
 * disagree about which key holds a value.</p>
 *
 * @author Andreas Vogler (Andreas.Vogler@geneon.de)
 * @author Opher Vishnia (opherv@gmail.com)
 */
public class GitflowConfigurable implements Configurable {

    private final Project project;
    private final GitflowSettings settings;
    private final Map<Enum<GitflowOptionsFactory.TYPE>, ArrayList<Map<String, String>>> gitflowOptions;

    private GitflowOptionsForm gitflowOptionsForm;

    public GitflowConfigurable(Project project) {
        this.project = project;
        this.settings = GitflowSettings.getInstance(project);
        this.gitflowOptions = GitflowOptionsFactory.getOptions();
    }

    public static boolean isOptionActive(Project project, String optionId) {
        return GitflowSettings.getInstance(project).isActive(optionId);
    }

    public static String getOptionTextString(Project project, String optionId) {
        return GitflowSettings.getInstance(project).getText(optionId);
    }

    @Override
    public String getDisplayName() {
        return "Gitflow Navigator";
    }

    @Nullable
    @Override
    public String getHelpTopic() {
        return null;
    }

    @Nullable
    @Override
    public JComponent createComponent() {
        gitflowOptionsForm = new GitflowOptionsForm();
        return gitflowOptionsForm.getContentPane();
    }

    @Override
    public boolean isModified() {
        if (gitflowOptionsForm == null) {
            return false;
        }
        for (Enum<GitflowOptionsFactory.TYPE> type : GitflowOptionsFactory.TYPE.values()) {
            for (Map<String, String> optionMap : gitflowOptions.get(type)) {
                String optionId = GitflowOptionsFactory.getOptionId(type, optionMap.get("key"));

                if (gitflowOptionsForm.isOptionActive(optionId) != settings.isActive(optionId)) {
                    return true;
                }

                if (optionMap.get("inputText") != null
                        && !Objects.equals(gitflowOptionsForm.getOptionText(optionId), settings.getText(optionId))) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void apply() throws ConfigurationException {
        for (Enum<GitflowOptionsFactory.TYPE> type : GitflowOptionsFactory.TYPE.values()) {
            for (Map<String, String> optionMap : gitflowOptions.get(type)) {
                String optionId = GitflowOptionsFactory.getOptionId(type, optionMap.get("key"));

                settings.setActive(optionId, gitflowOptionsForm.isOptionActive(optionId));

                if (optionMap.get("inputText") != null) {
                    settings.setText(optionId, gitflowOptionsForm.getOptionText(optionId));
                }
            }
        }
    }

    @Override
    public void reset() {
        if (gitflowOptionsForm == null) {
            return;
        }
        for (Enum<GitflowOptionsFactory.TYPE> type : GitflowOptionsFactory.TYPE.values()) {
            for (Map<String, String> optionMap : gitflowOptions.get(type)) {
                String optionId = GitflowOptionsFactory.getOptionId(type, optionMap.get("key"));

                gitflowOptionsForm.setOptionActive(optionId, settings.isActive(optionId));

                if (optionMap.get("inputText") != null) {
                    String value = settings.getText(optionId);
                    gitflowOptionsForm.setOptionText(optionId,
                            value != null ? value : optionMap.get("inputText"));
                }
            }
        }
        gitflowOptionsForm.updateFormDisabledStatus();
    }

    @Override
    public void disposeUIResources() {
        gitflowOptionsForm = null;
    }
}
