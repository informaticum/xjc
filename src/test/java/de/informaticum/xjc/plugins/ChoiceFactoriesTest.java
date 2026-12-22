package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.namespace.QName;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.SchemaFactory;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.CompiledClasses;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;

/**
 * Proof of the intended behaviour of {@code -construction-choice-factories}: If the content of a class consists of one single {@code xs:choice} only (apart from optional
 * attributes), the class gets a static factory method for each alternative, e.g., {@code ofIban(String)}. An element without a type (i.e., {@code xs:anyType}) also gets a method
 * without a parameter, which sets an empty element.
 */
public class ChoiceFactoriesTest {

    private static final String NAMESPACE = "urn:informaticum:xjc:test:choices";

    private static XjcResult result;

    private static CompiledClasses compiled;

    @BeforeClass
    public static void runXjc() {
        result = XjcRunner.forSchema("/xsd/choices.xsd").args("-informaticum-xjc-construction", "-construction-choice-factories", "-construction-choice-checks").run();
        assertThat(result.isSuccessful()).isTrue();
        compiled = result.compile();
    }

    @AfterClass
    public static void close()
    throws IOException {
        compiled.close();
    }

    private static Object create(final String className, final String methodName, final Class<?> type, final Object value)
    throws Exception {
        try {
            return compiled.loadClass("catalogue.choices." + className).getMethod(methodName, type).invoke(null, value);
        } catch (final InvocationTargetException e) {
            throw (Exception) e.getCause();
        }
    }

    private static String source(final String className) {
        return result.source("catalogue/choices/" + className + ".java");
    }

    @Test
    public void eachAlternativeGetsAFactoryMethod()
    throws Exception {
        assertThat(source("Contact")).contains("public static Contact ofEmail(final String email)", "return new Contact(email, null, null);", "return new Contact(null, phone, null);");
        final var contact = create("Contact", "ofPhone", String.class, "110");
        assertThat(contact.getClass().getMethod("getPhone").invoke(contact)).isEqualTo("110");
        assertThat(contact.getClass().getMethod("getEmail").invoke(contact)).isNull();
        assertThatThrownBy(() -> create("Contact", "ofPhone", String.class, null)).isInstanceOf(IllegalArgumentException.class).hasMessage("Alternative 'phone' must not be null!");
        assertThatThrownBy(() -> create("FieldTypes", "ofValues", List.class, new ArrayList<>())).isInstanceOf(IllegalArgumentException.class)
                                                                                                .hasMessage("Alternative 'values' must not be null or empty!");
    }

    @Test
    public void inheritedChoice()
    throws Exception {
        assertThat(source("AbstractIdentifier")).doesNotContain(" static ");
        assertThat(create("Identifier", "ofNumber", Integer.class, 1)).isExactlyInstanceOf(compiled.loadClass("catalogue.choices.Identifier"));
    }

    @Test
    public void furtherContentPreventsFactoryMethods() {
        for (final var className : List.of("Payment", "PaymentWithNote", "PaymentWithReceipt", "Several", "OptionalSequence", "SequenceAlternative", "Unbounded")) {
            assertThat(source(className)).as(className).doesNotContain(" static ");
        }
    }

    @Test
    public void untypedAlternativeIsAnEmptyElement()
    throws Exception {
        assertThat(source("RecordState")).contains("public static RecordState ofActivated() {", "public static RecordState ofActivated(final Object activated)");
        // a wildcard is not an element without a type
        assertThat(source("FieldTypes")).contains("ofUntyped() {", "ofAny(final Object any)").doesNotContain("ofAny() {");
        final var type = compiled.loadClass("catalogue.choices.RecordState");
        final var activated = type.getMethod("ofActivated").invoke(null);
        final var marshaller = JAXBContext.newInstance(type).createMarshaller();
        marshaller.setProperty("jaxb.fragment", true);
        final var xml = new StringWriter();
        marshaller.marshal(new JAXBElement<>(new QName(NAMESPACE, "recordState"), Object.class, activated), xml);
        assertThat(xml.toString()).contains("<activated/>").doesNotContain("xsi:type=\"xs:");
        final var schema = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI).newSchema(ChoiceFactoriesTest.class.getResource("/xsd/choices.xsd"));
        schema.newValidator().validate(new StreamSource(new StringReader(xml.toString())));
    }

    @Test
    public void theOptionActivatesTheValuesConstructorAndRespectsTheGeneralOptions() {
        final var factories = XjcRunner.forSchema("/xsd/choices.xsd").args("-informaticum-xjc-construction", "-construction-choice-factories", "-general-pecs-parameters").run();
        assertThat(factories.isSuccessful()).isTrue();
        assertThat(factories.source("catalogue/choices/FieldTypes.java")).contains("public static FieldTypes ofValues(final List<? extends String> values)", "((byte[]) document.clone())");
        factories.compile();
        final var plain = XjcRunner.forSchema("/xsd/choices.xsd").args("-informaticum-xjc-construction", "-construction-values-constructor").run();
        assertThat(plain.source("catalogue/choices/Contact.java")).doesNotContain(" static ");
    }

}
