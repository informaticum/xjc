package de.informaticum.xjc.ast;

import static de.informaticum.xjc.ast.AstWorker.ALL_AVAILABLE_RUNTIME_CLASSES;
import static java.nio.file.Files.walkFileTree;
import static java.util.Arrays.asList;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import com.sun.codemodel.JClass;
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
 * Tests the super class and the implemented (or, for interfaces, extended) interfaces that {@link AST2CodeModelStub} amends, using the test sources of package
 * {@code de.informaticum.xjc.ast.hierarchy}.
 * <p>
 * A parent type given as test source must be the very same {@link JDefinedClass} as the one in the code model, since {@link JClass#isAssignableFrom(JClass)} compares by
 * identity. (The class types are tested by {@link AST2CodeModelTypesTest}.) A parent type that can be resolved neither as test source nor as runtime class is expected as a plain reference by name.
 * <p>
 * Two expectations follow the code model 3.0.2 rather than the test sources: {@link JDefinedClass#_extends()} returns {@code java.lang.Object} for interfaces, too, and
 * {@link JDefinedClass#_implements()} returns the interfaces sorted (the code model keeps them in a sorted set), so the declaration order is not retained. Both are irrelevant
 * for the generated code; hence the interfaces are compared regardless of their order.
 */
@RunWith(Parameterized.class)
public class AST2CodeModelHierarchyTest {

    private static final String P = "de.informaticum.xjc.ast.hierarchy.";

    private static final String OBJECT = "java.lang.Object";

    @Parameters(name = "{0}")
    public static Iterable<Object[]> data() {
        return asList(new Object[][]{ //
            {"bar.IBar", OBJECT, list()}, //
            {"bar.CBar", OBJECT, list(P + "bar.IBar")}, //
            {"bar.CBarWithIFoo", P + "bar.CBar", list(P + "foo.IFoo")}, //
            {"foo.IFoo", OBJECT, list()}, //
            {"foo.CFoo", OBJECT, list(P + "foo.IFoo")}, //
            {"foo.CFooWithIBar", P + "foo.CFoo", list(P + "bar.IBar")}, //
            {"foobar.IFooBar", OBJECT, list(P + "foo.IFoo", P + "bar.IBar")}, //
            {"foobar.CFooBar", OBJECT, list(P + "foobar.IFooBar")}, //
            {"foobar.IFooBarFullyQualified", OBJECT, list(P + "foo.IFoo", P + "bar.IBar")}, //
            {"nested.CBarWithFourNested", OBJECT, list(P + "bar.IBar")}, //
            {"nested.CBarWithFourNested.EBar", OBJECT, list(P + "bar.IBar")}, //
            {"nested.CBarWithFourNested.EFooBar", OBJECT, list(P + "foo.IFoo", P + "bar.IBar")}, //
            {"nested.CBarWithFourNested.IOther", OBJECT, list(P + "foo.IFoo", P + "bar.IBar")}, //
            {"nested.CBarWithFourNested.EOther", OBJECT, list(P + "nested.CBarWithFourNested.IOther")}, //
            {"somepackage.ClassByCBar", P + "bar.CBar", list()}, //
            {"somepackage.ClassByCFoo", P + "foo.CFoo", list()}, //
            {"somepackage.ClassByCFooBar", P + "foobar.CFooBar", list()}, //
            {"somepackage.ClassByIBar", OBJECT, list(P + "bar.IBar")}, //
            {"somepackage.ClassByIFoo", OBJECT, list(P + "foo.IFoo")}, //
            {"somepackage.ClassByIFooBar", OBJECT, list(P + "foobar.IFooBar")}, //
            {"somepackage.ClassByIFooAndIBar", OBJECT, list(P + "bar.IBar", P + "foo.IFoo")}, //
            {"somepackage.ClassByArrayListAndIFoo", "java.util.ArrayList", list(P + "foo.IFoo")}, //
            {"somepackage.ClassByIFooAndCloseable", OBJECT, list(P + "foo.IFoo", "java.io.Closeable")}, //
            {"somepackage.EnumByIBar", OBJECT, list(P + "bar.IBar")}, //
            {"unresolvable.ClassByMissingCFooBar", P + "missing.CFooBar", list()}, //
            {"unresolvable.ClassByIFooAndMissingIBar", OBJECT, list(P + "missing.IBar", P + "foo.IFoo")}, //
            {"unresolvable.ClassByIFooAndMissingIBarWithUnusedImport", OBJECT, list(P + "missing.IBar", P + "foo.IFoo")}, //
        });
    }

    private static List<String> list(final String... names) {
        return asList(names);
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
    public String superClass;

    @Parameter(2)
    public List<String> interfaces;

    private JDefinedClass $class() {
        final var $class = CodeModelAnalysis.getClass(model, P + this.name);
        assertThat($class).isInstanceOf(JDefinedClass.class);
        return (JDefinedClass) $class;
    }

    /**
     * @return the code-model class that is expected for the given parent type: the {@link JDefinedClass} if the parent type is given as test source, {@code null} otherwise
     */
    private static JDefinedClass definedClass(final String name) {
        return name.startsWith(P) && !name.startsWith(P + "missing.") ? (JDefinedClass) CodeModelAnalysis.getClass(model, name) : null;
    }

    @Test
    public void testSuperClass() {
        final var $super = this.$class()._extends();
        assertThat($super).isNotNull();
        assertThat($super.fullName()).isEqualTo(this.superClass);
        final var $defined = definedClass(this.superClass);
        if ($defined != null) {
            assertThat($super).isSameAs($defined);
        }
    }

    @Test
    public void testInterfaces() {
        final var $interfaces = new ArrayList<JClass>();
        this.$class()._implements().forEachRemaining($interfaces::add);
        assertThat($interfaces.stream().map(JClass::fullName).collect(toList())).containsExactlyInAnyOrderElementsOf(this.interfaces);
        for (final var $interface : $interfaces) {
            final var $defined = definedClass($interface.fullName());
            if ($defined != null) {
                assertThat($interface).isSameAs($defined);
            }
        }
    }

    @Test
    public void testAssignability() {
        final var $class = this.$class();
        final var $definedSuper = definedClass(this.superClass);
        if ($definedSuper != null) {
            assertThat($definedSuper.isAssignableFrom($class)).isTrue();
        }
        for (final var name : this.interfaces) {
            final var $defined = definedClass(name);
            if ($defined != null) {
                assertThat($defined.isAssignableFrom($class)).isTrue();
            }
        }
    }

}
