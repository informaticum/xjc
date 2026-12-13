package de.informaticum.xjc.ast.parameters;

public class ConsumesFQInner {

    public ConsumesFQInner.Inner someMethod(final ConsumesFQInner.Inner inout) {
        return inout;
    }

    public enum Inner {
        I;
    }

}
