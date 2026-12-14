package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import java.io.StringReader;
import javax.xml.transform.stream.StreamSource;
import org.junit.Test;
import de.informaticum.xjc.testing.GeneratedCode;
import javax.xml.bind.JAXBContext;

/**
 * Proof of a known flaw: With {@code -general-initialise-collections} and {@code -general-unmodifiable-collections}, the default constructor initialises each collection field
 * with an unmodifiable empty collection ({@code java.util.Collections.emptyList()}). JAXB's unmarshalling, however, fills the existing collection of the field. Thus, any
 * document with collection elements cannot be unmarshalled at all.
 * <p>
 * This test is green as long as the flaw exists. When fixing it, it must be rewritten to prove that the document is unmarshalled.
 */
public class UnmarshallingIntoUnmodifiableInitialCollectionsTest {

    private static final String COLLECTIONS = "catalogue.collections.Collections";

    private static final String DOCUMENT = "<collections xmlns='urn:informaticum:xjc:test:collections'><optionalStrings>a</optionalStrings></collections>";

    @Test
    public void testUnmarshallingFails()
    throws Exception {
        final var type = GeneratedCode.of("construction-all").type(COLLECTIONS);
        final var unmarshaller = JAXBContext.newInstance(type).createUnmarshaller();
        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(() -> unmarshaller.unmarshal(new StreamSource(new StringReader(DOCUMENT)), type));
    }

}
