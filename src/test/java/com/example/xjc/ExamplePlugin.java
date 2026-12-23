package com.example.xjc;

import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.List;
import java.util.Map.Entry;
import com.sun.tools.xjc.outline.ClassOutline;
import de.informaticum.xjc.api.BasePlugin;
import de.informaticum.xjc.api.CommandLineArgument;
import de.informaticum.xjc.api.XjcOption;

public final class ExamplePlugin
extends BasePlugin {

    // an instance field, never a static one, since the option holds its activation state
    private final CommandLineArgument optionDeprecateClasses = new CommandLineArgument("example-deprecate-classes", "Marks each generated class as deprecated. Default: false");

    @Override
    public Entry<String, String> getOptionEntry() {
        return new SimpleImmutableEntry<>("example", "Demonstrates an own XJC plug-in.");
    }

    @Override
    public List<XjcOption> getPluginArguments() {
        return List.of(this.optionDeprecateClasses);
    }

    @Override
    protected boolean runClass(final ClassOutline clazz) {
        this.optionDeprecateClasses.doOnActivation(this::deprecate, clazz);
        return true;
    }

    private void deprecate(final ClassOutline clazz) {
        clazz.getImplClass().annotate(Deprecated.class);
    }

}
