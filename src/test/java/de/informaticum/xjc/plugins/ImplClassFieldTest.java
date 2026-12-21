package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of the fix of a known flaw: With the class customisation {@code <jaxb:class implClass="…"/>} (even without any global binding customisation), XJC declares a property
 * field of that type with the user-written implementation class (e.g., {@code protected MyCustomerImpl customer;}), but the getter and setter with the generated class (e.g.,
 * {@code Customer getCustomer()}, {@code setCustomer(Customer value)}). The getter and setter lookups of the plug-ins expected the field's type, failed by an assertion, and
 * aborted the whole XJC run -- the same flaw as with {@code generateValueClass="false"} (see {@link ImplementationTypedFieldTest}). Now, they also consider the exposed type,
 * and these options succeed. (Since the user-written class does not exist here, the generated code is checked but not compiled.)
 */
public class ImplClassFieldTest {

    private static final String ORDER = "catalogue/implclass/Order.java";

    private static XjcResult run(final String... arguments) {
        final var result = XjcRunner.forSchema("/xsd/implclass.xsd").args(arguments).run();
        assertThat(result.errors()).isEmpty();
        assertThat(result.isSuccessful()).isTrue();
        return result;
    }

    @Test
    public void xjcDeclaresFieldWithImplementationClassButAccessorsWithGeneratedClass() {
        assertThat(run().source(ORDER)).contains("protected MyCustomerImpl customer;")
                                       .contains("public Customer getCustomer()")
                                       .contains("public void setCustomer(Customer value)")
                                       .contains("this.customer = ((MyCustomerImpl) value);");
    }

    @Test
    public void getterOptionsSucceed() {
        assertThat(run("-informaticum-xjc-properties", "-properties-final-getters").source(ORDER)).contains("public final Customer getCustomer()");
        assertThat(run("-informaticum-xjc-properties", "-properties-adopt-getters").source(ORDER)).contains("public Customer getCustomer()");
    }

    @Test
    public void setterOptionsSucceed() {
        assertThat(run("-informaticum-xjc-properties", "-properties-final-setters").source(ORDER)).contains("public final void setCustomer(Customer value)")
                                                                                                    .contains("this.customer = ((MyCustomerImpl) value);");
        assertThat(run("-informaticum-xjc-properties", "-properties-remove-setters").source(ORDER)).doesNotContain("setCustomer(");
    }

}
