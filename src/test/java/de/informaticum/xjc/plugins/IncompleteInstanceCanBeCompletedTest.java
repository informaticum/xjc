package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of the intended behaviour: An incomplete instance (e.g., unmarshalled from an invalid document) can be completed by its builder and by the "wither"-methods, since
 * {@code toBuilder()} does not check the values it adopts. But the result is always checked, i.e., {@code build()} rejects each missing required value. In contrast, the copy
 * constructor directly creates the result, and so it rejects an incomplete blueprint.
 */
public class IncompleteInstanceCanBeCompletedTest {

    private static XjcRunner.XjcResult run() {
        final var result = XjcRunner.forSchema("/xsd/readme-example.xsd").args("-p", "example", "-informaticum-xjc-construction", "-construction-builder", "-construction-instance-withers",
                                                                             "-construction-additional-instance-withers", "-construction-copy-constructor").run();
        assertThat(result.isSuccessful()).isTrue();
        return result;
    }

    @Test
    public void testMissingRequiredValueCanBeAdded()
    throws Exception {
        try (final var classes = run().compile()) {
            final var type = classes.loadClass("example.Person");
            final var incomplete = type.getConstructor().newInstance();
            type.getMethod("setEmail", String.class).invoke(incomplete, "max@example.org");
            // directly by the instance ...
            final var completed = type.getMethod("withName", String.class).invoke(incomplete, "Max");
            assertThat(type.getMethod("getName").invoke(completed)).isEqualTo("Max");
            assertThat(type.getMethod("getEmail").invoke(completed)).isEqualTo("max@example.org");
            assertThat(type.getMethod("getName").invoke(incomplete)).isNull();
            // ... as well as by the builder
            final var builder = type.getMethod("toBuilder").invoke(incomplete);
            builder.getClass().getMethod("withName", String.class).invoke(builder, "Max");
            assertThat(type.getMethod("getName").invoke(builder.getClass().getMethod("build").invoke(builder))).isEqualTo("Max");
        }
    }

    @Test
    public void testResultIsStillChecked()
    throws Exception {
        try (final var classes = run().compile()) {
            final var type = classes.loadClass("example.Person");
            final var incomplete = type.getConstructor().newInstance();
            for (final var method : new String[] { "withEmail", "withAdditionalNicknames", "withoutSpecificNicknames" }) {
                assertThatThrownBy(() -> type.getMethod(method, String.class).invoke(incomplete, "x")).as(method).hasRootCauseInstanceOf(IllegalArgumentException.class)
                                                                                                      .hasRootCauseMessage("Required field 'name' cannot be assigned to null!");
            }
            final var builder = type.getMethod("toBuilder").invoke(incomplete);
            assertThatThrownBy(() -> builder.getClass().getMethod("build").invoke(builder)).hasRootCauseInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> type.getMethod("withName", String.class).invoke(incomplete, (Object) null)).hasRootCauseInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> type.getConstructor(type).newInstance(incomplete)).as("copy constructor").hasRootCauseInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test
    public void testOnlyBuildDeclaresTheException() {
        final var source = run().source("example/Person.java");
        assertThat(source).containsPattern("public Person\\.Builder toBuilder\\(\\) \\{").containsPattern("public Person build\\(\\)\\s+throws IllegalArgumentException");
    }

}
