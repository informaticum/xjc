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
 * Proof of the textual defects (typos, inconsistent key, unbalanced Javadoc markup) that are visible at runtime. (The superfluous call in {@code PluginWithXjcOptions#getUsage()} has no observable effect; its output is
 * pinned by {@code PluginWithXjcOptionsTest#testUsageIncludingCadgerArguments()}.)
 * <p>
 * This test is green as long as the defects exist. When fixing it, it must be rewritten to prove that the texts are correct.
 */
public class MessagesTest {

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
    public void duplicatedArticleInGeneratedComments() {
        assertThat(allEntries()).filteredOn(e -> e.bundle().getString(e.name()).contains("the the")).hasSizeGreaterThan(20)
                                .contains(BoilerplatePluginMessages.EQUALS_COMMENT, BoilerplatePluginMessages.HASHCODE_COMMENT, BoilerplatePluginMessages.TOSTRING_COMMENT);
    }

    @Test
    public void typoInUsageIntroduction() {
        assertThat(PluginWithXjcOptionsMessages.ADDITIONAL_ARGUMENTS_INTRODUCTION.text()).contains("additionaly");
    }

    @Test
    public void typoInMessageKey() {
        assertThat(AssignmentPluginMessages.valueOf("PRIMITVE_FIELD")).isNotNull();
    }

    @Test
    public void unbalancedJavadocMarkupInHashCodeComment() {
        // the '{@linkplain ...' is closed by a quote instead of a brace
        assertThat(BoilerplatePluginMessages.HASHCODE_COMMENT.text()).contains("{@linkplain java.lang.Class#hashCode() hash-code of this instance's class' is returned instead.");
        // whereas the according implementation note is correct
        assertThat(BoilerplatePluginMessages.HASHCODE_IMPLNOTE.text()).contains("{@linkplain java.lang.Class#hashCode() hash-code of this instance's class} is returned instead.");
    }

}
