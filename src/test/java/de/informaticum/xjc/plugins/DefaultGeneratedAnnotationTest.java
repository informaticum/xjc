package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.plugins.AdoptAnnotationsPlugin.DEFAULT_GENERATED_ANNOTATION;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Guards the default {@code Generated} annotation of the informaticum's plug-ins: It must equal the annotation XJC itself generates (with {@code -mark-generated} and without
 * {@code -Xann}). XJC does not publish its default, thus the informaticum's plug-ins hard-code it. If an update of XJC (e.g., by an update of the Apache CXF CodeGen Plug-In that
 * serves as the bill-of-materials) changes this default, this test fails and {@link AdoptAnnotationsPlugin#DEFAULT_GENERATED_ANNOTATION} must be adapted.
 */
public class DefaultGeneratedAnnotationTest {

    @Test
    public void testDefaultEqualsTheAnnotationOfXjc() {
        final var result = XjcRunner.forSchema("/xsd/smoke.xsd").args("-p", "smoke", "-mark-generated", "-noDate").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source("smoke/Person.java")).contains("import " + DEFAULT_GENERATED_ANNOTATION + ";").contains("@Generated(value = \"com.sun.tools.xjc.Driver\"");
    }

}
