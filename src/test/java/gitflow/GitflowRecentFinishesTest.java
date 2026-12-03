package gitflow;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class GitflowRecentFinishesTest {

    private static GitflowRecentFinishes.Entry entry(String branch, String revision) {
        return new GitflowRecentFinishes.Entry(branch, revision, 0L);
    }

    @Test
    public void newestEntryGoesFirst() {
        List<GitflowRecentFinishes.Entry> entries = new ArrayList<>();
        GitflowRecentFinishes.addEntry(entries, entry("feature/a", "111"), 10);
        GitflowRecentFinishes.addEntry(entries, entry("feature/b", "222"), 10);

        assertEquals("feature/b", entries.get(0).branchName);
        assertEquals("feature/a", entries.get(1).branchName);
    }

    @Test
    public void repeatedBranchReplacesEarlierEntry() {
        List<GitflowRecentFinishes.Entry> entries = new ArrayList<>();
        GitflowRecentFinishes.addEntry(entries, entry("feature/a", "111"), 10);
        GitflowRecentFinishes.addEntry(entries, entry("feature/b", "222"), 10);
        GitflowRecentFinishes.addEntry(entries, entry("feature/a", "333"), 10);

        assertEquals(2, entries.size());
        assertEquals("feature/a", entries.get(0).branchName);
        assertEquals("333", entries.get(0).revision);
    }

    @Test
    public void listIsBounded() {
        List<GitflowRecentFinishes.Entry> entries = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            GitflowRecentFinishes.addEntry(entries, entry("feature/" + i, "sha" + i), 10);
        }

        assertEquals(10, entries.size());
        assertEquals("feature/14", entries.get(0).branchName);
    }
}
