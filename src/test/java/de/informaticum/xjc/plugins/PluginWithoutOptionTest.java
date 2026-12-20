package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;
import org.junit.Test;
import org.xml.sax.SAXParseException;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Tests the warning about a plug-in that has been activated, but none of its options that decide <em>whether</em> it generates or modifies any code. Such a plug-in neither
 * generates nor modifies any code, but the XJC run succeeds nevertheless.
 */
public class PluginWithoutOptionTest {

    private static final List<String> ANNOTATING_PLUGINS = List.of("-informaticum-xjc-reuse", "-informaticum-xjc-boilerplate", "-informaticum-xjc-construction",
                                                                   "-informaticum-xjc-properties");

    private static XjcResult run(final String... args) {
        return XjcRunner.forSchema("/xsd/collections.xsd").args(args).run();
    }

    private static void assertWarnedOnlyAbout(final XjcResult result, final String plugin) {
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.errors()).isEmpty();
        assertThat(result.warnings()).extracting(SAXParseException::getMessage).singleElement().asString().contains("'" + plugin + "'").contains("none of its options");
    }

    @Test
    public void testPluginWithoutOptionIsWarned() {
        for (final var plugin : ANNOTATING_PLUGINS) {
            assertWarnedOnlyAbout(run(plugin), plugin);
        }
    }

    @Test
    public void testPluginWithGeneralOptionsOnlyIsWarned() {
        for (final var plugin : List.of("-informaticum-xjc-construction", "-informaticum-xjc-properties")) {
            final var result = run(plugin, "-general-initialise-collections", "-general-unmodifiable-collections", "-general-defensive-copies", "-general-pecs-parameters");
            assertWarnedOnlyAbout(result, plugin);
        }
    }

    @Test
    public void testOnlyThePluginWithoutOptionIsWarned() {
        final var result = run("-informaticum-xjc-boilerplate", "-boilerplate-toString", "-informaticum-xjc-properties", "-general-defensive-copies");
        assertWarnedOnlyAbout(result, "-informaticum-xjc-properties");
        assertThat(result.source("catalogue/collections/SingleCollection.java")).contains("public String toString()");
    }

    @Test
    public void testPluginWithOptionIsNotWarned() {
        final var result = run("-informaticum-xjc-reuse", "-reuse-qnames", "-informaticum-xjc-boilerplate", "-boilerplate-toString", "-informaticum-xjc-construction",
                               "-construction-default-constructor", "-informaticum-xjc-properties", "-properties-private-fields");
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.warnings()).isEmpty();
    }

    @Test
    public void testTraceWithoutOptionIsNotWarned() {
        final var result = run("-informaticum-xjc-trace");
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.warnings()).isEmpty();
    }

}
