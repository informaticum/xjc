package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.StringReader;
import javax.xml.namespace.QName;
import javax.xml.transform.stream.StreamSource;
import org.junit.Test;
import de.informaticum.xjc.testing.GeneratedCode;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;

/**
 * Proof of a known flaw: {@code -boilerplate-equals}, {@code -boilerplate-hashCode}, and {@code -boilerplate-toString} handle a property of type {@link JAXBElement} like any
 * other single value, i.e., via {@link java.util.Objects#equals(Object, Object)}, {@link java.util.Objects#hashCode(Object)}, and its string representation. But
 * {@link JAXBElement} overrides none of {@link Object#equals(Object)}, {@link Object#hashCode()}, and {@link Object#toString()}. Thus, two instances unmarshalled from the very
 * same document are not equal and have different hash codes as soon as such a property is set, and {@code toString()} shows {@code javax.xml.bind.JAXBElement@…} instead of the
 * value. This concerns each optional nillable element, each element reference to a global element of a named type, and each substitution group.
 * <p>
 * This test is green as long as the flaw exists. When fixing it, it must be rewritten to prove that equal documents result in equal instances with equal hash codes, and that
 * {@code toString()} shows the value.
 */
public class JAXBElementPropertiesComparedByIdentityTest {

    private static final String CUSTOMER = "catalogue.elements.Customer";

    private static final String WITHOUT_NICKNAME = "<customer xmlns='urn:informaticum:xjc:test:elements'><name>Jane</name>"
                                                   + "<homeAddress><street>Main Street</street><city>Springfield</city></homeAddress>";

    private static final String WITH_NICKNAME = WITHOUT_NICKNAME + "<nickname>JD</nickname></customer>";

    private static final String WITH_NIL_NICKNAME = WITHOUT_NICKNAME + "<nickname xsi:nil='true' xmlns:xsi='http://www.w3.org/2001/XMLSchema-instance'/></customer>";

    private static Object unmarshal(final String document)
    throws Exception {
        final var type = GeneratedCode.of("boilerplate-all").type(CUSTOMER);
        final var unmarshaller = JAXBContext.newInstance(type).createUnmarshaller();
        return unmarshaller.unmarshal(new StreamSource(new StringReader(document)), type).getValue();
    }

    @Test
    public void testJAXBElementInheritsIdentityMethods()
    throws Exception {
        assertThat(JAXBElement.class.getMethod("equals", Object.class).getDeclaringClass()).isEqualTo(Object.class);
        assertThat(JAXBElement.class.getMethod("hashCode").getDeclaringClass()).isEqualTo(Object.class);
        assertThat(JAXBElement.class.getMethod("toString").getDeclaringClass()).isEqualTo(Object.class);
        final var name = new QName("urn:informaticum:xjc:test:elements", "nickname");
        assertThat(new JAXBElement<>(name, String.class, "JD")).isNotEqualTo(new JAXBElement<>(name, String.class, "JD"));
    }

    @Test
    public void testEqualDocumentsWithValueAreNotEqual()
    throws Exception {
        final var first = unmarshal(WITH_NICKNAME);
        final var second = unmarshal(WITH_NICKNAME);
        assertThat(first).isNotEqualTo(second);
        assertThat(first.hashCode()).isNotEqualTo(second.hashCode());
    }

    @Test
    public void testEqualDocumentsWithNilAreNotEqual()
    throws Exception {
        final var first = unmarshal(WITH_NIL_NICKNAME);
        final var second = unmarshal(WITH_NIL_NICKNAME);
        assertThat(first).isNotEqualTo(second);
        assertThat(first.hashCode()).isNotEqualTo(second.hashCode());
    }

    @Test
    public void testToStringHidesValue()
    throws Exception {
        assertThat(unmarshal(WITH_NICKNAME).toString()).contains("javax.xml.bind.JAXBElement@").doesNotContain("JD");
    }

    @Test
    public void testEqualDocumentsWithoutJAXBElementAreEqual()
    throws Exception {
        // counter-check: the same document without the JAXBElement property
        final var first = unmarshal(WITHOUT_NICKNAME + "</customer>");
        final var second = unmarshal(WITHOUT_NICKNAME + "</customer>");
        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

}
