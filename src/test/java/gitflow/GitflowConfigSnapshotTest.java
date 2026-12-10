package gitflow;

import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class GitflowConfigSnapshotTest {

    private static Map<String, List<String>> config(String... keyValues) {
        Map<String, List<String>> result = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            result.put(keyValues[i], Collections.singletonList(keyValues[i + 1]));
        }
        return result;
    }

    private static Map<String, List<String>> avhConfig() {
        return config(
                GitflowConfigUtil.BRANCH_MASTER, "main",
                GitflowConfigUtil.BRANCH_DEVELOP, "develop",
                GitflowConfigUtil.PREFIX_FEATURE, "feature/",
                GitflowConfigUtil.PREFIX_RELEASE, "release/",
                GitflowConfigUtil.PREFIX_HOTFIX, "hotfix/",
                GitflowConfigUtil.PREFIX_BUGFIX, "bugfix/",
                GitflowConfigUtil.PREFIX_SUPPORT, "support/",
                GitflowConfigUtil.PREFIX_VERSIONTAG, "v"
        );
    }

    private static Map<String, List<String>> nextConfig() {
        return config(
                "gitflow.branch.main.type", "base",
                "gitflow.branch.develop.type", "base",
                "gitflow.branch.develop.parent", "main",
                "gitflow.branch.feature.type", "topic",
                "gitflow.branch.feature.parent", "develop",
                "gitflow.branch.feature.startpoint", "develop",
                "gitflow.branch.feature.prefix", "feature/",
                "gitflow.branch.bugfix.type", "topic",
                "gitflow.branch.bugfix.prefix", "bugfix/",
                "gitflow.branch.release.type", "topic",
                "gitflow.branch.release.prefix", "release/",
                "gitflow.branch.release.tagprefix", "v",
                "gitflow.branch.hotfix.type", "topic",
                "gitflow.branch.hotfix.prefix", "hotfix/",
                "gitflow.branch.hotfix.tagprefix", "v",
                "gitflow.branch.support.type", "topic",
                "gitflow.branch.support.prefix", "support/"
        );
    }

    @Test
    public void parsesAvhKeys() {
        GitflowConfigSnapshot snapshot = GitflowConfigSnapshot.fromGitConfigMap(avhConfig());

        assertEquals("main", snapshot.getMasterBranch());
        assertEquals("develop", snapshot.getDevelopBranch());
        assertEquals("feature/", snapshot.getFeaturePrefix());
        assertEquals("release/", snapshot.getReleasePrefix());
        assertEquals("hotfix/", snapshot.getHotfixPrefix());
        assertEquals("bugfix/", snapshot.getBugfixPrefix());
        assertEquals("support/", snapshot.getSupportPrefix());
        assertEquals("v", snapshot.getVersiontagPrefix());
        assertTrue(snapshot.hasGitflow());
    }

    @Test
    public void parsesGitFlowNextKeys() {
        GitflowConfigSnapshot snapshot = GitflowConfigSnapshot.fromGitConfigMap(nextConfig());

        assertEquals("main", snapshot.getMasterBranch());
        assertEquals("develop", snapshot.getDevelopBranch());
        assertEquals("feature/", snapshot.getFeaturePrefix());
        assertEquals("release/", snapshot.getReleasePrefix());
        assertEquals("hotfix/", snapshot.getHotfixPrefix());
        assertEquals("bugfix/", snapshot.getBugfixPrefix());
        assertEquals("support/", snapshot.getSupportPrefix());
        assertEquals("v", snapshot.getVersiontagPrefix());
        assertTrue(snapshot.hasGitflow());
    }

    @Test
    public void avhKeysTakePrecedenceOverGitFlowNext() {
        Map<String, List<String>> raw = new HashMap<>(nextConfig());
        raw.put(GitflowConfigUtil.BRANCH_MASTER, Collections.singletonList("production"));
        raw.put(GitflowConfigUtil.PREFIX_FEATURE, Collections.singletonList("avh-feature/"));

        GitflowConfigSnapshot snapshot = GitflowConfigSnapshot.fromGitConfigMap(raw);

        assertEquals("production", snapshot.getMasterBranch());
        // develop is not overridden by AVH, so the git-flow-next value is used.
        assertEquals("develop", snapshot.getDevelopBranch());
        assertEquals("avh-feature/", snapshot.getFeaturePrefix());
    }

    @Test
    public void emptyConfigIsNotAnError() {
        GitflowConfigSnapshot snapshot = GitflowConfigSnapshot.fromGitConfigMap(Collections.emptyMap());

        assertNull(snapshot.getMasterBranch());
        assertNull(snapshot.getDevelopBranch());
        assertNull(snapshot.getFeaturePrefix());
        assertNull(snapshot.getBaseBranch("feature/login"));
        assertFalse(snapshot.hasGitflow());
    }

    @Test
    public void nullConfigIsHandled() {
        GitflowConfigSnapshot snapshot = GitflowConfigSnapshot.fromGitConfigMap(null);

        assertNull(snapshot.getMasterBranch());
        assertFalse(snapshot.hasGitflow());
    }

    @Test
    public void baseBranchIsReadFromTheSnapshot() {
        Map<String, List<String>> raw = new HashMap<>(avhConfig());
        raw.put("gitflow.branch.feature/login.base", Collections.singletonList("develop"));

        GitflowConfigSnapshot snapshot = GitflowConfigSnapshot.fromGitConfigMap(raw);

        assertEquals("develop", snapshot.getBaseBranch("feature/login"));
        assertEquals("develop", snapshot.getBaseBranch("feature/other"));
    }

    @Test
    public void baseBranchFallsBackToTopicStartPoint() {
        GitflowConfigSnapshot snapshot = GitflowConfigSnapshot.fromGitConfigMap(nextConfig());

        assertEquals("develop", snapshot.getBaseBranch("feature/login"));
        assertEquals("develop", snapshot.getBaseBranch("bugfix/login"));
        // Release and hotfix have no startpoint/parent in the sample, so they
        // fall back to the trunk.
        assertEquals("main", snapshot.getBaseBranch("release/1.0"));
        assertEquals("main", snapshot.getBaseBranch("hotfix/1.0.1"));
    }
}
