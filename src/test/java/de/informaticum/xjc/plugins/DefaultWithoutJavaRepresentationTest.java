package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of a known flaw: XJC cannot represent some XSD default values in Java, e.g., the default of an attribute of type {@code xs:dateTime} or {@code xs:duration} (XJC
 * creates no constant for the types {@code XMLGregorianCalendar} and {@code Duration}). XJC itself simply omits such a default: Its getter returns the field without default.
 * But each plug-in option that asks for the default value of a field ({@code OutlineAnalysis.defaultExpressionFor}) fails by a lenient breakpoint, which aborts the whole XJC
 * run unless the lenient mode is activated -- even though the schema is valid.
 * <p>
 * This test is green as long as the bug exists. When fixing it, it must be rewritten to prove that the XJC run succeeds and the default is omitted as XJC does.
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
    public void optionsAskingForDefaultsAbort() {
        for (final var arguments : OPTIONS_ASKING_FOR_DEFAULTS) {
            final var result = run(arguments);
            assertThat(result.isSuccessful()).as(String.join(" ", arguments)).isFalse();
            assertThat(result.errors()).as(String.join(" ", arguments)).extracting(Throwable::getMessage).anyMatch(m -> m.contains("informaticum.xjc.lenience"));
        }
    }

}
