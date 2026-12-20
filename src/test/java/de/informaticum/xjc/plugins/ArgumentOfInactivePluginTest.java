package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of the intended behaviour: XJC offers each unknown command line argument to all plug-ins, activated or not. Thus, a plug-in argument (e.g.,
 * {@code -properties-final-fields}) is accepted even if the according plug-in has not been activated (e.g., by {@code -informaticum-xjc-properties}). Then, XJC does not report
 * an unrecognised parameter, but the argument has no effect at all, since only activated plug-ins run -- the argument is silently ignored.
 * <p>
 * Such an argument is a misuse by the user, which is deliberately not reported: If no plug-in of the informaticum is activated, XJC does not call any of their methods after
 * parsing the command line. Further, the static activation state of the options may stem from a previous run within the same JVM, which would result in false alarms.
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
