package de.informaticum.xjc.testing.interfaces;

/**
 * {@code smoke.Person#getAge()} returns {@code int}; boxed, it would be assignable to {@code Number}, but a primitive return type never overrides a reference return type.
 */
public interface HasAgeAsNumber {

    public abstract Number getAge();

}
