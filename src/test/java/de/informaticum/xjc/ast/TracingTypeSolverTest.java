package de.informaticum.xjc.ast;

import static de.informaticum.xjc.ast.AstWorker.JAVA_AND_JAVAX_CLASSES_ONLY;
import static java.nio.file.Files.createDirectories;
import static java.nio.file.Files.walkFileTree;
import static java.nio.file.Files.writeString;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.slf4j.LoggerFactory;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

/**
 * Tests the {@link TracingTypeSolver}: it resolves types like {@link com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver} and logs each request and
 * its result on trace level. Requires logback as test logging implementation.
 */
public class TracingTypeSolverTest {

    private static final Logger LOG = (Logger) LoggerFactory.getLogger(TracingTypeSolver.class);

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private final Level originalLevel = LOG.getLevel();

    private final ListAppender<ILoggingEvent> appender = new ListAppender<>();

    @Before
    public void attachAppender() {
        this.appender.start();
        LOG.addAppender(this.appender);
    }

    @After
    public void detachAppenderAndRestoreLevel() {
        LOG.detachAppender(this.appender);
        LOG.setLevel(this.originalLevel);
    }

    private String[] messages() {
        return this.appender.list.stream().map(ILoggingEvent::getFormattedMessage).toArray(String[]::new);
    }

    @Test
    public void testTracesSolvedAndUnsolvedTypes() {
        LOG.setLevel(Level.TRACE);
        final var solver = new TracingTypeSolver(new ReflectionTypeSolver(JAVA_AND_JAVAX_CLASSES_ONLY));
        assertThat(solver.tryToSolveType("java.lang.String").isSolved()).isTrue();
        assertThat(solver.tryToSolveType("no.such.Type").isSolved()).isFalse();
        assertThat(this.messages()).containsExactly("Incoming resolve request for type name [java.lang.String].",
                                                    "Resolved type name [java.lang.String] with [java.lang.String].",
                                                    "Incoming resolve request for type name [no.such.Type].",
                                                    "Failed to resolve type name [no.such.Type].");
    }

    @Test
    public void testResolvesWithoutTracingIfTraceIsDisabled() {
        LOG.setLevel(Level.DEBUG);
        final var solver = new TracingTypeSolver(new ReflectionTypeSolver(JAVA_AND_JAVAX_CLASSES_ONLY));
        assertThat(solver.tryToSolveType("java.lang.String").isSolved()).isTrue();
        assertThat(solver.tryToSolveType("no.such.Type").isSolved()).isFalse();
        assertThat(this.messages()).isEmpty();
    }

    @Test
    public void testAstWorkerResolvesTypesWithTracing()
    throws IOException {
        LOG.setLevel(Level.TRACE);
        final var root = this.folder.getRoot().toPath();
        final var bar = createDirectories(root.resolve("bar")); // the source solver expects the package layout
        writeString(bar.resolve("Foo.java"), "package bar; public class Foo { public Baz baz() { return null; } }");
        writeString(bar.resolve("Baz.java"), "package bar; public class Baz {}");
        final var resolved = new StringBuilder();
        walkFileTree(root, new AstWorker(root, JAVA_AND_JAVAX_CLASSES_ONLY,
                                         cu -> cu.findAll(MethodDeclaration.class).forEach(m -> resolved.append(m.getType().resolve().describe()))));
        assertThat(resolved).hasToString("bar.Baz");
        assertThat(this.messages()).contains("Resolved type name [bar.Baz] with [bar.Baz].");
    }

}
