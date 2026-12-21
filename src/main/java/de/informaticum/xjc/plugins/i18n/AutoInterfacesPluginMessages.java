package de.informaticum.xjc.plugins.i18n;

import static de.informaticum.xjc.api.ResourceBundleEntry.defaultLocalisedBundleFor;
import java.util.ResourceBundle;
import de.informaticum.xjc.api.ResourceBundleEntry;

/**
 * Enumeration of all i18n messages keys used by the {@link de.informaticum.xjc.plugins.AutoInterfacesPlugin}.
 */
public enum AutoInterfacesPluginMessages
implements ResourceBundleEntry {

    /* A. Description of the XJC Plugin */

    /**
     * The description of the {@linkplain de.informaticum.xjc.plugins.AutoInterfacesPlugin auto-interfaces plug-in}.
     */
    OPTION_DESCRIPTION,

    /* B. Description of the XJC Plugin's Options */

    /**
     * The description of the XJC option {@code -autointerfaces-candidates}.
     */
    NAMED_CANDIDATES_DESCRIPTION,

    /* C. Main Javadoc Contents and Javadoc Supply (@param, @throws, etc.) */

    /* D. Warnings */

    /**
     * The warning that an interface candidate is unknown and, thus, not added to any class.
     */
    UNKNOWN_CANDIDATE,

    ;

    private static final ResourceBundle RB = defaultLocalisedBundleFor(AutoInterfacesPluginMessages.class);

    @Override
    public final ResourceBundle bundle() {
        return RB;
    }

}
