package de.informaticum.xjc.testing.interfaces;

/**
 * Fits the generated class {@code catalogue.inheritance.Leaf} of the schema {@code /xsd/inheritance.xsd}: {@code getCount()} is declared by {@code Leaf} itself,
 * {@code getName()} is inherited from {@code Middle}.
 */
public interface HasNameAndCount {

    public abstract String getName();

    public abstract int getCount();

}
