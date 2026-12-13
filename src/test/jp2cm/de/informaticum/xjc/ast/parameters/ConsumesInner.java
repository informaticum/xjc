package de.informaticum.xjc.ast.parameters;

public class ConsumesInner {

    public Inner someMethod(final Inner inout) {
        return inout;
    }

    public enum Inner {
        I;
    }

}
