package de.informaticum.xjc.api;

import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.OptionalInt;
import org.junit.Test;
import com.sun.tools.xjc.Options;
import com.sun.tools.xjc.Plugin;

public class ExecutionPositionTest {

    private static final class PositionedPlugin
    extends BasePlugin {

        private final String name;

        private final OptionalInt position;

        private PositionedPlugin(final String name, final OptionalInt position) {
            this.name = name;
            this.position = position;
        }

        @Override
        public final Entry<String, String> getOptionEntry() {
            return new SimpleImmutableEntry<>(this.name, "Some " + this.name + " information.");
        }

        @Override
        public final List<XjcOption> getPluginArguments() {
            return emptyList();
        }

        @Override
        protected final OptionalInt getExecutionPosition() {
            return this.position;
        }

    }

    private static Plugin positioned(final String name, final int position) {
        return new PositionedPlugin(name, OptionalInt.of(position));
    }

    private static Plugin unpositioned(final String name) {
        return new PositionedPlugin(name, OptionalInt.empty());
    }

    private static List<String> namesOf(final List<Plugin> plugins) {
        final var names = new ArrayList<String>();
        plugins.forEach(p -> names.add(p.getOptionName()));
        return names;
    }

    @Test
    public void testDefaultIsUnpositioned() {
        assertThat(new FooPlugin().getExecutionPosition()).isEmpty();
    }

    @Test
    public void testPositionedPluginsAreSortedWithinTheirPlaces() {
        final var plugins = new ArrayList<>(List.of(positioned("c", 3), unpositioned("x"), positioned("a", 1), unpositioned("y"), positioned("b", 2)));
        BasePlugin.sortActivePlugins(plugins);
        assertThat(namesOf(plugins)).containsExactly("a", "x", "b", "y", "c");
    }

    @Test
    public void testEqualPositionsKeepTheirRelativeOrder() {
        final var plugins = new ArrayList<>(List.of(positioned("b2", 2), positioned("a", 1), positioned("b1", 2)));
        BasePlugin.sortActivePlugins(plugins);
        assertThat(namesOf(plugins)).containsExactly("a", "b2", "b1");
    }

    @Test
    public void testSortedListIsUnchanged() {
        final var plugins = new ArrayList<>(List.of(unpositioned("x"), positioned("a", 1), positioned("b", 2)));
        final var before = new ArrayList<>(plugins);
        BasePlugin.sortActivePlugins(plugins);
        assertThat(plugins).containsExactlyElementsOf(before);
    }

    @Test
    public void testActivationSortsTheActivePlugins()
    throws Exception {
        final var options = new Options();
        final var b = positioned("b", 2);
        final var a = positioned("a", 1);
        options.activePlugins.add(b);
        b.onActivated(options);
        options.activePlugins.add(a);
        a.onActivated(options);
        assertThat(namesOf(options.activePlugins)).containsExactly("a", "b");
    }

}
