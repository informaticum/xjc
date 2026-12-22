package de.informaticum.xjc.plugins;

import static java.util.Arrays.asList;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.xml.XMLConstants;
import javax.xml.namespace.QName;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.xml.sax.SAXException;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.CompiledClasses;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;

/**
 * Proof of the intended behaviour of {@code -properties-choice-enums}: For each {@code xs:choice} whose alternatives XJC maps onto one field each, the class gets an enum with
 * a constant for each alternative, and a method telling the chosen one: {@code Choice which()} if the schema requires exactly one alternative, and
 * {@code Optional<Choice> which()} if it also allows none of them. An invalid state (e.g., after unmarshalling an invalid document) causes an {@link IllegalStateException}.
 * If there are several choices (including the ones of the super-classes), their names follow the names of the alternatives.
 */
public class ChoiceEnumsTest {

    private static final String NAMESPACE = "urn:informaticum:xjc:test:choices";

    private static XjcResult result;

    private static CompiledClasses compiled;

    @BeforeClass
    public static void runXjc() {
        result = XjcRunner.forSchema("/xsd/choices.xsd").args("-informaticum-xjc-properties", "-properties-choice-enums").run();
        assertThat(result.isSuccessful()).isTrue();
        compiled = result.compile();
    }

    @AfterClass
    public static void close()
    throws IOException {
        compiled.close();
    }

    private static Object instance(final String className, final Object... namesAndValues)
    throws Exception {
        final var instance = compiled.loadClass("catalogue.choices." + className).getConstructor().newInstance();
        for (var i = 0; i < namesAndValues.length; i += 2) {
            field(instance.getClass(), (String) namesAndValues[i]).set(instance, namesAndValues[i + 1]);
        }
        return instance;
    }

