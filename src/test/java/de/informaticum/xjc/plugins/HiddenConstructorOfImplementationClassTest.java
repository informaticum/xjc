package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of a known flaw: With the global binding customisation {@code generateValueClass="false"}, XJC generates the interfaces and the implementation classes into separate
 * packages, each with an object factory of its own. The object factory next to the interfaces instantiates the implementation classes by their default constructors. As soon as
 * {@code -construction-hide-default-constructor} makes these constructors {@code protected}, the generated code does not compile. The options that hide or remove the factory
 * methods do not help, since they only affect the object factory next to the implementation classes.
 * <p>
 * This test is green as long as the flaw exists. When fixing it, it must be rewritten to prove that the generated code compiles.
 */
public class HiddenConstructorOfImplementationClassTest {

    private static XjcResult run(final String... furtherOptions) {
        final var result = XjcRunner.forSchema("/xsd/valueclass-factories.xsd")
                                    .args("-informaticum-xjc-construction", "-construction-values-constructor", "-construction-hide-default-constructor")
                                    .args(furtherOptions)
                                    .run();
        assertThat(result.isSuccessful()).isTrue();
        return result;
    }

    @Test
    public void testGeneratedCodeDoesNotCompile() {
        assertThat(run().source("catalogue/valueclassfactories/ObjectFactory.java")).contains("new OrderImpl()");
        assertThat(run().source("catalogue/valueclassfactories/impl/OrderImpl.java")).contains("protected OrderImpl()");
        assertThatThrownBy(() -> run().compile()).hasMessageContaining("OrderImpl");
        assertThatThrownBy(() -> run("-construction-hide-default-factories").compile()).hasMessageContaining("OrderImpl");
        assertThatThrownBy(() -> run("-construction-remove-default-factories").compile()).hasMessageContaining("OrderImpl");
    }

}
