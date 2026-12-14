package de.informaticum.xjc.util;

import java.lang.reflect.InvocationTargetException;

/**
 * Util class (technically a non-instantiable enum container) to provide reflective access to internal (i.e., non-public) fields and methods, e.g., of the code model. Any
 * reflective problem is considered serious and thus thrown as {@link RuntimeException}.
 */
public enum ReflectionUtil {
    ;

    /**
     * Reflectively reads an internal field.
     *
     * @param <T>
     *            the expected type of the field value
     * @param owner
     *            the class declaring the field
     * @param name
     *            the field name
     * @param target
     *            the instance to read from
     * @return the current field value (of the static field if {@code target} is {@code null})
     * @throws RuntimeException
     *             if the field cannot be read reflectively
     */
    @SuppressWarnings("unchecked")
    public static final <T> T readInternalField(final Class<?> owner, final String name, final Object target) {
        try {
            final var internalField = owner.getDeclaredField(name);
            internalField.setAccessible(true);
            return (T) internalField.get(target);
        } catch (final IllegalArgumentException | IllegalAccessException | NoSuchFieldException | SecurityException seriousProblem) {
            throw new RuntimeException(seriousProblem);
        }
    }

    /**
     * Reflectively writes an internal field.
     *
     * @param owner
     *            the class declaring the field
     * @param name
     *            the field name
     * @param target
     *            the instance to write into (may be {@code null} to write a static field)
     * @param value
     *            the new field value (may be {@code null} to reset a non-primitive field)
     * @throws RuntimeException
     *             if the field cannot be written reflectively
     */
    public static final void writeInternalField(final Class<?> owner, final String name, final Object target, final Object value) {
        try {
            final var internalField = owner.getDeclaredField(name);
            internalField.setAccessible(true);
            internalField.set(target, value);
        } catch (final IllegalArgumentException | IllegalAccessException | NoSuchFieldException | SecurityException seriousProblem) {
            throw new RuntimeException(seriousProblem);
        }
    }

    /**
     * Reflectively invokes an internal method without parameters.
     *
     * @param <T>
     *            the expected type of the method result
     * @param owner
     *            the class declaring the method
     * @param name
     *            the method name
     * @param target
     *            the instance to invoke the method on
     * @return the method result (of the static method if {@code target} is {@code null})
     * @throws RuntimeException
     *             if the method cannot be invoked reflectively
     */
    @SuppressWarnings("unchecked")
    public static final <T> T invokeInternalMethod(final Class<?> owner, final String name, final Object target) {
        try {
            final var internalMethod = owner.getDeclaredMethod(name);
            internalMethod.setAccessible(true);
            return (T) internalMethod.invoke(target);
        } catch (final IllegalArgumentException | IllegalAccessException | NoSuchMethodException | InvocationTargetException | SecurityException seriousProblem) {
            throw new RuntimeException(seriousProblem);
        }
    }

}
