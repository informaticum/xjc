package de.informaticum.xjc.plugins.i18n;

import static de.informaticum.xjc.api.ResourceBundleEntry.defaultLocalisedBundleFor;
import java.util.ResourceBundle;
import de.informaticum.xjc.api.ResourceBundleEntry;

/**
 * Enumeration of all i18n messages keys used by the {@link de.informaticum.xjc.plugins.AssignmentPlugin}.
 */
public enum AssignmentPluginMessages
implements ResourceBundleEntry {

    /* A. Description of the XJC Plugin */

    /* B. Description of the XJC Plugin's Options */
    PECS_PARAMETERS_DESCRIPTION,
    NOTNULL_COLLECTIONS_DESCRIPTION,
    UNMODIFIABLE_COLLECTIONS_DESCRIPTION,
    DEFENSIVE_COPIES_DESCRIPTION,

    /* C. Main Javadoc Contents and Javadoc Supply (@param, @throws, etc.) */
    INITIALISATION_BEGIN,
    FIELD_INITIALISATION,
    INITIALISATION_END,

    /**
     * The {@code @param} text of the new value for a primitive field.
     */
    PRIMITIVE_FIELD,
    DEFAULTED_FIELD,
    OPTIONAL_FIELD,
    REQUIRED_FIELD,
    ILLEGAL_ARGUMENT,

    ;

    private static final ResourceBundle RB = defaultLocalisedBundleFor(AssignmentPluginMessages.class);

    @Override
    public final ResourceBundle bundle() {
        return RB;
    }

}
