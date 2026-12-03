package gitflow.settings;

import org.junit.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class GitflowSettingsMigrationTest {

    private static final List<String> ACTIVE_IDS = List.of(
            "FEATURE_fetchFromOrigin", "FEATURE_pushOnFinish", "RELEASE_dontTag");
    private static final List<String> TEXT_IDS = List.of(
            "RELEASE_customTagCommitMessage", "HOTFIX_customHotfixCommitMessage");

    @Test
    public void copiesLegacyFlags() {
        Map<String, String> legacy = Map.of("FEATURE_fetchFromOrigin_active", "true");

        Map<String, Boolean> active = new LinkedHashMap<>();
        Map<String, String> text = new LinkedHashMap<>();
        GitflowSettingsMigration.migrate(ACTIVE_IDS, TEXT_IDS, readFlag(legacy), legacy::get, active, text);

        assertTrue(active.get("FEATURE_fetchFromOrigin"));
        assertNull(active.get("FEATURE_pushOnFinish"));
        assertTrue(text.isEmpty());
    }

    @Test
    public void readsTextWrittenUnderUnderscoreKey() {
        Map<String, String> legacy = Map.of("RELEASE_customTagCommitMessage_text", "Release %name%");

        Map<String, Boolean> active = new LinkedHashMap<>();
        Map<String, String> text = new LinkedHashMap<>();
        GitflowSettingsMigration.migrate(ACTIVE_IDS, TEXT_IDS, readFlag(legacy), legacy::get, active, text);

        assertEquals("Release %name%", text.get("RELEASE_customTagCommitMessage"));
    }

    @Test
    public void readsTextWrittenUnderLegacyKeyWithoutUnderscore() {
        Map<String, String> legacy = Map.of("HOTFIX_customHotfixCommitMessage" + "text", "Hotfix %name%");

        Map<String, Boolean> active = new LinkedHashMap<>();
        Map<String, String> text = new LinkedHashMap<>();
        GitflowSettingsMigration.migrate(ACTIVE_IDS, TEXT_IDS, readFlag(legacy), legacy::get, active, text);

        assertEquals("Hotfix %name%", text.get("HOTFIX_customHotfixCommitMessage"));
    }

    @Test
    public void stateWinsOverLegacyValues() {
        Map<String, String> legacy = Map.of(
                "FEATURE_fetchFromOrigin_active", "true",
                "RELEASE_customTagCommitMessage_text", "from workspace");

        Map<String, Boolean> active = new LinkedHashMap<>();
        active.put("FEATURE_fetchFromOrigin", false);
        Map<String, String> text = new LinkedHashMap<>();
        text.put("RELEASE_customTagCommitMessage", "from .idea");

        GitflowSettingsMigration.migrate(ACTIVE_IDS, TEXT_IDS, readFlag(legacy), legacy::get, active, text);

        assertFalse(active.get("FEATURE_fetchFromOrigin"));
        assertEquals("from .idea", text.get("RELEASE_customTagCommitMessage"));
    }

    @Test
    public void ignoresEmptyTextValues() {
        Map<String, String> legacy = Map.of("RELEASE_customTagCommitMessage_text", "");

        Map<String, Boolean> active = new LinkedHashMap<>();
        Map<String, String> text = new LinkedHashMap<>();
        GitflowSettingsMigration.migrate(ACTIVE_IDS, TEXT_IDS, readFlag(legacy), legacy::get, active, text);

        assertFalse(text.containsKey("RELEASE_customTagCommitMessage"));
    }

    private static java.util.function.Function<String, Boolean> readFlag(Map<String, String> legacy) {
        return key -> {
            String raw = legacy.get(key);
            return raw == null ? null : Boolean.parseBoolean(raw);
        };
    }

    @SuppressWarnings("unused")
    private static Map<String, String> legacy(String... pairs) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put(pairs[i], pairs[i + 1]);
        }
        return map;
    }
}
