package de.informaticum.xjc.plugins;

import static java.util.stream.Collectors.joining;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of the fix of a known flaw: Some links within the generated Javadoc were broken: The links to the original getter method had doubled parentheses (e.g.,
 * {@code #getXyz()()}), and the link to the field of a collection setter had a placeholder that had not been replaced.
 */
public class JavadocLinksTest {

    private static String generatedSources() {
        return XjcRunner.forSchema("/xsd/collections.xsd")
                        .args("-informaticum-xjc-properties", "-properties-optional-getters", "-properties-optional-ordefault", "-properties-collection-setters")
                        .run().sources().values().stream().collect(joining());
    }

    @Test
    public void testLinks() {
        assertThat(generatedSources()).contains("{@linkplain catalogue.collections.Collections#getOptionalStrings() original getter method}").doesNotContain("()()")
                                      .contains("<p>Sets the value of {@link catalogue.collections.Collections#optionalStrings optionalStrings}.</p>").doesNotContainPattern("\\{\\d\\}");
    }

}
