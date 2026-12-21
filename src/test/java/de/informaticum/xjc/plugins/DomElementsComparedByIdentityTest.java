package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.StringReader;
import java.util.List;
import javax.xml.transform.stream.StreamSource;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.w3c.dom.Element;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.CompiledClasses;
import javax.xml.bind.JAXBContext;

/**
 * Proof of a known flaw: {@code -boilerplate-equals}, {@code -boilerplate-hashCode}, and {@code -boilerplate-toString} compare and represent the content of a wildcard by the
 * values' own methods. An element unknown to the {@code JAXBContext} within a lax wildcard (as well as each element of a skip wildcard) is unmarshalled as a DOM
 * {@link Element}, whose implementation overrides none of {@link Object#equals(Object)} and {@link Object#hashCode()}. Thus, two instances unmarshalled from the very same document
 * are not equal and have different hash codes as soon as the wildcard holds such an element, and {@code toString()} does not show the element's content.
 * <p>
 * This test is green as long as the flaw exists. When fixing it, it must be rewritten to prove that equal documents result in equal instances with equal hash codes, and that
 * {@code toString()} shows the content.
 */
public class DomElementsComparedByIdentityTest {

    private static final String DOCUMENT = "<contact xmlns='urn:informaticum:xjc:test:references'>"
                                           + "<creditCard><number>42</number></creditCard><home>A</home>"
                                           + "<x:extra xmlns:x='urn:informaticum:xjc:test:unknown'>bonus</x:extra>"
                                           + "</contact>";

    private static CompiledClasses classes;

    private static Class<?> contact;

    @BeforeClass
    public static void generate()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/references.xsd")
                                    .args("-informaticum-xjc-boilerplate", "-boilerplate-equals", "-boilerplate-hashCode", "-boilerplate-toString")
                                    .run();
        assertThat(result.isSuccessful()).isTrue();
        classes = result.compile();
        contact = classes.loadClass("catalogue.references.Contact");
    }

    @AfterClass
    public static void dispose()
    throws Exception {
        classes.close();
    }

    private static Object unmarshal()
    throws Exception {
        final var unmarshaller = JAXBContext.newInstance(contact).createUnmarshaller();
        return unmarshaller.unmarshal(new StreamSource(new StringReader(DOCUMENT)), contact).getValue();
    }

    @Test
    public void testUnknownElementIsUnmarshalledAsDomElement()
    throws Exception {
        final var any = (List<?>) contact.getMethod("getAny").invoke(unmarshal());
        assertThat(any).singleElement().isInstanceOf(Element.class);
        final var first = (Element) any.get(0);
        final var second = (Element) ((List<?>) contact.getMethod("getAny").invoke(unmarshal())).get(0);
        assertThat(first.isEqualNode(second)).isTrue();
        assertThat(first).isNotEqualTo(second);
    }

    @Test
    public void testEqualDocumentsAreNotEqual()
    throws Exception {
        final var first = unmarshal();
        final var second = unmarshal();
        assertThat(first).isNotEqualTo(second);
        assertThat(first.hashCode()).isNotEqualTo(second.hashCode());
    }

    @Test
    public void testToStringHidesContent()
    throws Exception {
        assertThat(unmarshal().toString()).contains("Any: [").doesNotContain("bonus");
    }

}
