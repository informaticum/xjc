package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of a known flaw: XJC offers each unknown command line argument to all plug-ins, activated or not. Thus, a plug-in argument (e.g., {@code -properties-final-fields}) is
 * accepted even if the according plug-in has not been activated (e.g., by {@code -informaticum-xjc-properties}). Then, XJC does not report an unrecognised parameter, but the
 * argument has no effect at all, since only activated plug-ins run -- the argument is silently ignored.
 * <p>
 * This test is green as long as the flaw exists. When fixing it, it must be rewritten to prove that such an argument is reported (e.g., as a warning or an error).
 */
public class ArgumentOfInactivePluginTest {

    private static final String FIELDS = "catalogue/fields/Fields.java";

    @Test
    public void testArgumentOfInactivePluginIsSilentlyIgnored() {
        final var result = XjcRunner.forSchema("/xsd/fields.xsd").args("-properties-final-fields").run();
        // the argument is accepted, without any error or warning ...
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.errors()).isEmpty();
        assertThat(result.warnings()).isEmpty();
        // ... but it has no effect
        assertThat(result.source(FIELDS)).contains("protected String requiredString;").doesNotContain("protected final String requiredString;");
    }

    @Test
    public void testArgumentOfActivatedPluginTakesEffect() {
        final var result = XjcRunner.forSchema("/xsd/fields.xsd").args("-informaticum-xjc-properties", "-properties-final-fields").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source(FIELDS)).contains("protected final String requiredString;");
    }

}
