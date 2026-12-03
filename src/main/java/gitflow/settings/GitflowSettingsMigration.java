package gitflow.settings;

import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Map;
import java.util.function.Function;

/**
 * Copies Gitflow Navigator options from the pre-1.1 storage ({@link com.intellij.ide.util.PropertiesComponent},
 * i.e. per-project {@code workspace.xml}) into {@link GitflowSettings}.
 *
 * <p>Values already present in the new state always win. While reading text options both the
 * {@code <id>_text} and the {@code <id>text} spellings are checked: older versions wrote with one
 * of them and read with the other (see {@code GitflowConfigurable} before 1.1), so either may be
 * present in an existing workspace.</p>
 */
public final class GitflowSettingsMigration {

    private GitflowSettingsMigration() {
    }

    /**
     * @param activeOptionIds ids of all options that have an on/off state
     * @param textOptionIds   ids of all options that have a text value
     * @param legacyFlag      returns the stored flag, or {@code null} when it was never set
     * @param legacyValue     returns the stored text, or {@code null} when it was never set
     * @param targetActive    map receiving the flags (not overwritten if a key already exists)
     * @param targetText      map receiving the texts (not overwritten if a key already exists)
     */
    public static void migrate(@NotNull Collection<String> activeOptionIds,
                               @NotNull Collection<String> textOptionIds,
                               @NotNull Function<String, Boolean> legacyFlag,
                               @NotNull Function<String, String> legacyValue,
                               @NotNull Map<String, Boolean> targetActive,
                               @NotNull Map<String, String> targetText) {
        for (String optionId : activeOptionIds) {
            if (targetActive.containsKey(optionId)) {
                continue;
            }
            Boolean value = legacyFlag.apply(optionId + "_active");
            if (value != null) {
                targetActive.put(optionId, value);
            }
        }

        for (String optionId : textOptionIds) {
            if (targetText.containsKey(optionId)) {
                continue;
            }
            String value = legacyValue.apply(optionId + "_text");
            if (value == null) {
                value = legacyValue.apply(optionId + "text");
            }
            if (value != null && !value.isEmpty()) {
                targetText.put(optionId, value);
            }
        }
    }
}
