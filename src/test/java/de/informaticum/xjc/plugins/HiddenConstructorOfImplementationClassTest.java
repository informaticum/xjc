package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.testing.GeneratedCode.call;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.StringReader;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;
import javax.xml.bind.JAXBContext;

/**
 * Proof of the fix of a known flaw: With the global binding customisation {@code generateValueClass="false"}, XJC generates the interfaces and the implementation classes into
 * separate packages, each with an object factory of its own. The object factory next to the interfaces instantiates the implementation classes by their default constructors, so
 * the generated code did not compile as soon as {@code -construction-hide-default-constructor} made these constructors {@code protected}. Now, the object factory next to the
 * interfaces delegates to the one next to the implementation classes, which has access to the {@code protected} constructors.
 */
public class HiddenConstructorOfImplementationClassTest {

    private static XjcResult run() {
        final var result = XjcRunner.forSchema("/xsd/valueclass-factories.xsd")
                                    .args("-informaticum-xjc-construction", "-construction-values-constructor", "-construction-hide-default-constructor")
                                    .run();
        assertThat(result.isSuccessful()).isTrue();
        return result;
    }

    private static void assertInstantiable(final XjcResult result)
    throws Exception {
        try (final var compiled = result.compile()) {
            final var factory = compiled.loadClass("catalogue.valueclassfactories.ObjectFactory").getConstructor().newInstance();
            final var order = compiled.loadClass("catalogue.valueclassfactories.impl.OrderImpl");
            assertThat(call(factory, "createOrder")).isExactlyInstanceOf(order);
            assertThat(call(factory, "createOrderItem")).isExactlyInstanceOf(compiled.loadClass("catalogue.valueclassfactories.impl.OrderImpl$ItemImpl"));
            assertThat(call(factory, "createCardPayment")).isExactlyInstanceOf(compiled.loadClass("catalogue.valueclassfactories.impl.CardPaymentImpl"));
            // JAXB still creates instances, too
            final var document = "<order xmlns='urn:informaticum:xjc:test:valueclassfactories'><id>4711</id><item><number>1</number></item></order>";
            final var unmarshaller = JAXBContext.newInstance(order).createUnmarshaller();
            assertThat(unmarshaller.unmarshal(new StringReader(document))).isExactlyInstanceOf(order);
        }
    }

    @Test
    public void testFactoryDelegates()
    throws Exception {
        final var result = run();
        assertThat(result.source("catalogue/valueclassfactories/impl/OrderImpl.java")).contains("protected OrderImpl()").contains("protected ItemImpl()");
        assertThat(result.source("catalogue/valueclassfactories/ObjectFactory.java")).doesNotContain("new OrderImpl").contains(".impl.ObjectFactory().createOrder()")
                                                                                     .contains(".impl.ObjectFactory().createOrderItem()");
        assertInstantiable(result);
    }

}
