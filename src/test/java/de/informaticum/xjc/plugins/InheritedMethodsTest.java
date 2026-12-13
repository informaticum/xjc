package de.informaticum.xjc.plugins;

import static com.sun.codemodel.ClassType.INTERFACE;
import static com.sun.codemodel.JMod.PUBLIC;
import static de.informaticum.xjc.plugins.AutoInterfacesPluginTest.interfacesOf;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.io.UncheckedIOException;
import com.sun.codemodel.JCodeModel;
import de.informaticum.xjc.api.InterfaceCandidate;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;
import de.informaticum.xjc.testing.interfaces.HasNameAndCount;
import de.informaticum.xjc.testing.interfaces.HasNameAndEquals;
import org.junit.Test;

/**
 * Proof of the fix of a known flaw: The interface candidates of the {@link AutoInterfacesPlugin} only looked for methods declared by the generated class itself. Methods inherited
 * from a super class (generated or not, including {@link Object}) were ignored, so compliant classes were not identified as such. Now, the super classes are considered too.
 */
public class InheritedMethodsTest {

    private static void assertCompiles(final XjcResult result) {
        try (final var compiled = result.compile()) {
            assertThat(compiled).isNotNull();
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Test
    public void methodInheritedFromGeneratedSuperClassIsConsidered() {
        final var result = XjcRunner.forSchema("/xsd/inheritance.xsd")
                                    .args("-informaticum-xjc-autointerfaces", "-autointerfaces-candidates", HasNameAndCount.class.getName())
                                    .run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source("catalogue/inheritance/Leaf.java")).contains("public int getCount()").doesNotContain("getName()");
        assertThat(interfacesOf(result, "catalogue.inheritance.Leaf")).containsExactly(HasNameAndCount.class.getName());
        assertCompiles(result);
    }

    @Test
    public void methodInheritedFromObjectIsConsidered() {
        final var result = XjcRunner.forSchema("/xsd/smoke.xsd")
                                    .args("-p", "smoke", "-informaticum-xjc-autointerfaces", "-autointerfaces-candidates", HasNameAndEquals.class.getName())
                                    .run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(interfacesOf(result, "smoke.Person")).containsExactly(HasNameAndEquals.class.getName());
        assertCompiles(result);
    }

    @Test
    public void definedClassBasedCandidateConsidersInheritedMethod()
    throws Exception {
        final var model = new JCodeModel();
        final var $HasName = model._class(PUBLIC, "test.HasName", INTERFACE);
        $HasName.method(PUBLIC, String.class, "getName");
        final var $Base = model._class("test.Base");
        $Base.method(PUBLIC, String.class, "getName");
        final var $Person = model._class("test.Person")._extends($Base);
        assertThat(InterfaceCandidate.of($HasName).isCompliedBy($Base)).isTrue();
        assertThat(InterfaceCandidate.of($HasName).isCompliedBy($Person)).isTrue();
    }

}
