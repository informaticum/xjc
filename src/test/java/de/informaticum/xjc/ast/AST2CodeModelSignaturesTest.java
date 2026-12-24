package de.informaticum.xjc.ast;

import static de.informaticum.xjc.ast.AstWorker.ALL_AVAILABLE_RUNTIME_CLASSES;
import static java.nio.file.Files.walkFileTree;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.BeforeClass;
import org.junit.Test;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JMethod;
import com.sun.codemodel.JTypeVar;
import de.informaticum.xjc.util.CodeModelAnalysis;

/**
 * Tests the complete signatures (type parameters with bounds, parameter types, and return types) of the constructors and methods that {@link AST2CodeModelStub} amends, using
 * the generic test source {@code CWithTypeParameters} (with overloaded methods, intersection bounds, nested wildcards incl. {@code ? super}, and shadowing type parameters).
 * <p>
 * In contrast to {@link AST2CodeModelReturnTypesTest} and {@link AST2CodeModelThrowsTypesTest}, the methods are identified by their complete signature, so overloaded methods are
 * covered, too.
 */
public class AST2CodeModelSignaturesTest {

    private static final String C_WITH_TYPE_PARAMETERS = "de.informaticum.xjc.ast.types.generics.CWithTypeParameters";

    private static final JCodeModel model = new JCodeModel();

    private static JDefinedClass $Class;

    @BeforeClass
    public static void parseSourceFolder()
    throws IOException {
        final var root = Path.of("./src/test/jp2cm");
        final var ast2skeleton = new AST2CodeModelSkeleton();
        walkFileTree(root, new AstWorker(cu -> ast2skeleton.visit(cu, model.rootPackage())));
        final var ast2stub = new AST2CodeModelStub();
        walkFileTree(root, new AstWorker(root, ALL_AVAILABLE_RUNTIME_CLASSES, cu -> ast2stub.visit(cu, model.rootPackage())));
        $Class = (JDefinedClass) CodeModelAnalysis.getClass(model, C_WITH_TYPE_PARAMETERS);
    }

    private static String typeParameter(final JTypeVar $variable) {
        final var $bound = $variable._extends();
        return $bound == null || "java.lang.Object".equals($bound.fullName()) ? $variable.name() : $variable.name() + " extends " + $bound.fullName();
    }

    private static String signature(final JMethod $method) {
        final var typeParameters = Arrays.stream($method.typeParams()).map(AST2CodeModelSignaturesTest::typeParameter).collect(joining(", "));
        final var parameters = $method.params().stream().map(p -> p.type().fullName()).collect(joining(", "));
        return (typeParameters.isEmpty() ? "" : "<" + typeParameters + "> ") + ($method.type() == null ? "" : $method.type().fullName() + " ") + $method.name() + "(" + parameters + ")";
    }

    private static JMethod method(final String signature) {
        return $Class.methods().stream().filter(m -> signature(m).equals(signature)).findFirst().orElseThrow();
    }

    @Test
    public void testClassTypeParameters() {
        assertThat(Arrays.stream($Class.typeParams()).map(AST2CodeModelSignaturesTest::typeParameter).collect(toList())).containsExactly(
            "A extends java.lang.AutoCloseable",
            "C extends java.lang.CharSequence",
            "AC extends java.lang.AutoCloseable & java.lang.CharSequence",
            "SA extends java.lang.String & java.lang.AutoCloseable",
            "ANYCOMP extends java.lang.Comparable<? extends java.lang.Object>",
            "EXTCOMP extends java.lang.Comparable<? extends java.util.function.Supplier<java.lang.String>>",
            "SUPCOMP extends java.lang.Comparable<? super java.util.function.Supplier<java.lang.String>>",
            "ANYCOMPSUP extends java.lang.Comparable<? super java.util.function.Supplier<? extends java.lang.Object>>",
            "EXTCOMPSUP extends java.lang.Comparable<? super java.util.function.Supplier<? extends java.lang.AutoCloseable>>",
            "SUPCOMPSUP extends java.lang.Comparable<? super java.util.function.Supplier<? super java.lang.AutoCloseable>>",
            "ANYMAP extends java.util.Map<? extends java.lang.Object,? extends java.lang.Object>",
            "EXTMAP extends java.util.Map<? extends java.lang.Object,? extends java.util.function.Supplier<java.lang.String>>",
            "SUPMAP extends java.util.Map<? extends java.lang.Object,? super java.util.function.Supplier<java.lang.String>>",
            "ANYMAPSUP extends java.util.Map<? extends java.lang.Object,? super java.util.function.Supplier<? extends java.lang.Object>>",
            "EXTMAPSUP extends java.util.Map<? extends java.lang.Object,? super java.util.function.Supplier<? extends java.lang.AutoCloseable>>",
            "SUPMAPSUP extends java.util.Map<? extends java.lang.Object,? super java.util.function.Supplier<? super java.lang.AutoCloseable>>",
            "I extends java.lang.Comparable<java.lang.Integer>",
            "CON extends java.util.function.Consumer<? extends SUPMAPSUP>",
            "X",
            "BYLATERXXX extends XXX",
            "XXX extends X",
            "Boolean extends java.lang.Byte");
    }

