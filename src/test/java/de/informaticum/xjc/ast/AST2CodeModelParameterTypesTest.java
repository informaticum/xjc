package de.informaticum.xjc.ast;

import static de.informaticum.xjc.ast.AstWorker.ALL_AVAILABLE_RUNTIME_CLASSES;
import static java.nio.file.Files.walkFileTree;
import static java.util.Arrays.asList;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.nio.file.Path;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JMethod;
import com.sun.codemodel.JType;
import de.informaticum.xjc.util.CodeModelAnalysis;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

/**
 * Tests the parameter types of the methods that {@link AST2CodeModelStub} amends, using the test sources of package {@code de.informaticum.xjc.ast.parameters}.
 * <p>
 * Each test source declares a method {@code someMethod} with a single parameter whose type equals the return type. The cases cover {@code java.lang.String} (implicitly, by
 * import, and by FQCN), types given as test source (shadowing {@code String} by import and by an inner class, inner and nested types, by FQCN), runtime classes outside
 * {@code java.lang} (by import, by FQCN, as array), methods of enums and interfaces, and types that cannot be resolved (by import, by FQCN, and without import). A parameter type
 * given as test source must be the very same {@link JDefinedClass} as the one in the code model.
 */
@RunWith(Parameterized.class)
public class AST2CodeModelParameterTypesTest {

    private static final String P = "de.informaticum.xjc.ast.parameters.";

    private static final String ARRAY = "com.sun.codemodel.JArrayClass";

    private static final String DEFINED = "com.sun.codemodel.JDefinedClass";

    private static final String DIRECT = "com.sun.codemodel.JDirectClass";

    private static final String REFERENCED = "com.sun.codemodel.JCodeModel$JReferencedClass";

    @Parameters(name = "{0}")
    public static Iterable<Object[]> data() {
        return asList(new Object[][]{ //
            {"ConsumesString", REFERENCED, REFERENCED, "java.lang.String"}, //
            {"ConsumesJavaLangString", REFERENCED, REFERENCED, "java.lang.String"}, //
            {"ConsumesImportedJavaLangString", REFERENCED, REFERENCED, "java.lang.String"}, //
            {"ConsumesCustomString", DEFINED, DEFINED, P + "custom.String"}, //
            {"ConsumesCustomInnerString", DEFINED, DEFINED, P + "ConsumesCustomInnerString.String"}, //
            {"ConsumesInner", DEFINED, DEFINED, P + "ConsumesInner.Inner"}, //
            {"ConsumesFQInner", DEFINED, DEFINED, P + "ConsumesFQInner.Inner"}, //
            {"ConsumesNested", DEFINED, DEFINED, P + "custom.Text.Letter"}, //
            {"ConsumesFQText", DEFINED, DEFINED, P + "custom.Text"}, //
            {"ConsumesOid", REFERENCED, REFERENCED, "org.ietf.jgss.Oid"}, //
            {"ConsumesImportedOid", REFERENCED, REFERENCED, "org.ietf.jgss.Oid"}, //
            {"ConsumesOidMatrix", ARRAY, REFERENCED, "org.ietf.jgss.Oid"}, //
            {"EnumConsumesImportedText", DEFINED, DEFINED, P + "custom.Text"}, //
            {"InterfaceConsumesImportedText", DEFINED, DEFINED, P + "custom.Text"}, //
            {"unresolvable.ConsumesMissingFQText", DIRECT, DIRECT, P + "missing.Text"}, //
            {"unresolvable.ConsumesMissingImportedText", DIRECT, DIRECT, P + "missing.Text"}, //
            {"unresolvable.ConsumesUnimportedText", DIRECT, DIRECT, "Text"}, // known flaw, see UnimportedSimpleNameTest
            {"unresolvable.EnumConsumesMissingImportedText", DIRECT, DIRECT, P + "missing.Text"}, //
            {"unresolvable.InterfaceConsumesMissingImportedText", DIRECT, DIRECT, P + "missing.Text"}, //
        });
    }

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

    @Parameter(0)
    public String name;

    @Parameter(1)
    public String parameterType;

    @Parameter(2)
    public String parameterBaseType;

    @Parameter(3)
    public String parameterBaseName;

    private JMethod method() {
        final var $class = CodeModelAnalysis.getClass(model, P + this.name);
        assertThat($class).isInstanceOf(JDefinedClass.class);
        final var $methods = ((JDefinedClass) $class).methods().stream().filter(m -> "someMethod".equals(m.name())).collect(toList());
        assertThat($methods).hasSize(1);
        return $methods.get(0);
    }

    private JType parameter() {
        final var $method = this.method();
        assertThat($method.params()).hasSize(1);
        return $method.params().get(0).type();
    }

    private static JType baseType(final JType $type) {
        return $type.isArray() ? baseType($type.elementType()) : $type;
    }

    @Test
    public void testParameterType()
    throws Exception {
        assertThat(this.parameter()).isInstanceOf(Class.forName(this.parameterType));
    }

    @Test
    public void testParameterBaseType()
    throws Exception {
        assertThat(baseType(this.parameter())).isInstanceOf(Class.forName(this.parameterBaseType));
    }

    @Test
    public void testParameterBaseName() {
        assertThat(baseType(this.parameter()).fullName()).isEqualTo(this.parameterBaseName);
    }

    @Test
    public void testParameterTypeEqualsReturnType() {
        final var $method = this.method();
        assertThat($method.params().get(0).type().fullName()).isEqualTo($method.type().fullName());
    }

    @Test
    public void testIdentityOfDefinedClass() {
        final var $base = baseType(this.parameter());
        if (DEFINED.equals(this.parameterBaseType)) {
            assertThat($base).isSameAs(CodeModelAnalysis.getClass(model, this.parameterBaseName));
        }
    }

}
