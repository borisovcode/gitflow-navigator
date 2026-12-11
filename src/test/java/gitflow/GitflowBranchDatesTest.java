package gitflow;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GitflowBranchDatesTest {

    @Test
    public void parsesForEachRefOutput() {
        Map<String, Long> dates = GitflowBranchDates.parseForEachRef(Arrays.asList(
                "feature/login\t1700000000",
                "release/1.0\t1800000000",
                null,
                "broken-line",
                "feature/empty\t",
                "feature/bad\tnot-a-number"
        ));

        assertEquals(2, dates.size());
        assertEquals(Long.valueOf(1700000000L), dates.get("feature/login"));
        assertEquals(Long.valueOf(1800000000L), dates.get("release/1.0"));
    }

    @Test
    public void handlesEmptyAndNullForEachRefOutput() {
        assertTrue(GitflowBranchDates.parseForEachRef(null).isEmpty());
        assertTrue(GitflowBranchDates.parseForEachRef(Collections.emptyList()).isEmpty());
    }

    @Test
    public void sortsBranchesByLastCommitNewestFirst() {
        Map<String, Long> dates = new HashMap<>();
        dates.put("feature/old", 100L);
        dates.put("feature/new", 300L);
        dates.put("feature/middle", 200L);

        List<String> sorted = GitflowBranchDates.sortByLastCommitDescending(
                Arrays.asList("feature/old", "feature/new", "feature/middle"), dates);

        assertEquals(Arrays.asList("feature/new", "feature/middle", "feature/old"), sorted);
    }

    @Test
    public void putsBranchesWithoutDatesLast() {
        Map<String, Long> dates = new HashMap<>();
        dates.put("feature/known", 100L);

        List<String> sorted = GitflowBranchDates.sortByLastCommitDescending(
                Arrays.asList("feature/unknown", "feature/known"), dates);

        assertEquals(Arrays.asList("feature/known", "feature/unknown"), sorted);
    }

    @Test
    public void tiesAreSortedByName() {
        Map<String, Long> dates = new HashMap<>();
        dates.put("feature/b", 100L);
        dates.put("feature/a", 100L);

        List<String> sorted = GitflowBranchDates.sortByLastCommitDescending(
                Arrays.asList("feature/b", "feature/a"), dates);

        assertEquals(Arrays.asList("feature/a", "feature/b"), sorted);
    }

    @Test
    public void withoutDatesFallsBackToNameOrder() {
        List<String> sorted = GitflowBranchDates.sortByLastCommitDescending(
                Arrays.asList("feature/b", "feature/a"), null);

        assertEquals(Arrays.asList("feature/a", "feature/b"), sorted);
        assertFalse(sorted.isEmpty());
    }
}
