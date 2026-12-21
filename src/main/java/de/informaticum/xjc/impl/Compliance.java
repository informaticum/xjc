package de.informaticum.xjc.impl;

import static com.sun.codemodel.JMod.PUBLIC;
import static com.sun.codemodel.JMod.STATIC;
import static de.informaticum.xjc.util.CodeModelAnalysis.allThrows;
import static java.lang.reflect.Modifier.isPublic;
import static java.lang.reflect.Modifier.isStatic;
import static java.util.Arrays.asList;
import static java.util.Arrays.stream;
import static java.util.Collections.emptySet;
import static java.util.Collections.newSetFromMap;
import static java.util.stream.Collectors.toList;
import static org.slf4j.LoggerFactory.getLogger;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import com.sun.codemodel.JClass;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JMethod;
import com.sun.codemodel.JType;
import com.sun.codemodel.JTypeVar;
import de.informaticum.xjc.util.ClassLoadingUtil;
import org.slf4j.Logger;

/**
 * Common compliance checks of the {@linkplain de.informaticum.xjc.api.InterfaceCandidate interface candidates}, i.e., whether the methods of a generated class implement the
 * mandatory methods of an interface candidate, and which type arguments the (generic) interface candidate gets thereby.
 * <p>
 * Generic interface candidates are supported in terms of their own type parameters (e.g., {@code NameSetter<T>} with {@code void setName(T)} is complied with by a class
 * declaring {@code void setName(String)} as {@code NameSetter<String>}). Not supported (i.e., the interface candidate is not complied with, so that no uncompilable code is
 * generated) are: methods with own type parameters, lower bounded wildcards ({@code ? super X}), and type parameters that cannot be bound by the methods' signatures.
 */
final class Compliance {

    private static final Logger LOG = getLogger(Compliance.class);
    private static final String NOT_LOADABLE = "Super class [{}] of [{}] is neither defined in the code model nor loadable. Thus, its methods are not considered.";
    private static final String UNBOUND = "Type parameter [{}] cannot be bound by the methods of [{}]. Thus, the compliance cannot be decided.";

    /**
     * A mandatory method of an interface candidate. Its types may refer to the type parameters of the interface candidate.
     */
    static final class Signature {

        final String name;

        final JType returnType;

        final List<JType> parameters;

        final List<JClass> thrown;

        Signature(final String name, final JType returnType, final List<JType> parameters, final List<JClass> thrown) {
            this.name = name;
            this.returnType = returnType;
            this.parameters = parameters;
            this.thrown = thrown;
        }

    }

    /**
     * A method of a generated class, either declared by the generated class itself or inherited from any of its super classes.
     */
    static final class Implementation {

        final JType returnType;

        final List<JType> parameters;

        final List<JClass> thrown;

        final boolean implementing;

        Implementation(final JType returnType, final List<JType> parameters, final List<JClass> thrown, final boolean implementing) {
            this.returnType = returnType;
            this.parameters = parameters;
            this.thrown = thrown;
            this.implementing = implementing;
        }

    }

    /**
     * Thrown if a signature of an interface candidate uses an unsupported feature (see {@link Compliance}).
     */
    static final class UnsupportedSignatureException
    extends Exception {

        private static final long serialVersionUID = 1L;

        UnsupportedSignatureException(final String message) {
            super(message);
        }

    }

    private Compliance() {
        throw new UnsupportedOperationException();
    }

    /**
     * Checks whether the given generated class implements all given mandatory methods of an interface candidate, and determines the type arguments of the interface
     * candidate thereby.
     *
     * @param $Class
     *            the generated class
     * @param $typeParameters
     *            the type parameters of the interface candidate
     * @param signatures
     *            the mandatory methods of the interface candidate
     * @return the type arguments (in order of the type parameters; empty for a non-generic interface candidate) if the generated class complies, or nothing otherwise
     */
    static Optional<List<JClass>> bindTypeArguments(final JDefinedClass $Class, final List<JTypeVar> $typeParameters, final List<Signature> signatures) {
        final var variables = newSetFromMap(new IdentityHashMap<JTypeVar, Boolean>());
        variables.addAll($typeParameters);
        var bindings = new IdentityHashMap<JTypeVar, JClass>();
        for (final var signature : signatures) {
            final var bound = bind($Class, signature, variables, bindings);
            if (bound.isEmpty()) {
                return Optional.empty();
            }
            bindings = bound.get();
        }
        final var arguments = new ArrayList<JClass>();
        for (final var $typeParameter : $typeParameters) {
            final var $argument = bindings.get($typeParameter);
            if ($argument == null) {
                LOG.debug(UNBOUND, $typeParameter.name(), $Class.fullName());
                return Optional.empty();
            }
            arguments.add($argument);
        }
        return Optional.of(arguments);
    }

