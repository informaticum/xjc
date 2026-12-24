package de.informaticum.xjc.ast.types.overrides;

import de.informaticum.xjc.ast.types.overrides.String;
import de.informaticum.xjc.ast.types.overrides.Exception;

public abstract class ReturnByPackageImport {

    public abstract String foo() throws Exception;

    public abstract <String, Exception extends java.lang.Throwable> String bar() throws Exception;

}
