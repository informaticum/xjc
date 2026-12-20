package de.informaticum.xjc.plugins;

import static java.util.stream.Collectors.toSet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of a known flaw: With the global binding customisation {@code generateValueClass="false"}, XJC generates an interface (e.g., {@code Order}) and an implementation class
 * (e.g., {@code OrderImpl}) per type. The plug-ins refactor the implementation class only, whereas the interface keeps declaring the original methods. Thus, the generated code
 * does not compile with {@code -properties-remove-setters} (the interface's setters remain abstract), with {@code -properties-optional-getters} (the return types do not match
 * the interface), and with the combination recommended for final fields.
 * <p>
 * This test is green as long as the bug exists. When fixing it, it must be rewritten to prove that the generated code compiles.
 */
public class ValueClassInterfacesTest {

    private static final Pattern DIAGNOSTIC_CODE = Pattern.compile("\\[(compiler\\.err\\.[^\\]]+)\\]");

    private static XjcResult run(final String... arguments) {
        final var result = XjcRunner.forSchema("/xsd/valueclass.xsd").args(arguments).run();
        assertThat(result.isSuccessful()).isTrue();
        return result;
    }

    private static void assertCompiles(final XjcResult result) {
        try (final var compiled = result.compile()) {
            assertThat(compiled).isNotNull();
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Set<String> compilerErrors(final XjcResult result) {
        final var failure = catchThrowableOfType(() -> assertCompiles(result), AssertionError.class);
        assertThat(failure).isNotNull();
        return DIAGNOSTIC_CODE.matcher(failure.getMessage()).results().map(m -> m.group(1)).collect(toSet());
    }

    @Test
    public void xjcGeneratesInterfacesAndImplementations() {
        final var result = run();
        assertCompiles(result);
        assertThat(result.source("catalogue/valueclass/Order.java")).contains("public interface Order").contains("void setCount(Integer value);");
        assertThat(result.source("catalogue/valueclass/impl/OrderImpl.java")).contains("public class OrderImpl").contains("implements Order");
        // the outline tells both apart: the class reference is the interface, the implementation class differs
        result.outline().getClasses().forEach(c -> assertThat(c.ref.isInterface()).isTrue());
        result.outline().getClasses().forEach(c -> assertThat(c.ref).isNotSameAs(c.implClass));
    }

    @Test
    public void removedSettersRemainAbstractInTheInterface() {
        final var result = run("-informaticum-xjc-properties", "-properties-remove-setters");
        assertThat(result.source("catalogue/valueclass/Order.java")).contains("void setCount(Integer value);");
        assertThat(compilerErrors(result)).containsExactly("compiler.err.does.not.override.abstract");
    }

    @Test
    public void optionalGettersDoNotMatchTheInterface() {
        final var result = run("-informaticum-xjc-properties", "-properties-optional-getters");
        assertThat(result.source("catalogue/valueclass/Order.java")).contains("Integer getCount();");
        assertThat(compilerErrors(result)).contains("compiler.err.override.incompatible.ret");
    }

    @Test
    public void recommendedFinalFieldsCombinationFails() {
        final var result = run("-informaticum-xjc-properties", "-properties-final-fields", "-properties-remove-setters", "-informaticum-xjc-construction",
                               "-construction-values-constructor");
        assertThat(compilerErrors(result)).containsExactly("compiler.err.does.not.override.abstract");
    }

    @Test
    public void unaffectedOptionsCompile() {
        assertCompiles(run("-informaticum-xjc-properties", "-properties-collection-setters"));
        assertCompiles(run("-informaticum-xjc-properties", "-properties-adopt-getters", "-general-defensive-copies"));
        assertCompiles(run("-informaticum-xjc-construction", "-construction-copy-constructor", "-construction-clone", "-construction-builder", "-general-defensive-copies"));
        assertCompiles(run("-informaticum-xjc-boilerplate", "-boilerplate-equals", "-boilerplate-hashCode", "-boilerplate-toString"));
    }

}
