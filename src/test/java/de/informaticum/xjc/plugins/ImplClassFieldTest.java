package de.informaticum.xjc.plugins;

import static java.util.Arrays.stream;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of a known flaw: With the class customisation {@code <jaxb:class implClass="…"/>} (even without any global binding customisation), XJC declares a property field of
 * that type with the user-written implementation class (e.g., {@code protected MyCustomerImpl customer;}), but the getter and setter with the generated class (e.g.,
 * {@code Customer getCustomer()}, {@code setCustomer(Customer value)}). The getter and setter lookups of the plug-ins expect the field's type, fail by an assertion, and abort the
 * whole XJC run -- the same flaw as with {@code generateValueClass="false"} (see {@link ImplementationTypedFieldTest}).
 * <p>
 * This test is green as long as the bug exists. When fixing it, it must be rewritten to prove that these options succeed.
 */
public class ImplClassFieldTest {

    private static XjcResult run(final String... arguments) {
        return XjcRunner.forSchema("/xsd/implclass.xsd").args(arguments).run();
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

    @Test
    public void xjcDeclaresFieldWithImplementationClassButAccessorsWithGeneratedClass() {
        final var result = run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source("catalogue/implclass/Order.java")).contains("protected MyCustomerImpl customer;")
                                                                   .contains("public Customer getCustomer()")
                                                                   .contains("public void setCustomer(Customer value)")
                                                                   .contains("this.customer = ((MyCustomerImpl) value);");
    }

    @Test
    public void getterAndSetterOptionsAbort() {
        assertAbortedWithin(run("-informaticum-xjc-properties", "-properties-final-getters"), "generatedGettersOf");
        assertAbortedWithin(run("-informaticum-xjc-properties", "-properties-adopt-getters"), "generatedGettersOf");
        assertAbortedWithin(run("-informaticum-xjc-properties", "-properties-final-setters"), "generatedSettersOf");
        assertAbortedWithin(run("-informaticum-xjc-properties", "-properties-remove-setters"), "generatedSettersOf");
    }

}
