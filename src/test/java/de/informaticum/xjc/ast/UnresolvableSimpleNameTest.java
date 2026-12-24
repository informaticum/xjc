package de.informaticum.xjc.ast;

import static de.informaticum.xjc.ast.AstWorker.ALL_AVAILABLE_RUNTIME_CLASSES;
import static java.nio.file.Files.walkFileTree;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.nio.file.Path;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JMethod;
import de.informaticum.xjc.util.CodeModelAnalysis;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * Proves the fix of a known flaw: A simple type name that is neither imported nor resolvable (neither as test source nor as runtime class) is mapped onto a type of the own package (it
 * was mapped onto the unnamed package before). A type of a named package cannot refer to a type of the unnamed package at all; without an on-demand import, the only candidate is
 * a type of the same package.
 * <p>
 * The test sources are {@code de.informaticum.xjc.ast.parameters.unresolvable.ConsumesUnimportedText}, whose method {@code someMethod} consumes and returns {@code Text}, and
 * {@code de.informaticum.xjc.ast.glob.UseMissingGlobImport} with an on-demand import of a package that does not exist. In the latter case, both the own package and the imported
 * package are candidates; the own package is chosen, since it takes precedence over on-demand imports. Within the unnamed package, the simple name is retained (see
 * {@link AST2CodeModelGlobImportAndDefaultPackageTest#testUnresolvableSimpleNameInDefaultPackage()}).
 */
public class UnresolvableSimpleNameTest {

    private static final String UNRESOLVABLE = "de.informaticum.xjc.ast.parameters.unresolvable.";

    private static final JCodeModel model = new JCodeModel();

    private static JMethod $method;

    @BeforeClass
    public static void parseSourceFolder()
    throws IOException {
        final var root = Path.of("./src/test/jp2cm");
        final var ast2skeleton = new AST2CodeModelSkeleton();
        walkFileTree(root, new AstWorker(cu -> ast2skeleton.visit(cu, model.rootPackage())));
        final var ast2stub = new AST2CodeModelStub();
        walkFileTree(root, new AstWorker(root, ALL_AVAILABLE_RUNTIME_CLASSES, cu -> ast2stub.visit(cu, model.rootPackage())));
        final var $Class = (JDefinedClass) CodeModelAnalysis.getClass(model, UNRESOLVABLE + "ConsumesUnimportedText");
        final var $methods = $Class.methods().stream().filter(m -> "someMethod".equals(m.name())).collect(toList());
        assertThat($methods).hasSize(1);
        $method = $methods.get(0);
    }

    @Test
    public void unresolvableParameterTypeIsMappedOntoOwnPackage() {
        assertThat($method.params().get(0).type().fullName()).isEqualTo(UNRESOLVABLE + "Text");
    }

    @Test
    public void unresolvableReturnTypeIsMappedOntoOwnPackage() {
        assertThat($method.type().fullName()).isEqualTo(UNRESOLVABLE + "Text");
    }

    @Test
    public void typeOfMissingGlobImportIsMappedOntoOwnPackage() {
        final var $Class = (JDefinedClass) CodeModelAnalysis.getClass(model, "de.informaticum.xjc.ast.glob.UseMissingGlobImport");
        final var $type = CodeModelAnalysis.getMethod($Class, "getMissing").orElseThrow().type();
        assertThat($type.fullName()).isEqualTo("de.informaticum.xjc.ast.glob.SomeMissingType");
    }

}
