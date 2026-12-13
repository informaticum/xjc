package de.informaticum.xjc.testing.interfaces;

/**
 * A parameterised super interface is not supported (yet), even though {@code smoke.Person} complies with {@code NamedSetter<String>}.
 */
public interface NamedSetter<T>
extends NameSetter<T> {

    public abstract T getName();

}
