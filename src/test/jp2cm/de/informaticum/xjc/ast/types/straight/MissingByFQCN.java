package de.informaticum.xjc.ast.types.straight;

import java.util.function.BiFunction;
import java.util.function.Supplier;

public abstract class MissingByFQCN<X, Y extends de.informaticum.xjc.ast.missing.XType<? extends X>, Z>
extends de.informaticum.xjc.ast.missing.CType<Y>
implements de.informaticum.xjc.ast.missing.IType<Y>, BiFunction<X, Y, Supplier<? extends Z>> {

    public abstract de.informaticum.xjc.ast.missing.Text[][] someText() throws de.informaticum.xjc.ast.missing.Failure;

    public abstract de.informaticum.xjc.ast.missing.String someString() throws de.informaticum.xjc.ast.missing.Exception;

    public abstract de.informaticum.xjc.ast.missing.Foo someFoo();

    public abstract de.informaticum.xjc.ast.missing.Map.Entry someRawEntry();

    public abstract de.informaticum.xjc.ast.missing.Map.Entry<?, ?> someGenericEntry();

}
