package de.informaticum.xjc.api;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of a known flaw: The activation state of the XJC options is held in static fields and is never reset. Thus, a subsequent XJC run within the same JVM (e.g., several
 * {@code wsdlOption} elements of the CXF Maven plug-in, or several executions of the JAXB Maven plug-in) inherits all options of the previous runs.
 */
public class OptionStateLeakTest {

    private static final String PERSON = "smoke/Person.java";

    private static XjcRunner runner(final String... arguments) {
        return XjcRunner.forSchema("/xsd/smoke.xsd").args("-p", "smoke").args(arguments).keepOptionState();
    }

    @Test
    public void testOptionOfPreviousRun() {
        final var first = runner("-informaticum-xjc-properties", "-properties-remove-setters").run();
        assertThat(first.source(PERSON)).doesNotContain("void set");
        // the subsequent run requests setters, but the option of the first run removes them
        final var second = runner("-informaticum-xjc-properties", "-properties-collection-setters").run();
        assertThat(second.source(PERSON)).doesNotContain("void set");
    }

    @Test
    public void testGeneralOptionOfPreviousRun() {
        final var arguments = new String[] { "-informaticum-xjc-construction", "-construction-values-constructor" };
        runner(arguments).args("-general-defensive-copies").run();
        // the subsequent run does not request any copies
        assertThat(runner(arguments).run().source(PERSON)).contains("new ArrayList<>(nickname)");
    }

    @Test
    public void testAdoptedOptionOfPreviousRun() {
        final var arguments = new String[] { "-informaticum-xjc-boilerplate", "-boilerplate-toString" };
        runner("-mark-generated", "-noDate").args(arguments).run();
        // the subsequent run does not request any annotation
        assertThat(runner(arguments).run().source(PERSON)).contains("@Generated(value = \"de.informaticum.xjc.plugins.BoilerplatePlugin\"");
    }

    @Test
    public void testOptionOfInterleavedRun() {
        final var first = runner("-informaticum-xjc-properties", "-properties-remove-setters").parse();
        final var second = runner("-informaticum-xjc-properties", "-properties-collection-setters").parse();
        assertThat(XjcRunner.generate(first).source(PERSON)).doesNotContain("void set");
        assertThat(XjcRunner.generate(second).source(PERSON)).doesNotContain("void set");
    }

}
