package de.informaticum.xjc.api;

import static com.sun.codemodel.ClassType.INTERFACE;
import static com.sun.codemodel.JMod.PUBLIC;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import org.junit.Test;
import com.sun.codemodel.JCodeModel;
import de.informaticum.xjc.impl.ClassBasedInterfaceCandidate;
import de.informaticum.xjc.impl.JDefinedClassBasedInterfaceCandidate;
import de.informaticum.xjc.testing.interfaces.HasName;

public class InterfaceCandidateTest {

    @Test
    public void ofDefinedClass()
    throws Exception {
        final var $HasName = new JCodeModel()._class(PUBLIC, "test.HasName", INTERFACE);
        assertThat(InterfaceCandidate.of($HasName)).isInstanceOf(JDefinedClassBasedInterfaceCandidate.class).extracting(InterfaceCandidate::name).isEqualTo("test.HasName");
    }

    @Test
    public void ofClass() {
        assertThat(InterfaceCandidate.of(HasName.class)).isInstanceOf(ClassBasedInterfaceCandidate.class).extracting(InterfaceCandidate::name)
                                                        .isEqualTo(HasName.class.getName());
    }

    @Test
    public void ofInvalidName() {
        assertThatIllegalArgumentException().isThrownBy(() -> InterfaceCandidate.of((String) null)).withMessage("The given FQCN [null] must be not null!");
        assertThatIllegalArgumentException().isThrownBy(() -> InterfaceCandidate.of("")).withMessage("The given FQCN [] must be not blank!");
        assertThatIllegalArgumentException().isThrownBy(() -> InterfaceCandidate.of("1st.Interface"))
                                            .withMessage("The given FQCN [1st.Interface] must be a syntactically valid qualified name in Java!");
    }

    @Test
    public void isKnownIn() {
        assertThat(InterfaceCandidate.of(HasName.class.getName()).isKnownIn(new JCodeModel())).isTrue();
        assertThat(InterfaceCandidate.of("no.such.Interface").isKnownIn(new JCodeModel())).isFalse();
    }

    @Test
    public void ofNameOfRuntimeClass() {
        assertThat(InterfaceCandidate.of(HasName.class.getName())).isInstanceOf(ClassBasedInterfaceCandidate.class);
        assertThatIllegalArgumentException().isThrownBy(() -> InterfaceCandidate.of("java.lang.String"))
                                            .withMessage("The given class [java.lang.String] must represent an interface!");
    }

    @Test
    public void ofNameDefinedInTheCodeModel()
    throws Exception {
        final var model = new JCodeModel();
        final var $HasName = model._class(PUBLIC, "test.HasName", INTERFACE);
        $HasName.method(PUBLIC, String.class, "getName");
        final var $Person = model._class("test.Person");
        final var $Anonymous = model._class("test.Anonymous");
        $Person.method(PUBLIC, String.class, "getName");
        final var candidate = InterfaceCandidate.of("test.HasName");
        assertThat(candidate.name()).isEqualTo("test.HasName");
        assertThat(candidate.isKnownIn(model)).isTrue();
        assertThat(candidate.isKnownIn(new JCodeModel())).isFalse();
        assertThat(candidate.isCompliedBy($Person)).isTrue();
        assertThat(candidate.isCompliedBy($Anonymous)).isFalse();
        candidate.addInterfaceInto($Person);
        assertThat($Person._implements()).toIterable().containsExactly($HasName);
    }

    @Test
    public void ofNameUnknownToTheCodeModel()
    throws Exception {
        final var $Person = new JCodeModel()._class("test.Person");
        final var candidate = InterfaceCandidate.of("test.HasName");
        assertThat(candidate.name()).isEqualTo("test.HasName");
        assertThat(candidate.isCompliedBy($Person)).isFalse();
        candidate.addInterfaceInto($Person);
        assertThat($Person._implements()).isExhausted();
    }

}
