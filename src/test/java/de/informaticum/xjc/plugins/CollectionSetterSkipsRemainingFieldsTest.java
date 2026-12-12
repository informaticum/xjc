package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of a known flaw: {@code PropertyPlugin#generateCollectionSetters(ClassOutline)} uses {@code return} instead of {@code continue} if a setter of a collection field already
 * exists. Thus, all remaining collection fields of that class get no setter at all.
 * <p>
 * The pre-existing setter is prepared by a test-only plug-in (see {@link de.informaticum.xjc.testing.PreparationPlugins.CollectionSetter}). This test is green as long as the
 * bug exists. When fixing it, it must be rewritten to prove that all remaining collection fields get a setter.
 */
public class CollectionSetterSkipsRemainingFieldsTest {

    private static final String COLLECTIONS = "catalogue/collections/Collections.java";

    @Test
    public void existingSetterSkipsRemainingCollectionFields() {
        final var result = XjcRunner.forSchema("/xsd/collections.xsd")
                                    .args("-test-prepare-collection-setter", "-informaticum-xjc-properties", "-properties-collection-setters").run();
        assertThat(result.isSuccessful()).isTrue();
        // "optionalStrings" is the first collection field and already has a setter (prepared) ...
        assertThat(result.source(COLLECTIONS)).contains("public void setOptionalStrings(List<String> value)");
        // ... and thus, the remaining collection fields get no setter
        assertThat(result.source(COLLECTIONS)).doesNotContain("setRequiredStrings(", "setBoundedInts(", "setItems(", "setTextOrNumber(");
    }

    @Test
    public void withoutExistingSetterAllCollectionFieldsGetASetter() {
        final var result = XjcRunner.forSchema("/xsd/collections.xsd").args("-informaticum-xjc-properties", "-properties-collection-setters").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source(COLLECTIONS)).contains("setOptionalStrings(", "setRequiredStrings(", "setBoundedInts(", "setItems(", "setTextOrNumber(");
    }

}
