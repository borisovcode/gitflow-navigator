package gitflow;

import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertEquals;

public class GitflowReleaseContextTest {

    @Test
    public void proposesAPatchAfterFixes() {
        GitflowReleaseContext context = new GitflowReleaseContext("v1.4.3",
                new GitflowSemanticVersion(1, 4, 3),
                Collections.singletonList(GitflowReleaseNotes.parse("a", "fix: bug")));

        assertEquals("1.4.4", context.getSuggestedVersion().toString());
        assertEquals(GitflowSemanticVersion.Bump.PATCH, context.getSuggestedBump());
    }

    @Test
    public void proposesAMinorAfterFeatures() {
        GitflowReleaseContext context = new GitflowReleaseContext("v1.4.3",
                new GitflowSemanticVersion(1, 4, 3),
                Collections.singletonList(GitflowReleaseNotes.parse("a", "feat: new thing")));

        assertEquals("1.5.0", context.getSuggestedVersion().toString());
        assertEquals("Minor — new features", context.getSuggestionReason());
    }

    @Test
    public void proposesAMajorAfterBreakingChanges() {
        GitflowReleaseContext context = new GitflowReleaseContext("1.4.3",
                new GitflowSemanticVersion(1, 4, 3),
                Collections.singletonList(GitflowReleaseNotes.parse("a", "feat!: new API")));

        assertEquals("2.0.0", context.getSuggestedVersion().toString());
        assertEquals("Major — breaking changes", context.getSuggestionReason());
    }

    @Test
    public void proposesTheFirstReleaseWithoutTags() {
        GitflowReleaseContext context = GitflowReleaseContext.empty();

        assertEquals("1.0.0", context.getSuggestedVersion().toString());
        assertEquals("First release", context.getSuggestionReason());
    }
}
