package de.informaticum.xjc.testing.interfaces;

import java.util.List;

/**
 * A lower bounded wildcard is not supported (yet).
 */
public interface HasNicknamesOfSuperType {

    public abstract List<? super String> getNickname();

}
