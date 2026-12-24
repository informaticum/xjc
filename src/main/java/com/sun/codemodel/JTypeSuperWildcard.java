package com.sun.codemodel;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * As long as {@link com.sun.codemodel.JTypeWildcard} does not support a lower bound (i.e., {@code ? super X}), this class provides that missing behaviour.
 *
 * @see javax.lang.model.type.WildcardType
 */
public final class JTypeSuperWildcard
extends JClass {

    private final JClass bound;

    /**
     * Creates a new wildcard type with the given lower bound.
     *
     * @param bound
     *            the lower bound, i.e., {@code X} of {@code ? super X}
     */
    public JTypeSuperWildcard(final JClass bound) {
        super(bound.owner());
        this.bound = bound;
    }

    @Override
    public final String name() {
        return "? super " + this.bound.name();
    }

    @Override
    public final String fullName() {
        return "? super " + this.bound.fullName();
    }

    @Override
    public final JPackage _package() {
        return null;
    }

    /**
     * Returns the upper class bound of this wildcard, which is always {@link Object}: The bound of {@code ? super X} is the lower bound {@code X}.
     */
    @Override
    public final JClass _extends() {
        return this.owner().ref(Object.class);
    }

    /**
     * Returns the upper interface bounds of this wildcard, which are always none: The bound of {@code ? super X} is the lower bound {@code X}.
     */
    @Override
    public final Iterator<JClass> _implements() {
        return Collections.emptyIterator();
    }

    @Override
    public final boolean isInterface() {
        return false;
    }

    @Override
    public final boolean isAbstract() {
        return false;
    }

    @Override
    protected JClass substituteParams(final JTypeVar[] variables, final List<JClass> bindings) {
        final var nb = this.bound.substituteParams(variables, bindings);
        if (nb == this.bound) {
            return this;
        } else {
            return new JTypeSuperWildcard(nb);
        }
    }

    @Override
    public final void generate(final JFormatter f) {
        // unlike "? extends Object", "? super Object" is not equivalent to "?"
        f.p("? super").g(this.bound);
    }
}
