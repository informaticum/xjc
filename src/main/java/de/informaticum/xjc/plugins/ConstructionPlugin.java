package de.informaticum.xjc.plugins;

import static com.sun.codemodel.JExpr._new;
import static com.sun.codemodel.JExpr.cast;
import static com.sun.codemodel.JExpr.invoke;
import static com.sun.codemodel.JExpr.lit;
import static com.sun.codemodel.JMod.ABSTRACT;
import static com.sun.codemodel.JMod.FINAL;
import static com.sun.codemodel.JMod.PRIVATE;
import static com.sun.codemodel.JMod.PROTECTED;
import static com.sun.codemodel.JMod.PUBLIC;
import static com.sun.codemodel.JMod.STATIC;
import static com.sun.codemodel.JOp.cond;
import static com.sun.codemodel.JOp.not;
import static de.informaticum.xjc.plugins.BoilerplatePlugin.BECAUSE_METHOD_ALREADY_EXISTS;
import static de.informaticum.xjc.plugins.BoilerplatePlugin.GENERATE_METHOD;
import static de.informaticum.xjc.plugins.BoilerplatePlugin.SKIP_METHOD;
import static de.informaticum.xjc.plugins.ClassNotes.note;
import static de.informaticum.xjc.plugins.ClassNotes.noteGenerated;
import static de.informaticum.xjc.plugins.i18n.ClassNotesMessages.BUILDER;
import static de.informaticum.xjc.plugins.i18n.ClassNotesMessages.CHOICES;
import static de.informaticum.xjc.plugins.i18n.ClassNotesMessages.CLONING;
import static de.informaticum.xjc.plugins.i18n.ClassNotesMessages.CONSTRUCTORS;
import static de.informaticum.xjc.plugins.i18n.ClassNotesMessages.FACTORY_METHODS;
import static de.informaticum.xjc.plugins.i18n.ClassNotesMessages.WITHERS;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.ADDITIONAL_INSTANCE_WITHER_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.ADDITIONAL_WITHER_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.ATTRIBUTES_PARAM;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BINARY_INSTANCE_WITHER_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BINARY_WITHER_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_ABSTRACT_INTERNAL_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_ABSTRACT_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_ATTRIBUTES_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_BINARY_WITHER_HINT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_BUILD_IMPLCLASS_HINT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_COPIES_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_INTERNAL_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CHOICE_CHECK_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CHOICE_FACTORY_EMPTY_HINT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CHOICE_FACTORY_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CLONE_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CLONE_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CLONE_RETURN;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CONSTRUCTOR_INTERNAL_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CONSTRUCTOR_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.COPY_CONSTRUCTOR_COPIES_HINT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.DELEGATING_FACTORY_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.IMPLEMENTS_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.PRIVATE_FACTORY_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.PROTECTED_CONSTRUCTOR_BUILDER_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.PROTECTED_CONSTRUCTOR_BUILDER_ONLY_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.PROTECTED_CONSTRUCTOR_FACTORIES_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.PROTECTED_CONSTRUCTOR_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.REMOVED_FACTORY_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.TRANSFER_ATTRIBUTES_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.TRANSFER_ATTRIBUTES_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.TRANSFER_ATTRIBUTES_PARAM;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.TRANSFER_ATTRIBUTES_RETURN;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.TRANSFER_ATTRIBUTES_TYPE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.ADDER_ARGUMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.ADDER_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.ADDER_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.ADDER_RETURN;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.ADDITIONAL_BUILDER_WITHER_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BINARY_BUILDER_WITHER_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_BINARY_WITHER_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_BYTEBUFFER_WITHER_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_INPUTSTREAM_WITHER_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_INPUTSTREAM_WITHER_THROWS;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BASIC_CONSTRUCTOR_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_ADDER_ARGUMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_ADDER_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_ADDER_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_ADDER_RETURN;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_BLUEPRINT_ARGUMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_BLUEPRINT_CONSTRUCTOR;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_BLUEPRINT_CONSTRUCTOR_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_BUILD_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_BUILD_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_BUILD_RELAY_THROWS;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_BUILD_RETURN;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_DEFAULT_CONSTRUCTOR;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_DEFAULT_CONSTRUCTOR_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_ILLEGAL_BLUEPRINT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_METHOD_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_METHOD_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_METHOD_RETURN;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_REMOVER_ARGUMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_REMOVER_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_REMOVER_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_REMOVER_RETURN;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_WITHER_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_WITHER_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.BUILDER_WITHER_RETURN;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CHOICE_CHECKS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CHOICE_CHECK_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CHOICE_CHECK_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CHOICE_CHECK_THROWS;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CHOICE_FACTORIES_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CHOICE_FACTORY_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CHOICE_FACTORY_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CHOICE_FACTORY_PARAM;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CHOICE_FACTORY_RETURN;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CHOICE_FACTORY_THROWS;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CLONE_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CLONE_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CONSTRUCTOR_BLUEPRINT_ARGUMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CONSTRUCTOR_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CONSTRUCTOR_ILLEGAL_BLUEPRINT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CONSTRUCTOR_JAVADOC_BEGIN;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CONSTRUCTOR_JAVADOC_END;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.CONSTRUCTOR_JAVADOC_SUPER_CLASS;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.COPY_CONSTRUCTOR_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.DEFAULT_CONSTRUCTOR_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.EMPTY_ELEMENT_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.EMPTY_ELEMENT_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.EMPTY_ELEMENT_NAME;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.EMPTY_ELEMENT_NAMESPACE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.EMPTY_ELEMENT_RETURN;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.INSTANCE_WITHER_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.HIDDEN_FACTORIES_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.OPTION_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.PROTECTED_CONSTRUCTOR_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.PROTECTED_DEFAULT_CONSTRUCTOR_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.REMOVER_ARGUMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.REMOVER_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.REMOVER_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.REMOVER_RETURN;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.REMOVE_FACTORIES_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.TOBUILDER_METHOD_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.TOBUILDER_METHOD_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.TOBUILDER_METHOD_RETURN;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.VALUES_CONSTRUCTOR_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.WITHER_ILLEGAL_INSTANCE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.WITHER_CHOICE_HINT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.WITHER_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.WITHER_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.WITHER_NOTE;
import static de.informaticum.xjc.plugins.i18n.ConstructionPluginMessages.WITHER_RETURN;
import static de.informaticum.xjc.util.Assertions.assertAbsent;
import static de.informaticum.xjc.util.Assertions.assertInterface;
import static de.informaticum.xjc.util.Assertions.assertPresent;
import static de.informaticum.xjc.util.Assertions.assertRemoved;
import static de.informaticum.xjc.util.Assertions.assertTrue;
import static de.informaticum.xjc.util.ChoiceAnalysis.CHOICE;
import static de.informaticum.xjc.util.ChoiceAnalysis.choiceOf;
import static de.informaticum.xjc.util.ChoiceAnalysis.choicesOf;
import static de.informaticum.xjc.util.ChoiceAnalysis.obstaclesOf;
import static de.informaticum.xjc.util.ChoiceAnalysis.superAndDeclaredChoicesOf;
import static de.informaticum.xjc.util.CodeModelAnalysis.$null;
import static de.informaticum.xjc.util.CodeModelAnalysis.allThrows;
import static de.informaticum.xjc.util.CodeModelAnalysis.$super;
import static de.informaticum.xjc.util.CodeModelAnalysis.$this;
import static de.informaticum.xjc.util.CodeModelAnalysis.cloneExpressionFor;
import static de.informaticum.xjc.util.CodeModelAnalysis.doesThrow;
import static de.informaticum.xjc.util.CodeModelAnalysis.enclosingClass;
import static de.informaticum.xjc.util.CodeModelAnalysis.getConstructor;
import static de.informaticum.xjc.util.CodeModelAnalysis.getMethod;
import static de.informaticum.xjc.util.CodeModelAnalysis.javadocNameOf;
import static de.informaticum.xjc.util.CodeModelAnalysis.typeParameterOf;
import static de.informaticum.xjc.util.CodeRetrofit.COPY_JAVADOC;
import static de.informaticum.xjc.util.CodeRetrofit.eraseBody;
import static de.informaticum.xjc.util.CodeRetrofit.javadocSection;
import static de.informaticum.xjc.util.CodeRetrofit.relayParamDoc;
import static de.informaticum.xjc.util.CodeRetrofit.relayThrows;
import static de.informaticum.xjc.util.CodeRetrofit.sortJavadocThrows;
import static de.informaticum.xjc.util.OutlineAnalysis.attributeWildcardOf;
import static de.informaticum.xjc.util.OutlineAnalysis.declareAtInterface;
import static de.informaticum.xjc.util.OutlineAnalysis.eagerCollectionClassOf;
import static de.informaticum.xjc.util.OutlineAnalysis.emptyModifiableCollectionFor;
import static de.informaticum.xjc.util.OutlineAnalysis.filter;
import static de.informaticum.xjc.util.OutlineAnalysis.fullNameOf;
import static de.informaticum.xjc.util.OutlineAnalysis.generatedPropertiesOf;
import static de.informaticum.xjc.util.OutlineAnalysis.getConstructor;
import static de.informaticum.xjc.util.OutlineAnalysis.getConstructors;
import static de.informaticum.xjc.util.OutlineAnalysis.getEmbeddedClass;
import static de.informaticum.xjc.util.OutlineAnalysis.getMethod;
import static de.informaticum.xjc.util.OutlineAnalysis.guessAdderName;
import static de.informaticum.xjc.util.OutlineAnalysis.guessBuilderName;
import static de.informaticum.xjc.util.OutlineAnalysis.guessFactoryName;
import static de.informaticum.xjc.util.OutlineAnalysis.guessItemName;
import static de.informaticum.xjc.util.OutlineAnalysis.guessRemoverName;
import static de.informaticum.xjc.util.OutlineAnalysis.guessWithAdditionalName;
import static de.informaticum.xjc.util.OutlineAnalysis.guessWitherName;
import static de.informaticum.xjc.util.OutlineAnalysis.hasSeparateInterface;
import static de.informaticum.xjc.util.OutlineAnalysis.guessWithoutSpecificName;
import static de.informaticum.xjc.util.OutlineAnalysis.interfaceFactoryMethodOf;
import static de.informaticum.xjc.util.OutlineAnalysis.isIndexed;
import static de.informaticum.xjc.util.OutlineAnalysis.isOptional;
import static de.informaticum.xjc.util.OutlineAnalysis.javadocNameOf;
import static de.informaticum.xjc.util.OutlineAnalysis.superAndGeneratedPropertiesOf;
import static de.informaticum.xjc.util.OutlineAnalysis.superOrDeclaredAttributeWildcardOf;
import static de.informaticum.xjc.util.OutlineAnalysis.untypedElementNameOf;
import static java.lang.String.format;
import static java.util.Arrays.asList;
import static java.util.function.Predicate.not;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Stream.concat;
import static org.slf4j.LoggerFactory.getLogger;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import com.sun.codemodel.JBlock;
import com.sun.codemodel.JClass;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JExpression;
import com.sun.codemodel.JFieldVar;
import com.sun.codemodel.JInvocation;
import com.sun.codemodel.JMethod;
import com.sun.codemodel.JType;
import com.sun.codemodel.JVar;
import com.sun.tools.xjc.model.CAttributePropertyInfo;
import com.sun.tools.xjc.outline.ClassOutline;
import com.sun.tools.xjc.outline.FieldOutline;
import de.informaticum.xjc.api.CommandLineArgument;
import de.informaticum.xjc.api.XjcOption;
import de.informaticum.xjc.util.Choice;
import de.informaticum.xjc.util.OutlineAnalysis;
import org.slf4j.Logger;
import org.w3c.dom.Element;

/**
 * Specific {@linkplain com.sun.tools.xjc.Plugin XJC plug-in} to generate construction code, i.e., constructors, builders, clones, and factory methods.
 */
