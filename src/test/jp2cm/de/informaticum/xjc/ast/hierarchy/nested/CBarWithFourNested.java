package de.informaticum.xjc.ast.hierarchy.nested;

import de.informaticum.xjc.ast.hierarchy.bar.IBar;
import de.informaticum.xjc.ast.hierarchy.foo.IFoo;

public class CBarWithFourNested
implements IBar {

    public static enum EBar
    implements IBar {
    }

    public enum EFooBar
    implements IFoo, IBar {
    }

    public interface IOther
    extends IFoo, IBar {
    }

    public enum EOther
    implements IOther {
    }

}
