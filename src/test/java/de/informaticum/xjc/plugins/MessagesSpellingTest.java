package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.api.i18n.PluginWithXjcOptionsMessages;
import de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages;
import de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages;

/**
 * Pins the spelling of texts that are visible at runtime: the comments of generated annotations, the usage introduction, the message keys, and the Javadoc markup within the
 * generated {@code hashCode()} comment. (The superfluous call in {@code PluginWithXjcOptions#getUsage()} has no observable effect; its output is pinned by
 * {@code PluginWithXjcOptionsTest#testUsageIncludingCadgerArguments()}.)
 */
public class MessagesSpellingTest {

    @Test
    public void testNoDuplicatedArticleInGeneratedComments() {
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
    public void testNoJavadocMarkupInHashCodeComment() {
        // the comment of an annotation is plain text
        assertThat(BoilerplatePluginMessages.HASHCODE_COMMENT.text()).contains("the hash-code of this instance's class is returned instead.").doesNotContain("{@");
    }

}
