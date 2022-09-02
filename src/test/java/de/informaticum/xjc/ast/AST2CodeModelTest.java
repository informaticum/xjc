package de.informaticum.xjc.ast;

import static de.informaticum.xjc.ast.AST2CodeModelSkeleton.GENERATE_SKELETON_CLASS_FILES;
import static de.informaticum.xjc.ast.AstWorker.ALL_AVAILABLE_RUNTIME_CLASSES;
import static java.nio.file.Files.walkFileTree;
import java.nio.file.Path;
import com.sun.codemodel.JCodeModel;
import org.junit.Test;

public class AST2CodeModelTest {

    @Test
    public void parseConvertAndWriteTest()
    throws Exception {
        final var model = new JCodeModel();

        final var root = Path.of("./src/test/jp2cm");

        final var ast2skeleton = new AST2CodeModelSkeleton(GENERATE_SKELETON_CLASS_FILES);
        final var skeletonWorker = new AstWorker(cu -> ast2skeleton.visit(cu, model.rootPackage()));
        walkFileTree(root, skeletonWorker);

        final var ast2stub = new AST2CodeModelStub();
        final var stubWorker = new AstWorker(root, ALL_AVAILABLE_RUNTIME_CLASSES, cu -> ast2stub.visit(cu, model.rootPackage()));
        walkFileTree(root, stubWorker);

        final var target = Path.of("./target/test/jp2cm");
        target.toFile().mkdirs();
        model.build(target.toFile());
    }

}
