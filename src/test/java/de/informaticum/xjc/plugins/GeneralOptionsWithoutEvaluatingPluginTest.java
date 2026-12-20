package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of the intended behaviour: The general options ({@code -general-initialise-collections}, {@code -general-unmodifiable-collections}, {@code -general-defensive-copies},
 * {@code -general-pecs-parameters}) only take effect if a plug-in that evaluates them is activated (i.e., the properties or the construction plug-in). Nevertheless, XJC accepts
 * them silently, even if no such plug-in is activated -- neither an error nor a warning is reported, and the generated code is the same as without the option.
 * <p>
 * Such an option is a misuse by the user, which is deliberately not reported (cf. {@link ArgumentOfInactivePluginTest}). (In contrast, an activated evaluating plug-in without
 * any of its own options is reported as a warning, cf. {@link PluginWithoutOptionTest}.)
 */
public class GeneralOptionsWithoutEvaluatingPluginTest {

    private static final List<String> GENERAL_OPTIONS = List.of("-general-initialise-collections", "-general-unmodifiable-collections", "-general-defensive-copies",
                                                                "-general-pecs-parameters");

    private static final List<List<String>> NON_EVALUATING_PLUGINS = List.of(List.of(),
                                                                              List.of("-informaticum-xjc-boilerplate", "-boilerplate-equals", "-boilerplate-hashCode",
                                                                                      "-boilerplate-toString"),
                                                                              List.of("-informaticum-xjc-trace"),
                                                                              List.of("-informaticum-xjc-reuse", "-reuse-qnames"));

    private static XjcResult run(final List<String> plugins, final String... options) {
        final var args = new ArrayList<>(plugins);
        args.addAll(List.of(options));
        return XjcRunner.forSchemas("/xsd/collections.xsd", "/xsd/primitives.xsd").args(args.toArray(String[]::new)).run();
    }

    @Test
    public void testGeneralOptionWithoutEvaluatingPluginIsSilentlyIgnored() {
        for (final var plugins : NON_EVALUATING_PLUGINS) {
            final var without = run(plugins);
            assertThat(without.isSuccessful()).isTrue();
            for (final var option : GENERAL_OPTIONS) {
                final var with = run(plugins, option);
                // the option is accepted, without any error or warning ...
                assertThat(with.isSuccessful()).as("%s with %s", option, plugins).isTrue();
                assertThat(with.errors()).as("%s with %s", option, plugins).isEmpty();
                assertThat(with.warnings()).as("%s with %s", option, plugins).isEmpty();
                // ... but it has no effect
                assertThat(with.sources()).as("%s with %s", option, plugins).isEqualTo(without.sources());
            }
        }
    }

    @Test
    public void testGeneralOptionWithEvaluatingPluginTakesEffect() {
        final var plugin = List.of("-informaticum-xjc-properties", "-properties-collection-setters", "-properties-straight-getters");
        final var without = run(plugin);
        for (final var option : GENERAL_OPTIONS) {
            final var with = run(plugin, option);
            assertThat(with.isSuccessful()).isTrue();
            assertThat(with.sources()).as(option).isNotEqualTo(without.sources());
        }
    }

}
