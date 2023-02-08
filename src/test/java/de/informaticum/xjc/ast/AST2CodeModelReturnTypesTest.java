package de.informaticum.xjc.ast;

import static de.informaticum.xjc.ast.AstWorker.ALL_AVAILABLE_RUNTIME_CLASSES;
import static java.nio.file.Files.walkFileTree;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.nio.file.Path;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JType;
import de.informaticum.xjc.util.CodeModelAnalysis;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Parameterized.class)
public class AST2CodeModelReturnTypesTest {

    @Parameters(name = "{0}#{1}()")
    public static Iterable<Object[]> data() {
        return asList(new Object[][]{ //
            {"de.informaticum.xjc.ast.types.arrays.PrimitvesOneDimensionalArrays", "returnBoleanArray", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JPrimitiveType", "boolean"}, //
            {"de.informaticum.xjc.ast.types.arrays.PrimitvesOneDimensionalArrays", "returnByteArray", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JPrimitiveType", "byte"}, //
            {"de.informaticum.xjc.ast.types.arrays.PrimitvesOneDimensionalArrays", "returnCharArray", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JPrimitiveType", "char"}, //
            {"de.informaticum.xjc.ast.types.arrays.PrimitvesOneDimensionalArrays", "returnDoubleArray", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JPrimitiveType", "double"}, //
            {"de.informaticum.xjc.ast.types.arrays.PrimitvesOneDimensionalArrays", "returnFloatArray", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JPrimitiveType", "float"}, //
            {"de.informaticum.xjc.ast.types.arrays.PrimitvesOneDimensionalArrays", "returnIntArray", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JPrimitiveType", "int"}, //
            {"de.informaticum.xjc.ast.types.arrays.PrimitvesOneDimensionalArrays", "returnLongArray", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JPrimitiveType", "long"}, //
            {"de.informaticum.xjc.ast.types.arrays.PrimitvesOneDimensionalArrays", "returnShortArray", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JPrimitiveType", "short"}, //
            {"de.informaticum.xjc.ast.types.arrays.PrimitvesTwoDimensionalArrays", "returnBoleanArray", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JPrimitiveType", "boolean"}, //
            {"de.informaticum.xjc.ast.types.arrays.PrimitvesTwoDimensionalArrays", "returnByteArray", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JPrimitiveType", "byte"}, //
            {"de.informaticum.xjc.ast.types.arrays.PrimitvesTwoDimensionalArrays", "returnCharArray", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JPrimitiveType", "char"}, //
            {"de.informaticum.xjc.ast.types.arrays.PrimitvesTwoDimensionalArrays", "returnDoubleArray", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JPrimitiveType", "double"}, //
            {"de.informaticum.xjc.ast.types.arrays.PrimitvesTwoDimensionalArrays", "returnFloatArray", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JPrimitiveType", "float"}, //
            {"de.informaticum.xjc.ast.types.arrays.PrimitvesTwoDimensionalArrays", "returnIntArray", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JPrimitiveType", "int"}, //
            {"de.informaticum.xjc.ast.types.arrays.PrimitvesTwoDimensionalArrays", "returnLongArray", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JPrimitiveType", "long"}, //
            {"de.informaticum.xjc.ast.types.arrays.PrimitvesTwoDimensionalArrays", "returnShortArray", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JPrimitiveType", "short"}, //
// TODO:      {"de.informaticum.xjc.ast.types.generics.CWithTypeParameters", CLASS}, //
            {"de.informaticum.xjc.ast.types.generics.CWithTypeParameters.Nested", "returnSomeI", "com.sun.codemodel.JTypeVar", "com.sun.codemodel.JTypeVar", "I"}, //
            {"de.informaticum.xjc.ast.types.generics.CWithTypeParameters.Nested", "returnSomeN", "com.sun.codemodel.JTypeVar", "com.sun.codemodel.JTypeVar", "N"}, //
            {"de.informaticum.xjc.ast.types.generics.CWithTypeParameters.Nested", "returnSomeX", "com.sun.codemodel.JTypeVar", "com.sun.codemodel.JTypeVar", "X"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByJavaLangFQCN", "foobar", "com.sun.codemodel.JCodeModel$JReferencedClass", "com.sun.codemodel.JCodeModel$JReferencedClass", "java.lang.String"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByJavaLangImport", "foobar", "com.sun.codemodel.JCodeModel$JReferencedClass", "com.sun.codemodel.JCodeModel$JReferencedClass", "java.lang.String"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByMethodTypeParameter", "foo", "com.sun.codemodel.JDefinedClass", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.types.overrides.String"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByMethodTypeParameter", "bar", "com.sun.codemodel.JTypeVar", "com.sun.codemodel.JTypeVar", "String"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByNested", "foo", "com.sun.codemodel.JDefinedClass", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.types.overrides.ReturnByNested.String"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByNested", "bar", "com.sun.codemodel.JTypeVar", "com.sun.codemodel.JTypeVar", "String"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByPackageFQCN", "foo", "com.sun.codemodel.JDefinedClass", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.types.overrides.String"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByPackageFQCN", "bar", "com.sun.codemodel.JDefinedClass", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.types.overrides.String"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByPackageImplicit", "foo", "com.sun.codemodel.JDefinedClass", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.types.overrides.String"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByPackageImplicit", "bar", "com.sun.codemodel.JTypeVar", "com.sun.codemodel.JTypeVar", "String"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByPackageImport", "foo", "com.sun.codemodel.JDefinedClass", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.types.overrides.String"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByPackageImport", "bar", "com.sun.codemodel.JTypeVar", "com.sun.codemodel.JTypeVar", "String"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByTypeParameter", "foo", "com.sun.codemodel.JTypeVar", "com.sun.codemodel.JTypeVar", "String"}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByTypeParameter", "bar", "com.sun.codemodel.JTypeVar", "com.sun.codemodel.JTypeVar", "String"}, //
            {"de.informaticum.xjc.ast.types.primitives.Primitives", "returnBolean", "com.sun.codemodel.JPrimitiveType", "com.sun.codemodel.JPrimitiveType", "boolean"}, //
            {"de.informaticum.xjc.ast.types.primitives.Primitives", "returnByte", "com.sun.codemodel.JPrimitiveType", "com.sun.codemodel.JPrimitiveType", "byte"}, //
            {"de.informaticum.xjc.ast.types.primitives.Primitives", "returnChar", "com.sun.codemodel.JPrimitiveType", "com.sun.codemodel.JPrimitiveType", "char"}, //
            {"de.informaticum.xjc.ast.types.primitives.Primitives", "returnDouble", "com.sun.codemodel.JPrimitiveType", "com.sun.codemodel.JPrimitiveType", "double"}, //
            {"de.informaticum.xjc.ast.types.primitives.Primitives", "returnFloat", "com.sun.codemodel.JPrimitiveType", "com.sun.codemodel.JPrimitiveType", "float"}, //
            {"de.informaticum.xjc.ast.types.primitives.Primitives", "returnInt", "com.sun.codemodel.JPrimitiveType", "com.sun.codemodel.JPrimitiveType", "int"}, //
            {"de.informaticum.xjc.ast.types.primitives.Primitives", "returnLong", "com.sun.codemodel.JPrimitiveType", "com.sun.codemodel.JPrimitiveType", "long"}, //
            {"de.informaticum.xjc.ast.types.primitives.Primitives", "returnShort", "com.sun.codemodel.JPrimitiveType", "com.sun.codemodel.JPrimitiveType", "short"}, //
            {"de.informaticum.xjc.ast.types.straight.MissingByFQCN", "someText", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JDirectClass", "de.informaticum.xjc.ast.missing.Text"}, //
            {"de.informaticum.xjc.ast.types.straight.MissingByFQCN", "someString", "com.sun.codemodel.JDirectClass", "com.sun.codemodel.JDirectClass", "de.informaticum.xjc.ast.missing.String"}, //
            {"de.informaticum.xjc.ast.types.straight.MissingByFQCN", "someFoo", "com.sun.codemodel.JDirectClass", "com.sun.codemodel.JDirectClass", "de.informaticum.xjc.ast.missing.Foo"}, //
            {"de.informaticum.xjc.ast.types.straight.MissingByFQCN", "someRawEntry", "com.sun.codemodel.JDirectClass", "com.sun.codemodel.JDirectClass", "de.informaticum.xjc.ast.missing.Map.Entry"}, //
            {"de.informaticum.xjc.ast.types.straight.MissingByFQCN", "someGenericEntry", "com.sun.codemodel.JNarrowedClass", "com.sun.codemodel.JDirectClass", "de.informaticum.xjc.ast.missing.Map.Entry"}, //
            {"de.informaticum.xjc.ast.types.straight.MissingByImport", "someText", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JDirectClass", "de.informaticum.xjc.ast.missing.Text"}, //
            {"de.informaticum.xjc.ast.types.straight.MissingByImport", "someString", "com.sun.codemodel.JDirectClass", "com.sun.codemodel.JDirectClass", "de.informaticum.xjc.ast.missing.String"}, //
            {"de.informaticum.xjc.ast.types.straight.MissingByImport", "someFoo", "com.sun.codemodel.JDirectClass", "com.sun.codemodel.JDirectClass", "de.informaticum.xjc.ast.missing.Foo"}, //
            {"de.informaticum.xjc.ast.types.straight.MissingByImport", "someRawEntry", "com.sun.codemodel.JDirectClass", "com.sun.codemodel.JDirectClass", "de.informaticum.xjc.ast.missing.Map.Entry"}, //
            {"de.informaticum.xjc.ast.types.straight.MissingByImport", "someGenericEntry", "com.sun.codemodel.JNarrowedClass", "com.sun.codemodel.JDirectClass", "de.informaticum.xjc.ast.missing.Map.Entry"}, //
            {"de.informaticum.xjc.ast.types.straight.RefererByFQCN", "someText", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.foreign.Text"}, //
            {"de.informaticum.xjc.ast.types.straight.RefererByFQCN", "someString", "com.sun.codemodel.JDefinedClass", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.foreign.String"}, //
            {"de.informaticum.xjc.ast.types.straight.RefererByImport", "someText", "com.sun.codemodel.JArrayClass", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.foreign.Text"}, //
            {"de.informaticum.xjc.ast.types.straight.RefererByImport", "someString", "com.sun.codemodel.JDefinedClass", "com.sun.codemodel.JDefinedClass", "de.informaticum.xjc.ast.foreign.String"}, //
            {"de.informaticum.xjc.ast.types.voids.Voids", "foo", "com.sun.codemodel.JPrimitiveType", "com.sun.codemodel.JPrimitiveType", "void"}, //
            {"de.informaticum.xjc.ast.types.voids.Voids", "bar", "com.sun.codemodel.JCodeModel$JReferencedClass", "com.sun.codemodel.JCodeModel$JReferencedClass", "java.lang.Void"}, //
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
    public String returnType;

    @Parameter(3)
    public String returnBaseType;

    @Parameter(4)
    public String returnBaseName;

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
    public void testMethodReturnType()
    throws Exception {
        final var $class = CodeModelAnalysis.getClass(model, this.fqcn);
        assertThat($class).isNotNull();
        assertThat($class).isInstanceOf(JDefinedClass.class);
        final var $Class = (JDefinedClass) $class;
        final var $method = CodeModelAnalysis.getMethod($Class, this.methodName);
        assertThat($method).isNotNull().isPresent();
        assertThat($method.get().type()).isInstanceOf(Class.forName(this.returnType));
    }

    @Test
    public void testMethodReturnBaseType()
    throws Exception {
        final var $class = CodeModelAnalysis.getClass(model, this.fqcn);
        assertThat($class).isNotNull();
        assertThat($class).isInstanceOf(JDefinedClass.class);
        final var $Class = (JDefinedClass) $class;
        final var $method = CodeModelAnalysis.getMethod($Class, this.methodName);
        assertThat($method).isNotNull().isPresent();
        assertThat(baseType($method.get().type())).isInstanceOf(Class.forName(this.returnBaseType));
    }

    @Test
    public void testMethodReturnBaseName()
    throws Exception {
        final var $class = CodeModelAnalysis.getClass(model, this.fqcn);
        assertThat($class).isNotNull();
        assertThat($class).isInstanceOf(JDefinedClass.class);
        final var $Class = (JDefinedClass) $class;
        final var $method = CodeModelAnalysis.getMethod($Class, this.methodName);
        assertThat($method).isNotNull().isPresent();
        assertThat(baseType($method.get().type()).fullName()).isEqualTo(this.returnBaseName);
    }

    private static final JType baseType(final JType $type)
    throws Exception {
        if ($type.isArray()) {
            return baseType($type.elementType());
        } else if ($type.boxify().isParameterized()) {
            return baseType($type.erasure());
        } else {
            return $type;
        }
    }

}
