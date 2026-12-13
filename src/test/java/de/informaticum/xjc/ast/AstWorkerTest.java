package de.informaticum.xjc.ast;

import static de.informaticum.xjc.ast.AstWorker.JAVA_AND_JAVAX_CLASSES_ONLY;
import static java.nio.file.FileVisitResult.CONTINUE;
import static java.nio.file.Files.readAttributes;
import static java.nio.file.Files.walkFileTree;
import static java.nio.file.Files.writeString;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import com.github.javaparser.ast.CompilationUnit;

/**
 * Tests the {@link AstWorker}: all constructors, and the handling of non-Java files, unparsable files, and file system failures.
 */
public class AstWorkerTest {

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void testAllConstructorsParseJavaFilesOnly()
    throws IOException {
        final var root = this.folder.getRoot().toPath();
        writeString(root.resolve("Foo.java"), "package bar; public class Foo implements Runnable { public void run() {} }");
        writeString(root.resolve("README.txt"), "no Java source");
        for (final var worker : new ArrayList<java.util.function.Function<java.util.List<CompilationUnit>, AstWorker>>(java.util.List.of(
                parsed -> new AstWorker(parsed::add),
                parsed -> new AstWorker(JAVA_AND_JAVAX_CLASSES_ONLY, parsed::add),
                parsed -> new AstWorker(root, parsed::add),
                parsed -> new AstWorker(root, JAVA_AND_JAVAX_CLASSES_ONLY, parsed::add)))) {
            final var parsed = new ArrayList<CompilationUnit>();
            walkFileTree(root, worker.apply(parsed));
            assertThat(parsed).hasSize(1);
            assertThat(parsed.get(0).getPrimaryTypeName()).contains("Foo");
        }
    }

    @Test
    public void testUnparsableAndUnreadableFilesAreSkipped()
    throws IOException {
        final var root = this.folder.getRoot().toPath();
        final var broken = writeString(root.resolve("Broken.java"), "this is no Java");
        final var parsed = new ArrayList<CompilationUnit>();
        final var worker = new AstWorker(parsed::add);
        final BasicFileAttributes attributes = readAttributes(broken, BasicFileAttributes.class);
        // syntax error
        assertThat(worker.visitFile(broken, attributes)).isEqualTo(CONTINUE);
        // file vanished after scanning
        assertThat(worker.visitFile(root.resolve("Vanished.java"), attributes)).isEqualTo(CONTINUE);
        assertThat(parsed).isEmpty();
        // both failures are recorded (for reporting by the plug-in)
        assertThat(worker.getFailures()).containsOnlyKeys(broken, root.resolve("Vanished.java"));
    }

    @Test
    public void testFileSystemFailuresDoNotAbortTheScan()
    throws IOException {
        final var root = this.folder.getRoot().toPath();
        final var worker = new AstWorker(cu -> {});
        assertThat(worker.preVisitDirectory(root, readAttributes(root, BasicFileAttributes.class))).isEqualTo(CONTINUE);
        assertThat(worker.postVisitDirectory(root, null)).isEqualTo(CONTINUE);
        assertThat(worker.postVisitDirectory(root, new IOException("simulated"))).isEqualTo(CONTINUE);
        assertThat(worker.visitFileFailed(root.resolve("Foo.java"), new IOException("simulated"))).isEqualTo(CONTINUE);
    }

}
