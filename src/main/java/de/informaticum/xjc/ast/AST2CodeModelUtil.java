package de.informaticum.xjc.ast;

import static com.sun.codemodel.JType.parse;
import static de.informaticum.xjc.ast.JavaParserAnalysis.boundTypesOf;
import static de.informaticum.xjc.ast.JavaParserAnalysis.rootScope;
import static de.informaticum.xjc.util.Assertions.assertTrue;
import static java.util.stream.Collectors.toList;
import static org.slf4j.LoggerFactory.getLogger;
import java.util.Arrays;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.nodeTypes.NodeWithModifiers;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.type.IntersectionType;
import com.github.javaparser.ast.type.Type;
import com.github.javaparser.ast.type.TypeParameter;
import com.github.javaparser.ast.type.WildcardType;
import com.github.javaparser.resolution.UnsolvedSymbolException;
import com.github.javaparser.resolution.types.ResolvedIntersectionType;
import com.github.javaparser.resolution.types.ResolvedReferenceType;
import com.github.javaparser.resolution.types.ResolvedType;
import com.github.javaparser.resolution.types.ResolvedWildcard;
import com.sun.codemodel.JClass;
import com.sun.codemodel.JClassContainer;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JGenerifiable;
import com.sun.codemodel.JIntersectionType;
import com.sun.codemodel.JMethod;
import com.sun.codemodel.JMod;
import com.sun.codemodel.JPackage;
import com.sun.codemodel.JType;
import com.sun.codemodel.JTypeSuperWildcard;
import com.sun.codemodel.JTypeVar;
import de.informaticum.xjc.util.CodeModelAnalysis;
import de.informaticum.xjc.util.IterationUtil;
import org.slf4j.Logger;

/**
 * Util class (technically a non-instantiable enum container) to provide some helper functions according to java-parser/AST to code-model conversion.
 */
public enum AST2CodeModelUtil {
    ;

    private static final Logger LOG = getLogger(AST2CodeModelUtil.class);

    private static final String INSUFFICENT_BOUND_TYPES_MESSAGE = "Cannot handle a Java Intersection-Type with less than 2 bound types.";

    private static final String MISSING_TYPE_PARAMETER_MESSAGE = "Cannot handle a Type Variable without a declaration in neither method/constructor nor in (enclosing) declaring type.";
    private static final Supplier<IllegalStateException> MISSING_TYPE_PARAMETER = () -> new IllegalStateException(MISSING_TYPE_PARAMETER_MESSAGE);

    /**
     * Maps the {@linkplain Modifier java-parser modifier} onto the according {@linkplain JMod code-model modifier}.
     *
     * @param modifier
     *            the input java-parser modifier
     * @return the according code-model modifier
     */
    public static final int correspondingModifier(final Modifier modifier) {
        switch (modifier.getKeyword()) {
            case ABSTRACT:
                return JMod.ABSTRACT;
            case FINAL:
                return JMod.FINAL;
            case NATIVE:
                return JMod.NATIVE;
            case PRIVATE:
                return JMod.PRIVATE;
            case PROTECTED:
                return JMod.PROTECTED;
            case PUBLIC:
                return JMod.PUBLIC;
            case STATIC:
                return JMod.STATIC;
            case SYNCHRONIZED:
                return JMod.SYNCHRONIZED;
            case TRANSIENT:
                return JMod.TRANSIENT;
            case VOLATILE:
                return JMod.VOLATILE;
            case DEFAULT:
                // Not representable: The code-model has no "default" modifier. Thus, a default method of an interface currently cannot be distinguished from an abstract one.
                return JMod.NONE;
            case STRICTFP:
                // Deliberately ignored: "strictfp" has no effect since Java 17 (all floating-point operations are strict), and the code-model has no such modifier.
                return JMod.NONE;
            case TRANSITIVE:
                // Deliberately ignored: "transitive" only occurs in module declarations ("requires transitive ..." in module-info.java), never at types or members.
                return JMod.NONE;
            case SEALED:
            case NON_SEALED:
                // Deliberately ignored: The code-model has no such modifiers, and the permitted subtypes are irrelevant for the type information provided by the stubs.
                return JMod.NONE;
            default:
                // any keyword unknown to this mapping (e.g., of a future Java version)
                return JMod.NONE;
        }
    }

