package de.informaticum.xjc.testing.interfaces;

/**
 * All own methods are complied by {@code smoke.Person}, but the super interface is not.
 */
public interface HasBirthdayAndName
extends HasNameAndBirthday {

    @Override
    public abstract String getName();

}
