package de.informaticum.xjc.plugins;

import static com.sun.codemodel.ClassType.INTERFACE;
import static com.sun.codemodel.JMod.PUBLIC;
import static de.informaticum.xjc.plugins.AutoInterfacesPluginTest.interfacesOf;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import com.sun.codemodel.JCodeModel;
import de.informaticum.xjc.api.InterfaceCandidate;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.interfaces.HasAgeAsNumber;

/**
 * Proof of the fix of a known flaw: The interface candidates of the {@link AutoInterfacesPlugin} compared return types after boxing them. Thus, a primitive return type (e.g.,
 * {@code int}) was considered compliant with a reference return type (e.g., {@code Number}), but in Java it does not override such a method, and the generated code did not
 * compile. Now, a primitive return type is compliant with the very same primitive type only.
 */
public class PrimitiveReturnTypeTest {

    @Test
    public void classBasedCandidateIsSkipped() {
        final var result = XjcRunner.forSchema("/xsd/smoke.xsd")
                                    .args("-p", "smoke", "-informaticum-xjc-autointerfaces", "-autointerfaces-candidates", HasAgeAsNumber.class.getName())
                                    .run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(interfacesOf(result, "smoke.Person")).isEmpty();
    }

    @Test
    public void definedClassBasedCandidateIsNotCompliedBy()
    throws Exception {
        final var model = new JCodeModel();
        final var $HasAgeAsNumber = model._class(PUBLIC, "test.HasAgeAsNumber", INTERFACE);
        $HasAgeAsNumber.method(PUBLIC, Number.class, "getAge");
        final var $HasAgeAsInt = model._class(PUBLIC, "test.HasAgeAsInt", INTERFACE);
        $HasAgeAsInt.method(PUBLIC, int.class, "getAge");
        final var $Person = model._class("test.Person");
        $Person.method(PUBLIC, int.class, "getAge");
        assertThat(InterfaceCandidate.of($HasAgeAsNumber).isCompliedBy($Person)).isFalse();
        assertThat(InterfaceCandidate.of($HasAgeAsInt).isCompliedBy($Person)).isTrue();
    }

    @Test
    public void referenceReturnTypeDoesNotComplyWithPrimitiveReturnType()
    throws Exception {
        final var model = new JCodeModel();
        final var $HasAgeAsInt = model._class(PUBLIC, "test.HasAgeAsInt", INTERFACE);
        $HasAgeAsInt.method(PUBLIC, int.class, "getAge");
        final var $Person = model._class("test.Person");
        $Person.method(PUBLIC, Integer.class, "getAge");
        assertThat(InterfaceCandidate.of($HasAgeAsInt).isCompliedBy($Person)).isFalse();
    }

}
