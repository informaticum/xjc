package de.informaticum.xjc.testing.interfaces;

/**
 * {@code smoke.Person} returns {@code String} and {@code List<String>}, which do not fit into the same type argument.
 */
public interface InconsistentGetters<T> {

    public abstract T getName();

    public abstract T getNickname();

}
