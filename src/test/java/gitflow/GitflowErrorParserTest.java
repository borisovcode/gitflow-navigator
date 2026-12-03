package gitflow;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class GitflowErrorParserTest {

    @Test
    public void explainsMissingCli() {
        String message = GitflowErrorParser.describe(List.of("git: 'flow' is not a git command. See 'git --help'."));
        assertTrue(message.contains("was not found"));
        assertTrue(message.contains("git-flow"));
    }

    @Test
    public void explainsUninitialisedRepository() {
        String message = GitflowErrorParser.describe(List.of("fatal: Not a gitflow-enabled repo yet. Please run \"git flow init\" first."));
        assertTrue(message.contains("not initialised for git-flow"));
        assertTrue(message.contains("Initialize Gitflow Repository"));
    }

    @Test
    public void explainsUnsupportedVersion() {
        String message = GitflowErrorParser.describe(List.of("Unsupported git flow version: 3.0"));
        assertTrue(message.contains("version is not supported"));
    }

    @Test
    public void explainsMergeConflicts() {
        String message = GitflowErrorParser.describe(List.of(
                "CONFLICT (content): Merge conflict in src/App.java",
                "Automatic merge failed; fix conflicts and then commit the result."));
        assertTrue(message.contains("conflicts"));
        assertTrue(message.contains("Resolve"));
    }

    @Test
    public void explainsDirtyWorkingTree() {
        String message = GitflowErrorParser.describe(List.of(
                "error: Your local changes to the following files would be overwritten by merge:"));
        assertTrue(message.contains("uncommitted changes"));
    }

    @Test
    public void explainsExistingBranch() {
        String message = GitflowErrorParser.describe(List.of("fatal: A branch named 'feature/login' already exists."));
        assertTrue(message.contains("already exists"));
    }

    @Test
    public void explainsMissingRemote() {
        String message = GitflowErrorParser.describe(List.of("fatal: No remote configured to list refs from."));
        assertTrue(message.contains("remote"));
    }

    @Test
    public void fallsBackToFirstMeaningfulLine() {
        String message = GitflowErrorParser.describe(List.of(
                "hint: some advice",
                "",
                "fatal: unable to lock the index"));
        assertTrue(message.endsWith("fatal: unable to lock the index"));
    }

    @Test
    public void returnsGenericMessageForEmptyOutput() {
        assertEquals("The git-flow command failed. See the Version Control console for details.",
                GitflowErrorParser.describe(List.of()));
    }
}
