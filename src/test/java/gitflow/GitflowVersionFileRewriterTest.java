package gitflow;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class GitflowVersionFileRewriterTest {

    @Test
    public void rewritesPackageJson() {
        GitflowVersionFileRewriter.Result result = GitflowVersionFileRewriter.rewrite("package.json",
                "{\n  \"name\": \"app\",\n  \"version\": \"1.4.3\",\n  \"private\": true\n}\n", "1.5.0");

        assertEquals("1.4.3", result.getOldVersion());
        assertTrue(result.getContent().contains("\"version\": \"1.5.0\""));
        assertTrue(result.getContent().contains("\"name\": \"app\""));
    }

    @Test
    public void rewritesGradleProperties() {
        GitflowVersionFileRewriter.Result result = GitflowVersionFileRewriter.rewrite("gradle.properties",
                "org.gradle.jvmargs=-Xmx2g\nversion=1.4.3\n", "1.5.0");

        assertEquals("1.4.3", result.getOldVersion());
        assertEquals("org.gradle.jvmargs=-Xmx2g\nversion=1.5.0\n", result.getContent());
    }

    @Test
    public void rewritesGroovyAndKotlinGradleVersions() {
        GitflowVersionFileRewriter.Result assigned = GitflowVersionFileRewriter.rewrite("build.gradle",
                "plugins { id 'java' }\nversion = '1.4.3'\n", "1.5.0");
        assertEquals("1.4.3", assigned.getOldVersion());
        assertTrue(assigned.getContent().contains("version = '1.5.0'"));

        GitflowVersionFileRewriter.Result call = GitflowVersionFileRewriter.rewrite("build.gradle",
                "version '1.4.3'\n", "1.5.0");
        assertEquals("1.4.3", call.getOldVersion());
        assertEquals("version '1.5.0'\n", call.getContent());

        GitflowVersionFileRewriter.Result kotlin = GitflowVersionFileRewriter.rewrite("build.gradle.kts",
                "version = \"1.4.3\"\n", "1.5.0");
        assertEquals("1.4.3", kotlin.getOldVersion());
        assertEquals("version = \"1.5.0\"\n", kotlin.getContent());
    }

    @Test
    public void rewritesOnlyTheProjectVersionInMaven() {
        String pom = "<project>\n"
                + "  <modelVersion>4.0.0</modelVersion>\n"
                + "  <parent>\n"
                + "    <groupId>com.example</groupId>\n"
                + "    <artifactId>parent</artifactId>\n"
                + "    <version>9.9.9</version>\n"
                + "  </parent>\n"
                + "  <groupId>com.example</groupId>\n"
                + "  <artifactId>app</artifactId>\n"
                + "  <version>1.4.3</version>\n"
                + "  <dependencies>\n"
                + "    <dependency>\n"
                + "      <groupId>org.example</groupId>\n"
                + "      <artifactId>lib</artifactId>\n"
                + "      <version>2.0.0</version>\n"
                + "    </dependency>\n"
                + "  </dependencies>\n"
                + "</project>\n";

        GitflowVersionFileRewriter.Result result = GitflowVersionFileRewriter.rewrite("pom.xml", pom, "1.5.0");

        assertEquals("1.4.3", result.getOldVersion());
        assertTrue(result.getContent().contains("<artifactId>parent</artifactId>\n    <version>9.9.9</version>"));
        assertTrue(result.getContent().contains("<artifactId>app</artifactId>\n  <version>1.5.0</version>"));
        assertTrue(result.getContent().contains("<artifactId>lib</artifactId>\n      <version>2.0.0</version>"));
    }

    @Test
    public void rewritesCargoPackageVersionOnly() {
        String cargo = "[package]\n"
                + "name = \"app\"\n"
                + "version = \"1.4.3\"\n"
                + "\n"
                + "[dependencies]\n"
                + "serde = { version = \"1.0.0\" }\n";

        GitflowVersionFileRewriter.Result result = GitflowVersionFileRewriter.rewrite("Cargo.toml", cargo, "1.5.0");

        assertEquals("1.4.3", result.getOldVersion());
        assertTrue(result.getContent().contains("version = \"1.5.0\""));
        assertTrue(result.getContent().contains("serde = { version = \"1.0.0\" }"));
    }

    @Test
    public void rewritesPyprojectAndHelmChartVersions() {
        GitflowVersionFileRewriter.Result pyproject = GitflowVersionFileRewriter.rewrite("pyproject.toml",
                "[project]\nname = \"app\"\nversion = \"1.4.3\"\n", "1.5.0");
        assertEquals("1.4.3", pyproject.getOldVersion());
        assertTrue(pyproject.getContent().contains("version = \"1.5.0\""));

        GitflowVersionFileRewriter.Result chart = GitflowVersionFileRewriter.rewrite("Chart.yaml",
                "apiVersion: v2\nversion: 1.4.3\nappVersion: \"1.0.0\"\n", "1.5.0");
        assertEquals("1.4.3", chart.getOldVersion());
        assertEquals("apiVersion: v2\nversion: 1.5.0\nappVersion: \"1.0.0\"\n", chart.getContent());
    }

    @Test
    public void ignoresUnsupportedOrUnmatchedFiles() {
        assertNull(GitflowVersionFileRewriter.rewrite("README.md", "# App\nversion 1.4.3\n", "1.5.0"));
        assertNull(GitflowVersionFileRewriter.rewrite("package.json", "{\n  \"name\": \"app\"\n}\n", "1.5.0"));
        assertNull(GitflowVersionFileRewriter.rewrite("pom.xml", "<project></project>\n", "1.5.0"));
    }
}
