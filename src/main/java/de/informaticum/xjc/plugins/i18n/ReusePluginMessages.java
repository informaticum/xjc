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

    /**
     * The description of the {@linkplain de.informaticum.xjc.plugins.ReusePlugin reuse plug-in}.
     */
    OPTION_DESCRIPTION,

    /* B. Description of the XJC Plugin's Options */

    /**
     * The description of the XJC option {@code -reuse-qnames}.
     */
    REUSE_QNAMES_DESCRIPTION,

    /* C. Main Javadoc Contents and Javadoc Supply (@param, @throws, etc.) */

    /**
     * The note per class that the {@code QName} constants are {@code public} now.
     */
    PUBLIC_QNAMES_NOTE,

    /**
     * The comment within the {@code @Generated} annotation of a {@code QName} constant that has been set {@code public}.
     */
    PUBLIC_QNAMES_COMMENT,

    ;

    private static final ResourceBundle RB = defaultLocalisedBundleFor(ReusePluginMessages.class);

    @Override
    public final ResourceBundle bundle() {
        return RB;
    }

}
