package de.informaticum.xjc.ast.types.overrides;

import de.informaticum.xjc.ast.types.overrides.String;

public abstract class ReturnByNested<String extends AutoCloseable> {

    public abstract String foo() throws Exception;

    public abstract <String, Exception extends java.lang.Throwable> String bar() throws Exception;

    public static abstract interface String {
    }

    public static class Exception extends Throwable {
    }

}
