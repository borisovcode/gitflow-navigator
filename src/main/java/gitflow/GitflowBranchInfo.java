package gitflow;

import org.jetbrains.annotations.Nullable;

/**
 * Immutable metadata about one local branch.
 */
public final class GitflowBranchInfo {

    private final String name;
    private final long lastCommit;
    @Nullable
    private final String upstream;
    private final int ahead;
    private final int behind;
    private final boolean mergedIntoDevelop;
    private final boolean mergedIntoMaster;

    GitflowBranchInfo(String name,
                      long lastCommit,
                      @Nullable String upstream,
                      int ahead,
                      int behind,
                      boolean mergedIntoDevelop,
                      boolean mergedIntoMaster) {
        this.name = name;
        this.lastCommit = lastCommit;
        this.upstream = upstream;
        this.ahead = ahead;
        this.behind = behind;
        this.mergedIntoDevelop = mergedIntoDevelop;
        this.mergedIntoMaster = mergedIntoMaster;
    }

    public String getName() {
        return name;
    }

    public long getLastCommit() {
        return lastCommit;
    }

    @Nullable
    public String getUpstream() {
        return upstream;
    }

    public boolean isTracked() {
        return upstream != null && !upstream.isEmpty();
    }

    public int getAhead() {
        return ahead;
    }

    public int getBehind() {
        return behind;
    }

    public boolean isMergedIntoDevelop() {
        return mergedIntoDevelop;
    }

    public boolean isMergedIntoMaster() {
        return mergedIntoMaster;
    }

    GitflowBranchInfo withMerged(boolean intoDevelop, boolean intoMaster) {
        return new GitflowBranchInfo(name, lastCommit, upstream, ahead, behind, intoDevelop, intoMaster);
    }
}
