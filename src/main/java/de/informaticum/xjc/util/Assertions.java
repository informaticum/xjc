package de.informaticum.xjc.util;

import static de.informaticum.xjc.util.CodeModelAnalysis.doesThrow;
import static de.informaticum.xjc.util.CodeModelAnalysis.render;
import static de.informaticum.xjc.util.OutlineAnalysis.fullNameOf;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import com.sun.codemodel.JClass;
import com.sun.codemodel.JExpression;
import com.sun.codemodel.JMethod;
import com.sun.codemodel.JType;
import com.sun.tools.xjc.outline.FieldOutline;
import de.informaticum.xjc.api.XjcOption;

/**
 * Util class (technically a non-instantiable enum container) to check the internal assumptions of the plug-ins at runtime. If an assumption is not fulfilled, each method throws an
 * {@link AssertionError}.
 *
 * The general checks require a failure message: either a {@link String} (for constant messages) or a {@link Supplier} (for messages that need to be composed, which is only done on
 * failure). The specific checks (e.g., {@link #assertOptional(FieldOutline)}) already know their failure message.
 *
 * @implNote In contrast to the keyword {@code assert}, these checks cannot be disabled. There is intentionally no assertion library in use, since such a library would become a
 *           runtime dependency of each project using the plug-ins.
 * @implNote A failing failure message never hides the violated assumption: Any {@link RuntimeException} while composing the message becomes part of the message instead. Similarly,
 *           if a specific check cannot be evaluated (e.g., because of {@code null}), its assumption is considered to be violated.
 * @implNote The conditions are intentionally lambdas instead of method references: {@code $type::isPrimitive} would already fail on creation if {@code $type} is {@code null},
 *           i.e., outside the check.
 */
public enum Assertions {
    ;

    /**
     * Checks that the given condition is fulfilled.
     *
     * @param condition
     *            the condition to check
     * @param message
     *            the failure message
     */
    public static final void assertTrue(final boolean condition, final String message) {
        assertTrue(condition, () -> message);
    }

    /**
     * Checks that the given condition is fulfilled.
     *
     * @param condition
     *            the condition to check
     * @param message
     *            supplies the failure message (only called on failure)
     */
    public static final void assertTrue(final boolean condition, final Supplier<String> message) {
        check(() -> condition, message);
    }

    /**
     * Checks that the given condition is not fulfilled.
     *
     * @param condition
     *            the condition to check
     * @param message
     *            the failure message
     */
    public static final void assertFalse(final boolean condition, final String message) {
        assertTrue(!condition, message);
    }

    /**
     * Checks that the given condition is not fulfilled.
     *
     * @param condition
     *            the condition to check
     * @param message
     *            supplies the failure message (only called on failure)
     */
    public static final void assertFalse(final boolean condition, final Supplier<String> message) {
        assertTrue(!condition, message);
    }

    /**
     * Fails in any case, e.g., because an unexpected branch has been reached.
     *
     * @param message
     *            the failure message
     */
    public static final void fail(final String message) {
        fail(() -> message);
    }

    /**
     * Fails in any case, e.g., because an unexpected branch has been reached.
     *
     * @param message
     *            supplies the failure message
     */
    public static final void fail(final Supplier<String> message) {
        check(() -> false, message);
    }

    /**
     * Checks that the given lookup has found something.
     *
     * @param lookup
     *            the lookup result to check
     * @param message
     *            the failure message
     */
    public static final void assertPresent(final Optional<?> lookup, final String message) {
        assertPresent(lookup, () -> message);
    }

    /**
     * Checks that the given lookup has found something.
     *
     * @param lookup
     *            the lookup result to check
     * @param message
     *            supplies the failure message (only called on failure)
     */
    public static final void assertPresent(final Optional<?> lookup, final Supplier<String> message) {
        check(() -> lookup.isPresent(), message);
    }

    /**
     * Checks that the given lookup has found nothing.
     *
     * @param lookup
     *            the lookup result to check
     * @param message
     *            the failure message
     */
    public static final void assertAbsent(final Optional<?> lookup, final String message) {
        assertAbsent(lookup, () -> message);
    }

    /**
     * Checks that the given lookup has found nothing.
     *
     * @param lookup
     *            the lookup result to check
     * @param message
     *            supplies the failure message (only called on failure)
     */
    public static final void assertAbsent(final Optional<?> lookup, final Supplier<String> message) {
        check(() -> lookup.isEmpty(), message);
    }

    /**
     * Checks that a method has been removed, i.e., that the given lookup does not find it any longer.
     *
     * @param $lookup
     *            the lookup result to check
     */
    public static final void assertRemoved(final Optional<? extends JMethod> $lookup) {
        check(() -> $lookup.isEmpty(), "The method is expected to have been removed", () -> signatureOf($lookup.orElseThrow()));
    }

    /**
     * Checks that the given option is not {@linkplain XjcOption#isActivated() activated}, e.g., because the opposite case has already been handled.
     *
     * @param option
     *            the option to check
     */
    public static final void assertDeactivated(final XjcOption option) {
        check(() -> !option.isActivated(), "The option is expected to be deactivated", () -> option.getArgument());
    }

    /**
     * Checks that the given field is {@linkplain OutlineAnalysis#isOptional(FieldOutline) optional}.
     *
     * @param field
     *            the field to check
     */
    public static final void assertOptional(final FieldOutline field) {
        check(() -> OutlineAnalysis.isOptional(field), "The field is expected to be optional", () -> fullNameOf(field.parent()) + "#" + field.getPropertyInfo().getName(false));
    }

