package gitflow;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses conventional commits and renders a Markdown release-notes section.
 *
 * <p>The class has no IntelliJ Platform dependencies so the text that the
 * release cockpit shows can be unit-tested without launching an IDE.</p>
 */
public final class GitflowReleaseNotes {

    /** Separator between the short hash and the subject in {@code git log} output. */
    public static final char FIELD_SEPARATOR = '\u001f';

    private static final Pattern CONVENTIONAL =
            Pattern.compile("^([a-zA-Z]+)(?:\\(([^)]+)\\))?(!)?:\\s*(.+)$");

    private static final Map<String, String> GROUPS = new LinkedHashMap<>();

    static {
        GROUPS.put("feat", "Features");
        GROUPS.put("fix", "Bug Fixes");
        GROUPS.put("perf", "Performance");
        GROUPS.put("refactor", "Refactoring");
        GROUPS.put("docs", "Documentation");
        GROUPS.put("test", "Tests");
        GROUPS.put("build", "Build & CI");
        GROUPS.put("ci", "Build & CI");
        GROUPS.put("chore", "Other Changes");
        GROUPS.put("style", "Other Changes");
        GROUPS.put("revert", "Other Changes");
    }

    private static final String OTHER_GROUP = "Other Changes";

    private GitflowReleaseNotes() {
    }

    public static final class Commit {
        private final String hash;
        private final String subject;
        private final String type;
        private final String scope;
        private final String description;
        private final boolean breaking;

        Commit(@NotNull String hash,
               @NotNull String subject,
               @Nullable String type,
               @Nullable String scope,
               @NotNull String description,
               boolean breaking) {
            this.hash = hash;
            this.subject = subject;
            this.type = type;
            this.scope = scope;
            this.description = description;
            this.breaking = breaking;
        }

        @NotNull
        public String getHash() {
            return hash;
        }

        @NotNull
        public String getSubject() {
            return subject;
        }

        @Nullable
        public String getType() {
            return type;
        }

        @Nullable
        public String getScope() {
            return scope;
        }

        @NotNull
        public String getDescription() {
            return description;
        }

        public boolean isBreaking() {
            return breaking;
        }
    }

    /**
     * Parses the output of {@code git log --pretty=format:%h%x1f%s}.
     * Lines without the separator are treated as subjects without a hash, which
     * keeps the method useful for tests and for truncated output.
     */
    @NotNull
    public static List<Commit> parseLog(@Nullable List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return Collections.emptyList();
        }
        List<Commit> commits = new ArrayList<>(lines.size());
        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            int separator = line.indexOf(FIELD_SEPARATOR);
            if (separator < 0) {
                commits.add(parse("", line.trim()));
            } else {
                commits.add(parse(line.substring(0, separator).trim(), line.substring(separator + 1).trim()));
            }
        }
        return commits;
    }

    @NotNull
    public static Commit parse(@NotNull String hash, @NotNull String subject) {
        boolean breakingPrefix = subject.toUpperCase(Locale.ROOT).startsWith("BREAKING CHANGE");
        Matcher matcher = CONVENTIONAL.matcher(subject);
        if (!matcher.matches()) {
            return new Commit(hash, subject, null, null, subject, breakingPrefix);
        }

        String type = matcher.group(1).toLowerCase(Locale.ROOT);
        String scope = matcher.group(2);
        boolean breaking = matcher.group(3) != null || breakingPrefix;
        String description = matcher.group(4).trim();
        return new Commit(hash, subject, type, scope, description, breaking);
    }

    /**
     * Suggests the next version bump: a breaking change is major, a feature is
     * minor, and everything else is a patch.
     */
    @NotNull
    public static GitflowSemanticVersion.Bump suggestBump(@NotNull List<Commit> commits) {
        boolean hasFeature = false;
        for (Commit commit : commits) {
            if (commit.isBreaking()) {
                return GitflowSemanticVersion.Bump.MAJOR;
            }
            if ("feat".equals(commit.getType())) {
                hasFeature = true;
            }
        }
        return hasFeature ? GitflowSemanticVersion.Bump.MINOR : GitflowSemanticVersion.Bump.PATCH;
    }

    /**
     * Renders release notes as Markdown. The output is deterministic: no dates
     * or links are added, so it can be compared in tests and copied as-is into a
     * GitHub release or a CHANGELOG entry.
     */
    @NotNull
    public static String render(@NotNull String version, @NotNull List<Commit> commits) {
        StringBuilder text = new StringBuilder("## ").append(version).append('\n');
        if (commits.isEmpty()) {
            return text.append("\nNo changes since the last release.\n").toString();
        }

        List<Commit> breaking = new ArrayList<>();
        Map<String, List<Commit>> groups = new LinkedHashMap<>();
        for (Commit commit : commits) {
            if (commit.isBreaking()) {
                breaking.add(commit);
                continue;
            }
            String group = groupFor(commit.getType());
            groups.computeIfAbsent(group, key -> new ArrayList<>()).add(commit);
        }

        if (!breaking.isEmpty()) {
            appendSection(text, "Breaking Changes", breaking);
        }
        for (String group : new LinkedHashSet<>(GROUPS.values())) {
            appendSection(text, group, groups.getOrDefault(group, Collections.emptyList()));
        }
        return text.toString();
    }

    private static void appendSection(@NotNull StringBuilder text,
                                      @NotNull String title,
                                      @NotNull List<Commit> commits) {
        if (commits.isEmpty()) {
            return;
        }
        text.append("\n### ").append(title).append('\n');
        for (Commit commit : commits) {
            text.append("- ");
            if (commit.getScope() != null && !commit.getScope().isEmpty()) {
                text.append("**").append(commit.getScope()).append(":** ");
            }
            text.append(commit.getDescription());
            if (!commit.getHash().isEmpty()) {
                text.append(" (`").append(commit.getHash()).append("`)");
            }
            text.append('\n');
        }
    }

    @NotNull
    private static String groupFor(@Nullable String type) {
        if (type == null) {
            return OTHER_GROUP;
        }
        return GROUPS.getOrDefault(type, OTHER_GROUP);
    }
}
