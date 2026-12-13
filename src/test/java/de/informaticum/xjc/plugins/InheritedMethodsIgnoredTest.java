package de.informaticum.xjc.plugins;

import static com.sun.codemodel.ClassType.INTERFACE;
import static com.sun.codemodel.JMod.PUBLIC;
import static de.informaticum.xjc.plugins.AutoInterfacesPluginTest.interfacesOf;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import com.sun.codemodel.JCodeModel;
import de.informaticum.xjc.api.InterfaceCandidate;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.interfaces.HasNameAndCount;
import de.informaticum.xjc.testing.interfaces.HasNameAndEquals;

/**
 * Proof of a known flaw: The interface candidates of the {@link AutoInterfacesPlugin} only look for methods declared by the generated class itself. Methods inherited from a super
 * class (generated or not, including {@link Object}) are ignored, so compliant classes are not identified as such.
 * <p>
 * This test is green as long as the bug exists. When fixing it, it must be rewritten to prove that the interfaces are added (and the generated code compiles).
 */
public class InheritedMethodsIgnoredTest {

    @Test
    public void methodInheritedFromGeneratedSuperClassIsIgnored() {
        final var result = XjcRunner.forSchema("/xsd/inheritance.xsd")
                                    .args("-informaticum-xjc-autointerfaces", "-autointerfaces-candidates", HasNameAndCount.class.getName())
                                    .run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source("catalogue/inheritance/Leaf.java")).contains("public int getCount()").doesNotContain("getName()");
        assertThat(interfacesOf(result, "catalogue.inheritance.Leaf")).isEmpty();
    }

    @Test
    public void methodInheritedFromObjectIsIgnored() {
        final var result = XjcRunner.forSchema("/xsd/smoke.xsd")
                                    .args("-p", "smoke", "-informaticum-xjc-autointerfaces", "-autointerfaces-candidates", HasNameAndEquals.class.getName())
                                    .run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(interfacesOf(result, "smoke.Person")).isEmpty();
    }

    @Test
    public void definedClassBasedCandidateIgnoresInheritedMethod()
    throws Exception {
        final var model = new JCodeModel();
        final var $HasName = model._class(PUBLIC, "test.HasName", INTERFACE);
        $HasName.method(PUBLIC, String.class, "getName");
        final var $Base = model._class("test.Base");
        $Base.method(PUBLIC, String.class, "getName");
        final var $Person = model._class("test.Person")._extends($Base);
        assertThat(InterfaceCandidate.of($HasName).isCompliedBy($Base)).isTrue();
        assertThat(InterfaceCandidate.of($HasName).isCompliedBy($Person)).isFalse();
    }

}
