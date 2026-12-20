package de.informaticum.xjc.plugins;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;
import org.junit.Test;
import de.informaticum.xjc.api.BasePlugin;
import de.informaticum.xjc.api.XjcOption;

/**
 * Tests the plug-in arguments that decide <em>whether</em> a plug-in generates or modifies any code: these are all plug-in arguments, except for the general ones (i.e., the
 * {@code -general-*} options), which only decide <em>how</em> the code is generated.
 */
public class GeneratingArgumentsTest {

    private static List<String> namesOf(final List<XjcOption> arguments) {
        return arguments.stream().map(XjcOption::getArgument).collect(toList());
    }

    private static List<String> generatingArgumentsOf(final BasePlugin plugin) {
        return namesOf(plugin.getGeneratingArguments());
    }

    @Test
    public void testTraceHasNoGeneratingArgument() {
        assertThat(generatingArgumentsOf(new TracePlugin())).isEmpty();
    }

    @Test
    public void testReuseAndBoilerplateGenerateByAllTheirArguments() {
        for (final var plugin : List.of(new ReusePlugin(), new BoilerplatePlugin())) {
            assertThat(plugin.getGeneratingArguments()).isNotEmpty().containsExactlyElementsOf(plugin.getPluginArguments());
        }
    }

    @Test
    public void testGeneralArgumentsDoNotDecideWhetherToGenerate() {
        for (final var plugin : List.of(new PropertyPlugin(), new ConstructionPlugin())) {
            final var all = namesOf(plugin.getPluginArguments());
            final var generating = generatingArgumentsOf(plugin);
            assertThat(all).filteredOn(a -> a.startsWith("-general-")).hasSize(4);
            assertThat(generating).isNotEmpty().noneMatch(a -> a.startsWith("-general-"));
            assertThat(all).containsAll(generating).hasSize(generating.size() + 4);
        }
    }

}
