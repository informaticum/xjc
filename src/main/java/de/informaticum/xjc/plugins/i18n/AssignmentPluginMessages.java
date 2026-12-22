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
