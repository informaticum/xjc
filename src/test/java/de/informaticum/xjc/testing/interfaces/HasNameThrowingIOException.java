package de.informaticum.xjc.testing.interfaces;

import java.io.IOException;

public interface HasNameThrowingIOException {

    public abstract String getName()
    throws IOException;

}