public final class ConstructionPlugin
extends AssignmentPlugin {

    private static final Logger LOG = getLogger(ConstructionPlugin.class);
    private static final String GENERATE_CONSTRUCTOR = "Generate {} constructor for [{}].";
    private static final String SKIP_CONSTRUCTOR = "Skip creation of {} constructor for [{}] because {}.";
    private static final String BECAUSE_CONSTRUCTOR_ALREADY_EXISTS = "such a constructor (coincidentally?) already exists";
    private static final String HIDE_CONSTRUCTOR = "Hide {} constructor of [{}].";
    private static final String SKIP_HIDING_OF_SIMILAR = "Skip hiding of {} constructor for [{}] because it is similar to the {} constructor.";
    private static final String ABORT_HIDING_OF = "Abort hiding of {} constructor for [{}] because {}.";
    private static final String BECAUSE_NO_ALTERNATIVE_EXISTS = "there is no alternative to create an instance";
    private static final String ADD_INTERFACE = "Add [{}] interface extension for [{}].";
    private static final String SKIP_INTERFACE = "Skip [{}] interface extension for [{}] because the interface is already implemented.";
    private static final String GENERATE_NESTED_BUILDER = "Generate nested builder class for [{}].";
    private static final String SKIP_NESTED_BUILDER = "Skip creation of nested builder class for [{}] because {}.";
    private static final String BECAUSE_NESTED_BUILDER_ALREADY_EXISTS = "such a builder (coincidentally?) already exists";
    private static final String MODIFY_FACTORY = "Set {} of factory method [{}#{}(...)] to [{}].";
    private static final String REMOVE_FACTORY = "Remove factory method [{}#{}(...)].";
    private static final String DELEGATE_FACTORY = "Factory method [{}.ObjectFactory#{}()] delegates to object factory [{}], which has access to the hidden constructor.";
    private static final String SKIP_FACTORY = "Skip factory method [{}#{}(...)], because it is the only one creating an instance of the user-specified implementation class [{}].";
    private static final String USE_IMPLEMENTATION_CLASS = "Builder of [{}] creates an instance of the user-specified implementation class [{}].";
    private static final String GENERATE_CHOICE_CHECK = "Generate check of the choice {} for [{}].";
    private static final String SKIP_CHOICE_CHECK = "Skip check of a choice for [{}] because {}.";
    private static final String GENERATE_CHOICE_FACTORY = "Generate factory method [{}#{}({})].";
    private static final String SKIP_CHOICE_FACTORIES = "Skip factory methods for the alternatives of [{}] because {}.";
    private static final String BECAUSE_CLASS_IS_ABSTRACT = "the class is abstract";
    private static final String BECAUSE_NOT_A_SINGLE_CHOICE = "its content does not consist of one single choice only";
    private static final String BECAUSE_METHOD_ALREADY_EXISTS = "such a method (coincidentally?) already exists";
    private static final String defoult = "default";
    private static final String required_values = "required-values";
    private static final String all_values = "all-values";
    private static final String copy = "copy";
    private static final String blueprint = "blueprint";

    private static final String clone = "clone";
    private static final String CLONE_SIGNATURE = format("#%s()", clone);
    private static final String builder = "builder";
    private static final String BUILDER_METHOD_SIGNATURE = format("#%s()", builder);
    private static final String toBuilder = "toBuilder";
    private static final String TOBUILDER_METHOD_SIGNATURE = format("#%s()", toBuilder);
    private static final String build = "build";
    private static final String BUILD_SIGNATURE = format("#%s()", build);

    private static final String OPTION_NAME = "informaticum-xjc-construction";
    private final CommandLineArgument optionGenerateDefaultConstructor  = new CommandLineArgument("construction-default-constructor",      DEFAULT_CONSTRUCTOR_DESCRIPTION.text());
    private final CommandLineArgument optionGenerateBasicConstructor    = new CommandLineArgument("construction-basic-constructor",        BASIC_CONSTRUCTOR_DESCRIPTION.format(this.optionGenerateDefaultConstructor));
    private final CommandLineArgument optionGenerateValuesConstructor   = new CommandLineArgument("construction-values-constructor",       VALUES_CONSTRUCTOR_DESCRIPTION.format(this.optionGenerateDefaultConstructor));
    private final CommandLineArgument optionGenerateCopyConstructor     = new CommandLineArgument("construction-copy-constructor",         COPY_CONSTRUCTOR_DESCRIPTION.format(this.optionGenerateDefaultConstructor));
    private final CommandLineArgument optionProtectedDefaultConstructor = new CommandLineArgument("construction-hide-default-constructor", PROTECTED_DEFAULT_CONSTRUCTOR_DESCRIPTION.format(this.optionGenerateDefaultConstructor));
    private final CommandLineArgument optionGenerateClone               = new CommandLineArgument("construction-clone",                    CLONE_DESCRIPTION.format(CLONE_SIGNATURE));
    private final CommandLineArgument optionGenerateBuilder             = new CommandLineArgument("construction-builder",                  BUILDER_DESCRIPTION.format(this.optionGenerateValuesConstructor));
    private final CommandLineArgument optionGenerateInstanceWither           = new CommandLineArgument("construction-instance-withers",           INSTANCE_WITHER_DESCRIPTION.format(this.optionGenerateBuilder));
    private final CommandLineArgument optionGenerateAdditionalBuilderWither  = new CommandLineArgument("construction-additional-builder-withers", ADDITIONAL_BUILDER_WITHER_DESCRIPTION.format(this.optionGenerateBuilder));
    private final CommandLineArgument optionGenerateBinaryBuilderWither      = new CommandLineArgument("construction-binary-builder-withers",     BINARY_BUILDER_WITHER_DESCRIPTION.format(this.optionGenerateBuilder));
    private final CommandLineArgument optionGenerateAdditionalInstanceWither = new CommandLineArgument("construction-additional-instance-withers", ADDITIONAL_INSTANCE_WITHER_DESCRIPTION.format(this.optionGenerateAdditionalBuilderWither));
    private final CommandLineArgument optionGenerateBinaryInstanceWither     = new CommandLineArgument("construction-binary-instance-withers",    BINARY_INSTANCE_WITHER_DESCRIPTION.format(this.optionGenerateBinaryBuilderWither));
    private final CommandLineArgument optionGenerateChoiceChecks        = new CommandLineArgument("construction-choice-checks",            CHOICE_CHECKS_DESCRIPTION.format(this.optionGenerateValuesConstructor, this.optionGenerateInstanceWither));
    private final CommandLineArgument optionGenerateChoiceFactories     = new CommandLineArgument("construction-choice-factories",         CHOICE_FACTORIES_DESCRIPTION.format(this.optionGenerateValuesConstructor));
    private final CommandLineArgument optionHideDefaultFactories        = new CommandLineArgument("construction-hide-default-factories",   HIDDEN_FACTORIES_DESCRIPTION.text());
    private final CommandLineArgument optionRemoveDefaultFactories      = new CommandLineArgument("construction-remove-default-factories", REMOVE_FACTORIES_DESCRIPTION.format(this.optionHideDefaultFactories));

    /**
     * To be used as parameter for {@link #accordingAssignment(Entry, JMethod, JExpression, Optional, JExpression)} and
     * {@link #accordingAssignmentAndJavadoc(Entry, JMethod, JExpression, Optional, JExpression)}: prevents default values.
     */
    private static final Optional<JExpression> WITHOUT_DEFAULT_VALUE = Optional.empty();

    /**
     * The suffix of the binary "wither"-methods (e.g., {@code withDocumentFrom(ByteBuffer)}).
     */
    private static final String FROM = "From";

    /**
     * Creates a new instance of this XJC plug-in.
     */
    public ConstructionPlugin() {
    }

    @Override
    public final Entry<String, String> getOptionEntry() {
        return new SimpleImmutableEntry<>(OPTION_NAME, OPTION_DESCRIPTION.text());
    }

    /**
     * @implNote Runs before the properties plug-in, since that plug-in creates defensive copies of values of generated classes only if these classes already implement
     *           {@link Cloneable}, which this plug-in adds (if {@code -construction-clone} is activated).
     */
    @Override
    protected final OptionalInt getExecutionPosition() {
        return OptionalInt.of(400);
    }

    @Override
    public final List<XjcOption> getPluginArguments() {
        final var args = asList(this.optionGenerateDefaultConstructor, this.optionProtectedDefaultConstructor,           // default constructor options
                                this.optionGenerateValuesConstructor, this.optionGenerateBasicConstructor,               // value constructor options
                                this.optionGenerateCopyConstructor,                                             // copy constructor options
                                this.optionGenerateClone,                                                        // clone options
                                this.optionGenerateBuilder, this.optionGenerateInstanceWither,                  // builder/instance wither options
                                this.optionGenerateAdditionalBuilderWither, this.optionGenerateBinaryBuilderWither, // additional/binary builder wither options
                                this.optionGenerateAdditionalInstanceWither, this.optionGenerateBinaryInstanceWither, // additional/binary instance wither options
                                this.optionGenerateChoiceChecks, this.optionGenerateChoiceFactories,                     // choice options
                                this.optionHideDefaultFactories, this.optionRemoveDefaultFactories);                     // ObjectFactory options
        return concat(super.getPluginArguments().stream(), args.stream()).collect(toList());
    }

    @Override
    public final boolean prepareRun() {
        final var result = super.prepareRun();
        // Additional and binary wither-methods of the instance call the according methods of the embedded Builder.
        this.optionGenerateAdditionalInstanceWither.activates(this.optionGenerateAdditionalBuilderWither);
        this.optionGenerateBinaryInstanceWither.activates(this.optionGenerateBinaryBuilderWither);
        // Wither-methods of the instance require embedded Builder.
        this.optionGenerateInstanceWither.activates(this.optionGenerateBuilder);
        // Additional and binary wither-methods are methods of the embedded Builder.
        this.optionGenerateAdditionalBuilderWither.activates(this.optionGenerateBuilder);
        this.optionGenerateBinaryBuilderWither.activates(this.optionGenerateBuilder);
        // The checks of the choices are part of the constructors taking the values of the alternatives.
        this.optionGenerateChoiceChecks.activates(this.optionGenerateValuesConstructor);
        // The factory methods of the alternatives call the all-values constructor.
        this.optionGenerateChoiceFactories.activates(this.optionGenerateValuesConstructor);
        // Builders refer to the according all-value constructor, so {@link #optionGenerateValuesConstructor} must be
        // activated.
        this.optionGenerateBuilder.activates(this.optionGenerateValuesConstructor);
        // Further, any explicit constructor suppresses the implicit default constructor. Thus,
        // {@link #optionGenerateDefaultConstructor} must be activated when creating the all-values constructor, or the
        // required-values (a.k.a. basic) constructor, or the copy constructor. Similarly, the default constructor must
        // be created explicitly if that constructor shall be limited to 'protected' access.
        this.optionGenerateValuesConstructor.activates(this.optionGenerateDefaultConstructor);
        this.optionGenerateBasicConstructor.activates(this.optionGenerateDefaultConstructor);
        this.optionGenerateCopyConstructor.activates(this.optionGenerateDefaultConstructor);
        this.optionProtectedDefaultConstructor.activates(this.optionGenerateDefaultConstructor);
        // Skip {@link #optionHideDefaultFactories} if factory methods shall be removed.
        this.optionRemoveDefaultFactories.deactivates(this.optionHideDefaultFactories);
        // To generate #clone() methods correctly, all potential cloneable classes must implement the Cloneable interface.
        this.optionGenerateClone.doOnActivation(() -> this.outline().getClasses().forEach(c -> this.addInterface(c, Cloneable.class)));
        // TODO: What about final classes in general? Unfortunately, in a multi-XJC-run maven build
        //       some XJC runs may generate final classes but other runs require non-final ;-(
        //   Collection<? extends ClassOutline> classes = new ArrayList<>(this.outline().getClasses());
        //   classes.forEach(c -> { if (!c.getImplClass().isAbstract()) { c.getImplClass().mods().setFinal(true); }});
        //   classes.forEach(c -> { if (c.getSuperClass() != null) { c.getSuperClass().getImplClass().mods().setFinal(false); }});
        return result;
    }

    private static final Predicate<FieldOutline> DEFAULT_CONSTRUCTOR_PARAMETER_FILTER = any -> false;
    private static final Predicate<FieldOutline> MINIMUM_CONSTRUCTOR_PARAMETER_FILTER = OutlineAnalysis::isRequired;
    private static final Predicate<FieldOutline> VALUES_CONSTRUCTOR_PARAMETER_FILTER = any -> true;

    @Override
    protected final boolean runClass(final ClassOutline clazz) {
        this.optionGenerateChoiceChecks.doOnActivation(this::generateChoiceChecks, clazz); // before the constructors, since they call the checks
        final var $defCtor = this.optionGenerateDefaultConstructor.getOnActivation(c -> this.generateConstructor(c, defoult, DEFAULT_CONSTRUCTOR_PARAMETER_FILTER, PUBLIC), clazz);
        final var $reqCtor = this.optionGenerateBasicConstructor.getOnActivation(c -> this.generateConstructor(c, required_values, MINIMUM_CONSTRUCTOR_PARAMETER_FILTER, PUBLIC), clazz);
        final var $valCtor = this.optionGenerateValuesConstructor.getOnActivation(c -> this.generateConstructor(c, all_values, VALUES_CONSTRUCTOR_PARAMETER_FILTER, this.accessOfValuesConstructor(c)), clazz);
        this.optionGenerateCopyConstructor.doOnActivation(this::generateCopyConstructor, clazz);
        this.optionGenerateClone.doOnActivation(this::generateClone, clazz);
        this.optionGenerateChoiceFactories.doOnActivation(c -> $valCtor.ifPresent($vc -> this.generateChoiceFactories(c, $vc)), clazz);
        final var $builder = this.optionGenerateBuilder.getOnActivation(c -> $valCtor.map($vc -> this.generateBuilder(c, $vc)).orElse(null), clazz);
        if (this.optionGenerateInstanceWither.isActivated() || this.optionGenerateAdditionalInstanceWither.isActivated() || this.optionGenerateBinaryInstanceWither.isActivated()) {
            $builder.ifPresent($b -> this.generateWithers(clazz, $b));
        }
        this.optionProtectedDefaultConstructor.doOnActivation(c -> $defCtor.ifPresent($dc -> this.hideDefaultConstructor(c, $dc, $reqCtor, $valCtor, $builder.filter($b -> this.isPublicBuilder()))), clazz);
        this.optionHideDefaultFactories.doOnActivation(this::hideDefaultFactory, clazz);
        this.optionRemoveDefaultFactories.doOnActivation(this::removeDefaultFactory, clazz);
        return true;
    }

    /**
     * The embedded builder is part of the public API only if the user asks for it, either explicitly or by an option that adds further methods to the builder. In contrast, the
     * wither-methods of the instance only utilise it. The accessibility is the same for all classes, since a builder extends the builder of the super-class.
     */
    private final boolean isPublicBuilder() {
        return this.optionGenerateBuilder.isRequested() || this.optionGenerateAdditionalBuilderWither.isRequested() || this.optionGenerateBinaryBuilderWither.isRequested();
    }

    /**
     * The all-values constructor is part of the public API if the user asks for it explicitly, or if there is no other public way to create a complete instance, i.e., neither a
     * builder nor a factory method for each alternative. (The default constructor is no such way, since required fields may lack a setter.) Otherwise, it is {@code protected}, as
     * the constructors of the sub-classes (even of other packages) call it.
     */
    private final int accessOfValuesConstructor(final ClassOutline clazz) {
        final var anyOtherWayExists = (this.optionGenerateBuilder.isActivated() && this.isPublicBuilder()) || this.hasChoiceFactories(clazz);
        return this.optionGenerateValuesConstructor.isRequested() || !anyOtherWayExists ? PUBLIC : PROTECTED;
    }

    private final boolean hasChoiceFactories(final ClassOutline clazz) {
        return this.optionGenerateChoiceFactories.isActivated() && isSingleChoice(clazz) && !clazz.getImplClass().isAbstract();
    }

    private final void addInterface(final ClassOutline clazz, final Class<?> interfaceClass) {
        assertInterface(interfaceClass);
        final var $ImplClass = clazz.getImplClass();
        final var $InterfaceClass = this.reference(interfaceClass);
        if ($InterfaceClass.isAssignableFrom($ImplClass)) {
            LOG.warn(SKIP_INTERFACE, interfaceClass, fullNameOf(clazz));
        } else {
            LOG.info(ADD_INTERFACE, interfaceClass, fullNameOf(clazz));
            note($ImplClass, CLONING, IMPLEMENTS_NOTE, javadocNameOf($InterfaceClass));
            $ImplClass._implements(interfaceClass);
        }
    }

    private final JMethod generateConstructor(final ClassOutline clazz, final String label, final Predicate<? super FieldOutline> passedAsParameter, final int access) {
        // 0/4: Skip as necessary
        final var $lookup = getConstructor(clazz, this.parameterTypesOf(filter(superAndGeneratedPropertiesOf(clazz), passedAsParameter)));
        if ($lookup.isPresent()) {
            LOG.info(SKIP_CONSTRUCTOR, label, fullNameOf(clazz), BECAUSE_CONSTRUCTOR_ALREADY_EXISTS);
            return $lookup.get();
        }
        // 1/4: Declare
        assertAbsent($lookup, () -> "There must not be any " + label + " constructor yet.");
        LOG.info(GENERATE_CONSTRUCTOR, label, fullNameOf(clazz));
        final var superClass = Optional.ofNullable(clazz.getSuperClass());
        final var $ImplClass = clazz.getImplClass();
        final var $constructor = $ImplClass.constructor(access);
        // 2/4: Annotate
        this.hijackGeneratedAnnotation($ImplClass, $constructor, ConstructionPlugin.class, CONSTRUCTOR_COMMENT.format(label));
        // 3/4: Document
        javadocSection($constructor).append(CONSTRUCTOR_JAVADOC_BEGIN.text());
        superClass.ifPresent(sc -> $constructor.javadoc().append(CONSTRUCTOR_JAVADOC_SUPER_CLASS.format(label)));
        $constructor.javadoc().append(CONSTRUCTOR_JAVADOC_END.text());
        note($ImplClass, CONSTRUCTORS, access == PUBLIC ? CONSTRUCTOR_NOTE : CONSTRUCTOR_INTERNAL_NOTE, label);
        // 4/4: Implement
        // (A) Firstly, call super constructor (and pass through according parameters):
        superClass.ifPresent(sc -> {
            final var fieldsViaSuperConstructor = filter(superAndGeneratedPropertiesOf(sc), passedAsParameter);
            if (!fieldsViaSuperConstructor.isEmpty()) {
                $constructor.body().directStatement("// below fields are assigned via super constructor");
                final var $superConstructor = getConstructor(sc.getImplClass(), this.parameterTypesOf(fieldsViaSuperConstructor)).get();
                final var $superInvocation = $constructor.body().invoke("super");
                relayThrows($superConstructor, $constructor, COPY_JAVADOC); // @throws is not inherited for constructor Javadoc, so it must be relayed
                for (final var property : fieldsViaSuperConstructor.entrySet()) {
                    final var $field = property.getValue();
                    final var $parameter = $constructor.param(FINAL, this.parameterTypeOf(property.getKey(), $field), $field.name());
                    $superInvocation.arg($parameter);
                    relayParamDoc($superConstructor, $constructor, $parameter); // @param is not inherited for constructor Javadoc, so it must be relayed
                }
            }
        });
        // (B) Secondly, assign all declared fields with their according parameters:
        final var fieldsWithParameter = filter(generatedPropertiesOf(clazz), passedAsParameter).entrySet();
        if (!fieldsWithParameter.isEmpty()) {
            $constructor.body().directStatement("// below fields are assigned with their according parameter");
            for (final var property : fieldsWithParameter) {
                final var $field = property.getValue();
                final var $parameter = $constructor.param(FINAL, this.parameterTypeOf(property.getKey(), $field), $field.name());
                this.accordingAssignmentAndJavadoc(property, $constructor, $parameter);
            }
        }
        // (C) Thirdly, initialise all declared fields without an according parameter:
        final var fieldsWithInitialisation = filter(generatedPropertiesOf(clazz), not(passedAsParameter));
        if (!fieldsWithInitialisation.isEmpty()) {
            $constructor.body().directStatement("// below fields are assigned with their according initial value");
            this.accordingInitialisationAndJavadoc(fieldsWithInitialisation, $constructor);
        }
        // (D) Finally, check the choices, but only if the values of the alternatives are given (they are optional fields, i.e., otherwise, none of them is set intentionally):
        if (label.equals(all_values)) {
            this.callChoiceChecks(clazz, $constructor);
        }
        return $constructor;
    }

    /**
     * The prefix of the private methods that check the choices (followed by the name of the choice).
     */
    private static final String CHECK = "check";

    /**
     * Generates a private method for each {@code xs:choice} (see {@link de.informaticum.xjc.util.ChoiceAnalysis}) that throws an {@link IllegalArgumentException} if the number of
     * chosen alternatives contradicts the schema. (A method of its own keeps the names of the constructors' parameters free of conflicts.)
     */
    private final void generateChoiceChecks(final ClassOutline clazz) {
        obstaclesOf(clazz).forEach(obstacle -> LOG.warn(SKIP_CHOICE_CHECK, fullNameOf(clazz), obstacle));
        final var $ImplClass = clazz.getImplClass();
        for (final var choice : choicesOf(clazz)) {
            LOG.info(GENERATE_CHOICE_CHECK, choice.fieldNames(), fullNameOf(clazz));
            final var $check = $ImplClass.method(PRIVATE | FINAL, this.codeModel().VOID, checkNameOf(choice));
            this.hijackGeneratedAnnotation($ImplClass, $check, ConstructionPlugin.class, CHOICE_CHECK_COMMENT.text());
            note($ImplClass, CHOICES, CHOICE_CHECK_NOTE);
            $check._throws(IllegalArgumentException.class);
            javadocSection($check).append(CHOICE_CHECK_JAVADOC.format(choice.isOptional() ? "at most" : "exactly", choice.fieldNames()));
            javadocSection($check.javadoc().addThrows(IllegalArgumentException.class)).append(CHOICE_CHECK_THROWS.format(choice.isOptional() ? "" : "none or ", choice.fieldNames()));
            final var $String = this.reference(String.class);
            final var $chosen = $check.body().decl(FINAL, this.reference(List.class).narrow($String), "chosen", _new(this.reference(ArrayList.class).narrow(new JClass[0])));
            choice.alternatives().forEach((field, $field) -> $check.body()._if(Choice.isChosen(field, $this.ref($field)))._then().add($chosen.invoke("add").arg(lit($field.name()))));
            final var $size = $chosen.invoke("size");
            final var rule = (choice.isOptional() ? "At most" : "Exactly") + " one of " + choice.fieldNames() + " must be set, but found ";
            $check.body()._if(choice.isOptional() ? $size.gt(lit(1)) : $size.ne(lit(1)))._then()
                         ._throw(_new(this.reference(IllegalArgumentException.class)).arg(lit(rule).plus($chosen.invoke("size")).plus(lit(": ")).plus($chosen)));
        }
    }

    private static final String checkNameOf(final Choice choice) {
        return CHECK + choice.name().orElse("") + CHOICE;
    }

    /**
     * Calls the checks of all choices declared by the given class. (The constructor of the super-class checks its own choices.)
     */
    private final void callChoiceChecks(final ClassOutline clazz, final JMethod $constructor) {
        if (!this.optionGenerateChoiceChecks.isActivated()) {
            return;
        }
        for (final var choice : choicesOf(clazz)) {
            final var $check = getMethod(clazz, checkNameOf(choice), new JType[0]).get();
            $constructor.body().add($this.invoke($check));
            relayThrows($check, $constructor, CHOICE_CHECK_THROWS.format(choice.isOptional() ? "" : "none or ", choice.fieldNames()));
        }
    }

    /**
     * The prefix of the factory methods for the alternatives (followed by the name of the property).
     */
    private static final String OF = "of";

    private static final String EMPTY_ELEMENT = "emptyElement";

    /**
     * Generates a static factory method for each alternative if the content of the class consists of one single {@code xs:choice} only, i.e., apart from optional attributes,
     * there is no other value to be given. So an invalid number of alternatives is not even possible.
     */
    private final void generateChoiceFactories(final ClassOutline clazz, final JMethod $valCtor) {
        final var choices = superAndDeclaredChoicesOf(clazz);
        if (choices.isEmpty()) {
            return;
        }
        final var properties = superAndGeneratedPropertiesOf(clazz);
        if (!isSingleChoice(clazz)) {
            LOG.info(SKIP_CHOICE_FACTORIES, fullNameOf(clazz), BECAUSE_NOT_A_SINGLE_CHOICE);
        } else if (clazz.getImplClass().isAbstract()) {
            LOG.info(SKIP_CHOICE_FACTORIES, fullNameOf(clazz), BECAUSE_CLASS_IS_ABSTRACT);
        } else {
            choices.get(0).alternatives().keySet().forEach(alternative -> this.generateChoiceFactory(clazz, $valCtor, properties, alternative));
        }
    }

    private static final boolean isSingleChoice(final ClassOutline clazz) {
        final var choices = superAndDeclaredChoicesOf(clazz);
        return choices.size() == 1
               && superAndGeneratedPropertiesOf(clazz).entrySet().stream().allMatch(p -> choices.get(0).alternatives().containsKey(p.getKey()) || isOptionalAttribute(p));
    }

    private static final boolean isOptionalAttribute(final Entry<FieldOutline, JFieldVar> property) {
        return property.getKey().getPropertyInfo() instanceof CAttributePropertyInfo && isOptional(property.getKey()) && !property.getValue().type().isPrimitive();
    }

    private final void generateChoiceFactory(final ClassOutline clazz, final JMethod $valCtor, final Map<FieldOutline, JFieldVar> properties, final FieldOutline alternative) {
        final var $ImplClass = clazz.getImplClass();
        final var $field = properties.get(alternative);
        final var methodName = OF + alternative.getPropertyInfo().getName(true);
        final var $type = this.parameterTypeOf(alternative, $field);
        if (getMethod(clazz, methodName, $type).isPresent()) {
            LOG.warn(SKIP_CHOICE_FACTORIES, fullNameOf(clazz), BECAUSE_METHOD_ALREADY_EXISTS);
            return;
        }
        // (A) Factory method with the value of the alternative [XyzClass#ofAbc(AbcType)]
        LOG.info(GENERATE_CHOICE_FACTORY, fullNameOf(clazz), methodName, $type);
        final var $IllegalArgumentException = this.reference(IllegalArgumentException.class);
        final var $factory = $ImplClass.method(PUBLIC | STATIC, $ImplClass, methodName);
        final var $value = $factory.param(FINAL, $type, $field.name());
        $factory._throws($IllegalArgumentException);
        this.hijackGeneratedAnnotation($ImplClass, $factory, ConstructionPlugin.class, CHOICE_FACTORY_COMMENT.text());
        javadocSection($factory).append(CHOICE_FACTORY_JAVADOC.format(javadocNameOf(alternative.parent()), javadocNameOf($field)));
        note($ImplClass, CHOICES, CHOICE_FACTORY_NOTE);
        javadocSection($factory.javadoc().addParam($value)).append(CHOICE_FACTORY_PARAM.format(javadocNameOf(alternative.parent()), javadocNameOf($field)));
        javadocSection($factory.javadoc().addReturn()).append(CHOICE_FACTORY_RETURN.text());
        final var collection = alternative.getPropertyInfo().isCollection();
        javadocSection($factory.javadoc().addThrows($IllegalArgumentException)).append(CHOICE_FACTORY_THROWS.format(collection ? " or empty" : ""));
        $factory.body()._if(Choice.isNotChosen(alternative, $value))._then()
                       ._throw(_new($IllegalArgumentException).arg(lit("Alternative '" + $field.name() + "' must not be null" + (collection ? " or empty!" : "!"))));
        $factory.body()._return(properties.keySet().stream().map(f -> f.equals(alternative) ? $value : $null).reduce(_new(clazz.implRef), JInvocation::arg, JInvocation::arg));
        // (B) Factory method without a value if the element has no type and so may be empty [XyzClass#ofAbc()]
        untypedElementNameOf(alternative).ifPresent(name -> {
            LOG.info(GENERATE_CHOICE_FACTORY, fullNameOf(clazz), methodName, "");
            final var $emptyFactory = $ImplClass.method(PUBLIC | STATIC, $ImplClass, methodName);
            this.hijackGeneratedAnnotation($ImplClass, $emptyFactory, ConstructionPlugin.class, CHOICE_FACTORY_COMMENT.text());
            javadocSection($emptyFactory).append(CHOICE_FACTORY_JAVADOC.format(javadocNameOf(alternative.parent()), javadocNameOf($field)));
            javadocSection($emptyFactory).append(CHOICE_FACTORY_EMPTY_HINT.text());
            javadocSection($emptyFactory.javadoc().addReturn()).append(CHOICE_FACTORY_RETURN.text());
            final var $element = invoke(this.emptyElementOf(clazz)).arg(lit(name.getNamespaceURI())).arg(lit(name.getLocalPart()));
            $emptyFactory.body()._return(invoke($factory).arg($element));
        });
    }

    /**
     * Returns the private static helper method of the given class that creates an empty DOM element, and generates that method if it does not exist yet. A DOM element is the only
     * value that JAXB marshals as an empty element without an {@code xsi:type} for a field of type {@link Object}.
     */
    private final JMethod emptyElementOf(final ClassOutline clazz) {
        final var $ImplClass = clazz.getImplClass();
        final var $String = this.reference(String.class);
        final var $existing = $ImplClass.getMethod(EMPTY_ELEMENT, new JType[] { $String, $String });
        if ($existing != null) {
            return $existing;
        }
        final var $method = $ImplClass.method(PRIVATE | STATIC, Element.class, EMPTY_ELEMENT);
        final var $namespace = $method.param(FINAL, $String, "namespaceURI");
        final var $name = $method.param(FINAL, $String, "localName");
        this.hijackGeneratedAnnotation($ImplClass, $method, ConstructionPlugin.class, EMPTY_ELEMENT_COMMENT.text());
        javadocSection($method).append(EMPTY_ELEMENT_JAVADOC.text());
        $method.javadoc().addParam($namespace).append(EMPTY_ELEMENT_NAMESPACE.text());
        $method.javadoc().addParam($name).append(EMPTY_ELEMENT_NAME.text());
        $method.javadoc().addReturn().append(EMPTY_ELEMENT_RETURN.text());
        final var $try = $method.body()._try();
        $try.body()._return(this.reference(DocumentBuilderFactory.class).staticInvoke("newInstance").invoke("newDocumentBuilder").invoke("newDocument").invoke("createElementNS")
                                .arg($namespace).arg($name));
        final var $catch = $try._catch(this.reference(ParserConfigurationException.class));
        $catch.body()._throw(_new(this.reference(IllegalStateException.class)).arg($catch.param("unexpected")));
        return $method;
    }

    private final void generateCopyConstructor(final ClassOutline clazz) {
        // 0/4: Skip as necessary
        final var $lookup = getConstructor(clazz, clazz);
        if ($lookup.isPresent()) {
            LOG.warn(SKIP_CONSTRUCTOR, copy, fullNameOf(clazz), BECAUSE_CONSTRUCTOR_ALREADY_EXISTS);
            return;
        }
        // 1/4: Declare
        assertAbsent($lookup, "There must not be any copy constructor yet.");
        LOG.info(GENERATE_CONSTRUCTOR, copy, fullNameOf(clazz));
        final var superClass = Optional.ofNullable(clazz.getSuperClass());
        final var $ImplClass = clazz.getImplClass();
        final var $constructor = $ImplClass.constructor(PUBLIC);
        final var $blueprint = $constructor.param(FINAL, $ImplClass, "blueprint");
        // 2/4: Annotate
        this.hijackGeneratedAnnotation($ImplClass, $constructor, ConstructionPlugin.class, CONSTRUCTOR_COMMENT.format(copy));
        // 3/4: Document
        javadocSection($constructor).append(CONSTRUCTOR_JAVADOC_BEGIN.text());
        superClass.ifPresent(sc -> $constructor.javadoc().append(CONSTRUCTOR_JAVADOC_SUPER_CLASS.format(copy)));
        $constructor.javadoc().append(CONSTRUCTOR_JAVADOC_END.text());
        javadocSection($constructor.javadoc().addParam($blueprint)).append(CONSTRUCTOR_BLUEPRINT_ARGUMENT.text());
        javadocSection($constructor.javadoc().addThrows(IllegalArgumentException.class)).append(CONSTRUCTOR_ILLEGAL_BLUEPRINT.text());
        javadocSection($constructor).append(COPY_CONSTRUCTOR_COPIES_HINT.text());
        note($ImplClass, CONSTRUCTORS, CONSTRUCTOR_NOTE, copy);
        // 4/4: Implement
        // (A) Firstly, call super constructor:
        $constructor._throws(IllegalArgumentException.class);
        if (superClass.isPresent()) {
            $constructor.body().invoke("super").arg($blueprint);
        } else {
            $constructor.body()._if($blueprint.eq($null))._then()._throw(_new(this.reference(IllegalArgumentException.class)).arg(lit("Required argument 'blueprint' must not be null!")));
        }
        // (B) Secondly, initialise all declared fields:
        final var fields = generatedPropertiesOf(clazz).entrySet();
        if (!fields.isEmpty()) {
            $constructor.body().directStatement("// below fields are assigned with their according blueprint value");
            for (final var property : fields) {
                final var $field = property.getValue();
                // a copy is meant to be independent of its blueprint, and so it copies the values regardless of optionDefensiveCopies (as clone() does)
                final var $nonNull = cloneExpressionFor($field.type(), $blueprint.ref($field), eagerCollectionClassOf(property.getKey())).orElse($blueprint.ref($field));
                accordingAssignment(property, $constructor, $blueprint.ref($field), WITHOUT_DEFAULT_VALUE, $nonNull);
            }
        }
        attributeWildcardOf(clazz).ifPresent($attributes -> $constructor.body().add($this.ref($attributes).invoke("putAll").arg($blueprint.ref($attributes))));
        // (C) Finally, check the choices (an invalid blueprint instance is rejected, as it is for a missing required value):
        this.callChoiceChecks(clazz, $constructor);
    }

    private final void hideDefaultConstructor(final ClassOutline clazz, final JMethod $defCtor,
                                              final Optional<? extends JMethod> $reqCtor, final Optional<? extends JMethod> $valCtor,
                                              final Optional<? extends JDefinedClass> $publicBuilder) {
        final var anyOtherConstructorExists = !getConstructors(clazz, c -> c.params().size() > 0 && (c.mods().getValue() & PUBLIC) != 0).isEmpty();
        if ($valCtor.isPresent() && $valCtor.get().params().isEmpty()) {
            LOG.info(SKIP_HIDING_OF_SIMILAR, defoult, fullNameOf(clazz), all_values);
        } else if ($reqCtor.isPresent() && $reqCtor.get().params().isEmpty()) {
            LOG.info(SKIP_HIDING_OF_SIMILAR, defoult, fullNameOf(clazz), required_values);
        } else if (!anyOtherConstructorExists && $publicBuilder.isEmpty() && !this.hasChoiceFactories(clazz)) {
            LOG.info(ABORT_HIDING_OF, defoult, fullNameOf(clazz), BECAUSE_NO_ALTERNATIVE_EXISTS);
        } else {
            LOG.info(HIDE_CONSTRUCTOR, defoult, fullNameOf(clazz));
            this.appendGeneratedAnnotation(enclosingClass($defCtor), $defCtor, PROTECTED_CONSTRUCTOR_COMMENT.format(ConstructionPlugin.class.getName()));
            if ($publicBuilder.isPresent()) {
                note(clazz.getImplClass(), CONSTRUCTORS, anyOtherConstructorExists ? PROTECTED_CONSTRUCTOR_BUILDER_NOTE : PROTECTED_CONSTRUCTOR_BUILDER_ONLY_NOTE,
                     javadocNameOf($publicBuilder.get()));
            } else {
                note(clazz.getImplClass(), CONSTRUCTORS, anyOtherConstructorExists ? PROTECTED_CONSTRUCTOR_NOTE : PROTECTED_CONSTRUCTOR_FACTORIES_NOTE);
            }
            $defCtor.mods().setProtected();
            if (!this.optionHideDefaultFactories.isActivated() && !this.optionRemoveDefaultFactories.isActivated()) { // otherwise, there will be no such factory method (see removeInterfaceFactory)
                interfaceFactoryMethodOf(clazz).ifPresent($factory -> this.delegateFactory(clazz, $factory));
            }
        }
    }

    /**
     * The object factory next to the interfaces (global binding customisation {@code generateValueClass="false"}) has no access to a {@code protected} constructor of an
     * implementation class, but the object factory next to the implementation classes has. Thus, the former delegates to the latter.
     */
    private final void delegateFactory(final ClassOutline clazz, final JMethod $factory) {
        final var $ObjectFactory = clazz._package().objectFactory();
        assertPresent(getMethod($ObjectFactory, $factory.name()), () -> "There must be a factory method [" + $ObjectFactory.fullName() + "#" + $factory.name() + "()].");
        LOG.info(DELEGATE_FACTORY, clazz._package()._package().name(), $factory.name(), $ObjectFactory.fullName());
        eraseBody($factory)._return(_new($ObjectFactory).invoke($factory.name()));
        note(interfaceFactoryOf(clazz), FACTORY_METHODS, DELEGATING_FACTORY_NOTE, javadocNameOf($ObjectFactory));
    }

    private final void generateClone(final ClassOutline clazz) {
        // 0/4: Skip as necessary
        final var $lookup = getMethod(clazz, clone);
        if ($lookup.isPresent()) {
            LOG.warn(SKIP_METHOD, fullNameOf(clazz), CLONE_SIGNATURE, BECAUSE_METHOD_ALREADY_EXISTS);
            return;
        }
        // 1/4: Declare
        assertAbsent($lookup, "There must not be any method #clone() yet.");
        LOG.info(GENERATE_METHOD, fullNameOf(clazz), CLONE_SIGNATURE);
        final var $ImplClass = clazz.getImplClass();
        assertTrue(this.reference(Cloneable.class).isAssignableFrom($ImplClass), () -> "The class [" + $ImplClass.fullName() + "] must implement the interface Cloneable.");
        final var $clone = $ImplClass.method(PUBLIC, $ImplClass, clone);
        // 2/4: Annotate
        $clone.annotate(Override.class);
        this.hijackGeneratedAnnotation($ImplClass, $clone, ConstructionPlugin.class, CLONE_COMMENT.text());
        // 3/4: Document
        javadocSection($clone).append(CLONE_JAVADOC.text());
        javadocSection($clone.javadoc().addReturn()).append(CLONE_RETURN.text());
        note($ImplClass, CLONING, CLONE_NOTE);
        // 4/4: Implement
        final JBlock $body;
        if (clazz.getSuperClass() == null) {
            // case (a): there is no JAXB-bound super class -- incorporate the CloneNotSupportedException
            final var $try = $clone.body()._try();
            $body = $try.body();
            final var $catch = $try._catch(this.reference(CloneNotSupportedException.class));
            final var $bug = $catch.param("bug");
            $bug.mods().setFinal(true);
            $catch.body()._throw(_new(this.reference(RuntimeException.class)).arg("Seriously?!? Super's #clone() failed, although this class implements the Cloneable interface.").arg($bug));
        } else {
            // case (b): there is a JAXB-bound super class -- no need to handle a CloneNotSupportedException
            $body = $clone.body();
        }
        final var $replica = $body.decl(FINAL, $ImplClass, "replica", cast($ImplClass, $super.invoke(clone)));
        for (final var property : generatedPropertiesOf(clazz).entrySet()) {
            final var $field = property.getValue();
            final var $cloneExpression = cloneExpressionFor($field.type(), $this.ref($field), eagerCollectionClassOf(property.getKey()));
            if ($cloneExpression.isEmpty()) {
                $body.assign($replica.ref($field), $this.ref($field));
            } else {
                $body.assign($replica.ref($field), cond($this.ref($field).eq($null), $null, $cloneExpression.get()));
            }
        }
        attributeWildcardOf(clazz).ifPresent($attributes -> $body.assign($replica.ref($attributes), copyOfAttributes($this.ref($attributes))));
        $body._return($replica);
        // a separate interface (generateValueClass="false") is cloneable and declares the new method, too
        if (hasSeparateInterface(clazz)) {
            if (!this.reference(Cloneable.class).isAssignableFrom(clazz.ref)) {
                clazz.ref._implements(Cloneable.class);
            }
            declareAtInterface(clazz, $clone, clazz.ref);
        }
    }

    private final JDefinedClass generateBuilder(final ClassOutline clazz, final JMethod $valCtor) {
        // 0/5: Skip as necessary
        final var builderClassName = guessBuilderName(clazz);
        final var $lookup = getEmbeddedClass(clazz, builderClassName);
        if ($lookup.isPresent()) {
            LOG.info(SKIP_NESTED_BUILDER, fullNameOf(clazz), BECAUSE_NESTED_BUILDER_ALREADY_EXISTS);
            return $lookup.get();
        }
        // 1/5: Create Builder, Constructors, and Factory methods
        assertAbsent($lookup, () -> "There must not be any nested class [" + builderClassName + "] yet.");
        final var superClazz = clazz.getSuperClass();
        final var superBuilder = Optional.ofNullable(superClazz).flatMap(s -> getEmbeddedClass(s, guessBuilderName(s)));
        final var $ImplClass = clazz.getImplClass();
        final var modifiers = $ImplClass.mods().getValue() & ~STATIC; // exclude "static" modifier (happens for nested types)
        // (A.1) Generate embedded Builder [XyzClass.Builder] ...
        LOG.info(GENERATE_NESTED_BUILDER, fullNameOf(clazz));
        final var access = this.isPublicBuilder() ? modifiers : (modifiers & ~PUBLIC) | PROTECTED; // of the builder and its entry points only, not of its methods
        final var $Builder = this.outline().getClassFactory().createClass($ImplClass, access, builderClassName, clazz.target.getLocator());
        this.hijackGeneratedAnnotation($ImplClass, $Builder, ConstructionPlugin.class, BUILDER_COMMENT.text());
        javadocSection($Builder).append(BUILDER_JAVADOC.format(javadocNameOf(clazz)));
        noteGenerated($Builder);
        if (!superAndGeneratedPropertiesOf(clazz).isEmpty()) {
            note($Builder, WITHERS, BUILDER_COPIES_NOTE);
        }
        // ... (A.2) including the default constructor [XyzClass.Builder#Builder()] ...
        LOG.debug(GENERATE_CONSTRUCTOR, defoult, $Builder.fullName());
        final var $builderDefaultConstructor = $Builder.constructor(PROTECTED /* keep protected, programmer should call Xyz#builder() instead */);
        this.hijackGeneratedAnnotation($ImplClass, $builderDefaultConstructor, ConstructionPlugin.class, BUILDER_DEFAULT_CONSTRUCTOR_COMMENT.text());
        javadocSection($builderDefaultConstructor).append(BUILDER_DEFAULT_CONSTRUCTOR.text());
        // ... (A.3) including the blueprint constructor [XyzClass.Builder#Builder(XyzClass)] ...
        LOG.debug(GENERATE_CONSTRUCTOR, blueprint, $Builder.fullName());
        final var $builderBlueprintConstructor = $Builder.constructor(PROTECTED/* keep protected, programmer must call Xyz#toBuilder() instead */);
        this.hijackGeneratedAnnotation($ImplClass, $builderBlueprintConstructor, ConstructionPlugin.class, BUILDER_BLUEPRINT_CONSTRUCTOR_COMMENT.text());
        javadocSection($builderBlueprintConstructor).append(BUILDER_BLUEPRINT_CONSTRUCTOR.text());
        final var $blueprintParam = $builderBlueprintConstructor.param(FINAL, $ImplClass, "blueprint");
        javadocSection($builderBlueprintConstructor.javadoc().addParam($blueprintParam)).append(BUILDER_BLUEPRINT_ARGUMENT.text());
        // ... (A.4) including the #build() method [XyzClass.Builder#build()]
        LOG.debug(GENERATE_METHOD, $Builder.fullName(), BUILD_SIGNATURE);
        final var $build = $Builder.method(modifiers, $ImplClass, build);
        javadocSection($build).append(BUILDER_BUILD_JAVADOC.format(javadocNameOf(clazz)));
        javadocSection($build.javadoc().addReturn()).append(BUILDER_BUILD_RETURN.format(javadocNameOf(clazz)));
        // (B.1) Anticipate static #builder() method [XyzClass#builder()]
        // do not declare static #builder() method generally because this method cannot be implemented if Builder is abstract
        // (B.2) Generate #toBuilder() method [XyzClass#toBuilder()]
        LOG.info(GENERATE_METHOD, fullNameOf(clazz), TOBUILDER_METHOD_SIGNATURE);
        final var $toBuilder = $ImplClass.method(access, $Builder, toBuilder);
        javadocSection($toBuilder).append(TOBUILDER_METHOD_JAVADOC.format(javadocNameOf($Builder)));
        javadocSection($toBuilder.javadoc().addReturn()).append(TOBUILDER_METHOD_RETURN.format(javadocNameOf($Builder)));
        // 2/5: Follow class hierarchy
        if (superClazz != null) {
            // (A.1++) Embedded Builder has super class [XyzClass.Builder]
            $Builder._extends(superBuilder.get());
            // (A.2++) Embedded Builder's default constructor calls super constructor [XyzClass.Builder#Builder()]
            $builderDefaultConstructor.body().invoke("super");
            // (A.3++) Embedded Builder's blueprint constructor calls super constructor [XyzClass.Builder#Builder(XyzClass)]
            $builderBlueprintConstructor.body().invoke("super").arg($blueprintParam);
            // (A.4++) Embedded Builder's #build() method overrides super method [XyzClass.Builder#build()]
            $build.annotate(Override.class);
            // (B.2++) ImplClass's #toBuilder() method overrides super method [XyzClass#toBuilder()]
            $toBuilder.annotate(Override.class);
        }
        this.hijackGeneratedAnnotation($ImplClass, $toBuilder, ConstructionPlugin.class, TOBUILDER_METHOD_COMMENT.text());
        this.hijackGeneratedAnnotation($ImplClass, $build, ConstructionPlugin.class, BUILDER_BUILD_COMMENT.text());
        // 3/5: Implement relevant builder methods (they remain abstract if the class is abstract; the explicit declaration forces sub-classes to override them accordingly)
        if ($Builder.isAbstract()) {
            note($ImplClass, BUILDER, this.isPublicBuilder() ? BUILDER_ABSTRACT_NOTE : BUILDER_ABSTRACT_INTERNAL_NOTE, javadocNameOf($Builder));
        } else {
            note($ImplClass, BUILDER, this.isPublicBuilder() ? BUILDER_NOTE : BUILDER_INTERNAL_NOTE, javadocNameOf($Builder));
            // (A.4++) Implement embedded Builder's #build() method [XyzClass.Builder#build()]
            // a user-specified implementation class (JAXB class customisation implClass) is the one and only class to instantiate (as the object factory does)
            if (clazz.implRef != $ImplClass) {
                LOG.info(USE_IMPLEMENTATION_CLASS, fullNameOf(clazz), clazz.implRef.fullName());
                javadocSection($build).append(BUILDER_BUILD_IMPLCLASS_HINT.format(clazz.implRef.fullName(), javadocNameOf(clazz)));
            }
            final var $instance = superAndGeneratedPropertiesOf(clazz).values().stream().map($p -> $this.ref($p)).reduce(_new(clazz.implRef), JInvocation::arg, JInvocation::arg);
            // the constructor does not take the attributes of an attribute wildcard, so the builder puts them into the new instance
            $build.body()._return(superOrDeclaredAttributeWildcardOf(clazz).isPresent() ? $this.invoke(TRANSFER_ATTRIBUTES).arg($instance) : $instance);
            relayThrows($valCtor, $build, BUILDER_BUILD_RELAY_THROWS.text());
{
            // (B.1++) Generate/Implement static #builder() method [XyzClass#builder()]
            LOG.info(GENERATE_METHOD, fullNameOf(clazz), BUILDER_METHOD_SIGNATURE);
            final var $builder = $ImplClass.method(access | STATIC, $Builder, builder);
            this.hijackGeneratedAnnotation($ImplClass, $builder, ConstructionPlugin.class, BUILDER_METHOD_COMMENT.text());
            javadocSection($builder).append(BUILDER_METHOD_JAVADOC.format(javadocNameOf($Builder)));
            javadocSection($builder.javadoc().addReturn()).append(BUILDER_METHOD_RETURN.format(javadocNameOf($Builder)));
            $builder.body()._return(_new($Builder));
}
            // (B.2++) ImplClass's #toBuilder() method returns new Builder instance [XyzClass#toBuilder()]
            $toBuilder.body()._return(_new($Builder).arg($this));
            // Do not relay thrown IllegalArgumentException because the 'null' instance will not happen.
        }
        // (A.3++) Implement blueprint constructor's parameter validation [XyzClass.Builder#Builder(XyzClass)]
        if (superClazz == null) {
            $builderBlueprintConstructor.body()._if($blueprintParam.eq($null))._then()._throw(_new(this.reference(IllegalArgumentException.class)).arg(lit("Required argument 'blueprint' must not be null!")));
        }
        $builderBlueprintConstructor._throws(IllegalArgumentException.class);
        javadocSection($builderBlueprintConstructor.javadoc().addThrows(IllegalArgumentException.class)).append(BUILDER_ILLEGAL_BLUEPRINT.text());
        // 4/5: Handle declared fields
        for (final var property : generatedPropertiesOf(clazz).entrySet()) {
            final var field = property.getKey();
            final var $field = property.getValue();
            // (A.1++) Generate field into embedded Builder (must be 'protected' to be accessible by sub-builders) [XyzClass.Builder]
            $Builder.field(PROTECTED, $field.type(), $field.name(), this.defaultExpressionFor(field).orElse($null));
            // (A.3++) Declare blueprint constructor's field assignment (no defaults; always copied, since the builder's adders modify the stored collections, and so the
            //         blueprint must never share them; even an incomplete blueprint is accepted, since it may be completed until #build() checks the result)
            //         [XyzClass.Builder#Builder(XyzClass)]
            final var $blueprintValue = $blueprintParam.ref($field);
            if ($field.type().isPrimitive()) {
                $builderBlueprintConstructor.body().assign($this.ref($field), $blueprintValue);
            } else {
                assignOrNull($field, $builderBlueprintConstructor, $blueprintValue, cloneExpressionFor($field.type(), $blueprintValue, eagerCollectionClassOf(field)).orElse($blueprintValue));
            }
{
            // (C.1) Generate Builder's "wither"-method for declared property [XyzClass.Builder#withAbc(AbcType)]
            final var $wither = $Builder.method(modifiers & ~ABSTRACT, $Builder, guessWitherName(field));
            this.hijackGeneratedAnnotation($ImplClass, $wither, ConstructionPlugin.class, BUILDER_WITHER_COMMENT.text());
            javadocSection($wither).append(BUILDER_WITHER_JAVADOC.format(javadocNameOf(field.parent().getImplClass()), javadocNameOf($field)));
            javadocSection($wither.javadoc().addReturn()).append(BUILDER_WITHER_RETURN.text());
            final var $witherParam = $wither.param(FINAL, this.parameterTypeOf(field, $field), $field.name());
            // assignment without defaults; always copied, since the builder's adders modify the stored collections, and so the caller's value must never be shared
            final var $storedWitherParam = this.storedExpressionOf(field, $field, $witherParam);
            this.accordingAssignmentAndJavadoc(property, $wither, $witherParam, WITHOUT_DEFAULT_VALUE, cloneExpressionFor(property.getValue().type(), $storedWitherParam, eagerCollectionClassOf(field)).orElse($storedWitherParam));
            $wither.body()._return($this);
}
            if (this.optionGenerateBinaryBuilderWither.isActivated() && this.isBinaryType($field.type())) {
                // (F.1) Generate Builder's binary "wither"-methods for declared byte[] property
                // [XyzClass.Builder#withAbcFrom(ByteBuffer), XyzClass.Builder#withAbcFrom(InputStream)]
                this.generateBinaryBuilderWither(clazz, $Builder, property, modifiers, this.reference(ByteBuffer.class),
                                                 $source -> invoke(this.remainingBytesOf(clazz)).arg($source));
                this.generateBinaryBuilderWither(clazz, $Builder, property, modifiers, this.reference(InputStream.class), $source -> $source.invoke("readAllBytes"));
            }
            if (this.optionGenerateAdditionalBuilderWither.isActivated() && field.getPropertyInfo().isCollection() && !isIndexed(field)) {
{
                // (D.1) Generate Builder's "adder"-method for declared Collection<T> property [XyzClass.Builder#addAbc(T)]
                final var $adder = $Builder.method(modifiers & ~ABSTRACT, $Builder, guessAdderName(field));
                this.hijackGeneratedAnnotation($ImplClass, $adder, ConstructionPlugin.class, BUILDER_ADDER_COMMENT.text());
                javadocSection($adder).append(BUILDER_ADDER_JAVADOC.format(javadocNameOf(field.parent().getImplClass()), javadocNameOf($field)));
                javadocSection($adder.javadoc().addReturn()).append(BUILDER_ADDER_RETURN.text());
                // TODO: Any parameter check? Null-check? Maximum number of elements? Even throw IllegalArgumentException?
                final var $adderParam = $adder.param(FINAL, typeParameterOf($field.type().boxify()), guessItemName(field, $field));
                javadocSection($adder.javadoc().addParam($adderParam)).append(BUILDER_ADDER_ARGUMENT.format(javadocNameOf(field.parent().getImplClass()), javadocNameOf($field)));
                $adder.body()._if($this.ref($field).eq($null))._then().assign($this.ref($field), emptyModifiableCollectionFor(field));
                $adder.body().add($this.ref($field).invoke("add").arg($adderParam));
                $adder.body()._return($this);
}
{
                // (D.2) Generate Builder's "remover"-method for declared Collection<T> property [XyzClass.Builder#removeAbc(T)]
                final var $remover = $Builder.method(modifiers & ~ABSTRACT, $Builder, guessRemoverName(field));
                this.hijackGeneratedAnnotation($ImplClass, $remover, ConstructionPlugin.class, BUILDER_REMOVER_COMMENT.text());
                javadocSection($remover).append(BUILDER_REMOVER_JAVADOC.format(javadocNameOf(field.parent().getImplClass()), javadocNameOf($field)));
                javadocSection($remover.javadoc().addReturn()).append(BUILDER_REMOVER_RETURN.text());
                // TODO: Any collection check? Minimum number of elements? Even throw IllegalArgumentException?
                final var $removerParam = $remover.param(FINAL, typeParameterOf($field.type().boxify()), guessItemName(field, $field));
                javadocSection($remover.javadoc().addParam($removerParam)).append(BUILDER_REMOVER_ARGUMENT.format(javadocNameOf(field.parent().getImplClass()), javadocNameOf($field)));
                $remover.body()._if(not($this.ref($field).eq($null)))._then().add($this.ref($field).invoke("remove").arg($removerParam));
                $remover.body()._return($this);
}
            }
        }
        attributeWildcardOf(clazz).ifPresent($attributes -> this.generateBuilderAttributes(clazz, $Builder, $attributes, modifiers, $builderBlueprintConstructor, $blueprintParam));
        // 5/5: Handle inherited fields
        superOrDeclaredAttributeWildcardOf(superClazz).ifPresent($attributes -> {
            // Override Builder's "wither"-method for the inherited attributes [XyzClass.Builder#withOtherAttributes(Map)]
            final var $wither = $Builder.method(modifiers & ~ABSTRACT, $Builder, WITH_ATTRIBUTES);
            $wither.annotate(Override.class);
            this.hijackGeneratedAnnotation($ImplClass, $wither, ConstructionPlugin.class, BUILDER_WITHER_COMMENT.text());
            $wither.body().invoke($super, $wither).arg($wither.param(FINAL, $attributes.type(), $attributes.name()));
            $wither.body()._return($this);
        });
        for (final var property : superAndGeneratedPropertiesOf(superClazz).entrySet()) {
            final var field = property.getKey();
            final var $field = property.getValue();
            final var $SuperBuilder = superBuilder.get();
{
            // (C.1++) Override Builder's "wither"-method for each inherited property [XyzClass.Builder#withAbc(AbcType)]
            final var $wither = $Builder.method(modifiers & ~ABSTRACT, $Builder, guessWitherName(field));
            $wither.annotate(Override.class);
            this.hijackGeneratedAnnotation($ImplClass, $wither, ConstructionPlugin.class, BUILDER_WITHER_COMMENT.text());
            final var $witherParam = $wither.param(FINAL, this.parameterTypeOf(field, $field), $field.name());
            $wither.body().invoke($super, $wither).arg($witherParam);
            $wither.body()._return($this);
            relayThrows(getMethod($SuperBuilder, guessWitherName(field), this.parameterTypeOf(field, $field)).get(), $wither);
}
            if (this.optionGenerateBinaryBuilderWither.isActivated() && this.isBinaryType($field.type())) {
                // (F.1++) Override Builder's binary "wither"-methods for each inherited byte[] property [XyzClass.Builder#withAbcFrom(ByteBuffer), ...]
                for (final var $SourceType : List.of(this.reference(ByteBuffer.class), this.reference(InputStream.class))) {
                    final var $superWither = getMethod($SuperBuilder, guessWitherName(field) + FROM, $SourceType).get();
                    final var $binaryWither = $Builder.method(modifiers & ~ABSTRACT, $Builder, $superWither.name());
                    sortJavadocThrows($binaryWither); // deterministic order of the several @throws tags (IOException, IllegalArgumentException)
                    $binaryWither.annotate(Override.class);
                    this.hijackGeneratedAnnotation($ImplClass, $binaryWither, ConstructionPlugin.class, BUILDER_BINARY_WITHER_COMMENT.text());
                    final var $binaryWitherParam = $binaryWither.param(FINAL, $SourceType, $field.name());
                    $binaryWither.body().invoke($super, $binaryWither).arg($binaryWitherParam);
                    $binaryWither.body()._return($this);
                    relayThrows($superWither, $binaryWither);
                }
            }
            if (this.optionGenerateAdditionalBuilderWither.isActivated() && field.getPropertyInfo().isCollection() && !isIndexed(field)) {
{
                // (D.1++) Override Builder's "adder"-method for each inherited Collection<T> property [XyzClass.Builder#addAbc(T)]
                final var $adder = $Builder.method(modifiers & ~ABSTRACT, $Builder, guessAdderName(field));
                $adder.annotate(Override.class);
                this.hijackGeneratedAnnotation($ImplClass, $adder, ConstructionPlugin.class, BUILDER_ADDER_COMMENT.text());
                final var $adderParam = $adder.param(FINAL, typeParameterOf($field.type().boxify()), guessItemName(field, $field));
                $adder.body().invoke($super, $adder).arg($adderParam);
                $adder.body()._return($this);
                // TODO: Relay @throws? Currently no exception is thrown.
}
{
                // (D.2++) Override Builder's "remover"-method for each inherited Collection<T> property [XyzClass.Builder#removeAbc(T)]
                final var $remover = $Builder.method(modifiers & ~ABSTRACT, $Builder, guessRemoverName(field));
                $remover.annotate(Override.class);
                this.hijackGeneratedAnnotation($ImplClass, $remover, ConstructionPlugin.class, BUILDER_REMOVER_COMMENT.text());
                final var $removerParam = $remover.param(FINAL, typeParameterOf($field.type().boxify()), guessItemName(field, $field));
                $remover.body().invoke($super, $remover).arg($removerParam);
                $remover.body()._return($this);
                // TODO: Relay @throws? Currently no exception is thrown.
}
            }
        }
        return $Builder;
    }

    /**
     * The name of the "wither"-methods for the attributes of an attribute wildcard ({@code xs:anyAttribute}).
     */
    private static final String WITH_ATTRIBUTES = "withOtherAttributes";

    /**
     * The name of the builder's helper method that puts the attributes of an attribute wildcard into the built instance.
     */
    private static final String TRANSFER_ATTRIBUTES = "transferOtherAttributes";

    private final JExpression copyOfAttributes(final JExpression $attributes) {
        return _new(this.reference(HashMap.class).narrow(new JClass[0])).arg($attributes);
    }

    /**
     * Generates the members of the embedded builder that keep the attributes of an attribute wildcard ({@code xs:anyAttribute}). XJC generates the according field as a private
     * one, so only the builder of the declaring class is able to put the attributes into the built instance; the builders of the sub-classes utilise its helper method.
     */
    private final void generateBuilderAttributes(final ClassOutline clazz, final JDefinedClass $Builder, final JFieldVar $attributes, final int modifiers,
                                                 final JMethod $builderBlueprintConstructor, final JVar $blueprint) {
        final var $ImplClass = clazz.getImplClass();
        // (A) Field, initialised with a copy of the blueprint's attributes
        final var $field = $Builder.field(PROTECTED | FINAL, $attributes.type(), $attributes.name(), _new(this.reference(HashMap.class).narrow(new JClass[0])));
        $builderBlueprintConstructor.body().add($this.ref($field).invoke("putAll").arg($blueprint.ref($attributes)));
        // (B) "Wither"-method [XyzClass.Builder#withOtherAttributes(Map)]
        final var $wither = $Builder.method(modifiers & ~ABSTRACT, $Builder, WITH_ATTRIBUTES);
        this.hijackGeneratedAnnotation($ImplClass, $wither, ConstructionPlugin.class, BUILDER_WITHER_COMMENT.text());
        final var $param = $wither.param(FINAL, $attributes.type(), $attributes.name());
        javadocSection($wither).append(BUILDER_ATTRIBUTES_JAVADOC.format(javadocNameOf($ImplClass), $attributes.name()));
        javadocSection($wither.javadoc().addParam($param)).append(ATTRIBUTES_PARAM.text());
        javadocSection($wither.javadoc().addReturn()).append(BUILDER_WITHER_RETURN.text());
        $wither.body().add($this.ref($field).invoke("clear"));
        $wither.body()._if($param.ne($null))._then().add($this.ref($field).invoke("putAll").arg($param));
        $wither.body()._return($this);
        // (C) Helper method to put the attributes into the built instance [XyzClass.Builder#transferOtherAttributes(XyzClass)]
        final var $transfer = $Builder.method(PROTECTED | FINAL, $ImplClass, TRANSFER_ATTRIBUTES);
        final var $T = $transfer.generify("T", $ImplClass);
        $transfer.type($T);
        this.hijackGeneratedAnnotation($ImplClass, $transfer, ConstructionPlugin.class, TRANSFER_ATTRIBUTES_COMMENT.text());
        final var $instance = $transfer.param(FINAL, $T, "instance");
        javadocSection($transfer).append(TRANSFER_ATTRIBUTES_JAVADOC.format(javadocNameOf($ImplClass), $attributes.name()));
        javadocSection($transfer.javadoc().addParam("<" + $T.name() + ">")).append(TRANSFER_ATTRIBUTES_TYPE.text());
        javadocSection($transfer.javadoc().addParam($instance)).append(TRANSFER_ATTRIBUTES_PARAM.text());
        javadocSection($transfer.javadoc().addReturn()).append(TRANSFER_ATTRIBUTES_RETURN.text());
        final var $target = $transfer.body().decl(FINAL, $ImplClass, "target", $instance); // a private field is not accessible by the type variable
        $transfer.body().add($target.ref($attributes).invoke("putAll").arg($this.ref($field)));
        $transfer.body()._return($instance);
    }

    /**
     * Generates the instance "wither"-method for the attributes of an attribute wildcard ({@code xs:anyAttribute}), which utilises the embedded builder.
     */
    private final void generateAttributesWither(final ClassOutline clazz, final JDefinedClass $Builder, final JFieldVar $attributes, final int modifiers) {
        final var $ImplClass = clazz.getImplClass();
        final var $wither = $ImplClass.method(modifiers, $ImplClass, WITH_ATTRIBUTES);
        note($ImplClass, WITHERS, WITHER_NOTE, javadocNameOf($Builder));
        final var $param = $wither.param(FINAL, $attributes.type(), $attributes.name());
        declareAtInterface(clazz, $wither, clazz.ref);
        final var inherited = attributeWildcardOf(clazz).isEmpty();
        if (inherited) {
            $wither.annotate(Override.class);
        } else {
            javadocSection($wither).append(WITHER_JAVADOC.format(javadocNameOf($ImplClass), $attributes.name()));
            javadocSection($wither.javadoc().addParam($param)).append(ATTRIBUTES_PARAM.text());
            javadocSection($wither.javadoc().addReturn()).append(WITHER_RETURN.text());
        }
        this.hijackGeneratedAnnotation($ImplClass, $wither, ConstructionPlugin.class, WITHER_COMMENT.text());
        if (!$wither.mods().isAbstract()) {
            $wither.body()._return($this.invoke(toBuilder).invoke(WITH_ATTRIBUTES).arg($param).invoke(build));
            this.declareInvalidInstance(clazz, $wither, inherited);
        }
    }

    /**
     * Generates a binary "wither"-method of the embedded builder for the given {@code byte[]} property, which reads the bytes of the given source into a new array and stores
     * this array (without a further copy, since nobody else knows it). As usual, the assignment does not use the default value, and it rejects {@code null} for a required
     * field.
     */
    private final void generateBinaryBuilderWither(final ClassOutline clazz, final JDefinedClass $Builder, final Entry<FieldOutline, JFieldVar> property, final int modifiers,
                                                   final JClass $SourceType, final Function<JExpression, JExpression> read) {
        final var field = property.getKey();
        final var $field = property.getValue();
        final var stream = $SourceType.equals(this.reference(InputStream.class));
        final var $binaryWither = $Builder.method(modifiers & ~ABSTRACT, $Builder, guessWitherName(field) + FROM);
        sortJavadocThrows($binaryWither); // deterministic order of the several @throws tags (IOException, IllegalArgumentException)
        this.hijackGeneratedAnnotation(clazz.getImplClass(), $binaryWither, ConstructionPlugin.class, BUILDER_BINARY_WITHER_COMMENT.text());
        final var javadoc = stream ? BUILDER_INPUTSTREAM_WITHER_JAVADOC : BUILDER_BYTEBUFFER_WITHER_JAVADOC;
        javadocSection($binaryWither).append(javadoc.format(javadocNameOf(field.parent().getImplClass()), javadocNameOf($field)));
        javadocSection($binaryWither).append(BUILDER_BINARY_WITHER_HINT.text());
        javadocSection($binaryWither.javadoc().addReturn()).append(BUILDER_WITHER_RETURN.text());
        final var $binaryWitherParam = $binaryWither.param(FINAL, $SourceType, $field.name());
        if (stream) {
            final var $IOException = this.reference(IOException.class);
            $binaryWither._throws($IOException);
            javadocSection($binaryWither.javadoc().addThrows($IOException)).append(BUILDER_INPUTSTREAM_WITHER_THROWS.text());
        }
        this.accordingAssignmentAndJavadoc(property, $binaryWither, $binaryWitherParam, WITHOUT_DEFAULT_VALUE, read.apply($binaryWitherParam));
        $binaryWither.body()._return($this);
    }

    /**
     * Generates a binary instance "wither"-method for the given {@code byte[]} property, which utilises the according binary "wither"-method of the embedded builder.
     */
    private final void generateBinaryWither(final ClassOutline clazz, final JDefinedClass $Builder, final Entry<FieldOutline, JFieldVar> property, final int modifiers,
                                            final JClass $SourceType, final boolean inherited) {
        final var field = property.getKey();
        final var $field = property.getValue();
        final var $ImplClass = clazz.getImplClass();
        final var $implClassToBuilder = getMethod($ImplClass, toBuilder).get();
        final var $builderBuild = getMethod($Builder, build).get();
        final var $builderWither = getMethod($Builder, guessWitherName(field) + FROM, $SourceType).get();
        final var $builderWitherParam = $builderWither.params().get(0);
        final var $wither = $ImplClass.method(modifiers, $ImplClass, $builderWither.name());
        sortJavadocThrows($wither); // deterministic order of the several @throws tags (IOException, IllegalArgumentException)
        final var $witherParam = $wither.param(FINAL, $builderWitherParam.type(), $builderWitherParam.name());
        if ($SourceType.equals(this.reference(InputStream.class))) {
            // a checked exception must be declared, even by an abstract method (and by the declaration at a separate interface)
            $wither._throws(IOException.class);
        }
        if (inherited) {
            $wither.annotate(Override.class);
        } else {
            javadocSection($wither).append(WITHER_JAVADOC.format(javadocNameOf(field.parent().getImplClass()), javadocNameOf($field)));
            javadocSection($wither.javadoc().addReturn()).append(WITHER_RETURN.text());
            relayParamDoc($builderWither, $wither, $builderWitherParam);
        }
        this.hijackGeneratedAnnotation($ImplClass, $wither, ConstructionPlugin.class, WITHER_COMMENT.text());
        if (!$wither.mods().isAbstract()) {
            final var others = this.otherAlternativesOf(clazz, field);
            this.documentReplacedAlternatives($wither, others);
            if (!others.isEmpty()) {
                $wither.body()._if($witherParam.eq($null))._then()._return($this.invoke($implClassToBuilder).invoke($builderWither).arg($witherParam).invoke($builderBuild));
            }
            $wither.body()._return(reset($this.invoke($implClassToBuilder), others).invoke($builderWither).arg($witherParam).invoke($builderBuild));
            if (inherited) {
                relayThrows($builderWither, $wither);
            } else {
                relayThrows($builderWither, $wither, COPY_JAVADOC);
            }
            this.declareInvalidInstance(clazz, $wither, inherited);
        }
        // a separate interface (generateValueClass="false") declares the new method, too (returning the interface, and declaring the checked exception)
        declareAtInterface(clazz, $wither, clazz.ref).ifPresent($declaration -> allThrows($wither).forEach($declaration::_throws));
    }

    /**
     * Returns the fields a instance "wither"-method must reset in order to replace the chosen alternative of an {@code xs:choice}: Such a method immediately builds a new instance,
     * and so there is no other way to change the alternative if the choice is checked. (In comparison, the embedded builder does not replace anything, since several
     * alternatives within one call chain most likely are a mistake.)
     *
     * @return all other alternatives; an empty list if the given field is no alternative or if the choices are not checked
     */
    private final List<Entry<FieldOutline, JFieldVar>> otherAlternativesOf(final ClassOutline clazz, final FieldOutline field) {
        return this.optionGenerateChoiceChecks.isActivated() ? choiceOf(clazz, field).map(c -> c.othersThan(field)).orElse(List.of()) : List.of();
    }

    private static final JExpression reset(final JExpression $builder, final List<Entry<FieldOutline, JFieldVar>> alternatives) {
        var $reset = $builder;
        for (final var alternative : alternatives) {
            $reset = $reset.invoke(guessWitherName(alternative.getKey())).arg($null);
        }
        return $reset;
    }

    private final void documentReplacedAlternatives(final JMethod $wither, final List<Entry<FieldOutline, JFieldVar>> alternatives) {
        if (!alternatives.isEmpty()) {
            javadocSection($wither).append(WITHER_CHOICE_HINT.format(alternatives.stream().map(a -> a.getValue().name()).collect(joining(", ", "[", "]"))));
        }
    }

    /**
     * Declares the exception that each factory method may throw unless the method already declares it: {@code build()} rejects an invalid result, regardless of whether the invalid
     * value has been given or has been adopted from {@code this} instance (e.g., if it has been unmarshalled from an invalid document).
     */
    private final void declareInvalidInstance(final ClassOutline clazz, final JMethod $wither, final boolean inherited) {
        final var $IllegalArgumentException = this.reference(IllegalArgumentException.class);
        final var $toBuilder = getMethod(clazz, toBuilder).orElseThrow();
        final var $build = getMethod($toBuilder.type() instanceof JDefinedClass ? (JDefinedClass) $toBuilder.type() : clazz.getImplClass(), build);
        if (!doesThrow($wither, $IllegalArgumentException) && $build.filter($b -> doesThrow($b, $IllegalArgumentException)).isPresent()) {
            $wither._throws($IllegalArgumentException);
            if (!inherited) {
                javadocSection($wither.javadoc().addThrows($IllegalArgumentException)).append(WITHER_ILLEGAL_INSTANCE.text());
            }
        }
    }

    private final void generateWithers(final ClassOutline clazz, final JDefinedClass $Builder) {
        final var $ImplClass = clazz.getImplClass();
        final var modifiers = $ImplClass.mods().getValue() & ~STATIC; // exclude "static" modifier (happens for nested types)
        final var $implClassToBuilder = getMethod($ImplClass, toBuilder).get();
        final var inheritedProperties = superAndGeneratedPropertiesOf(clazz.getSuperClass());
        superOrDeclaredAttributeWildcardOf(clazz).filter($a -> this.optionGenerateInstanceWither.isActivated()).ifPresent($attributes -> this.generateAttributesWither(clazz, $Builder, $attributes, modifiers));
        for (final var property : superAndGeneratedPropertiesOf(clazz).entrySet()) {
            final var field = property.getKey();
            final var $field = property.getValue();
            final var $builderBuild = getMethod($Builder, build).get();
            if (this.optionGenerateInstanceWither.isActivated()) {
                // A.0/2: Preliminary
                final var $builderWither = getMethod($Builder, guessWitherName(field), this.parameterTypeOf(field, $field)).get();
                final var $builderWitherParam = $builderWither.params().get(0);
                note($ImplClass, WITHERS, WITHER_NOTE, javadocNameOf($Builder));
                // A.1/2: Create instance "wither"-method
                final var $wither = $ImplClass.method(modifiers, $ImplClass, guessWitherName(field));
                final var $witherParam = $wither.param(FINAL, $builderWitherParam.type(), $builderWitherParam.name());
                // a separate interface (generateValueClass="false") declares the new method, too (returning the interface)
                declareAtInterface(clazz, $wither, clazz.ref);
                if (inheritedProperties.containsKey(field)) {
                    $wither.annotate(Override.class);
                } else {
                    javadocSection($wither).append(WITHER_JAVADOC.format(javadocNameOf(field.parent().getImplClass()), javadocNameOf($field)));
                    // javadocSection($wither.javadoc().addParam($parameter)).append(WITHER_ARGUMENT.format(javadocNameOf(field.parent().getImplClass()), javadocNameOf($field)));
                    javadocSection($wither.javadoc().addReturn()).append(WITHER_RETURN.text());
                    relayParamDoc($builderWither, $wither, $builderWitherParam);
                }
                this.hijackGeneratedAnnotation($ImplClass, $wither, ConstructionPlugin.class, WITHER_COMMENT.text());
                // A.2/2: Implement instance "wither"-method
                if (!$wither.mods().isAbstract()) {
                    final var others = this.otherAlternativesOf(clazz, field);
                    this.documentReplacedAlternatives($wither, others);
                    if (!others.isEmpty()) {
                        // no other alternative is replaced if the given value does not choose this one
                        $wither.body()._if(Choice.isNotChosen(field, $witherParam))._then()
                                      ._return($this.invoke($implClassToBuilder).invoke($builderWither).arg($witherParam).invoke($builderBuild));
                    }
                    $wither.body()._return(reset($this.invoke($implClassToBuilder), others).invoke($builderWither).arg($witherParam).invoke($builderBuild));
                    if (inheritedProperties.containsKey(field)) {
                        relayThrows($builderWither, $wither);
                    } else {
                        relayThrows($builderWither, $wither, COPY_JAVADOC);
                    }
                    this.declareInvalidInstance(clazz, $wither, inheritedProperties.containsKey(field));
                }
            }
            if (this.optionGenerateBinaryInstanceWither.isActivated() && this.isBinaryType($field.type())) {
                note($ImplClass, WITHERS, BINARY_WITHER_NOTE);
                // D.0/2: Generate binary instance "wither"-methods [XyzClass#withAbcFrom(ByteBuffer), XyzClass#withAbcFrom(InputStream)]
                for (final var $SourceType : List.of(this.reference(ByteBuffer.class), this.reference(InputStream.class))) {
                    this.generateBinaryWither(clazz, $Builder, property, modifiers, $SourceType, inheritedProperties.containsKey(field));
                }
            }
            if (this.optionGenerateAdditionalInstanceWither.isActivated() && field.getPropertyInfo().isCollection() && !isIndexed(field)) {
                note($ImplClass, WITHERS, ADDITIONAL_WITHER_NOTE);
{
                // B.0/2: Preliminary
                final var $builderAdder = getMethod($Builder, guessAdderName(field), typeParameterOf($field.type().boxify())).get();
                final var $builderAdderParam = $builderAdder.params().get(0);
                // B.1/2: Create "adder" factory method
                final var $adder = $ImplClass.method(modifiers, $ImplClass, guessWithAdditionalName(field));
                final var $adderParam = $adder.param(FINAL, $builderAdderParam.type(), $builderAdderParam.name());
                // a separate interface (generateValueClass="false") declares the new method, too (returning the interface)
                declareAtInterface(clazz, $adder, clazz.ref);
                if (inheritedProperties.containsKey(field)) {
                    $adder.annotate(Override.class);
                } else {
                    javadocSection($adder).append(ADDER_JAVADOC.format(javadocNameOf(field.parent().getImplClass()), javadocNameOf($field)));
                    javadocSection($adder.javadoc().addParam($adderParam)).append(ADDER_ARGUMENT.format(javadocNameOf(field.parent().getImplClass()), javadocNameOf($field)));
                    javadocSection($adder.javadoc().addReturn()).append(ADDER_RETURN.text());
                }
                this.hijackGeneratedAnnotation($ImplClass, $adder, ConstructionPlugin.class, ADDER_COMMENT.text());
                // B.2/2: Implement "adder" factory method
                if (!$adder.mods().isAbstract()) {
                    final var others = this.otherAlternativesOf(clazz, field);
                    this.documentReplacedAlternatives($adder, others);
                    $adder.body()._return(reset($this.invoke($implClassToBuilder), others).invoke($builderAdder).arg($adderParam).invoke($builderBuild));
                    this.declareInvalidInstance(clazz, $adder, inheritedProperties.containsKey(field));
                }
}
{
                // C.0/2: Preliminary
                final var $builderRemover = getMethod($Builder, guessRemoverName(field), typeParameterOf($field.type().boxify())).get();
                final var $builderRemoverParam = $builderRemover.params().get(0);
                // C.1/2: Create "remover" factory method
                final var $remover = $ImplClass.method(modifiers, $ImplClass, guessWithoutSpecificName(field));
                final var $removerParam = $remover.param(FINAL, $builderRemoverParam.type(), $builderRemoverParam.name());
                // a separate interface (generateValueClass="false") declares the new method, too (returning the interface)
                declareAtInterface(clazz, $remover, clazz.ref);
                if (inheritedProperties.containsKey(field)) {
                    $remover.annotate(Override.class);
                } else {
                    javadocSection($remover).append(REMOVER_JAVADOC.format(javadocNameOf(field.parent().getImplClass()), javadocNameOf($field)));
                    javadocSection($remover.javadoc().addParam($removerParam)).append(REMOVER_ARGUMENT.format(javadocNameOf(field.parent().getImplClass()), javadocNameOf($field)));
                    javadocSection($remover.javadoc().addReturn()).append(REMOVER_RETURN.text());
                }
                this.hijackGeneratedAnnotation($ImplClass, $remover, ConstructionPlugin.class, REMOVER_COMMENT.text());
                // C.2/2: Implement "remover" factory method
                if (!$remover.mods().isAbstract()) {
                    $remover.body()._return($this.invoke($implClassToBuilder).invoke($builderRemover).arg($removerParam).invoke($builderBuild));
                    this.declareInvalidInstance(clazz, $remover, inheritedProperties.containsKey(field));
                }
}
            }
        }
    }

    private final void hideDefaultFactory(final ClassOutline clazz) {
        final var $ObjectFactory = clazz._package().objectFactory();
        final var $factoryLookup = getMethod($ObjectFactory, guessFactoryName(clazz));
        // the factory method of a user-specified implementation class (JAXB class customisation implClass) is the only one creating an instance of that class
        if (clazz.implRef != clazz.implClass && $factoryLookup.isPresent()) {
            LOG.info(SKIP_FACTORY, $ObjectFactory.fullName(), $factoryLookup.get().name(), clazz.implRef.fullName());
            return;
        }
        this.removeInterfaceFactory(clazz);
        $factoryLookup.ifPresent($factory -> {
            LOG.info(MODIFY_FACTORY, "accessibility", $ObjectFactory.fullName(), $factory.name(), "private");
            $factory.mods().setPrivate();
            $factory.annotate(SuppressWarnings.class).param("value", "unused");
            note($ObjectFactory, FACTORY_METHODS, PRIVATE_FACTORY_NOTE);
        });
    }

    private final void removeDefaultFactory(final ClassOutline clazz) {
        final var $ObjectFactory = clazz._package().objectFactory();
        final var $factoryLookup = getMethod($ObjectFactory, guessFactoryName(clazz));
        // the factory method of a user-specified implementation class (JAXB class customisation implClass) is the only one creating an instance of that class
        if (clazz.implRef != clazz.implClass && $factoryLookup.isPresent()) {
            LOG.info(SKIP_FACTORY, $ObjectFactory.fullName(), $factoryLookup.get().name(), clazz.implRef.fullName());
            return;
        }
        this.removeInterfaceFactory(clazz);
        $factoryLookup.ifPresent($factory -> {
            LOG.info(REMOVE_FACTORY, $ObjectFactory.fullName(), $factory.name());
            $ObjectFactory.methods().remove($factory);
            assertRemoved(getMethod($ObjectFactory, guessFactoryName(clazz)));
            note($ObjectFactory, FACTORY_METHODS, REMOVED_FACTORY_NOTE);
        });
    }

    /**
     * Removes the factory method of the object factory next to the interfaces (global binding customisation {@code generateValueClass="false"}), if any. JAXB only uses the object
     * factory next to the implementation classes, so there is no need to keep a {@code private} method here. In addition, no method remains that depends on a public constructor of
     * the implementation class or on a public factory method next to it.
     */
    private final void removeInterfaceFactory(final ClassOutline clazz) {
        interfaceFactoryMethodOf(clazz).ifPresent($factory -> {
            final var $ObjectFactory = interfaceFactoryOf(clazz);
            LOG.info(REMOVE_FACTORY, $ObjectFactory.fullName(), $factory.name());
            $ObjectFactory.methods().remove($factory);
            assertRemoved(interfaceFactoryMethodOf(clazz));
            note($ObjectFactory, FACTORY_METHODS, REMOVED_FACTORY_NOTE);
        });
    }

    private static final JDefinedClass interfaceFactoryOf(final ClassOutline clazz) {
        return clazz._package()._package()._getClass(clazz._package().objectFactory().name());
    }

}
