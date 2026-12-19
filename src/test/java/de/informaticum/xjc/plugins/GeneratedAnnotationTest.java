package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * With {@code -mark-generated}, the informaticum's plug-ins annotate their generated code with the same {@code Generated} annotation as XJC itself (see
 * {@link DefaultGeneratedAnnotationTest}). Thus, the generated code compiles without any further annotation API.
 */
public class GeneratedAnnotationTest {

    @Test
    public void testPluginsUseTheSameGeneratedAnnotationAsXjc()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/collections.xsd").args("-mark-generated", "-noDate", "-informaticum-xjc-boilerplate", "-boilerplate-toString").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source("catalogue/collections/Item.java")).contains("import javax.annotation.Generated;")
                                                                    .contains("@Generated(value = \"com.sun.tools.xjc.Driver\"")
                                                                    .contains("@Generated(value = \"de.informaticum.xjc.plugins.BoilerplatePlugin\"")
                                                                    .doesNotContain("jakarta.annotation.Generated");
        try (final var compiled = result.compile()) {
            assertThat(compiled.loadClass("catalogue.collections.Item")).isNotNull();
        }
    }

}