    /**
     * Maps the {@linkplain NodeWithModifiers java-parser node with modifiers} onto the according combination of {@linkplain JMod code-model modifiers}.
     *
     * @param node
     *            the input java-parser node with modifiers
     * @return the according combination of code-model modifiers
     */
    public static final int correspondingModifiers(final NodeWithModifiers<?> node) {
        return node.getModifiers().stream().mapToInt(AST2CodeModelUtil::correspondingModifier).reduce(JMod.NONE, (x, y) -> x | y);
    }

    /**
     * Maps the {@linkplain TypeDeclaration java-parser type declaration} onto the according combination of {@linkplain JMod code-model modifiers}. In addition, this method removes
     * the {@link JMod#ABSTRACT} modifier if the given type declaration is an interface. (This is because there is a bug in the code-model API: interfaces are not allowed to
     * declare the "abstract" modifier explicitly.)
     *
     * @param type
     *            the input java-parser type declaration
     * @return the according combination of code-model modifiers
     */
    public static final int correspondingModifiers(final TypeDeclaration<?> type) {
        var modifiers = correspondingModifiers((NodeWithModifiers<?>) type);
        if (type.isClassOrInterfaceDeclaration() && type.asClassOrInterfaceDeclaration().isInterface()) {
            // there is a bug in the code-model API: interfaces are not allowed to declare the "abstract" or "static" modifier explicitly
            modifiers &= ~JMod.ABSTRACT;
            modifiers &= ~JMod.STATIC;
        }
        return modifiers;
    }

    /**
     * Looks up an existing {@linkplain JDefinedClass code-model type} within the given {@linkplain JClassContainer type container (either package or class)} using the name of the
     * given {@linkplain TypeDeclaration java-parser type}.
     *
     * @param $container
     *            the class container (either package or class) to look for requested type
     * @param type
     *            the type to look for
     * @return the according code-model class if existing
     */
    public static final Optional<JDefinedClass> findClass(final JClassContainer $container, final TypeDeclaration<?> type) {
        return IterationUtil.streamOf($container.classes())
                            .filter($Class -> $Class.name().equals(type.getNameAsString()))
                            .findFirst();
    }

    /**
     * Looks up an existing {@linkplain JTypeVar code-model type variable} within the given {@linkplain JGenerifiable type variable container (either class or method/constructor)}
     * using the name of the given {@linkplain TypeParameter java-parser type parameter}.
     *
     * @param $container
     *            the type variable container (either class or method/constructor) to look for requested type variable
     * @param typeParameter
     *            the type parameter to look for
     * @return the according code-model tye variable if existing
     */
    public static final Optional<JTypeVar> findTypeVar(final JGenerifiable $container, final TypeParameter typeParameter) {
        return Arrays.stream($container.typeParams())
                     .filter(tp -> tp.name().equals(typeParameter.getNameAsString()))
                     .findFirst();
    }

    /**
     * Maps the {@linkplain Type java-parser (unresolved) type} onto the according {@linkplain JType code-model type} starting at the given {@link JMethod method} to resolve type
     * names. In particular, this method might declare some specific type parameters which are unknown at any other position.
     *
     * @param $scope
     *            to starting point of any type name resolving
     * @param type
     *            the input java-parser (unresolved) type
     * @return the according code-model type
     */
    public static final JType correspondingType(final JMethod $scope, final Type type) {
        try {
            LOG.debug("Start resolving unresolved type [{}]", type.asString());
            final var resolvedType = resolveWithImportPrecedence(type);
            LOG.debug("Resolved type for [{}] is [{}]", type.asString(), resolvedType.describe());
            return correspondingType($scope, resolvedType);
        } catch (final UnsolvedSymbolException unsolved) {
            LOG.debug("Failed to resolve type [{}]", type.asString());
            return correspondingType($scope, type, CodeModelAnalysis::_package, CodeModelAnalysis::getTypeVariable);
        }
    }

