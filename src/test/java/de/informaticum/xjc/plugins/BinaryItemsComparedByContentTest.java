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
 * Proof of the fix of a known flaw: {@code -boilerplate-equals}, {@code -boilerplate-hashCode}, and {@code -boilerplate-toString} compare and represent binary data by its content,
 * not only if the field itself is of type {@code byte[]}, but also if the binary data is an item of a list (e.g., a repeated {@code xs:base64Binary} element) or the value of a
 * {@code JAXBElement} (e.g., an optional nillable element). Before, the arrays' own methods were used, i.e., the ones of {@link Object}: Two instances unmarshalled from the very
 * same document were not equal and had different hash codes, and {@code toString()} did not show the bytes.
 */
public class BinaryItemsComparedByContentTest {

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
    public void testBinaryItemsAreComparedByContent()
    throws Exception {
        assertThat(unmarshal(ATTACHMENTS)).isEqualTo(unmarshal(ATTACHMENTS)).hasSameHashCodeAs(unmarshal(ATTACHMENTS));
        assertThat(unmarshal(ATTACHMENTS)).isNotEqualTo(unmarshal(ATTACHMENTS.replace("BgcI", "BgcJ"))).isNotEqualTo(unmarshal("<attachment>BgcI</attachment>"));
        assertThat(unmarshal(ATTACHMENTS).toString()).contains("Attachment: [[6, 7, 8], [9]]");
    }

    @Test
    public void testBinaryValueOfElementIsComparedByContent()
    throws Exception {
        assertThat(unmarshal(NILLABLE)).isEqualTo(unmarshal(NILLABLE)).hasSameHashCodeAs(unmarshal(NILLABLE));
        assertThat(unmarshal(NILLABLE)).isNotEqualTo(unmarshal(NILLABLE.replace("BAU=", "BAY=")));
        assertThat(unmarshal(NILLABLE).toString()).contains("NillableDocument: nillableDocument=[4, 5]");
    }

    @Test
    public void testBinaryItemsOfRepeatedChoiceAreComparedByContent()
    throws Exception {
        final var mixed = "<checksum>AQ==</checksum><number>1</number>";
        final var type = classes.loadClass("catalogue.binaries.BinaryChoice");
        final var unmarshaller = JAXBContext.newInstance(type).createUnmarshaller();
        final var document = "<b xmlns='urn:informaticum:xjc:test:binaries'>" + mixed + "</b>";
        final var one = unmarshaller.unmarshal(new StreamSource(new StringReader(document)), type).getValue();
        final var two = unmarshaller.unmarshal(new StreamSource(new StringReader(document)), type).getValue();
        assertThat(one).isEqualTo(two).hasSameHashCodeAs(two);
        assertThat(one.toString()).contains("ChecksumOrNumber: [[1], 1]");
    }

}
