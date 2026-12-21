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
 * Proof of the fix of a known flaw: {@code -boilerplate-equals}, {@code -boilerplate-hashCode}, and {@code -boilerplate-toString} compared and represented the content of a
 * wildcard by the values' own methods. An element unknown to the {@code JAXBContext} within a lax wildcard (as well as each element of a skip wildcard) is unmarshalled as a DOM
 * {@link Element}, whose implementation overrides none of {@link Object#equals(Object)} and {@link Object#hashCode()}. Thus, two instances unmarshalled from the very same
 * document were not equal and had different hash codes as soon as the wildcard held such an element, and {@code toString()} did not show the element's content. Now, DOM
 * elements are compared in terms of XML namespaces, i.e., by namespace URI and local name (not by prefix), by their attributes (regardless of their order and of namespace
 * declarations), and by their children (text including whitespace).
 */
public class DomElementsComparedByContentTest {

    private static final String CONTACT_BEGIN = "<contact xmlns='urn:informaticum:xjc:test:references'%s><creditCard><number>42</number></creditCard><home>A</home>";

    private static final String CONTACT_END = "</contact>";

    private static final String EXTRA = "<x:extra xmlns:x='urn:informaticum:xjc:test:unknown' kind='gift' size='S'>bonus<x:wrap>red</x:wrap></x:extra>";

    private static final String ORDER = "<order xmlns='urn:informaticum:xjc:test:references'><id>4711</id>%s</order>";

    private static CompiledClasses classes;

    private static Class<?> contact;

    private static Class<?> order;

    @BeforeClass
    public static void generate()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/references.xsd")
                                    .args("-informaticum-xjc-boilerplate", "-boilerplate-equals", "-boilerplate-hashCode", "-boilerplate-toString")
                                    .run();
        assertThat(result.isSuccessful()).isTrue();
        classes = result.compile();
        contact = classes.loadClass("catalogue.references.Contact");
        order = classes.loadClass("catalogue.references.Order");
    }

    @AfterClass
    public static void dispose()
    throws Exception {
        classes.close();
    }

    private static Object unmarshal(final Class<?> type, final String document)
    throws Exception {
        final var unmarshaller = JAXBContext.newInstance(type).createUnmarshaller();
        return unmarshaller.unmarshal(new StreamSource(new StringReader(document)), type).getValue();
    }

    private static Object contact(final String rootDeclarations, final String extra)
    throws Exception {
        return unmarshal(contact, String.format(CONTACT_BEGIN, rootDeclarations) + extra + CONTACT_END);
    }

    private static Object order(final String extra)
    throws Exception {
        return unmarshal(order, String.format(ORDER, extra));
    }

    private static void assertEqual(final Object first, final Object second) {
        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    @Test
    public void testUnknownElementIsUnmarshalledAsDomElement()
    throws Exception {
        final var any = (List<?>) contact.getMethod("getAny").invoke(contact("", EXTRA));
        assertThat(any).singleElement().isInstanceOf(Element.class);
        assertThat(order.getMethod("getAny").invoke(order(EXTRA))).isInstanceOf(Element.class);
    }

    @Test
    public void testEqualDocumentsAreEqual()
    throws Exception {
        assertEqual(contact("", EXTRA), contact("", EXTRA));
        assertEqual(order(EXTRA), order(EXTRA));
    }

    @Test
    public void testPrefixesAreNotConsidered()
    throws Exception {
        assertEqual(contact("", EXTRA), contact("", EXTRA.replace("x:", "y:").replace("xmlns:x", "xmlns:y")));
        assertEqual(order(EXTRA), order(EXTRA.replace("x:", "y:").replace("xmlns:x", "xmlns:y")));
    }

    @Test
    public void testNamespaceDeclarationsAreNotConsidered()
    throws Exception {
        // JAXB copies all namespace declarations in scope onto the DOM element, also unused ones of the document element
        assertEqual(contact("", EXTRA), contact(" xmlns:z='urn:informaticum:xjc:test:unused'", EXTRA));
        assertEqual(contact("", EXTRA), contact(" xmlns:x='urn:informaticum:xjc:test:unknown'", EXTRA.replace(" xmlns:x='urn:informaticum:xjc:test:unknown'", "")));
    }

    @Test
    public void testAttributeOrderIsNotConsidered()
    throws Exception {
        assertEqual(order(EXTRA), order(EXTRA.replace("kind='gift' size='S'", "size='S' kind='gift'")));
    }

    @Test
    public void testDifferentContentIsNotEqual()
    throws Exception {
        assertThat(order(EXTRA)).isNotEqualTo(order(EXTRA.replace("kind='gift'", "kind='bonus'")));
        assertThat(order(EXTRA)).isNotEqualTo(order(EXTRA.replace(" size='S'", "")));
        assertThat(order(EXTRA)).isNotEqualTo(order(EXTRA.replace(">red<", ">blue<")));
        assertThat(order(EXTRA)).isNotEqualTo(order(EXTRA.replace("x:wrap", "x:ribbon")));
        assertThat(order(EXTRA)).isNotEqualTo(order(EXTRA.replace("urn:informaticum:xjc:test:unknown", "urn:informaticum:xjc:test:other")));
        assertThat(order(EXTRA)).isNotEqualTo(order(""));
    }

    @Test
    public void testWhitespaceIsContent()
    throws Exception {
        assertThat(order(EXTRA)).isNotEqualTo(order(EXTRA.replace("bonus", "bonus\n  ")));
    }

    @Test
    public void testToStringShowsContent()
    throws Exception {
        assertThat(order(EXTRA).toString()).contains("Any: extra=bonusred");
        assertThat(contact("", EXTRA).toString()).contains("Any: [extra=bonusred]");
    }

}
