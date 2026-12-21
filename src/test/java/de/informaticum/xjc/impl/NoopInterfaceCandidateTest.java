package de.informaticum.xjc.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import org.junit.Test;
import com.sun.codemodel.JCodeModel;

public class NoopInterfaceCandidateTest {

    @Test
    public void rejectsInvalidNames() {
        assertThatIllegalArgumentException().isThrownBy(() -> new NoopInterfaceCandidate(null)).withMessage("The given FQCN [null] must be not null!");
        assertThatIllegalArgumentException().isThrownBy(() -> new NoopInterfaceCandidate(" ")).withMessage("The given FQCN [ ] must be not blank!");
        assertThatIllegalArgumentException().isThrownBy(() -> new NoopInterfaceCandidate("no.such-interface"))
                                            .withMessage("The given FQCN [no.such-interface] must be a syntactically valid qualified name in Java!");
    }

    @Test
    public void isNeverCompliedByAndNeverAdded()
    throws Exception {
        final var $Person = new JCodeModel()._class("test.Person");
        final var candidate = new NoopInterfaceCandidate("no.such.Interface");
        assertThat(candidate.name()).isEqualTo("no.such.Interface");
        assertThat(candidate.isKnownIn($Person.owner())).isFalse();
        assertThat(candidate.isCompliedBy($Person)).isFalse();
        candidate.addInterfaceInto($Person);
        assertThat($Person._implements()).isExhausted();
    }

}
