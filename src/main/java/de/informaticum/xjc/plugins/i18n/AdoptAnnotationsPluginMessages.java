package de.informaticum.xjc.plugins.i18n;

import static de.informaticum.xjc.api.ResourceBundleEntry.defaultLocalisedBundleFor;
import java.util.ResourceBundle;
import de.informaticum.xjc.api.ResourceBundleEntry;

/**
 * Enumeration of all i18n message keys used by the {@link de.informaticum.xjc.plugins.AdoptAnnotationsPlugin}.
 */
public enum AdoptAnnotationsPluginMessages
implements ResourceBundleEntry {

    /* A. Description of the XJC Plugin */

    /* B. Description of the XJC Plugin's Options */

    /**
     * The description of the XJC option {@code -mark-generated}.
     */
    ADOPT_GENERATED_DESCRIPTION,

    /**
     * The description of the XJC option {@code -noDate}.
     */
    ADOPT_GENERATED_NODATE_DESCRIPTION,

    /**
     * The description of the XJC option {@code -Xann}.
     */
    ADOPT_GENERATED_CLASS_DESCRIPTION,

    /* C. Main Javadoc Contents and Javadoc Supply (@param, @throws, etc.) */

    /* D. Warning Messages */

    /**
     * The warning that XJC's own {@code -mark-generated} plug-in has been activated several times.
     */
    MARK_GENERATED_TWICE,

    ;

    private static final ResourceBundle RB = defaultLocalisedBundleFor(AdoptAnnotationsPluginMessages.class);

    @Override
    public final ResourceBundle bundle() {
        return RB;
    }

}
