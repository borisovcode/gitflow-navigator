package gitflow;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

/**
 * Immutable input for the release cockpit: the last known release tag, the
 * commits that are not part of it yet, and the version that the commit history
 * suggests.
 */
public final class GitflowReleaseContext {

    private final String latestTag;
    private final GitflowSemanticVersion latestVersion;
    private final List<GitflowReleaseNotes.Commit> commits;

    public GitflowReleaseContext(@Nullable String latestTag,
                                 @Nullable GitflowSemanticVersion latestVersion,
                                 @NotNull List<GitflowReleaseNotes.Commit> commits) {
        this.latestTag = latestTag;
        this.latestVersion = latestVersion;
        this.commits = commits;
    }

    @NotNull
    public static GitflowReleaseContext empty() {
        return new GitflowReleaseContext(null, null, Collections.emptyList());
    }

    @Nullable
    public String getLatestTag() {
        return latestTag;
    }

    @Nullable
    public GitflowSemanticVersion getLatestVersion() {
        return latestVersion;
    }

    @NotNull
    public List<GitflowReleaseNotes.Commit> getCommits() {
        return commits;
    }

    @NotNull
    public GitflowSemanticVersion.Bump getSuggestedBump() {
        return GitflowReleaseNotes.suggestBump(commits);
    }

    /**
     * The next version for this release. Without a previous tag the cockpit
     * proposes {@code 1.0.0}, which is still editable by the user.
     */
    @NotNull
    public GitflowSemanticVersion getSuggestedVersion() {
        if (latestVersion == null) {
            return new GitflowSemanticVersion(1, 0, 0);
        }
        return latestVersion.next(getSuggestedBump());
    }

    /**
     * The reason shown next to the suggested version, e.g.
     * {@code "Minor — new features"}.
     */
    @NotNull
    public String getSuggestionReason() {
        if (latestVersion == null) {
            return "First release";
        }
        switch (getSuggestedBump()) {
            case MAJOR:
                return "Major — breaking changes";
            case MINOR:
                return "Minor — new features";
            case PATCH:
            default:
                return "Patch — fixes and maintenance";
        }
    }
}
