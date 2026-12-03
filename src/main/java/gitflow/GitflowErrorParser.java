package gitflow;

import git4idea.commands.GitCommandResult;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Turns raw {@code git flow} output into a message a user can act on.
 *
 * <p>The CLI writes most failures to stdout and only a few to stderr, so both streams are
 * inspected. The parser is intentionally pattern based: git-flow AVH and git-flow-next phrase
 * errors differently, and a wrong guess is never worse than the previous
 * "look at the Version Control console" text.</p>
 */
public final class GitflowErrorParser {

    private GitflowErrorParser() {
    }

    @NotNull
    public static String describe(@NotNull GitCommandResult result) {
        List<String> lines = new ArrayList<>(result.getErrorOutput());
        lines.addAll(result.getOutput());
        return describe(lines);
    }

    @NotNull
    public static String describe(@NotNull List<String> output) {
        String text = String.join("\n", output).toLowerCase(Locale.ROOT);

        if (text.contains("'flow' is not a git command") || text.contains("flow: command not found")) {
            return "The 'git flow' command was not found. Install git-flow AVH or git-flow-next and make sure it is on PATH.";
        }
        if (text.contains("not a gitflow-enabled repo")) {
            return "This repository is not initialised for git-flow. Run Git → Gitflow Navigator → Initialize Gitflow Repository.";
        }
        if (text.contains("unsupported git flow version") || text.contains("unsupported gitflow version")) {
            return "The installed 'git flow' version is not supported. Update git-flow AVH or install git-flow-next.";
        }
        if (text.contains("merge conflict") || text.contains("automatic merge failed") || text.contains("conflict (")) {
            return "The merge produced conflicts. Resolve them in the IDE, commit the result and run the operation again.";
        }
        if (text.contains("local changes")
                && (text.contains("overwritten") || text.contains("would be") || text.contains("please commit"))) {
            return "Your uncommitted changes would be overwritten. Commit or stash them first.";
        }
        if (text.contains("already exists")) {
            return "A branch with that name already exists. Choose another name.";
        }
        if (text.contains("no remote") || text.contains("does not appear to be a git repository")) {
            return "No usable remote repository is configured. Add one with 'git remote add origin <url>'.";
        }
        if (text.contains("authentication failed") || text.contains("permission denied")) {
            return "Authentication to the remote failed. Check your credentials in Settings → Version Control → Git.";
        }
        if (text.contains("does not exist") || text.contains("unknown revision") || text.contains("not found")) {
            return "The branch or tag was not found. Check the name and try again.";
        }

        String firstError = firstMeaningfulLine(output);
        if (firstError == null) {
            return "The git-flow command failed. See the Version Control console for details.";
        }
        return "The git-flow command failed: " + firstError;
    }

    private static String firstMeaningfulLine(List<String> lines) {
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("hint:")) {
                return trimmed;
            }
        }
        return null;
    }
}
