package de.informaticum.xjc.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import java.util.List;
import org.junit.Test;
import com.sun.tools.xjc.BadCommandLineException;
import com.sun.tools.xjc.Options;

public class CommandLineArgumentTest {

    private static final Options OPTIONS = new Options();

    @Test
    public void testArgumentNameIsPrefixedWithDash() {
        assertThat(new CommandLineArgument("foo", "Foo.").getArgument()).isEqualTo("-foo");
        assertThat(new CommandLineArgument("-foo", "Foo.").getArgument()).isEqualTo("-foo");
        assertThat(new CommandLineArgument("foo", "Foo.")).hasToString("-foo");
        assertThat(new CommandLineArgument("foo", "Foo.").getDescription()).isEqualTo("Foo.");
    }

    @Test
    public void testNullValuesAreRejected() {
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> new CommandLineArgument(null, "Foo."));
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> new CommandLineArgument("foo", null));
    }

    @Test
    public void testInitiallyInactive() {
        final var argument = new CommandLineArgument("foo", "Foo.", "p1", "p2");
        assertThat(argument.isActivated()).isFalse();
        assertThat(argument.getParameters()).containsExactly("p1", "p2");
        assertThat(argument.getParameterValues()).containsExactly(null, null);
    }

    @Test
    public void testParseArgumentWithoutParameters()
    throws Exception {
        final var argument = new CommandLineArgument("foo", "Foo.");
        assertThat(argument.parseArgument(OPTIONS, new String[] { "-x", "-foo", "-y" }, 1)).isEqualTo(1);
        assertThat(argument.isActivated()).isTrue();
        assertThat(argument.getParameters()).isEmpty();
        assertThat(argument.getParameterValues()).isEmpty();
    }

    @Test
    public void testParseArgumentWithParameters()
    throws Exception {
        final var argument = new CommandLineArgument("foo", "Foo.", List.of("p1", "p2"));
        assertThat(argument.parseArgument(OPTIONS, new String[] { "-foo", "v1", "v2", "-y" }, 0)).isEqualTo(3);
        assertThat(argument.isActivated()).isTrue();
        assertThat(argument.getParameterValues()).containsExactly("v1", "v2");
    }

    @Test
    public void testParseArgumentWithMissingParameter() {
        final var argument = new CommandLineArgument("foo", "Foo.", "p1", "p2");
        assertThatExceptionOfType(BadCommandLineException.class).isThrownBy(() -> argument.parseArgument(OPTIONS, new String[] { "-foo", "v1" }, 0));
    }

    @Test
    public void testParseArgumentOfOtherArgumentIsRejected() {
        final var argument = new CommandLineArgument("foo", "Foo.");
        assertThatExceptionOfType(AssertionError.class).isThrownBy(() -> argument.parseArgument(OPTIONS, new String[] { "-bar" }, 0));
        assertThat(argument.isActivated()).isFalse();
    }

    @Test
    public void testActivatesOnlyIfActivatedItself()
    throws Exception {
        final var trigger = new CommandLineArgument("trigger", "Trigger.");
        final var affected = new CommandLineArgument("affected", "Affected.");
        trigger.activates(affected);
        assertThat(affected.isActivated()).isFalse();
        trigger.parseArgument(OPTIONS, new String[] { "-trigger" }, 0);
        trigger.activates(affected);
        assertThat(affected.isActivated()).isTrue();
    }

    @Test
    public void testDeactivatesOnlyIfActivatedItself()
    throws Exception {
        final var trigger = new CommandLineArgument("trigger", "Trigger.");
        final var affected = new CommandLineArgument("affected", "Affected.");
        affected.parseArgument(OPTIONS, new String[] { "-affected" }, 0);
        trigger.deactivates(affected);
        assertThat(affected.isActivated()).isTrue();
        trigger.parseArgument(OPTIONS, new String[] { "-trigger" }, 0);
        trigger.deactivates(affected);
        assertThat(affected.isActivated()).isFalse();
    }

}
