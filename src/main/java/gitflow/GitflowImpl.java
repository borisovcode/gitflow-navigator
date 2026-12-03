package gitflow;

import com.intellij.openapi.project.Project;
import git4idea.commands.*;
import git4idea.repo.GitRemote;
import git4idea.repo.GitRepository;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @author Opher Vishnia / opherv.com / opherv@gmail.com
 */

public class GitflowImpl extends GitImpl implements Gitflow {

    /**
     * Returns the {@code git flow} command for a handler.
     *
     * <p>If the platform does not expose a way to create it, {@link GitCommand#LOG} is used as a
     * placeholder: {@link #runCommand(GitLineHandler)} refuses to execute the command in that case,
     * so the placeholder is never actually run and callers get a readable error instead of a crash.</p>
     */
    private static GitCommand flowCommand() {
        GitCommand command = GitFlowCommand.get();
        return command != null ? command : GitCommand.LOG;
    }

    @Override
    public GitCommandResult runCommand(@NotNull GitLineHandler handler) {
        if (!GitFlowCommand.isAvailable()) {
            return failure("Gitflow Navigator cannot run 'git flow': this IDE build does not expose the"
                    + " required Git command API. Please update the plugin to a newer version.");
        }
        return super.runCommand(handler);
    }

    /**
     * Runs a command after the preflight checks pass, holding a per-repository lock for the
     * duration of the operation.
     */
    private GitCommandResult run(@NotNull GitRepository repository,
                                 @NotNull GitLineHandler handler,
                                 @NotNull GitflowPreflight.Operation operation) {
        GitflowPreflight.Problem problem = GitflowPreflight.check(repository, operation);
        if (problem != null) {
            return failure(problem.toString());
        }
        if (!GitflowOperationLock.tryAcquire(repository)) {
            return failure("Another git-flow operation is already running in '"
                    + repository.getRoot().getName() + "'. Wait for it to finish and try again.");
        }
        try {
            return runCommand(handler);
        } finally {
            GitflowOperationLock.release(repository);
        }
    }

    @NotNull
    private static GitCommandResult failure(@NotNull String message) {
        List<String> errors = new ArrayList<>();
        errors.add(message);
        return new GitCommandResult(false, 1, new ArrayList<>(), errors);
    }

    private void addOptionsCommand(GitLineHandler h, Project project, String optionId){
        HashMap<String,String> optionMap = GitflowOptionsFactory.getOptionById(optionId);
        if (GitflowConfigurable.isOptionActive(project, optionMap.get("id"))){
            GitflowCliEdition edition = GitflowVersionTester.getEdition(project);
            h.addParameters(GitflowFlagMapper.map(edition, optionId, optionMap.get("flag")));
        }
    }

    public GitCommandResult initRepo(@NotNull GitRepository repository,
                                     GitflowInitOptions initOptions, @Nullable GitLineHandlerListener... listeners) {
        return callInit(repository, initOptions, false, listeners);
    }

    public GitCommandResult reInitRepo(@NotNull GitRepository repository,
            GitflowInitOptions initOptions,
            @Nullable GitLineHandlerListener... listeners) {
        return callInit(repository, initOptions, true, listeners);
    }

    private GitCommandResult callInit(@NotNull GitRepository repository,
            GitflowInitOptions initOptions, boolean reInit,
            @Nullable GitLineHandlerListener[] listeners) {
        Project project = repository.getProject();
        boolean next = GitflowVersionTester.getEdition(project) == GitflowCliEdition.NEXT;

        GitLineHandler h;
        if (initOptions.isUseDefaults() || next) {
            h = new GitLineHandler(project, repository.getRoot(), flowCommand());
        } else {
            h = new GitInitLineHandler(initOptions, project,
                    repository.getRoot(), flowCommand());
        }

        h.setSilent(false);
        h.setStdoutSuppressed(false);
        h.setStderrSuppressed(false);

        h.addParameters("init");

        if (initOptions.isUseDefaults()) {
            h.addParameters("-d");
        } else if (next) {
            // git-flow-next supports non-interactive configuration via flags,
            // which is more robust than matching its interactive prompts.
            addNextInitFlags(h, initOptions);
            for (GitLineHandlerListener listener : listeners) {
                h.addLineListener(listener);
            }
        } else {
            for (GitLineHandlerListener listener : listeners) {
                h.addLineListener(listener);
            }
        }

        if (reInit) {
            h.addParameters("-f");
        }

        return run(repository, h, GitflowPreflight.Operation.INIT);
    }

