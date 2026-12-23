package de.informaticum.xjc.util;

import static de.informaticum.xjc.testing.XjcRunner.classOutline;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.Test;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JExpr;
import com.sun.codemodel.JMod;
import com.sun.tools.xjc.outline.FieldOutline;
import de.informaticum.xjc.api.CommandLineArgument;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Tests {@link Assertions}: the failure messages, and that no failure message is able to hide the violated assumption.
 */
public class AssertionsTest {

    private static final String NULL_POINTER = " (no details available because of: java.lang.NullPointerException";

    private static final Supplier<String> UNUSED = () -> { throw new IllegalStateException("must not be called"); };

    private static final Supplier<String> COMPOSED = () -> "composed";

    private static void assertFailure(final ThrowingCallable check, final String message) {
        assertThatExceptionOfType(AssertionError.class).isThrownBy(check).withMessage(message).withNoCause();
    }

    private static void assertFailureOnNull(final ThrowingCallable check, final String expectation) {
        assertThatExceptionOfType(AssertionError.class).isThrownBy(check).withMessageStartingWith(expectation).withCauseInstanceOf(NullPointerException.class);
    }

    @Test
    public void testGeneralChecks() {
        Assertions.assertTrue(true, "constant");
        Assertions.assertFalse(false, "constant");
        Assertions.assertPresent(Optional.of("x"), "constant");
        Assertions.assertAbsent(Optional.empty(), "constant");
        assertFailure(() -> Assertions.assertTrue(false, "constant, 100 %"), "constant, 100 %");
        assertFailure(() -> Assertions.assertFalse(true, "constant"), "constant");
        assertFailure(() -> Assertions.assertPresent(Optional.empty(), "constant"), "constant");
        assertFailure(() -> Assertions.assertAbsent(Optional.of("x"), "constant"), "constant");
        assertFailure(() -> Assertions.fail("constant"), "constant");
        assertFailure(() -> Assertions.assertTrue(false, COMPOSED), "composed");
        assertFailure(() -> Assertions.assertFalse(true, COMPOSED), "composed");
        assertFailure(() -> Assertions.assertPresent(Optional.empty(), COMPOSED), "composed");
        assertFailure(() -> Assertions.assertAbsent(Optional.of("x"), COMPOSED), "composed");
        assertFailure(() -> Assertions.fail(COMPOSED), "composed");
    }

    @Test
    public void testMessageIsComposedOnFailureOnly() {
        Assertions.assertTrue(true, UNUSED);
        Assertions.assertFalse(false, UNUSED);
        Assertions.assertPresent(Optional.of("x"), UNUSED);
        Assertions.assertAbsent(Optional.empty(), UNUSED);
    }

    @Test
    public void testFailingMessageDoesNotHideTheViolation() {
        assertFailure(() -> Assertions.assertTrue(false, UNUSED),
                      "An internal assumption is violated (no details available because of: java.lang.IllegalStateException: must not be called)");
        final FieldOutline missing = null;
        assertThatExceptionOfType(AssertionError.class).isThrownBy(() -> Assertions.assertTrue(missing != null, () -> "Unexpected null: " + missing.getRawType()))
                                                       .withMessageStartingWith("An internal assumption is violated" + NULL_POINTER);
    }

    @Test
    public void testNullViolatesEachSpecificCheck() {
        assertFailureOnNull(() -> Assertions.assertPresent(null, "constant"), "constant");
        assertFailureOnNull(() -> Assertions.assertAbsent(null, "constant"), "constant");
        assertFailureOnNull(() -> Assertions.assertRemoved(null), "The method is expected to have been removed, but found: unknown" + NULL_POINTER);
        assertFailureOnNull(() -> Assertions.assertDeactivated(null), "The option is expected to be deactivated, but found: unknown" + NULL_POINTER);
        assertFailureOnNull(() -> Assertions.assertOptional(null), "The field is expected to be optional, but found: unknown" + NULL_POINTER);
        assertFailureOnNull(() -> Assertions.assertDefault(null), "A default value is expected, but found: none");
        assertFailureOnNull(() -> Assertions.assertNoDefault(null), "No default value is expected, but found: unknown" + NULL_POINTER);
        assertFailureOnNull(() -> Assertions.assertInterface(null), "The class is expected to be an interface, but found: unknown" + NULL_POINTER);
        assertFailureOnNull(() -> Assertions.assertPrimitive(null), "The type is expected to be primitive, but found: unknown" + NULL_POINTER);
        assertFailureOnNull(() -> Assertions.assertNoPrimitive(null), "The type is expected not to be primitive, but found: unknown" + NULL_POINTER);
        assertFailureOnNull(() -> Assertions.assertNoReference(null), "The type is expected not to be a reference type, but found: unknown" + NULL_POINTER);
        assertFailureOnNull(() -> Assertions.assertReference(null), "The type is expected to be a reference type, but found: unknown" + NULL_POINTER);
        assertFailureOnNull(() -> Assertions.assertCollectionType(null), "The type is expected to be a collection type, but found: unknown" + NULL_POINTER);
        assertFailureOnNull(() -> Assertions.assertCollectionMethod(null), "The method is expected to return a collection, but found: unknown" + NULL_POINTER);
        assertFailureOnNull(() -> Assertions.assertNoCollectionMethod(null), "The method is expected not to return a collection, but found: unknown" + NULL_POINTER);
        assertFailureOnNull(() -> Assertions.assertNoOptionalMethod(null), "The method is expected not to return an optional value, but found: unknown" + NULL_POINTER);
        assertFailureOnNull(() -> Assertions.assertVoidMethod(null), "The method is expected to return nothing, but found: unknown" + NULL_POINTER);
        assertFailureOnNull(() -> Assertions.assertDeclaredException(null, null), "The method is expected to declare the exception, but found: unknown" + NULL_POINTER);
    }

