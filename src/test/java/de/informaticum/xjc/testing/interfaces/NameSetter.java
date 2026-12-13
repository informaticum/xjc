package de.informaticum.xjc.testing.interfaces;

/**
 * {@code smoke.Person} complies with {@code NameSetter<String>}.
 */
public interface NameSetter<T> {

    public abstract void setName(T value);

}
