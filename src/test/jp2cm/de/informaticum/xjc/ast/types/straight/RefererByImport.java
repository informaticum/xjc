package de.informaticum.xjc.ast.types.straight;

import java.util.function.BiFunction;
import java.util.function.Supplier;
import de.informaticum.xjc.ast.foreign.Exception;
import de.informaticum.xjc.ast.foreign.Failure;
import de.informaticum.xjc.ast.foreign.String;
import de.informaticum.xjc.ast.foreign.Text;

public abstract class RefererByImport<X, Y extends Supplier<? extends X>, Z>
implements BiFunction<X, Y, Supplier<? extends Z>> {

    public abstract Text[][] someText() throws Failure;

    public abstract String someString() throws Exception;

}
