package de.informaticum.xjc.testing.interfaces;

/**
 * {@code smoke.Person} complies with {@code ValueGetter<String>}, the type argument is bound by the return type.
 */
public interface ValueGetter<T> {

    public abstract T getName();

}
