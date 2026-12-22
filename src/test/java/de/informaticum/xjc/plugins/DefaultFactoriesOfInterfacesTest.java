package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.StringReader;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;
import javax.xml.bind.JAXBContext;

/**
 * Proof of the fix of a known flaw: With the global binding customisation {@code generateValueClass="false"}, XJC generates two object factories, one next to the interfaces (the
 * API) and one next to the implementation classes (used by JAXB). {@code -construction-hide-default-factories} and {@code -construction-remove-default-factories} only refactored
 * the latter, so the factory methods of the API remained public; together with {@code -construction-hide-default-constructor}, the generated code did not even compile. Now, both
 * options remove the factory methods of the API, too.
 */
public class DefaultFactoriesOfInterfacesTest {

    private static final String API_FACTORY  = "catalogue/valueclassfactories/ObjectFactory.java";
    private static final String IMPL_FACTORY = "catalogue/valueclassfactories/impl/ObjectFactory.java";

    private static XjcResult run(final String... options) {
        final var result = XjcRunner.forSchema("/xsd/valueclass-factories.xsd")
                                    .args("-informaticum-xjc-construction", "-construction-values-constructor", "-construction-builder")
                                    .args(options)
                                    .run();
        assertThat(result.isSuccessful()).isTrue();
        return result;
    }

    @Test
    public void testHiddenFactories()
    throws Exception {
        final var result = run("-construction-hide-default-factories");
        assertThat(result.source(API_FACTORY)).doesNotContain(" createOrder()").doesNotContain(" createOrderItem()").doesNotContain(" createCardPayment()");
        assertThat(result.source(IMPL_FACTORY)).contains("private OrderImpl createOrder()").contains("private OrderImpl.ItemImpl createOrderItem()");
        assertUnmarshalling(result);
    }

    @Test
    public void testRemovedFactories()
    throws Exception {
        final var result = run("-construction-remove-default-factories");
        assertThat(result.source(API_FACTORY)).doesNotContain(" createOrder()").doesNotContain(" createOrderItem()").doesNotContain(" createCardPayment()");
        assertThat(result.source(IMPL_FACTORY)).doesNotContain(" createOrder()").doesNotContain(" createOrderItem()").doesNotContain(" createCardPayment()");
        result.compile().close();
    }

    @Test
    public void testHiddenConstructors()
    throws Exception {
        final var hidden = run("-construction-hide-default-constructor", "-construction-hide-default-factories");
        assertThat(hidden.source(API_FACTORY)).doesNotContain(" createOrder()").doesNotContain(" createOrderItem()").doesNotContain(" createCardPayment()");
        assertThat(hidden.source(IMPL_FACTORY)).contains("private OrderImpl createOrder()").contains("private OrderImpl.ItemImpl createOrderItem()");
        assertThat(hidden.source("catalogue/valueclassfactories/impl/OrderImpl.java")).contains("protected OrderImpl()");
        assertUnmarshalling(hidden);
        final var removed = run("-construction-hide-default-constructor", "-construction-remove-default-factories");
        assertThat(removed.source(API_FACTORY)).doesNotContain(" createOrder()").doesNotContain(" createOrderItem()").doesNotContain(" createCardPayment()");
        assertThat(removed.source(IMPL_FACTORY)).doesNotContain(" createOrder()").doesNotContain(" createOrderItem()").doesNotContain(" createCardPayment()");
        removed.compile().close();
    }

    /** JAXB uses the object factory next to the implementation classes, and it still considers {@code private} factory methods. */
    private static void assertUnmarshalling(final XjcResult result)
    throws Exception {
        try (final var compiled = result.compile()) {
            final var order = compiled.loadClass("catalogue.valueclassfactories.impl.OrderImpl");
            final var document = "<order xmlns='urn:informaticum:xjc:test:valueclassfactories'><id>4711</id><item><number>1</number></item></order>";
            final var unmarshaller = JAXBContext.newInstance("catalogue.valueclassfactories.impl", order.getClassLoader()).createUnmarshaller();
            assertThat(unmarshaller.unmarshal(new StringReader(document))).isExactlyInstanceOf(order);
        }
    }

}
