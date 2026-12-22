package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.StringReader;
import javax.xml.transform.stream.StreamSource;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.CompiledClasses;
import javax.xml.bind.JAXBContext;

/**
 * Proof of a known flaw: {@code -boilerplate-equals}, {@code -boilerplate-hashCode}, and {@code -boilerplate-toString} compare and represent binary data by its content only
 * if the field itself is of type {@code byte[]}. If the binary data is an item of a list (e.g., a repeated {@code xs:base64Binary} element) or the value of a {@code
 * JAXBElement} (e.g., an optional nillable element), the own methods of the array resp. the {@code JAXBElement} are used, i.e., the ones of {@link Object}. Thus, two
 * instances unmarshalled from the very same document are not equal and have different hash codes, and {@code toString()} does not show the bytes.
 * <p>
 * This test is green as long as the flaw exists. When fixing it, it must be rewritten to prove that equal documents result in equal instances with equal hash codes, and that
 * {@code toString()} shows the bytes.
 */
public class BinaryItemsComparedByIdentityTest {

    private static final String DOCUMENT = "<b xmlns='urn:informaticum:xjc:test:binaries'><document>AQID</document>%s</b>";

    private static final String NILLABLE = "<nillableDocument>BAU=</nillableDocument>";

    private static final String ATTACHMENTS = "<attachment>BgcI</attachment><attachment>CQ==</attachment>";

    private static CompiledClasses classes;

    private static Class<?> binaries;

    @BeforeClass
    public static void generate()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/binaries.xsd")
                                    .args("-informaticum-xjc-boilerplate", "-boilerplate-equals", "-boilerplate-hashCode", "-boilerplate-toString")
                                    .run();
        assertThat(result.isSuccessful()).isTrue();
        classes = result.compile();
        binaries = classes.loadClass("catalogue.binaries.Binaries");
    }

    @AfterClass
    public static void dispose()
    throws Exception {
        classes.close();
    }

    private static Object unmarshal(final String content)
    throws Exception {
        final var unmarshaller = JAXBContext.newInstance(binaries).createUnmarshaller();
        return unmarshaller.unmarshal(new StreamSource(new StringReader(String.format(DOCUMENT, content))), binaries).getValue();
    }

    @Test
    public void testBinaryFieldIsComparedByContent()
    throws Exception {
        assertThat(unmarshal("")).isEqualTo(unmarshal("")).hasSameHashCodeAs(unmarshal(""));
        assertThat(unmarshal("").toString()).contains("Document: [1, 2, 3]");
    }

    @Test
    public void testBinaryItemsAreComparedByIdentity()
    throws Exception {
        assertThat(unmarshal(ATTACHMENTS)).isNotEqualTo(unmarshal(ATTACHMENTS));
        assertThat(unmarshal(ATTACHMENTS).toString()).contains("Attachment: [[B@");
    }

    @Test
    public void testBinaryValueOfElementIsComparedByIdentity()
    throws Exception {
        assertThat(unmarshal(NILLABLE)).isNotEqualTo(unmarshal(NILLABLE));
        assertThat(unmarshal(NILLABLE).toString()).contains("JAXBElement@");
    }

}
