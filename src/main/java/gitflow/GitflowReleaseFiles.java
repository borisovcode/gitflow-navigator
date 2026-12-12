package gitflow;

import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VfsUtil;
import com.intellij.openapi.vfs.VfsUtilCore;
import com.intellij.openapi.vfs.VirtualFile;
import git4idea.repo.GitRepository;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Reads version files from the repository root and applies the version chosen
 * in the release cockpit.
 *
 * <p>Reading happens in a background task. Applying happens on the EDT inside a
 * write command, after {@code git flow release start} has created the release
 * branch, so the edit lands on the new branch and can be reviewed and committed
 * together with the release changes.</p>
 */
public final class GitflowReleaseFiles {

    private static final Logger LOG = Logger.getInstance(GitflowReleaseFiles.class);

    private GitflowReleaseFiles() {
    }

    public static final class Candidate {
        private final Path path;
        private final String fileName;
        private final String content;

        Candidate(@NotNull Path path, @NotNull String fileName, @NotNull String content) {
            this.path = path;
            this.fileName = fileName;
            this.content = content;
        }

        @NotNull
        public String getFileName() {
            return fileName;
        }

        @NotNull
        public String getContent() {
            return content;
        }
    }

    public static final class Rewrite {
        private final Candidate candidate;
        private final String oldVersion;
        private final String newVersion;

        Rewrite(@NotNull Candidate candidate,
                @NotNull String oldVersion,
                @NotNull String newVersion) {
            this.candidate = candidate;
            this.oldVersion = oldVersion;
            this.newVersion = newVersion;
        }

        @NotNull
        public String getFileName() {
            return candidate.fileName;
        }

        @NotNull
        public String getOldVersion() {
            return oldVersion;
        }

        @NotNull
        public String getNewVersion() {
            return newVersion;
        }
    }

    /**
     * Reads every supported file in the repository root. Must not be called on
     * the EDT because it performs file I/O.
     */
    @NotNull
    public static List<Candidate> load(@NotNull GitRepository repository) {
        Path root = repository.getRoot().toNioPath();
        List<Candidate> candidates = new ArrayList<>();
        for (String fileName : GitflowVersionFileRewriter.supportedFileNames()) {
            Path path = root.resolve(fileName);
            if (!Files.isRegularFile(path)) {
                continue;
            }
            try {
                String content = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
                candidates.add(new Candidate(path, fileName, content));
            } catch (IOException e) {
                LOG.warn("Could not read " + path, e);
            }
        }
        return candidates;
    }

    /**
     * Computes the edits for a version without writing anything. Safe to call
     * on the EDT: it only works on the content captured by {@link #load}.
     */
    @NotNull
    public static List<Rewrite> plan(@NotNull List<Candidate> candidates, @NotNull String newVersion) {
        List<Rewrite> rewrites = new ArrayList<>();
        for (Candidate candidate : candidates) {
            GitflowVersionFileRewriter.Result result =
                    GitflowVersionFileRewriter.rewrite(candidate.fileName, candidate.content, newVersion);
            if (result != null) {
                rewrites.add(new Rewrite(candidate, result.getOldVersion(), newVersion));
            }
        }
        return rewrites;
    }

    /**
     * Applies the planned version changes on the EDT. Each file is re-read and
     * rewritten again, so concurrent edits made while the dialog was open are
     * preserved instead of overwritten with stale content.
     *
     * @return the names of the files that were actually updated
     */
    @NotNull
    public static List<String> apply(@NotNull Project project, @NotNull List<Rewrite> rewrites) {
        if (rewrites.isEmpty()) {
            return Collections.emptyList();
        }

        List<String> applied = new ArrayList<>();
        WriteCommandAction.runWriteCommandAction(project, () -> {
            for (Rewrite rewrite : rewrites) {
                VirtualFile file = VfsUtil.findFileByIoFile(rewrite.candidate.path.toFile(), true);
                if (file == null || !file.isWritable()) {
                    continue;
                }
                try {
                    Document document = FileDocumentManager.getInstance().getDocument(file);
                    String current = document != null ? document.getText() : VfsUtilCore.loadText(file);
                    GitflowVersionFileRewriter.Result fresh =
                            GitflowVersionFileRewriter.rewrite(rewrite.getFileName(), current, rewrite.newVersion);
                    if (fresh == null) {
                        continue;
                    }
                    if (document != null) {
                        document.setText(fresh.getContent());
                        FileDocumentManager.getInstance().saveDocument(document);
                    } else {
                        VfsUtil.saveText(file, fresh.getContent());
                    }
                    applied.add(rewrite.getFileName());
                } catch (IOException e) {
                    LOG.warn("Could not update " + file.getPath(), e);
                }
            }
        });
        return applied;
    }
}