    /**
     * Maps the {@linkplain Type java-parser (unresolved) type} onto the according {@linkplain JType code-model type} starting at the given {@link JDefinedClass class} to resolve
     * type names. In particular, this class might declare some specific type parameters which are unknown at any other position.
     *
     * @param $Scope
     *            to starting point of any type name resolving
     * @param type
     *            the input java-parser (unresolved) type
     * @return the according code-model type
     */
    public static final JType correspondingType(final JDefinedClass $Scope, final Type type) {
        try {
            LOG.debug("Start resolving unresolved type [{}]", type.asString());
            final var resolvedType = resolveWithImportPrecedence(type);
            LOG.debug("Resolved type for [{}] is [{}]", type.asString(), resolvedType.describe());
            return correspondingType($Scope, resolvedType);
        } catch (final UnsolvedSymbolException unsolved) {
            LOG.debug("Failed to resolve type [{}]", type.asString());
            return correspondingType($Scope, type, JClass::_package, CodeModelAnalysis::getTypeVariable);
        }
    }

    private static final <SCOPE> JType correspondingType(final SCOPE $scope, final Type type,
                                                         final Function<? super SCOPE, ? extends JPackage> packageOf,
                                                         final BiFunction<? super SCOPE, ? super String, ? extends Optional<? extends JType>> typeVariableFor) {
        LOG.debug("Start mapping unresolved type [{}]", type.asString());
        final BiFunction<SCOPE, Type, JType> recursion = ($s, t) -> correspondingType($s, t, packageOf, typeVariableFor);
        final JType $result;
        // straight types
        if      (type.isVoidType()            ) { $result = packageOf.apply($scope).owner().VOID;                                                                        }
        else if (type.isPrimitiveType()       ) { $result = parse(packageOf.apply($scope).owner(), type.asPrimitiveType().asString());                                   }
        else if (type.isTypeParameter()       ) { $result = typeVariableFor.apply($scope, type.asTypeParameter().getNameAsString()).orElseThrow(MISSING_TYPE_PARAMETER); }
        // array types
        else if (type.isArrayType()           ) { $result = recursion.apply($scope, type.asArrayType().getComponentType()).array(); }
        // composed types
        else if (type.isClassOrInterfaceType()) { $result = correspondingType($scope, type.asClassOrInterfaceType(), packageOf, recursion); }
        else if (type.isWildcardType()        ) { $result = correspondingType($scope, type.asWildcardType(),         packageOf, recursion); }
        else if (type.isIntersectionType()    ) { $result = correspondingType($scope, type.asIntersectionType(),                recursion); }
        // further types, not yet considered
     // else if (type.isUnionType()           ) { throw new UnsupportedOperationException("TODO: Support unresolved Union Type: "    + type.asString()); }
     // else if (type.isUnknownType()         ) { throw new UnsupportedOperationException("TODO: Support unresolved Unknown Type: "  + type.asString()); }
     // else if (type.isVarType()             ) { throw new UnsupportedOperationException("TODO: Support unresolved Var Type: "      + type.asString()); }
        else { throw new UnsupportedOperationException("TODO: Support unresolved ??? Type: " + type.asString()); }
        LOG.debug("Mapping for unresolved type [{}] is [{}]", type.asString(), $result.toString());
        return $result;
    }

    /**
     * Maps the {@linkplain ResolvedType java-parser (resolved) type} onto the according {@linkplain JType code-model type} starting at the given {@link JMethod method} to resolve
     * type names. In particular, this method might declare some specific type parameters which are unknown at any other position.
     *
     * @param $scope
     *            to starting point of any type name resolving
     * @param type
     *            the input java-parser (resolved) type
     * @return the according code-model type
     */
    public static final JType correspondingType(final JMethod $scope, final ResolvedType type) {
        return correspondingType($scope, type, CodeModelAnalysis::owner, CodeModelAnalysis::getTypeVariable);
    }

    /**
     * Maps the {@linkplain ResolvedType java-parser (resolved) type} onto the according {@linkplain JType code-model type} starting at the given {@link JDefinedClass class} to resolve
     * type names. In particular, this class might declare some specific type parameters which are unknown at any other position.
     *
     * @param $Scope
     *            to starting point of any type name resolving
     * @param type
     *            the input java-parser (resolved) type
     * @return the according code-model type
     */
    public static final JType correspondingType(final JDefinedClass $Scope, final ResolvedType type) {
        return correspondingType($Scope, type, JDefinedClass::owner, CodeModelAnalysis::getTypeVariable);
    }

