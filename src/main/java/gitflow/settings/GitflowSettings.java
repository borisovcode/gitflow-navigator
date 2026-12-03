package gitflow.settings;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import gitflow.DefaultOptions;
import gitflow.GitflowOptionsFactory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Gitflow Navigator options, stored per project in {@code .idea/gitflowNavigator.xml}.
 *
 * <p>Before 1.1 the options lived in {@link PropertiesComponent}, i.e. in {@code workspace.xml}:
 * they were not shared with the rest of the team and were lost when a project was re-imported.
 * The project-level state keeps them next to the project, so they can be committed and shared.</p>
 */
@Service(Service.Level.PROJECT)
@State(name = "GitflowNavigatorSettings", storages = @Storage("gitflowNavigator.xml"))
public final class GitflowSettings implements PersistentStateComponent<GitflowSettings.SettingsState> {

    /**
     * Serialized form. Keys are option ids such as {@code FEATURE_fetchFromOrigin}.
     */
    public static final class SettingsState {
        public Map<String, Boolean> activeOptions = new LinkedHashMap<>();
        public Map<String, String> textOptions = new LinkedHashMap<>();
    }

    private final Project project;
    private SettingsState state = new SettingsState();

    public GitflowSettings(@NotNull Project project) {
        this.project = project;
    }

    @NotNull
    public static GitflowSettings getInstance(@NotNull Project project) {
        return project.getService(GitflowSettings.class);
    }

    @NotNull
    @Override
    public SettingsState getState() {
        return state;
    }

    @Override
    public void loadState(@NotNull SettingsState state) {
        this.state = state;
    }

    /**
     * Called only when no {@code gitflowNavigator.xml} exists yet: copy the options that older
     * versions kept in {@link PropertiesComponent} so upgrading users keep their configuration.
     */
    @Override
    public void noStateLoaded() {
        PropertiesComponent properties = PropertiesComponent.getInstance(project);

        List<String> activeIds = new ArrayList<>();
        List<String> textIds = new ArrayList<>();
        for (List<Map<String, String>> options : GitflowOptionsFactory.getOptions().values()) {
            for (Map<String, String> option : options) {
                String optionId = option.get("id");
                if (optionId == null) {
                    continue;
                }
                activeIds.add(optionId);
                if (option.get("inputText") != null) {
                    textIds.add(optionId);
                }
            }
        }

        GitflowSettingsMigration.migrate(
                activeIds,
                textIds,
                key -> properties.isValueSet(key) ? properties.getBoolean(key, false) : null,
                properties::getValue,
                state.activeOptions,
                state.textOptions);
    }

    public boolean isActive(@NotNull String optionId) {
        return Boolean.TRUE.equals(state.activeOptions.get(optionId));
    }

    public void setActive(@NotNull String optionId, boolean value) {
        state.activeOptions.put(optionId, value);
    }

    /**
     * Returns the configured text for an option, falling back to its default.
     */
    @Nullable
    public String getText(@NotNull String optionId) {
        String value = state.textOptions.get(optionId);
        return value != null ? value : DefaultOptions.getOption(optionId);
    }

    public void setText(@NotNull String optionId, @Nullable String value) {
        if (value == null) {
            state.textOptions.remove(optionId);
        } else {
            state.textOptions.put(optionId, value);
        }
    }
}
