package de.informaticum.xjc.plugins;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.stream.StreamSupport;
import org.junit.Test;
import com.sun.codemodel.JDefinedClass;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of the intended behaviour: With the global binding customisation {@code <xjc:simple/>}, XJC pluralises the names of collection properties (e.g., the property of the
 * repeated element {@code item} is named {@code items}). But the methods of the construction plug-in that take a <em>single</em> element are named after that element, i.e.,
 * {@code addItem(Item item)}, {@code removeItem(Item item)}, {@code withAdditionalItem(Item item)}, and {@code withoutSpecificItem(Item item)}.
 */
public class SingularNamesOfSingleElementMethodsTest {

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
    public void testBuilderAdderAndRemoverTakeSingleElement() {
        final var builder = builder(basket());
        assertSingleElementMethod(builder, "addItem", "item");
        assertSingleElementMethod(builder, "removeItem", "item");
        assertNoMethod(builder, "addItems");
        assertNoMethod(builder, "removeItems");
    }

    @Test
    public void testAdditionalInstanceWithersTakeSingleElement() {
        final var basket = basket();
        assertSingleElementMethod(basket, "withAdditionalItem", "item");
        assertSingleElementMethod(basket, "withoutSpecificItem", "item");
        assertNoMethod(basket, "withAdditionalItems");
        assertNoMethod(basket, "withoutSpecificItems");
    }

    @Test
    public void testSpecialNames()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/simple.xsd").args("-extension", "-informaticum-xjc-construction", "-construction-additional-instance-withers").run();
        final var names = result.codeModel()._getClass("catalogue.simple.SpecialNames");
        // irregular plurals are recognised, but the name of an inherited property is not used twice
        assertThat(names.fields()).containsKeys("categories", "children", "defaults", "codes", "remarks", "uses");
        assertThat(builder(names).methods()).extracting(m -> m.name()).contains("addCategory", "addChild", "addDefault", "addCodes").doesNotContain("addCode");
        // the element may be referenced (even with substitutes), and an attribute may be a list, too
        assertThat(builder(names).methods()).extracting(m -> m.name()).contains("addRemark", "addUse");
        // a reserved word is no valid name of a parameter
        assertThat(result.source("catalogue/simple/SpecialNames.java")).contains("addDefault(final String _default)", "withAdditionalDefault(final String _default)");
        result.compile().close();
    }

    @Test
    public void testSeveralElementsKeepThePluralName() {
        // a property made of several elements has no single element name
        final var result = XjcRunner.forSchema("/xsd/simple.xsd").args("-extension", "-informaticum-xjc-construction", "-construction-additional-builder-withers").run();
        final var order = result.codeModel()._getClass("catalogue.simple.Order");
        assertThat(order.fields()).containsKeys("notes", "couponsAndVouchers");
        assertThat(builder(order).methods()).extracting(m -> m.name()).contains("addNote", "removeNote", "addCouponsAndVouchers", "removeCouponsAndVouchers").doesNotContain("addNotes");
    }

}
