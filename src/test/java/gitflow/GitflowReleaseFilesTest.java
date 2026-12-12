package gitflow;

import org.junit.Test;

import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class GitflowReleaseFilesTest {

    @Test
    public void plansRewritesForSupportedFiles() {
        GitflowReleaseFiles.Candidate packageJson = new GitflowReleaseFiles.Candidate(
                Paths.get("package.json"), "package.json", "{\n  \"version\": \"1.4.3\"\n}\n");
        GitflowReleaseFiles.Candidate readme = new GitflowReleaseFiles.Candidate(
                Paths.get("README.md"), "README.md", "version 1.4.3\n");

        List<GitflowReleaseFiles.Rewrite> rewrites =
                GitflowReleaseFiles.plan(Arrays.asList(packageJson, readme), "1.5.0");

        assertEquals(1, rewrites.size());
        assertEquals("package.json", rewrites.get(0).getFileName());
        assertEquals("1.4.3", rewrites.get(0).getOldVersion());
        assertEquals("1.5.0", rewrites.get(0).getNewVersion());
    }
}
