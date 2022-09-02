package de.informaticum.xjc.ast.types.overrides;

import de.informaticum.xjc.ast.types.overrides.String;

public abstract class ReturnByNested<String extends AutoCloseable> {

    public abstract String foo();

    public abstract <String> String bar();

    public static abstract interface String {
    }

}
