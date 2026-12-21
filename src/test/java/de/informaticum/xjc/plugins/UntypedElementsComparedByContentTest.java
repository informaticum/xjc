package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.StringReader;
import java.lang.reflect.Method;
import java.util.List;
import javax.xml.transform.stream.StreamSource;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.CompiledClasses;
import javax.xml.bind.JAXBContext;

/**
 * Proof of the fix of a known flaw: JAXB unmarshals an element without a type ({@code xs:anyType}, also {@code xs:anySimpleType}) as DOM element. {@code -boilerplate-equals},
 * {@code -boilerplate-hashCode}, and {@code -boilerplate-toString} process such an element by its content, as they do for the DOM elements of wildcards, regardless of whether it
 * is a single value, an optional nillable element, an item of a list, or part of mixed content. Before, two instances unmarshalled from the very same document were not equal.
 */
public class UntypedElementsComparedByContentTest {

    private static final String VALUE = "<value kind='gift'>red</value>";

    private static CompiledClasses classes;

    @BeforeClass
    public static void generate()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/untyped.xsd")
                                    .args("-informaticum-xjc-boilerplate", "-boilerplate-equals", "-boilerplate-hashCode", "-boilerplate-toString")
                                    .run();
        assertThat(result.isSuccessful()).isTrue();
        classes = result.compile();
    }

    @AfterClass
    public static void dispose()
    throws Exception {
        classes.close();
    }

    private static Object unmarshal(final String type, final String content)
    throws Exception {
        final var clazz = classes.loadClass("catalogue.untyped." + type);
        final var document = "<d xmlns='urn:informaticum:xjc:test:untyped'>" + content + "</d>";
        // (the object factory provides the element declarations)
        final var unmarshaller = JAXBContext.newInstance("catalogue.untyped", clazz.getClassLoader()).createUnmarshaller();
        return unmarshaller.unmarshal(new StreamSource(new StringReader(document)), clazz).getValue();
    }

    @Test
    public void testUntypedElementsAreComparedByContent()
    throws Exception {
        for (final var type : List.of("Single", "Simple", "Nillable", "Repeated", "RepeatedChoice", "Mixed")) {
            final var content = type.equals("Simple") ? "<value>red</value>" : VALUE;
            final var instance = unmarshal(type, content);
            assertThat(instance).as(type).isEqualTo(unmarshal(type, content)).hasSameHashCodeAs(unmarshal(type, content));
            assertThat(instance).as(type).isNotEqualTo(unmarshal(type, content.replace("red", "blue")));
            assertThat(instance.toString()).as(type).contains("value=").contains("red");
        }
        assertThat(unmarshal("Single", VALUE)).isNotEqualTo(unmarshal("Single", VALUE.replace("gift", "bonus")));
        assertThat(unmarshal("Single", "<value/>")).isEqualTo(unmarshal("Single", "<value/>")).isNotEqualTo(unmarshal("Single", VALUE));
    }

    @Test
    public void testTypeNamedByTheDocument()
    throws Exception {
        final var binary = "<value xmlns:xsi='http://www.w3.org/2001/XMLSchema-instance' xmlns:xs='http://www.w3.org/2001/XMLSchema' xsi:type='xs:base64Binary'>AQID</value>";
        assertThat(unmarshal("Single", binary)).isEqualTo(unmarshal("Single", binary)).hasSameHashCodeAs(unmarshal("Single", binary));
        assertThat(unmarshal("Single", binary).toString()).contains("[1, 2, 3]");
    }

    @Test
    public void testReferencesAreNotAffected()
    throws Exception {
        final var reference = classes.loadClass("catalogue.untyped.Reference");
        assertThat(reference.getDeclaredField("target").getType()).isEqualTo(Object.class);
        assertThat(reference.getDeclaredMethods()).extracting(Method::getName).doesNotContain("contentEquals", "domEquals");
    }

}
