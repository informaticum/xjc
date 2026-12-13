package de.informaticum.xjc.ast;

import static de.informaticum.xjc.ast.AstWorker.ALL_AVAILABLE_RUNTIME_CLASSES;
import static java.nio.file.Files.walkFileTree;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.nio.file.Path;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JType;
import de.informaticum.xjc.util.CodeModelAnalysis;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * Tests the resolution of type names by on-demand ({@code .*}) imports ({@code de.informaticum.xjc.ast.glob.UseGlobImport}) and within the unnamed package
 * ({@code TypeInDefaultPackage}).
 * <p>
 * Within the unnamed package, an unresolvable simple type name is correctly mapped onto the unnamed package, i.e., the fix retains the simple name there. An
 * unresolvable type name of an on-demand import of a named package is covered by {@link UnresolvableSimpleNameTest}.
 */
public class AST2CodeModelGlobImportAndDefaultPackageTest {

    private static final String GLOB = "de.informaticum.xjc.ast.glob.";

    private static final JCodeModel model = new JCodeModel();

    @BeforeClass
    public static void parseSourceFolder()
    throws IOException {
        final var root = Path.of("./src/test/jp2cm");
        final var ast2skeleton = new AST2CodeModelSkeleton();
        walkFileTree(root, new AstWorker(cu -> ast2skeleton.visit(cu, model.rootPackage())));
        final var ast2stub = new AST2CodeModelStub();
        walkFileTree(root, new AstWorker(root, ALL_AVAILABLE_RUNTIME_CLASSES, cu -> ast2stub.visit(cu, model.rootPackage())));
    }

    private static JType returnType(final String fqcn, final String method) {
        return CodeModelAnalysis.getMethod((JDefinedClass) CodeModelAnalysis.getClass(model, fqcn), method).orElseThrow().type();
    }

    @Test
    public void testTypesOfGlobImportAreResolved() {
        for (final var letter : new String[]{"A", "B", "C"}) {
            final var $type = returnType(GLOB + "UseGlobImport", "get" + letter);
            assertThat($type).isInstanceOf(JDefinedClass.class);
            assertThat($type).isSameAs(CodeModelAnalysis.getClass(model, GLOB + "sub.SomeEnum" + letter));
        }
    }

    @Test
    public void testTypeInDefaultPackageExists() {
        final var $class = CodeModelAnalysis.getClass(model, "TypeInDefaultPackage");
        assertThat($class).isInstanceOf(JDefinedClass.class);
        assertThat($class._package().isUnnamed()).isTrue();
    }

    @Test
    public void testJavaLangTypeInDefaultPackage() {
        final var $type = returnType("TypeInDefaultPackage", "name");
        assertThat($type.fullName()).isEqualTo("java.lang.String");
        assertThat($type.getClass().getName()).isEqualTo("com.sun.codemodel.JCodeModel$JReferencedClass");
    }

    @Test
    public void testUnresolvableSimpleNameInDefaultPackage() {
        assertThat(returnType("TypeInDefaultPackage", "missing").fullName()).isEqualTo("SomeMissingType");
    }

}
