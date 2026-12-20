package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.testing.XjcRunner.classOutline;
import static java.util.Arrays.stream;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of a known flaw: With the global binding customisation {@code generateValueClass="false"}, XJC declares a property field of a generated type with the implementation
 * type (e.g., {@code protected BaseImpl parent;}), but the getter and setter with the exposed type (e.g., {@code Base getParent()}, {@code setParent(Base value)}). The getter
 * and setter lookups of the plug-ins expect the field's type, fail by an assertion, and abort the whole XJC run as soon as an option needs them.
 * <p>
 * This test is green as long as the bug exists. When fixing it, it must be rewritten to prove that these options succeed (and the generated code compiles).
 */
public class ImplementationTypedFieldTest {

    private static final String ORDER_IMPL = "catalogue/valueclassreference/impl/OrderImpl.java";

    private static XjcResult run(final String... arguments) {
        return XjcRunner.forSchema("/xsd/valueclass-reference.xsd").args(arguments).run();
    }

    private static void assertAbortedWithin(final XjcResult result, final String methodName) {
        assertThat(result.isSuccessful()).isFalse();
        assertThat(result.sources()).isEmpty();
        assertThat(result.errors()).hasSize(1);
        Throwable root = result.errors().get(0);
        while (root.getCause() != null) {
            root = root.getCause();
        }
        assertThat(root).isInstanceOf(AssertionError.class);
        assertThat(stream(root.getStackTrace())).anyMatch(e -> e.getClassName().equals("de.informaticum.xjc.util.OutlineAnalysis") && e.getMethodName().equals(methodName));
    }

    private static void assertCompiles(final XjcResult result) {
        assertThat(result.isSuccessful()).isTrue();
        try (final var compiled = result.compile()) {
            assertThat(compiled).isNotNull();
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Test
    public void xjcDeclaresFieldWithImplementationTypeButAccessorsWithExposedType() {
        final var result = run();
        assertCompiles(result);
        assertThat(result.source(ORDER_IMPL)).contains("protected BaseImpl parent;").contains("public Base getParent()").contains("public void setParent(Base value)");
        // the outline tells both apart: the field outline's raw type is the exposed type, the declared Java field's type is the implementation type
        final var order = classOutline(result.outline(), "catalogue.valueclassreference.impl.OrderImpl");
        final var parent = stream(order.getDeclaredFields()).filter(f -> f.getPropertyInfo().getName(false).equals("parent")).findFirst().orElseThrow();
        assertThat(parent.getRawType().fullName()).isEqualTo("catalogue.valueclassreference.Base");
        assertThat(order.implClass.fields().get("parent").type().fullName()).isEqualTo("catalogue.valueclassreference.impl.BaseImpl");
    }

    @Test
    public void getterOptionsAbort() {
        assertAbortedWithin(run("-informaticum-xjc-properties", "-properties-final-getters"), "generatedGettersOf");
        assertAbortedWithin(run("-informaticum-xjc-properties", "-properties-adopt-getters"), "generatedGettersOf");
    }

    @Test
    public void setterOptionsAbort() {
        assertAbortedWithin(run("-informaticum-xjc-properties", "-properties-final-setters"), "generatedSettersOf");
        assertAbortedWithin(run("-informaticum-xjc-properties", "-properties-remove-setters"), "generatedSettersOf");
    }

    @Test
    public void unaffectedOptionsCompile() {
        assertCompiles(run("-informaticum-xjc-properties", "-properties-adopt-setters", "-general-defensive-copies"));
        assertCompiles(run("-informaticum-xjc-boilerplate", "-boilerplate-equals", "-boilerplate-hashCode", "-boilerplate-toString"));
        assertCompiles(run("-informaticum-xjc-construction", "-construction-values-constructor", "-construction-copy-constructor", "-construction-clone", "-construction-builder",
                           "-general-defensive-copies"));
    }

}
