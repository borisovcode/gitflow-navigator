package gitflow;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A small, dependency-free semantic version used by the release cockpit.
 *
 * <p>Tags often contain a prefix ({@code v1.4.3}, {@code release/1.4.3}), so
 * {@link #parse(String)} accepts any non-numeric prefix and ignores pre-release
 * and build metadata. Only {@code major.minor.patch} versions are recognised;
 * two-component tags such as {@code 2026.1} are intentionally left alone because
 * guessing the missing component would change what a release means.</p>
 */
public final class GitflowSemanticVersion implements Comparable<GitflowSemanticVersion> {

    private static final Pattern VERSION =
            Pattern.compile("^[^0-9]*(\\d+)\\.(\\d+)\\.(\\d+)(?:[-+].*)?$");

    public enum Bump {
        NONE,
        PATCH,
        MINOR,
        MAJOR
    }

    private final int major;
    private final int minor;
    private final int patch;

    public GitflowSemanticVersion(int major, int minor, int patch) {
        this.major = major;
        this.minor = minor;
        this.patch = patch;
    }

    @Nullable
    public static GitflowSemanticVersion parse(@Nullable String value) {
        if (value == null) {
            return null;
        }
        Matcher matcher = VERSION.matcher(value.trim());
        if (!matcher.matches()) {
            return null;
        }
        try {
            return new GitflowSemanticVersion(
                    Integer.parseInt(matcher.group(1)),
                    Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(3)));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public int getMajor() {
        return major;
    }

    public int getMinor() {
        return minor;
    }

    public int getPatch() {
        return patch;
    }

    @NotNull
    public GitflowSemanticVersion next(@NotNull Bump bump) {
        switch (bump) {
            case MAJOR:
                return new GitflowSemanticVersion(major + 1, 0, 0);
            case MINOR:
                return new GitflowSemanticVersion(major, minor + 1, 0);
            case PATCH:
                return new GitflowSemanticVersion(major, minor, patch + 1);
            case NONE:
            default:
                return this;
        }
    }

    @Override
    public int compareTo(@NotNull GitflowSemanticVersion other) {
        int byMajor = Integer.compare(major, other.major);
        if (byMajor != 0) {
            return byMajor;
        }
        int byMinor = Integer.compare(minor, other.minor);
        if (byMinor != 0) {
            return byMinor;
        }
        return Integer.compare(patch, other.patch);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GitflowSemanticVersion)) {
            return false;
        }
        GitflowSemanticVersion other = (GitflowSemanticVersion) o;
        return major == other.major && minor == other.minor && patch == other.patch;
    }

    @Override
    public int hashCode() {
        int result = major;
        result = 31 * result + minor;
        result = 31 * result + patch;
        return result;
    }

    @Override
    public String toString() {
        return major + "." + minor + "." + patch;
    }
}
