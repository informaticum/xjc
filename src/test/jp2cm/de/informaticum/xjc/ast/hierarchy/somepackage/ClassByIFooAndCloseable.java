package de.informaticum.xjc.ast.hierarchy.somepackage;

import java.io.Closeable;
import java.io.IOException;
import de.informaticum.xjc.ast.hierarchy.foo.IFoo;

public class ClassByIFooAndCloseable
implements IFoo, Closeable {

    @Override
    public void close()
    throws IOException {
    }

}
