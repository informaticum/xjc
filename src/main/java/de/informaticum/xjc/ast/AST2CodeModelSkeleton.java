package de.informaticum.xjc.ast;

import static com.sun.codemodel.ClassType.ANNOTATION_TYPE_DECL;
import static com.sun.codemodel.ClassType.CLASS;
import static com.sun.codemodel.ClassType.ENUM;
import static com.sun.codemodel.ClassType.INTERFACE;
import static de.informaticum.xjc.ast.AST2CodeModelUtil.correspondingModifiers;
import static de.informaticum.xjc.ast.AST2CodeModelUtil.findClass;
import static org.slf4j.LoggerFactory.getLogger;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.PackageDeclaration;
import com.github.javaparser.ast.body.AnnotationDeclaration;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.CompactConstructorDeclaration;
import com.github.javaparser.ast.body.ConstructorDeclaration;
import com.github.javaparser.ast.body.EnumConstantDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.InitializerDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.RecordDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import com.sun.codemodel.ClassType;
import com.sun.codemodel.JClassAlreadyExistsException;
import com.sun.codemodel.JClassContainer;
import com.sun.codemodel.JDefinedClass;
import org.slf4j.Logger;

/**
 * This custom AST visitor creates an according skeletal {@linkplain ClassType#ANNOTATION_TYPE_DECL annotation}, {@linkplain ClassType#CLASS class}, {@linkplain ClassType#ENUM
 * enum}, or {@linkplain ClassType#INTERFACE interface} type within a given {@linkplain JClassContainer class container} for each visited AST type.
 *
 * @implNote This visitor does not support {@code code-model record} types, because this is missing in the {@linkplain ClassType current code-model API}. As an
 *           {@linkplain #visit(RecordDeclaration, JClassContainer) intermediate solution}, AST {@code record}s causes the creation of an according {@linkplain ClassType#CLASS
 *           code-model class}.
 */
