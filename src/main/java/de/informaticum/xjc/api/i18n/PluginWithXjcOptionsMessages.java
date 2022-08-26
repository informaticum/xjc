package de.informaticum.xjc.api.i18n;

import static de.informaticum.xjc.api.ResourceBundleEntry.defaultLocalisedBundleFor;
import java.util.ResourceBundle;
import de.informaticum.xjc.api.PluginWithXjcOptions;
import de.informaticum.xjc.api.ResourceBundleEntry;

/**
 * Enumeration of all i18n messages keys used by the {@link PluginWithXjcOptions}.
 */
public enum PluginWithXjcOptionsMessages
implements ResourceBundleEntry {

    ADDITIONAL_ARGUMENTS_INTRODUCTION,

    ;

    private static final ResourceBundle RB = defaultLocalisedBundleFor(PluginWithXjcOptionsMessages.class);

    @Override
    public final ResourceBundle bundle() {
        return RB;
    }

}
