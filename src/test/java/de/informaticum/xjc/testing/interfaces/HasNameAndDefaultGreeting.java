package de.informaticum.xjc.testing.interfaces;

/**
 * A {@code default} method of an interface is inherited, so no implementing class must provide it.
 */
public interface HasNameAndDefaultGreeting {

    public abstract String getName();

    public default String greeting() {
        return "Hello " + this.getName();
    }

}
