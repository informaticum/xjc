package de.informaticum.xjc.plugins.i18n;

import static de.informaticum.xjc.api.ResourceBundleEntry.defaultLocalisedBundleFor;
import java.util.ResourceBundle;
import de.informaticum.xjc.api.ResourceBundleEntry;

/**
 * Enumeration of all i18n message keys used by the {@link de.informaticum.xjc.plugins.ConstructionPlugin}.
 */
public enum ConstructionPluginMessages
implements ResourceBundleEntry {

    /* A. Description of the XJC Plugin */
    OPTION_DESCRIPTION,

    /* B. Description of the XJC Plugin's Options */
    DEFAULT_CONSTRUCTOR_DESCRIPTION,
    VALUES_CONSTRUCTOR_DESCRIPTION,
    BASIC_CONSTRUCTOR_DESCRIPTION,
    COPY_CONSTRUCTOR_DESCRIPTION,
    PROTECTED_DEFAULT_CONSTRUCTOR_DESCRIPTION,
    CLONE_DESCRIPTION,
    BUILDER_DESCRIPTION,
    FACTORY_WITHER_DESCRIPTION,
    ADDITIONAL_WITHER_DESCRIPTION,

    /**
     * The description of the XJC option {@code -construction-binary-withers}.
     */
    BINARY_WITHER_DESCRIPTION,

    /**
     * The description of the XJC option {@code -construction-choice-checks}.
     */
    CHOICE_CHECKS_DESCRIPTION,

    /**
     * The description of the XJC option {@code -construction-choice-factories}.
     */
    CHOICE_FACTORIES_DESCRIPTION,
    HIDDEN_FACTORIES_DESCRIPTION,
    REMOVE_FACTORIES_DESCRIPTION,

    /* C. Main Javadoc Contents and Javadoc Supply (@param, @throws, etc.) */
    CONSTRUCTOR_JAVADOC_BEGIN,
    CONSTRUCTOR_JAVADOC_SUPER_CLASS,
    CONSTRUCTOR_JAVADOC_END,
    CONSTRUCTOR_COMMENT,
    CONSTRUCTOR_BLUEPRINT_ARGUMENT,
    CONSTRUCTOR_ILLEGAL_BLUEPRINT,

    /**
     * The Javadoc hint that the copy constructor copies the values of the blueprint instance.
     */
    COPY_CONSTRUCTOR_COPIES_HINT,

    /**
     * The note per class that a constructor has been added.
     */
    CONSTRUCTOR_NOTE,

    /**
     * The note per class that the default constructor is {@code protected} now.
     */
    PROTECTED_CONSTRUCTOR_NOTE,

    /**
     * The note per class that the default constructor is {@code protected} now (if the class has an embedded builder).
     */
    PROTECTED_CONSTRUCTOR_BUILDER_NOTE,
    PROTECTED_CONSTRUCTOR_COMMENT,

    /**
     * The note per class that an interface has been added.
     */
    IMPLEMENTS_NOTE,

    /**
     * The Javadoc of the generated {@code clone()} method.
     */
    CLONE_JAVADOC,

    /**
     * The {@code @return} text of the generated {@code clone()} method.
     */
    CLONE_RETURN,

    /**
     * The note per class that the {@code clone()} method has been added.
     */
    CLONE_NOTE,
    CLONE_COMMENT,
    BUILDER_JAVADOC,

    /**
     * The note per class that the embedded builder has been added.
     */
    BUILDER_NOTE,
    BUILDER_COMMENT,

    /**
     * The note per class that the embedded builder of an {@code abstract} class has been added.
     */
    BUILDER_ABSTRACT_NOTE,
    BUILDER_DEFAULT_CONSTRUCTOR,
    BUILDER_DEFAULT_CONSTRUCTOR_COMMENT,
    BUILDER_BLUEPRINT_CONSTRUCTOR,

    /**
     * The note per class that the builder copies the given values.
     */
    BUILDER_COPIES_NOTE,
    BUILDER_BLUEPRINT_CONSTRUCTOR_COMMENT,
    BUILDER_BLUEPRINT_ARGUMENT,
    BUILDER_ILLEGAL_BLUEPRINT,
    BUILDER_WITHER_JAVADOC,
    BUILDER_WITHER_COMMENT,

    /**
     * The Javadoc of a binary "wither"-method that reads a {@link java.nio.ByteBuffer}.
     */
    BUILDER_BYTEBUFFER_WITHER_JAVADOC,

    /**
     * The Javadoc of a binary "wither"-method that reads an {@link java.io.InputStream}.
     */
    BUILDER_INPUTSTREAM_WITHER_JAVADOC,

    /**
     * The {@code @throws} text of a binary "wither"-method that reads an {@link java.io.InputStream}.
     */
    BUILDER_INPUTSTREAM_WITHER_THROWS,

    /**
     * The Javadoc hint that a binary "wither"-method stores the read bytes without a further copy.
     */
    BUILDER_BINARY_WITHER_HINT,

    /**
     * The comment within the {@code @Generated} annotation of a binary "wither"-method.
     */
    BUILDER_BINARY_WITHER_COMMENT,
    BUILDER_WITHER_RETURN,
    BUILDER_ADDER_JAVADOC,
    BUILDER_ADDER_COMMENT,
    BUILDER_ADDER_ARGUMENT,
    BUILDER_ADDER_RETURN,
    BUILDER_REMOVER_JAVADOC,
    BUILDER_REMOVER_COMMENT,
    BUILDER_REMOVER_ARGUMENT,
    BUILDER_REMOVER_RETURN,
    BUILDER_BUILD_JAVADOC,

    /**
     * The Javadoc hint that the builder's {@code build()} method creates an instance of the user-specified implementation class.
     */
    BUILDER_BUILD_IMPLCLASS_HINT,
    BUILDER_BUILD_COMMENT,
    BUILDER_BUILD_RETURN,
    BUILDER_BUILD_RELAY_THROWS,
    BUILDER_METHOD_JAVADOC,
    BUILDER_METHOD_COMMENT,
    BUILDER_METHOD_RETURN,
    TOBUILDER_METHOD_JAVADOC,
    TOBUILDER_METHOD_COMMENT,
    TOBUILDER_METHOD_RETURN,
    TOBUILDER_ILLEGAL_INSTANCE,
    WITHER_JAVADOC,
    WITHER_ARGUMENT,
    WITHER_RETURN,

    /**
     * The note per class that the "wither"-methods have been added.
     */
    WITHER_NOTE,

    /**
     * The note per class that the binary "wither"-methods have been added.
     */
    BINARY_WITHER_NOTE,

    /**
     * The note per class that the {@code withAdditionalXyz(T)} and {@code withoutSpecificXyz(T)} methods have been added.
     */
    ADDITIONAL_WITHER_NOTE,
    WITHER_COMMENT,

    /**
     * The Javadoc hint that a "wither"-method resets all other alternatives of the {@code xs:choice}.
     */
    WITHER_CHOICE_HINT,
    ADDER_JAVADOC,
    ADDER_ARGUMENT,
    ADDER_RETURN,
    ADDER_COMMENT,
    REMOVER_JAVADOC,
    REMOVER_ARGUMENT,
    REMOVER_RETURN,
    REMOVER_COMMENT,

    /**
     * The note per class that the default factory methods are {@code private} now.
     */
    PRIVATE_FACTORY_NOTE,

    /**
     * The note per class that the default factory methods have been removed.
     */
    REMOVED_FACTORY_NOTE,

    /**
     * The note per class that the default factory methods delegate to another object factory now.
     */
    DELEGATING_FACTORY_NOTE,

    /**
     * The Javadoc of the builder's method to replace the attributes of an attribute wildcard ({@code xs:anyAttribute}).
     */
    BUILDER_ATTRIBUTES_JAVADOC,

    /**
     * The {@code @param} text of the attributes of an attribute wildcard ({@code xs:anyAttribute}).
     */
    ATTRIBUTES_PARAM,

    /**
     * The Javadoc of the helper method that puts the attributes of an attribute wildcard into the built instance.
     */
    TRANSFER_ATTRIBUTES_JAVADOC,

    /**
     * The {@code @param} text of the type of the built instance.
     */
    TRANSFER_ATTRIBUTES_TYPE,

    /**
     * The {@code @param} text of the built instance.
     */
    TRANSFER_ATTRIBUTES_PARAM,

    /**
     * The {@code @return} text of the helper method that puts the attributes of an attribute wildcard into the built instance.
     */
    TRANSFER_ATTRIBUTES_RETURN,

    /**
     * The comment within the {@code @Generated} annotation of the helper method that puts the attributes of an attribute wildcard into the built instance.
     */
    TRANSFER_ATTRIBUTES_COMMENT,

    /**
     * The Javadoc of the method that checks the alternatives of an {@code xs:choice}.
     */
    CHOICE_CHECK_JAVADOC,

    /**
     * The {@code @throws} text of the method that checks the alternatives of an {@code xs:choice}.
     */
    CHOICE_CHECK_THROWS,

    /**
     * The comment within the {@code @Generated} annotation of the method that checks the alternatives of an {@code xs:choice}.
     */
    CHOICE_CHECK_COMMENT,

    /**
     * The Javadoc of the factory method for an alternative of an {@code xs:choice}.
     */
    CHOICE_FACTORY_JAVADOC,

    /**
     * The note per class that the constructors reject an invalid number of alternatives.
     */
    CHOICE_CHECK_NOTE,

    /**
     * The note per class that a factory method has been added for each alternative of an {@code xs:choice}.
     */
    CHOICE_FACTORY_NOTE,

    /**
     * The Javadoc hint that the factory method sets an empty DOM element.
     */
    CHOICE_FACTORY_EMPTY_HINT,

    /**
     * The comment within the {@code @Generated} annotation of the factory method for an alternative of an {@code xs:choice}.
     */
    CHOICE_FACTORY_COMMENT,

    /**
     * The {@code @param} text of the value of the alternative.
     */
    CHOICE_FACTORY_PARAM,

    /**
     * The {@code @return} text of the factory method for an alternative of an {@code xs:choice}.
     */
    CHOICE_FACTORY_RETURN,

    /**
     * The {@code @throws} text of the factory method for an alternative of an {@code xs:choice}.
     */
    CHOICE_FACTORY_THROWS,

    /**
     * The Javadoc of the helper method that creates an empty DOM element.
     */
    EMPTY_ELEMENT_JAVADOC,

    /**
     * The comment within the {@code @Generated} annotation of the helper method that creates an empty DOM element.
     */
    EMPTY_ELEMENT_COMMENT,

    /**
     * The {@code @param} text of the namespace of the empty DOM element.
     */
    EMPTY_ELEMENT_NAMESPACE,

    /**
     * The {@code @param} text of the local name of the empty DOM element.
     */
    EMPTY_ELEMENT_NAME,

    /**
     * The {@code @return} text of the helper method that creates an empty DOM element.
     */
    EMPTY_ELEMENT_RETURN,

    ;

    private static final ResourceBundle RB = defaultLocalisedBundleFor(ConstructionPluginMessages.class);

    @Override
    public final ResourceBundle bundle() {
        return RB;
    }

}