    private static Optional<IdentityHashMap<JTypeVar, JClass>> bind(final JDefinedClass $Class, final Signature signature, final Set<JTypeVar> variables,
                                                                    final IdentityHashMap<JTypeVar, JClass> bindings) {
        for (final var implementation : findImplementations($Class, signature.name, signature.parameters.size())) {
            final var attempt = new IdentityHashMap<>(bindings);
            var matches = true;
            for (int i = 0; matches && i < signature.parameters.size(); i++) {
                matches = unify(signature.parameters.get(i), implementation.parameters.get(i), variables, attempt, false);
            }
            if (matches) {
                // the nearest method with matching parameters decides (it hides any inherited one)
                return implementation.implementing && unify(signature.returnType, implementation.returnType, variables, attempt, true)
                       && isCompliantThrows(substitute(signature.thrown, attempt), implementation.thrown) ? Optional.of(attempt) : Optional.empty();
            }
        }
        return Optional.empty();
    }

    private static List<JClass> substitute(final List<JClass> $types, final Map<JTypeVar, JClass> bindings) {
        // an unbound type parameter is kept; then it does not match any actual exception (see #isSubClass(JClass, JClass))
        return $types.stream().map($type -> bindings.getOrDefault($type, $type)).collect(toList());
    }

    /**
     * Checks whether a method's actual return type is compliant with the return type of the method of the interface candidate. A primitive return type (including
     * {@code void}) is compliant with the very same primitive type only (in particular, {@code int} does not override {@code Number} or {@code Integer}); a reference
     * return type is compliant with each of its super types (covariant return type).
     *
     * @param $Expected
     *            the return type of the method of the interface candidate
     * @param $Actual
     *            the return type of the method of the generated class
     * @return {@code true} iff the actual return type is compliant
     */
    static boolean isCompliantReturnType(final JType $Expected, final JType $Actual) {
        return unify($Expected, $Actual, emptySet(), new IdentityHashMap<>(), true);
    }

    /**
     * Unifies an expected type (of the interface candidate, possibly referring to its type parameters) with an actual type (of the generated class) and binds the type
     * parameters thereby.
     *
     * @param covariant
     *            {@code true} if the actual type may be a sub-type of the expected type (return types); {@code false} if it must be the very same type (parameter types)
     */
    private static boolean unify(final JType $Expected, final JType $Actual, final Set<JTypeVar> variables, final Map<JTypeVar, JClass> bindings, final boolean covariant) {
        if ($Expected instanceof JTypeVar && variables.contains($Expected)) {
            if ($Actual.isPrimitive()) {
                return false;
            }
            final var $Bound = bindings.get($Expected);
            if ($Bound == null) {
                bindings.put((JTypeVar) $Expected, (JClass) $Actual);
                return true;
            }
            return unify($Bound, $Actual, emptySet(), bindings, covariant);
        } else if ($Expected.isPrimitive() || $Actual.isPrimitive()) {
            return $Expected.fullName().equals($Actual.fullName());
        } else if ($Expected.isArray()) {
            return $Actual.isArray() && unify($Expected.elementType(), $Actual.elementType(), variables, bindings, covariant);
        } else if ($Actual.isArray()) {
            return covariant && isObject((JClass) $Expected);
        } else if (isWildcard((JClass) $Expected) || isWildcard((JClass) $Actual)) {
            // wildcards only occur as type arguments; see #unifyArguments(...)
            return false;
        }
        final var $E = (JClass) $Expected;
        final var $A = (JClass) $Actual;
        if (!covariant) {
            return isSameErasure($E, $A) && unifyArguments($E, $A, variables, bindings, false);
        } else if (isObject($E)) {
            return true;
        } else {
            for (final var $Super : superTypes($A)) {
                if (isSameErasure($E, $Super)) {
                    // a raw expected type is a super type of each parameterisation; otherwise, the type arguments must be contained (which fails conservatively for super
                    // types whose type arguments are unknown, see #superTypes(JClass))
                    return !$E.isParameterized() || unifyArguments($E, $Super, variables, bindings, true);
                }
            }
            return false;
        }
    }

