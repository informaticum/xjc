package com.sun.codemodel;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;
import org.junit.Test;

/**
 * Tests {@link JIntersectionType}, an own extension of the code-model.
 */
public class JIntersectionTypeTest {

    private final JCodeModel model = new JCodeModel();

    /**
     * Proof of a bug: {@link JIntersectionType#substituteParams(JTypeVar[], List)} compares the substituted bounds with the given {@code bindings} instead of with its own
     * bounds. If the substituted bounds coincidentally equal the bindings, the unsubstituted intersection type is returned.
     * <p>
     * This test is green as long as the bug exists. When fixing it, it must be rewritten to prove that the type variable is substituted.
     */
    @Test
    public void bug_substitutionIsSkippedIfSubstitutedBoundsEqualTheBindings()
    throws JClassAlreadyExistsException {
        final var $Generic = this.model._class("my.Generic");
        final var $T = $Generic.generify("T");
        final var $X = $Generic.generify("X");
        final var $String = this.model.ref(String.class);
        final var $Runnable = this.model.ref(Runnable.class);
        final var intersection = new JIntersectionType(List.of($T, $Runnable));
        // substituted bounds [String, Runnable] equal the bindings [String, Runnable]
        final var substituted = intersection.substituteParams(new JTypeVar[] { $T, $X }, List.of($String, $Runnable));
        assertThat(substituted).isSameAs(intersection);
        assertThat(substituted.fullName()).isEqualTo("T & java.lang.Runnable");
    }

    @Test
    public void testSubstitution()
    throws JClassAlreadyExistsException {
        final var $Generic = this.model._class("my.Generic");
        final var $T = $Generic.generify("T");
        final var $String = this.model.ref(String.class);
        final var $Runnable = this.model.ref(Runnable.class);
        final var intersection = new JIntersectionType(List.of($T, $Runnable));
        assertThat(intersection.substituteParams(new JTypeVar[] { $T }, List.of($String)).fullName()).isEqualTo("java.lang.String & java.lang.Runnable");
        // nothing to substitute
        final var $U = $Generic.generify("U");
        assertThat(intersection.substituteParams(new JTypeVar[] { $U }, List.of($String)).fullName()).isEqualTo("T & java.lang.Runnable");
    }

}
