package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of a known flaw: With a global binding customisation {@code collectionType} other than {@code java.util.ArrayList} (here: {@code java.util.Vector}), XJC initialises
 * the collection field at its declaration (e.g., {@code protected List<String> values = new Vector<String>();}). With {@code -properties-final-fields}, any further
 * assignment of that field does not compile -- even within the combination recommended for final fields ({@code -properties-remove-setters} and a constructor of the
 * construction plug-in).
 * <p>
 * This test is green as long as the bug exists. When fixing it, it must be rewritten to prove that the generated code compiles.
 */
public class EagerCollectionOfFinalFieldTest {

    private static final String CUSTOMISED = "catalogue/globalbindings/Customised.java";

    private static XjcResult run(final String constructor) {
        final var result = XjcRunner.forSchema("/xsd/globalbindings.xsd").args("-informaticum-xjc-properties", "-properties-final-fields", "-properties-remove-setters",
                                                                               "-informaticum-xjc-construction", constructor).run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source(CUSTOMISED)).contains("protected final List<String> values = new Vector<String>();");
        return result;
    }

    private static void assertFinalFieldAssignmentFails(final XjcResult result) {
        final var failure = catchThrowableOfType(() -> {
            try (final var compiled = result.compile()) {
                assertThat(compiled).isNotNull();
            } catch (final IOException e) {
                throw new UncheckedIOException(e);
            }
        }, AssertionError.class);
        assertThat(failure).isNotNull();
        assertThat(failure.getMessage()).contains("[compiler.err.cant.assign.val.to.var]").contains("Customised.java");
    }

    @Test
    public void defaultConstructorAssignsEagerlyInitialisedFinalField() {
        final var result = run("-construction-default-constructor");
        assertThat(result.source(CUSTOMISED)).contains("this.values = null;");
        assertFinalFieldAssignmentFails(result);
    }

    @Test
    public void valuesConstructorAssignsEagerlyInitialisedFinalField() {
        final var result = run("-construction-values-constructor");
        assertThat(result.source(CUSTOMISED)).contains("this.values = values;");
        assertFinalFieldAssignmentFails(result);
    }

    @Test
    public void defaultCollectionTypeIsInitialisedLazily() {
        final var result = XjcRunner.forSchema("/xsd/collections.xsd").args("-informaticum-xjc-properties", "-properties-final-fields", "-properties-remove-setters",
                                                                            "-informaticum-xjc-construction", "-construction-values-constructor").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.sources().values()).noneMatch(s -> s.contains("= new ArrayList"));
        try (final var compiled = result.compile()) {
            assertThat(compiled).isNotNull();
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

}
