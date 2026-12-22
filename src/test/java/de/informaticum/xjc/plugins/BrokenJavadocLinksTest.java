package de.informaticum.xjc.plugins;

import static java.util.stream.Collectors.joining;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of a known flaw: Some links within the generated Javadoc are broken: The links to the original getter method have doubled parentheses (e.g., {@code #getXyz()()}),
 * and the link to the field of a collection setter has a placeholder that has not been replaced.
 */
public class BrokenJavadocLinksTest {

    private static String generatedSources() {
        return XjcRunner.forSchema("/xsd/collections.xsd")
                        .args("-informaticum-xjc-properties", "-properties-optional-getters", "-properties-optional-ordefault", "-properties-collection-setters")
                        .run().sources().values().stream().collect(joining());
    }

    @Test
    public void testLinks() {
        assertThat(generatedSources()).contains("#getOptionalStrings()() original getter method}").contains("{@link optionalStrings#{1} {1}}");
    }

}