    private static final <SCOPE> JType correspondingType(final SCOPE $scope, final ResolvedType type,
                                                         final Function<? super SCOPE, ? extends JCodeModel> modelOf,
                                                         final BiFunction<? super SCOPE, ? super String, ? extends Optional<? extends JType>> typeVariableFor) {
        LOG.debug("Start mapping resolved type [{}]", type.describe());
        final BiFunction<SCOPE, ResolvedType, JType> recursion = ($s, rt) -> correspondingType($s, rt, modelOf, typeVariableFor);
        final JType $result;
        // straight types
        if      (type.isNull()                           ) { $result = modelOf.apply($scope).NULL;                                                                          }
        else if (type.isVoid()                           ) { $result = modelOf.apply($scope).VOID;                                                                          }
        else if (type.isPrimitive()                      ) { $result = parse(modelOf.apply($scope), type.asPrimitive().describe());                                         }
        else if (type.isTypeVariable()                   ) { $result = typeVariableFor.apply($scope, type.asTypeParameter().getName()).orElseThrow(MISSING_TYPE_PARAMETER); }
        // array types
        else if (type.isArray()                          ) { $result = recursion.apply($scope, type.asArrayType().getComponentType()).array(); }
        // composed types
        else if (type.isReferenceType()                  ) { $result = correspondingType($scope, type.asReferenceType(),          modelOf, recursion); }
        else if (type.isWildcard()                       ) { $result = correspondingType($scope, type.asWildcard(),               modelOf, recursion); }
        else if (type instanceof ResolvedIntersectionType) { $result = correspondingType($scope, (ResolvedIntersectionType) type,          recursion); }
        // further types, not yet considered
     // else if (type.isConstraint()                     ) { throw new UnsupportedOperationException("TODO: Support resolved Lambda Constraint Type: "  + type.describe()); }
     // else if (type.isInferenceVariable()              ) { throw new UnsupportedOperationException("TODO: Support resolved Union Type: "              + type.describe()); }
     // else if (type.isUnionType()                      ) { throw new UnsupportedOperationException("TODO: Support resolved Inference Variable Type: " + type.describe()); }
        else { throw new UnsupportedOperationException("TODO: Support resolved ??? Type: " + type.describe()); }
        LOG.debug("Mapping for resolved type [{}] is [{}]", type.describe(), $result.toString());
        return $result;
    }

    /**
     * Helper method to run {@link Type#resolve()} but considers existing import statements to be used in preference over fallback resolving, even if such import may not have been
     * resolved successfully (e.g. imported type is part of some external jar-file/3rd-party library but is not part of the current class path setup).
     *
     * @see com.github.javaparser.symbolsolver.javaparsermodel.JavaParserFacade#convertToUsage(Type) Converting a {@code Type} into a {@code ResolvedType}
     * @see com.github.javaparser.symbolsolver.javaparsermodel.contexts.CompilationUnitContext#solveType(String, java.util.List) Cascading resolve behaviour of
     *      {@code CompilationUnitContext}
     */
    private static final ResolvedType resolveWithImportPrecedence(final Type type)
    throws UnsolvedSymbolException {
        final var resolvedType = type.resolve();
        if (resolvedType.isReferenceType()) {
            // ATTENTION! EDGE-CASE: If a resolved reference type has a matching import statement ...
            assertTrue(type.isClassOrInterfaceType(), () -> "The reference type [" + type + "] must be a class or an interface.");
            final var rootScope = rootScope(type.asClassOrInterfaceType());
            final var importDeclaration = accordingImportDeclaration(rootScope);
            if (importDeclaration.isPresent()) {
                // ... but this imported type couldn't have been resolved (e.g. is part of some external jar-file/3rd-party library and is not part of the current class path setup)
                // and coincidentally there is a similar named type within either the current package or the "java.lang" package ...
                final var resolvedRootScope = rootScope.resolve();
                assertTrue(resolvedRootScope.isReferenceType(), () -> "The scope [" + rootScope.getNameAsString() + "] must be a reference type.");
                final var rootScopeReferenceType = resolvedRootScope.asReferenceType();
                final var inPackage = type.findCompilationUnit().flatMap(CompilationUnit::getPackageDeclaration).map(p -> p.getNameAsString() + "." + rootScope.getNameAsString()).filter(pt -> pt.equals(rootScopeReferenceType.getQualifiedName())).isPresent();
                final var inJavaLang = ("java.lang." + rootScope.getNameAsString()).equals(rootScopeReferenceType.getQualifiedName());
                if (inPackage || inJavaLang) {
                    LOG.warn("Skip type resolving of [{}] onto [{}] by preferring of unresolved import statement [{}]", type.asString(), resolvedType.describe(), importDeclaration.get().getNameAsString());
                    // ... then the Java Parser will resolve to this type instead.
                    // HOWEVER, in our use-case the imported type should be used preferentially. So mark this type unresolvable by throwing the according marker exception.
                    throw new UnsolvedSymbolException(type.asString());
                }
            }
        }
        return resolvedType;
    }

