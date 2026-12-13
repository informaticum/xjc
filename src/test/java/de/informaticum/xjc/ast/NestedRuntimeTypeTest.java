package de.informaticum.xjc.ast;

import static de.informaticum.xjc.ast.AstWorker.ALL_AVAILABLE_RUNTIME_CLASSES;
import static java.nio.file.Files.walkFileTree;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.nio.file.Path;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import de.informaticum.xjc.util.CodeModelAnalysis;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * Proves a known flaw: A resolved nested runtime type (e.g. {@code java.lang.Thread.State}) is not mapped onto a code-model class of the runtime class, but onto a placeholder
 * ({@code JDirectClass}) without super class and interfaces. {@code AST2CodeModelUtil} passes the canonical name ({@code java.lang.Thread.State}) to
 * {@code CodeModelAnalysis.getClass}, i.e., to {@link JCodeModel#ref(String)}, which cannot load the class by that name (the binary name is {@code java.lang.Thread$State}) and
 * silently falls back to a placeholder.
 */
public class NestedRuntimeTypeTest {

    private static final JCodeModel model = new JCodeModel();

    private static JDefinedClass $Pure;

    private static JDefinedClass $Importing;

    @BeforeClass
    public static void parseSourceFolder()
    throws IOException {
        final var root = Path.of("./src/test/jp2cm");
        final var ast2skeleton = new AST2CodeModelSkeleton();
        walkFileTree(root, new AstWorker(cu -> ast2skeleton.visit(cu, model.rootPackage())));
        final var ast2stub = new AST2CodeModelStub();
        walkFileTree(root, new AstWorker(root, ALL_AVAILABLE_RUNTIME_CLASSES, cu -> ast2stub.visit(cu, model.rootPackage())));
        $Pure = (JDefinedClass) CodeModelAnalysis.getClass(model, "de.informaticum.xjc.ast.javalang.PureJavaLangFanboy");
        $Importing = (JDefinedClass) CodeModelAnalysis.getClass(model, "de.informaticum.xjc.ast.javalang.ImportingJavaLangFanboy");
    }

    private static void assertPlaceholder(final JDefinedClass $Class, final String method, final String fullName) {
        final var $type = CodeModelAnalysis.getMethod($Class, method).orElseThrow().type();
        assertThat($type.fullName()).isEqualTo(fullName);
        assertThat($type.getClass().getName()).isEqualTo("com.sun.codemodel.JDirectClass").isNotEqualTo("com.sun.codemodel.JCodeModel$JReferencedClass");
    }

    @Test
    public void nestedJavaLangTypeWithoutImportIsPlaceholder() {
        assertPlaceholder($Pure, "getInstanceOfJavaLangThreadState", "java.lang.Thread.State");
        assertPlaceholder($Pure, "getInstanceOfJavaLangProcessBuilderRedirectType", "java.lang.ProcessBuilder.Redirect.Type");
    }

    @Test
    public void nestedJavaLangTypeWithImportIsPlaceholder() {
        assertPlaceholder($Importing, "getInstanceOfJavaLangThreadState", "java.lang.Thread.State");
        assertPlaceholder($Importing, "getInstanceOfJavaLangProcessBuilderRedirectType", "java.lang.ProcessBuilder.Redirect.Type");
    }

    @Test
    public void placeholderLacksHierarchy() {
        // java.lang.Thread.State is an enum, so its super class is java.lang.Enum; the placeholder claims java.lang.Object
        final var $type = CodeModelAnalysis.getMethod($Pure, "getInstanceOfJavaLangThreadState").orElseThrow().type().boxify();
        assertThat($type._extends().fullName()).isEqualTo("java.lang.Object").isNotEqualTo("java.lang.Enum");
    }

}
