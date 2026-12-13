package de.informaticum.xjc.testing.interfaces;

/**
 * A method with own type parameters is not supported (yet).
 */
public interface GenericMethod {

    public abstract <F extends CharSequence> F getName();

}
