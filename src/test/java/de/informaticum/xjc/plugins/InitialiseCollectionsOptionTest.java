package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Tests the generated code with and without {@code -general-initialise-collections}, for each plug-in that evaluates this option: Each time a collection field is initialised, an
 * empty collection is instantiated (instead of {@code null}), and each time a collection field is assigned, a {@code null} value is replaced by an empty collection.
 */
public class InitialiseCollectionsOptionTest {

    private static final String OPTION = "-general-initialise-collections";

    private static final String COLLECTIONS = "catalogue/collections/Collections.java";

    private static final String SINGLE_COLLECTION = "catalogue/collections/SingleCollection.java";

    private static final String[] PROPERTIES = { "-informaticum-xjc-properties", "-properties-collection-setters" };

    private static final String[] ADOPT_GETTERS = { "-informaticum-xjc-properties", "-properties-adopt-getters" };

    private static final String[] OPTIONAL_GETTERS = { "-informaticum-xjc-properties", "-properties-optional-getters" };

    private static final String[] CONSTRUCTION = { "-informaticum-xjc-construction", "-construction-values-constructor", "-construction-builder" };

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
    public void testCollectionSetterWithoutOption() {
        final var result = run(false, PROPERTIES);
        assertThat(result.member(SINGLE_COLLECTION, "public void setValues(")).contains("this.values = values;");
        assertThat(result.member(COLLECTIONS, "public void setRequiredStrings(")).contains("throws IllegalArgumentException")
                                                                                .contains("throw new IllegalArgumentException(\"Required field 'requiredStrings' cannot be assigned to null!\");")
                                                                                .contains("this.requiredStrings = requiredStrings;");
    }

    @Test
    public void testCollectionSetterWithOption() {
        final var result = run(true, PROPERTIES);
        assertThat(result.member(SINGLE_COLLECTION, "public void setValues(")).contains("this.values = ((values == null)?new ArrayList<>():values);");
        assertThat(result.member(COLLECTIONS, "public void setRequiredStrings(")).doesNotContain("IllegalArgumentException")
                                                                                .contains("this.requiredStrings = ((requiredStrings == null)?new ArrayList<>():requiredStrings);");
    }

    @Test
    public void testAdoptedGetterWithoutOption() {
        final var result = run(false, ADOPT_GETTERS);
        assertThat(result.member(SINGLE_COLLECTION, "public List<String> getValues()")).contains("return this.values;");
    }

    @Test
    public void testAdoptedGetterWithOption() {
        final var result = run(true, ADOPT_GETTERS);
        assertThat(result.member(SINGLE_COLLECTION, "public List<String> getValues()")).contains("return ((this.values == null)?new ArrayList<>():this.values);");
    }

    @Test
    public void testOptionalGetterWithoutOption() {
        final var result = run(false, OPTIONAL_GETTERS);
        assertThat(result.member(SINGLE_COLLECTION, "public Optional<List<String>> getValues()"))
                  .contains("return ((this.values == null)?Optional.empty():Optional.of(this.values));");
    }

    /**
     * Proof of the intended behaviour: With {@code -general-initialise-collections}, collection fields are not default-less, and so {@code -properties-optional-getters} keeps
     * the collection type of their getters (the collection is never {@code null}, thus there is no need for an {@link java.util.Optional}). The README documents this effect,
     * including the changed return type when adding or removing the option.
     */
    @Test
    public void testOptionalGetterWithOption() {
        final var result = run(true, OPTIONAL_GETTERS);
        assertThat(result.source(SINGLE_COLLECTION)).doesNotContain("Optional<List<String>> getValues()");
        assertThat(result.member(SINGLE_COLLECTION, "public List<String> getValues()")).contains("return ((this.values == null)?new ArrayList<>():this.values);");
    }

    @Test
    public void testConstructionWithoutOption() {
        final var result = run(false, CONSTRUCTION);
        assertThat(result.member(SINGLE_COLLECTION, "public SingleCollection()")).contains("this.values = null;");
        assertThat(result.member(SINGLE_COLLECTION, "public SingleCollection(final List<String> values)")).contains("this.values = values;");
        assertThat(result.source(SINGLE_COLLECTION)).contains("protected List<String> values = null;");
        assertThat(result.member(COLLECTIONS, "public Collections(final List<String> optionalStrings,"))
                  .contains("throw new IllegalArgumentException(\"Required field 'requiredStrings' cannot be assigned to null!\");");
    }

    @Test
    public void testConstructionWithOption() {
        final var result = run(true, CONSTRUCTION);
        assertThat(result.member(SINGLE_COLLECTION, "public SingleCollection()")).contains("this.values = new ArrayList<>();");
        assertThat(result.member(SINGLE_COLLECTION, "public SingleCollection(final List<String> values)"))
                  .contains("this.values = ((values == null)?new ArrayList<>():values);");
        assertThat(result.source(SINGLE_COLLECTION)).contains("protected List<String> values = new ArrayList<>();");
        assertThat(result.member(COLLECTIONS, "public Collections(final List<String> optionalStrings,")).doesNotContain("IllegalArgumentException")
                  .contains("this.requiredStrings = ((requiredStrings == null)?new ArrayList<>():requiredStrings);");
    }

}
