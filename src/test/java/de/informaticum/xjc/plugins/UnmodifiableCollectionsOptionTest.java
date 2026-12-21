package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Tests the generated code with and without {@code -general-unmodifiable-collections}, for each plug-in that evaluates this option: Collections handed out by refactored getters
 * are unmodifiable views. A stored collection itself always is modifiable (it is owned by the instance alone, and JAXB's unmarshalling adds its elements to it). Since an
 * unmodifiable view still reflects each modification of the underlying collection, this option activates {@code -general-defensive-copies}: The assignments store copies, so
 * the stored collection never is the caller's one.
 */
public class UnmodifiableCollectionsOptionTest {

    private static final String OPTION = "-general-unmodifiable-collections";

    private static final String SINGLE_COLLECTION = "catalogue/collections/SingleCollection.java";

    private static final String[] ADOPT_GETTERS = { "-informaticum-xjc-properties", "-properties-adopt-getters" };

    private static final String[] OPTIONAL_GETTERS = { "-informaticum-xjc-properties", "-properties-optional-getters" };

    private static final String[] COLLECTION_SETTERS = { "-informaticum-xjc-properties", "-properties-collection-setters" };

    private static final String[] CONSTRUCTION = { "-informaticum-xjc-construction", "-construction-values-constructor", "-construction-copy-constructor",
                                                   "-construction-builder", "-construction-clone" };

    private static XjcResult run(final boolean withOption, final String... arguments) {
        final var args = new ArrayList<>(List.of(arguments));
        if (withOption) {
            args.add(OPTION);
        }
        final var result = XjcRunner.forSchema("/xsd/collections.xsd").args(args.toArray(String[]::new)).run();
        assertThat(result.isSuccessful()).isTrue();
        return result;
    }

    @Test
    public void testAdoptedGetterWithoutOption() {
        final var result = run(false, ADOPT_GETTERS);
        assertThat(result.member(SINGLE_COLLECTION, "public List<String> getValues()")).contains("return this.values;");
    }

    /**
     * Proof of the intended behaviour: Together with the defensive copies that this option activates, the adopted getter hands out a read-only view of the stored collection
     * (which itself is a copy), not a snapshot; so nobody outside the instance can modify its state, without copying on each call.
     */
    @Test
    public void testAdoptedGetterWithOption() {
        final var result = run(true, ADOPT_GETTERS);
        assertThat(result.member(SINGLE_COLLECTION, "public List<String> getValues()"))
                  .contains("return ((this.values == null)?null:Collections.unmodifiableList(this.values));");
    }

    @Test
    public void testOptionalGetterWithoutOption() {
        final var result = run(false, OPTIONAL_GETTERS);
        assertThat(result.member(SINGLE_COLLECTION, "public Optional<List<String>> getValues()"))
                  .contains("return ((this.values == null)?Optional.empty():Optional.of(this.values));");
    }

    @Test
    public void testOptionalGetterWithOption() {
        final var result = run(true, OPTIONAL_GETTERS);
        assertThat(result.member(SINGLE_COLLECTION, "public Optional<List<String>> getValues()"))
                  .contains("return ((this.values == null)?Optional.empty():Optional.of(Collections.unmodifiableList(this.values)));");
    }

    @Test
    public void testCollectionSetterStoresCopy() {
        assertThat(run(false, COLLECTION_SETTERS).member(SINGLE_COLLECTION, "public void setValues(")).contains("this.values = values;");
        assertThat(run(true, COLLECTION_SETTERS).member(SINGLE_COLLECTION, "public void setValues("))
                  .contains("this.values = ((values == null)?null:new ArrayList<>(values));");
    }

    @Test
    public void testConstructionStoresCopies() {
        assertThat(run(false, CONSTRUCTION).member(SINGLE_COLLECTION, "public SingleCollection(final List<String> values)")).contains("this.values = values;");
        assertThat(run(true, CONSTRUCTION).member(SINGLE_COLLECTION, "public SingleCollection(final List<String> values)"))
                  .contains("this.values = ((values == null)?null:new ArrayList<>(values));");
    }

}