    private static void addNextInitFlags(GitLineHandler h, GitflowInitOptions options) {
        addFlag(h, "--main", options.getProductionBranch());
        addFlag(h, "--develop", options.getDevelopmentBranch());
        addFlag(h, "--feature", options.getFeaturePrefix());
        addFlag(h, "--bugfix", options.getBugfixPrefix());
        addFlag(h, "--release", options.getReleasePrefix());
        addFlag(h, "--hotfix", options.getHotfixPrefix());
        addFlag(h, "--support", options.getSupportPrefix());
        addFlag(h, "--tag", options.getVersionPrefix());
    }

    private static void addFlag(GitLineHandler h, String flag, @Nullable String value) {
        if (value != null && !value.isEmpty()) {
            h.addParameters(flag, value);
        }
    }


    //feature

    public GitCommandResult startFeature(@NotNull GitRepository repository,
                                         @NotNull String featureName,
                                         @Nullable String baseBranch,
                                         @Nullable GitLineHandlerListener... listeners) {
        final GitLineHandler h = new GitLineHandler(repository.getProject(), repository.getRoot(), flowCommand());
        h.setSilent(false);

        h.addParameters("feature");
        h.addParameters("start");

        addOptionsCommand(h, repository.getProject(),"FEATURE_fetchFromOrigin");

        h.addParameters(featureName);

        if (baseBranch != null) {
            h.addParameters(baseBranch);
        }

        for (GitLineHandlerListener listener : listeners) {
            h.addLineListener(listener);
        }
        return run(repository, h, GitflowPreflight.Operation.START);
    }

    public GitCommandResult finishFeature(@NotNull GitRepository repository,
                                          @NotNull String featureName,
                                          @Nullable GitLineHandlerListener... listeners) {
        final GitLineHandler h = new GitLineHandler(repository.getProject(), repository.getRoot(), flowCommand());

        setUrl(h, repository);
        h.setSilent(false);

        h.addParameters("feature");
        h.addParameters("finish");


        addOptionsCommand(h, repository.getProject(),"FEATURE_keepRemote");
        addOptionsCommand(h, repository.getProject(),"FEATURE_keepLocal");
        addOptionsCommand(h, repository.getProject(),"FEATURE_keepBranch");
        addOptionsCommand(h, repository.getProject(),"FEATURE_fetchFromOrigin");
        addOptionsCommand(h, repository.getProject(),"FEATURE_pushOnFinish");
        addOptionsCommand(h, repository.getProject(),"FEATURE_noFastForward");
//        addOptionsCommand(h, repository.getProject(),"FEATURE_squash");

        h.addParameters(featureName);

        for (GitLineHandlerListener listener : listeners) {
            h.addLineListener(listener);
        }
        return run(repository, h, GitflowPreflight.Operation.FINISH);
    }


    public GitCommandResult publishFeature(@NotNull GitRepository repository,
                                           @NotNull String featureName,
                                           @Nullable GitLineHandlerListener... listeners) {
        final GitLineHandler h = new GitLineHandler(repository.getProject(), repository.getRoot(), flowCommand());
        setUrl(h, repository);
        h.setSilent(false);

        h.addParameters("feature");
        h.addParameters("publish");
        h.addParameters(featureName);

        for (GitLineHandlerListener listener : listeners) {
            h.addLineListener(listener);
        }
        return run(repository, h, GitflowPreflight.Operation.PUBLISH);
    }