    private static Field field(final Class<?> type, final String name)
    throws Exception {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (final var field : c.getDeclaredFields()) {
                if (field.getName().equals(name)) {
                    field.setAccessible(true);
                    return field;
                }
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static String call(final Object instance, final String methodName)
    throws Exception {
        try {
            return String.valueOf(instance.getClass().getMethod(methodName).invoke(instance));
        } catch (final InvocationTargetException e) {
            throw (Exception) e.getCause();
        }
    }

    @Test
    public void requiredChoice()
    throws Exception {
        assertThat(result.source("catalogue/choices/Payment.java")).contains("public enum Choice {", "IBAN,", "CARD_NUMBER,", "VOUCHER;",
                                                                            "public Payment.Choice which()\n        throws IllegalStateException\n    {");
        assertThat(call(instance("Payment", "iban", "DE02"), "which")).isEqualTo("IBAN");
        assertThat(call(instance("Payment", "voucher", ""), "which")).isEqualTo("VOUCHER");
        assertThatThrownBy(() -> call(instance("Payment"), "which"))
            .isInstanceOf(IllegalStateException.class).hasMessage("Exactly one of [iban, cardNumber, voucher] must be set, but found 0: []");
        assertThatThrownBy(() -> call(instance("Payment", "iban", "DE02", "cardNumber", "4111"), "which"))
            .isInstanceOf(IllegalStateException.class).hasMessage("Exactly one of [iban, cardNumber, voucher] must be set, but found 2: [IBAN, CARD_NUMBER]");
    }

    @Test
    public void optionalChoice()
    throws Exception {
        assertThat(result.source("catalogue/choices/Contact.java")).contains("public Optional<Contact.Choice> which()");
        assertThat(call(instance("Contact"), "which")).isEqualTo(Optional.empty().toString());
        assertThat(call(instance("Contact", "phone", "110"), "which")).isEqualTo("Optional[PHONE]");
        assertThatThrownBy(() -> call(instance("Contact", "phone", "110", "email", "a@b"), "which"))
            .isInstanceOf(IllegalStateException.class).hasMessage("At most one of [email, phone] must be set, but found 2: [EMAIL, PHONE]");
    }

    @Test
    public void severalAndInheritedChoices()
    throws Exception {
        final var several = instance("Several", "post", "Berlin", "autumn", 1, "pickup", true);
        assertThat(call(several, "whichEmailOrPost")).isEqualTo("POST");
        assertThat(call(several, "whichSpringOrSummerOrAutumn")).isEqualTo("Optional[AUTUMN]");
        assertThat(call(several, "whichDelivery")).isEqualTo("PICKUP");
        final var receipt = instance("PaymentWithReceipt", "iban", "DE02", "email", "a@b");
        assertThat(call(receipt, "which")).isEqualTo("IBAN");
        assertThat(call(receipt, "whichEmailOrPost")).isEqualTo("Optional[EMAIL]");
        assertThat(call(instance("PaymentWithNote", "voucher", "X"), "which")).isEqualTo("VOUCHER");
        assertThat(call(instance("Identifier", "number", 1), "which")).isEqualTo("NUMBER");
    }

    @Test
    public void otherFieldTypes()
    throws Exception {
        assertThat(call(instance("FieldTypes", "values", asList("a", "b")), "which")).isEqualTo("VALUES");
        // an empty collection does not result in any XML element
        assertThat(call(instance("FieldTypes", "values", new ArrayList<>(), "document", new byte[0]), "which")).isEqualTo("DOCUMENT");
        assertThat(call(instance("FieldTypes", "nillable", new JAXBElement<>(new QName(NAMESPACE, "nillable"), String.class, null)), "which")).isEqualTo("NILLABLE");
        assertThat(call(instance("FieldTypes", "untyped", "text"), "which")).isEqualTo("UNTYPED");
        assertThat(call(instance("FieldTypes", "any", "text"), "which")).isEqualTo("ANY");
    }

    @Test
    public void namesInUse()
    throws Exception {
        assertThat(call(instance("Choice", "yes", "x"), "whichYesOrNo")).isEqualTo("YES");
        assertThat(call(instance("Survey", "comment", "x"), "whichChoiceOrComment")).isEqualTo("COMMENT");
        assertThat(call(instance("Survey$Choice", "red", "x"), "whichRedOrGreen")).isEqualTo("RED");
        assertThat(call(instance("Poll", "selection", instance("Choice")), "which")).isEqualTo("SELECTION");
    }

    @Test
    public void choicesOfASingleFieldGetNoEnum() {
        for (final var className : asList("Unbounded", "PaymentWithNote")) {
            assertThat(result.source("catalogue/choices/" + className + ".java")).as(className).doesNotContain("enum ", " which");
        }
    }

    @Test
    public void unmarshalledInstancesTellTheirAlternative()
    throws Exception {
        final var type = compiled.loadClass("catalogue.choices.RecordState");
        final var unmarshaller = JAXBContext.newInstance(type).createUnmarshaller();
        final var valid = unmarshaller.unmarshal(new StreamSource(new StringReader("<s xmlns='" + NAMESPACE + "'><activated/></s>")), type).getValue();
        assertThat(call(valid, "which")).isEqualTo("ACTIVATED");
        final var invalid = unmarshaller.unmarshal(new StreamSource(new StringReader("<s xmlns='" + NAMESPACE + "'><activated/><unknown/></s>")), type).getValue();
        assertThatThrownBy(() -> call(invalid, "which")).isInstanceOf(IllegalStateException.class).hasMessageContaining("[UNKNOWN, ACTIVATED]");
    }

    /**
     * Guards the reason why the READMEs do not recommend to customise the property names if an element occurs in several choices: JAXB is not able to tell these elements apart
     * when unmarshalling; the values of both choices end up within the fields of the first one.
     */
    @Test
    public void jaxbDoesNotTellRepeatedElementsApart()
    throws Exception {
        final var type = compiled.loadClass("catalogue.choices.Renamed");
        final var renamed = JAXBContext.newInstance(type).createUnmarshaller()
                                       .unmarshal(new StreamSource(new StringReader("<r xmlns='" + NAMESPACE + "'><iban>A</iban><iban>B</iban></r>")), type).getValue();
        assertThat(field(type, "iban").get(renamed)).isEqualTo("B");
        assertThat(field(type, "refundIban").get(renamed)).isNull();
    }

    /**
     * Compares each combination of the alternatives with the schema validator, i.e., {@code which()} throws an exception if and only if the marshalled document is invalid.
     */
    @Test
    public void invalidStatesAreTheOnesTheSchemaRejects()
    throws Exception {
        assertThat(combinationsAccordingToTheSchema("Payment", List.of("which"), List.of("iban", "cardNumber", "voucher"), "amount", BigDecimal.TEN)).isEqualTo(3);
        assertThat(combinationsAccordingToTheSchema("Contact", List.of("which"), List.of("email", "phone"))).isEqualTo(3);
        assertThat(combinationsAccordingToTheSchema("OptionalAlternative", List.of("which"), List.of("first", "second"))).isEqualTo(3);
        assertThat(combinationsAccordingToTheSchema("Nested", List.of("which"), List.of("a", "b", "c", "d"))).isEqualTo(4);
        assertThat(combinationsAccordingToTheSchema("PaymentWithReceipt", List.of("which", "whichEmailOrPost"), List.of("iban", "cardNumber", "voucher", "email", "post"),
                                                    "amount", BigDecimal.TEN)).isEqualTo(9);
    }

    private static int combinationsAccordingToTheSchema(final String className, final List<String> whichMethods, final List<String> alternatives, final Object... others)
    throws Exception {
        final var type = compiled.loadClass("catalogue.choices." + className);
        final var marshaller = JAXBContext.newInstance(type).createMarshaller();
        final var schema = schemaWithRoot(className);
        var valid = 0;
        for (var bits = 0; bits < 1 << alternatives.size(); bits++) {
            final var instance = instance(className, others);
            final var chosen = new ArrayList<String>();
            for (var i = 0; i < alternatives.size(); i++) {
                if ((bits >> i & 1) == 1) {
                    chosen.add(alternatives.get(i));
                    field(type, alternatives.get(i)).set(instance, "x");
                }
            }
            final var xml = new StringWriter();
            marshaller.marshal(new JAXBElement<>(new QName(NAMESPACE, "root"), Object.class, instance), xml);
            var expected = true;
            try {
                schema.newValidator().validate(new StreamSource(new StringReader(xml.toString())));
                valid++;
            } catch (final SAXException e) {
                expected = false;
            }
            var actual = true;
            for (final var which : whichMethods) {
                try {
                    call(instance, which);
                } catch (final IllegalStateException e) {
                    actual = false;
                }
            }
            assertThat(actual).as("%s with %s", className, chosen).isEqualTo(expected);
        }
        return valid;
    }

    private static Schema schemaWithRoot(final String typeName)
    throws Exception {
        try (final var xsd = ChoiceEnumsTest.class.getResourceAsStream("/xsd/choices.xsd")) {
            final var text = new String(xsd.readAllBytes(), StandardCharsets.UTF_8).replace("</xs:schema>", "<xs:element name=\"root\" type=\"" + typeName + "\"/></xs:schema>");
            return SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI).newSchema(new StreamSource(new StringReader(text)));
        }
    }

    @Test
    public void separateInterfaceDeclaresTheEnum()
    throws Exception {
        final var valueClass = XjcRunner.forSchema("/xsd/valueclass-choices.xsd").args("-informaticum-xjc-properties", "-properties-choice-enums").run();
        assertThat(valueClass.isSuccessful()).isTrue();
        assertThat(valueClass.source("catalogue/valueclasschoices/Payment.java")).contains("public enum Choice {", "Payment.Choice which();");
        assertThat(valueClass.source("catalogue/valueclasschoices/impl/PaymentImpl.java")).contains("Choice which()").doesNotContain("enum Choice");
        try (final var classes = valueClass.compile()) {
            assertThat(classes.loadClass("catalogue.valueclasschoices.Payment").getMethod("which").getReturnType().getSimpleName()).isEqualTo("Choice");
        }
    }

    @Test
    public void withoutTheOptionNothingIsGenerated() {
        final var plain = XjcRunner.forSchema("/xsd/choices.xsd").args("-informaticum-xjc-properties", "-properties-final-getters").run();
        assertThat(plain.sources().values().stream().filter(s -> s.contains(" which") || s.contains("enum ")).collect(toList())).isEmpty();
    }

}
