package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of a known flaw: Indexed properties (global binding customisation {@code collectionType="indexed"}) are collection properties mapped onto arrays. Several options do not
 * expect that and abort the whole XJC run.
 * <p>
 * This test is green as long as the bug exists. When fixing it, it must be rewritten to prove that the XJC run is successful (and the generated code compiles).
 */
public class IndexedPropertiesTest {

    private static XjcResult runIndexed(final String... arguments) {
        return XjcRunner.forSchema("/xsd/indexed.xsd").args(arguments).run();
    }

    private static Throwable rootCause(final XjcResult result) {
        assertThat(result.isSuccessful()).isFalse();
        assertThat(result.errors()).hasSize(1);
        Throwable root = result.errors().get(0);
        while (root.getCause() != null) {
            root = root.getCause();
        }
        return root;
    }

    @Test
    public void plainIndexedPropertiesAreFine() {
        final var result = runIndexed("-informaticum-xjc-boilerplate", "-boilerplate-equals", "-boilerplate-hashCode", "-boilerplate-toString");
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source("catalogue/indexed/Indexed.java")).contains("protected String[] names;");
    }

    @Test
    public void getterRefactoringAborts() {
        assertThat(rootCause(runIndexed("-informaticum-xjc-properties", "-properties-straight-getters"))).isInstanceOf(AssertionError.class);
        assertThat(rootCause(runIndexed("-informaticum-xjc-properties", "-properties-optional-getters"))).isInstanceOf(AssertionError.class);
    }

    @Test
    public void collectionSetterAborts() {
        assertThat(rootCause(runIndexed("-informaticum-xjc-properties", "-properties-collection-setters"))).isInstanceOf(AssertionError.class);
    }

    @Test
    public void additionalWithersAbort() {
        assertThat(rootCause(runIndexed("-informaticum-xjc-construction", "-construction-builder", "-construction-additional-withers")))
            .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("There is no copy-collection factory for type").hasMessageContaining("String[]");
    }

    @Test
    public void initialisedCollectionsAbort() {
        assertThat(rootCause(runIndexed("-informaticum-xjc-construction", "-construction-values-constructor", "-general-initialise-collections")))
            .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("There is no default-collection instance of type").hasMessageContaining("String[]");
    }

}
