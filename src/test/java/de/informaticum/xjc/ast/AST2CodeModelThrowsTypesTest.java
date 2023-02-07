package de.informaticum.xjc.ast;

import static de.informaticum.xjc.ast.AstWorker.ALL_AVAILABLE_RUNTIME_CLASSES;
import static de.informaticum.xjc.util.CodeModelAnalysis.allThrows;
import static java.nio.file.Files.walkFileTree;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.nio.file.Path;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import de.informaticum.xjc.util.CodeModelAnalysis;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

/**
 * No need to test {@code Exception[]} (arrays of Exception) or generic exception types, because
 * <a href="https://docs.oracle.com/javase/tutorial/java/generics/restrictions.html#cannotCatch">Java does not support generic sub-types of Throwable</a>.
 */
@RunWith(Parameterized.class)
public class AST2CodeModelThrowsTypesTest {

    @Parameters(name = "{0}#{1}()")
    public static Iterable<Object[]> data() {
        return asList(new Object[][]{ //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByJavaLangFQCN", "foobar", "com.sun.codemodel.JCodeModel$JReferencedClass", "java.lang.Exception"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByJavaLangImport", "foobar", "com.sun.codemodel.JCodeModel$JReferencedClass", "java.lang.Exception"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByMethodTypeParameter", "foo", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.types.overrides.Exception"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByMethodTypeParameter", "bar", "com.sun.codemodel.JTypeVar", "Exception"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByNested", "foo", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.types.overrides.ReturnByNested.Exception"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByNested", "bar", "com.sun.codemodel.JTypeVar", "Exception"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByPackageFQCN", "foo", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.types.overrides.Exception"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByPackageFQCN", "bar", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.types.overrides.Exception"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByPackageImplicit", "foo", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.types.overrides.Exception"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByPackageImplicit", "bar", "com.sun.codemodel.JTypeVar", "Exception"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByPackageImport", "foo", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.types.overrides.Exception"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByPackageImport", "bar", "com.sun.codemodel.JTypeVar", "Exception"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByTypeParameter", "foo", "com.sun.codemodel.JTypeVar", "Exception"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByTypeParameter", "bar", "com.sun.codemodel.JTypeVar", "Exception"}, //
            {"de.informaticum.xjc.ast.types.straight.MissingByFQCN", "someText", "com.sun.codemodel.JDirectClass", "de.informaticum.xjc.ast.missing.Failure"}, //
            {"de.informaticum.xjc.ast.types.straight.MissingByFQCN", "someString", "com.sun.codemodel.JDirectClass", "de.informaticum.xjc.ast.missing.Exception"}, //
            {"de.informaticum.xjc.ast.types.straight.MissingByImport", "someText", "com.sun.codemodel.JDirectClass", "de.informaticum.xjc.ast.missing.Failure"}, //
            {"de.informaticum.xjc.ast.types.straight.MissingByImport", "someString", "com.sun.codemodel.JDirectClass", "de.informaticum.xjc.ast.missing.Exception"}, //
            {"de.informaticum.xjc.ast.types.straight.RefererByFQCN", "someText", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.foreign.Failure"}, //
            {"de.informaticum.xjc.ast.types.straight.RefererByFQCN", "someString", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.foreign.Exception"}, //
            {"de.informaticum.xjc.ast.types.straight.RefererByImport", "someText", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.foreign.Failure"}, //
            {"de.informaticum.xjc.ast.types.straight.RefererByImport", "someString", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.foreign.Exception"}, //
        });
    }

    private static JCodeModel model = new JCodeModel();

    @BeforeClass
    public static void parseSourceFolder()
    throws IOException {
        final var root = Path.of("./src/test/jp2cm");

        final var ast2skeleton = new AST2CodeModelSkeleton();
        final var skeletonWorker = new AstWorker(cu -> ast2skeleton.visit(cu, model.rootPackage()));
        walkFileTree(root, skeletonWorker);

        final var ast2stub = new AST2CodeModelStub();
        final var stubWorker = new AstWorker(root, ALL_AVAILABLE_RUNTIME_CLASSES, cu -> ast2stub.visit(cu, model.rootPackage()));
        walkFileTree(root, stubWorker);
    }

    @Parameter(0)
    public String fqcn;

    @Parameter(1)
    public String methodName;

    @Parameter(2)
    public String throwType;

    @Parameter(3)
    public String throwName;

    @Test
    public void testExistence() {
        final var $class = CodeModelAnalysis.getClass(model, this.fqcn);
        assertThat($class).isNotNull();
    }

    @Test
    public void testMethodExistence() {
        final var $class = CodeModelAnalysis.getClass(model, this.fqcn);
        assertThat($class).isNotNull();
        assertThat($class).isInstanceOf(JDefinedClass.class);
        final var $Class = (JDefinedClass) $class;
        final var $method = CodeModelAnalysis.getMethod($Class, this.methodName);
        assertThat($method).isNotNull().isPresent();
        assertThat($method.get().name()).isEqualTo(this.methodName);
    }

    @Test
    public void testMethodThrowType()
    throws Exception {
        final var $class = CodeModelAnalysis.getClass(model, this.fqcn);
        assertThat($class).isNotNull();
        assertThat($class).isInstanceOf(JDefinedClass.class);
        final var $Class = (JDefinedClass) $class;
        final var $method = CodeModelAnalysis.getMethod($Class, this.methodName);
        assertThat($method).isNotNull().isPresent();
        final var types = allThrows($method.get());
        assertThat(types).hasSize(1);
        final var type = types.iterator().next();
        assertThat(type).isInstanceOf(Class.forName(this.throwType));
    }


    @Test
    public void testMethodThrowName()
    throws Exception {
        final var $class = CodeModelAnalysis.getClass(model, this.fqcn);
        assertThat($class).isNotNull();
        assertThat($class).isInstanceOf(JDefinedClass.class);
        final var $Class = (JDefinedClass) $class;
        final var $method = CodeModelAnalysis.getMethod($Class, this.methodName);
        assertThat($method).isNotNull().isPresent();
        final var types = allThrows($method.get());
        assertThat(types).hasSize(1);
        final var type = types.iterator().next();
        assertThat(type.fullName()).isEqualTo(this.throwName);
    }

}
