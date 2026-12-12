package gitflow;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class GitflowReleaseNotesTest {

    @Test
    public void parsesConventionalCommits() {
        GitflowReleaseNotes.Commit feature = GitflowReleaseNotes.parse("abc1234", "feat(editor): add release cockpit");
        assertEquals("feat", feature.getType());
        assertEquals("editor", feature.getScope());
        assertEquals("add release cockpit", feature.getDescription());
        assertFalse(feature.isBreaking());

        GitflowReleaseNotes.Commit fix = GitflowReleaseNotes.parse("def5678", "fix: guard against null");
        assertEquals("fix", fix.getType());
        assertNull(fix.getScope());
        assertEquals("guard against null", fix.getDescription());
        assertFalse(fix.isBreaking());
    }

    @Test
    public void detectsBreakingChanges() {
        GitflowReleaseNotes.Commit bang = GitflowReleaseNotes.parse("abc1234", "feat(api)!: drop the old endpoint");
        assertEquals("feat", bang.getType());
        assertTrue(bang.isBreaking());

        GitflowReleaseNotes.Commit prefix = GitflowReleaseNotes.parse("abc1234", "BREAKING CHANGE: drop the old endpoint");
        assertNull(prefix.getType());
        assertTrue(prefix.isBreaking());
    }

    @Test
    public void keepsNonConventionalSubjects() {
        GitflowReleaseNotes.Commit commit = GitflowReleaseNotes.parse("abc1234", "Update README");
        assertNull(commit.getType());
        assertEquals("Update README", commit.getDescription());
        assertFalse(commit.isBreaking());
    }

    @Test
    public void parsesGitLogOutput() {
        List<GitflowReleaseNotes.Commit> commits = GitflowReleaseNotes.parseLog(Arrays.asList(
                "abc1234" + GitflowReleaseNotes.FIELD_SEPARATOR + "feat: one",
                "def5678" + GitflowReleaseNotes.FIELD_SEPARATOR + "fix: two",
                "subject-without-hash",
                null,
                ""
        ));

        assertEquals(3, commits.size());
        assertEquals("abc1234", commits.get(0).getHash());
        assertEquals("feat", commits.get(0).getType());
        assertEquals("", commits.get(2).getHash());
        assertEquals("subject-without-hash", commits.get(2).getSubject());
    }

    @Test
    public void suggestsTheNextBump() {
        assertEquals(GitflowSemanticVersion.Bump.PATCH,
                GitflowReleaseNotes.suggestBump(Collections.emptyList()));
        assertEquals(GitflowSemanticVersion.Bump.PATCH, GitflowReleaseNotes.suggestBump(Collections.singletonList(
                GitflowReleaseNotes.parse("a", "fix: bug"))));
        assertEquals(GitflowSemanticVersion.Bump.MINOR, GitflowReleaseNotes.suggestBump(Arrays.asList(
                GitflowReleaseNotes.parse("a", "fix: bug"),
                GitflowReleaseNotes.parse("b", "feat: new thing"))));
        assertEquals(GitflowSemanticVersion.Bump.MAJOR, GitflowReleaseNotes.suggestBump(Arrays.asList(
                GitflowReleaseNotes.parse("a", "feat: new thing"),
                GitflowReleaseNotes.parse("b", "feat(api)!: break it"))));
    }

    @Test
    public void rendersGroupedReleaseNotes() {
        List<GitflowReleaseNotes.Commit> commits = Arrays.asList(
                GitflowReleaseNotes.parse("abc1234", "fix: stop the crash"),
                GitflowReleaseNotes.parse("def5678", "feat(editor): add cockpit"),
                GitflowReleaseNotes.parse("aaa1111", "feat(api)!: drop v1"),
                GitflowReleaseNotes.parse("bbb2222", "chore: bump deps"),
                GitflowReleaseNotes.parse("ccc3333", "Update README")
        );

        String notes = GitflowReleaseNotes.render("2.0.0", commits);

        assertTrue(notes.startsWith("## 2.0.0\n"));
        assertTrue(notes.contains("### Breaking Changes\n- **api:** drop v1 (`aaa1111`)"));
        assertTrue(notes.contains("### Features\n- **editor:** add cockpit (`def5678`)"));
        assertTrue(notes.contains("### Bug Fixes\n- stop the crash (`abc1234`)"));
        assertTrue(notes.contains("### Other Changes\n- bump deps (`bbb2222`)\n- Update README (`ccc3333`)"));
        assertTrue(notes.indexOf("### Breaking Changes") < notes.indexOf("### Features"));
        assertTrue(notes.indexOf("### Features") < notes.indexOf("### Bug Fixes"));
    }

    @Test
    public void rendersAnEmptyHistory() {
        String notes = GitflowReleaseNotes.render("1.0.0", Collections.emptyList());
        assertEquals("## 1.0.0\n\nNo changes since the last release.\n", notes);
    }
}
