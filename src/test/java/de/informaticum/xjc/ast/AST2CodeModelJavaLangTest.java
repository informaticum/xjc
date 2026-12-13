package de.informaticum.xjc.ast;

import static de.informaticum.xjc.ast.AstWorker.ALL_AVAILABLE_RUNTIME_CLASSES;
import static java.nio.file.Files.walkFileTree;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.nio.file.Path;
import org.assertj.core.api.SoftAssertions;
import com.sun.codemodel.JClass;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JMethod;
import de.informaticum.xjc.util.CodeModelAnalysis;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * Tests the return types of the test sources {@code PureJavaLangFanboy} (types of package {@code java.lang} without import) and {@code ImportingJavaLangFanboy} (the same types,
 * the nested ones imported, e.g., {@code import java.lang.Thread.State;}).
 * <p>
 * Each method is named {@code getInstanceOfJavaLang} followed by the canonical name of its return type without dots (e.g., {@code getInstanceOfJavaLangThreadState} returns
 * {@code java.lang.Thread.State}), so the expected type is derived from the method name.
 * <p>
 * Nested types are mapped onto placeholders instead of runtime classes (a known flaw, see {@link NestedRuntimeTypeTest}); so the kind of type is tested for top-level types only.
 */
public class AST2CodeModelJavaLangTest {

    private static final String PREFIX = "getInstanceOfJavaLang";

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

    private static boolean isNested(final JClass $type) {
        return $type.fullName().substring("java.lang.".length()).contains(".");
    }

    private static void assertReturnTypes(final JDefinedClass $Class) {
        assertThat($Class.methods()).hasSize(117);
        final var softly = new SoftAssertions();
        for (final JMethod $method : $Class.methods()) {
            assertThat($method.name()).startsWith(PREFIX);
            final var $type = $method.type().boxify().erasure();
            softly.assertThat($type.fullName()).as($method.name()).startsWith("java.lang.");
            softly.assertThat(PREFIX + $type.fullName().substring("java.lang.".length()).replace(".", "")).as($method.name()).isEqualTo($method.name());
            if (!isNested($type)) {
                softly.assertThat($type.getClass().getName()).as($method.name()).isEqualTo("com.sun.codemodel.JCodeModel$JReferencedClass");
            }
        }
        softly.assertAll();
    }

    @Test
    public void testJavaLangTypesWithoutImport() {
        assertReturnTypes($Pure);
    }

    @Test
    public void testJavaLangTypesWithImport() {
        assertReturnTypes($Importing);
    }

    @Test
    public void testBothVariantsAreMappedEqually() {
        for (final var $method : $Pure.methods()) {
            final var $twin = $Importing.methods().stream().filter(m -> m.name().equals($method.name())).findFirst();
            assertThat($twin).as($method.name()).isPresent();
            assertThat($twin.get().type().fullName()).as($method.name()).isEqualTo($method.type().fullName());
        }
    }

}
