package de.informaticum.xjc.testing.interfaces;

/**
 * Every class complies with {@link Object#equals(Object)}, even if it does not declare that method itself.
 */
public interface HasNameAndEquals {

    public abstract String getName();

    @Override
    public abstract boolean equals(Object other);

}
