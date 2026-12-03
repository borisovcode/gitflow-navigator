package gitflow;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Builds the confirmation text shown before a {@code finish} operation.
 *
 * <p>Finishing is the most destructive git-flow step: it merges one or two branches,
 * creates a tag and deletes the source branch. The dialog states exactly what will
 * happen, so the operation is never a surprise.</p>
 */
public final class GitflowFinishPreview {

    private GitflowFinishPreview() {
    }

    @NotNull
    public static String describe(@NotNull String kind,
                                  @NotNull String branchName,
                                  @NotNull String developBranch,
                                  @NotNull String masterBranch,
                                  @Nullable String tagName,
                                  boolean keepBranch) {
        StringBuilder text = new StringBuilder("Git-flow will:\n");

        if (isReleaseLike(kind)) {
            text.append(" • merge '").append(branchName).append("' into '")
                    .append(masterBranch).append("' and '").append(developBranch).append("'\n");
        } else {
            text.append(" • merge '").append(branchName).append("' into '")
                    .append(developBranch).append("'\n");
        }

        if (tagName != null && !tagName.isEmpty()) {
            text.append(" • create the tag '").append(tagName).append("'\n");
        } else if (isReleaseLike(kind)) {
            text.append(" • not create a tag (disabled in Settings → Gitflow Navigator)\n");
        }

        if (keepBranch) {
            text.append(" • keep the branch '").append(branchName).append("'\n");
        } else {
            text.append(" • delete the branch '").append(branchName).append("'\n");
        }

        text.append("\nThe branch can be restored afterwards from Advanced → Restore Finished Branch.");
        return text.toString();
    }

    private static boolean isReleaseLike(@NotNull String kind) {
        return "Release".equals(kind) || "Hotfix".equals(kind);
    }
}
