package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.testing.GeneratedCode.call;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.StringReader;
import java.util.List;
import javax.xml.transform.stream.StreamSource;
import org.junit.Test;
import de.informaticum.xjc.testing.GeneratedCode;
import javax.xml.bind.JAXBContext;

/**
 * Proof of the fix of a known flaw: With {@code -general-initialise-collections} and {@code -general-unmodifiable-collections}, the default constructor once initialised each
 * collection field with an unmodifiable empty collection ({@code java.util.Collections.emptyList()}). JAXB's unmarshalling, however, fills the existing collection of the field
 * (directly, via reflection). Thus, any document with collection elements could not be unmarshalled at all. Now, the default constructor initialises each collection field with
 * a modifiable empty collection, and only the getters hand out unmodifiable views.
 */
public class UnmarshallingWithUnmodifiableCollectionsTest {

    private static final String COLLECTIONS = "catalogue.collections.Collections";

    private static final String DOCUMENT = "<collections xmlns='urn:informaticum:xjc:test:collections'><optionalStrings>a</optionalStrings></collections>";

    @Test
    @SuppressWarnings("unchecked")
    public void testUnmarshallingFillsInitialCollection()
    throws Exception {
        final var type = GeneratedCode.of("construction-all").type(COLLECTIONS);
        final var unmarshaller = JAXBContext.newInstance(type).createUnmarshaller();
        final var collections = unmarshaller.unmarshal(new StreamSource(new StringReader(DOCUMENT)), type).getValue();
        assertThat((List<String>) call(collections, "getOptionalStrings")).containsExactly("a");
    }

}
