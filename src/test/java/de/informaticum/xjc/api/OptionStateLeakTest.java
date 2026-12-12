package de.informaticum.xjc.api;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of a known flaw: The informaticum's plug-ins keep the activation state of their XJC options in static fields, which are never reset. Thus, within the same JVM (e.g.,
 * multiple executions of the CXF {@code wsdl2java} goal within one Maven build), an XJC run inherits the options activated by any previous run.
 * <p>
 * This test is green as long as the bug exists. When fixing it, it must be rewritten to prove that a subsequent run is not affected by a previous run.
 */
public class OptionStateLeakTest {

    private static final String SMOKE = "/xsd/smoke.xsd";

    @Test
    public void optionOfPreviousRunLeaksIntoSubsequentRun() {
        final var first = XjcRunner.forSchema(SMOKE).args("-p", "smoke", "-informaticum-xjc-boilerplate", "-boilerplate-toString").run();
        assertThat(first.source("smoke/Person.java")).contains("public String toString()");
        // the subsequent run does not request "-boilerplate-toString" ...
        final var second = XjcRunner.forSchema(SMOKE).args("-p", "smoke", "-informaticum-xjc-boilerplate").keepOptionState().run();
        // ... but nevertheless gets a toString() method
        assertThat(second.source("smoke/Person.java")).contains("public String toString()");
    }

}
