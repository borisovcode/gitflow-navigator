package gitflow;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Immutable view of the git-flow configuration of a single repository.
 *
 * <p>Instances are produced on a background thread from the raw output of a
 * single {@code git config --get-regexp ^gitflow\.} call. No IntelliJ platform
 * APIs are used here, so the parsing can be unit-tested in isolation.</p>
 */
public final class GitflowConfigSnapshot {

    public static final GitflowConfigSnapshot EMPTY = new GitflowConfigSnapshot(
            null, null, null, null, null, null, null, null,
            GitflowConfigModel.parse(Collections.emptyMap()),
            Collections.emptyMap());

    private final String masterBranch;
    private final String developBranch;
    private final String featurePrefix;
    private final String releasePrefix;
    private final String hotfixPrefix;
    private final String bugfixPrefix;
    private final String supportPrefix;
    private final String versiontagPrefix;
    private final GitflowConfigModel nextConfig;
    private final Map<String, List<String>> rawValues;

    private GitflowConfigSnapshot(@Nullable String masterBranch,
                                  @Nullable String developBranch,
                                  @Nullable String featurePrefix,
                                  @Nullable String releasePrefix,
                                  @Nullable String hotfixPrefix,
                                  @Nullable String bugfixPrefix,
                                  @Nullable String supportPrefix,
                                  @Nullable String versiontagPrefix,
                                  @NotNull GitflowConfigModel nextConfig,
                                  @NotNull Map<String, List<String>> rawValues) {
        this.masterBranch = masterBranch;
        this.developBranch = developBranch;
        this.featurePrefix = featurePrefix;
        this.releasePrefix = releasePrefix;
        this.hotfixPrefix = hotfixPrefix;
        this.bugfixPrefix = bugfixPrefix;
        this.supportPrefix = supportPrefix;
        this.versiontagPrefix = versiontagPrefix;
        this.nextConfig = nextConfig;
        this.rawValues = rawValues;
    }

    /**
     * Builds a snapshot from the values returned by
     * {@code GitConfigUtil.getValues(project, root, "^gitflow\\.")}.
     *
     * <p>Both the AVH keys ({@code gitflow.branch.master},
     * {@code gitflow.prefix.feature}, ...) and the git-flow-next model
     * ({@code gitflow.branch.<name>.type/parent/startpoint/prefix/tagprefix})
     * live in the same map. AVH keys take precedence, exactly like the previous
     * implementation.</p>
     */
    @NotNull
    public static GitflowConfigSnapshot fromGitConfigMap(@Nullable Map<String, List<String>> raw) {
        Map<String, List<String>> values = immutableCopy(raw);
        GitflowConfigModel model = GitflowConfigModel.parse(values);

        String master = first(values, GitflowConfigUtil.BRANCH_MASTER);
        String develop = first(values, GitflowConfigUtil.BRANCH_DEVELOP);
        String feature = first(values, GitflowConfigUtil.PREFIX_FEATURE);
        String release = first(values, GitflowConfigUtil.PREFIX_RELEASE);
        String hotfix = first(values, GitflowConfigUtil.PREFIX_HOTFIX);
        String bugfix = first(values, GitflowConfigUtil.PREFIX_BUGFIX);
        String support = first(values, GitflowConfigUtil.PREFIX_SUPPORT);
        String versiontag = first(values, GitflowConfigUtil.PREFIX_VERSIONTAG);

        if (master == null) {
            master = model.getTrunk();
        }
        if (develop == null) {
            develop = model.getDevelop();
        }
        if (feature == null) {
            feature = model.prefix("feature");
        }
        if (bugfix == null) {
            bugfix = model.prefix("bugfix");
        }
        if (release == null) {
            release = model.prefix("release");
        }
        if (hotfix == null) {
            hotfix = model.prefix("hotfix");
        }
        if (support == null) {
            support = model.prefix("support");
        }
        if (versiontag == null) {
            versiontag = model.tagPrefix();
        }

        return new GitflowConfigSnapshot(master, develop, feature, release, hotfix,
                bugfix, support, versiontag, model, values);
    }

    @Nullable
    public String getMasterBranch() {
        return masterBranch;
    }

    @Nullable
    public String getDevelopBranch() {
        return developBranch;
    }

    @Nullable
    public String getFeaturePrefix() {
        return featurePrefix;
    }

    @Nullable
    public String getReleasePrefix() {
        return releasePrefix;
    }

    @Nullable
    public String getHotfixPrefix() {
        return hotfixPrefix;
    }

    @Nullable
    public String getBugfixPrefix() {
        return bugfixPrefix;
    }

    @Nullable
    public String getSupportPrefix() {
        return supportPrefix;
    }

    @Nullable
    public String getVersiontagPrefix() {
        return versiontagPrefix;
    }

    /**
     * A repository is considered git-flow enabled when all keys required by the
     * AVH CLI are present (directly or through the git-flow-next fallback).
     */
    public boolean hasGitflow() {
        return masterBranch != null
                && developBranch != null
                && featurePrefix != null
                && releasePrefix != null
                && hotfixPrefix != null
                && bugfixPrefix != null;
    }

    /**
     * The branch a topic branch was started from. Reads the per-branch
     * {@code gitflow.branch.<name>.base} key from the already loaded snapshot;
     * falls back to the git-flow-next topic start point, then to develop/master.
     */
    @Nullable
    public String getBaseBranch(@Nullable String branchName) {
        if (branchName != null) {
            String base = first(rawValues, "gitflow.branch." + branchName + ".base");
            if (base != null) {
                return base;
            }
        }
        if (branchName != null && featurePrefix != null && branchName.startsWith(featurePrefix)) {
            return topicBase("feature");
        }
        if (branchName != null && bugfixPrefix != null && branchName.startsWith(bugfixPrefix)) {
            return topicBase("bugfix");
        }
        if (branchName != null && releasePrefix != null && branchName.startsWith(releasePrefix)) {
            return topicBase("release");
        }
        if (branchName != null && hotfixPrefix != null && branchName.startsWith(hotfixPrefix)) {
            return topicBase("hotfix");
        }
        return null;
    }

    @Nullable
    private String topicBase(@NotNull String type) {
        GitflowConfigModel.Branch branch = nextConfig.getBranches().get(type);
        if (branch != null) {
            String startpoint = branch.getStartPoint();
            if (startpoint != null && !startpoint.isEmpty()) {
                return startpoint;
            }
            String parent = branch.getParent();
            if (parent != null && !parent.isEmpty()) {
                return parent;
            }
        }
        return ("feature".equals(type) || "bugfix".equals(type)) ? developBranch : masterBranch;
    }

    @Nullable
    private static String first(@NotNull Map<String, List<String>> values, @NotNull String key) {
        List<String> list = values.get(key);
        return list == null || list.isEmpty() ? null : list.get(0);
    }

    @NotNull
    private static Map<String, List<String>> immutableCopy(@Nullable Map<String, List<String>> raw) {
        if (raw == null || raw.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, List<String>> copy = new HashMap<>();
        for (Map.Entry<String, List<String>> entry : raw.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null) {
                continue;
            }
            copy.put(entry.getKey(), Collections.unmodifiableList(new ArrayList<>(entry.getValue())));
        }
        return Collections.unmodifiableMap(copy);
    }
}
