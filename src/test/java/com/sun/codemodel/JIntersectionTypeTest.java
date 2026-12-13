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
     * Regression test of the fixed bug in {@link JIntersectionType#substituteParams(JTypeVar[], List)}, which compared the substituted bounds with the given {@code bindings}
     * instead of with its own bounds: The type variable must also be substituted if the substituted bounds coincidentally equal the bindings.
     */
    @Test
    public void testSubstitutionEvenIfSubstitutedBoundsEqualTheBindings()
    throws JClassAlreadyExistsException {
        final var $Generic = this.model._class("my.Generic");
        final var $T = $Generic.generify("T");
        final var $X = $Generic.generify("X");
        final var $String = this.model.ref(String.class);
        final var $Runnable = this.model.ref(Runnable.class);
        final var intersection = new JIntersectionType(List.of($T, $Runnable));
        // substituted bounds [String, Runnable] equal the bindings [String, Runnable]
        final var substituted = intersection.substituteParams(new JTypeVar[] { $T, $X }, List.of($String, $Runnable));
        assertThat(substituted).isNotSameAs(intersection);
        assertThat(substituted.fullName()).isEqualTo("java.lang.String & java.lang.Runnable");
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
        assertThat(intersection.substituteParams(new JTypeVar[] { $U }, List.of($String))).isSameAs(intersection);
    }

    @Test
    public void testNamesAndBounds() {
        final var $Runnable = this.model.ref(Runnable.class);
        final var $CharSequence = this.model.ref(CharSequence.class);
        final var $Number = this.model.ref(Number.class);
        final var interfaces = new JIntersectionType(List.of($Runnable, $CharSequence));
        assertThat(interfaces.name()).isEqualTo("Runnable & CharSequence");
        assertThat(interfaces.fullName()).isEqualTo("java.lang.Runnable & java.lang.CharSequence");
        assertThat(interfaces._package()).isNull();
        assertThat(interfaces.isInterface()).isFalse();
        assertThat(interfaces.isAbstract()).isFalse();
        // the first bound is an interface, so the class bound is Object
        assertThat(interfaces._extends().fullName()).isEqualTo("java.lang.Object");
        // the first bound is a class, so it is the class bound
        final var withClass = new JIntersectionType(List.of($Number, $Runnable));
        assertThat(withClass._extends()).isSameAs($Number);
        // the interface bounds are the interfaces of all bounds (similar to JTypeVar)
        assertThat(withClass._implements()).toIterable().extracting(JClass::fullName).contains("java.io.Serializable");
    }

}
