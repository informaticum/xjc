package de.informaticum.xjc.plugins.i18n;

import static de.informaticum.xjc.api.ResourceBundleEntry.defaultLocalisedBundleFor;
import java.util.ResourceBundle;
import de.informaticum.xjc.api.ResourceBundleEntry;

/**
 * Enumeration of all i18n message keys used by the {@link de.informaticum.xjc.plugins.AssignmentPlugin}.
 */
public enum AssignmentPluginMessages
implements ResourceBundleEntry {

    /* A. Description of the XJC Plugin */

    /* B. Description of the XJC Plugin's Options */

    /**
     * The description of the XJC option {@code -general-pecs-parameters}.
     */
    PECS_PARAMETERS_DESCRIPTION,

    /**
     * The description of the XJC option {@code -general-initialise-collections}.
     */
    NOTNULL_COLLECTIONS_DESCRIPTION,

    /**
     * The description of the XJC option {@code -general-unmodifiable-collections}.
     */
    UNMODIFIABLE_COLLECTIONS_DESCRIPTION,

    /**
     * The description of the XJC option {@code -general-defensive-copies}.
     */
    DEFENSIVE_COPIES_DESCRIPTION,

    /* C. Main Javadoc Contents and Javadoc Supply (@param, @throws, etc.) */

    /**
     * The beginning of the list of all fields that will be initialised.
     */
    INITIALISATION_BEGIN,

    /**
     * The list item for a single field that will be initialised with a specific value.
     */
    FIELD_INITIALISATION,

    /**
     * The end of the list of all fields that will be initialised.
     */
    INITIALISATION_END,

    /**
     * The {@code @param} text of the new value for a primitive field.
     */
    PRIMITIVE_FIELD,

    /**
     * The {@code @param} text of the new value for a field with a default value.
     */
    DEFAULTED_FIELD,

    /**
     * The {@code @param} text of the new value for an optional field.
     */
    OPTIONAL_FIELD,

    /**
     * The {@code @param} text of the new value for a required field.
     */
    REQUIRED_FIELD,

    /**
     * The {@code @throws} text of a method or constructor that rejects invalid arguments.
     */
    ILLEGAL_ARGUMENT,

    /**
     * The Javadoc of the helper method that returns a copy-free stream.
     */
    COPY_FREE_STREAM_JAVADOC,

    /**
     * The {@code @param} text of the bytes to read.
     */
    COPY_FREE_STREAM_PARAM,

    /**
     * The {@code @return} text of the helper method that returns a copy-free stream.
     */
    COPY_FREE_STREAM_RETURN,

    /**
     * The Javadoc hint why the copy-free stream overrides the method {@link java.io.ByteArrayInputStream#transferTo(java.io.OutputStream)}.
     */
    COPY_FREE_STREAM_HINT,

    /**
     * The comment within the {@code @Generated} annotation of the helper method that returns a copy-free stream.
     */
    COPY_FREE_STREAM_COMMENT,

    /**
     * The Javadoc of the helper method that reads the remaining bytes of a buffer.
     */
    REMAINING_BYTES_JAVADOC,

    /**
     * The {@code @param} text of the buffer to read.
     */
    REMAINING_BYTES_PARAM,

    /**
     * The {@code @return} text of the helper method that reads the remaining bytes of a buffer.
     */
    REMAINING_BYTES_RETURN,

    /**
     * The comment within the {@code @Generated} annotation of the helper method that reads the remaining bytes of a buffer.
     */
    REMAINING_BYTES_COMMENT,

    ;

    private static final ResourceBundle RB = defaultLocalisedBundleFor(AssignmentPluginMessages.class);

    @Override
    public final ResourceBundle bundle() {
        return RB;
    }

}
