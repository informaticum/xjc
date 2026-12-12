package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.Arrays;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of a known flaw: With the global binding customisation {@code generateIsSetMethod="true"}, XJC generates a wrapper type field (e.g., {@code Long}) but primitive type
 * accessors (e.g., {@code long getX()} and {@code setX(long)}) for an optional attribute of a type with a primitive Java counterpart (with or without a default value; optional
 * elements keep a wrapper type setter). {@code OutlineAnalysis.generatedSettersOf(ClassOutline)} looks up the setter by the
 * field's (wrapper) type, does not find it, and fails by an assertion -- which aborts the whole XJC run as soon as {@code -properties-final-setters} or
 * {@code -properties-remove-setters} is activated.
 * <p>
 * This test is green as long as the bug exists. When fixing it, it must be rewritten to prove that both options succeed and affect the primitive setter.
 */
public class PrimitiveSetterOfWrapperFieldTest {

    // "fields.xsd" contains an optional (here: defaulted) attribute; "globalbindings.xsd" contributes the global binding customisations (that apply to all schemas of an XJC run)
    private static final String[] SCHEMAS = { "/xsd/fields.xsd", "/xsd/globalbindings.xsd" };

    private static final String FIELDS = "catalogue/fields/Fields.java";

    @Test
    public void xjcGeneratesWrapperFieldWithPrimitiveAccessors() {
        final var plain = XjcRunner.forSchemas(SCHEMAS).run();
        assertThat(plain.isSuccessful()).isTrue();
        assertThat(plain.source(FIELDS)).contains("protected Long defaultedAttribute;")
                                        .contains("public long getDefaultedAttribute()")
                                        .contains("public void setDefaultedAttribute(long value)");
    }

    @Test
    public void finalSettersAbortsXjcRun() {
        assertAbortedBySetterLookup(XjcRunner.forSchemas(SCHEMAS).args("-informaticum-xjc-properties", "-properties-final-setters").run());
    }

    @Test
    public void removeSettersAbortsXjcRun() {
        assertAbortedBySetterLookup(XjcRunner.forSchemas(SCHEMAS).args("-informaticum-xjc-properties", "-properties-remove-setters").run());
    }

    @Test
    public void withoutGlobalBindingsTheSameOptionSucceeds() {
        final var result = XjcRunner.forSchema("/xsd/fields.xsd").args("-informaticum-xjc-properties", "-properties-final-setters").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source(FIELDS)).contains("public final void setDefaultedAttribute(Long value)");
    }

    private static void assertAbortedBySetterLookup(final XjcResult result) {
        assertThat(result.isSuccessful()).isFalse();
        assertThat(result.sources()).isEmpty();
        assertThat(result.errors()).hasSize(1);
        Throwable root = result.errors().get(0);
        while (root.getCause() != null) {
            root = root.getCause();
        }
        assertThat(root).isInstanceOf(AssertionError.class);
        assertThat(Arrays.stream(root.getStackTrace())).anyMatch(e -> e.getClassName().equals("de.informaticum.xjc.util.OutlineAnalysis")
                                                                      && e.getMethodName().equals("generatedSettersOf"));
    }

}
