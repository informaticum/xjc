package de.informaticum.xjc.ast;

import static de.informaticum.xjc.ast.AST2CodeModelUtil.correspondingModifiers;
import static de.informaticum.xjc.ast.AST2CodeModelUtil.correspondingType;
import static de.informaticum.xjc.ast.AST2CodeModelUtil.findClass;
import static de.informaticum.xjc.ast.AST2CodeModelUtil.findTypeVar;
import static de.informaticum.xjc.util.Assertions.assertTrue;
import static de.informaticum.xjc.util.CodeModelAnalysis.enclosingClass;
import static java.lang.String.format;
import static java.util.stream.Collectors.toList;
import static org.slf4j.LoggerFactory.getLogger;
import java.util.function.BiFunction;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.PackageDeclaration;
import com.github.javaparser.ast.body.AnnotationDeclaration;
import com.github.javaparser.ast.body.AnnotationMemberDeclaration;
import com.github.javaparser.ast.body.CallableDeclaration;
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
import com.github.javaparser.ast.nodeTypes.NodeWithExtends;
import com.github.javaparser.ast.nodeTypes.NodeWithImplements;
import com.github.javaparser.ast.nodeTypes.NodeWithTypeParameters;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.type.TypeParameter;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import com.sun.codemodel.JClassContainer;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JGenerifiable;
import com.sun.codemodel.JIntersectionType;
import com.sun.codemodel.JMethod;
import com.sun.codemodel.JType;
import com.sun.codemodel.JTypeVar;
import org.slf4j.Logger;

/**
 * This custom AST visitor amends the according skeletal {@linkplain com.sun.codemodel.ClassType#ANNOTATION_TYPE_DECL annotation},
 * {@linkplain com.sun.codemodel.ClassType#CLASS class}, {@linkplain com.sun.codemodel.ClassType#ENUM enum}, or {@linkplain com.sun.codemodel.ClassType#INTERFACE interface} type
 * within a given {@linkplain JClassContainer class container} for each visited AST type.
 *
 * @implNote This visitor does not support {@code code-model record} types, because this is missing in the {@linkplain com.sun.codemodel.ClassType current code-model API}. As an
 *           {@linkplain AST2CodeModelSkeleton#visit(RecordDeclaration, JClassContainer) intermediate solution}, AST {@code record}s causes the creation of an according
 *           {@linkplain com.sun.codemodel.ClassType#CLASS code-model class}.
 * @implNote The stubs provide type information only (type parameters, super types, constructor and method signatures). The following Java elements are deliberately
 *           not considered:
 *           <ul>
 *           <li>bodies of methods, constructors, and initialiser blocks; thus, also all types that only occur within bodies (e.g., union types of {@code catch} clauses,
 *           {@code var} types of local variables, lambda expressions)</li>
 *           <li>module declarations ({@code module-info.java}), because they declare no types</li>
 *           <li>the modifiers {@code strictfp}, {@code transitive}, {@code sealed}, and {@code non-sealed} (see {@link AST2CodeModelUtil#correspondingModifier(com.github.javaparser.ast.Modifier)})</li>
 *           </ul>
 *           Not yet considered (but intended): the {@code default} modifier of interface methods, which the code-model cannot represent. Fields, enum constants, and the
 *           elements of annotation types are added without their initial or default values.
 */
