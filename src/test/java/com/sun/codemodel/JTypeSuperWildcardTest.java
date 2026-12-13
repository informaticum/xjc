package com.sun.codemodel;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.StringWriter;
import java.util.ArrayList;
import org.junit.Test;

/**
 * Tests {@link JTypeSuperWildcard}, an own extension of the code-model.
 */
public class JTypeSuperWildcardTest {

    private final JCodeModel model = new JCodeModel();

    private static String generated(final JGenerable generable) {
        final var out = new StringWriter();
        new JFormatter(out).g(generable);
        return out.toString();
    }

    @Test
    public void testName() {
        final var wildcard = new JTypeSuperWildcard(this.model.ref(Number.class));
        assertThat(wildcard.name()).isEqualTo("? super Number");
        assertThat(wildcard.fullName()).isEqualTo("? super java.lang.Number");
        assertThat(generated(wildcard)).isEqualTo("? super java.lang.Number");
    }

    /**
     * Regression test of the fixed bug: The class was derived from {@link JTypeWildcard} ({@code ? extends X}) and treated the lower bound {@code X} of {@code ? super X} like an
     * upper bound. The upper bounds of {@code ? super X} are {@link Object} and no interfaces, and {@code ? super Object} must not be generated as {@code ?}.
     */
    @Test
    public void testLowerBoundIsNoUpperBound() {
        final var $ArrayList = this.model.ref(ArrayList.class);
        final var wildcard = new JTypeSuperWildcard($ArrayList);
        assertThat(wildcard._extends()).isEqualTo(this.model.ref(Object.class));
        assertThat(wildcard._implements()).toIterable().isEmpty();
        assertThat(generated(new JTypeSuperWildcard(this.model.ref(Object.class)))).isEqualTo("? super java.lang.Object");
    }

    @Test
    public void testFurtherProperties()
    throws JClassAlreadyExistsException {
        final var $Generic = this.model._class("my.Generic");
        final var $T = $Generic.generify("T");
        final var wildcard = new JTypeSuperWildcard($T);
        assertThat(wildcard._package()).isNull();
        assertThat(wildcard.isInterface()).isFalse();
        assertThat(wildcard.isAbstract()).isFalse();
        final var $String = this.model.ref(String.class);
        assertThat(wildcard.substituteParams(new JTypeVar[] { $T }, java.util.List.of($String)).fullName()).isEqualTo("? super java.lang.String");
        final var $U = $Generic.generify("U");
        assertThat(wildcard.substituteParams(new JTypeVar[] { $U }, java.util.List.of($String))).isSameAs(wildcard);
    }

}
