package de.informaticum.xjc.ast.types.straight;

import java.util.function.BiFunction;
import java.util.function.Supplier;

public abstract class RefererByFQCN<X, Y extends Supplier<? extends X>, Z>
implements BiFunction<X, Y, Supplier<? extends Z>> {

    public abstract de.informaticum.xjc.ast.foreign.Text[][] someText();

    public abstract de.informaticum.xjc.ast.foreign.String someString();

}