    /**
     * Checks that there is a default value.
     *
     * @param $default
     *            the default value to check
     */
    public static final void assertDefault(final Optional<?> $default) {
        check(() -> $default.isPresent(), "A default value is expected", () -> "none");
    }

    /**
     * Checks that there is no default value.
     *
     * @param $default
     *            the default value to check
     */
    public static final void assertNoDefault(final Optional<?> $default) {
        check(() -> $default.isEmpty(), "No default value is expected", () -> render((JExpression) $default.orElseThrow()));
    }

    /**
     * Checks that the given class represents an interface.
     *
     * @param type
     *            the class to check
     */
    public static final void assertInterface(final Class<?> type) {
        check(() -> type.isInterface(), "The class is expected to be an interface", () -> type.getName());
    }

    /**
     * Checks that the given type is {@linkplain JType#isPrimitive() primitive}.
     *
     * @param $type
     *            the type to check
     */
    public static final void assertPrimitive(final JType $type) {
        check(() -> $type.isPrimitive(), "The type is expected to be primitive", () -> $type.fullName());
    }

    /**
     * Checks that the given type is not {@linkplain JType#isPrimitive() primitive}.
     *
     * @param $type
     *            the type to check
     */
    public static final void assertNoPrimitive(final JType $type) {
        check(() -> !$type.isPrimitive(), "The type is expected not to be primitive", () -> $type.fullName());
    }

    /**
     * Checks that the given type is a {@linkplain JType#isReference() reference type}.
     *
     * @param $type
     *            the type to check
     */
    public static final void assertReference(final JType $type) {
        check(() -> $type.isReference(), "The type is expected to be a reference type", () -> $type.fullName());
    }

    /**
     * Checks that the given type is no {@linkplain JType#isReference() reference type}.
     *
     * @param $type
     *            the type to check
     */
    public static final void assertNoReference(final JType $type) {
        check(() -> !$type.isReference(), "The type is expected not to be a reference type", () -> $type.fullName());
    }

    /**
     * Checks that the given type is a {@linkplain CodeModelAnalysis#isCollectionType(JType) collection type}.
     *
     * @param $type
     *            the type to check
     */
    public static final void assertCollectionType(final JType $type) {
        check(() -> CodeModelAnalysis.isCollectionType($type), "The type is expected to be a collection type", () -> $type.fullName());
    }

    /**
     * Checks that the given method {@linkplain CodeModelAnalysis#isCollectionMethod(JMethod) returns a collection}.
     *
     * @param $method
     *            the method to check
     */
    public static final void assertCollectionMethod(final JMethod $method) {
        check(() -> CodeModelAnalysis.isCollectionMethod($method), "The method is expected to return a collection", () -> signatureOf($method));
    }

    /**
     * Checks that the given method does not {@linkplain CodeModelAnalysis#isCollectionMethod(JMethod) return a collection}.
     *
     * @param $method
     *            the method to check
     */
    public static final void assertNoCollectionMethod(final JMethod $method) {
        check(() -> !CodeModelAnalysis.isCollectionMethod($method), "The method is expected not to return a collection", () -> signatureOf($method));
    }

    /**
     * Checks that the given method does not {@linkplain CodeModelAnalysis#isOptionalMethod(JMethod) return an optional value}.
     *
     * @param $method
     *            the method to check
     */
    public static final void assertNoOptionalMethod(final JMethod $method) {
        check(() -> !CodeModelAnalysis.isOptionalMethod($method), "The method is expected not to return an optional value", () -> signatureOf($method));
    }

    /**
     * Checks that the given method returns nothing.
     *
     * @param $method
     *            the method to check
     */
    public static final void assertVoidMethod(final JMethod $method) {
        check(() -> $method.type().equals($method.type().owner().VOID), "The method is expected to return nothing", () -> signatureOf($method));
    }

    /**
     * Checks that the given method {@linkplain CodeModelAnalysis#doesThrow(JMethod, JClass) declares to throw} the given exception.
     *
     * @param $method
     *            the method to check
     * @param $exception
     *            the expected exception
     */
    public static final void assertDeclaredException(final JMethod $method, final JClass $exception) {
        check(() -> doesThrow($method, $exception), "The method is expected to declare the exception", () -> signatureOf($method) + ", " + $exception.fullName());
    }

    /** @implNote A constructor has got no return type. */
    private static final String signatureOf(final JMethod $method) {
        return ($method.type() == null ? "" : $method.type().fullName() + " ") + $method.name() + "(...)";
    }

    private static final void check(final BooleanSupplier condition, final String expectation, final Supplier<String> actual) {
        check(condition, () -> expectation + ", but found: " + textOf(actual, "unknown"));
    }

    private static final void check(final BooleanSupplier condition, final Supplier<String> message) {
        RuntimeException cause = null;
        try {
            if (condition.getAsBoolean()) {
                return;
            }
        } catch (final RuntimeException any) {
            cause = any;
        }
        throw new AssertionError(textOf(message, "An internal assumption is violated"), cause);
    }

    private static final String textOf(final Supplier<String> text, final String fallback) {
        try {
            return text.get();
        } catch (final RuntimeException any) {
            return fallback + " (no details available because of: " + any + ")";
        }
    }

}
