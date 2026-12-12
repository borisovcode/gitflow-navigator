package gitflow;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class GitflowSemanticVersionTest {

    @Test
    public void parsesCommonTagPrefixes() {
        assertEquals(new GitflowSemanticVersion(1, 4, 3), GitflowSemanticVersion.parse("1.4.3"));
        assertEquals(new GitflowSemanticVersion(1, 4, 3), GitflowSemanticVersion.parse("v1.4.3"));
        assertEquals(new GitflowSemanticVersion(1, 4, 3), GitflowSemanticVersion.parse("release/1.4.3"));
        assertEquals(new GitflowSemanticVersion(1, 4, 3), GitflowSemanticVersion.parse("1.4.3-rc.1"));
        assertEquals(new GitflowSemanticVersion(1, 4, 3), GitflowSemanticVersion.parse("v1.4.3+build.5"));
    }

    @Test
    public void rejectsNonSemanticTags() {
        assertNull(GitflowSemanticVersion.parse(null));
        assertNull(GitflowSemanticVersion.parse(""));
        assertNull(GitflowSemanticVersion.parse("1.4"));
        assertNull(GitflowSemanticVersion.parse("2026.1"));
        assertNull(GitflowSemanticVersion.parse("1.4.3.4"));
        assertNull(GitflowSemanticVersion.parse("feature/login"));
    }

    @Test
    public void comparesByNumberNotByText() {
        assertTrue(GitflowSemanticVersion.parse("1.10.0")
                .compareTo(GitflowSemanticVersion.parse("1.9.9")) > 0);
        assertTrue(GitflowSemanticVersion.parse("2.0.0")
                .compareTo(GitflowSemanticVersion.parse("1.99.99")) > 0);
        assertEquals(0, GitflowSemanticVersion.parse("1.4.3")
                .compareTo(GitflowSemanticVersion.parse("v1.4.3")));
    }

    @Test
    public void computesNextVersions() {
        GitflowSemanticVersion version = new GitflowSemanticVersion(1, 4, 3);
        assertEquals("1.4.3", version.next(GitflowSemanticVersion.Bump.NONE).toString());
        assertEquals("1.4.4", version.next(GitflowSemanticVersion.Bump.PATCH).toString());
        assertEquals("1.5.0", version.next(GitflowSemanticVersion.Bump.MINOR).toString());
        assertEquals("2.0.0", version.next(GitflowSemanticVersion.Bump.MAJOR).toString());
    }
}
