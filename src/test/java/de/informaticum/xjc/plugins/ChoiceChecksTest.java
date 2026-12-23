package de.informaticum.xjc.plugins;

import static java.util.Arrays.asList;
import static java.util.Arrays.stream;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.util.List;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.CompiledClasses;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of the intended behaviour of {@code -construction-choice-checks}: The all-values constructor (and so {@code build()} of the builder) and the copy constructor reject a
 * number of alternatives of an {@code xs:choice} that contradicts the schema. The default constructor and the basic constructor do not take any alternative and so do not check
 * them (JAXB needs the default constructor to unmarshal). The builder is strict, i.e., several alternatives within one call chain are rejected; in comparison, the "wither"
 * factory methods replace the chosen alternative, since each of them immediately builds a new instance.
 */
public class ChoiceChecksTest {

    private static final String[] ALL = { "-informaticum-xjc-construction", "-construction-choice-checks", "-construction-basic-constructor", "-construction-copy-constructor",
                                          "-construction-builder", "-construction-instance-withers",
                                          "-construction-additional-instance-withers", "-construction-binary-instance-withers" };

    private static XjcResult result;

    private static CompiledClasses compiled;

    @BeforeClass
    public static void runXjc() {
        result = XjcRunner.forSchema("/xsd/choices.xsd").args(ALL).run();
        assertThat(result.isSuccessful()).isTrue();
        compiled = result.compile();
    }

    @AfterClass
    public static void close()
    throws IOException {
        compiled.close();
    }

    private static Object builder(final String className)
    throws Exception {
        return compiled.loadClass("catalogue.choices." + className).getMethod("builder").invoke(null);
    }

    /**
     * Calls the only method of the given name that accepts the given arguments.
     */
    private static Object call(final Object target, final String methodName, final Object... arguments)
    throws Exception {
        final var method = stream(target.getClass().getMethods())
                                .filter(m -> m.getName().equals(methodName) && !m.isBridge() && m.getParameterCount() == arguments.length)
                                .filter(m -> arguments.length == 0 || arguments[0] == null || m.getParameterTypes()[0].isInstance(arguments[0])).findFirst().orElseThrow();
        try {
            return method.invoke(target, arguments);
        } catch (final InvocationTargetException e) {
            throw (Exception) e.getCause();
        }
    }

