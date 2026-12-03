package gitflow;

import git4idea.repo.GitRepository;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Prevents two {@code git flow} operations from running on the same repository at the same time.
 *
 * <p>Operations run in background tasks and the actions do not disable themselves while they
 * work, so a second click (for example "Finish" twice, or "Publish" during "Finish") used to
 * start a second process against the same working tree.</p>
 */
public final class GitflowOperationLock {

    private static final Set<String> RUNNING = ConcurrentHashMap.newKeySet();

    private GitflowOperationLock() {
    }

    /**
     * Marks the repository as busy.
     *
     * @return {@code true} if the caller acquired the lock, {@code false} if an operation is
     * already running for this repository
     */
    public static boolean tryAcquire(@NotNull GitRepository repository) {
        return tryAcquire(key(repository));
    }

    public static void release(@NotNull GitRepository repository) {
        release(key(repository));
    }

    public static boolean isBusy(@NotNull GitRepository repository) {
        return isBusy(key(repository));
    }

    public static boolean tryAcquire(@NotNull String repositoryKey) {
        return RUNNING.add(repositoryKey);
    }

    public static void release(@NotNull String repositoryKey) {
        RUNNING.remove(repositoryKey);
    }

    public static boolean isBusy(@NotNull String repositoryKey) {
        return RUNNING.contains(repositoryKey);
    }

    @NotNull
    private static String key(@NotNull GitRepository repository) {
        return repository.getRoot().getPath();
    }
}
