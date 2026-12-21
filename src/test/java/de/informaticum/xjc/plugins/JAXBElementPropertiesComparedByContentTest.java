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
 * Proof of the fix of a known flaw: {@code -boilerplate-equals}, {@code -boilerplate-hashCode}, and {@code -boilerplate-toString} handled a property of type {@link JAXBElement}
 * like any other single value, i.e., via {@link java.util.Objects#equals(Object, Object)}, {@link java.util.Objects#hashCode(Object)}, and its string representation. But
 * {@link JAXBElement} overrides none of {@link Object#equals(Object)}, {@link Object#hashCode()}, and {@link Object#toString()}. Thus, two instances unmarshalled from the very
 * same document were not equal and had different hash codes as soon as such a property was set, and {@code toString()} showed {@code javax.xml.bind.JAXBElement@…} instead of
 * the value. Now, such properties are compared by their content, i.e., by the element name, the declared type, the nil state, and the value (but not by the scope).
 */
public class JAXBElementPropertiesComparedByContentTest {

    private static final String CUSTOMER = "catalogue.elements.Customer";

    private static final QName NICKNAME = new QName("urn:informaticum:xjc:test:elements", "nickname");

    private static final String WITHOUT_NICKNAME = "<customer xmlns='urn:informaticum:xjc:test:elements'><name>Jane</name>"
                                                   + "<homeAddress><street>Main Street</street><city>Springfield</city></homeAddress>";

    private static final String WITH_NICKNAME = WITHOUT_NICKNAME + "<nickname>JD</nickname></customer>";

    private static final String WITH_OTHER_NICKNAME = WITHOUT_NICKNAME + "<nickname>Janie</nickname></customer>";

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
        // guard: the fix is necessary as long as JAXBElement does not override these methods
        assertThat(JAXBElement.class.getMethod("equals", Object.class).getDeclaringClass()).isEqualTo(Object.class);
        assertThat(JAXBElement.class.getMethod("hashCode").getDeclaringClass()).isEqualTo(Object.class);
        assertThat(JAXBElement.class.getMethod("toString").getDeclaringClass()).isEqualTo(Object.class);
        assertThat(new JAXBElement<>(NICKNAME, String.class, "JD")).isNotEqualTo(new JAXBElement<>(NICKNAME, String.class, "JD"));
    }

    @Test
    public void testEqualDocumentsWithValueAreEqual()
    throws Exception {
        final var first = unmarshal(WITH_NICKNAME);
        final var second = unmarshal(WITH_NICKNAME);
        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    @Test
    public void testEqualDocumentsWithNilAreEqual()
    throws Exception {
        final var first = unmarshal(WITH_NIL_NICKNAME);
        final var second = unmarshal(WITH_NIL_NICKNAME);
        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    @Test
    public void testDifferentDocumentsAreNotEqual()
    throws Exception {
        assertThat(unmarshal(WITH_NICKNAME)).isNotEqualTo(unmarshal(WITH_OTHER_NICKNAME));
        assertThat(unmarshal(WITH_NICKNAME)).isNotEqualTo(unmarshal(WITH_NIL_NICKNAME));
        assertThat(unmarshal(WITH_NIL_NICKNAME)).isNotEqualTo(unmarshal(WITHOUT_NICKNAME + "</customer>"));
    }

    @Test
    public void testScopeIsNotConsidered()
    throws Exception {
        final var unmarshalled = unmarshal(WITH_NICKNAME);
        final var handmade = unmarshal(WITHOUT_NICKNAME + "</customer>");
        // the unmarshalled element has the scope of the declaring class, the handmade one has the global scope; both marshal identically
        handmade.getClass().getMethod("setNickname", JAXBElement.class).invoke(handmade, new JAXBElement<>(NICKNAME, String.class, "JD"));
        assertThat(unmarshalled).isEqualTo(handmade);
        assertThat(unmarshalled.hashCode()).isEqualTo(handmade.hashCode());
    }

    @Test
    public void testToStringShowsValue()
    throws Exception {
        assertThat(unmarshal(WITH_NICKNAME).toString()).contains("Nickname: nickname=JD").doesNotContain("JAXBElement@");
        assertThat(unmarshal(WITH_NIL_NICKNAME).toString()).contains("Nickname: nickname=nil");
        assertThat(unmarshal(WITHOUT_NICKNAME + "</customer>").toString()).contains("Nickname: null");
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
