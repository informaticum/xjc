package com.sun.codemodel;

import static de.informaticum.xjc.util.Assertions.assertTrue;
import static java.lang.String.join;
import static java.util.stream.Collectors.toList;
import java.util.Iterator;
import java.util.List;
import de.informaticum.xjc.util.IterationUtil;

/**
 * As long as {@link com.sun.codemodel.JTypeVar#bound(JClass)} does not support intersection types (i.e., {@code public <T extends AutoCloseable & Runnable> foo(T param)}), this
 * class provides that missing behaviour. In detail, this class provides the part of the intersection type declaration and is intended to be used as the bound type of a
 * {@link com.sun.codemodel.JTypeVar}.
 *
 * @see javax.lang.model.type.IntersectionType
 */
public final class JIntersectionType
extends JClass {

    private final List<? extends JClass> bounds;

    private static final <E> List<E> assertBoundsRequirements(final List<E> list) {
        assertTrue(list != null && list.size() >= 2, () -> "An intersection type must have at least two bounds, but found: " + list);
        return list;
    }

    /**
     * Creates a new intersection type of the given bounds.
     *
     * @param bounds
     *            the bounds of the intersection type (at least two)
     */
    public JIntersectionType(final List<? extends JClass> bounds) {
        super(assertBoundsRequirements(bounds).get(0).owner());
        this.bounds = bounds;
    }

    @Override
    public final String name() {
        return join(" & ", this.bounds.stream().map(JClass::name).collect(toList()));
    }

    @Override
    public final String fullName() {
        return join(" & ", this.bounds.stream().map(JClass::fullName).collect(toList()));
    }

    /**
     * @implNote Similar to {@link com.sun.codemodel.JTypeVar#_package()}, this method returns {@code null}.
     */
    @Override
    public final JPackage _package() {
        return null;
    }

    /**
     * Returns the class bound of this entity.
     *
     * @implSpec According to <a href="https://docs.oracle.com/javase/specs/jls/se11/html/jls-4.html#jls-4.4">JLS 11, Sec. 4.4 Type Variables</a>, a type variable might be bound to
     *           at most one class. And further, such a class is specified at first position (followed by any number of further interfaces). Thus, the first bound element is used
     *           to identify the {@link JClass} representing the superclass of this entity.
     */
    @Override
    public final JClass _extends() {
        final var first = this.bounds.get(0);
        return first.isInterface() || first.isArray() ? this.owner().ref(Object.class) : first;
    }

    /**
     * Returns the interface bounds of this entity.
     */
    @Override
    public final Iterator<JClass> _implements() {
        return this.bounds.stream().map(JClass::_implements).flatMap(IterationUtil::streamOf).collect(toList()).iterator();
    }

    /**
     * @implNote Similar to {@link com.sun.codemodel.JTypeVar#isInterface()}, this method returns {@code null}.
     */
    @Override
    public final boolean isInterface() {
        // TODO: return this.bounds.get(0).isInterface();
        return false;
    }

    /**
     * @implNote Similar to {@link com.sun.codemodel.JTypeVar#isAbstract()}, this method returns {@code null}.
     */
    @Override
    public final boolean isAbstract() {
        // TODO: return this.bounds.get(0).isAbstract();
        return false;
    }

    /**
     * @implNote Similar to {@link com.sun.codemodel.JTypeWildcard}, this method returns {@code this} if no bound changes by the substitution.
     */
    @Override
    protected JClass substituteParams(final JTypeVar[] variables, final List<JClass> bindings) {
        final var nb = this.bounds.stream().map(b -> b.substituteParams(variables, bindings)).collect(toList());
        if (nb.equals(this.bounds)) {
            return this;
        } else {
            return new JIntersectionType(nb);
        }
    }

    @Override
    public final void generate(final JFormatter f) {
        f.g(this.bounds.get(0));
        for (var i = 1; i < this.bounds.size(); i++) {
            f.p(" & ").g(this.bounds.get(i));
        }
    }

}
