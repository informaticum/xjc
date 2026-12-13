package de.informaticum.xjc.ast;

import static com.github.javaparser.ParserConfiguration.LanguageLevel.JAVA_17;
import static java.nio.file.Files.createDirectories;
import static java.nio.file.Files.walkFileTree;
import static java.nio.file.Files.writeString;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.nio.file.Path;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.symbolsolver.JavaSymbolSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JavaParserTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;
import com.sun.codemodel.ClassType;
import com.sun.codemodel.JClass;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;

/**
 * Tests the three AST visitors ({@link AST2CodeModelSkeleton}, {@link AST2CodeModelStub}, {@link AST2CodeModelUnmarker}) for the kinds of types and compilation units that the
 * other tests do not cover: enums, annotation types, records, and compilation units without a primary type ({@code package-info.java}).
 * <p>
 * Records require a Java language level of at least 16. The plug-in itself parses on the default level (Java 11); this test configures Java 17 to cover the visitors'
 * record handling.
 */
public class AST2CodeModelVisitorsTest {

    @ClassRule
    public static final TemporaryFolder folder = new TemporaryFolder();

    private static final JCodeModel model = new JCodeModel();

    @BeforeClass
    public static void parseSources()
    throws IOException {
        final var root = folder.getRoot().toPath();
        final var pkg = createDirectories(root.resolve("probe"));
        writeString(pkg.resolve("package-info.java"), "package probe;");
        writeString(pkg.resolve("Colour.java"), "package probe; public enum Colour implements Runnable { RED, GREEN; public void run() {} }");
        writeString(pkg.resolve("Marker.java"), "package probe; public @interface Marker { String value() default \"\"; }");
        // note: the symbol solver of javaparser cannot resolve types within records that refer to the record itself
        writeString(pkg.resolve("Point.java"), "package probe; public record Point(int x, int y) implements Runnable { public void run() {} }");
        final var ast2skeleton = new AST2CodeModelSkeleton();
        walkFileTree(root, new AstWorker(parser(root), cu -> ast2skeleton.visit(cu, model.rootPackage())));
        final var ast2stub = new AST2CodeModelStub();
        walkFileTree(root, new AstWorker(parser(root), cu -> ast2stub.visit(cu, model.rootPackage())));
        final var ast2unmarker = new AST2CodeModelUnmarker();
        walkFileTree(root, new AstWorker(parser(root), cu -> ast2unmarker.visit(cu, model.rootPackage())));
    }

    private static JavaParser parser(final Path root) {
        final var solver = new JavaSymbolSolver(new CombinedTypeSolver(new JavaParserTypeSolver(root), new ReflectionTypeSolver()));
        return new JavaParser(new ParserConfiguration().setLanguageLevel(JAVA_17).setSymbolResolver(solver));
    }

    private static JDefinedClass type(final String name) {
        final var $Class = model._getClass("probe." + name);
        assertThat($Class).as("code-model class probe.%s", name).isNotNull();
        return $Class;
    }

    @Test
    public void testEnum() {
        final var $Colour = type("Colour");
        assertThat($Colour.getClassType()).isEqualTo(ClassType.ENUM);
        assertThat($Colour._implements()).toIterable().extracting(JClass::fullName).containsExactly("java.lang.Runnable");
        assertThat($Colour.isHidden()).isTrue();
        assertThat($Colour.annotations()).isEmpty();
    }

    @Test
    public void testAnnotationType() {
        final var $Marker = type("Marker");
        assertThat($Marker.getClassType()).isEqualTo(ClassType.ANNOTATION_TYPE_DECL);
        assertThat($Marker.annotations()).isEmpty();
    }

    @Test
    public void testRecord() {
        // records are mapped onto classes (the code-model has no record types)
        final var $Point = type("Point");
        assertThat($Point.getClassType()).isEqualTo(ClassType.CLASS);
        assertThat($Point._implements()).toIterable().extracting(JClass::fullName).containsExactly("java.lang.Runnable");
        assertThat($Point.annotations()).isEmpty();
    }

    @Test
    public void testCompilationUnitWithoutPrimaryTypeCreatesNothing() {
        assertThat(model._package("probe").classes()).toIterable().extracting(JDefinedClass::name).containsExactlyInAnyOrder("Colour", "Marker", "Point");
    }

}