    /**
     * Helper method to look for an import statement according to the given (unresolved) java-parser type.
     *
     * @param type
     *            the input java-parser (unresolved) type
     * @return the according import statement (if existing)
     */
    private static final Optional<ImportDeclaration> accordingImportDeclaration(final ClassOrInterfaceType type) {
        return type.findCompilationUnit()
                   .map(ast -> ast.getImports().stream())
                   .map(imports -> imports.filter(id -> id.getNameAsString().endsWith("." + rootScope(type).getNameAsString())))
                   .flatMap(Stream::findFirst);
    }

    private static final <SCOPE> JClass correspondingType(final SCOPE $scope, final ClassOrInterfaceType type,
                                                          final Function<? super SCOPE, ? extends JPackage> packageOf,
                                                          final BiFunction<? super SCOPE, ? super Type, ? extends JType> correspondingTypeFor) {
        final var sqcn = type.getNameWithScope();
        final var $model = packageOf.apply($scope).owner();
        final var $type = accordingImportDeclaration(type).map(ImportDeclaration::getNameAsString)
                                                          // join import         > import java.util.Map;
                                                          // and type reference  > public Map.Entry foo() { ... }
                                                          // to code-model type  > "java.util.Map.Entry"
                                                          .map(decl -> decl.substring(0, decl.length() - rootScope(type).getNameAsString().length()) + sqcn)
                                                          .map(fqcn -> CodeModelAnalysis.getClass($model, fqcn))
                                                          .orElseGet(() -> {
                                                              // The given type is not resolved -- but if it where a type parameter, it would have been resolved.
                                                              // In result, there is no need to look for an according type variable. Just do class lookup.
                                                              final var $package = packageOf.apply($scope);
                                                              final var prefix = $package.isUnnamed(/* a.k.a. is root package */) ? "" : $package.name() + ".";
                                                              // Without an according import declaration, a sibling type has a higher precedence than an absolute type.
                                                              // But use CodeModelAnalysis#getDefinedClass lookup only! CodeModelAnalysis#getClass always returns a result and
                                                              // that result may be false-positive.
                                                              final var sibling = CodeModelAnalysis.getDefinedClass($model, prefix + sqcn).map($Class -> (JClass) $Class);
                                                              // Otherwise, the type cannot be resolved at all, so its fully qualified name must be guessed:
                                                              // - A simple name (without any dot) denotes a type of the own package, since a type of a named
                                                              //   package cannot refer to a type of the unnamed package. Within the unnamed package, the prefix is empty.
                                                              //   On-demand imports ("import x.*;") are deliberately not considered: The own package takes precedence
                                                              //   over them, and as the type exists nowhere, its actual package cannot be told anyway.
                                                              // - A name with dots is taken as fully qualified name. Without an according import declaration, it cannot
                                                              //   be told whether it denotes a type of some package or a nested type of the own package.
                                                              final var fqcn = sqcn.contains(".") ? sqcn : prefix + sqcn;
                                                              return sibling.orElseGet(() -> CodeModelAnalysis.getClass($model, fqcn));
                                                          });
        final var genericArgs = type.getTypeArguments();
        if (genericArgs != null && genericArgs.isPresent() && genericArgs.get().isNonEmpty()) {
            LOG.debug("Mapping for raw type [{}] of unresolved type [{}] is [{}]", sqcn, type.asString(), $type.toString());
            return $type.narrow(genericArgs.get().stream().map(n -> correspondingTypeFor.apply($scope, n)).map(JType::boxify).collect(toList()));
        } else {
            return $type;
        }
    }

