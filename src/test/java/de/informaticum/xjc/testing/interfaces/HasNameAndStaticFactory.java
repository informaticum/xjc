package de.informaticum.xjc.testing.interfaces;

/**
 * A {@code static} method of an interface is not inherited, so no implementing class must provide it.
 */
public interface HasNameAndStaticFactory {

    public abstract String getName();

    public static String defaultName() {
        return "anonymous";
    }

}
