package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.Arrays;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of a known gap: A getter that already returns {@code Optional} is not considered by {@code -properties-optional-getters}; an assertion aborts the whole XJC
 * run.
 * <p>
 * The {@code Optional} getter is prepared by a test-only plug-in (see {@link de.informaticum.xjc.testing.PreparationPlugins.OptionalGetter}). This test is green as long as
 * the gap exists. When implementing it, it must be rewritten to prove that such a getter is handled.
 */
public class OptionalGetterNotHandledTest {

    @Test
    public void existingOptionalGetterAbortsXjcRun() {
        final var result = XjcRunner.forSchema("/xsd/fields.xsd")
                                    .args("-test-prepare-optional-getter", "-informaticum-xjc-properties", "-properties-optional-getters").run();
        assertThat(result.isSuccessful()).isFalse();
        assertThat(result.errors()).hasSize(1);
        Throwable root = result.errors().get(0);
        while (root.getCause() != null) {
            root = root.getCause();
        }
        // one of the assertions "the getter is not an Optional method yet" within PropertyPlugin#refactorGetter(...) fails
        assertThat(root).isInstanceOf(AssertionError.class);
        assertThat(Arrays.stream(root.getStackTrace())).anyMatch(e -> e.getClassName().equals("de.informaticum.xjc.plugins.PropertyPlugin")
                                                                      && e.getMethodName().equals("refactorGetter"));
    }

}
