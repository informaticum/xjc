package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;
import org.junit.Test;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JMethod;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of the intended behaviour: With the global binding customisation {@code generateElementClass="true"}, XJC generates an own class for each global element (e.g.,
 * {@code Origin extends JAXBElement<Point>}, and also {@code Label extends JAXBElement<String>} for an element of a simple type), in addition to the class of the element's type
 * (e.g., {@code Point}). Such an element class has no properties; it consists of its {@code QName} constant {@code NAME} and two constructors only. All plug-ins leave it
 * untouched, even with all of their options (except for {@code -reuse-qnames}, see {@link QNamesOfElementClassesReusedTest}): they refactor and extend the
 * classes of the types only.
 * <p>
 * The section on the global binding customisations of the README must describe exactly this (i.e., not that the plug-ins treat the element classes like all other generated
 * classes).
 */
public class ElementClassesUntouchedTest {

    private static final List<String> ELEMENT_CLASSES = List.of("catalogue.elementclasses.Origin", "catalogue.elementclasses.Label");

    private static final String TYPE_CLASS = "catalogue.elementclasses.Point";

    private static XjcResult run(final String... arguments) {
        final var result = XjcRunner.forSchema("/xsd/elementclasses.xsd").args(arguments).run();
        assertThat(result.isSuccessful()).isTrue();
        return result;
    }

    private static XjcResult runAllPlugins() {
        return run("-informaticum-xjc-trace", "-informaticum-xjc-reuse", //
                   "-informaticum-xjc-boilerplate", "-boilerplate-equals", "-boilerplate-hashCode", "-boilerplate-toString", //
                   "-informaticum-xjc-properties", "-properties-private-fields", "-properties-adopt-getters", "-properties-optional-getters",
                   "-properties-optional-ordefault", "-properties-final-getters", "-properties-collection-setters", "-properties-adopt-setters",
                   "-properties-final-setters", //
                   "-informaticum-xjc-construction", "-construction-default-constructor", "-construction-hide-default-constructor", "-construction-basic-constructor",
                   "-construction-values-constructor", "-construction-copy-constructor", "-construction-clone", "-construction-builder",
                   "-construction-instance-withers", "-construction-additional-instance-withers", "-construction-remove-default-factories", //
                   "-general-initialise-collections", "-general-unmodifiable-collections", "-general-defensive-copies", "-general-pecs-parameters");
    }

    private static JDefinedClass clazz(final XjcResult result, final String className) {
        final var clazz = result.codeModel()._getClass(className);
        assertThat(clazz).isNotNull();
        return clazz;
    }

    /**
     * @return a comparable description of everything the plug-ins could add to or change at a class (members, modifiers, super types, nested classes)
     */
    private static String shape(final JDefinedClass clazz) {
        final var shape = new StringBuilder();
        shape.append("mods=").append(clazz.mods().getValue()).append(" extends=").append(clazz._extends().fullName());
        clazz._implements().forEachRemaining(i -> shape.append(" implements=").append(i.fullName()));
        clazz.fields().forEach((name, field) -> shape.append(" field=").append(name).append('/').append(field.mods().getValue()));
        clazz.constructors().forEachRemaining(c -> shape.append(" constructor=").append(c.params().size()).append('/').append(c.mods().getValue()));
        clazz.methods().forEach(m -> shape.append(" method=").append(m.name()));
        clazz.classes().forEachRemaining(n -> shape.append(" nested=").append(n.name()));
        clazz.annotations().forEach(a -> shape.append(" annotation=").append(a.getAnnotationClass().fullName()));
        return shape.toString();
    }

    @Test
    public void testElementClassesAreUntouchedByAllPlugins() {
        final var withoutPlugins = run();
        final var withAllPlugins = runAllPlugins();
        for (final var elementClass : ELEMENT_CLASSES) {
            assertThat(shape(clazz(withAllPlugins, elementClass))).isEqualTo(shape(clazz(withoutPlugins, elementClass)));
        }
    }

    @Test
    public void testElementClassesHaveNoProperties() {
        final var withAllPlugins = runAllPlugins();
        for (final var elementClass : ELEMENT_CLASSES) {
            final var clazz = clazz(withAllPlugins, elementClass);
            assertThat(clazz._extends().erasure().fullName()).isEqualTo("javax.xml.bind.JAXBElement");
            assertThat(clazz.fields()).containsOnlyKeys("NAME");
            assertThat(clazz.methods()).isEmpty();
            assertThat(clazz.classes()).isExhausted();
        }
    }

    @Test
    public void testTypeClassIsRefactoredAndExtended() {
        // counter-check: the class of the type is refactored and extended as usual
        final var point = clazz(runAllPlugins(), TYPE_CLASS);
        assertThat(point.methods()).extracting(JMethod::name).contains("equals", "hashCode", "toString", "clone", "toBuilder", "builder");
        assertThat(point.classes()).toIterable().extracting(JDefinedClass::name).contains("Builder");
    }

}