    private static final <SCOPE> JClass correspondingType(final SCOPE $scope, final ResolvedReferenceType type,
                                                          final Function<? super SCOPE, ? extends JCodeModel> modelOf,
                                                          final BiFunction<? super SCOPE, ? super ResolvedType, ? extends JType> correspondingTypeFor) {
        final var fqcn = type.getQualifiedName();
        final var $model = modelOf.apply($scope);
        final var $type = CodeModelAnalysis.getClass($model, fqcn);
        final var genericArgs = type.typeParametersValues();
        if ((genericArgs != null) && !genericArgs.isEmpty()) {
            LOG.debug("Mapping for raw type [{}] of resolved type [{}] is [{}]", fqcn, type.describe(), $type.toString());
            return $type.narrow(genericArgs.stream().map(n -> correspondingTypeFor.apply($scope, n)).map(JType::boxify).collect(toList()));
        } else {
            return $type;
        }
    }

    private static final <SCOPE> JClass correspondingType(final SCOPE $scope, final WildcardType type,
                                                          final Function<? super SCOPE, ? extends JPackage> packageOf,
                                                          final BiFunction<? super SCOPE, ? super Type, ? extends JType> correspondingTypeFor) {
        if (type.getExtendedType().isPresent()) {
            final var $bound = correspondingTypeFor.apply($scope, type.getExtendedType().get());
            return $bound.boxify().wildcard();
        } else if (type.getSuperType().isPresent()) {
            final var $bound = correspondingTypeFor.apply($scope, type.getSuperType().get());
            return new JTypeSuperWildcard($bound.boxify());
        } else {
            final var $model = packageOf.apply($scope).owner();
            return $model.ref(Object.class).wildcard();
        }
    }

    private static final <SCOPE> JClass correspondingType(final SCOPE $scope, final ResolvedWildcard type,
                                                          final Function<? super SCOPE, ? extends JCodeModel> modelOf,
                                                          final BiFunction<? super SCOPE, ? super ResolvedType, ? extends JType> correspondingTypeFor) {
        if (type.isUpperBounded()) {
            // "? extends X" (note: javaparser's ResolvedWildcard#isUpperBounded() means "extends")
            final var $bound = correspondingTypeFor.apply($scope, type.getBoundedType());
            return $bound.boxify().wildcard();
        } else if (type.isLowerBounded()) {
            // "? super X" (note: javaparser's ResolvedWildcard#isLowerBounded() means "super")
            final var $bound = correspondingTypeFor.apply($scope, type.getBoundedType());
            return new JTypeSuperWildcard($bound.boxify());
        } else {
            final var $model = modelOf.apply($scope);
            return $model.ref(Object.class).wildcard();
        }
    }

    private static final <SCOPE> JClass correspondingType(final SCOPE $scope, final IntersectionType type,
                                                          final BiFunction<? super SCOPE, ? super Type, ? extends JType> correspondingTypeFor) {
        final var bounds = type.getElements();
        if ((bounds == null) || (bounds.size() < 2)) {
            throw new IllegalStateException(INSUFFICENT_BOUND_TYPES_MESSAGE);
        } else {
            return new JIntersectionType(bounds.stream().map(b -> correspondingTypeFor.apply($scope, b).boxify()).collect(toList()));
        }
    }

    private static final <SCOPE> JClass correspondingType(final SCOPE $scope, final ResolvedIntersectionType type,
                                                          final BiFunction<? super SCOPE, ? super ResolvedType, ? extends JType> correspondingTypeFor) {
        final var bounds = boundTypesOf(type);
        if ((bounds == null) || (bounds.size() < 2)) {
            throw new IllegalStateException(INSUFFICENT_BOUND_TYPES_MESSAGE);
        } else {
            return new JIntersectionType(bounds.stream().map(b -> correspondingTypeFor.apply($scope, b).boxify()).collect(toList()));
        }
    }

}
