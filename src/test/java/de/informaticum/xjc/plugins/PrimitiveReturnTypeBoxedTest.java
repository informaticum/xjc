package de.informaticum.xjc.plugins;

import static com.sun.codemodel.ClassType.INTERFACE;
import static com.sun.codemodel.JMod.PUBLIC;
import static de.informaticum.xjc.plugins.AutoInterfacesPluginTest.interfacesOf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import org.junit.Test;
import com.sun.codemodel.JCodeModel;
import de.informaticum.xjc.api.InterfaceCandidate;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.interfaces.HasAgeAsNumber;

/**
 * Proof of a known flaw: The interface candidates of the {@link AutoInterfacesPlugin} compare return types after boxing them. Thus, a primitive return type (e.g., {@code int}) is
 * considered compliant with a reference return type (e.g., {@code Number}), but in Java it does not override such a method; the generated code does not compile.
 * <p>
 * This test is green as long as the bug exists. When fixing it, it must be rewritten to prove that such interface candidates are skipped.
 */
public class PrimitiveReturnTypeBoxedTest {

    @Test
    public void classBasedCandidateIsAddedButDoesNotCompile() {
        final var result = XjcRunner.forSchema("/xsd/smoke.xsd")
                                    .args("-p", "smoke", "-informaticum-xjc-autointerfaces", "-autointerfaces-candidates", HasAgeAsNumber.class.getName())
                                    .run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(interfacesOf(result, "smoke.Person")).containsExactly(HasAgeAsNumber.class.getName());
        assertThatExceptionOfType(AssertionError.class).isThrownBy(result::compile).withMessageContaining("[compiler.err.does.not.override.abstract]");
    }

    @Test
    public void definedClassBasedCandidateIsCompliedBy()
    throws Exception {
        final var model = new JCodeModel();
        final var $HasAgeAsNumber = model._class(PUBLIC, "test.HasAgeAsNumber", INTERFACE);
        $HasAgeAsNumber.method(PUBLIC, Number.class, "getAge");
        final var $Person = model._class("test.Person");
        $Person.method(PUBLIC, int.class, "getAge");
        assertThat(InterfaceCandidate.of($HasAgeAsNumber).isCompliedBy($Person)).isTrue();
    }

}
