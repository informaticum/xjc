package de.informaticum.xjc.util.i18n;

import static de.informaticum.xjc.api.ResourceBundleEntry.defaultLocalisedBundleFor;
import java.util.ResourceBundle;
import de.informaticum.xjc.api.ResourceBundleEntry;

/**
 * Enumeration of all i18n message keys used by the lenience-assertions.
 */
public enum LenienceMessages
implements ResourceBundleEntry {

    /**
     * The failure message if an unexpected situation breaks the XJC run.
     */
    SERIOUS_PROBLEM,

    ;

    private static final ResourceBundle RB = defaultLocalisedBundleFor(LenienceMessages.class);

    @Override
    public final ResourceBundle bundle() {
        return RB;
    }

}
