package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.testing.GeneratedCode.call;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import javax.xml.transform.stream.StreamSource;
import org.junit.Test;
import de.informaticum.xjc.testing.GeneratedCode;
import javax.xml.bind.JAXBContext;

/**
 * With {@code -general-initialise-collections}, {@code -general-unmodifiable-collections}, and {@code -general-defensive-copies}, each collection field holds a modifiable
 * collection owned by the instance alone -- regardless of how the instance has been created. (The unmodifiability is a matter of the getters, which hand out unmodifiable views.)
 */
public class ModifiableCollectionFieldsTest {

    private static final String COLLECTIONS = "catalogue.collections.Collections";

    private static final String DOCUMENT = "<collections xmlns='urn:informaticum:xjc:test:collections'><optionalStrings>a</optionalStrings></collections>";

    private final GeneratedCode code = GeneratedCode.of("construction-all");

    @Test
    public void testDefaultConstructor() {
        assertOwnModifiableField(this.code.create(COLLECTIONS), null);
    }

    @Test
    public void testBasicConstructor() {
        assertOwnModifiableField(this.code.create(COLLECTIONS, List.of("r"), List.of(1, 2)), null);
    }

    @Test
    public void testValuesConstructor() {
        final var strings = new ArrayList<>(List.of("a"));
        assertOwnModifiableField(this.code.create(COLLECTIONS, strings, List.of("r"), List.of(1, 2), List.of(), List.of()), strings);
    }

    @Test
    public void testValuesConstructorWithNull() {
        assertOwnModifiableField(this.code.create(COLLECTIONS, null, List.of("r"), List.of(1, 2), List.of(), List.of()), null);
    }

    @Test
    public void testCopyConstructor() {
        final var blueprint = this.code.create(COLLECTIONS, List.of("a"), List.of("r"), List.of(1, 2), List.of(), List.of());
        final var copy = this.code.create(COLLECTIONS, blueprint);
        assertOwnModifiableField(copy, field(blueprint));
    }

    @Test
    public void testClone() {
        final var original = this.code.create(COLLECTIONS, List.of("a"), List.of("r"), List.of(1, 2), List.of(), List.of());
        assertOwnModifiableField(call(original, "clone"), field(original));
    }

    @Test
    public void testBuilder() {
        final var builder = call(this.code.type(COLLECTIONS), "builder");
        call(builder, "addOptionalStrings", "a");
        assertOwnModifiableField(call(builder, "build"), field(builder));
    }

    @Test
    public void testUnmarshalling()
    throws Exception {
        final var type = this.code.type(COLLECTIONS);
        final var unmarshaller = JAXBContext.newInstance(type).createUnmarshaller();
        assertOwnModifiableField(unmarshaller.unmarshal(new StreamSource(new StringReader(DOCUMENT)), type).getValue(), null);
    }

    private static void assertOwnModifiableField(final Object instance, final Object foreign) {
        final var stored = field(instance);
        assertThat(stored).isInstanceOf(ArrayList.class).isNotSameAs(foreign);
        stored.add("x");
        assertThat(stored).endsWith("x");
    }

    @SuppressWarnings("unchecked")
    private static List<String> field(final Object instance) {
        try {
            final var field = instance.getClass().getDeclaredField("optionalStrings");
            field.setAccessible(true);
            return (List<String>) field.get(instance);
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

}
