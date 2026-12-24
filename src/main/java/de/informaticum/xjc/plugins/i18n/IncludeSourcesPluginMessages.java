package de.informaticum.xjc.plugins.i18n;

import static de.informaticum.xjc.api.ResourceBundleEntry.defaultLocalisedBundleFor;
import java.util.ResourceBundle;
import de.informaticum.xjc.api.ResourceBundleEntry;

/**
 * Enumeration of all i18n messages keys used by the {@link de.informaticum.xjc.plugins.IncludeSourcesPlugin}.
 */
public enum IncludeSourcesPluginMessages
implements ResourceBundleEntry {

    /* A. Description of the XJC Plugin */

    /**
     * The description of the {@linkplain de.informaticum.xjc.plugins.IncludeSourcesPlugin include-sources plug-in}.
     */
    OPTION_DESCRIPTION,

    /* B. Description of the XJC Plugin's Options */

    /**
     * The description of the XJC option {@code -sources-folder}.
     */
    SOURCES_ROOT_FOLDER_DESCRIPTION,

    /* C. Main Javadoc Contents and Javadoc Supply (@param, @throws, etc.) */

    ;

    private static final ResourceBundle RB = defaultLocalisedBundleFor(IncludeSourcesPluginMessages.class);

    @Override
    public final ResourceBundle bundle() {
        return RB;
    }

}
