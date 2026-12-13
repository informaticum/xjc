package de.informaticum.xjc.impl;

import static com.sun.codemodel.JMod.PUBLIC;
import static com.sun.codemodel.JMod.STATIC;
import static de.informaticum.xjc.util.CodeModelAnalysis.allThrows;
import static de.informaticum.xjc.util.CodeModelAnalysis.getMethod;
import static java.lang.reflect.Modifier.isPublic;
import static java.lang.reflect.Modifier.isStatic;
import static java.util.Arrays.asList;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toList;
import static org.slf4j.LoggerFactory.getLogger;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import com.sun.codemodel.JClass;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JMethod;
import com.sun.codemodel.JType;
import org.slf4j.Logger;

/**
 * Common compliance checks of the {@linkplain de.informaticum.xjc.api.InterfaceCandidate interface candidates}, i.e., whether a method of a generated class overrides a
 * method of an interface candidate.
 */
final class Compliance {

    private static final Logger LOG = getLogger(Compliance.class);
    private static final String NOT_LOADABLE = "Super class [{}] of [{}] is neither defined in the code model nor loadable. Thus, its methods are not considered.";

    /**
     * The implementation of an interface candidate's method by a generated class, i.e., a {@code public}, non-{@code static} method with the same name and the same
     * parameter types, either declared by the generated class itself or inherited from any of its super classes.
     */
    static final class Implementation {

        final JType returnType;

        final List<JClass> thrown;

        Implementation(final JType returnType, final List<JClass> thrown) {
            this.returnType = returnType;
            this.thrown = thrown;
        }

    }

    private Compliance() {
        throw new UnsupportedOperationException();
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
        if ($Expected.isPrimitive() || $Actual.isPrimitive()) {
            return $Expected.fullName().equals($Actual.fullName());
        } else {
            return ((JClass) $Expected).isAssignableFrom((JClass) $Actual);
        }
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
        final var name = $Super.erasure().fullName();
        for (var $Current = $Sub; $Current != null; $Current = $Current._extends()) {
            if ($Current.erasure().fullName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Looks for the implementation of a method within the given generated class and its super classes. The super classes are either defined in the code model as well
     * or are loaded and analysed by reflection (e.g., {@link Object}).
     *
     * @implNote Not considered are: methods inherited from the generated class' own interfaces (i.e., {@code default} methods), because they are not distinguishable from
     *           abstract methods in the code model (version 3.0.2 knows no {@code default} modifier); and the type arguments of a parameterised super class (its methods are compared by their erasure).
     * @param $Class
     *            the generated class
     * @param name
     *            the method's name
     * @param $parameters
     *            the method's parameter types
     * @return the implementation if any
     */
    static Optional<Implementation> findImplementation(final JDefinedClass $Class, final String name, final JType... $parameters) {
        JClass $Current = $Class;
        while ($Current != null) {
            if ($Current.erasure() instanceof JDefinedClass) {
                final var $method = getMethod((JDefinedClass) $Current.erasure(), name, $parameters);
                if ($method.isPresent()) {
                    return $method.filter(Compliance::isImplementing).map(Compliance::implementation);
                }
                $Current = $Current.erasure()._extends();
            } else {
                return loadClass($Current).flatMap(type -> findImplementation(type, $Class.owner(), name, $parameters));
            }
        }
        return Optional.empty();
    }

    private static boolean isImplementing(final JMethod $method) {
        final var mods = $method.mods().getValue();
        return (mods & PUBLIC) != 0 && (mods & STATIC) == 0;
    }

    private static Implementation implementation(final JMethod $method) {
        return new Implementation($method.type(), new ArrayList<>(allThrows($method)));
    }

    private static Optional<Class<?>> loadClass(final JClass $Class) {
        final var name = $Class.erasure().binaryName();
        for (final var loader : asList(Thread.currentThread().getContextClassLoader(), Compliance.class.getClassLoader())) {
            try {
                return Optional.of(Class.forName(name, false, loader));
            } catch (final ClassNotFoundException | LinkageError notLoadable) {
                continue;
            }
        }
        LOG.warn(NOT_LOADABLE, name, $Class.fullName());
        return Optional.empty();
    }

    private static Optional<Implementation> findImplementation(final Class<?> type, final JCodeModel $model, final String name, final JType... $parameters) {
        final var erasures = stream($parameters).map(p -> p.erasure().fullName()).collect(toList());
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (final var method : current.getDeclaredMethods()) {
                if (method.getName().equals(name) && stream(method.getParameterTypes()).map(p -> $model._ref(p).fullName()).collect(toList()).equals(erasures)) {
                    return Optional.of(method).filter(Compliance::isImplementing).map(m -> implementation(m, $model));
                }
            }
        }
        return Optional.empty();
    }

    private static boolean isImplementing(final Method method) {
        return isPublic(method.getModifiers()) && !isStatic(method.getModifiers());
    }

    private static Implementation implementation(final Method method, final JCodeModel $model) {
        return new Implementation($model._ref(method.getReturnType()), stream(method.getExceptionTypes()).map($model::ref).collect(toList()));
    }

}
