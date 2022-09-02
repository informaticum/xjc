package de.informaticum.xjc.ast;

import static de.informaticum.xjc.ast.AstWorker.ALL_AVAILABLE_RUNTIME_CLASSES;
import static java.nio.file.Files.walkFileTree;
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
public class AST2CodeModelUnmarkerTest {

    @Parameters(name = "{0}")
    public static Iterable<Object[]> data() {
        return AST2CodeModelTypesTest.data();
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

        final var ast2unmarker = new AST2CodeModelUnmarker();
        final var unmarkerWorker = new AstWorker(root, ALL_AVAILABLE_RUNTIME_CLASSES, cu -> ast2unmarker.visit(cu, model.rootPackage()));
        walkFileTree(root, unmarkerWorker);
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
    public void testUnmarkerRemovedAnnotation() {
        final var $class = CodeModelAnalysis.getClass(model, this.fqcn);
        assertThat($class).isNotNull();
        assertThat($class).isInstanceOf(JDefinedClass.class);
        final var marker = new SkeletalMarker() {};
        assertThat(marker.findSkeletonMarker((JDefinedClass) $class)).isEmpty();
    }

}
