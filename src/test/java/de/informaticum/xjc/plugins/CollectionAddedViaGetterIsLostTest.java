package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.testing.GeneratedCode.call;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import de.informaticum.xjc.testing.GeneratedCode;

/**
 * Proof of a known flaw: The common way to fill a collection of a JAXB-generated class is to add the elements to the collection handed out by the getter (since XJC does not
 * generate collection setters). With {@code -general-initialise-collections}, the getters refactored by the properties plug-in hand out an empty collection if the field is
 * {@code null}. But that collection is not stored within the field. Unless the field has been initialised by some constructor of the construction plug-in, each call of the getter
 * hands out another new collection, and all elements added to it are lost silently.
 * <p>
 * This test is green as long as the flaw exists. When fixing it, it must be rewritten to prove that the elements added via the getter are kept.
 */
public class CollectionAddedViaGetterIsLostTest {

    private static final String SINGLE_COLLECTION = "catalogue.collections.SingleCollection";

    @Test
    @SuppressWarnings("unchecked")
    public void testElementAddedViaAdoptedGetterIsLost() {
        final var code = GeneratedCode.of("properties-adopt-getters-general-initialise-collections");
        final var instance = code.create(SINGLE_COLLECTION);
        final var values = (List<String>) call(instance, "getValues");
        values.add("a");
        assertThat(values).containsExactly("a");
        assertThat((List<String>) call(instance, "getValues")).isEmpty();
        assertThat((List<String>) call(instance, "getValues")).isNotSameAs(values);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testElementAddedViaOptionalGetterIsLost() {
        final var code = GeneratedCode.of("properties-optional-getters-general-initialise-collections");
        final var instance = code.create(SINGLE_COLLECTION);
        // no Optional, since the collection is defaulted
        final var values = (List<String>) call(instance, "getValues");
        values.add("a");
        assertThat((List<String>) call(instance, "getValues")).isEmpty();
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testElementAddedViaXjcGetterIsKept() {
        final var code = GeneratedCode.of("properties-general-initialise-collections");
        final var instance = code.create(SINGLE_COLLECTION);
        final var values = (List<String>) call(instance, "getValues");
        values.add("a");
        assertThat((List<String>) call(instance, "getValues")).isSameAs(values).containsExactly("a");
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testRefactoredGettersWithoutOptionHandOutNoCollection() {
        // without the option, the refactored getter hands out null -- there is no silent loss
        final var code = GeneratedCode.of("properties-adopt-getters");
        final var instance = code.create(SINGLE_COLLECTION);
        assertThat((List<String>) call(instance, "getValues")).isNull();
        final var optional = GeneratedCode.of("properties-optional-getters");
        assertThat((Optional<List<String>>) call(optional.create(SINGLE_COLLECTION), "getValues")).isEmpty();
    }

}
