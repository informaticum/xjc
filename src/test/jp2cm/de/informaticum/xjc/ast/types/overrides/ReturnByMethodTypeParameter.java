package de.informaticum.xjc.ast.types.overrides;

import de.informaticum.xjc.ast.types.overrides.String;

public abstract class ReturnByMethodTypeParameter {

    public abstract String foo();

    public abstract <String> String bar();

}
