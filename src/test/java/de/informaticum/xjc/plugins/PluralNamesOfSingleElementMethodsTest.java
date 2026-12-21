package de.informaticum.xjc.plugins;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.stream.StreamSupport;
import org.junit.Test;
import com.sun.codemodel.JDefinedClass;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of a known gap: With the global binding customisation {@code <xjc:simple/>}, XJC pluralises the names of collection properties (e.g., the property of the repeated
 * element {@code item} is named {@code items}). The construction plug-in derives the names of its methods from the property name, also of the methods that take a
 * <em>single</em> element: The builder's adder and remover, and the additional instance withers, are named {@code addItems(Item items)}, {@code removeItems(Item items)},
 * {@code withAdditionalItems(Item items)}, and {@code withoutSpecificItems(Item items)}. This compiles and works, but reads wrongly.
 * <p>
 * This test is green as long as the gap exists. When closing it, it must be rewritten to prove that these methods are named after the single element (e.g.,
 * {@code addItem(Item item)}).
 */
public class PluralNamesOfSingleElementMethodsTest {

    private static final String BASKET = "catalogue.simple.Basket";

    private static final String ITEM = "catalogue.simple.Item";

    private static JDefinedClass basket() {
        final var result = XjcRunner.forSchema("/xsd/simple.xsd")
                                    .args("-extension", "-informaticum-xjc-construction", "-construction-builder", "-construction-instance-withers",
                                          "-construction-additional-instance-withers").run();
        assertThat(result.isSuccessful()).isTrue();
        final var basket = result.codeModel()._getClass(BASKET);
        assertThat(basket).isNotNull();
        return basket;
    }

    private static JDefinedClass builder(final JDefinedClass clazz) {
        final Iterable<JDefinedClass> nested = clazz::classes;
        return StreamSupport.stream(nested.spliterator(), false).filter(c -> c.name().equals("Builder")).findFirst().orElseThrow();
    }

    private static void assertSingleElementMethod(final JDefinedClass clazz, final String methodName, final String parameterName) {
        final var methods = clazz.methods().stream().filter(m -> m.name().equals(methodName)).collect(toList());
        assertThat(methods).hasSize(1);
        final var method = methods.get(0);
        assertThat(method.params()).hasSize(1);
        final var parameter = method.params().get(0);
        assertThat(parameter.type().fullName()).isEqualTo(ITEM);
        assertThat(parameter.name()).isEqualTo(parameterName);
    }

    private static void assertNoMethod(final JDefinedClass clazz, final String methodName) {
        assertThat(clazz.methods()).noneMatch(m -> m.name().equals(methodName));
    }

    @Test
    public void testPropertyIsPluralised() {
        // precondition: xjc:simple names the property after the plural of the element "item"
        assertThat(basket().fields()).containsKey("items").doesNotContainKey("item");
    }

    @Test
    public void testBuilderAdderAndRemoverTakeSingleElementButArePlural() {
        final var builder = builder(basket());
        assertSingleElementMethod(builder, "addItems", "items");
        assertSingleElementMethod(builder, "removeItems", "items");
        assertNoMethod(builder, "addItem");
        assertNoMethod(builder, "removeItem");
    }

    @Test
    public void testAdditionalInstanceWithersTakeSingleElementButArePlural() {
        final var basket = basket();
        assertSingleElementMethod(basket, "withAdditionalItems", "items");
        assertSingleElementMethod(basket, "withoutSpecificItems", "items");
        assertNoMethod(basket, "withAdditionalItem");
        assertNoMethod(basket, "withoutSpecificItem");
    }

}
