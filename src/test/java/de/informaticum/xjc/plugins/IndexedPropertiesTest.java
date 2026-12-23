package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of the fix of a known flaw: Indexed properties (global binding customisation {@code collectionType="indexed"}) are collection properties mapped onto arrays. Several
 * options did not expect that and aborted the whole XJC run. Now, all collection-specific refactorings skip indexed properties, i.e., XJC's indexed getter and setter methods
 * (which already copy the array and never return {@code null}) remain untouched.
 */
public class IndexedPropertiesTest {

    private static final String INDEXED = "catalogue/indexed/Indexed.java";

    private static XjcResult runIndexedAndCompile(final String... arguments) {
        final var result = XjcRunner.forSchema("/xsd/indexed.xsd").args(arguments).run();
        assertThat(result.errors()).isEmpty();
        assertThat(result.isSuccessful()).isTrue();
        try (final var compiled = result.compile()) {
            assertThat(compiled).isNotNull();
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
        return result;
    }

    private static void assertXjcAccessorsUntouched(final XjcResult result) {
        final var source = result.source(INDEXED);
        assertThat(source).contains(" String[] names;");
        assertThat(result.member(INDEXED, "public String[] getNames(")).contains("return new String[ 0 ] ;").contains("System.arraycopy(");
        assertThat(source).contains("public String getNames(int idx)").contains("public int getNamesLength()").contains("public String setNames(int idx, String value)");
    }

    @Test
    public void plainIndexedPropertiesAreFine() {
        assertXjcAccessorsUntouched(runIndexedAndCompile("-informaticum-xjc-boilerplate", "-boilerplate-equals", "-boilerplate-hashCode", "-boilerplate-toString"));
    }

    @Test
    public void getterRefactoringSkipsIndexedProperties() {
        assertXjcAccessorsUntouched(runIndexedAndCompile("-informaticum-xjc-properties", "-properties-adopt-getters"));
        final var optional = runIndexedAndCompile("-informaticum-xjc-properties", "-properties-optional-getters");
        assertXjcAccessorsUntouched(optional);
        assertThat(optional.source(INDEXED)).doesNotContain("Optional<String[]>").doesNotContain("getNamesOrDefault");
    }

    @Test
    public void collectionSetterSkipsIndexedProperties() {
        final var result = runIndexedAndCompile("-informaticum-xjc-properties", "-properties-collection-setters");
        assertXjcAccessorsUntouched(result);
        assertThat(result.source(INDEXED)).containsOnlyOnce("public void setNames(String[] values)");
    }

    @Test
    public void finalFieldsWithDefaultConstructorSkipIndexedProperties() {
        assertXjcAccessorsUntouched(runIndexedAndCompile("-informaticum-xjc-properties", "-properties-final-fields", "-properties-remove-setters",
                                                         "-informaticum-xjc-construction", "-construction-default-constructor"));
    }

    @Test
    public void additionalWithersSkipIndexedProperties() {
        final var result = runIndexedAndCompile("-informaticum-xjc-construction", "-construction-builder", "-construction-additional-builder-withers");
        assertThat(result.source(INDEXED)).doesNotContain("addNames(").doesNotContain("withAdditionalNames(");
    }

    @Test
    public void initialisedCollectionsSkipIndexedProperties() {
        final var result = runIndexedAndCompile("-informaticum-xjc-construction", "-construction-values-constructor", "-general-initialise-collections");
        assertThat(result.source(INDEXED)).doesNotContain("Collections.").doesNotContain("new ArrayList");
        final var adopted = runIndexedAndCompile("-informaticum-xjc-properties", "-properties-adopt-getters", "-general-initialise-collections");
        assertXjcAccessorsUntouched(adopted);
    }

}
