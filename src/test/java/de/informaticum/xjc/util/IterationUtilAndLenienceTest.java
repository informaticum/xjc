package de.informaticum.xjc.util;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;
import java.util.stream.StreamSupport;
import org.junit.Test;

public class IterationUtilAndLenienceTest {

    @Test
    public void testIterationUtil() {
        final var values = List.of("a", "b", "c");
        assertThat(IterationUtil.listOf(values)).containsExactly("a", "b", "c").isNotSameAs(values);
        assertThat(IterationUtil.listOf(values.iterator())).containsExactly("a", "b", "c");
        assertThat(IterationUtil.iterableOf(values.iterator())).containsExactly("a", "b", "c");
        // checks spliteratorOf(...) directly, hence plain StreamSupport instead of IterationUtil.streamOf(...)
        assertThat(StreamSupport.stream(IterationUtil.spliteratorOf(values.iterator()), false)).containsExactly("a", "b", "c");
        assertThat(IterationUtil.streamOf(values)).containsExactly("a", "b", "c");
        assertThat(IterationUtil.streamOf(values.iterator())).containsExactly("a", "b", "c");
        assertThat(IterationUtil.listOf(List.of())).isEmpty();
    }

    @Test
    public void testLenienceIsDisabledByDefault() {
        // the lenience mode is controlled by the system property at class initialisation (not switchable within this JVM)
        assertThat(System.getProperty("informaticum.xjc.lenience")).isNull();
        assertThat(Lenience.LENIENT).isFalse();
        assertThat(Lenience.LENIENT_BREAKPOINT_MESSAGE).contains("informaticum.xjc.lenience");
    }

}