    // feature pull seems to be kind of useless. see
    // http://stackoverflow.com/questions/18412750/why-doesnt-git-flow-feature-pull-track
    public GitCommandResult pullFeature(@NotNull GitRepository repository,
                                        @NotNull String featureName,
                                        @NotNull GitRemote remote,
                                        @Nullable GitLineHandlerListener... listeners) {
        final GitLineHandler h = new GitLineHandler(repository.getProject(), repository.getRoot(), flowCommand());
        setUrl(h, repository);
        h.setSilent(false);
        h.addParameters("feature");
        h.addParameters("pull");
        h.addParameters(remote.getName());
        h.addParameters(featureName);

        for (GitLineHandlerListener listener : listeners) {
            h.addLineListener(listener);
        }
        return run(repository, h, GitflowPreflight.Operation.TRACK);
    }

    public GitCommandResult trackFeature(@NotNull GitRepository repository,
                                         @NotNull String featureName,
                                         @NotNull GitRemote remote,
                                         @Nullable GitLineHandlerListener... listeners) {
        final GitLineHandler h = new GitLineHandler(repository.getProject(), repository.getRoot(), flowCommand());
        setUrl(h, repository);
        h.setSilent(false);
        h.addParameters("feature");
        h.addParameters("track");
        h.addParameters(featureName);

        for (GitLineHandlerListener listener : listeners) {
            h.addLineListener(listener);
        }
        return run(repository, h, GitflowPreflight.Operation.TRACK);
    }


    //release

    public GitCommandResult startRelease(@NotNull GitRepository repository,
                                         @NotNull String releaseName,
                                         @Nullable GitLineHandlerListener... listeners) {
        final GitLineHandler h = new GitLineHandler(repository.getProject(), repository.getRoot(), flowCommand());
        h.setSilent(false);

        h.addParameters("release");
        h.addParameters("start");

        addOptionsCommand(h, repository.getProject(),"RELEASE_fetchFromOrigin");

        h.addParameters(releaseName);

        for (GitLineHandlerListener listener : listeners) {
            h.addLineListener(listener);
        }
        return run(repository, h, GitflowPreflight.Operation.START);
    }

    public GitCommandResult finishRelease(@NotNull GitRepository repository,
                                          @NotNull String releaseName,
                                          @NotNull String tagMessage,
                                          @Nullable GitLineHandlerListener... listeners) {
        final GitLineHandler h = new GitLineHandler(repository.getProject(), repository.getRoot(), flowCommand());
        setUrl(h, repository);
        h.setSilent(false);

        h.addParameters("release");
        h.addParameters("finish");

        addOptionsCommand(h, repository.getProject(),"RELEASE_fetchFromOrigin");
        addOptionsCommand(h, repository.getProject(),"RELEASE_pushOnFinish");
        addOptionsCommand(h, repository.getProject(),"RELEASE_keepRemote");
        addOptionsCommand(h, repository.getProject(),"RELEASE_keepLocal");
        addOptionsCommand(h, repository.getProject(),"RELEASE_keepBranch");
//        addOptionsCommand(h, repository.getProject(),"RELEASE_squash");

        h.addParameters(releaseName);

        HashMap<String,String> dontTag = GitflowOptionsFactory.getOptionById("RELEASE_dontTag");
        if (GitflowConfigurable.isOptionActive(repository.getProject(), dontTag.get("id"))){
            h.addParameters(dontTag.get("flag"));
        }
        else{
            h.addParameters("-m");
            h.addParameters(tagMessage);
        }

        for (GitLineHandlerListener listener : listeners) {
            h.addLineListener(listener);
        }
        return run(repository, h, GitflowPreflight.Operation.FINISH);
    }


    public GitCommandResult publishRelease(@NotNull GitRepository repository,
                                           @NotNull String releaseName,
                                           @Nullable GitLineHandlerListener... listeners) {
        final GitLineHandler h = new GitLineHandler(repository.getProject(), repository.getRoot(), flowCommand());
        setUrl(h, repository);

        h.setSilent(false);

        h.addParameters("release");
        h.addParameters("publish");
        h.addParameters(releaseName);

        for (GitLineHandlerListener listener : listeners) {
            h.addLineListener(listener);
        }
        return run(repository, h, GitflowPreflight.Operation.PUBLISH);
    }