public final class AST2CodeModelSkeleton
extends VoidVisitorAdapter<JClassContainer>
implements SkeletalMarker {

    private static final Logger LOG = getLogger(AST2CodeModelSkeleton.class);

    /**
     * Marker {@code boolean} to hide the AST based code-model types, i.e., their source files will not be generated.
     *
     * @see #AST2CodeModelSkeleton(boolean)
     */
    public static final boolean HIDE_SKELETON_CLASS_FILES = true;

    /**
     * Marker {@code boolean} to generate the source files of the AST based code-model types.
     *
     * @see #AST2CodeModelSkeleton(boolean)
     */
    public static final boolean GENERATE_SKELETON_CLASS_FILES = !HIDE_SKELETON_CLASS_FILES;

    private final boolean hideFilesForAstBasedClasses;

    /**
     * Refers to {@link #AST2CodeModelSkeleton(boolean)} marking all generated code-model types {@linkplain #HIDE_SKELETON_CLASS_FILES to be hidden}.
     */
    public AST2CodeModelSkeleton() {
        this(HIDE_SKELETON_CLASS_FILES);
    }

    /**
     * Creates a new instance of this class, either hiding or generating the source files of the AST based code-model types.
     *
     * @param hideFilesForAstBasedClasses
     *            either {@link #HIDE_SKELETON_CLASS_FILES} ({@value #HIDE_SKELETON_CLASS_FILES}) or {@link #GENERATE_SKELETON_CLASS_FILES}
     *            ({@value #GENERATE_SKELETON_CLASS_FILES}) to hide or to generate the according source files of the AST based code-model types
     * @see JDefinedClass#hide()
     */
    public AST2CodeModelSkeleton(final boolean hideFilesForAstBasedClasses) {
        this.hideFilesForAstBasedClasses = hideFilesForAstBasedClasses;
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
     * Based on the declared AST {@code annotation} this method creates an according {@linkplain ClassType#ANNOTATION_TYPE_DECL annotation} within the given code-model type
     * container.
     *
     * @param declaration
     *            the given AST {@code annotation} declaration
     * @param $container
     *            the target code-model type container
     */
    @Override
    public final void visit(final AnnotationDeclaration declaration, final JClassContainer $container) {
        LOG.trace("Visit annotation type [{}].", declaration.getNameAsString());
        final var $AccordingCodeModelType = this.createCodeModelClass($container, ANNOTATION_TYPE_DECL, declaration);
        super.visit(declaration, $AccordingCodeModelType);
    }

    /**
     * Based on the declared AST {@code class}/{@code interface} this method creates an according {@linkplain ClassType#CLASS class}/{@linkplain ClassType#CLASS interface} within
     * the given code-model type container.
     *
     * @param declaration
     *            the given AST {@code class}/{@code interface} declaration
     * @param $container
     *            the target code-model type container
     */
    @Override
    public final void visit(final ClassOrInterfaceDeclaration declaration, final JClassContainer $container) {
        LOG.trace("Visit class/interface type [{}].", declaration.getNameAsString());
        final var $AccordingCodeModelType = this.createCodeModelClass($container, declaration.isInterface() ? INTERFACE : CLASS, declaration);
        super.visit(declaration, $AccordingCodeModelType);
    }

    /**
     * Based on the declared AST {@code enum} this method creates an according {@linkplain ClassType#ENUM enum} within the given code-model type container.
     *
     * @param declaration
     *            the given AST {@code enum} declaration
     * @param $container
     *            the target code-model type container
     */
    @Override
    public final void visit(final EnumDeclaration declaration, final JClassContainer $container) {
        LOG.trace("Visit enum type [{}].", declaration.getNameAsString());
        final var $AccordingCodeModelType = this.createCodeModelClass($container, ENUM, declaration);
        super.visit(declaration, $AccordingCodeModelType);
    }

    /**
     * Based on the declared AST {@code record} this method creates an according {@linkplain ClassType#CLASS class} within the given code-model type container.
     *
     * @implNote TODO: This visitor method does not support code-model {@code record} types, because this is missing in the {@linkplain ClassType current code-model API}.
     * @param declaration
     *            the given AST {@code record} declaration
     * @param $container
     *            the target code-model type container
     */
    @Override
    public final void visit(final RecordDeclaration declaration, final JClassContainer $container) {
        LOG.trace("Visit record type [{}].", declaration.getNameAsString());
        final var $AccordingCodeModelType = this.createCodeModelClass($container, CLASS, declaration);
        super.visit(declaration, $AccordingCodeModelType);
    }

    /**
     * This method defines a skeletal {@linkplain JDefinedClass type} within the given {@linkplain JClassContainer container}. According to {@link #hideFilesForAstBasedClasses} the
     * type will be {@linkplain JDefinedClass#hide()} hidden} or not.
     *
     * Further, this method does respect {@linkplain JClassAlreadyExistsException already} {@linkplain JClassContainer#_class(int, String, ClassType) existing types}. This
     * situation should be rare but may happen. For example if your source folder does contain some {@linkplain javax.xml.bind.annotation.adapters.XmlAdapter XML adapters}
     * mentioned within your JAXB binding file. The JAXB code generation process does not know about the existence and neither does parse/compile theses sources. Instead, it adopts
     * each binding file XJC declaration flying-blindly by defining an according {@linkplain JDefinedClass#hide()} hidden} runtime dummy {@link JDefinedClass class} like this:
     * <dl>
     * <dt><pre><code>&lt;jaxb:bindings version="2.0" xmlns:jaxb="http://java.sun.com/xml/ns/jaxb" xmlns:xjc="http://java.sun.com/xml/ns/jaxb/xjc" xmlns:xs="http://www.w3.org/2001/XMLSchema"&gt;
     *   &lt;jaxb:globalBindings&gt;
     *     &lt;xjc:javaType name="java.time.LocalDate" xmlType="xs:date" adapter="my.custom.LocalDateAdapter" /&gt;
     *   &lt;/jaxb:globalBindings&gt;
     * &lt;/jaxb:bindings&gt;</code></pre></dt>
     * <dd><pre><code>package my.custom;
     *
     * import java.time.LocalDate;
     * import javax.xml.bind.annotation.adapters.XmlAdapter;
     *
     * public class LocalDateAdapter extends XmlAdapter<String, LocalDate> {
     * }</code></pre></dd>
     * </dl>
     *
     * In order to identify those types that where generated by this method, each type will be {@linkplain #markSkeleton(com.sun.codemodel.JAnnotatable) marked as generated
     * skeleton}.
     */
    private final JDefinedClass createCodeModelClass(final JClassContainer $container, final ClassType type, final TypeDeclaration<?> declaration) {
        try {
            LOG.debug("Create code-model class for type [{}].", declaration.getNameAsString());
            final var $AccordingCodeModelType = $container._class(correspondingModifiers(declaration), declaration.getNameAsString(), type);
            this.markSkeleton($AccordingCodeModelType);
            if (this.hideFilesForAstBasedClasses) {
                LOG.trace("Mark code-model class for type [{}] as hidden, so according Java file won't be generated.", $AccordingCodeModelType);
                $AccordingCodeModelType.hide();
            }
            return $AccordingCodeModelType;
        } catch (final JClassAlreadyExistsException classAlreadyExists) {
            LOG.warn("Unexpectedly, a code-model class for type [{}] already exists!", declaration.getNameAsString());
            return findClass($container, declaration).orElseThrow(() -> new IllegalStateException("Cannot find code-model type, even it is said to exist!", classAlreadyExists));
        }
    }

    /*
     * Bodies (incl. initial values and the class bodies of enum constants) are deliberately not considered. Thus, this visitor does not descend into them; otherwise, anonymous
     * and local classes (and their members) would be taken as members of the enclosing type.
     */
    @Override
    public final void visit(final MethodDeclaration declaration, final JClassContainer $container) {
        // deliberately not descending into bodies, see above
    }

    @Override
    public final void visit(final ConstructorDeclaration declaration, final JClassContainer $container) {
        // deliberately not descending into bodies, see above
    }

    @Override
    public final void visit(final CompactConstructorDeclaration declaration, final JClassContainer $container) {
        // deliberately not descending into bodies, see above
    }

    @Override
    public final void visit(final InitializerDeclaration declaration, final JClassContainer $container) {
        // deliberately not descending into bodies, see above
    }

    @Override
    public final void visit(final FieldDeclaration declaration, final JClassContainer $container) {
        // deliberately not descending into bodies, see above
    }

    @Override
    public final void visit(final EnumConstantDeclaration declaration, final JClassContainer $container) {
        // deliberately not descending into bodies, see above
    }

}