    private static boolean unifyArguments(final JClass $Expected, final JClass $Actual, final Set<JTypeVar> variables, final Map<JTypeVar, JClass> bindings,
                                          final boolean containment) {
        final var $expected = $Expected.getTypeParameters();
        final var $actual = $Actual.getTypeParameters();
        if ($expected.size() != $actual.size()) {
            // in particular, a raw type versus a parameterised type
            return false;
        }
        for (int i = 0; i < $expected.size(); i++) {
            final var $E = $expected.get(i);
            final var $A = $actual.get(i);
            if (isWildcard($E)) {
                // The code model itself cannot express "? super X", but the IncludeSourcesPlugin adds such wildcards (JTypeSuperWildcard).
                if (isLowerBoundedWildcard($E)) {
                    return false;
                }
                // ? extends X contains X, any sub-type of X, and any ? extends Y with Y being a sub-type of X; but within a parameter type, the wildcards must be equal
                final var $Bound = isWildcard($A) ? $A._extends() : $A;
                if (!(containment || isWildcard($A)) || !unify($E._extends(), $Bound, variables, bindings, containment)) {
                    return false;
                }
            } else if (isWildcard($A) || !unify($E, $A, variables, bindings, false)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isWildcard(final JClass $Class) {
        return $Class.fullName().startsWith("?");
    }

    private static boolean isLowerBoundedWildcard(final JClass $Class) {
        return $Class.fullName().startsWith("? super ");
    }

    /**
     * Checks whether the erasures of both given classes are the same. Two classes (other than type variables) are compared by their names, since the code model represents
     * the very same class in different ways (e.g., as {@link JDefinedClass}, as referenced runtime class, or as {@linkplain com.sun.codemodel.JDirectClass unknown class}),
     * and these representations do not equal each other. In contrast, two type variables are the same only if they are identical, since distinct type variables (e.g., of a
     * class and of its super class) may share their name.
     *
     * @param $One
     *            the one class
     * @param $Other
     *            the other class
     * @return {@code true} iff the erasures of both given classes are the same
     */
    private static boolean isSameErasure(final JClass $One, final JClass $Other) {
        final var $one = $One.erasure();
        final var $other = $Other.erasure();
        if ($one instanceof JTypeVar || $other instanceof JTypeVar) {
            return $one == $other;
        } else {
            return $one.fullName().equals($other.fullName());
        }
    }

    private static boolean isObject(final JClass $Class) {
        return !$Class.isParameterized() && Object.class.getName().equals($Class.fullName());
    }

    /**
     * @return the given class and all its super classes and super interfaces, as far as known by the code model: the code model does not substitute the
     *         type parameters of super types (e.g., {@code Names<String>} extends {@code ArrayList<T>}), and a runtime class's super types are raw types; thus, a
     *         parameterised super type only matches by its erasure (see {@link #unify(JType, JType, Set, Map, boolean)}); the super types of a type variable are the super
     *         types of its bound ({@link Object} if unbounded)
     */
    private static List<JClass> superTypes(final JClass $Class) {
        final var result = new ArrayList<JClass>();
        final var visited = new HashSet<String>();
        final var visitedVariables = newSetFromMap(new IdentityHashMap<JTypeVar, Boolean>());
        final var queue = new ArrayDeque<JClass>(List.of($Class));
        while (!queue.isEmpty()) {
            final var $Current = queue.poll();
            if ($Current instanceof JTypeVar) {
                // the code model fails on the interfaces of an unbounded type variable; its bound is its only direct super type anyway
                if (visitedVariables.add((JTypeVar) $Current)) {
                    result.add($Current);
                    queue.add($Current._extends());
                }
            } else if (visited.add($Current.fullName())) {
                result.add($Current);
                if ($Current._extends() != null) {
                    queue.add($Current._extends());
                }
                $Current._implements().forEachRemaining(queue::add);
            }
        }
        return result;
    }

    /**
     * @param $Sub
     *            the potential sub-type
     * @param $Super
     *            the potential super type
     * @return {@code true} iff the erasure of the given super type is a super type of the given sub-type (or the very same type)
     */
    static boolean isSubType(final JClass $Sub, final JClass $Super) {
        return superTypes($Sub).stream().anyMatch($Type -> isSameErasure($Type, $Super));
    }

    /**
     * Checks whether a method's actual {@code throws} clause is compliant with the {@code throws} clause of the method of the interface candidate, i.e., each checked
     * exception thrown by the actual method is a sub-type of an exception thrown by the method of the interface candidate. Unchecked exceptions (sub-types of
     * {@link RuntimeException} or {@link Error}) are not considered.
     *
     * @implNote An exception type, whose super classes are unknown (neither defined in the code model nor loadable), is considered as a checked exception.
     * @param $expected
     *            the exceptions thrown by the method of the interface candidate
     * @param $actual
     *            the exceptions thrown by the method of the generated class
     * @return {@code true} iff the actual {@code throws} clause is compliant
     */
    static boolean isCompliantThrows(final Collection<? extends JClass> $expected, final Collection<? extends JClass> $actual) {
        return $actual.stream().allMatch($thrown -> isUnchecked($thrown) || $expected.stream().anyMatch($allowed -> isSubClass($thrown, $allowed)));
    }

    private static boolean isUnchecked(final JClass $exception) {
        return isSubClass($exception, $exception.owner().ref(RuntimeException.class)) || isSubClass($exception, $exception.owner().ref(Error.class));
    }

    private static boolean isSubClass(final JClass $Sub, final JClass $Super) {
        for (var $Current = $Sub; $Current != null; $Current = $Current._extends()) {
            if (isSameErasure($Current, $Super)) {
                return true;
            }
            if ($Current instanceof JTypeVar && isObject($Current._extends())) {
                // the super class of an unbounded type variable is Object, whose super class is unknown to the code model (it is Object again)
                return isSameErasure($Current._extends(), $Super);
            }
        }
        return false;
    }

    /**
     * Looks for the implementation of a method within the given generated class and its super classes.
     *
     * @param $Class
     *            the generated class
     * @param name
     *            the method's name
     * @param $parameters
     *            the method's (exact) parameter types
     * @return the implementation if any, i.e., if the nearest method with these parameter types is a {@code public} instance method
     */
    static Optional<Implementation> findImplementation(final JDefinedClass $Class, final String name, final JType... $parameters) {
        for (final var implementation : findImplementations($Class, name, $parameters.length)) {
            var matches = true;
            for (int i = 0; matches && i < $parameters.length; i++) {
                matches = unify($parameters[i], implementation.parameters.get(i), emptySet(), new IdentityHashMap<>(), false);
            }
            if (matches) {
                return Optional.of(implementation).filter(impl -> impl.implementing);
            }
        }
        return Optional.empty();
    }

    /**
     * Looks for all methods with the given name and number of parameters within the given generated class and its super classes, nearest first. The super classes are either
     * defined in the code model as well or are loaded and analysed by reflection (e.g., {@link Object}).
     *
     * @implNote Not considered are: methods inherited from the generated class' own interfaces (i.e., {@code default} methods), because they are not distinguishable from
     *           abstract methods in the code model (it knows no {@code default} modifier); and the type arguments of a parameterised super class (its methods are considered with their declared types).
     */
    private static List<Implementation> findImplementations(final JDefinedClass $Class, final String name, final int arity) {
        final var result = new ArrayList<Implementation>();
        JClass $Current = $Class;
        while ($Current != null) {
            if ($Current.erasure() instanceof JDefinedClass) {
                for (final var $method : ((JDefinedClass) $Current.erasure()).methods()) {
                    if ($method.name().equals(name) && $method.listParamTypes().length == arity) {
                        result.add(implementation($method));
                    }
                }
                $Current = $Current.erasure()._extends();
            } else {
                loadClass($Current).ifPresent(type -> result.addAll(findImplementations(type, $Class.owner(), name, arity)));
                $Current = null;
            }
        }
        return result;
    }

    private static Implementation implementation(final JMethod $method) {
        final var mods = $method.mods().getValue();
        final var implementing = (mods & PUBLIC) != 0 && (mods & STATIC) == 0;
        return new Implementation($method.type(), asList($method.listParamTypes()), new ArrayList<>(allThrows($method)), implementing);
    }

    private static Optional<Class<?>> loadClass(final JClass $Class) {
        final var name = $Class.erasure().binaryName();
        final var loaded = ClassLoadingUtil.loadClass(name);
        if (loaded.isEmpty()) {
            LOG.warn(NOT_LOADABLE, name, $Class.fullName());
        }
        return loaded;
    }

    private static List<Implementation> findImplementations(final Class<?> type, final JCodeModel $model, final String name, final int arity) {
        final var result = new ArrayList<Implementation>();
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (final var method : current.getDeclaredMethods()) {
                if (method.getName().equals(name) && method.getParameterCount() == arity && !method.isSynthetic()) {
                    result.add(implementation(method, $model));
                }
            }
        }
        return result;
    }

    private static Implementation implementation(final Method method, final JCodeModel $model) {
        // the erased types are sufficient here: the type arguments of a runtime super class are not considered (see #findImplementations(JDefinedClass, String, int))
        return new Implementation($model._ref(method.getReturnType()), stream(method.getParameterTypes()).map($model::_ref).collect(toList()),
                                  stream(method.getExceptionTypes()).map($model::ref).collect(toList()), isPublic(method.getModifiers()) && !isStatic(method.getModifiers()));
    }

}
