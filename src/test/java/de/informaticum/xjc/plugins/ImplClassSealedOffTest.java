package de.informaticum.xjc.plugins;

import static java.util.stream.Collectors.toSet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of a known flaw: The options that seal a generated class off against sub-classes do not go together with a user-written implementation class (class customisation
 * {@code <jaxb:class implClass="…"/>}), which extends the generated class and often exists to override its getters and setters: With {@code -properties-final-getters} resp.
 * {@code -properties-final-setters}, it cannot override these methods anymore, and with {@code -properties-private-fields}, it cannot access the fields anymore. The generated code
 * itself is fine, but the user-written class does not compile.
 * <p>
 * This test is green as long as the bug exists. When fixing it, it must be rewritten to prove the intended outcome.
 */
public class ImplClassSealedOffTest {

    private static final Pattern DIAGNOSTIC_CODE = Pattern.compile("\\[(compiler\\.err\\.[^\\]]+)\\] [^\\n]*MyCustomerImpl\\.java");

    private static final String USER_WRITTEN_CLASS = "catalogue/implclass/MyCustomerImpl.java";

    private static final String OVERRIDING_GETTER = String.join("\n",
        "package catalogue.implclass;",
        "public class MyCustomerImpl extends Customer {",
        "    @Override public String getName() { return \"my \" + super.getName(); }",
        "}");

    private static final String OVERRIDING_SETTER = String.join("\n",
        "package catalogue.implclass;",
        "public class MyCustomerImpl extends Customer {",
        "    @Override public void setName(final String value) { super.setName(value.trim()); }",
        "}");

    private static final String ACCESSING_FIELD = String.join("\n",
        "package catalogue.implclass;",
        "public class MyCustomerImpl extends Customer {",
        "    public boolean hasName() { return this.name != null; }",
        "}");

    private static XjcResult run(final String... arguments) {
        final var result = XjcRunner.forSchema("/xsd/implclass.xsd").args(arguments).run();
        assertThat(result.isSuccessful()).isTrue();
        return result;
    }

    private static void assertCompiles(final XjcResult result, final String userWrittenClass) {
        try (final var compiled = result.compile(Map.of(USER_WRITTEN_CLASS, userWrittenClass))) {
            assertThat(compiled).isNotNull();
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Set<String> userWrittenClassErrors(final XjcResult result, final String userWrittenClass) {
        final var failure = catchThrowableOfType(() -> assertCompiles(result, userWrittenClass), AssertionError.class);
        assertThat(failure).isNotNull();
        return DIAGNOSTIC_CODE.matcher(failure.getMessage()).results().map(m -> m.group(1)).collect(toSet());
    }

    @Test
    public void userWrittenClassCompilesWithoutTheseOptions() {
        final var result = run("-informaticum-xjc-properties", "-properties-adopt-getters");
        assertCompiles(result, OVERRIDING_GETTER);
        assertCompiles(result, OVERRIDING_SETTER);
        assertCompiles(result, ACCESSING_FIELD);
    }

    @Test
    public void finalGettersCannotBeOverridden() {
        assertThat(userWrittenClassErrors(run("-informaticum-xjc-properties", "-properties-final-getters"), OVERRIDING_GETTER))
            .containsExactly("compiler.err.override.meth");
    }

    @Test
    public void finalSettersCannotBeOverridden() {
        assertThat(userWrittenClassErrors(run("-informaticum-xjc-properties", "-properties-final-setters"), OVERRIDING_SETTER))
            .containsExactly("compiler.err.override.meth");
    }

    @Test
    public void privateFieldsCannotBeAccessed() {
        assertThat(userWrittenClassErrors(run("-informaticum-xjc-properties", "-properties-private-fields"), ACCESSING_FIELD))
            .containsExactly("compiler.err.report.access");
    }

}
