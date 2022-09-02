package de.informaticum.xjc.ast;

import static de.informaticum.xjc.ast.AST2CodeModelUtil.findClass;
import static java.lang.String.format;
import static org.slf4j.LoggerFactory.getLogger;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.PackageDeclaration;
import com.github.javaparser.ast.body.AnnotationDeclaration;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.RecordDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import com.sun.codemodel.JClassContainer;
import com.sun.codemodel.JDefinedClass;
import org.slf4j.Logger;

/**
 * This custom AST visitor {@linkplain #unmarkSkeleton(com.sun.codemodel.JAnnotatable) unmarks} skeletal {@linkplain JDefinedClass types}. Please note, this is the last action you
 * should do on these types because otherwise you cannot distinguish between defined classes that already existed and those that where
 * {@linkplain AST2CodeModelSkeleton#createCodeModelClass(JClassContainer, com.sun.codemodel.ClassType, TypeDeclaration)} created by {@linkplain AST2CodeModelSkeleton}.
 */
public final class AST2CodeModelUnmarker
extends VoidVisitorAdapter<JClassContainer>
implements SkeletalMarker {

    private static final Logger LOG = getLogger(AST2CodeModelUnmarker.class);

    public static final boolean HIDE_SKELETON_CLASS_FILES = true;

    public static final boolean GENERATE_SKELETON_CLASS_FILES = !HIDE_SKELETON_CLASS_FILES;

    /**
     * Creates a new instance of this class.
     */
    public AST2CodeModelUnmarker() {
    }

    /**
     * @param ast
     *            the given AST root
     * @param $container
     *            the target code-model type container
     */
    @Override
    public final void visit(final CompilationUnit ast, final JClassContainer $container) {
        ast.getPrimaryTypeName().ifPresentOrElse(primary -> {
            LOG.trace("Visit compilation-unit with primary type [{}]", primary);
        }, () -> {
            LOG.trace("Visit compilation-unit without a primary type");
        });
        final var $package = ast.getPackageDeclaration().map(PackageDeclaration::getNameAsString).map($container.owner()::_package).orElse($container.owner().rootPackage());
        super.visit(ast, $package);
    }

    /**
     * Based on the declared AST {@code annotation} this method looks for the according type within the given code-model type container and
     * {@linkplain #unmarkCodeModelClass(JClassContainer, TypeDeclaration) removes the attached marker annotation}.
     *
     * @param declaration
     *            the given AST {@code annotation} declaration
     * @param $container
     *            the target code-model type container
     */
    @Override
    public final void visit(final AnnotationDeclaration declaration, final JClassContainer $container) {
        LOG.trace("Visit annotation type [{}].", declaration.getNameAsString());
        final var $AccordingCodeModelType = this.unmarkCodeModelClass($container, declaration);
        super.visit(declaration, $AccordingCodeModelType);
    }

    /**
     * Based on the declared AST {@code class}/{@code interface} this method looks for the according type within the given code-model type container and
     * {@linkplain #unmarkCodeModelClass(JClassContainer, TypeDeclaration) removes the attached marker annotation}.
     *
     * @param declaration
     *            the given AST {@code class}/{@code interface} declaration
     * @param $container
     *            the target code-model type container
     */
    @Override
    public final void visit(final ClassOrInterfaceDeclaration declaration, final JClassContainer $container) {
        LOG.trace("Visit class/interface type [{}].", declaration.getNameAsString());
        final var $AccordingCodeModelType = this.unmarkCodeModelClass($container, declaration);
        super.visit(declaration, $AccordingCodeModelType);
    }

    /**
     * Based on the declared AST {@code enum} this method looks for the according type within the given code-model type container and
     * {@linkplain #unmarkCodeModelClass(JClassContainer, TypeDeclaration) removes the attached marker annotation}.
     *
     * @param declaration
     *            the given AST {@code enum} declaration
     * @param $container
     *            the target code-model type container
     */
    @Override
    public final void visit(final EnumDeclaration declaration, final JClassContainer $container) {
        LOG.trace("Visit enum type [{}].", declaration.getNameAsString());
        final var $AccordingCodeModelType = this.unmarkCodeModelClass($container, declaration);
        super.visit(declaration, $AccordingCodeModelType);
    }

    /**
     * Based on the declared AST {@code record} this method looks for the according type within the given code-model type container and
     * {@linkplain #unmarkCodeModelClass(JClassContainer, TypeDeclaration) removes the attached marker annotation}.
     *
     * @param declaration
     *            the given AST {@code record} declaration
     * @param $container
     *            the target code-model type container
     */
    @Override
    public final void visit(final RecordDeclaration declaration, final JClassContainer $container) {
        LOG.trace("Visit record type [{}].", declaration.getNameAsString());
        final var $AccordingCodeModelType = this.unmarkCodeModelClass($container, declaration);
        super.visit(declaration, $AccordingCodeModelType);
    }

    /**
     * {@linkplain #unmarkSkeleton(com.sun.codemodel.JAnnotatable) Unmarks} a skeletal {@linkplain JDefinedClass type} within the given {@linkplain JClassContainer container}.
     */
    private final JDefinedClass unmarkCodeModelClass(final JClassContainer $container, final TypeDeclaration<?> declaration) {
        final var $AstBasedCodeModelClass = findClass($container, declaration).orElseThrow(() -> new IllegalStateException(format("Cannot find expected code-model skeleton %s in %s!", declaration.getNameAsString(), $container)));
        this.unmarkSkeleton($AstBasedCodeModelClass);
        return $AstBasedCodeModelClass;
    }

}
