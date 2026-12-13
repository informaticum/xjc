package de.informaticum.xjc.api;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.Map.Entry;
import org.junit.After;
import org.junit.Test;
import org.slf4j.LoggerFactory;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Tests that {@link BasePlugin#run(com.sun.tools.xjc.outline.Outline, com.sun.tools.xjc.Options, org.xml.sax.ErrorHandler)} works with each log level of its greeting
 * ("say hi"), i.e., the greeting is logged with the finest enabled level of INFO, WARN, and ERROR, or not at all. Requires logback as test logging implementation.
 */
public class BasePluginLogLevelTest {

    private static final Logger LOG = (Logger) LoggerFactory.getLogger(BasePlugin.class);

    private final Level originalLevel = LOG.getLevel();

    @After
    public void restoreLevel() {
        LOG.setLevel(this.originalLevel);
    }

    private static final class SilentPlugin
    extends BasePlugin {

        @Override
        public Entry<String, String> getOptionEntry() {
            return new SimpleImmutableEntry<>("silent", "Does nothing.");
        }

    }

    @Test
    public void testRunWithEachLogLevel()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/smoke.xsd").run();
        for (final var level : new Level[] { Level.INFO, Level.WARN, Level.ERROR, Level.OFF }) {
            LOG.setLevel(level);
            assertThat(new SilentPlugin().run(result.outline(), result.options(), null)).as("run with log level %s", level).isTrue();
        }
    }

}
