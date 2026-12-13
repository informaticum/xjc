package de.informaticum.xjc.ast.types.overrides;

public abstract class ReturnByPackageImplicit {

    public abstract String foo() throws Exception;

    public abstract <String, Exception extends java.lang.Throwable> String bar() throws Exception;

}
