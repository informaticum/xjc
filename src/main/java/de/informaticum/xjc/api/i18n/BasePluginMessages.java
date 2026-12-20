package de.informaticum.xjc.api.i18n;

import static de.informaticum.xjc.api.ResourceBundleEntry.defaultLocalisedBundleFor;
import java.util.ResourceBundle;
import de.informaticum.xjc.api.ResourceBundleEntry;

/**
 * Enumeration of all i18n message keys used by the {@link de.informaticum.xjc.api.BasePlugin}.
 */
public enum BasePluginMessages
implements ResourceBundleEntry {

    /* D. Warning Messages */

    /**
     * The warning that a plug-in has been activated without any of its options that generate or modify code.
     */
    PLUGIN_WITHOUT_OPTION,

    ;

    private static final ResourceBundle RB = defaultLocalisedBundleFor(BasePluginMessages.class);

    @Override
    public final ResourceBundle bundle() {
        return RB;
    }

}
