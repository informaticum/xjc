package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of the fix of a known flaw: A getter that already returns {@code Optional} (because of another plug-in or a previous run) aborted the whole XJC run. Now, the getter
 * remains as it is.
 * <p>
 * The {@code Optional} getter is prepared by a test-only plug-in (see {@link de.informaticum.xjc.testing.PreparationPlugins.OptionalGetter}).
 */
public class OptionalGetterHandledTest {

    private static final String FIELDS = "catalogue/fields/Fields.java";

    @Test
    public void testExistingOptionalGetterRemainsUnchanged()
    throws Exception {
        for (final var option : new String[] { "-properties-optional-getters", "-properties-adopt-getters" }) {
            final var result = XjcRunner.forSchema("/xsd/fields.xsd").args("-test-prepare-optional-getter", "-informaticum-xjc-properties", option).run();
            assertThat(result.isSuccessful()).isTrue();
            assertThat(result.member(FIELDS, "public Optional<String> getOptionalString()")).contains("return Optional.ofNullable(optionalString);");
            result.compile().close();
        }
    }

    @Test
    public void testOrDefaultGetterIsGeneratedForExistingOptionalGetter()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/fields.xsd")
                                    .args("-test-prepare-optional-getter", "-informaticum-xjc-properties", "-properties-optional-getters", "-properties-optional-ordefault").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source(FIELDS)).contains("public String getOptionalStringOrDefault(final String defaultValue)");
        result.compile().close();
    }

    @Test
    public void testSecondRunKeepsOptionalGetters()
    throws Exception {
        final var first = XjcRunner.forSchemas("/xsd/fields.xsd", "/xsd/collections.xsd")
                                   .args("-informaticum-xjc-properties", "-properties-optional-getters", "-general-defensive-copies").run();
        assertThat(first.isSuccessful()).isTrue();
        final var getter = first.member("catalogue/collections/Collections.java", "public Optional<List<String>> getOptionalStrings()");
        final var second = first.rerunInformaticumPlugins();
        assertThat(second.isSuccessful()).isTrue();
        assertThat(second.member("catalogue/collections/Collections.java", "public Optional<List<String>> getOptionalStrings()")).isEqualTo(getter);
        second.compile().close();
    }

}
