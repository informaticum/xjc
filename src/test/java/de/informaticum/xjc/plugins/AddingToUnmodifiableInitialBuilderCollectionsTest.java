package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.testing.GeneratedCode.call;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import java.util.List;
import org.junit.Test;
import de.informaticum.xjc.testing.GeneratedCode;

/**
 * Proof of a known flaw: With {@code -general-initialise-collections} and {@code -general-unmodifiable-collections}, a fresh builder initialises each collection field with an
 * unmodifiable empty collection ({@code java.util.Collections.emptyList()}). Its adders, however, only check for {@code null} before adding to that collection. Thus, the first
 * adder of a fresh builder fails. Only after a wither (which stores a modifiable copy) the adder works.
 * <p>
 * This test is green as long as the flaw exists. When fixing it, it must be rewritten to prove that the adder of a fresh builder works.
 */
public class AddingToUnmodifiableInitialBuilderCollectionsTest {

    private static final String COLLECTIONS = "catalogue.collections.Collections";

    @Test
    public void testAdderOfFreshBuilderFails() {
        final var code = GeneratedCode.of("construction-all");
        final var builder = call(code.type(COLLECTIONS), "builder");
        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(() -> call(builder, "addOptionalStrings", "a"));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testAdderAfterWitherWorks() {
        final var code = GeneratedCode.of("construction-all");
        final var builder = call(code.type(COLLECTIONS), "builder");
        call(builder, "withOptionalStrings", List.of("a"));
        call(builder, "addOptionalStrings", "b");
        assertThat((List<String>) call(call(builder, "build"), "getOptionalStrings")).containsExactly("a", "b");
    }

}
