package de.informaticum.xjc.plugins.i18n;

import static de.informaticum.xjc.api.ResourceBundleEntry.defaultLocalisedBundleFor;
import java.util.ResourceBundle;
import de.informaticum.xjc.api.ResourceBundleEntry;

/**
 * Enumeration of all i18n message keys used by the {@link de.informaticum.xjc.plugins.ReusePlugin}.
 */
public enum ReusePluginMessages
implements ResourceBundleEntry {

    /* A. Description of the XJC Plugin */
    OPTION_DESCRIPTION,

    /* B. Description of the XJC Plugin's Options */
    REUSE_QNAMES_DESCRIPTION,

    /* C. Main Javadoc Contents and Javadoc Supply (@param, @throws, etc.) */

    /**
     * The note per class that the {@code QName} constants are {@code public} now.
     */
    PUBLIC_QNAMES_NOTE,
    PUBLIC_QNAMES_COMMENT,

    ;

    private static final ResourceBundle RB = defaultLocalisedBundleFor(ReusePluginMessages.class);

    @Override
    public final ResourceBundle bundle() {
        return RB;
    }

}
