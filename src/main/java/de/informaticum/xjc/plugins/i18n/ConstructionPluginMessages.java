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

    /**
     * The description of the {@linkplain de.informaticum.xjc.plugins.ConstructionPlugin construction plug-in}.
     */
    OPTION_DESCRIPTION,

    /* B. Description of the XJC Plugin's Options */

    /**
     * The description of the XJC option {@code -construction-default-constructor}.
     */
    DEFAULT_CONSTRUCTOR_DESCRIPTION,

    /**
     * The description of the XJC option {@code -construction-values-constructor}.
     */
    VALUES_CONSTRUCTOR_DESCRIPTION,

    /**
     * The description of the XJC option {@code -construction-basic-constructor}.
     */
    BASIC_CONSTRUCTOR_DESCRIPTION,

    /**
     * The description of the XJC option {@code -construction-copy-constructor}.
     */
    COPY_CONSTRUCTOR_DESCRIPTION,

    /**
     * The description of the XJC option {@code -construction-hide-default-constructor}.
     */
    PROTECTED_DEFAULT_CONSTRUCTOR_DESCRIPTION,

    /**
     * The description of the XJC option {@code -construction-clone}.
     */
    CLONE_DESCRIPTION,

    /**
     * The description of the XJC option {@code -construction-builder}.
     */
    BUILDER_DESCRIPTION,

    /**
     * The description of the XJC option {@code -construction-instance-withers}.
     */
    INSTANCE_WITHER_DESCRIPTION,

    /**
     * The description of the XJC option {@code -construction-additional-builder-withers}.
     */
    ADDITIONAL_BUILDER_WITHER_DESCRIPTION,

    /**
     * The description of the XJC option {@code -construction-additional-instance-withers}.
     */
    ADDITIONAL_INSTANCE_WITHER_DESCRIPTION,

    /**
     * The description of the XJC option {@code -construction-binary-builder-withers}.
     */
    BINARY_BUILDER_WITHER_DESCRIPTION,

    /**
     * The description of the XJC option {@code -construction-binary-instance-withers}.
     */
    BINARY_INSTANCE_WITHER_DESCRIPTION,

    /**
     * The description of the XJC option {@code -construction-choice-checks}.
     */
    CHOICE_CHECKS_DESCRIPTION,

    /**
     * The description of the XJC option {@code -construction-choice-factories}.
     */
    CHOICE_FACTORIES_DESCRIPTION,

    /**
     * The description of the XJC option {@code -construction-hide-default-factories}.
     */
    HIDDEN_FACTORIES_DESCRIPTION,

    /**
     * The description of the XJC option {@code -construction-remove-default-factories}.
     */
    REMOVE_FACTORIES_DESCRIPTION,

    /* C. Main Javadoc Contents and Javadoc Supply (@param, @throws, etc.) */

    /**
     * The beginning of the Javadoc of a constructor.
     */
    CONSTRUCTOR_JAVADOC_BEGIN,

    /**
     * The part of the Javadoc of a constructor that names the called constructor of the super class.
     */
    CONSTRUCTOR_JAVADOC_SUPER_CLASS,

    /**
     * The end of the Javadoc of a constructor.
     */
    CONSTRUCTOR_JAVADOC_END,

    /**
     * The comment within the {@code @Generated} annotation of a generated constructor.
     */
    CONSTRUCTOR_COMMENT,

    /**
     * The {@code @param} text of the blueprint instance of the copy constructor.
     */
    CONSTRUCTOR_BLUEPRINT_ARGUMENT,

    /**
     * The {@code @throws} text of the copy constructor.
     */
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
     * The note per class that a {@code protected} constructor has been added, i.e., one that no option asks for explicitly.
     */
    CONSTRUCTOR_INTERNAL_NOTE,

    /**
     * The note per class that the default constructor is {@code protected} now.
     */
    PROTECTED_CONSTRUCTOR_NOTE,

    /**
     * The note per class that the default constructor is {@code protected} now (if the class has an embedded builder).
     */
    PROTECTED_CONSTRUCTOR_BUILDER_NOTE,

    /**
     * The note per class that the default constructor is {@code protected} now (if the embedded builder is the only public way to an instance).
     */
    PROTECTED_CONSTRUCTOR_BUILDER_ONLY_NOTE,

    /**
     * The note per class that the default constructor is {@code protected} now (if the factory methods of the alternatives are the only public way to an instance).
     */
    PROTECTED_CONSTRUCTOR_FACTORIES_NOTE,

    /**
     * The comment within the {@code @Generated} annotation of a default constructor that has been set {@code protected}.
     */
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

    /**
     * The comment within the {@code @Generated} annotation of the generated {@code clone()} method.
     */
    CLONE_COMMENT,

    /**
     * The Javadoc of the embedded builder.
     */
    BUILDER_JAVADOC,

    /**
     * The note per class that the embedded builder has been added.
     */
    BUILDER_NOTE,

    /**
     * The note per class that a {@code protected} embedded builder has been added, i.e., one that only the "wither"-methods of the instance use.
     */
    BUILDER_INTERNAL_NOTE,

    /**
     * The comment within the {@code @Generated} annotation of the embedded builder.
     */
    BUILDER_COMMENT,

    /**
     * The note per class that the embedded builder of an {@code abstract} class has been added.
     */
    BUILDER_ABSTRACT_NOTE,

    /**
     * The note per class that a {@code protected} embedded builder of an {@code abstract} class has been added.
     */
    BUILDER_ABSTRACT_INTERNAL_NOTE,

    /**
     * The Javadoc of the builder's default constructor.
     */
    BUILDER_DEFAULT_CONSTRUCTOR,

    /**
     * The comment within the {@code @Generated} annotation of the builder's default constructor.
     */
    BUILDER_DEFAULT_CONSTRUCTOR_COMMENT,

    /**
     * The Javadoc of the builder's blueprint constructor.
     */
    BUILDER_BLUEPRINT_CONSTRUCTOR,

    /**
     * The note per class that the builder copies the given values.
     */
    BUILDER_COPIES_NOTE,

    /**
     * The comment within the {@code @Generated} annotation of the builder's blueprint constructor.
     */
    BUILDER_BLUEPRINT_CONSTRUCTOR_COMMENT,

    /**
     * The {@code @param} text of the blueprint instance of the builder's blueprint constructor.
     */
    BUILDER_BLUEPRINT_ARGUMENT,

    /**
     * The {@code @throws} text of the builder's blueprint constructor.
     */
    BUILDER_ILLEGAL_BLUEPRINT,

    /**
     * The Javadoc of a "wither"-method of the builder.
     */
    BUILDER_WITHER_JAVADOC,

    /**
     * The comment within the {@code @Generated} annotation of a "wither"-method of the builder.
     */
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

    /**
     * The {@code @return} text of a "wither"-method of the builder.
     */
    BUILDER_WITHER_RETURN,

    /**
     * The Javadoc of an adder method of the builder.
     */
    BUILDER_ADDER_JAVADOC,

    /**
     * The comment within the {@code @Generated} annotation of an adder method of the builder.
     */
    BUILDER_ADDER_COMMENT,

    /**
     * The {@code @param} text of the element to be added by the builder.
     */
    BUILDER_ADDER_ARGUMENT,

    /**
     * The {@code @return} text of an adder method of the builder.
     */
    BUILDER_ADDER_RETURN,

    /**
     * The Javadoc of a remover method of the builder.
     */
    BUILDER_REMOVER_JAVADOC,

    /**
     * The comment within the {@code @Generated} annotation of a remover method of the builder.
     */
    BUILDER_REMOVER_COMMENT,

    /**
     * The {@code @param} text of the element to be removed by the builder.
     */
    BUILDER_REMOVER_ARGUMENT,

    /**
     * The {@code @return} text of a remover method of the builder.
     */
    BUILDER_REMOVER_RETURN,

    /**
     * The Javadoc of the builder's {@code build()} method.
     */
    BUILDER_BUILD_JAVADOC,

    /**
     * The Javadoc hint that the builder's {@code build()} method creates an instance of the user-specified implementation class.
     */
    BUILDER_BUILD_IMPLCLASS_HINT,

    /**
     * The comment within the {@code @Generated} annotation of the builder's {@code build()} method.
     */
    BUILDER_BUILD_COMMENT,

    /**
     * The {@code @return} text of the builder's {@code build()} method.
     */
    BUILDER_BUILD_RETURN,

    /**
     * The {@code @throws} text of a method that relays the exceptions of the original constructor.
     */
    BUILDER_BUILD_RELAY_THROWS,

    /**
     * The Javadoc of the {@code builder()} method.
     */
    BUILDER_METHOD_JAVADOC,

    /**
     * The comment within the {@code @Generated} annotation of the {@code builder()} method.
     */
    BUILDER_METHOD_COMMENT,

    /**
     * The {@code @return} text of the {@code builder()} method.
     */
    BUILDER_METHOD_RETURN,

    /**
     * The Javadoc of the {@code toBuilder()} method.
     */
    TOBUILDER_METHOD_JAVADOC,

    /**
     * The comment within the {@code @Generated} annotation of the {@code toBuilder()} method.
     */
    TOBUILDER_METHOD_COMMENT,

    /**
     * The {@code @return} text of the {@code toBuilder()} method.
     */
    TOBUILDER_METHOD_RETURN,

    /**
     * The Javadoc of a "wither"-method.
     */
    WITHER_JAVADOC,

    /**
     * The {@code @param} text of the different value of a "wither"-method.
     */
    WITHER_ARGUMENT,

    /**
     * The {@code @throws} text of a "wither"-method that rejects an invalid instance.
     */
    WITHER_ILLEGAL_INSTANCE,

    /**
     * The {@code @return} text of a "wither"-method.
     */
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

    /**
     * The comment within the {@code @Generated} annotation of a "wither"-method.
     */
    WITHER_COMMENT,

    /**
     * The Javadoc hint that a "wither"-method resets all other alternatives of the {@code xs:choice}.
     */
    WITHER_CHOICE_HINT,

    /**
     * The Javadoc of a {@code withAdditionalXyz(T)} method.
     */
    ADDER_JAVADOC,

    /**
     * The {@code @param} text of the element to be added by a {@code withAdditionalXyz(T)} method.
     */
    ADDER_ARGUMENT,

    /**
     * The {@code @return} text of a {@code withAdditionalXyz(T)} method.
     */
    ADDER_RETURN,

    /**
     * The comment within the {@code @Generated} annotation of a {@code withAdditionalXyz(T)} method.
     */
    ADDER_COMMENT,

    /**
     * The Javadoc of a {@code withoutSpecificXyz(T)} method.
     */
    REMOVER_JAVADOC,

    /**
     * The {@code @param} text of the element to be removed by a {@code withoutSpecificXyz(T)} method.
     */
    REMOVER_ARGUMENT,

    /**
     * The {@code @return} text of a {@code withoutSpecificXyz(T)} method.
     */
    REMOVER_RETURN,

    /**
     * The comment within the {@code @Generated} annotation of a {@code withoutSpecificXyz(T)} method.
     */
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
