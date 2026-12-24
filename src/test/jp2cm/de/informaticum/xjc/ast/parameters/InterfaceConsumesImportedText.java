package de.informaticum.xjc.ast.parameters;

import de.informaticum.xjc.ast.parameters.custom.Text;

public interface InterfaceConsumesImportedText {

    public default Text someMethod(final Text inout) {
        return inout;
    }

}
