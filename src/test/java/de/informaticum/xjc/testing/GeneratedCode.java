package de.informaticum.xjc.testing;

import static java.util.Arrays.stream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import de.informaticum.xjc.testing.XjcRunner.CompiledClasses;

/**
 * Test helper for behaviour tests of generated code: compiles the code of a {@link SnapshotCase} once per JVM (cached) and offers some reflective shortcuts.
 */
public final class GeneratedCode {

    private static final Map<String, CompiledClasses> CACHE = new ConcurrentHashMap<>();

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> CACHE.values().forEach(c -> {
            try {
                c.close();
            } catch (final Exception ignore) {
                // best effort only
            }
        })));
    }

    private final CompiledClasses classes;

    private GeneratedCode(final CompiledClasses classes) {
        this.classes = classes;
    }

    /**
     * @param caseName
     *            the name of a {@link SnapshotCase}
     * @return the compiled code of that case
     */
    public static GeneratedCode of(final String caseName) {
        final var snapshotCase = SnapshotCase.ALL.stream().filter(c -> c.name().equals(caseName)).findFirst()
                                                 .orElseThrow(() -> new IllegalArgumentException("No such snapshot case: " + caseName));
        return new GeneratedCode(CACHE.computeIfAbsent(caseName, n -> snapshotCase.run().compile()));
    }

    /**
     * @param className
     *            the fully-qualified name of a generated class
     * @return the generated class
     */
    public Class<?> type(final String className) {
        try {
            return this.classes.loadClass(className);
        } catch (final ClassNotFoundException e) {
            throw new IllegalArgumentException(e);
        }
    }

    /**
     * @param className
     *            the fully-qualified name of a generated class
     * @param arguments
     *            the constructor arguments (the constructor is chosen by the number of arguments; must be unique)
     * @return a new instance, created by the (possibly non-public) constructor
     */
    public Object create(final String className, final Object... arguments) {
        final var candidates = stream(this.type(className).getDeclaredConstructors()).filter(c -> c.getParameterCount() == arguments.length).toArray(Constructor[]::new);
        if (candidates.length != 1) {
            throw new IllegalArgumentException("No unique constructor of " + className + " with " + arguments.length + " parameters");
        }
        try {
            candidates[0].setAccessible(true);
            return candidates[0].newInstance(arguments);
        } catch (final InvocationTargetException e) {
            throw rethrow(e);
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Invokes a (possibly non-public) method, chosen by name and number of arguments (must be unique within the class hierarchy).
     *
     * @param target
     *            the target instance, or a {@link Class} for static methods
     * @param methodName
     *            the method name
     * @param arguments
     *            the method arguments
     * @return the method's result
     */
    public static Object call(final Object target, final String methodName, final Object... arguments) {
        final var type = target instanceof Class ? (Class<?>) target : target.getClass();
        final var method = findMethod(type, methodName, arguments.length);
        try {
            method.setAccessible(true);
            return method.invoke(target instanceof Class ? null : target, arguments);
        } catch (final InvocationTargetException e) {
            throw rethrow(e);
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * @param type
     *            the type to analyse
     * @param methodName
     *            the method name
     * @param parameterCount
     *            the number of parameters
     * @return the unique method of the given name and number of parameters (declared by the given type or by any super type)
     */
    public static Method findMethod(final Class<?> type, final String methodName, final int parameterCount) {
        for (var current = type; current != null; current = current.getSuperclass()) {
            final var candidates = stream(current.getDeclaredMethods()).filter(m -> m.getName().equals(methodName) && m.getParameterCount() == parameterCount)
                                                                       .filter(m -> !m.isBridge()).toArray(Method[]::new);
            if (candidates.length == 1) {
                return candidates[0];
            } else if (candidates.length > 1) {
                throw new IllegalArgumentException("Ambiguous method " + type.getName() + "#" + methodName + " with " + parameterCount + " parameters");
            }
        }
        throw new IllegalArgumentException("No method " + type.getName() + "#" + methodName + " with " + parameterCount + " parameters");
    }

    private static RuntimeException rethrow(final InvocationTargetException e) {
        final var cause = e.getCause();
        if (cause instanceof RuntimeException) {
            return (RuntimeException) cause;
        } else if (cause instanceof Error) {
            throw (Error) cause;
        } else {
            return new IllegalStateException(cause);
        }
    }

}
