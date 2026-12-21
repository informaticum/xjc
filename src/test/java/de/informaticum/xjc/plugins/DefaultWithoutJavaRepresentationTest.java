package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of the fix of a known flaw: XJC cannot represent some XSD default values in Java, e.g., the default of an attribute of type {@code xs:dateTime} or {@code xs:duration}
 * (XJC creates no constant for the types {@code XMLGregorianCalendar} and {@code Duration}). XJC itself simply omits such a default: Its getter returns the field without
 * default. Each plug-in option that asks for the default value of a field ({@code OutlineAnalysis.defaultExpressionFor}) failed by a lenient breakpoint, which aborted the whole
 * XJC run unless the lenient mode was activated -- even though the schema is valid. Now, as XJC does, these options omit such a default (with a logged warning), and they keep
 * any default that XJC can represent.
 */
public class DefaultWithoutJavaRepresentationTest {

    private static final String SCHEMA = "/xsd/uncomputabledefaults.xsd";

    private static final String EVENT = "catalogue/uncomputabledefaults/Event.java";

    private static final String[][] OPTIONS_ASKING_FOR_DEFAULTS = {
        { "-informaticum-xjc-properties", "-properties-adopt-getters" },
        { "-informaticum-xjc-properties", "-properties-optional-getters" },
        { "-informaticum-xjc-construction", "-construction-default-constructor" },
        { "-informaticum-xjc-construction", "-construction-values-constructor" },
        { "-informaticum-xjc-construction", "-construction-builder" },
        { "-informaticum-xjc-construction", "-construction-copy-constructor" } };

    private static XjcResult run(final String... arguments) {
        return XjcRunner.forSchema(SCHEMA).args(arguments).run();
    }

    @Test
    public void xjcOmitsTheDefault() {
        final var result = run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source(EVENT)).contains("public XMLGregorianCalendar getAt() {\n        return at;\n    }")
                                        .contains("public Duration getSpan() {\n        return span;\n    }")
                                        .contains("return  3;");
    }

    @Test
    public void optionsAskingForDefaultsOmitTheDefaultAsXjcDoes() {
        for (final var arguments : OPTIONS_ASKING_FOR_DEFAULTS) {
            final var result = run(arguments);
            assertThat(result.errors()).as(String.join(" ", arguments)).isEmpty();
            assertThat(result.isSuccessful()).as(String.join(" ", arguments)).isTrue();
            try (final var compiled = result.compile()) {
                assertThat(compiled).isNotNull();
            } catch (final IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }

    @Test
    public void adoptedGettersOmitTheDefaultButKeepTheOtherDefaults() {
        final var result = run("-informaticum-xjc-properties", "-properties-adopt-getters");
        assertThat(result.source(EVENT)).contains("return this.at;").contains("return this.span;").contains("return ((this.count == null)? 3 :this.count);");
    }

    @Test
    public void defaultConstructorOmitsTheDefault() {
        final var result = run("-informaticum-xjc-construction", "-construction-default-constructor");
        assertThat(result.source(EVENT)).contains("this.at = null;").contains("this.span = null;");
    }

}
