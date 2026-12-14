package de.informaticum.xjc.api;

import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.List;
import java.util.Map.Entry;
import org.junit.Test;
import org.xml.sax.ErrorHandler;
import com.sun.tools.xjc.Options;
import com.sun.tools.xjc.outline.Outline;

public class PluginWithXjcOptionsTest {

    private static final class TestPlugin
    extends PluginWithXjcOptions {

        final CommandLineArgument flag = new CommandLineArgument("test-flag", "Some flag.");

        final CommandLineArgument value = new CommandLineArgument("test-value", "Some value.", "value");

        final CommandLineArgument cadgerFlag = new CommandLineArgument("cadger-flag", "Cadger flag.");

        final CommandLineArgument cadgerValue = new CommandLineArgument("cadger-value", "Cadger value.", "v");

        @Override
        public Entry<String, String> getOptionEntry() {
            return new SimpleImmutableEntry<>("test-plugin", "Some test plug-in.");
        }

        @Override
        public List<XjcOption> getPluginArguments() {
            return List.of(this.flag, this.value);
        }

        @Override
        public List<XjcOption> getCadgerArguments() {
            return List.of(this.cadgerFlag, this.cadgerValue);
        }

        @Override
        public boolean run(final Outline outline, final Options options, final ErrorHandler errorHandler) {
            return true;
        }

    }

    @Test
    public void testOptionNameAndDescription() {
        final var plugin = new TestPlugin();
        assertThat(plugin.getOptionName()).isEqualTo("test-plugin");
        assertThat(plugin.getOptionDescription()).isEqualTo("Some test plug-in.");
    }

    @Test
    public void testUsageIncludingCadgerArguments() {
        // pins the current output (the superfluous call in getUsage() has no effect on the output)
        assertThat(new TestPlugin().getUsage()).isEqualTo(format("  -test-plugin :  Some test plug-in.%n"
                                                                 + "  -test-flag  :  Some flag.%n"
                                                                 + "  -test-value <value> :  Some value.%n"
                                                                 + "  NOTE, this plug-in additionally respects the intention of these options: -cadger-flag, -cadger-value <v>%n"));
    }

    @Test
    public void testCLIOptionName() {
        final var plugin = new TestPlugin();
        assertThat(plugin.getOptionName()).isEqualTo("test-plugin");
        assertThat(plugin.getCLIOptionName()).isEqualTo("-test-plugin");
    }

    @Test
    public void testOwnOptionIsConsumedByThePlugin()
    throws Exception {
        final var plugin = new TestPlugin();
        assertThat(plugin.parseArgument(new Options(), new String[] { "-test-plugin" }, 0)).isEqualTo(1);
        assertThat(plugin.flag.isActivated()).isFalse();
    }

    @Test
    public void testOwnOptionNameWithoutDashIsNotConsumedByThePlugin()
    throws Exception {
        // XJC never passes arguments without a leading dash to the plug-ins (they are schema files), but if so, the plain option name is no option
        final var plugin = new TestPlugin();
        assertThat(plugin.parseArgument(new Options(), new String[] { "test-plugin" }, 0)).isZero();
    }

    @Test
    public void testParsePluginArguments()
    throws Exception {
        final var plugin = new TestPlugin();
        final var arguments = new String[] { "-test-plugin", "-test-flag", "-test-value", "42", "-other" };
        assertThat(plugin.parseArgument(new Options(), arguments, 1)).isEqualTo(1);
        assertThat(plugin.parseArgument(new Options(), arguments, 2)).isEqualTo(2);
        assertThat(plugin.parseArgument(new Options(), arguments, 4)).isZero();
        assertThat(plugin.flag.isActivated()).isTrue();
        assertThat(plugin.value.isActivated()).isTrue();
        assertThat(plugin.value.getParameterValues()).containsExactly("42");
    }

    @Test
    public void testCadgerArgumentsAreParsedFromAllArgumentsButNotConsumed()
    throws Exception {
        final var plugin = new TestPlugin();
        final var arguments = new String[] { "-cadger-value", "x", "-test-plugin", "-cadger-flag" };
        // the cadger arguments are not consumed by this plug-in (they belong to another one) ...
        assertThat(plugin.parseArgument(new Options(), arguments, 0)).isZero();
        assertThat(plugin.parseArgument(new Options(), arguments, 3)).isZero();
        // ... but nevertheless recognised (at the very first call, independent of the current index)
        assertThat(plugin.cadgerFlag.isActivated()).isTrue();
        assertThat(plugin.cadgerValue.isActivated()).isTrue();
        assertThat(plugin.cadgerValue.getParameterValues()).containsExactly("x");
    }

    @Test
    public void testCadgerArgumentsAreParsedOncePerInstanceOnly()
    throws Exception {
        final var plugin = new TestPlugin();
        plugin.parseArgument(new Options(), new String[] { "-test-plugin" }, 0);
        plugin.parseArgument(new Options(), new String[] { "-cadger-flag" }, 0);
        assertThat(plugin.cadgerFlag.isActivated()).isFalse();
    }

}
