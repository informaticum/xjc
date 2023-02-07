package de.informaticum.xjc.ast.types.overrides;

import de.informaticum.xjc.ast.types.overrides.String;

public abstract class ReturnByTypeParameter<String extends AutoCloseable, Exception extends Throwable> {

    public abstract String foo() throws Exception;

    public abstract <String, Exception extends Throwable> String bar() throws Exception;

}
