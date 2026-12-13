package de.informaticum.xjc.ast;

import static com.sun.codemodel.ClassType.CLASS;
import static com.sun.codemodel.ClassType.ENUM;
import static com.sun.codemodel.ClassType.INTERFACE;
import static de.informaticum.xjc.ast.AstWorker.ALL_AVAILABLE_RUNTIME_CLASSES;
import static java.nio.file.Files.walkFileTree;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.nio.file.Path;
import com.sun.codemodel.ClassType;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import de.informaticum.xjc.util.CodeModelAnalysis;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Parameterized.class)
public class AST2CodeModelTypesTest {

    @Parameters(name = "{0}")
    public static Iterable<Object[]> data() {
        return asList(new Object[][]{ //
            {"de.informaticum.xjc.ast.foreign.String", CLASS}, //
            {"de.informaticum.xjc.ast.foreign.Text", CLASS}, //
            {"de.informaticum.xjc.ast.glob.UseGlobImport", CLASS}, //
            {"de.informaticum.xjc.ast.glob.UseMissingGlobImport", CLASS}, //
            {"de.informaticum.xjc.ast.glob.sub.SomeEnumA", ENUM}, //
            {"de.informaticum.xjc.ast.glob.sub.SomeEnumB", ENUM}, //
            {"de.informaticum.xjc.ast.glob.sub.SomeEnumC", ENUM}, //
            {"de.informaticum.xjc.ast.hierarchy.foobar.IFooBarFullyQualified", INTERFACE}, //
            {"de.informaticum.xjc.ast.hierarchy.nested.CBarWithFourNested", CLASS}, //
            {"de.informaticum.xjc.ast.hierarchy.nested.CBarWithFourNested.EBar", ENUM}, //
            {"de.informaticum.xjc.ast.hierarchy.nested.CBarWithFourNested.EFooBar", ENUM}, //
            {"de.informaticum.xjc.ast.hierarchy.nested.CBarWithFourNested.EOther", ENUM}, //
            {"de.informaticum.xjc.ast.hierarchy.nested.CBarWithFourNested.IOther", INTERFACE}, //
            {"de.informaticum.xjc.ast.javalang.ImportingJavaLangFanboy", CLASS}, //
            {"de.informaticum.xjc.ast.javalang.PureJavaLangFanboy", CLASS}, //
            {"TypeInDefaultPackage", CLASS}, //
            {"de.informaticum.xjc.ast.hierarchy.bar.CBar", CLASS}, //
            {"de.informaticum.xjc.ast.hierarchy.bar.CBarWithIFoo", CLASS}, //
            {"de.informaticum.xjc.ast.hierarchy.bar.IBar", INTERFACE}, //
            {"de.informaticum.xjc.ast.hierarchy.foo.CFoo", CLASS}, //
            {"de.informaticum.xjc.ast.hierarchy.foo.CFooWithIBar", CLASS}, //
            {"de.informaticum.xjc.ast.hierarchy.foo.IFoo", INTERFACE}, //
            {"de.informaticum.xjc.ast.hierarchy.foobar.CFooBar", CLASS}, //
            {"de.informaticum.xjc.ast.hierarchy.foobar.IFooBar", INTERFACE}, //
            {"de.informaticum.xjc.ast.hierarchy.somepackage.ClassByArrayListAndIFoo", CLASS}, //
            {"de.informaticum.xjc.ast.hierarchy.somepackage.ClassByCBar", CLASS}, //
            {"de.informaticum.xjc.ast.hierarchy.somepackage.ClassByCFoo", CLASS}, //
            {"de.informaticum.xjc.ast.hierarchy.somepackage.ClassByCFooBar", CLASS}, //
            {"de.informaticum.xjc.ast.hierarchy.somepackage.ClassByIBar", CLASS}, //
            {"de.informaticum.xjc.ast.hierarchy.somepackage.ClassByIFoo", CLASS}, //
            {"de.informaticum.xjc.ast.hierarchy.somepackage.ClassByIFooAndCloseable", CLASS}, //
            {"de.informaticum.xjc.ast.hierarchy.somepackage.ClassByIFooAndIBar", CLASS}, //
            {"de.informaticum.xjc.ast.hierarchy.somepackage.ClassByIFooBar", CLASS}, //
            {"de.informaticum.xjc.ast.hierarchy.somepackage.EnumByIBar", ENUM}, //
            {"de.informaticum.xjc.ast.hierarchy.unresolvable.ClassByIFooAndMissingIBar", CLASS}, //
            {"de.informaticum.xjc.ast.hierarchy.unresolvable.ClassByIFooAndMissingIBarWithUnusedImport", CLASS}, //
            {"de.informaticum.xjc.ast.hierarchy.unresolvable.ClassByMissingCFooBar", CLASS}, //
            {"de.informaticum.xjc.ast.parameters.ConsumesCustomInnerString", CLASS}, //
            {"de.informaticum.xjc.ast.parameters.ConsumesCustomInnerString.String", CLASS}, //
            {"de.informaticum.xjc.ast.parameters.ConsumesCustomString", CLASS}, //
            {"de.informaticum.xjc.ast.parameters.ConsumesFQInner", CLASS}, //
            {"de.informaticum.xjc.ast.parameters.ConsumesFQInner.Inner", ENUM}, //
            {"de.informaticum.xjc.ast.parameters.ConsumesFQText", CLASS}, //
            {"de.informaticum.xjc.ast.parameters.ConsumesImportedJavaLangString", CLASS}, //
            {"de.informaticum.xjc.ast.parameters.ConsumesImportedOid", CLASS}, //
            {"de.informaticum.xjc.ast.parameters.ConsumesInner", CLASS}, //
            {"de.informaticum.xjc.ast.parameters.ConsumesInner.Inner", ENUM}, //
            {"de.informaticum.xjc.ast.parameters.ConsumesJavaLangString", CLASS}, //
            {"de.informaticum.xjc.ast.parameters.ConsumesNested", CLASS}, //
            {"de.informaticum.xjc.ast.parameters.ConsumesOid", CLASS}, //
            {"de.informaticum.xjc.ast.parameters.ConsumesOidMatrix", CLASS}, //
            {"de.informaticum.xjc.ast.parameters.ConsumesString", CLASS}, //
            {"de.informaticum.xjc.ast.parameters.EnumConsumesImportedText", ENUM}, //
            {"de.informaticum.xjc.ast.parameters.InterfaceConsumesImportedText", INTERFACE}, //
            {"de.informaticum.xjc.ast.parameters.custom.String", CLASS}, //
            {"de.informaticum.xjc.ast.parameters.custom.Text", ENUM}, //
            {"de.informaticum.xjc.ast.parameters.custom.Text.Letter", ENUM}, //
            {"de.informaticum.xjc.ast.parameters.unresolvable.ConsumesMissingFQText", CLASS}, //
            {"de.informaticum.xjc.ast.parameters.unresolvable.ConsumesMissingImportedText", CLASS}, //
            {"de.informaticum.xjc.ast.parameters.unresolvable.ConsumesUnimportedText", CLASS}, //
            {"de.informaticum.xjc.ast.parameters.unresolvable.EnumConsumesMissingImportedText", ENUM}, //
            {"de.informaticum.xjc.ast.parameters.unresolvable.InterfaceConsumesMissingImportedText", INTERFACE}, //
            {"de.informaticum.xjc.ast.types.arrays.PrimitvesOneDimensionalArrays", CLASS}, //
            {"de.informaticum.xjc.ast.types.arrays.PrimitvesTwoDimensionalArrays", CLASS}, //
            {"de.informaticum.xjc.ast.types.generics.CWithTypeParameters", CLASS}, //
            {"de.informaticum.xjc.ast.types.generics.CWithTypeParameters.Nested", CLASS}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByJavaLangFQCN", CLASS}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByJavaLangImport", CLASS}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByMethodTypeParameter", CLASS}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByNested", CLASS}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByNested.String", INTERFACE}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByPackageFQCN", CLASS}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByPackageImplicit", CLASS}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByPackageImport", CLASS}, //
            {"de.informaticum.xjc.ast.types.overrides.ReturnByTypeParameter", CLASS}, //
            {"de.informaticum.xjc.ast.types.overrides.String", CLASS}, //
            {"de.informaticum.xjc.ast.types.primitives.Primitives", CLASS}, //
            {"de.informaticum.xjc.ast.types.straight.Foo", CLASS}, //
            {"de.informaticum.xjc.ast.types.straight.MissingByFQCN", CLASS}, //
            {"de.informaticum.xjc.ast.types.straight.MissingByImport", CLASS}, //
            {"de.informaticum.xjc.ast.types.straight.RefererByFQCN", CLASS}, //
            {"de.informaticum.xjc.ast.types.straight.RefererByImport", CLASS}, //
            {"de.informaticum.xjc.ast.types.voids.Voids", CLASS}, //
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
    public ClassType typeOfBaseClass;

    @Test
    public void testExistence() {
        final var $class = CodeModelAnalysis.getClass(model, this.fqcn);
        assertThat($class).isNotNull();
    }

    @Test
    public void testJClass()
    throws Exception {
        final var $class = CodeModelAnalysis.getClass(model, this.fqcn);
        assertThat($class).isNotNull();
        assertThat($class).isInstanceOf(JDefinedClass.class);
    }

    @Test
    public void testBaseClassType()
    throws Exception {
        final var $class = CodeModelAnalysis.getClass(model, this.fqcn);
        assertThat($class).isNotNull();
        assertThat($class).isInstanceOf(JDefinedClass.class);
        assertThat(((JDefinedClass) $class).getClassType()).isEqualTo(this.typeOfBaseClass);
    }

    @Test
    public void testMarkerAnnotation() {
        final var $class = CodeModelAnalysis.getClass(model, this.fqcn);
        assertThat($class).isNotNull();
        assertThat($class).isInstanceOf(JDefinedClass.class);
        final var marker = new SkeletalMarker(){};
        assertThat(marker.findSkeletonMarker((JDefinedClass) $class)).isPresent();
    }

}
