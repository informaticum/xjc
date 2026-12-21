package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import com.sun.codemodel.JFieldVar;
import com.sun.codemodel.JMod;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of a known gap: {@code -reuse-qnames} makes the {@code QName} constants of the object factories {@code public}. With the global binding customisation
 * {@code generateElementClass="true"}, however, XJC moves the {@code QName} of each global element from the object factory into the element's own class (e.g.,
 * {@code protected final static QName NAME} of {@code Origin extends JAXBElement<Point>}). These constants are left {@code protected}, and the object factory keeps no
 * {@code QName} constant of these global elements at all. Thus, the option has no effect on them.
 * <p>
 * This test is green as long as the gap exists. When closing it, it must be rewritten to prove that the {@code QName} constants of the element classes are {@code public}, too.
 */
public class QNamesOfElementClassesNotReusedTest {

    private static XjcResult run(final String schema) {
        final var result = XjcRunner.forSchema(schema).args("-informaticum-xjc-reuse", "-reuse-qnames").run();
        assertThat(result.isSuccessful()).isTrue();
        return result;
    }

    private static JFieldVar field(final XjcResult result, final String className, final String fieldName) {
        final var clazz = result.codeModel()._getClass(className);
        assertThat(clazz).isNotNull();
        return clazz.fields().get(fieldName);
    }

    private static int mods(final JFieldVar field) {
        assertThat(field).isNotNull();
        return field.mods().getValue();
    }

    @Test
    public void testQNamesOfElementClassesRemainProtected() {
        final var result = run("/xsd/elementclasses.xsd");
        for (final var elementClass : new String[] { "catalogue.elementclasses.Origin", "catalogue.elementclasses.Label" }) {
            final var mods = mods(field(result, elementClass, "NAME"));
            assertThat(mods & JMod.STATIC).isNotZero();
            assertThat(mods & JMod.FINAL).isNotZero();
            assertThat(mods & JMod.PROTECTED).isNotZero();
            assertThat(mods & JMod.PUBLIC).isZero();
        }
    }

    @Test
    public void testObjectFactoryKeepsNoQNamesOfElementClasses() {
        final var result = run("/xsd/elementclasses.xsd");
        final var factory = result.codeModel()._getClass("catalogue.elementclasses.ObjectFactory");
        assertThat(factory).isNotNull();
        assertThat(factory.fields()).doesNotContainKeys("_Origin_QNAME", "_Label_QNAME");
    }

    @Test
    public void testQNamesOfObjectFactoryBecomePublic() {
        // counter-check: without element classes, the QName constants stay within the object factory, and the option makes them public
        final var result = run("/xsd/elements.xsd");
        for (final var constant : new String[] { "_HomeAddress_QNAME", "_WorkAddress_QNAME", "_Comment_QNAME" }) {
            final var mods = mods(field(result, "catalogue.elements.ObjectFactory", constant));
            assertThat(mods & JMod.PUBLIC).isNotZero();
        }
    }

}