    public GitCommandResult trackRelease(@NotNull GitRepository repository,
                                         @NotNull String releaseName,
                                         @Nullable GitLineHandlerListener... listeners) {
        final GitLineHandler h = new GitLineHandler(repository.getProject(), repository.getRoot(), flowCommand());
        setUrl(h, repository);
        h.setSilent(false);

        h.addParameters("release");
        h.addParameters("track");
        h.addParameters(releaseName);

        for (GitLineHandlerListener listener : listeners) {
            h.addLineListener(listener);
        }
        return run(repository, h, GitflowPreflight.Operation.TRACK);
    }


    //hotfix

    public GitCommandResult startHotfix(@NotNull GitRepository repository,
                                        @NotNull String hotfixName,
                                        @Nullable String baseBranch,
                                        @Nullable GitLineHandlerListener... listeners) {
        final GitLineHandler h = new GitLineHandler(repository.getProject(), repository.getRoot(), flowCommand());
        h.setSilent(false);

        h.addParameters("hotfix");
        h.addParameters("start");

        addOptionsCommand(h, repository.getProject(),"HOTFIX_fetchFromOrigin");

        h.addParameters(hotfixName);

        if (baseBranch != null) {
            h.addParameters(baseBranch);
        }

        for (GitLineHandlerListener listener : listeners) {
            h.addLineListener(listener);
        }
        return run(repository, h, GitflowPreflight.Operation.START);
    }

    public GitCommandResult finishHotfix(@NotNull GitRepository repository,
                                         @NotNull String hotfixName,
                                         @NotNull String tagMessage,
                                         @Nullable GitLineHandlerListener... listeners) {
        final GitLineHandler h = new GitLineHandler(repository.getProject(), repository.getRoot(), flowCommand());
        setUrl(h, repository);
        h.setSilent(false);

        h.addParameters("hotfix");
        h.addParameters("finish");

        addOptionsCommand(h, repository.getProject(),"HOTFIX_keepBranch");
        addOptionsCommand(h, repository.getProject(),"HOTFIX_fetchFromOrigin");
        addOptionsCommand(h, repository.getProject(),"HOTFIX_pushOnFinish");

        h.addParameters(hotfixName);

        HashMap<String,String> dontTag = GitflowOptionsFactory.getOptionById("HOTFIX_dontTag");
        if (GitflowConfigurable.isOptionActive(repository.getProject(), dontTag.get("id"))){
            h.addParameters(dontTag.get("flag"));
        }
        else{
            h.addParameters("-m");
            h.addParameters(tagMessage);
        }

        for (GitLineHandlerListener listener : listeners) {
            h.addLineListener(listener);
        }
        return run(repository, h, GitflowPreflight.Operation.FINISH);
    }

    public GitCommandResult publishHotfix(@NotNull GitRepository repository,
                                          @NotNull String hotfixName,
                                          @Nullable GitLineHandlerListener... listeners) {
        final GitLineHandler h = new GitLineHandler(repository.getProject(), repository.getRoot(), flowCommand());
        setUrl(h, repository);

        h.setSilent(false);

        h.addParameters("hotfix");
        h.addParameters("publish");
        h.addParameters(hotfixName);

        for (GitLineHandlerListener listener : listeners) {
            h.addLineListener(listener);
        }
        return run(repository, h, GitflowPreflight.Operation.PUBLISH);
    }

    private void setUrl(GitLineHandler h, GitRepository repository) {
        ArrayList<GitRemote> remotes = new ArrayList<GitRemote>(repository.getRemotes());

        //make sure a remote repository is available
        if (!remotes.isEmpty()) {
            h.setUrl(remotes.iterator().next().getFirstUrl());
        }
    }

    // Bugfix

