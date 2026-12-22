package de.informaticum.xjc.util;

import static de.informaticum.xjc.testing.XjcRunner.classOutline;
import static de.informaticum.xjc.util.ChoiceAnalysis.choiceOf;
import static de.informaticum.xjc.util.ChoiceAnalysis.choicesOf;
import static de.informaticum.xjc.util.ChoiceAnalysis.hasDistinctFields;
import static de.informaticum.xjc.util.ChoiceAnalysis.obstaclesOf;
import static de.informaticum.xjc.util.ChoiceAnalysis.superAndDeclaredChoicesOf;
import static de.informaticum.xjc.util.Lenience.LENIENT_BREAKPOINT_MESSAGE;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.util.List;
import org.junit.BeforeClass;
import org.junit.Test;
import com.sun.tools.xjc.outline.ClassOutline;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

public class ChoiceAnalysisTest {

    private static XjcResult result;

    @BeforeClass
    public static void runXjc() {
        result = XjcRunner.forSchema("/xsd/choices.xsd").run();
        assertThat(result.isSuccessful()).isTrue();
    }

    private static ClassOutline clazz(final String name) {
        return classOutline(result.outline(), "catalogue.choices." + name);
    }

    /**
     * @return each choice as {@code "<name>: <fields>"}, followed by {@code "?"} if none of the alternatives is allowed, too
     */
    private static List<String> render(final List<Choice> choices) {
        return choices.stream().map(c -> c.name().orElse("-") + ": " + c.fieldNames() + (c.isOptional() ? "?" : "")).collect(toList());
    }

    private static List<String> choices(final String className) {
        return render(choicesOf(clazz(className)));
    }

    @Test
    public void alternativesAreFoundWithinTheSchemaModel() {
        assertThat(choices("Payment")).containsExactly("-: [iban, cardNumber, voucher]");
        assertThat(choices("Nested")).containsExactly("-: [a, b, c, d]");
        assertThat(choices("FieldTypes")).containsExactly("-: [values, document, nillable, untyped, any]");
        assertThat(choices("AbstractIdentifier")).containsExactly("-: [number, text]");
    }

    @Test
    public void noneOfTheAlternativesIsAllowedIfAnythingIsOptional() {
        assertThat(choices("Contact")).containsExactly("-: [email, phone]?");
        assertThat(choices("OptionalAlternative")).containsExactly("-: [first, second]?");
        assertThat(choices("OptionalSequence")).containsExactly("-: [first, second]?");
    }

    @Test
    public void severalChoicesAreNamedByTheirPropertiesOrTheirGroup() {
        assertThat(choices("Several")).containsExactly("EmailOrPost: [email, post]", "SpringOrSummerOrAutumn: [spring, summer, autumn, winter]?", "Delivery: [parcel, pickup]");
        assertThat(choices("Renamed")).containsExactly("IbanOrVoucher: [iban, voucher]", "RefundIbanOrRefundVoucher: [refundIban, refundVoucher]");
    }

    @Test
    public void inheritedChoicesCauseANameWithinTheSubClass() {
        assertThat(choices("PaymentWithReceipt")).containsExactly("EmailOrPost: [email, post]?");
        assertThat(render(superAndDeclaredChoicesOf(clazz("PaymentWithReceipt")))).containsExactly("-: [iban, cardNumber, voucher]", "EmailOrPost: [email, post]?");
        assertThat(choices("PaymentWithNote")).isEmpty();
        assertThat(render(superAndDeclaredChoicesOf(clazz("PaymentWithNote")))).containsExactly("-: [iban, cardNumber, voucher]");
    }

    @Test
    public void namesInUseCauseAName() {
        assertThat(choices("Choice")).containsExactly("YesOrNo: [yes, no]");
        assertThat(choices("Survey")).containsExactly("ChoiceOrComment: [choice, comment]");
        assertThat(choices("Survey.Choice")).containsExactly("RedOrGreen: [red, green]");
        assertThat(choices("Poll")).containsExactly("-: [selection, comment]");
    }

    @Test
    public void alternativesOfSeveralFieldsAreReported() {
        assertThat(obstaclesOf(clazz("SequenceAlternative"))).containsExactly("an alternative next to [complete] consists of several fields");
        // the choice within that alternative is relevant only if that alternative is chosen
        assertThat(choices("SequenceAlternative")).containsExactly("-: [left, right]?");
        assertThat(obstaclesOf(clazz("Payment"))).isEmpty();
        assertThat(obstaclesOf(clazz("PaymentWithNote"))).isEmpty();
    }

    /**
     * Guards the assumption of {@link ChoiceAnalysis#hasDistinctFields(String, List)}: If the very same element occurs in several choices of a class (including its
     * super-classes), XJC maps the whole content onto one single field.
     */
    @Test
    public void xjcMapsRepeatedAlternativesOntoOneSingleField() {
        final var repeated = XjcRunner.forSchema("/xsd/repeatedchoices.xsd").run();
        assertThat(repeated.source("catalogue/repeatedchoices/Repeated.java")).contains("protected List<JAXBElement<? extends Serializable>> content;").doesNotContain("iban;", "amount;");
        assertThat(repeated.source("catalogue/repeatedchoices/PaymentWithRefund.java")).contains("protected List<JAXBElement<String>> rest;").doesNotContain("iban;");
        assertThat(choicesOf(classOutline(repeated.outline(), "catalogue.repeatedchoices.Repeated"))).isEmpty();
        assertThat(choicesOf(classOutline(repeated.outline(), "catalogue.repeatedchoices.PaymentWithRefund"))).isEmpty();
        assertThat(choicesOf(classOutline(repeated.outline(), "catalogue.repeatedchoices.Payment"))).hasSize(1);
        // a repeated choice
        assertThat(result.source("catalogue/choices/Unbounded.java")).contains("protected List<JAXBElement<String>> ibanOrVoucher;");
        assertThat(choices("Unbounded")).isEmpty();
    }

    @Test
    public void repeatedFieldNamesAreALenientBreakpoint() {
        assertThat(hasDistinctFields("Any", List.of("iban", "voucher"))).isTrue();
        assertThatThrownBy(() -> hasDistinctFields("Any", List.of("iban", "voucher", "iban"))).isInstanceOf(AssertionError.class).hasMessage(LENIENT_BREAKPOINT_MESSAGE);
    }

    @Test
    public void choiceOfASingleField() {
        final var payment = clazz("PaymentWithReceipt");
        final var fields = OutlineAnalysis.superAndGeneratedPropertiesOf(payment);
        assertThat(fields.keySet().stream().map(f -> choiceOf(payment, f).map(Choice::fieldNames).orElse("-")).collect(toList()))
            .containsExactly("-", "[iban, cardNumber, voucher]", "[iban, cardNumber, voucher]", "[iban, cardNumber, voucher]", "[email, post]", "[email, post]");
        assertThat(choicesOf(null)).isEmpty();
    }

}