    private static Object field(final Object instance, final String name)
    throws Exception {
        for (Class<?> type = instance.getClass(); type != null; type = type.getSuperclass()) {
            for (final var field : type.getDeclaredFields()) {
                if (field.getName().equals(name)) {
                    field.setAccessible(true);
                    return field.get(instance);
                }
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Object paymentByIban(final String className)
    throws Exception {
        return call(call(call(builder(className), "withAmount", BigDecimal.TEN), "withIban", "DE02"), "build");
    }

    @Test
    public void builderIsStrict()
    throws Exception {
        assertThat(field(paymentByIban("Payment"), "iban")).isEqualTo("DE02");
        assertThatThrownBy(() -> call(call(call(call(builder("Payment"), "withAmount", BigDecimal.TEN), "withIban", "DE02"), "withCardNumber", "4111"), "build"))
            .isInstanceOf(IllegalArgumentException.class).hasMessage("Exactly one of [iban, cardNumber, voucher] must be set, but found 2: [iban, cardNumber]");
        assertThatThrownBy(() -> call(call(builder("Payment"), "withAmount", BigDecimal.TEN), "build"))
            .isInstanceOf(IllegalArgumentException.class).hasMessage("Exactly one of [iban, cardNumber, voucher] must be set, but found 0: []");
        // the builder itself allows to change the alternative
        final var changed = call(call(call(call(paymentByIban("Payment"), "toBuilder"), "withIban", (Object) null), "withCardNumber", "4111"), "build");
        assertThat(field(changed, "cardNumber")).isEqualTo("4111");
    }

    @Test
    public void optionalChoiceAllowsNoneOfTheAlternatives()
    throws Exception {
        assertThat(field(call(builder("Contact"), "build"), "email")).isNull();
        assertThatThrownBy(() -> call(call(call(builder("Contact"), "withEmail", "a@b"), "withPhone", "110"), "build"))
            .isInstanceOf(IllegalArgumentException.class).hasMessage("At most one of [email, phone] must be set, but found 2: [email, phone]");
    }

    @Test
    public void instanceWithersReplaceTheAlternative()
    throws Exception {
        for (final var className : asList("Payment", "PaymentWithNote", "PaymentWithReceipt")) {
            final var byIban = paymentByIban(className);
            final var byCard = call(byIban, "withCardNumber", "4111");
            assertThat(byCard).isExactlyInstanceOf(byIban.getClass());
            assertThat(asList(field(byCard, "iban"), field(byCard, "cardNumber"), field(byCard, "voucher"))).containsExactly(null, "4111", null);
            assertThat(field(byCard, "amount")).isEqualTo(BigDecimal.TEN);
            assertThat(field(byIban, "iban")).isEqualTo("DE02");
            // null does not choose an alternative, so nothing is replaced
            assertThat(field(call(byIban, "withCardNumber", (Object) null), "iban")).isEqualTo("DE02");
            assertThatThrownBy(() -> call(byIban, "withIban", (Object) null)).isInstanceOf(IllegalArgumentException.class);
            // fields next to the choice are not affected
            assertThat(field(call(byIban, "withAmount", BigDecimal.ONE), "iban")).isEqualTo("DE02");
        }
        // each choice is independent of the other ones
        final var receipt = call(call(paymentByIban("PaymentWithReceipt"), "withEmail", "a@b"), "withPost", "Berlin");
        assertThat(asList(field(receipt, "iban"), field(receipt, "email"), field(receipt, "post"))).containsExactly("DE02", null, "Berlin");
    }

    @Test
    public void additionalAndBinaryInstanceWithersReplaceTheAlternative()
    throws Exception {
        final var byDocument = call(call(builder("FieldTypes"), "withDocument", new byte[] { 1 }), "build");
        final var byValues = call(byDocument, "withAdditionalValues", "a");
        assertThat(field(byValues, "document")).isNull();
        assertThat((List<?>) field(byValues, "values")).hasSize(1);
        // an empty collection does not choose an alternative
        assertThat(field(call(byDocument, "withValues", List.of()), "document")).isEqualTo(new byte[] { 1 });
        final var bySource = call(byValues, "withDocumentFrom", ByteBuffer.wrap(new byte[] { 2 }));
        assertThat(field(bySource, "document")).isEqualTo(new byte[] { 2 });
        assertThat(field(bySource, "values")).isNull();
        // removing the last element leaves none of the alternatives
        assertThatThrownBy(() -> call(byValues, "withoutSpecificValues", "a")).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("found 0");
    }

    @Test
    public void copyConstructorRejectsAnInvalidBlueprint()
    throws Exception {
        final var type = compiled.loadClass("catalogue.choices.Payment");
        assertThat(field(type.getConstructor(type).newInstance(paymentByIban("Payment")), "iban")).isEqualTo("DE02");
        final var invalid = type.getConstructor().newInstance(); // the default constructor does not check anything
        call(invalid, "setAmount", BigDecimal.TEN);
        assertThatThrownBy(() -> type.getConstructor(type).newInstance(invalid)).hasRootCauseInstanceOf(IllegalArgumentException.class);
        // neither does the basic constructor, since it does not take any alternative
        assertThat(field(type.getConstructor(BigDecimal.class).newInstance(BigDecimal.TEN), "iban")).isNull();
    }

    @Test
    public void severalAndAbstractClasses()
    throws Exception {
        assertThat(result.source("catalogue/choices/Several.java")).contains("this.checkEmailOrPostChoice();", "this.checkSpringOrSummerOrAutumnChoice();", "this.checkDeliveryChoice();");
        assertThat(field(call(call(builder("Identifier"), "withNumber", 1), "build"), "number")).isEqualTo(1);
        assertThatThrownBy(() -> call(builder("Identifier"), "build")).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("[number, text]");
    }

    @Test
    public void theOptionActivatesTheValuesConstructorAndNothingElse() {
        final var checks = XjcRunner.forSchema("/xsd/choices.xsd").args("-informaticum-xjc-construction", "-construction-choice-checks").run();
        assertThat(checks.source("catalogue/choices/Contact.java")).contains("public Contact(final String email, final String phone, final String language)", "this.checkChoice();")
                                                                   .doesNotContain("class Builder");
        // without the option, everything remains as before
        final var plain = XjcRunner.forSchema("/xsd/choices.xsd").args("-informaticum-xjc-construction", "-construction-instance-withers").run();
        assertThat(plain.source("catalogue/choices/Payment.java")).contains("return this.toBuilder().withCardNumber(cardNumber).build();").doesNotContain("checkChoice", "withIban(null)");
    }

    @Test
    public void separateInterface()
    throws Exception {
        final var valueClass = XjcRunner.forSchema("/xsd/valueclass-choices.xsd").args(ALL).run();
        assertThat(valueClass.isSuccessful()).isTrue();
        assertThat(valueClass.source("catalogue/valueclasschoices/Payment.java")).contains("Payment withIban(String iban);").doesNotContain("checkChoice");
        try (final var classes = valueClass.compile()) {
            final var type = classes.loadClass("catalogue.valueclasschoices.impl.PaymentImpl");
            final var byIban = call(call(type.getMethod("builder").invoke(null), "withIban", "DE02"), "build");
            final var customer = classes.loadClass("catalogue.valueclasschoices.impl.CustomerImpl").getConstructor().newInstance();
            assertThat(field(call(byIban, "withCustomer", customer), "iban")).isNull();
        }
    }

}
