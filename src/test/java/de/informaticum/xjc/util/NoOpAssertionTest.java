package de.informaticum.xjc.util;

import static de.informaticum.xjc.util.CodeModelAnalysis.deoptionalisedTypeFor;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.Optional;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JType;
import org.junit.Test;

/**
 * Proves a known flaw: {@link CodeModelAnalysis#deoptionalisedTypeFor(com.sun.codemodel.JClass)} intends to assert that a narrowed {@link Optional} has exactly one type parameter,
 * but the assertion {@code assertThat($Narrowed.size() == 1)} lacks {@code .isTrue()} and therefore checks nothing. An (invalid) {@code Optional<String, Integer>} silently
 * yields the first type parameter.
 * <p>
 * After the fix, this test must expect an {@link AssertionError} instead.
 */
public class NoOpAssertionTest {

    @Test
    public void testInvalidlyNarrowedOptionalPassesTheAssertion() {
        final var model = new JCodeModel();
        final var $invalid = model.ref(Optional.class).narrow(model.ref(String.class), model.ref(Integer.class));
        assertThat(deoptionalisedTypeFor($invalid).map(JType::fullName)).contains("java.lang.String");
    }

}
