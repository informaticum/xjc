package de.informaticum.xjc.testing.interfaces;

import java.util.List;

/**
 * {@code smoke.Person#getNickname()} returns {@code List<String>}, which is contained by {@code List<? extends CharSequence>}.
 */
public interface HasNicknames {

    public abstract List<? extends CharSequence> getNickname();

}
