package de.informaticum.xjc.ast;

import static de.informaticum.xjc.util.Assertions.assertPresent;
import static java.nio.file.FileVisitResult.CONTINUE;
import static java.util.Collections.unmodifiableMap;
import static org.slf4j.LoggerFactory.getLogger;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.FileVisitor;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseProblemException;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.symbolsolver.JavaSymbolSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JavaParserTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;
import org.slf4j.Logger;

/**
 * This custom file visitor {@link JavaParser#parse(java.io.File) parses} each {@code *.java} file and runs {@linkplain #action a specific action} on each according
 * {@linkplain CompilationUnit compilation unit}.
 */
public final class AstWorker
implements FileVisitor<Path> {

    private static final Logger LOG = getLogger(AstWorker.class);

    /**
     * When resolving java symbols and types this marker {@code boolean} limits the range of runtime classes to {@code java} or {@code javax} packages' types only.
     *
     * @see #AstWorker(boolean, Consumer)
     * @see #AstWorker(Path, boolean, Consumer)
     * @see ReflectionTypeSolver#ReflectionTypeSolver(boolean)
     */
    public static final boolean JAVA_AND_JAVAX_CLASSES_ONLY = true;

    /**
     * When resolving java symbols and types this marker {@code boolean} widens the range of runtime classes to all available types.
     *
     * @see #AstWorker(boolean, Consumer)
     * @see #AstWorker(Path, boolean, Consumer)
     * @see ReflectionTypeSolver#ReflectionTypeSolver(boolean)
     */
    public static final boolean ALL_AVAILABLE_RUNTIME_CLASSES = !JAVA_AND_JAVAX_CLASSES_ONLY;

    private final JavaParser parser;

    private final Consumer<? super CompilationUnit> action;

    private final Map<Path, String> failures = new LinkedHashMap<>();

    /**
     * Creates a new instance of this class, without resolving any java symbols and types.
     *
     * @implNote Delegates to {@link #AstWorker(JavaParser, Consumer)} by creating a new default {@link JavaParser} instance without any further configuration.
     * @param action
     *            the action to execute on each parsed {@code *.java} file
     * @see #AstWorker(boolean, Consumer)
     * @see #AstWorker(Path, Consumer)
     * @see #AstWorker(Path, boolean, Consumer)
     * @see #AstWorker(JavaSymbolSolver, Consumer)
     */
    public AstWorker(final Consumer<? super CompilationUnit> action) {
        this(new JavaParser(), action);
    }

    /**
     * Creates a new instance of this class, resolving java symbols and types by runtime classes.
     *
     * @implNote Delegates to {@link #AstWorker(JavaSymbolSolver, Consumer)} by creating a new {@link JavaSymbolSolver} instance (with a {@link TracingTypeSolver}) based on
     *           either all {@code java}/{@code javax} classes or all available runtime classes.
     * @param jreRange
     *            the range of runtime classes to be used to resolve java symbols and types (either {@link #JAVA_AND_JAVAX_CLASSES_ONLY} or {@link #ALL_AVAILABLE_RUNTIME_CLASSES})
     * @param action
     *            the action to execute on each parsed {@code *.java} file
     * @see #AstWorker(Path, Consumer)
     * @see #AstWorker(Path, boolean, Consumer)
     */
    public AstWorker(final boolean jreRange, final Consumer<? super CompilationUnit> action) {
        this(new JavaSymbolSolver(new TracingTypeSolver(new ReflectionTypeSolver(jreRange))), action);
    }

    /**
     * Creates a new instance of this class, resolving java symbols and types by source files.
     *
     * @implNote Delegates to {@link #AstWorker(JavaSymbolSolver, Consumer)} by creating a new {@link JavaSymbolSolver} instance (with a {@link TracingTypeSolver}) based on
     *           the source files within the given directory.
     * @param sources
     *            the directory of source files to be used to resolve java symbols and types
     * @param action
     *            the action to execute on each parsed {@code *.java} file
     * @see #AstWorker(boolean, Consumer)
     * @see #AstWorker(Path, boolean, Consumer)
     */
    public AstWorker(final Path sources, final Consumer<? super CompilationUnit> action) {
        this(new JavaSymbolSolver(new TracingTypeSolver(new JavaParserTypeSolver(sources))), action);
    }

    /**
     * Creates a new instance of this class, resolving java symbols and types by source files and by runtime classes.
     *
     * @implNote Delegates to {@link #AstWorker(JavaSymbolSolver, Consumer)} by creating a new {@link JavaSymbolSolver} instance (with a {@link TracingTypeSolver}) based on
     *           the source files within the given directory plus either all {@code java}/{@code javax} classes or all available runtime classes.
     * @param sources
     *            the directory of source files to be used to resolve java symbols and types
     * @param jreRange
     *            the range of runtime classes to be used to resolve java symbols and types (either {@link #JAVA_AND_JAVAX_CLASSES_ONLY} or {@link #ALL_AVAILABLE_RUNTIME_CLASSES})
     * @param action
     *            the action to execute on each parsed {@code *.java} file
     * @see #AstWorker(Path, Consumer)
     * @see #AstWorker(boolean, Consumer)
     */
    public AstWorker(final Path sources, final boolean jreRange, final Consumer<? super CompilationUnit> action) {
        this(new JavaSymbolSolver(new TracingTypeSolver(new JavaParserTypeSolver(sources), new ReflectionTypeSolver(jreRange))), action);
    }

    /**
     * Creates a new instance of this class, resolving java symbols and types by the given symbol solver.
     *
     * @implNote Delegates to {@link #AstWorker(JavaParser, Consumer)} by creating a new {@link JavaParser} instance based on the given symbol solver.
     * @param symbolSolver
     *            the solver to resolve java symbols and types
     * @param action
     *            the action to execute on each parsed {@code *.java} file
     */
    public AstWorker(final JavaSymbolSolver symbolSolver, final Consumer<? super CompilationUnit> action) {
        this(new JavaParser(new ParserConfiguration().setSymbolResolver(symbolSolver)), action);
    }

    /**
     * Creates a new instance of this class, using the given java parser.
     *
     * @param parser
     *            the java parser to use for {@code *.java} file parsing
     * @param action
     *            the action to execute on each parsed {@code *.java} file
     */
    public AstWorker(final JavaParser parser, final Consumer<? super CompilationUnit> action) {
        this.parser = parser;
        this.action = action;
    }

    /**
     * Returns all parsing failures of this file visitor.
     *
     * @return the Java source files that could not be parsed (e.g., because of syntax errors or language features beyond the parser's language level), each with the
     *         according problem description, in order of their visit
     */
    public final Map<Path, String> getFailures() {
        return unmodifiableMap(this.failures);
    }

    /**
     * @return always {@link FileVisitResult#CONTINUE}
     */
    @Override
    public final FileVisitResult preVisitDirectory(final Path directory, final BasicFileAttributes attrs)
    throws IOException {
        LOG.trace("Scanning (sub-)folder [{}] for Java source files", directory);
        return CONTINUE;
    }

    /**
     * @return always {@link FileVisitResult#CONTINUE}
     */
    @Override
    public final FileVisitResult postVisitDirectory(final Path directory, final IOException failure)
    throws IOException {
        if (failure != null) {
            LOG.warn("Failed to scan (sub-)folder [{}] completely.", directory, failure);
        }
        return CONTINUE;
    }

    /**
     * {@inheritDoc} If the visited file is a {@code *.java} file, it will be {@link JavaParser#parse(java.io.File) parsed} using the current {@link #parser}. The resulting
     * {@linkplain CompilationUnit compilation unit} will be passed into the current {@link #action}.
     *
     * @return always {@link FileVisitResult#CONTINUE}
     */
    @Override
    public final FileVisitResult visitFile(final Path file, final BasicFileAttributes attrs) {
        if (attrs.isRegularFile() && file.toString().endsWith(".java")) {
            try {
                final var compilation = this.parser.parse(file);
                if (compilation.isSuccessful()) {
                    LOG.info("Parsed Java source file [{}] successfully", file);
                    assertPresent(compilation.getResult(), () -> "The successfully parsed file [" + file + "] must have a result.");
                    compilation.getResult().ifPresent(ast -> this.action.accept(ast));
                } else {
                    LOG.error("Failed to parse Java source file [{}] because of {}", file, compilation.getProblems());
                    this.failures.put(file, compilation.getProblems().toString());
                }
            } catch (final IOException | ParseProblemException any) {
                LOG.error("Failed to parse Java source file [{}]", file, any);
                this.failures.put(file, String.valueOf(any));
            }
        } else {
            LOG.trace("Skip file [{}]", file);
        }
        return CONTINUE;
    }

    /**
     * @return always {@link FileVisitResult#CONTINUE}
     */
    @Override
    public final FileVisitResult visitFileFailed(final Path file, final IOException cause)
    throws IOException {
        LOG.warn("Cannot access specific file [{}].", file, cause);
        return CONTINUE;
    }

}
