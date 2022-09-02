package com.sun.codemodel;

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
     * Returns the class bound of this variable.
     * <p>
     * If no bound is given, this method returns {@link Object}.
     */
    @Override
    public final JClass _extends() {
        if (this.bound != null) {
            return this.bound;
        } else {
            return this.owner().ref(Object.class);
        }
    }

    /**
     * Returns the interface bounds of this variable.
     */
    @Override
    public final Iterator<JClass> _implements() {
        return this.bound._implements();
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
        if (this.bound._extends() == null) {
            f.p("?"); // instead of "? super Object"
        } else {
            f.p("? super").g(this.bound);
        }
    }
}
