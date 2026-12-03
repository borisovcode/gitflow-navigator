package gitflow;

import com.intellij.openapi.diagnostic.Logger;
import git4idea.commands.GitCommand;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Provides the {@code git flow} command for {@link git4idea.commands.GitLineHandler}.
 *
 * <p>{@code GitCommand} is {@code final} and its {@code write(String)} factory is private, so
 * reflection is the only way to hand a custom subcommand to the Git platform. This class keeps
 * that single reflective access point, resolves it exactly once and degrades gracefully instead
 * of failing with a {@link NullPointerException} when a future IDE build changes the API.</p>
 */
public final class GitFlowCommand {

    private static final Logger LOG = Logger.getInstance(GitFlowCommand.class);
    private static final String COMMAND_NAME = "flow";

    private static final Object LOCK = new Object();

    private static volatile GitCommand resolvedCommand;
    private static volatile boolean resolutionAttempted;

    private GitFlowCommand() {
    }

    /**
     * Returns the {@code git flow} command, or {@code null} if this IDE build does not expose
     * a way to create it. The result is cached.
     */
    @Nullable
    public static GitCommand get() {
        if (!resolutionAttempted) {
            synchronized (LOCK) {
                if (!resolutionAttempted) {
                    resolvedCommand = resolve();
                    resolutionAttempted = true;
                }
            }
        }
        return resolvedCommand;
    }

    /**
     * Returns {@code true} if the {@code git flow} command can be created on this IDE build.
     */
    public static boolean isAvailable() {
        return get() != null;
    }

    @Nullable
    private static GitCommand resolve() {
        try {
            Method write = GitCommand.class.getDeclaredMethod("write", String.class);
            write.setAccessible(true);
            return (GitCommand) write.invoke(null, COMMAND_NAME);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            LOG.warn("Git4Idea does not expose GitCommand.write(String); 'git flow' cannot be executed", e);
            return null;
        } catch (RuntimeException e) {
            // For example InaccessibleObjectException under stricter module encapsulation.
            LOG.warn("Cannot access GitCommand.write(String); 'git flow' cannot be executed", e);
            return null;
        }
    }
}
