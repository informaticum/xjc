package de.informaticum.xjc.api.i18n;

import static de.informaticum.xjc.api.ResourceBundleEntry.defaultLocalisedBundleFor;
import java.util.ResourceBundle;
import de.informaticum.xjc.api.PluginWithXjcOptions;
import de.informaticum.xjc.api.ResourceBundleEntry;

/**
 * Enumeration of all i18n message keys used by the {@link PluginWithXjcOptions}.
 */
public enum PluginWithXjcOptionsMessages
implements ResourceBundleEntry {

    /**
     * The introduction of the {@linkplain PluginWithXjcOptions#getCadgerArguments() cadger arguments} within the usage information of a plug-in.
     */
    ADDITIONAL_ARGUMENTS_INTRODUCTION,

    ;

    private static final ResourceBundle RB = defaultLocalisedBundleFor(PluginWithXjcOptionsMessages.class);

    @Override
    public final ResourceBundle bundle() {
        return RB;
    }

}
