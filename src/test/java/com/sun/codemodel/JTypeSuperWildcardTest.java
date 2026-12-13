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
     * Proof of a bug: The class was derived from {@link JTypeWildcard} ({@code ? extends X}) and treats the lower bound {@code X} of {@code ? super X} like an upper bound.
     * {@link JTypeSuperWildcard#_extends()} returns {@code X} (instead of {@link Object}), {@link JTypeSuperWildcard#_implements()} returns the interfaces of {@code X} (instead of
     * none), and {@code ? super Object} is generated as {@code ?} (correct for {@code ? extends Object} only).
     * <p>
     * This test is green as long as the bug exists. When fixing it, it must be rewritten to prove the correct bounds.
     */
    @Test
    public void bug_lowerBoundIsTreatedAsUpperBound() {
        final var $ArrayList = this.model.ref(ArrayList.class);
        final var wildcard = new JTypeSuperWildcard($ArrayList);
        assertThat(wildcard._extends()).isSameAs($ArrayList);
        assertThat(wildcard._implements()).toIterable().isNotEmpty();
        assertThat(generated(new JTypeSuperWildcard(this.model.ref(Object.class)))).isEqualTo("?");
    }

}
