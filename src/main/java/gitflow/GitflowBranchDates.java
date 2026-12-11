package gitflow;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Parsing and sorting helpers for branch last-commit timestamps.
 *
 * <p>This class has no IntelliJ Platform dependencies so it can be unit-tested
 * in isolation.</p>
 */
public final class GitflowBranchDates {

    private GitflowBranchDates() {
    }

    /**
     * Parses the output of
     * {@code git for-each-ref --format=%(refname:short)\t%(committerdate:unix)}.
     */
    @NotNull
    public static Map<String, Long> parseForEachRef(@Nullable List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, Long> result = new HashMap<>();
        for (String line : lines) {
            if (line == null) {
                continue;
            }
            int tab = line.indexOf('\t');
            if (tab <= 0 || tab >= line.length() - 1) {
                continue;
            }
            String branch = line.substring(0, tab);
            String value = line.substring(tab + 1).trim();
            try {
                result.put(branch, Long.parseLong(value));
            } catch (NumberFormatException ignored) {
                // Ignore malformed lines rather than failing the whole branch list.
            }
        }
        return Collections.unmodifiableMap(result);
    }

    /**
     * Sorts branches by the last commit date, newest first. Branches without a
     * known date go last; ties are resolved by branch name for stable output.
     */
    @NotNull
    public static List<String> sortByLastCommitDescending(@Nullable Collection<String> branches,
                                                          @Nullable Map<String, Long> timestamps) {
        List<String> result = new ArrayList<>();
        if (branches != null) {
            result.addAll(branches);
        }
        result.sort((left, right) -> {
            int byDate = Long.compare(timestamp(timestamps, right), timestamp(timestamps, left));
            return byDate != 0 ? byDate : left.compareTo(right);
        });
        return result;
    }

    private static long timestamp(@Nullable Map<String, Long> timestamps, @NotNull String branch) {
        if (timestamps == null) {
            return Long.MIN_VALUE;
        }
        Long value = timestamps.get(branch);
        return value == null ? Long.MIN_VALUE : value;
    }
}
