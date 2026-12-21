package de.informaticum.xjc.plugins.i18n;

import static de.informaticum.xjc.api.ResourceBundleEntry.defaultLocalisedBundleFor;
import java.util.ResourceBundle;
import de.informaticum.xjc.api.ResourceBundleEntry;

/**
 * Enumeration of all i18n message keys used by the {@link de.informaticum.xjc.plugins.BoilerplatePlugin}.
 */
public enum BoilerplatePluginMessages
implements ResourceBundleEntry {

    /* A. Description of the XJC Plugin */
    OPTION_DESCRIPTION,

    /* B. Description of the XJC Plugin's Options */
    GENERATE_EQUALS_DESCRIPTION,
    GENERATE_HASHCODE_DESCRIPTION,
    GENERATE_TOSTRING_DESCRIPTION,

    /* C. Main Javadoc Contents and Javadoc Supply (@param, @throws, etc.) */
    EQUALS_IMPLNOTE,
    EQUALS_COMMENT,
    HASHCODE_IMPLNOTE,
    HASHCODE_COMMENT,
    TOSTRING_IMPLNOTE,
    TOSTRING_COMMENT,

    /* D. Content Comparison of Reference Properties (JAXBElement values) */
    CONTENT_IMPLNOTE,
    CONTENT_BINARY_IMPLNOTE,
    CONTENT_UNTYPED_IMPLNOTE,

    /**
     * The Javadoc of the helper method that compares two values by their content.
     */
    CONTENT_EQUALS_JAVADOC,

    /**
     * The Javadoc of the helper method that computes the hash-code of a value by its content.
     */
    CONTENT_HASHCODE_JAVADOC,

    /**
     * The Javadoc of the helper method that returns the string representation of a value by its content.
     */
    CONTENT_TOSTRING_JAVADOC,

    /**
     * The {@code @param} text of a value to be processed by its content.
     */
    CONTENT_VALUE_PARAM,

    /**
     * The {@code @return} text of the helper method that compares two values by their content.
     */
    CONTENT_EQUALS_RETURN,

    /**
     * The {@code @return} text of the helper method that computes the hash-code of a value by its content.
     */
    CONTENT_HASHCODE_RETURN,

    /**
     * The {@code @return} text of the helper method that returns the string representation of a value by its content.
     */
    CONTENT_TOSTRING_RETURN,
    CONTENT_GENERATED_IMPLNOTE,

    /**
     * The comment within the {@code @Generated} annotation of the helper method that compares two values by their content.
     */
    CONTENT_EQUALS_COMMENT,

    /**
     * The comment within the {@code @Generated} annotation of the helper method that computes the hash-code of a value by its content.
     */
    CONTENT_HASHCODE_COMMENT,

    /**
     * The comment within the {@code @Generated} annotation of the helper method that returns the string representation of a value by its content.
     */
    CONTENT_TOSTRING_COMMENT,

    /* E. Content Comparison of DOM Elements (wildcards, elements without a type) */
    CONTENT_DOM_IMPLNOTE,

    /**
     * The addition to the Javadoc of the helper method that compares two values by their content if there are DOM elements.
     */
    CONTENT_EQUALS_DOM_JAVADOC,

    /**
     * The addition to the Javadoc of the helper method that computes the hash-code of a value by its content if there are DOM elements.
     */
    CONTENT_HASHCODE_DOM_JAVADOC,

    /**
     * The addition to the Javadoc of the helper method that returns the string representation of a value by its content if there are DOM elements.
     */
    CONTENT_TOSTRING_DOM_JAVADOC,

    /**
     * The {@code @param} text of a DOM element.
     */
    DOM_ELEMENT_PARAM,

    /**
     * The Javadoc of the helper method that compares two DOM elements by their content.
     */
    DOM_EQUALS_JAVADOC,

    /**
     * The {@code @return} text of the helper method that compares two DOM elements by their content.
     */
    DOM_EQUALS_RETURN,

    /**
     * The Javadoc of the helper method that returns the attributes of a DOM element.
     */
    DOM_ATTRIBUTES_JAVADOC,

    /**
     * The {@code @return} text of the helper method that returns the attributes of a DOM element.
     */
    DOM_ATTRIBUTES_RETURN,

    /**
     * The Javadoc of the helper method that returns the children of a DOM element.
     */
    DOM_CHILDREN_JAVADOC,

    /**
     * The {@code @return} text of the helper method that returns the children of a DOM element.
     */
    DOM_CHILDREN_RETURN,

    /**
     * The comment within the {@code @Generated} annotation of the helper method that compares two DOM elements by their content.
     */
    DOM_EQUALS_COMMENT,

    /**
     * The comment within the {@code @Generated} annotation of the helper method that returns the attributes of a DOM element.
     */
    DOM_ATTRIBUTES_COMMENT,

    /**
     * The comment within the {@code @Generated} annotation of the helper method that returns the children of a DOM element.
     */
    DOM_CHILDREN_COMMENT,

    ;

    private static final ResourceBundle RB = defaultLocalisedBundleFor(BoilerplatePluginMessages.class);

    @Override
    public final ResourceBundle bundle() {
        return RB;
    }

}
