package de.informaticum.xjc.ast.hierarchy.unresolvable;

import de.informaticum.xjc.ast.hierarchy.foo.IFoo;
import de.informaticum.xjc.ast.hierarchy.missing.IBar;

public class ClassByIFooAndMissingIBar
implements IBar, IFoo {
}
