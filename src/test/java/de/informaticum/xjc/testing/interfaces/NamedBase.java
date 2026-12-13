package de.informaticum.xjc.testing.interfaces;

/**
 * A runtime class to be used as super class of generated classes: it provides {@link #getName()} as an inherited implementation, but neither {@link #getNickname()} (not
 * {@code public}) nor {@link #getAge()} (not an instance method).
 */
public abstract class NamedBase {

    public String getName() {
        return "name";
    }

    protected String getNickname() {
        return "nickname";
    }

    public static int getAge() {
        return 0;
    }

}
