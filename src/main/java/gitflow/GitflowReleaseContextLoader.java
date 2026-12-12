package gitflow;

import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import git4idea.commands.Git;
import git4idea.commands.GitCommand;
import git4idea.commands.GitCommandResult;
import git4idea.commands.GitLineHandler;
import git4idea.repo.GitRepository;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Loads the release history for the release cockpit.
 *
 * <p>This class runs {@code git tag} and {@code git log}, so callers must not
 * invoke it on the EDT. A failure is non-fatal: the cockpit then behaves as if
 * the repository had no tags and shows an empty history.</p>
 */
public final class GitflowReleaseContextLoader {

    private static final Logger LOG = Logger.getInstance(GitflowReleaseContextLoader.class);
    private static final String COMMIT_FORMAT = "%h%x1f%s";
    private static final int MAX_COMMITS = 500;

    private GitflowReleaseContextLoader() {
    }

    @NotNull
    public static GitflowReleaseContext load(@NotNull Project project, @NotNull GitRepository repository) {
        String latestTag = null;
        GitflowSemanticVersion latestVersion = null;

        for (String tag : run(project, repository, GitCommand.TAG, "--list")) {
            GitflowSemanticVersion version = GitflowSemanticVersion.parse(tag);
            if (version == null) {
                continue;
            }
            if (latestVersion == null || version.compareTo(latestVersion) > 0) {
                latestVersion = version;
                latestTag = tag;
            }
        }

        List<String> arguments = new ArrayList<>();
        arguments.add("--no-merges");
        arguments.add("--pretty=format:" + COMMIT_FORMAT);
        arguments.add("--max-count=" + MAX_COMMITS);
        if (latestTag != null) {
            arguments.add(latestTag + "..HEAD");
        } else {
            arguments.add("HEAD");
        }

        List<String> log = run(project, repository, GitCommand.LOG, arguments.toArray(new String[0]));
        return new GitflowReleaseContext(latestTag, latestVersion, GitflowReleaseNotes.parseLog(log));
    }

    @NotNull
    private static List<String> run(@NotNull Project project,
                                    @NotNull GitRepository repository,
                                    @NotNull GitCommand command,
                                    @NotNull String... arguments) {
        try {
            GitLineHandler handler = new GitLineHandler(project, repository.getRoot(), command);
            handler.setSilent(true);
            handler.addParameters(arguments);
            GitCommandResult result = Git.getInstance().runCommand(handler);
            if (!result.success()) {
                LOG.warn("Could not read release history: " + result.getErrorOutputAsJoinedString());
                return Collections.emptyList();
            }
            List<String> output = result.getOutput();
            return output == null ? Collections.emptyList() : output;
        } catch (RuntimeException e) {
            LOG.warn("Could not read release history", e);
            return Collections.emptyList();
        }
    }
}