    public GitCommandResult startBugfix(@NotNull GitRepository repository,
                                         @NotNull String bugfixName,
                                         @Nullable String baseBranch,
                                         @Nullable GitLineHandlerListener... listeners) {
        final GitLineHandler h = new GitLineHandler(repository.getProject(), repository.getRoot(), flowCommand());
        h.setSilent(false);

        h.addParameters("bugfix");
        h.addParameters("start");

        addOptionsCommand(h, repository.getProject(),"BUGFIX_fetchFromOrigin");

        h.addParameters(bugfixName);

        if (baseBranch != null) {
            h.addParameters(baseBranch);
        }

        for (GitLineHandlerListener listener : listeners) {
            h.addLineListener(listener);
        }
        return run(repository, h, GitflowPreflight.Operation.START);
    }

    public GitCommandResult finishBugfix(@NotNull GitRepository repository,
                                          @NotNull String bugfixName,
                                          @Nullable GitLineHandlerListener... listeners) {
        final GitLineHandler h = new GitLineHandler(repository.getProject(), repository.getRoot(), flowCommand());

        setUrl(h, repository);
        h.setSilent(false);

        h.addParameters("bugfix");
        h.addParameters("finish");


        addOptionsCommand(h, repository.getProject(),"BUGFIX_keepRemote");
        addOptionsCommand(h, repository.getProject(),"BUGFIX_keepLocal");
        addOptionsCommand(h, repository.getProject(),"BUGFIX_keepBranch");
        addOptionsCommand(h, repository.getProject(),"BUGFIX_fetchFromOrigin");
//        addOptionsCommand(h, repository.getProject(),"BUGFIX_squash");

        h.addParameters(bugfixName);

        for (GitLineHandlerListener listener : listeners) {
            h.addLineListener(listener);
        }
        return run(repository, h, GitflowPreflight.Operation.FINISH);
    }


    public GitCommandResult publishBugfix(@NotNull GitRepository repository,
                                           @NotNull String bugfixName,
                                           @Nullable GitLineHandlerListener... listeners) {
        final GitLineHandler h = new GitLineHandler(repository.getProject(), repository.getRoot(), flowCommand());
        setUrl(h, repository);
        h.setSilent(false);

        h.addParameters("bugfix");
        h.addParameters("publish");
        h.addParameters(bugfixName);

        for (GitLineHandlerListener listener : listeners) {
            h.addLineListener(listener);
        }
        return run(repository, h, GitflowPreflight.Operation.PUBLISH);
    }


    // feature/bugfix pull seems to be kind of useless. see
    // http://stackoverflow.com/questions/18412750/why-doesnt-git-flow-feature-pull-track
    public GitCommandResult pullBugfix(@NotNull GitRepository repository,
                                        @NotNull String bugfixName,
                                        @NotNull GitRemote remote,
                                        @Nullable GitLineHandlerListener... listeners) {
        final GitLineHandler h = new GitLineHandler(repository.getProject(), repository.getRoot(), flowCommand());
        setUrl(h, repository);
        h.setSilent(false);
        h.addParameters("bugfix");
        h.addParameters("pull");
        h.addParameters(remote.getName());
        h.addParameters(bugfixName);

        for (GitLineHandlerListener listener : listeners) {
            h.addLineListener(listener);
        }
        return run(repository, h, GitflowPreflight.Operation.TRACK);
    }

    public GitCommandResult trackBugfix(@NotNull GitRepository repository,
                                         @NotNull String bugfixName,
                                         @NotNull GitRemote remote,
                                         @Nullable GitLineHandlerListener... listeners) {
        final GitLineHandler h = new GitLineHandler(repository.getProject(), repository.getRoot(), flowCommand());
        setUrl(h, repository);
        h.setSilent(false);
        h.addParameters("bugfix");
        h.addParameters("track");
        h.addParameters(bugfixName);

        for (GitLineHandlerListener listener : listeners) {
            h.addLineListener(listener);
        }
        return run(repository, h, GitflowPreflight.Operation.TRACK);
    }

    @Override
    public GitCommandResult version(@NotNull Project project, GitLineHandlerListener... listeners) {
        final GitLineHandler h = new GitLineHandler(project, new File(project.getBasePath()), flowCommand());

        h.addParameters("version");

        for (GitLineHandlerListener listener : listeners) {
            h.addLineListener(listener);
        }
        return runCommand(h);
    }
}