    @Test
    public void testSpecificChecks() throws Exception {
        final var $model = new JCodeModel();
        final var $Class = $model._class("demo.Demo");
        final var $List = $model.ref(List.class).narrow(String.class);
        final var $Exception = $model.ref(IllegalArgumentException.class);
        final var $void = $Class.method(JMod.PUBLIC, $model.VOID, "nothing");
        final var $list = $Class.method(JMod.PUBLIC, $List, "list");
        final var $optional = $Class.method(JMod.PUBLIC, $model.ref(Optional.class).narrow(String.class), "optional");
        final var $constructor = $Class.constructor(JMod.PUBLIC);
        $void._throws($Exception);
        Assertions.assertRemoved(Optional.empty());
        Assertions.assertDefault(Optional.of(JExpr.lit(1)));
        Assertions.assertNoDefault(Optional.empty());
        Assertions.assertInterface(List.class);
        Assertions.assertPrimitive($model.INT);
        Assertions.assertNoPrimitive($List);
        Assertions.assertReference($List);
        Assertions.assertNoReference($model.INT);
        Assertions.assertCollectionType($List);
        Assertions.assertCollectionMethod($list);
        Assertions.assertNoCollectionMethod($optional);
        Assertions.assertNoOptionalMethod($list);
        Assertions.assertVoidMethod($void);
        Assertions.assertDeclaredException($void, $Exception);
        assertFailure(() -> Assertions.assertRemoved(Optional.of($list)), "The method is expected to have been removed, but found: java.util.List<java.lang.String> list(...)");
        assertFailure(() -> Assertions.assertDefault(Optional.empty()), "A default value is expected, but found: none");
        assertFailure(() -> Assertions.assertNoDefault(Optional.of(JExpr.lit(1))), "No default value is expected, but found: 1");
        assertFailure(() -> Assertions.assertInterface(String.class), "The class is expected to be an interface, but found: java.lang.String");
        assertFailure(() -> Assertions.assertPrimitive($List), "The type is expected to be primitive, but found: java.util.List<java.lang.String>");
        assertFailure(() -> Assertions.assertNoPrimitive($model.INT), "The type is expected not to be primitive, but found: int");
        assertFailure(() -> Assertions.assertNoReference($List), "The type is expected not to be a reference type, but found: java.util.List<java.lang.String>");
        assertFailure(() -> Assertions.assertReference($model.INT), "The type is expected to be a reference type, but found: int");
        assertFailure(() -> Assertions.assertCollectionType($Class), "The type is expected to be a collection type, but found: demo.Demo");
        assertFailure(() -> Assertions.assertCollectionMethod($optional), "The method is expected to return a collection, but found: java.util.Optional<java.lang.String> optional(...)");
        assertFailure(() -> Assertions.assertNoCollectionMethod($list), "The method is expected not to return a collection, but found: java.util.List<java.lang.String> list(...)");
        assertFailure(() -> Assertions.assertNoOptionalMethod($optional), "The method is expected not to return an optional value, but found: java.util.Optional<java.lang.String> optional(...)");
        assertFailure(() -> Assertions.assertVoidMethod($list), "The method is expected to return nothing, but found: java.util.List<java.lang.String> list(...)");
        assertFailure(() -> Assertions.assertDeclaredException($constructor, $Exception), "The method is expected to declare the exception, but found: Demo(...), java.lang.IllegalArgumentException");
    }

    @Test
    public void testDeactivatedOption()
    throws Exception {
        final var option = new CommandLineArgument("demo", "Some option.");
        Assertions.assertDeactivated(option);
        option.parseArgument(null, new String[] { option.getArgument() }, 0);
        assertFailure(() -> Assertions.assertDeactivated(option), "The option is expected to be deactivated, but found: " + option.getArgument());
    }

    @Test
    public void testOptionalField() {
        final var result = XjcRunner.forSchemas("/xsd/fields.xsd").run();
        for (final var field : classOutline(result.outline(), "catalogue.fields.Fields").getDeclaredFields()) {
            final var name = field.getPropertyInfo().getName(false);
            if ("optionalString".equals(name)) {
                Assertions.assertOptional(field);
            } else if ("requiredString".equals(name)) {
                assertFailure(() -> Assertions.assertOptional(field), "The field is expected to be optional, but found: catalogue.fields.Fields#requiredString");
            }
        }
    }

}
