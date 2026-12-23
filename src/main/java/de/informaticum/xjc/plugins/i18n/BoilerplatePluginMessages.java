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

    /**
     * The description of the {@linkplain de.informaticum.xjc.plugins.BoilerplatePlugin boilerplate plug-in}.
     */
    OPTION_DESCRIPTION,

    /* B. Description of the XJC Plugin's Options */

    /**
     * The description of the XJC option {@code -boilerplate-equals}.
     */
    GENERATE_EQUALS_DESCRIPTION,

    /**
     * The description of the XJC option {@code -boilerplate-hashCode}.
     */
    GENERATE_HASHCODE_DESCRIPTION,

    /**
     * The description of the XJC option {@code -boilerplate-toString}.
     */
    GENERATE_TOSTRING_DESCRIPTION,

    /**
     * The description of option {@code -boilerplate-toString-abbreviate-texts}.
     */
    ABBREVIATE_TEXTS_DESCRIPTION,

    /**
     * The description of option {@code -boilerplate-toString-abbreviate-elements}.
     */
    ABBREVIATE_ELEMENTS_DESCRIPTION,

    /**
     * The Javadoc of the helper method that abbreviates a value.
     */
    ABBREVIATE_JAVADOC,

    /**
     * The part of the Javadoc of the helper method regarding texts.
     */
    ABBREVIATE_TEXTS_JAVADOC,

    /**
     * The part of the Javadoc of the helper method regarding the elements of collections and arrays.
     */
    ABBREVIATE_ELEMENTS_JAVADOC,

    /**
     * The {@code @param} text of the helper method that abbreviates a text.
     */
    ABBREVIATE_PARAM,

    /**
     * The {@code @return} text of the helper method that abbreviates a text.
     */
    ABBREVIATE_RETURN,

    /**
     * The comment within the {@code @Generated} annotation of the helper method that abbreviates a text.
     */
    ABBREVIATE_COMMENT,

    /* C. Main Javadoc Contents and Javadoc Supply (@param, @throws, etc.) */

    /**
     * The note per class that the {@code equals(Object)} method has been added.
     */
    EQUALS_NOTE,

    /**
     * The comment within the {@code @Generated} annotation of the generated {@code equals(Object)} method.
     */
    EQUALS_COMMENT,

    /**
     * The note per class that the {@code hashCode()} method has been added.
     */
    HASHCODE_NOTE,

    /**
     * The comment within the {@code @Generated} annotation of the generated {@code hashCode()} method.
     */
    HASHCODE_COMMENT,

    /**
     * The note per class that the {@code toString()} method has been added.
     */
    TOSTRING_NOTE,

    /**
     * The comment within the {@code @Generated} annotation of the generated {@code toString()} method.
     */
    TOSTRING_COMMENT,

    /* D. Content Comparison of Reference Properties (JAXBElement values) */

    /**
     * The note per class that {@code JAXBElement} values are processed by their content.
     */
    CONTENT_ELEMENT_NOTE,

    /**
     * The note per class that binary data within lists are processed by their content.
     */
    CONTENT_BINARY_NOTE,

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

    /**
     * The note per class that DOM elements are processed by their content.
     */
    CONTENT_DOM_NOTE,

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
