package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * {@code PropertyPlugin#generateCollectionSetters(ClassOutline)} skips a collection field whose setter already exists, but still generates the setters of all remaining
 * collection fields of that class.
 * <p>
 * The pre-existing setter is prepared by a test-only plug-in (see {@link de.informaticum.xjc.testing.PreparationPlugins.CollectionSetter}).
 */
public class ExistingCollectionSetterTest {

    private static final String COLLECTIONS = "catalogue/collections/Collections.java";

    @Test
    public void testExistingSetterSkipsOnlyItsOwnField() {
        final var result = XjcRunner.forSchema("/xsd/collections.xsd")
                                    .args("-test-prepare-collection-setter", "-informaticum-xjc-properties", "-properties-collection-setters").run();
        assertThat(result.isSuccessful()).isTrue();
        // "optionalStrings" is the first collection field and already has a setter (prepared), which is kept as it is ...
        assertThat(result.source(COLLECTIONS)).containsOnlyOnce("void setOptionalStrings(").contains("public void setOptionalStrings(List<String> value)");
        // ... and the remaining collection fields get a setter nevertheless
        assertThat(result.source(COLLECTIONS)).contains("setRequiredStrings(", "setBoundedInts(", "setItems(", "setTextOrNumber(");
    }

    @Test
    public void testWithoutExistingSetterAllCollectionFieldsGetASetter() {
        final var result = XjcRunner.forSchema("/xsd/collections.xsd").args("-informaticum-xjc-properties", "-properties-collection-setters").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source(COLLECTIONS)).contains("setOptionalStrings(", "setRequiredStrings(", "setBoundedInts(", "setItems(", "setTextOrNumber(");
    }

}
