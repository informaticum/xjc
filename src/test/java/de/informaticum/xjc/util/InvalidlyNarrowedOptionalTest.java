package de.informaticum.xjc.util;

import static de.informaticum.xjc.util.CodeModelAnalysis.deoptionalisedTypeFor;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import java.util.Optional;
import org.junit.Test;
import com.sun.codemodel.JCodeModel;

/**
 * {@link CodeModelAnalysis#deoptionalisedTypeFor(com.sun.codemodel.JClass)} asserts that a narrowed {@link Optional} has exactly one type parameter. An (invalid)
 * {@code Optional<String, Integer>} is rejected instead of silently yielding its first type parameter.
 */
public class InvalidlyNarrowedOptionalTest {

    @Test
    public void testInvalidlyNarrowedOptionalIsRejected() {
        final var model = new JCodeModel();
        final var $invalid = model.ref(Optional.class).narrow(model.ref(String.class), model.ref(Integer.class));
        assertThatExceptionOfType(AssertionError.class).isThrownBy(() -> deoptionalisedTypeFor($invalid));
    }

}
