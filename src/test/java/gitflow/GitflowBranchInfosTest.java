package gitflow;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class GitflowBranchInfosTest {

    @Test
    public void parsesForEachRefOutput() {
        Map<String, GitflowBranchInfo> infos = GitflowBranchInfos.parseForEachRef(Arrays.asList(
                "feature/login\t1700000000\torigin/feature/login\t[ahead 2, behind 1]",
                "feature/other\t1800000000\t\t",
                null,
                "broken-line"
        ));

        assertEquals(2, infos.size());
        GitflowBranchInfo login = infos.get("feature/login");
        assertEquals(1700000000L, login.getLastCommit());
        assertEquals("origin/feature/login", login.getUpstream());
        assertEquals(2, login.getAhead());
        assertEquals(1, login.getBehind());

        GitflowBranchInfo other = infos.get("feature/other");
        assertEquals(1800000000L, other.getLastCommit());
        assertNull(other.getUpstream());
        assertFalse(other.isTracked());
    }

    @Test
    public void handlesEmptyAndNullMetadata() {
        assertTrue(GitflowBranchInfos.parseForEachRef(null).isEmpty());
        assertTrue(GitflowBranchInfos.parseForEachRef(Collections.emptyList()).isEmpty());
        assertTrue(GitflowBranchInfos.parseRefNames(null).isEmpty());
    }

    @Test
    public void parsesMergedRefNames() {
        Set<String> names = GitflowBranchInfos.parseRefNames(Arrays.asList(
                "feature/login",
                "feature/other",
                "",
                "  bugfix/fix  "
        ));

        assertEquals(new HashSet<>(Arrays.asList("feature/login", "feature/other", "bugfix/fix")), names);
    }

    @Test
    public void appliesMergedState() {
        Map<String, GitflowBranchInfo> infos = GitflowBranchInfos.parseForEachRef(Arrays.asList(
                "feature/login\t1700000000\t\t",
                "feature/other\t1800000000\t\t"
        ));
        Map<String, GitflowBranchInfo> merged = GitflowBranchInfos.applyMerged(
                infos,
                Collections.singleton("feature/login"),
                Collections.singleton("feature/other"));

        assertTrue(merged.get("feature/login").isMergedIntoDevelop());
        assertFalse(merged.get("feature/login").isMergedIntoMaster());
        assertFalse(merged.get("feature/other").isMergedIntoDevelop());
        assertTrue(merged.get("feature/other").isMergedIntoMaster());
    }

    @Test
    public void sortsBranchesByLastCommitNewestFirst() {
        Map<String, GitflowBranchInfo> infos = GitflowBranchInfos.parseForEachRef(Arrays.asList(
                "feature/old\t100\t\t",
                "feature/new\t300\t\t",
                "feature/middle\t200\t\t"
        ));

        List<String> sorted = GitflowBranchInfos.sortByLastCommitDescending(
                Arrays.asList("feature/old", "feature/new", "feature/middle"), infos);

        assertEquals(Arrays.asList("feature/new", "feature/middle", "feature/old"), sorted);
    }

    @Test
    public void putsBranchesWithoutMetadataLast() {
        Map<String, GitflowBranchInfo> infos = new HashMap<>();
        infos.put("feature/known", new GitflowBranchInfo("feature/known", 100L, null, 0, 0, false, false));
        infos.put("feature/unknown", new GitflowBranchInfo("feature/unknown", 0L, null, 0, 0, false, false));

        List<String> sorted = GitflowBranchInfos.sortByLastCommitDescending(
                Arrays.asList("feature/unknown", "feature/known"), infos);

        assertEquals(Arrays.asList("feature/known", "feature/unknown"), sorted);
    }

    @Test
    public void tiesAreSortedByName() {
        Map<String, GitflowBranchInfo> infos = new HashMap<>();
        infos.put("feature/b", new GitflowBranchInfo("feature/b", 100L, null, 0, 0, false, false));
        infos.put("feature/a", new GitflowBranchInfo("feature/a", 100L, null, 0, 0, false, false));

        List<String> sorted = GitflowBranchInfos.sortByLastCommitDescending(
                Arrays.asList("feature/b", "feature/a"), infos);

        assertEquals(Arrays.asList("feature/a", "feature/b"), sorted);
    }
}
