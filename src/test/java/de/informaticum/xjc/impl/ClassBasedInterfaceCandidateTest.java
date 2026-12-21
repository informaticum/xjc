package de.informaticum.xjc.impl;

import static com.sun.codemodel.JMod.PUBLIC;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import java.io.FileNotFoundException;
import org.junit.Test;
import com.sun.codemodel.JCodeModel;
import de.informaticum.xjc.testing.interfaces.HasName;
import de.informaticum.xjc.testing.interfaces.HasNameAndAge;
import de.informaticum.xjc.testing.interfaces.HasNameThrowingIOException;
import de.informaticum.xjc.testing.interfaces.NamesGetter;

/**
 * Unit tests of {@link ClassBasedInterfaceCandidate}; the functional tests are part of {@link de.informaticum.xjc.plugins.AutoInterfacesPluginTest}.
 */
public class ClassBasedInterfaceCandidateTest {

    /**
     * Proof of the fix of a known flaw: The messages named the rejected runtime class a "generated class", and the message on a non-interface did not name the class.
     */
    @Test
    public void rejectsNullAndNonInterfaces() {
        assertThatIllegalArgumentException().isThrownBy(() -> new ClassBasedInterfaceCandidate(null)).withMessage("The given class must be not null!");
        assertThatIllegalArgumentException().isThrownBy(() -> new ClassBasedInterfaceCandidate(String.class))
                                            .withMessage("The given class [java.lang.String] must represent an interface!");
    }

    @Test
    public void nameIsBinaryName() {
        assertThat(new ClassBasedInterfaceCandidate(HasName.class).name()).isEqualTo("de.informaticum.xjc.testing.interfaces.HasName");
    }

    @Test
    public void classAlreadyImplementingTheInterfaceComplies()
    throws Exception {
        final var $Person = new JCodeModel()._class("test.Person")._implements(HasNameAndAge.class);
        assertThat(new ClassBasedInterfaceCandidate(HasName.class).isCompliedBy($Person)).isTrue();
    }

    @Test
    public void addsTheInterface()
    throws Exception {
        final var model = new JCodeModel();
        final var $Person = model._class("test.Person");
        new ClassBasedInterfaceCandidate(HasName.class).addInterfaceInto($Person);
        assertThat($Person._implements()).toIterable().containsExactly(model.ref(HasName.class));
    }

    @Test
    public void doesNotAddTheInterfaceIfAlreadyImplemented()
    throws Exception {
        final var model = new JCodeModel();
        final var $Person = model._class("test.Person")._implements(HasNameAndAge.class);
        new ClassBasedInterfaceCandidate(HasName.class).addInterfaceInto($Person);
        assertThat($Person._implements()).toIterable().containsExactly(model.ref(HasNameAndAge.class));
    }

    @Test
    public void draft_checkedExceptionsMustBeDeclaredByTheInterface()
    throws Exception {
        final var $Thrower = new JCodeModel()._class("test.Thrower");
        $Thrower.method(PUBLIC, String.class, "getName")._throws(FileNotFoundException.class);
        assertThat(new ClassBasedInterfaceCandidate(HasName.class).isCompliedBy($Thrower)).isFalse();
        assertThat(new ClassBasedInterfaceCandidate(HasNameThrowingIOException.class).isCompliedBy($Thrower)).isTrue();
    }

    @Test
    public void draft_genericArrayTypeIsBound()
    throws Exception {
        final var model = new JCodeModel();
        final var $Person = model._class("test.Person");
        $Person.method(PUBLIC, String[].class, "getNames");
        final var candidate = new ClassBasedInterfaceCandidate(NamesGetter.class);
        assertThat(candidate.isCompliedBy($Person)).isTrue();
        candidate.addInterfaceInto($Person);
        assertThat($Person._implements()).toIterable().extracting(i -> i.fullName()).containsExactly(NamesGetter.class.getName() + "<java.lang.String>");
    }

}
