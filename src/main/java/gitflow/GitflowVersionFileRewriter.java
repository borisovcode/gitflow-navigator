package gitflow;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Rewrites the version in common project files without touching formatting.
 *
 * <p>The rewriter is deliberately conservative: it changes exactly one version
 * field per file and only for well-known layouts. When a file does not match a
 * known layout, {@link #rewrite(String, String, String)} returns {@code null}
 * and the cockpit simply does not offer to update that file.</p>
 */
public final class GitflowVersionFileRewriter {

    private static final List<String> SUPPORTED = Collections.unmodifiableList(Arrays.asList(
            "package.json",
            "composer.json",
            "gradle.properties",
            "build.gradle",
            "build.gradle.kts",
            "pom.xml",
            "Cargo.toml",
            "pyproject.toml",
            "Chart.yaml"
    ));

    private static final Pattern JSON_VERSION =
            Pattern.compile("(\"version\"\\s*:\\s*\")([^\"]*)(\")");

    private static final Pattern GRADLE_PROPERTIES_VERSION =
            Pattern.compile("(?m)^(\\s*version\\s*=\\s*)([^\\s#]+)(.*)$");

    private static final Pattern GRADLE_ASSIGNED_VERSION =
            Pattern.compile("(?m)^(\\s*version\\s*=\\s*['\"])([^'\"]+)(['\"])");

    private static final Pattern GRADLE_CALL_VERSION =
            Pattern.compile("(?m)^(\\s*version\\s+['\"])([^'\"]+)(['\"])");

    private static final Pattern MAVEN_PROJECT_VERSION = Pattern.compile(
            "(?s)(<artifactId>[^<]*</artifactId>\\s*<version>)([^<]*)(</version>)");

    private static final Pattern[] MAVEN_IGNORED_REGIONS = {
            Pattern.compile("(?s)<!--.*?-->"),
            Pattern.compile("(?s)<parent\\b.*?</parent>"),
            Pattern.compile("(?s)<dependencies\\b.*?</dependencies>"),
            Pattern.compile("(?s)<dependencyManagement\\b.*?</dependencyManagement>"),
            Pattern.compile("(?s)<build\\b.*?</build>"),
            Pattern.compile("(?s)<profiles\\b.*?</profiles>"),
            Pattern.compile("(?s)<reporting\\b.*?</reporting>"),
            Pattern.compile("(?s)<pluginRepositories\\b.*?</pluginRepositories>"),
            Pattern.compile("(?s)<repositories\\b.*?</repositories>")
    };

    private static final Pattern CARGO_VERSION = Pattern.compile(
            "(?ms)^(\\[package\\]\\s*(?:(?!^\\[).)*?^version\\s*=\\s*\")([^\"]*)(\")");

    private static final Pattern TOML_VERSION =
            Pattern.compile("(?m)^(\\s*version\\s*=\\s*\")([^\"]*)(\")");

    private static final Pattern CHART_VERSION =
            Pattern.compile("(?m)^(version:\\s*)([^\\s#]+)(.*)$");

    private GitflowVersionFileRewriter() {
    }

    @NotNull
    public static List<String> supportedFileNames() {
        return SUPPORTED;
    }

    public static boolean isSupported(@NotNull String fileName) {
        return SUPPORTED.contains(fileName);
    }

    public static final class Result {
        private final String oldVersion;
        private final String content;

        Result(@NotNull String oldVersion, @NotNull String content) {
            this.oldVersion = oldVersion;
            this.content = content;
        }

        @NotNull
        public String getOldVersion() {
            return oldVersion;
        }

        @NotNull
        public String getContent() {
            return content;
        }
    }

    @Nullable
    public static Result rewrite(@NotNull String fileName,
                                 @NotNull String content,
                                 @NotNull String newVersion) {
        if ("pom.xml".equalsIgnoreCase(fileName)) {
            return rewriteMaven(content, newVersion);
        }

        Pattern pattern = patternFor(fileName);
        if (pattern == null) {
            return null;
        }
        Result result = rewriteWith(pattern, content, newVersion);
        if (result == null && "build.gradle".equalsIgnoreCase(fileName)) {
            result = rewriteGroovyCall(content, newVersion);
        }
        return result;
    }

    @Nullable
    private static Result rewriteMaven(@NotNull String content, @NotNull String newVersion) {
        String masked = content;
        for (Pattern region : MAVEN_IGNORED_REGIONS) {
            masked = mask(masked, region);
        }
        Matcher matcher = MAVEN_PROJECT_VERSION.matcher(masked);
        if (!matcher.find()) {
            return null;
        }
        return replaceVersion(content, matcher, newVersion);
    }

    @NotNull
    private static String mask(@NotNull String content, @NotNull Pattern region) {
        Matcher matcher = region.matcher(content);
        if (!matcher.find()) {
            return content;
        }
        char[] chars = content.toCharArray();
        do {
            for (int i = matcher.start(); i < matcher.end(); i++) {
                if (chars[i] != '\n' && chars[i] != '\r') {
                    chars[i] = ' ';
                }
            }
        } while (matcher.find());
        return new String(chars);
    }

    @Nullable
    private static Result rewriteWith(@NotNull Pattern pattern,
                                      @NotNull String content,
                                      @NotNull String newVersion) {
        Matcher matcher = pattern.matcher(content);
        if (!matcher.find()) {
            return null;
        }
        return replaceVersion(content, matcher, newVersion);
    }

    @NotNull
    private static Result replaceVersion(@NotNull String content,
                                         @NotNull Matcher matcher,
                                         @NotNull String newVersion) {
        String oldVersion = matcher.group(2);
        String updated = content.substring(0, matcher.start(2)) + newVersion + content.substring(matcher.end(2));
        return new Result(oldVersion, updated);
    }

    @Nullable
    private static Pattern patternFor(@NotNull String fileName) {
        String name = fileName.toLowerCase(Locale.ROOT);
        switch (name) {
            case "package.json":
            case "composer.json":
                return JSON_VERSION;
            case "gradle.properties":
                return GRADLE_PROPERTIES_VERSION;
            case "build.gradle":
            case "build.gradle.kts":
                return GRADLE_ASSIGNED_VERSION;
            case "cargo.toml":
                return CARGO_VERSION;
            case "pyproject.toml":
                return TOML_VERSION;
            case "chart.yaml":
                return CHART_VERSION;
            default:
                return null;
        }
    }

    /**
     * Handles the Groovy {@code version '1.2.3'} form, which is common in
     * legacy {@code build.gradle} files and is not matched by
     * {@link #GRADLE_ASSIGNED_VERSION}.
     */
    @Nullable
    static Result rewriteGroovyCall(@NotNull String content, @NotNull String newVersion) {
        Matcher matcher = GRADLE_CALL_VERSION.matcher(content);
        if (!matcher.find()) {
            return null;
        }
        String oldVersion = matcher.group(2);
        String updated = content.substring(0, matcher.start(2)) + newVersion + content.substring(matcher.end(2));
        return new Result(oldVersion, updated);
    }
}
