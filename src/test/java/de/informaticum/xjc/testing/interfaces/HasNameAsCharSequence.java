package de.informaticum.xjc.testing.interfaces;

/**
 * {@code smoke.Person#getName()} returns {@code String}, a covariant return type.
 */
public interface HasNameAsCharSequence {

    public abstract CharSequence getName();

}
