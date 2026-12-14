package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import de.informaticum.xjc.api.ResourceBundleEntry;
import de.informaticum.xjc.api.i18n.PluginWithXjcOptionsMessages;
import de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages;
import de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages;
import de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages;
import de.informaticum.xjc.plugins.i18n.PropertyPluginMessages;

/**
 * Pins the spelling of texts that are visible at runtime: the comments of generated annotations, the usage introduction, the message keys, and the Javadoc markup within the
 * generated {@code hashCode()} comment. (The superfluous call in {@code PluginWithXjcOptions#getUsage()} has no observable effect; its output is pinned by
 * {@code PluginWithXjcOptionsTest#testUsageIncludingCadgerArguments()}.)
 */
public class MessagesSpellingTest {

    private static List<ResourceBundleEntry> allEntries() {
        final var entries = new ArrayList<ResourceBundleEntry>();
        entries.addAll(List.of(BoilerplatePluginMessages.values()));
        entries.addAll(List.of(ConstructionPluginMessages.values()));
        entries.addAll(List.of(PropertyPluginMessages.values()));
        entries.addAll(List.of(AssignmentPluginMessages.values()));
        entries.addAll(List.of(PluginWithXjcOptionsMessages.values()));
        return entries;
    }

    @Test
    public void testNoDuplicatedArticleInGeneratedComments() {
        assertThat(allEntries()).filteredOn(e -> e.bundle().getString(e.name()).contains("the the")).isEmpty();
        assertThat(BoilerplatePluginMessages.EQUALS_COMMENT.text()).contains("one of the informaticum's XJC plug-ins");
    }

    @Test
    public void testSpellingOfUsageIntroduction() {
        assertThat(PluginWithXjcOptionsMessages.ADDITIONAL_ARGUMENTS_INTRODUCTION.text()).contains("additionally");
    }

    @Test
    public void testSpellingOfMessageKey() {
        assertThat(AssignmentPluginMessages.valueOf("PRIMITIVE_FIELD")).isNotNull();
    }

    @Test
    public void testBalancedJavadocMarkupInHashCodeComment() {
        // the '{@linkplain ...' is closed by a brace, just as within the according implementation note
        assertThat(BoilerplatePluginMessages.HASHCODE_COMMENT.text()).contains("{@linkplain java.lang.Class#hashCode() hash-code of this instance's class} is returned instead.");
        assertThat(BoilerplatePluginMessages.HASHCODE_IMPLNOTE.text()).contains("{@linkplain java.lang.Class#hashCode() hash-code of this instance's class} is returned instead.");
    }

}
