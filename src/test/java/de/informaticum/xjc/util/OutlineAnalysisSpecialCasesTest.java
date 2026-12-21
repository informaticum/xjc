package de.informaticum.xjc.util;

import static de.informaticum.xjc.testing.XjcRunner.classOutline;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import java.util.Arrays;
import org.junit.Test;
import com.sun.tools.xjc.model.CWildcardTypeInfo;
import com.sun.tools.xjc.model.nav.NavigatorImpl;
import com.sun.tools.xjc.outline.ClassOutline;
import com.sun.tools.xjc.outline.FieldOutline;
import de.informaticum.xjc.testing.XjcRunner;
import javax.xml.bind.annotation.W3CDomHandler;
import org.w3c.dom.Element;

/**
 * Tests {@link OutlineAnalysis} on special cases: introspection-compliant getter names, value properties (simple content), a class named "Builder", Java fields
 * without an according outline field, and the DOM content of wildcards.
 */
public class OutlineAnalysisSpecialCasesTest {

    private static FieldOutline field(final ClassOutline clazz, final String name) {
        return Arrays.stream(clazz.getDeclaredFields()).filter(f -> f.getPropertyInfo().getName(false).equals(name)).findFirst().orElseThrow();
    }

    @Test
    public void testGetterNamesWithIntrospection() {
        final var plain = classOutline(XjcRunner.forSchema("/xsd/fields.xsd").run().outline(), "catalogue.fields.Fields");
        final var introspective = classOutline(XjcRunner.forSchema("/xsd/fields.xsd").args("-enableIntrospection").run().outline(), "catalogue.fields.Fields");
        // primitive boolean: "is" either way
        assertThat(OutlineAnalysis.guessGetterName(field(plain, "requiredBoolean"))).isEqualTo("isRequiredBoolean");
        assertThat(OutlineAnalysis.guessGetterName(field(introspective, "requiredBoolean"))).isEqualTo("isRequiredBoolean");
        // wrapper Boolean: "is" by default, but "get" with introspection
        assertThat(OutlineAnalysis.guessGetterName(field(plain, "optionalBoolean"))).isEqualTo("isOptionalBoolean");
        assertThat(OutlineAnalysis.guessGetterName(field(introspective, "optionalBoolean"))).isEqualTo("getOptionalBoolean");
        assertThat(OutlineAnalysis.guessGetterName(field(introspective, "requiredString"))).isEqualTo("getRequiredString");
        // the guessed names match the generated getters
        assertThat(OutlineAnalysis.generatedGettersOf(introspective)).hasSize(introspective.getDeclaredFields().length);
    }

    @Test
    public void testSpecialCases() {
        final var outline = XjcRunner.forSchema("/xsd/specialcases.xsd").run().outline();
        // a class named "Builder" gets a prefixed builder name
        assertThat(OutlineAnalysis.guessBuilderName(classOutline(outline, "catalogue.specialcases.Builder"))).isEqualTo("BuilderBuilder");
        assertThat(OutlineAnalysis.guessBuilderName(classOutline(outline, "catalogue.specialcases.Price"))).isEqualTo("Builder");
        // the simple content value property is considered optional (there is no "isRequired()" for value properties), the required attribute is required
        final var price = classOutline(outline, "catalogue.specialcases.Price");
        assertThat(OutlineAnalysis.isRequired(field(price, "value"))).isFalse();
        assertThat(OutlineAnalysis.isOptional(field(price, "value"))).isTrue();
        assertThat(OutlineAnalysis.isRequired(field(price, "currency"))).isTrue();
    }

    @Test
    public void testJavaFieldsWithoutOutlineFieldAreIgnored() {
        final var clazz = classOutline(XjcRunner.forSchema("/xsd/fields.xsd").run().outline(), "catalogue.fields.Fields");
        final var expected = OutlineAnalysis.generatedPropertiesOf(clazz).keySet();
        clazz.getImplClass().field(com.sun.codemodel.JMod.PRIVATE, String.class, "additional");
        // only a warning is logged
        assertThat(OutlineAnalysis.generatedPropertiesOf(clazz).keySet()).containsExactlyElementsOf(expected);
        assertThat(OutlineAnalysis.generatedPropertiesOf(clazz).values()).noneMatch($f -> $f.name().equals("additional"));
    }

    @Test
    public void testMissingGetterOrSetterIsAnError() {
        final var clazz = classOutline(XjcRunner.forSchema("/xsd/fields.xsd").run().outline(), "catalogue.fields.Fields");
        final var $Fields = clazz.getImplClass();
        $Fields.methods().removeIf($m -> $m.name().equals("getRequiredString"));
        $Fields.methods().removeIf($m -> $m.name().equals("setOptionalString"));
        // without lenience (see Lenience), an unexpected situation breaks with an assertion error
        assertThatExceptionOfType(AssertionError.class).isThrownBy(() -> OutlineAnalysis.generatedGettersOf(clazz));
        assertThatExceptionOfType(AssertionError.class).isThrownBy(() -> OutlineAnalysis.generatedSettersOf(clazz));
    }

    @Test
    public void testWildcardsHoldDomElements() {
        // guard of the assumption: XJC types the DOM content of each wildcard as org.w3c.dom.Element ...
        assertThat(CWildcardTypeInfo.INSTANCE.getType().fullName()).isEqualTo(Element.class.getName());
        // ... and processes each wildcard (lax as well as skip) by the W3CDomHandler, which creates such elements
        final var outline = XjcRunner.forSchema("/xsd/references.xsd").run().outline();
        final var contact = classOutline(outline, "catalogue.references.Contact");
        final var order = classOutline(outline, "catalogue.references.Order");
        assertThat(OutlineAnalysis.holdsDomElements(field(contact, "any"))).isTrue();
        assertThat(OutlineAnalysis.holdsDomElements(field(order, "any"))).isTrue();
        // reference properties without wildcard as well as other properties do not hold DOM elements
        assertThat(OutlineAnalysis.holdsDomElements(field(contact, "payment"))).isFalse();
        assertThat(OutlineAnalysis.holdsDomElements(field(contact, "homeOrWork"))).isFalse();
        assertThat(OutlineAnalysis.holdsDomElements(field(order, "id"))).isFalse();
    }

    @Test
    public void testOtherDomHandlerIsAnError() {
        assertThat(OutlineAnalysis.isW3CDomHandler("Some#any", NavigatorImpl.create(W3CDomHandler.class))).isTrue();
        // without lenience (see Lenience), an unexpected DOM handler breaks with an assertion error
        assertThatExceptionOfType(AssertionError.class).isThrownBy(() -> OutlineAnalysis.isW3CDomHandler("Some#any", NavigatorImpl.create(Object.class)));
        assertThatExceptionOfType(AssertionError.class).isThrownBy(() -> OutlineAnalysis.isW3CDomHandler("Some#any", null));
    }

}
