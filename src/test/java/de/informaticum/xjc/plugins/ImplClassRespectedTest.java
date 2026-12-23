package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import java.io.IOException;
import java.util.Map;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of the fix of a known flaw: The plug-ins ignored the class customisation {@code <jaxb:class implClass="…"/>}, by which XJC uses a user-written implementation class (e.g.,
 * {@code MyCustomerImpl}) as the only implementation of a generated type (e.g., {@code Customer}): The object factory creates it, but the builder's {@code build()} (and so the
 * instance withers) created the generated class instead, and the options on the default factories hid resp. removed the only factory method creating the user-written class. Now,
 * the builder creates an instance of the user-written class by its all-values constructor (which that class must provide), and the options on the default factories skip such
 * factory methods.
 */
public class ImplClassRespectedTest {

    private static final String CUSTOMER = "catalogue/implclass/Customer.java";

    private static final String OBJECT_FACTORY = "catalogue/implclass/ObjectFactory.java";

    private static final String USER_WRITTEN_CLASS = "catalogue/implclass/MyCustomerImpl.java";

    private static final String WITH_VALUES_CONSTRUCTOR = String.join("\n",
        "package catalogue.implclass;",
        "public class MyCustomerImpl extends Customer {",
        "    public MyCustomerImpl() { super(); }",
        "    public MyCustomerImpl(final String name) { super(name); }",
        "    @Override public String getName() { return \"my \" + super.getName(); }",
        "}");

    private static final String WITHOUT_VALUES_CONSTRUCTOR = String.join("\n",
        "package catalogue.implclass;",
        "public class MyCustomerImpl extends Customer {",
        "    @Override public String getName() { return \"my \" + super.getName(); }",
        "}");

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
    public void builderAndWithersCreateUserWrittenClass()
    throws Exception {
        final var result = run("-informaticum-xjc-construction", "-construction-builder", "-construction-instance-withers");
        assertThat(result.source(CUSTOMER)).contains("return new MyCustomerImpl(this.name);").contains("user-specified implementation class");
        try (final var compiled = result.compile(Map.of(USER_WRITTEN_CLASS, WITH_VALUES_CONSTRUCTOR))) {
            final var customerType = compiled.loadClass("catalogue.implclass.Customer");
            final var builderType = compiled.loadClass("catalogue.implclass.Customer$Builder");
            final var builder = builderType.getMethod("withName", String.class).invoke(customerType.getMethod("builder").invoke(null), "Alice");
            final var built = builderType.getMethod("build").invoke(builder);
            assertThat(built.getClass().getSimpleName()).isEqualTo("MyCustomerImpl");
            assertThat(customerType.getMethod("getName").invoke(built)).isEqualTo("my Alice");
            final var withered = customerType.getMethod("withName", String.class).invoke(built, "Bob");
            assertThat(withered.getClass().getSimpleName()).isEqualTo("MyCustomerImpl");
            assertThat(customerType.getMethod("getName").invoke(withered)).isEqualTo("my Bob");
        }
    }

    @Test
    public void userWrittenClassWithoutValuesConstructorDoesNotCompile() {
        final var result = run("-informaticum-xjc-construction", "-construction-builder");
        final var failure = catchThrowableOfType(AssertionError.class, () -> {
            try (final var compiled = result.compile(Map.of(USER_WRITTEN_CLASS, WITHOUT_VALUES_CONSTRUCTOR))) {
                assertThat(compiled).isNotNull();
            } catch (final IOException e) {
                throw new IllegalStateException(e);
            }
        });
        assertThat(failure).isNotNull();
        assertThat(failure.getMessage()).contains("[compiler.err.cant.apply.symbol]").contains("MyCustomerImpl");
    }

    @Test
    public void defaultFactoriesKeepUserWrittenClass() {
        assertThat(run("-informaticum-xjc-construction", "-construction-hide-default-factories", "-construction-default-constructor").source(OBJECT_FACTORY))
            .contains("public Customer createCustomer()").contains("return new MyCustomerImpl();");
        assertThat(run("-informaticum-xjc-construction", "-construction-remove-default-factories", "-construction-default-constructor").source(OBJECT_FACTORY))
            .contains("public Customer createCustomer()").contains("return new MyCustomerImpl();");
    }

}
