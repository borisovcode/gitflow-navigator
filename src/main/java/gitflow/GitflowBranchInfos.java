package gitflow;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parsing and sorting helpers for branch metadata. No IntelliJ Platform
 * dependencies, so the logic is unit-testable.
 */
public final class GitflowBranchInfos {

    private static final Pattern AHEAD = Pattern.compile("ahead (\\d+)");
    private static final Pattern BEHIND = Pattern.compile("behind (\\d+)");

    private GitflowBranchInfos() {
    }

    /**
     * Parses the output of
     * {@code git for-each-ref --format=%(refname:short)\t%(committerdate:unix)\t%(upstream:short)\t%(upstream:track)}.
     */
    @NotNull
    public static Map<String, GitflowBranchInfo> parseForEachRef(@Nullable List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, GitflowBranchInfo> result = new HashMap<>();
        for (String line : lines) {
            if (line == null) {
                continue;
            }
            String[] parts = line.split("\t", -1);
            if (parts.length < 4 || parts[0].isEmpty()) {
                continue;
            }
            long timestamp;
            try {
                timestamp = Long.parseLong(parts[1].trim());
            } catch (NumberFormatException ignored) {
                continue;
            }
            String upstream = parts[2].isEmpty() ? null : parts[2];
            String track = parts[3];
            result.put(parts[0], new GitflowBranchInfo(
                    parts[0], timestamp, upstream,
                    count(track, AHEAD), count(track, BEHIND),
                    false, false));
        }
        return Collections.unmodifiableMap(result);
    }

    @NotNull
    public static Set<String> parseRefNames(@Nullable List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> result = new HashSet<>();
        for (String line : lines) {
            if (line != null && !line.trim().isEmpty()) {
                result.add(line.trim());
            }
        }
        return Collections.unmodifiableSet(result);
    }

    @NotNull
    public static Map<String, GitflowBranchInfo> applyMerged(
            @NotNull Map<String, GitflowBranchInfo> infos,
            @Nullable Set<String> mergedIntoDevelop,
            @Nullable Set<String> mergedIntoMaster) {
        Map<String, GitflowBranchInfo> result = new HashMap<>();
        for (Map.Entry<String, GitflowBranchInfo> entry : infos.entrySet()) {
            String name = entry.getKey();
            boolean develop = mergedIntoDevelop != null && mergedIntoDevelop.contains(name);
            boolean master = mergedIntoMaster != null && mergedIntoMaster.contains(name);
            result.put(name, entry.getValue().withMerged(develop, master));
        }
        return Collections.unmodifiableMap(result);
    }

    /**
     * Sorts branches by the last commit date, newest first. Branches without a
     * known date go last; ties are resolved by branch name for stable output.
     */
    @NotNull
    public static List<String> sortByLastCommitDescending(@Nullable Collection<String> branches,
                                                          @Nullable Map<String, GitflowBranchInfo> infos) {
        List<String> result = new ArrayList<>();
        if (branches != null) {
            result.addAll(branches);
        }
        result.sort((left, right) -> {
            int byDate = Long.compare(timestamp(infos, right), timestamp(infos, left));
            return byDate != 0 ? byDate : left.compareTo(right);
        });
        return result;
    }

    private static long timestamp(@Nullable Map<String, GitflowBranchInfo> infos, @NotNull String branch) {
        if (infos == null) {
            return Long.MIN_VALUE;
        }
        GitflowBranchInfo info = infos.get(branch);
        return info == null ? Long.MIN_VALUE : info.getLastCommit();
    }

    private static int count(@NotNull String text, @NotNull Pattern pattern) {
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
    }
}
