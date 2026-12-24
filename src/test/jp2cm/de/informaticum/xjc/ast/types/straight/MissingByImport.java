package de.informaticum.xjc.ast.types.straight;

import java.util.function.BiFunction;
import java.util.function.Supplier;
import de.informaticum.xjc.ast.missing.CType;
import de.informaticum.xjc.ast.missing.Exception;
import de.informaticum.xjc.ast.missing.Failure;
import de.informaticum.xjc.ast.missing.Foo;
import de.informaticum.xjc.ast.missing.IType;
import de.informaticum.xjc.ast.missing.String;
import de.informaticum.xjc.ast.missing.Text;
import de.informaticum.xjc.ast.missing.XType;
import de.informaticum.xjc.ast.missing.Map;

public abstract class MissingByImport<X, Y extends XType<? extends X>, Z>
extends CType<Y>
implements IType<Y>, BiFunction<X, Y, Supplier<? extends Z>> {

    public abstract Text[][] someText() throws Failure;

    public abstract String someString() throws Exception;

    public abstract Foo someFoo();

    public abstract Map.Entry someRawEntry();

    public abstract Map.Entry<?, ?> someGenericEntry();

}
