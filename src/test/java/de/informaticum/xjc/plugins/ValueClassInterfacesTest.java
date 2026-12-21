package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of the fix of a known flaw: With the global binding customisation {@code generateValueClass="false"}, XJC generates an interface (e.g., {@code Order}) and an
 * implementation class (e.g., {@code OrderImpl}) per type. The plug-ins refactored the implementation class only, whereas the interface kept declaring the original methods:
 * The generated code did not compile with {@code -properties-remove-setters} (the interface's setters remained abstract), with {@code -properties-optional-getters} (the return
 * types did not match the interface), and with the combination recommended for final fields. Now, the interface is adapted, too (according to the design decision D-55).
 */
public class ValueClassInterfacesTest {

    private static final String ORDER = "catalogue/valueclass/Order.java";

    private static XjcResult runAndCompile(final String... arguments) {
        final var result = XjcRunner.forSchema("/xsd/valueclass.xsd").args(arguments).run();
        assertThat(result.isSuccessful()).isTrue();
        try (final var compiled = result.compile()) {
            assertThat(compiled).isNotNull();
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
        return result;
    }

    @Test
    public void xjcGeneratesInterfacesAndImplementations() {
        final var result = runAndCompile();
        assertThat(result.source(ORDER)).contains("public interface Order").contains("void setCount(Integer value);");
        assertThat(result.source("catalogue/valueclass/impl/OrderImpl.java")).contains("public class OrderImpl").contains("implements Order");
        // the outline tells both apart: the class reference is the interface, the implementation class differs
        result.outline().getClasses().forEach(c -> assertThat(c.ref.isInterface()).isTrue());
        result.outline().getClasses().forEach(c -> assertThat(c.ref).isNotSameAs(c.implClass));
    }

    @Test
    public void removedSettersAreRemovedFromTheInterface() {
        assertThat(runAndCompile("-informaticum-xjc-properties", "-properties-remove-setters").source(ORDER)).doesNotContain("setCount(").contains("Integer getCount();");
    }

    @Test
    public void optionalGettersAreDeclaredByTheInterface() {
        assertThat(runAndCompile("-informaticum-xjc-properties", "-properties-optional-getters").source(ORDER)).contains("OptionalInt getCount();")
                                                                                                             .contains("Optional<List<String>> getItems();");
    }

    @Test
    public void recommendedFinalFieldsCombinationCompiles() {
        assertThat(runAndCompile("-informaticum-xjc-properties", "-properties-final-fields", "-properties-remove-setters", "-informaticum-xjc-construction",
                                 "-construction-values-constructor").source(ORDER)).doesNotContain("setCount(");
    }

    @Test
    public void unaffectedOptionsCompile() {
        runAndCompile("-informaticum-xjc-properties", "-properties-adopt-getters", "-general-defensive-copies");
        runAndCompile("-informaticum-xjc-properties", "-properties-final-getters", "-properties-final-setters");
        runAndCompile("-informaticum-xjc-construction", "-construction-copy-constructor", "-construction-clone", "-construction-builder", "-general-defensive-copies");
        runAndCompile("-informaticum-xjc-boilerplate", "-boilerplate-equals", "-boilerplate-hashCode", "-boilerplate-toString");
    }

}