public final class AST2CodeModelStub
extends VoidVisitorAdapter<JClassContainer>
implements SkeletalMarker {

    private static final Logger LOG = getLogger(AST2CodeModelStub.class);

    /**
     * Creates a new instance of this class.
     */
    public AST2CodeModelStub() {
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
     * Based on the declared AST {@code annotation} this method looks for the according skeletal {@linkplain com.sun.codemodel.ClassType#ANNOTATION_TYPE_DECL annotation} within the
     * given code-model type container and amends the following components:
     * <ul>
     * <li>nothing, because {@code annotation}s do not have type arguments, super types, nor implemented types</li>
     * </ul>
     *
     * @param declaration
     *            the given AST {@code annotation} declaration
     * @param $container
     *            the target code-model type container
     */
    @Override
    public final void visit(final AnnotationDeclaration declaration, final JClassContainer $container) {
        LOG.trace("Visit annotation type [{}].", declaration.getNameAsString());
        final var $AstBasedCodeModelClass = lookupCodeModelClass($container, declaration);
        super.visit(declaration, $AstBasedCodeModelClass);
    }

    /**
     * Based on the declared AST {@code class}/{@code interface} this method looks for the according skeletal
     * {@linkplain com.sun.codemodel.ClassType#CLASS class}/{@linkplain com.sun.codemodel.ClassType#CLASS interface} within the given code-model type container and amends the
     * following components:
     * <ul>
     * <li>adds according type parameters</li>
     * <li>adds according super types</li>
     * <li>adds according implemented types</li>
     * </ul>
     *
     * @param declaration
     *            the given AST {@code class}/{@code interface} declaration
     * @param $container
     *            the target code-model type container
     */
    @Override
    public final void visit(final ClassOrInterfaceDeclaration declaration, final JClassContainer $container) {
        LOG.trace("Visit class/interface type [{}].", declaration.getNameAsString());
        final var $AstBasedCodeModelClass = lookupCodeModelClass($container, declaration);
        this.findSkeletonMarker($AstBasedCodeModelClass).ifPresent($irrelevant -> {
            addTypeParameters($AstBasedCodeModelClass, $AstBasedCodeModelClass.binaryName(), declaration, AST2CodeModelUtil::correspondingType);
            addSuperClasses($AstBasedCodeModelClass, declaration);
            addInterfaces($AstBasedCodeModelClass, declaration);
        });
        super.visit(declaration, $AstBasedCodeModelClass);
    }

    /**
     * Based on the declared AST {@code enum} this method looks for the according skeletal {@linkplain com.sun.codemodel.ClassType#ENUM enum} within the given code-model type
     * container and amends the following components:
     * <ul>
     * <li>adds according implemented types</li>
     * <li>nothing else, because {@code enum}s do not have type arguments nor super types</li>
     * </ul>
     *
     * @param declaration
     *            the given AST {@code class}/{@code interface} declaration
     * @param $container
     *            the target code-model type container
     */
    @Override
    public final void visit(final EnumDeclaration declaration, final JClassContainer $container) {
        LOG.trace("Visit enum type [{}].", declaration.getNameAsString());
        final var $AstBasedCodeModelClass = lookupCodeModelClass($container, declaration);
        this.findSkeletonMarker($AstBasedCodeModelClass).ifPresent($irrelevant -> {
            addInterfaces($AstBasedCodeModelClass, declaration);
        });
        super.visit(declaration, $AstBasedCodeModelClass);
    }

    /**
     * Based on the declared AST {@code record} this method looks for the according skeletal {@linkplain com.sun.codemodel.ClassType#CLASS class} (see
     * {@link AST2CodeModelSkeleton#visit(RecordDeclaration, JClassContainer)}) within the given code-model type container and amends the following components:
     * <ul>
     * <li>adds according super types</li>
     * <li>adds according implemented types</li>
     * <li>nothing else, because {@code record}s do not have type arguments</li>
     * </ul>
     *
     * @param declaration
     *            the given AST {@code class}/{@code interface} declaration
     * @param $container
     *            the target code-model type container
     */
    @Override
    public final void visit(final RecordDeclaration declaration, final JClassContainer $container) {
        LOG.trace("Visit record type [{}].", declaration.getNameAsString());
        final var $AstBasedCodeModelClass = lookupCodeModelClass($container, declaration);
        this.findSkeletonMarker($AstBasedCodeModelClass).ifPresent($irrelevant -> {
            addTypeParameters($AstBasedCodeModelClass, $AstBasedCodeModelClass.binaryName(), declaration, AST2CodeModelUtil::correspondingType);
            addInterfaces($AstBasedCodeModelClass, declaration);
        });
        super.visit(declaration, $AstBasedCodeModelClass);
    }

    private static final JDefinedClass lookupCodeModelClass(final JClassContainer $container, final TypeDeclaration<?> declaration) {
        return findClass($container, declaration).orElseThrow(() -> new IllegalStateException(format("Cannot find expected code-model skeleton %s in %s!", declaration.getNameAsString(), $container)));
    }

    private static final JTypeVar lookupCodeModelTypeVar(final JGenerifiable $container, final TypeParameter declaration) {
        return findTypeVar($container, declaration).orElseThrow(() -> new IllegalStateException(format("Cannot find expected code-model skeleton %s in %s!", declaration.getNameAsString(), $container)));
    }

    private static final <SCOPE extends JGenerifiable> SCOPE addTypeParameters(final SCOPE $target, final String label, final NodeWithTypeParameters<?> declaration,
                                                                               final BiFunction<? super SCOPE, ? super ClassOrInterfaceType, ? extends JType> correspondingTypeFor) {
        for (final var typeParameter : declaration.getTypeParameters()) {
            LOG.debug("Add parameter type [{}] (of [{}]) into [{}],", typeParameter.getNameAsString(), typeParameter.asString(), label);
            $target.generify(typeParameter.getNameAsString());
        }
        for (final var typeParameter : declaration.getTypeParameters()) {
            LOG.debug("Set binding for parameter type [{}] of [{}],", typeParameter.asString(), label);
            final var $typeVar = lookupCodeModelTypeVar($target, typeParameter);
            final var bounds = typeParameter.getTypeBound();
            if ((bounds == null) || bounds.isEmpty()) {
                // nothing to do
            } else if (bounds.size() == 1) {
                final var binding = correspondingTypeFor.apply($target, bounds.get(0)).boxify();
                $typeVar.bound(binding);
            } else {
                final var binding = new JIntersectionType(bounds.stream().map(b -> correspondingTypeFor.apply($target, b).boxify()).collect(toList()));
                $typeVar.bound(binding);
            }
        }
        return $target;
    }

    private static final JDefinedClass addSuperClasses(final JDefinedClass $AstBasedCodeModelClass, final NodeWithExtends<?> declaration) {
        for (final var parentType : declaration.getExtendedTypes()) {
            LOG.debug("Add super type [{}] into [{}],", parentType.asString(), $AstBasedCodeModelClass.binaryName());
            $AstBasedCodeModelClass._extends(correspondingType($AstBasedCodeModelClass, parentType).boxify());
        }
        return $AstBasedCodeModelClass;
    }

    private static final JDefinedClass addInterfaces(final JDefinedClass $AstBasedCodeModelClass, final NodeWithImplements<?> declaration) {
        for (final var parentInterface : declaration.getImplementedTypes()) {
            LOG.debug("Add interface [{}] into [{}],", parentInterface.asString(), $AstBasedCodeModelClass.binaryName());
            $AstBasedCodeModelClass._implements(correspondingType($AstBasedCodeModelClass, parentInterface).boxify());
        }
        return $AstBasedCodeModelClass;
    }

    /**
     * Based on the declared AST {@code constructor} this method adds a {@linkplain JDefinedClass#constructor(int) code-model constructor} into the according skeletal
     * {@linkplain JDefinedClass type} including:
     * <ul>
     * <li>constructor scoped type parameters</li>
     * <li>parameters</li>
     * <li>thrown exceptions/errors/throwables</li>
     * </ul>
     *
     * @param declaration
     *            the given AST {@code class}/{@code interface} declaration
     * @param $container
     *            the target code-model type container
     */
    @Override
    public final void visit(final ConstructorDeclaration declaration, final JClassContainer $container) {
        LOG.trace("Visit constructor decaration [{}].", declaration.getNameAsString());
        assertTrue($container.isClass(), "The container must be a class.");
        assertTrue($container instanceof JDefinedClass, "The container must be a defined class.");
        final var $AstBasedCodeModelClass = (JDefinedClass) $container;
        this.findSkeletonMarker($AstBasedCodeModelClass).ifPresent($irrelevant -> {
            final var $constructor = addConstructor($AstBasedCodeModelClass, declaration);
            addTypeParameters($constructor, $constructor.name(), declaration, AST2CodeModelUtil::correspondingType);
            addParameters($constructor, declaration);
            addThrows($constructor, declaration);
        });
        // deliberately not descending into the body, see below
    }

    /**
     * Based on the declared AST {@code method} this method adds a {@linkplain JDefinedClass#method(int, JType, String) code-model method} into the according skeletal
     * {@linkplain JDefinedClass type} including:
     * <ul>
     * <li>method scoped type parameters</li>
     * <li>parameters</li>
     * <li>return type</li>
     * <li>thrown exceptions/errors/throwables</li>
     * </ul>
     *
     * @param declaration
     *            the given AST {@code class}/{@code interface} declaration
     * @param $container
     *            the target code-model type container
     */
    @Override
    public final void visit(final MethodDeclaration declaration, final JClassContainer $container) {
        LOG.trace("Visit method decaration [{}].", declaration.getNameAsString());
        assertTrue($container.isClass(), "The container must be a class.");
        assertTrue($container instanceof JDefinedClass, "The container must be a defined class.");
        final var $AstBasedCodeModelClass = (JDefinedClass) $container;
        this.findSkeletonMarker($AstBasedCodeModelClass).ifPresent($irrelevant -> {
            final var $method = addMethod($AstBasedCodeModelClass, declaration);
            addTypeParameters($method, $method.name(), declaration, AST2CodeModelUtil::correspondingType);
            addParameters($method, declaration);
            addReturnType($method, declaration); /* set return-type AFTER adding the type-parameters */
            addThrows($method, declaration);
        });
        // deliberately not descending into the body, see below
    }

    /**
     * Based on the declared AST {@code field}(s) this method adds the according {@linkplain JDefinedClass#field(int, JType, String) code-model field(s)} (one for each declared
     * variable, e.g., {@code int a, b[];}) into the according skeletal {@linkplain JDefinedClass type}, without any initial value.
     *
     * @implNote This method does not visit the initial values, because they are deliberately not considered (as all bodies). Note, the fields are added with their declared
     *           modifiers only, i.e., without the implicit modifiers of interface fields ({@code public static final}).
     * @param declaration
     *            the given AST field declaration
     * @param $container
     *            the target code-model type container
     */
    @Override
    public final void visit(final FieldDeclaration declaration, final JClassContainer $container) {
        LOG.trace("Visit field declaration [{}].", declaration.getVariables());
        assertTrue($container instanceof JDefinedClass, "The container must be a defined class.");
        final var $AstBasedCodeModelClass = (JDefinedClass) $container;
        this.findSkeletonMarker($AstBasedCodeModelClass).ifPresent($irrelevant -> {
            for (final var variable : declaration.getVariables()) {
                LOG.debug("Add field [{}] into [{}],", variable.getNameAsString(), $AstBasedCodeModelClass.binaryName());
                $AstBasedCodeModelClass.field(correspondingModifiers(declaration), correspondingType($AstBasedCodeModelClass, variable.getType()), variable.getNameAsString());
            }
        });
    }

    /**
     * Based on the declared AST {@code enum} constant this method adds the according {@linkplain JDefinedClass#enumConstant(String) code-model enum constant} into the according
     * skeletal {@linkplain com.sun.codemodel.ClassType#ENUM enum}.
     *
     * @implNote This method does not visit the constant's arguments and class body, because they are deliberately not considered (as all bodies).
     * @param declaration
     *            the given AST enum constant declaration
     * @param $container
     *            the target code-model type container
     */
    @Override
    public final void visit(final EnumConstantDeclaration declaration, final JClassContainer $container) {
        LOG.trace("Visit enum constant declaration [{}].", declaration.getNameAsString());
        assertTrue($container instanceof JDefinedClass, "The container must be a defined class.");
        final var $AstBasedCodeModelEnum = (JDefinedClass) $container;
        this.findSkeletonMarker($AstBasedCodeModelEnum).ifPresent($irrelevant -> {
            LOG.debug("Add enum constant [{}] into [{}],", declaration.getNameAsString(), $AstBasedCodeModelEnum.binaryName());
            $AstBasedCodeModelEnum.enumConstant(declaration.getNameAsString());
        });
    }

    /**
     * Based on the declared AST annotation element this method adds the according {@linkplain JDefinedClass#method(int, JType, String) code-model method} into the according
     * skeletal {@linkplain com.sun.codemodel.ClassType#ANNOTATION_TYPE_DECL annotation type}, without its default value.
     *
     * @param declaration
     *            the given AST annotation member declaration
     * @param $container
     *            the target code-model type container
     */
    @Override
    public final void visit(final AnnotationMemberDeclaration declaration, final JClassContainer $container) {
        LOG.trace("Visit annotation member declaration [{}].", declaration.getNameAsString());
        assertTrue($container instanceof JDefinedClass, "The container must be a defined class.");
        final var $AstBasedCodeModelAnnotation = (JDefinedClass) $container;
        this.findSkeletonMarker($AstBasedCodeModelAnnotation).ifPresent($irrelevant -> {
            LOG.debug("Add annotation element [{}] into [{}],", declaration.getNameAsString(), $AstBasedCodeModelAnnotation.binaryName());
            $AstBasedCodeModelAnnotation.method(correspondingModifiers(declaration), correspondingType($AstBasedCodeModelAnnotation, declaration.getType()), declaration.getNameAsString());
        });
    }

    private static final JMethod addConstructor(final JDefinedClass $AstBasedCodeModelClass, final ConstructorDeclaration declaration) {
        LOG.debug("Add constructor [{}] into [{}],", declaration.getNameAsString(), $AstBasedCodeModelClass.binaryName());
        return $AstBasedCodeModelClass.constructor(correspondingModifiers(declaration));
    }

    private static final JMethod addMethod(final JDefinedClass $AstBasedCodeModelClass, final MethodDeclaration declaration) {
        LOG.debug("Add method [{}] into [{}],", declaration.getNameAsString(), $AstBasedCodeModelClass.binaryName());
        return $AstBasedCodeModelClass.method(correspondingModifiers(declaration), $AstBasedCodeModelClass.owner().VOID, declaration.getNameAsString());
    }

    private static final void addParameters(final JMethod $callable, final CallableDeclaration<?> declaration) {
        for (final var parameter : declaration.getParameters()) {
            LOG.trace("Add parameter [{}] into {} [{}] of [{}],", parameter.getNameAsString(), label(declaration),  declaration.getNameAsString(), enclosingClass($callable).binaryName());
            $callable.param(correspondingModifiers(parameter), correspondingType($callable, parameter.getType()), parameter.getNameAsString());
        }
    }

    private static final void addReturnType(final JMethod $method, final MethodDeclaration declaration) {
        LOG.debug("Set return type [{}] of method [{}],", declaration.getType().asString(), declaration.getNameAsString());
        $method.type(correspondingType($method, declaration.getType()));
    }

    private static final void addThrows(final JMethod $callable, final CallableDeclaration<?> declaration) {
        for (final var thrown : declaration.getThrownExceptions()) {
            LOG.trace("Add exception [{}] into {} [{}] of [{}],", thrown.asString(), label(declaration), declaration.getNameAsString(), enclosingClass($callable).binaryName());
            $callable._throws(correspondingType($callable, thrown).boxify());
        }
    }

    private static final String label(final CallableDeclaration<?> declaration) {
        return declaration.isConstructorDeclaration() ? "constructor" : "method";
    }

    /*
     * Bodies (incl. initial values and the class bodies of enum constants) are deliberately not considered. Thus, this visitor does not descend into them; otherwise, anonymous
     * and local classes (and their members) would be taken as members of the enclosing type.
     */
    @Override
    public final void visit(final CompactConstructorDeclaration declaration, final JClassContainer $container) {
        // deliberately not descending into bodies, see above
    }

    @Override
    public final void visit(final InitializerDeclaration declaration, final JClassContainer $container) {
        // deliberately not descending into bodies, see above
    }

}
