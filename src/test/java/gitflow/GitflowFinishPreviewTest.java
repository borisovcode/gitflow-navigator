package gitflow;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GitflowFinishPreviewTest {

    @Test
    public void featureMergesIntoDevelopAndDeletesBranch() {
        String text = GitflowFinishPreview.describe("Feature", "feature/login", "develop", "master", null, false);

        assertTrue(text.contains("merge 'feature/login' into 'develop'"));
        assertTrue(text.contains("delete the branch 'feature/login'"));
        assertFalse(text.contains("create the tag"));
    }

    @Test
    public void releaseMergesIntoBothBranchesAndTags() {
        String text = GitflowFinishPreview.describe("Release", "release/1.2.0", "develop", "master", "v1.2.0", false);

        assertTrue(text.contains("into 'master' and 'develop'"));
        assertTrue(text.contains("create the tag 'v1.2.0'"));
    }

    @Test
    public void releaseWithoutTagExplainsWhy() {
        String text = GitflowFinishPreview.describe("Release", "release/1.2.0", "develop", "master", null, false);

        assertTrue(text.contains("not create a tag"));
    }

    @Test
    public void keptBranchIsNotReportedAsDeleted() {
        String text = GitflowFinishPreview.describe("Hotfix", "hotfix/1.2.1", "develop", "master", "1.2.1", true);

        assertTrue(text.contains("keep the branch 'hotfix/1.2.1'"));
        assertFalse(text.contains("delete the branch"));
    }

    @Test
    public void mentionsHowToRestoreTheBranch() {
        String text = GitflowFinishPreview.describe("Bugfix", "bugfix/crash", "develop", "master", null, false);

        assertTrue(text.contains("Restore Finished Branch"));
    }
}
