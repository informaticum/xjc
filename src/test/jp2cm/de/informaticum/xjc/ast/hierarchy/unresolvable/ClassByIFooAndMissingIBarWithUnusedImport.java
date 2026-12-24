package de.informaticum.xjc.ast.hierarchy.unresolvable;

import de.informaticum.xjc.ast.hierarchy.foo.IFoo;
import de.informaticum.xjc.ast.hierarchy.missing.IBar;
import de.informaticum.xjc.ast.hierarchy.missing.IBaz;

public class ClassByIFooAndMissingIBarWithUnusedImport
implements IBar, IFoo {
}
