package gitflow;

import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Remembers the last branches finished with git-flow, so a branch that was deleted by
 * {@code finish} can be restored at the exact commit it pointed to.
 *
 * <p>Restoring only re-creates the branch; it never rewrites history, which makes it safe
 * to offer as an undo for the destructive half of {@code finish}.</p>
 */
@Service(Service.Level.PROJECT)
@State(name = "GitflowFinishedBranches", storages = @Storage("gitflowNavigatorHistory.xml"))
public final class GitflowRecentFinishes implements PersistentStateComponent<GitflowRecentFinishes.State> {

    static final int MAX_ENTRIES = 10;

    public static final class Entry {
        public String branchName = "";
        public String revision = "";
        public long finishedAt;

        public Entry() {
        }

        public Entry(@NotNull String branchName, @NotNull String revision, long finishedAt) {
            this.branchName = branchName;
            this.revision = revision;
            this.finishedAt = finishedAt;
        }
    }

    public static final class State {
        public List<Entry> entries = new ArrayList<>();
    }

    private State state = new State();

    @NotNull
    public static GitflowRecentFinishes getInstance(@NotNull Project project) {
        return project.getService(GitflowRecentFinishes.class);
    }

    @NotNull
    @Override
    public State getState() {
        return state;
    }

    @Override
    public void loadState(@NotNull State state) {
        this.state = state;
    }

    public void record(@NotNull String branchName, @Nullable String revision) {
        if (revision == null || revision.isEmpty()) {
            return;
        }
        addEntry(state.entries, new Entry(branchName, revision, System.currentTimeMillis()), MAX_ENTRIES);
    }

    @NotNull
    public List<Entry> getEntries() {
        return Collections.unmodifiableList(state.entries);
    }

    public void forget(@NotNull Entry entry) {
        state.entries.remove(entry);
    }

    /**
     * Inserts a new entry at the top, removes an older entry for the same branch and keeps
     * the list bounded. Kept static and free of platform types so it can be unit tested.
     */
    static void addEntry(@NotNull List<Entry> entries, @NotNull Entry entry, int maxEntries) {
        entries.removeIf(existing -> Objects.equals(existing.branchName, entry.branchName));
        entries.add(0, entry);
        while (entries.size() > maxEntries) {
            entries.remove(entries.size() - 1);
        }
    }
}
