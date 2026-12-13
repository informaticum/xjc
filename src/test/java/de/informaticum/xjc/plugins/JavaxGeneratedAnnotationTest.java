package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of a known flaw: With {@code -mark-generated}, the informaticum's plug-ins annotate their generated code with the legacy {@code javax.annotation.Generated}, whereas XJC
 * itself (JAXB 3+/Jakarta) uses {@code jakarta.annotation.Generated}. In a Jakarta context (e.g., CXF 4) without the legacy {@code javax.annotation-api}, the generated code
 * does not compile.
 * <p>
 * This test is green as long as the bug exists. When fixing it, it must be rewritten to prove that the plug-ins use the same annotation as XJC and that the code compiles.
 */
public class JavaxGeneratedAnnotationTest {

    @Test
    public void pluginsUseJavaxGeneratedWhereasXjcUsesJakartaGenerated() {
        final var result = XjcRunner.forSchema("/xsd/collections.xsd").args("-informaticum-xjc-boilerplate", "-boilerplate-toString", "-mark-generated", "-noDate").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source("catalogue/collections/Item.java")).contains("@jakarta.annotation.Generated(value = \"com.sun.tools.xjc.Driver\"")
                                                                    .contains("@javax.annotation.Generated(value = \"de.informaticum.xjc.plugins.BoilerplatePlugin\"");
        assertThatExceptionOfType(AssertionError.class).isThrownBy(result::compile).withMessageContaining("[compiler.err.cant.resolve.location]")
                                                                                     .withMessageContaining("javax.annotation");
    }

}
