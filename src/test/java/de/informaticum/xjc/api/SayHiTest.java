package de.informaticum.xjc.api;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.List;
import java.util.Map.Entry;
import org.junit.Test;
import org.xml.sax.SAXException;
import com.sun.tools.xjc.Options;
import com.sun.tools.xjc.outline.Outline;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Tests that {@link BasePlugin#sayHi()} introduces each plug-in exactly once on the console, regardless of the number of XJC runs and of activated plug-ins. (The introduced
 * plug-ins are shared within the JVM, thus each test uses plug-in names of its own.)
 */
public class SayHiTest {

    private static final String SALUTATION = "### Hey JAXB/JAX-WS user,";

    private static final class GreetingPlugin
    extends BasePlugin {

        private final String name;

        private GreetingPlugin(final String name) {
            this.name = name;
        }

        @Override
        public Entry<String, String> getOptionEntry() {
            return new SimpleImmutableEntry<>(this.name, "Description of " + this.name + ".");
        }

    }

    private static final Outline OUTLINE = XjcRunner.forSchema("/xsd/nested.xsd").run().outline();

    private static String introductionOf(final String name) {
        return "###   - " + name + " (Description of " + name + ".)";
    }

    /**
     * Executes one XJC run with new instances of the given plug-ins.
     *
     * @return all lines printed on the console
     */
    private static List<String> consoleOfRunWith(final String... names)
    throws SAXException {
        final var plugins = List.of(names).stream().map(GreetingPlugin::new).collect(toList());
        final var options = new Options();
        options.activePlugins.addAll(plugins);
        final var console = new ByteArrayOutputStream();
        final var origin = System.out;
        System.setOut(new PrintStream(console, true, UTF_8));
        try {
            for (final var plugin : plugins) {
                assertThat(plugin.run(OUTLINE, options, null)).isTrue();
            }
        } finally {
            System.setOut(origin);
        }
        return console.toString(UTF_8).lines().collect(toList());
    }

    @Test
    public void testOneBannerForAllPluginsOfSeveralRuns()
    throws SAXException {
        assertThat(consoleOfRunWith("hi-one-a", "hi-one-b")).containsOnlyOnce(SALUTATION, introductionOf("hi-one-a"), introductionOf("hi-one-b"));
        assertThat(consoleOfRunWith("hi-one-a", "hi-one-b")).doesNotContain(SALUTATION);
        assertThat(consoleOfRunWith("hi-one-b")).doesNotContain(SALUTATION);
    }

    @Test
    public void testFurtherBannerForFurtherPluginsOnly()
    throws SAXException {
        assertThat(consoleOfRunWith("hi-two-a")).containsOnlyOnce(SALUTATION, introductionOf("hi-two-a"));
        assertThat(consoleOfRunWith("hi-two-a", "hi-two-b")).containsOnlyOnce(SALUTATION, introductionOf("hi-two-b")).doesNotContain(introductionOf("hi-two-a"));
    }

}
