package de.informaticum.xjc.api;

import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;

public class BarTest {

    @Test
    public void testUsage()
    throws Exception {
        final var plugin = new FooPlugin();
        // System.out.println(plugin.getUsage());
        assertThat(plugin.getUsage()).hasToString(format("  -foo :  Some foo information.%n  -a  :  Some a information. Default: a%n  -bb :  Some bb information. Default: bb%n"));
    }

}
