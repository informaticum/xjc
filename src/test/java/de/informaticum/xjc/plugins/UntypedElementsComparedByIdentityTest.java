package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.StringReader;
import java.util.List;
import javax.xml.transform.stream.StreamSource;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.CompiledClasses;
import javax.xml.bind.JAXBContext;

/**
 * Proof of a known flaw: JAXB unmarshals an element without a type ({@code xs:anyType}, also {@code xs:anySimpleType}) as DOM element. {@code -boilerplate-equals} and
 * {@code -boilerplate-hashCode} process such a value by its own methods, i.e., the ones of {@link Object}, unless the class also has a wildcard. Thus, two instances unmarshalled
 * from the very same document are not equal, regardless of whether the element is a single value, an optional nillable element, an item of a list, or part of mixed content.
 * <p>
 * This test is green as long as the flaw exists. When fixing it, it must be rewritten to prove that equal documents result in equal instances with equal hash codes.
 */
public class UntypedElementsComparedByIdentityTest {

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
    public void testUntypedElementsAreComparedByIdentity()
    throws Exception {
        for (final var type : List.of("Single", "Simple", "Nillable", "Repeated", "RepeatedChoice", "Mixed")) {
            final var content = type.equals("Simple") ? "<value>red</value>" : VALUE;
            assertThat(unmarshal(type, content)).as(type).isNotEqualTo(unmarshal(type, content));
        }
    }

}