    @Test
    public void testSignaturesOfConstructorsAndMethods() {
        final var signatures = new ArrayList<String>();
        $Class.constructors().forEachRemaining(c -> signatures.add(signature(c)));
        $Class.methods().forEach(m -> signatures.add(signature(m)));
        assertThat(signatures).containsExactly(
            "<FOO extends java.lang.String & java.lang.AutoCloseable> CWithTypeParameters(FOO, Boolean, java.util.function.Supplier<? extends BYLATERXXX>)",
            "<FOO extends java.lang.String & java.lang.AutoCloseable> de.informaticum.xjc.ast.types.generics.CWithTypeParameters factory(FOO, Boolean, java.util.function.Supplier<? extends BYLATERXXX>)",
            "Boolean bool()",
            "A foo(java.util.function.Supplier<A>)",
            "void foo(java.util.function.Consumer<A>)",
            "A foo(java.util.function.Function<A,A>)",
            "A fooPECS(java.util.function.Supplier<? extends A>)",
            "void fooPECS(java.util.function.Consumer<? super A>)",
            "A fooPECS(java.util.function.Function<? super A,? extends A>)",
            "<T extends A> T bar(java.util.function.Supplier<T>)",
            "<T extends A> void bar(java.util.function.Consumer<T>)",
            "<T extends A> T bar(java.util.function.Function<T,T>)",
            "<T extends A> T barPECS(java.util.function.Supplier<? extends T>)",
            "<T extends A> void barPECS(java.util.function.Consumer<? super T>)",
            "<T extends A> T barPECS(java.util.function.Function<? super T,? extends T>)",
            "<X> X typeParameterOfMethodHidesParameterOfClass()",
            "BYLATERXXX[] oneDimensionalArray()",
            "BYLATERXXX[][] twoDimensionalArray()",
            "java.util.List<BYLATERXXX[]> oneDimensionalArrayList()",
            "java.util.List<BYLATERXXX[][]> twoDimensionalArrayList()",
            "java.util.function.Supplier<? extends BYLATERXXX[]> oneDimensionalArraySupplier()",
            "java.util.function.Supplier<? extends BYLATERXXX[][]> twoDimensionalArraySupplier()",
            "java.util.function.Consumer<? super BYLATERXXX[]> oneDimensionalArrayConsumer()",
            "java.util.function.Consumer<? super BYLATERXXX[][]> twoDimensionalArrayConsumer()",
            "<B extends A, D extends C, T extends java.lang.String & java.lang.AutoCloseable> T foobarfoobar(B, C)");
    }

    @Test
    public void testTypeParametersReferToTheirDeclaration() {
        final List<JTypeVar> classTypeParameters = Arrays.asList($Class.typeParams());
        final var $A = classTypeParameters.get(0);
        final var $X = classTypeParameters.stream().filter(v -> v.name().equals("X")).findFirst().orElseThrow();
        final var $Boolean = classTypeParameters.stream().filter(v -> v.name().equals("Boolean")).findFirst().orElseThrow();
        // class type parameter
        assertThat(method("A foo(java.util.function.Supplier<A>)").type()).isSameAs($A);
        // method type parameter
        final var $bar = method("<T extends A> T bar(java.util.function.Supplier<T>)");
        assertThat($bar.type()).isSameAs($bar.typeParams()[0]);
        assertThat($bar.typeParams()[0]._extends()).isSameAs($A);
        // the method type parameter X hides the class type parameter X
        final var $hides = method("<X> X typeParameterOfMethodHidesParameterOfClass()");
        assertThat($hides.type()).isSameAs($hides.typeParams()[0]).isNotSameAs($X);
        // the class type parameter Boolean hides java.lang.Boolean
        assertThat(method("Boolean bool()").type()).isSameAs($Boolean);
    }

}
