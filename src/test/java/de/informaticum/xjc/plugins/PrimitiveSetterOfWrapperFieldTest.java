package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of the fix of a known flaw: With the global binding customisation {@code generateIsSetMethod="true"}, XJC generates a wrapper type field (e.g., {@code Long}) but
 * primitive type accessors (e.g., {@code long getX()} and {@code setX(long)}) for an optional attribute of a type with a primitive Java counterpart (with or without a default
 * value; optional elements keep a wrapper type setter). Further, XJC generates an unset method (e.g., {@code unsetX()}) for such attributes and for collections.
 * {@code OutlineAnalysis.generatedSettersOf(ClassOutline)} looked up the setter by the field's (wrapper) type only, did not find it, and failed by an assertion -- which aborted
 * the whole XJC run as soon as {@code -properties-final-setters} or {@code -properties-remove-setters} was activated. Now, both options succeed, affect the primitive setter, and
 * treat the unset methods as setters, too.
 */
public class PrimitiveSetterOfWrapperFieldTest {

    // "fields.xsd" contains an optional (here: defaulted) attribute; "globalbindings.xsd" contributes the global binding customisations (that apply to all schemas of an XJC run)
    private static final String[] SCHEMAS = { "/xsd/fields.xsd", "/xsd/globalbindings.xsd" };

    private static final String FIELDS = "catalogue/fields/Fields.java";

    private static final String CUSTOMISED = "catalogue/globalbindings/Customised.java";

    // "isset.xsd" contributes the global binding customisation generateIsSetMethod="true" only (without the collection type java.util.Vector that XJC initialises eagerly)
    private static final String ORDER = "catalogue/isset/Order.java";

    private static void assertCompiles(final XjcResult result) {
        assertThat(result.errors()).isEmpty();
        assertThat(result.isSuccessful()).isTrue();
        try (final var compiled = result.compile()) {
            assertThat(compiled).isNotNull();
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Test
    public void isSetMethodsAreFinalGetters()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/isset.xsd").args("-informaticum-xjc-properties", "-properties-final-getters").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source("catalogue/isset/Order.java")).contains("public final boolean isSetName()", "public final boolean isSetItems()", "public final boolean isSetQuantity()")
                                                               .contains("public void unsetQuantity()");
        result.compile().close();
    }

    @Test
    public void xjcGeneratesWrapperFieldWithPrimitiveAccessors() {
        final var plain = XjcRunner.forSchemas(SCHEMAS).run();
        assertThat(plain.isSuccessful()).isTrue();
        assertThat(plain.source(FIELDS)).contains("protected Long defaultedAttribute;")
                                        .contains("public long getDefaultedAttribute()")
                                        .contains("public void setDefaultedAttribute(long value)")
                                        .contains("public void unsetDefaultedAttribute()");
        assertThat(plain.source(CUSTOMISED)).contains("public void unsetValues()");
    }

    @Test
    public void finalSettersAffectPrimitiveSettersAndUnsetMethods() {
        final var result = XjcRunner.forSchemas(SCHEMAS).args("-informaticum-xjc-properties", "-properties-final-setters").run();
        assertCompiles(result);
        assertThat(result.source(FIELDS)).contains("public final void setDefaultedAttribute(long value)")
                                         .contains("public final void unsetDefaultedAttribute()")
                                         .contains("public boolean isSetDefaultedAttribute()");
        assertThat(result.source(CUSTOMISED)).contains("public final void unsetValues()");
    }

    @Test
    public void removeSettersRemovesPrimitiveSettersAndUnsetMethods() {
        final var result = XjcRunner.forSchemas(SCHEMAS).args("-informaticum-xjc-properties", "-properties-remove-setters").run();
        assertCompiles(result);
        assertThat(result.source(FIELDS)).doesNotContain("void setDefaultedAttribute(")
                                         .doesNotContain("void unsetDefaultedAttribute(")
                                         .contains("public boolean isSetDefaultedAttribute()");
        assertThat(result.source(CUSTOMISED)).doesNotContain("void unsetValues(");
    }

    @Test
    public void finalFieldsWithRemovedSettersAndConstructorCompile() {
        for (final var constructor : new String[] { "-construction-default-constructor", "-construction-values-constructor" }) {
            final var result = XjcRunner.forSchema("/xsd/isset.xsd").args("-informaticum-xjc-properties", "-properties-final-fields", "-properties-remove-setters",
                                                                          "-informaticum-xjc-construction", constructor).run();
            assertCompiles(result);
            assertThat(result.source(ORDER)).contains("final Long quantity;")
                                            .doesNotContain("void setQuantity(").doesNotContain("void unsetQuantity(").doesNotContain("void unsetItems(")
                                            .contains("public boolean isSetQuantity()");
        }
    }

    @Test
    public void withoutGlobalBindingsTheSameOptionSucceeds() {
        final var result = XjcRunner.forSchema("/xsd/fields.xsd").args("-informaticum-xjc-properties", "-properties-final-setters").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source(FIELDS)).contains("public final void setDefaultedAttribute(Long value)");
    }

}
