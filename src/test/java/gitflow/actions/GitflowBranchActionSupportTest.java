package gitflow.actions;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class GitflowBranchActionSupportTest {

    @Test
    public void stripsFeaturePrefix() {
        assertEquals("login", GitflowBranchActionSupport.shortName("feature/login", "feature/"));
    }

    @Test
    public void stripsReleasePrefix() {
        assertEquals("1.0", GitflowBranchActionSupport.shortName("release/1.0", "release/"));
    }

    @Test
    public void rejectsBranchesWithoutPrefix() {
        assertNull(GitflowBranchActionSupport.shortName("main", "feature/"));
        assertNull(GitflowBranchActionSupport.shortName("feature/", "feature/"));
        assertNull(GitflowBranchActionSupport.shortName(null, "feature/"));
        assertNull(GitflowBranchActionSupport.shortName("feature/login", null));
    }
}
