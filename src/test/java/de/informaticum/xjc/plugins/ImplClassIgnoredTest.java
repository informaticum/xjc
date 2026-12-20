package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of a known flaw: The plug-ins ignore the class customisation {@code <jaxb:class implClass="…"/>}, by which XJC uses a user-written implementation class (e.g.,
 * {@code MyCustomerImpl}) as the only implementation of a generated type (e.g., {@code Customer}): The object factory creates it, but the builder's {@code build()} (and so the
 * factory withers) creates the generated class instead, and the options on the default factories hide resp. remove the only factory method that creates the user-written class.
 * (Since the user-written class does not exist here, the generated code is checked but not compiled.)
 * <p>
 * This test is green as long as the bug exists. When fixing it, it must be rewritten to prove the intended outcome.
 */
public class ImplClassIgnoredTest {

    private static final String CUSTOMER = "catalogue/implclass/Customer.java";

    private static final String OBJECT_FACTORY = "catalogue/implclass/ObjectFactory.java";

    private static XjcResult run(final String... arguments) {
        final var result = XjcRunner.forSchema("/xsd/implclass.xsd").args(arguments).run();
        assertThat(result.isSuccessful()).isTrue();
        return result;
    }

    @Test
    public void xjcFactoryCreatesUserWrittenClass() {
        assertThat(run().source(OBJECT_FACTORY)).contains("public Customer createCustomer()").contains("return new MyCustomerImpl();");
    }

    @Test
    public void builderCreatesGeneratedClass() {
        final var source = run("-informaticum-xjc-construction", "-construction-builder", "-construction-factory-withers").source(CUSTOMER);
        assertThat(source).contains("return new Customer(this.name);").doesNotContain("MyCustomerImpl");
        // the factory withers create their instance by the builder
        assertThat(source).contains("return this.toBuilder().withName(name).build();");
    }

    @Test
    public void hiddenDefaultFactoryHidesUserWrittenClass() {
        assertThat(run("-informaticum-xjc-construction", "-construction-hide-default-factories", "-construction-default-constructor").source(OBJECT_FACTORY))
            .contains("private Customer createCustomer()").contains("return new MyCustomerImpl();");
    }

    @Test
    public void removedDefaultFactoryRemovesUserWrittenClass() {
        assertThat(run("-informaticum-xjc-construction", "-construction-remove-default-factories", "-construction-default-constructor").source(OBJECT_FACTORY))
            .doesNotContain("createCustomer").doesNotContain("MyCustomerImpl");
    }

}
