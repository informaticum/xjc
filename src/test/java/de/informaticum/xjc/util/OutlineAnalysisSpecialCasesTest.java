package de.informaticum.xjc.util;

import static de.informaticum.xjc.util.OutlineAnalysis.fullNameOf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import java.util.Arrays;
import org.junit.Test;
import com.sun.tools.xjc.outline.ClassOutline;
import com.sun.tools.xjc.outline.FieldOutline;
import com.sun.tools.xjc.outline.Outline;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Tests {@link OutlineAnalysis} on special cases: introspection-compliant getter names, value properties (simple content), a class named "Builder", and Java fields
 * without an according outline field.
 */
public class OutlineAnalysisSpecialCasesTest {

    private static ClassOutline clazz(final Outline outline, final String fullName) {
        return outline.getClasses().stream().filter(c -> fullNameOf(c).equals(fullName)).findFirst().orElseThrow();
    }

    private static FieldOutline field(final ClassOutline clazz, final String name) {
        return Arrays.stream(clazz.getDeclaredFields()).filter(f -> f.getPropertyInfo().getName(false).equals(name)).findFirst().orElseThrow();
    }

    @Test
    public void testGetterNamesWithIntrospection() {
        final var plain = clazz(XjcRunner.forSchema("/xsd/fields.xsd").run().outline(), "catalogue.fields.Fields");
        final var introspective = clazz(XjcRunner.forSchema("/xsd/fields.xsd").args("-enableIntrospection").run().outline(), "catalogue.fields.Fields");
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
        assertThat(OutlineAnalysis.guessBuilderName(clazz(outline, "catalogue.specialcases.Builder"))).isEqualTo("BuilderBuilder");
        assertThat(OutlineAnalysis.guessBuilderName(clazz(outline, "catalogue.specialcases.Price"))).isEqualTo("Builder");
        // the simple content value property is considered optional (there is no "isRequired()" for value properties), the required attribute is required
        final var price = clazz(outline, "catalogue.specialcases.Price");
        assertThat(OutlineAnalysis.isRequired(field(price, "value"))).isFalse();
        assertThat(OutlineAnalysis.isOptional(field(price, "value"))).isTrue();
        assertThat(OutlineAnalysis.isRequired(field(price, "currency"))).isTrue();
    }

    @Test
    public void testJavaFieldsWithoutOutlineFieldAreIgnored() {
        final var clazz = clazz(XjcRunner.forSchema("/xsd/fields.xsd").run().outline(), "catalogue.fields.Fields");
        final var expected = OutlineAnalysis.generatedPropertiesOf(clazz).keySet();
        clazz.getImplClass().field(com.sun.codemodel.JMod.PRIVATE, String.class, "additional");
        // only a warning is logged
        assertThat(OutlineAnalysis.generatedPropertiesOf(clazz).keySet()).containsExactlyElementsOf(expected);
        assertThat(OutlineAnalysis.generatedPropertiesOf(clazz).values()).noneMatch($f -> $f.name().equals("additional"));
    }

    @Test
    public void testMissingGetterOrSetterIsAnError() {
        final var clazz = clazz(XjcRunner.forSchema("/xsd/fields.xsd").run().outline(), "catalogue.fields.Fields");
        final var $Fields = clazz.getImplClass();
        $Fields.methods().removeIf($m -> $m.name().equals("getRequiredString"));
        $Fields.methods().removeIf($m -> $m.name().equals("setOptionalString"));
        // without lenience (see Lenience), an unexpected situation breaks with an assertion error
        assertThatExceptionOfType(AssertionError.class).isThrownBy(() -> OutlineAnalysis.generatedGettersOf(clazz));
        assertThatExceptionOfType(AssertionError.class).isThrownBy(() -> OutlineAnalysis.generatedSettersOf(clazz));
    }

}
