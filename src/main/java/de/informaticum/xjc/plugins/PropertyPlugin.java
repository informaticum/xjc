package de.informaticum.xjc.plugins;

import static com.sun.codemodel.JExpr._new;
import static com.sun.codemodel.JExpr.cast;
import static com.sun.codemodel.JExpr.invoke;
import static com.sun.codemodel.JExpr.lit;
import static com.sun.codemodel.JMod.FINAL;
import static com.sun.codemodel.JMod.PUBLIC;
import static com.sun.codemodel.JOp.cond;
import static de.informaticum.xjc.plugins.BoilerplatePlugin.BECAUSE_METHOD_ALREADY_EXISTS;
import static de.informaticum.xjc.plugins.ClassNotes.note;
import static de.informaticum.xjc.plugins.ClassNotes.noteGenerated;
import static de.informaticum.xjc.plugins.i18n.ClassNotesMessages.CHOICES;
import static de.informaticum.xjc.plugins.i18n.ClassNotesMessages.FIELDS;
import static de.informaticum.xjc.plugins.i18n.ClassNotesMessages.GETTERS;
import static de.informaticum.xjc.plugins.i18n.ClassNotesMessages.SETTERS;
import static de.informaticum.xjc.plugins.i18n.ClassNotesMessages.VIEWS;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.ADOPTED_SETTER_HINT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.ADOPTED_SETTER_NOTE;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.BINARY_ASSIGNMENTS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.BINARY_ASSIGNMENT_COMMENT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.BINARY_ASSIGNMENT_HINT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.BINARY_ASSIGNMENT_NOTE;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.BINARY_VIEWS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.BINARY_VIEW_HINT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.BINARY_VIEW_NOTE;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.BYTEBUFFER_ASSIGNMENT_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.BYTEBUFFER_ASSIGNMENT_PARAM;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.BINARY_VIEW_COMMENT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.BYTEBUFFER_VIEW_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.BYTEBUFFER_VIEW_RETURN;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.CHOICE_ENUM_HINT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.CHOICE_ENUM_NOTE;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.COLLECTION_SETTERS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.COLLECTION_SETTER_COMMENT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.COLLECTION_SETTER_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.COLLECTION_SETTER_NOTE;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.FINAL_FIELDS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.FINAL_FIELD_COMMENT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.FINAL_FIELD_NOTE;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.FINAL_GETTERS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.FINAL_GETTER_COMMENT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.FINAL_GETTER_NOTE;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.FINAL_SETTERS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.FINAL_SETTER_COMMENT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.FINAL_SETTER_NOTE;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.GETTER_COMMENT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.INPUTSTREAM_ASSIGNMENT_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.INPUTSTREAM_ASSIGNMENT_PARAM;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.INPUTSTREAM_ASSIGNMENT_THROWS;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.INPUTSTREAM_VIEW_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.INPUTSTREAM_VIEW_RETURN;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.KEPT_GETTERS_ADOPTED;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.KEPT_SETTERS_AS_GENERATED;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.OPTIONAL_GETTERS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.OPTIONAL_GETTER_NOTE;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.OPTIONAL_ORDEFAULT_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.OPTIONS_SKIP_EXTENDED_CLASS;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.OPTION_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.ORBUILTIN_COMMENT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.ORBUILTIN_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.ORBUILTIN_NOTE;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.ORBUILTIN_RETURN;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.ORDEFAULT_COMMENT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.ORDEFAULT_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.ORDEFAULT_NOTE;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.ORDEFAULT_PARAM;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.ORDEFAULT_RETURN;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.PRIVATE_FIELDS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.PRIVATE_FIELD_COMMENT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.PRIVATE_FIELD_NOTE;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.READONLY_BINARY_VIEW_HINT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.READONLY_BYTEBUFFER_VIEW_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.READONLY_BYTEBUFFER_VIEW_RETURN;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.REFACTORED_GETTER_NOTE;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.REMOVED_SETTERS_COMMENT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.REMOVED_SETTERS_NOTE;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.REMOVE_SETTERS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.SCHEMA_DOCUMENTATION_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.VIEW_OF_DEFAULT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.VIEW_OF_NULL;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.VIEW_OF_OPTIONAL;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.ADOPT_GETTERS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.ADOPT_SETTERS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.ADOPTED_SETTER_COMMENT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.CHOICE_CONSTANT_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.CHOICE_ENUMS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.CHOICE_ENUM_COMMENT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.CHOICE_ENUM_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.WHICH_COMMENT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.WHICH_HINT;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.WHICH_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.WHICH_OPTIONAL_RETURN;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.WHICH_RETURN;
import static de.informaticum.xjc.plugins.i18n.PropertyPluginMessages.WHICH_THROWS;
import static de.informaticum.xjc.util.Assertions.assertAbsent;
import static de.informaticum.xjc.util.Assertions.assertCollectionMethod;
import static de.informaticum.xjc.util.Assertions.assertCollectionType;
import static de.informaticum.xjc.util.Assertions.assertDeactivated;
import static de.informaticum.xjc.util.Assertions.assertDefault;
import static de.informaticum.xjc.util.Assertions.assertFalse;
import static de.informaticum.xjc.util.Assertions.assertNoCollectionMethod;
import static de.informaticum.xjc.util.Assertions.assertNoOptionalMethod;
import static de.informaticum.xjc.util.Assertions.assertNoPrimitive;
import static de.informaticum.xjc.util.Assertions.assertNoReference;
import static de.informaticum.xjc.util.Assertions.assertPrimitive;
import static de.informaticum.xjc.util.Assertions.assertReference;
import static de.informaticum.xjc.util.ChoiceAnalysis.CHOICE;
import static de.informaticum.xjc.util.ChoiceAnalysis.choicesOf;
import static de.informaticum.xjc.util.ChoiceAnalysis.obstaclesOf;
import static de.informaticum.xjc.util.CodeModelAnalysis.$null;
import static de.informaticum.xjc.util.CodeModelAnalysis.$this;
import static de.informaticum.xjc.util.CodeModelAnalysis.deoptionalisedTypeFor;
import static de.informaticum.xjc.util.CodeModelAnalysis.isCollectionMethod;
import static de.informaticum.xjc.util.CodeModelAnalysis.isCollectionType;
import static de.informaticum.xjc.util.CodeModelAnalysis.isOptionalMethod;
import static de.informaticum.xjc.util.CodeModelAnalysis.javadocNameOf;
import static de.informaticum.xjc.util.CodeModelAnalysis.optionalTypeFor;
import static de.informaticum.xjc.util.CodeModelAnalysis.render;
import static de.informaticum.xjc.util.CodeModelAnalysis.sameRendering;
import static de.informaticum.xjc.util.CodeModelAnalysis.unmodifiableViewFactoryFor;
import static de.informaticum.xjc.util.CodeRetrofit.eraseBody;
import static de.informaticum.xjc.util.CodeRetrofit.javadocSection;
import static de.informaticum.xjc.util.OutlineAnalysis.accessorTypesOf;
import static de.informaticum.xjc.util.OutlineAnalysis.declareAtInterface;
import static de.informaticum.xjc.util.OutlineAnalysis.declaredDocumentationOf;
import static de.informaticum.xjc.util.OutlineAnalysis.elementDocumentationsOf;
import static de.informaticum.xjc.util.OutlineAnalysis.eagerCollectionClassOf;
import static de.informaticum.xjc.util.OutlineAnalysis.filter;
import static de.informaticum.xjc.util.OutlineAnalysis.fullNameOf;
import static de.informaticum.xjc.util.OutlineAnalysis.generatedGettersOf;
import static de.informaticum.xjc.util.OutlineAnalysis.generatedIsSettersOf;
import static de.informaticum.xjc.util.OutlineAnalysis.generatedPropertiesOf;
import static de.informaticum.xjc.util.OutlineAnalysis.generatedSettersOf;
import static de.informaticum.xjc.util.OutlineAnalysis.generatedUnsettersOf;
import static de.informaticum.xjc.util.OutlineAnalysis.getMethod;
import static de.informaticum.xjc.util.OutlineAnalysis.guessSetterName;
import static de.informaticum.xjc.util.OutlineAnalysis.hasSeparateInterface;
import static de.informaticum.xjc.util.OutlineAnalysis.isIndexed;
import static de.informaticum.xjc.util.OutlineAnalysis.isOptional;
import static de.informaticum.xjc.util.OutlineAnalysis.removeAtInterface;
import static de.informaticum.xjc.util.OutlineAnalysis.javadocNameOf;
import static de.informaticum.xjc.util.OutlineAnalysis.userClassesExtending;
import static java.util.Arrays.asList;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Stream.concat;
import static org.slf4j.LoggerFactory.getLogger;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Function;
import java.util.stream.Stream;
import com.sun.codemodel.JClass;
import com.sun.codemodel.JClassAlreadyExistsException;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JEnumConstant;
import com.sun.codemodel.JExpression;
import com.sun.codemodel.JMethod;
import com.sun.tools.xjc.AbortException;
import com.sun.tools.xjc.BadCommandLineException;
import com.sun.tools.xjc.Options;
import com.sun.tools.xjc.model.CPropertyInfo;
import com.sun.tools.xjc.model.Model;
import com.sun.tools.xjc.outline.ClassOutline;
import com.sun.tools.xjc.outline.FieldOutline;
import de.informaticum.xjc.api.CommandLineArgument;
import de.informaticum.xjc.api.XjcOption;
import de.informaticum.xjc.util.Choice;
import de.informaticum.xjc.util.OutlineAnalysis;
import org.slf4j.Logger;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

/**
 * Specific {@linkplain com.sun.tools.xjc.Plugin XJC plug-in} to add, refactor, and remove the code of the fields and their according getter and setter methods.
 */
public final class PropertyPlugin
extends AssignmentPlugin {

    private static final Logger LOG = getLogger(PropertyPlugin.class);
    private static final String MODIFY_PROPERTY = "Modify {} of property [{}#{}] to [{}].";
    private static final String REFACTOR_JUST_STRAIGHT                 = "Refactor [{}#{}()]: return value straightly";
    private static final String REFACTOR_AS_DEFAULTED                  = "Refactor [{}#{}()]: return default value if 'null'";
    private static final String REFACTOR_AS_OPTIONAL                   = "Refactor [{}#{}()]: return OptionalDouble, OptionalInt, OptionalLong, or Optional<X> for optional field";
    private static final String REFACTOR_AS_UNMODIFIABLE               = "Refactor [{}#{}()]: return unmodifiable view"; // currently only for collections
    private static final String REFACTOR_AS_UNMODIFIABLE_AND_DEFAULTED = "Refactor [{}#{}()]: return unmodifiable view or default value if 'null'"; // currently only for collections
    private static final String REFACTOR_AS_UNMODIFIABLE_AND_OPTIONAL  = "Refactor [{}#{}()]: return Optional<X> of unmodifiable view for optional field"; // currently only for collections
    private static final String MODIFY_METHOD = "Modify {} of method [{}#{}] to [{}].";
    private static final String GENERATE_ORDEFAULT = "Generate getter method [{}#{}({})] for property [{}].";
    private static final String SKIP_ORDEFAULT = "Skip creation of getter method [{}#{}({})] for property [{}] because {}.";
    private static final String BECAUSE_NO_DEFAULT_EXISTS = "there is no according default value";
    private static final String GENERATE_VIEW = "Generate view method [{}#{}()] for property [{}].";
    private static final String SKIP_VIEW = "Skip creation of view method [{}#{}()] for property [{}] because {}.";

    private static final String GENERATE_ASSIGNMENT = "Generate assignment method [{}#{}({})] for property [{}].";
    private static final String SKIP_ASSIGNMENT = "Skip creation of assignment method [{}#{}({})] for property [{}] because {}.";

    private static final String GENERATE_CHOICE = "Generate enum [{}#{}] and method [{}#{}()] for the choice {}.";
    private static final String SKIP_CHOICE = "Skip creation of an enum for a choice of class [{}] because {}.";

    private static final String GENERATE_SETTER = "Generate setter method [{}#{}({})] for property [{}].";
    private static final String SKIP_SETTER = "Skip creation of setter method [{}#{}({})] for property [{}] because {}.";
    private static final String REMOVE_EAGER_INSTANTIATION = "Remove the eager instantiation of final field [{}#{}], because the constructors assign it.";
    private static final String SKIP_FOR_USER_CLASS = "Skip the options {} for class [{}], because the user-specified implementation class(es) {} extend(s) it.";
    private static final String ADOPT_DOCUMENTATION = "Adopt the schema documentation of the declaration of property [{}].";
    private static final String REMOVE_SETTER = "Remove setter method [{}#{}(...)].";
    private static final String REFACTOR_SETTER = "Refactor [{}#{}({})]: store a defensive copy of the given value.";
    private static final String SKIP_OPTIONAL_GETTER = "Skip refactoring of getter method [{}#{}] because it already returns [{}].";
    private static final String SKIP_INDEXED_PROPERTY = "Skip {} for indexed property [{}#{}] because XJC's indexed accessor methods already copy the array.";
    private static final String SKIP_ADOPTED_SETTER = "Skip refactoring of setter method [{}#{}({})] for property [{}] because there is no such setter method.";

    private static final String OPTION_NAME = "informaticum-xjc-properties";
    private final CommandLineArgument optionFinalGetters      = new CommandLineArgument("properties-final-getters",      FINAL_GETTERS_DESCRIPTION.text());
    private final CommandLineArgument optionBinaryViews       = new CommandLineArgument("properties-binary-views",       BINARY_VIEWS_DESCRIPTION.format(this.optionDefensiveCopies));
    private final CommandLineArgument optionSchemaDocumentation = new CommandLineArgument("properties-schema-documentation", SCHEMA_DOCUMENTATION_DESCRIPTION.text());
    private final CommandLineArgument optionChoiceEnums       = new CommandLineArgument("properties-choice-enums",       CHOICE_ENUMS_DESCRIPTION.text());
    private final CommandLineArgument optionFinalSetters      = new CommandLineArgument("properties-final-setters",      FINAL_SETTERS_DESCRIPTION.text());
    private final CommandLineArgument optionAdoptGetters      = new CommandLineArgument("properties-adopt-getters",      ADOPT_GETTERS_DESCRIPTION.text());
    private final CommandLineArgument optionOptionalGetters   = new CommandLineArgument("properties-optional-getters",   OPTIONAL_GETTERS_DESCRIPTION.format(this.optionAdoptGetters));
    private final CommandLineArgument optionOptionalOrDefault = new CommandLineArgument("properties-optional-ordefault", OPTIONAL_ORDEFAULT_DESCRIPTION.format(this.optionOptionalGetters));
    private final CommandLineArgument optionCollectionSetters = new CommandLineArgument("properties-collection-setters", COLLECTION_SETTERS_DESCRIPTION.format(this.optionAdoptGetters, this.optionDefensiveCopies));
    private final CommandLineArgument optionAdoptSetters      = new CommandLineArgument("properties-adopt-setters",      ADOPT_SETTERS_DESCRIPTION.format(this.optionDefensiveCopies));
    private final CommandLineArgument optionBinaryAssignments = new CommandLineArgument("properties-binary-assignments", BINARY_ASSIGNMENTS_DESCRIPTION.text());
    private final CommandLineArgument optionRemoveSetters     = new CommandLineArgument("properties-remove-setters",     REMOVE_SETTERS_DESCRIPTION.format(this.optionFinalSetters, this.optionCollectionSetters, this.optionAdoptSetters,
                                                                                                                                                this.optionBinaryAssignments));
    private final CommandLineArgument optionPrivateFields = new CommandLineArgument("properties-private-fields", PRIVATE_FIELDS_DESCRIPTION.text());
    private final CommandLineArgument optionFinalFields   = new CommandLineArgument("properties-final-fields",   FINAL_FIELDS_DESCRIPTION.format(this.optionAdoptGetters));
    // TODO: What about unsetter?

    /**
     * Creates a new instance of this XJC plug-in.
     */
    public PropertyPlugin() {
    }

    @Override
    public final Entry<String, String> getOptionEntry() {
        return new SimpleImmutableEntry<>(OPTION_NAME, OPTION_DESCRIPTION.text());
    }

    /**
     * @implNote Runs after the construction plug-in, since this plug-in creates defensive copies of values of generated classes only if these classes already implement
     *           {@link Cloneable}, which the construction plug-in adds (if {@code -construction-clone} is activated).
     */
    @Override
    protected final OptionalInt getExecutionPosition() {
        return OptionalInt.of(500);
    }

    @Override
    public final List<XjcOption> getPluginArguments() {
        final var args = asList(this.optionPrivateFields, this.optionFinalFields,                                          // field options
                                this.optionAdoptGetters, this.optionOptionalGetters, this.optionOptionalOrDefault, this.optionFinalGetters, // getter options
                                this.optionSchemaDocumentation,                                               // documentation options
                                this.optionBinaryViews,                                                       // view options
                                this.optionChoiceEnums,                                                       // choice options
                                this.optionCollectionSetters, this.optionAdoptSetters, this.optionFinalSetters, this.optionRemoveSetters,   // setter options
                                this.optionBinaryAssignments);                                                // assignment options
        return concat(super.getPluginArguments().stream(), args.stream()).collect(toList());
    }

    @Override
    public final void onActivated(final Options options)
    throws BadCommandLineException {
        // TODO: Create and set custom field renderer factory with immediate result similar to the following generator code
        //       > final var originFieldRendererFactory = options.getFieldRendererFactory();
        //       > options.setFieldRendererFactory(originFieldRendererFactory, this);
        // TODO: Create and set custom name converter?
        //       > final var originNameConverter = options.getNameConverter();
        //       > options.setNameConverter(originNameConverter, this);
        super.onActivated(options);
    }

    /**
     * @implNote The documentation is added to the model, i.e., before XJC generates any code. Thus, both XJC's own getters and the refactored ones adopt it.
     */
    @Override
    public final void postProcessModel(final Model model, final ErrorHandler errorHandler) {
        super.postProcessModel(model, errorHandler);
        this.optionSchemaDocumentation.doOnActivation(() -> model.beans().values().stream().flatMap(b -> b.getProperties().stream()).forEach(PropertyPlugin::adoptDocumentation));
    }

    private static final void adoptDocumentation(final CPropertyInfo property) {
        final var given = Optional.ofNullable(property.javadoc).filter(d -> !d.isBlank()); // the documentation given at the reference
        final var elements = elementDocumentationsOf(property);
        if (given.isEmpty() || elements.isPresent()) {
            final var documentation = Stream.of(given.or(() -> declaredDocumentationOf(property)), elements).flatMap(Optional::stream).map(String::strip).collect(joining("\n\n"));
            if (!documentation.isEmpty()) {
                LOG.debug(ADOPT_DOCUMENTATION, property.getName(true));
                property.javadoc = documentation + "\n\n"; // XJC directly appends its own description of a collection's live list
            }
        }
    }

    @Override
    public final boolean prepareRun() {
        final var result = super.prepareRun();
        // For all collection fields, the out-of-the-box-getters create modifiable empty collection instances if there
        // is no value assigned. That becomes impossible if fields are final and, thus, {@link #optionAdoptGetters} must
        // be enabled too. Similarly, the out-of-the-box-getters' implementation is inconsistent with the idea of optional
        // getters and, thus, {@link #optionAdoptGetters} must be enabled too.
        this.optionFinalFields.activates(this.optionAdoptGetters);
        this.optionOptionalGetters.activates(this.optionAdoptGetters);
        // Skip {@link #optionFinalSetters}, {@link #optionCollectionSetters}, {@link #optionAdoptSetters}, and {@link #optionBinaryAssignments} if setter methods shall be
        // removed (the binary assignments accompany the setters).
        this.optionRemoveSetters.deactivates(this.optionFinalSetters, this.optionCollectionSetters, this.optionAdoptSetters, this.optionBinaryAssignments);
        return result;
    }

    @Override
    protected final boolean runClass(final ClassOutline clazz) {
        // A user-specified implementation class (JAXB class customisation implClass) is an explicit specification of the user (D-54): The options that would hinder it to extend
        // the given class (i.e., final or private members, removed setters) skip a class it extends (directly or as a generated super-class), and a warning names them.
        final var extensible = this.keepExtensible(clazz);
        if (!extensible) {
            this.optionPrivateFields.doOnActivation(this::setFieldsPrivate, clazz);
            this.optionFinalFields.doOnActivation(this::setFieldsFinal, clazz);
        }
        this.optionAdoptGetters.doOnActivation(this::refactorGetter, clazz);
        if (!extensible) {
            this.optionFinalGetters.doOnActivation(this::setGettersFinal, clazz); // finalise after refactoring, but before optional getters (modifiers will be copied)
        }
        this.optionOptionalOrDefault.doOnActivation(this::generateOrDefaultGetters, clazz);
        this.optionBinaryViews.doOnActivation(this::generateBinaryViews, clazz); // after the getters are refactored and finalised (modifiers will be copied)
        this.optionChoiceEnums.doOnActivation(this::generateChoiceEnums, clazz);
        if (!extensible) {
            this.optionRemoveSetters.doOnActivation(this::removeSetter, clazz);
        }
        this.optionCollectionSetters.doOnActivation(this::generateCollectionSetters, clazz);
        this.optionAdoptSetters.doOnActivation(this::refactorSetters, clazz);
        if (!extensible) {
            this.optionFinalSetters.doOnActivation(this::setSettersFinal, clazz); // finalise after collection-setter creation and setter refactoring
        }
        this.optionBinaryAssignments.doOnActivation(this::generateBinaryAssignments, clazz); // after the setters are finalised (modifiers will be copied)
        return true;
    }

    /**
     * Checks whether a user-specified implementation class extends the given class (see {@link de.informaticum.xjc.util.OutlineAnalysis#userClassesExtending(ClassOutline)}),
     * and if so, warns about the activated options that skip the given class to keep it extensible.
     *
     * @param clazz
     *            the class to check
     * @return {@code true} if the given class must be kept extensible; {@code false} otherwise
     */
    private final boolean keepExtensible(final ClassOutline clazz) {
        final var userClasses = userClassesExtending(clazz);
        if (userClasses.isEmpty()) {
            return false;
        }
        final var skipped = Stream.of(this.optionPrivateFields, this.optionFinalFields, this.optionFinalGetters, this.optionRemoveSetters, this.optionFinalSetters).filter(CommandLineArgument::isActivated)
                                  .map(o -> "-" + o.getArgument()).collect(toList());
        if (!skipped.isEmpty()) {
            final var userClassNames = userClasses.stream().map(JClass::fullName).collect(toList());
            LOG.warn(SKIP_FOR_USER_CLASS, skipped, fullNameOf(clazz), userClassNames);
            // the automatic (de)activations of prepareRun() apply to all classes, also to a skipped one
            var message = OPTIONS_SKIP_EXTENDED_CLASS.format(skipped, fullNameOf(clazz), userClassNames);
            if (this.optionRemoveSetters.isActivated()) {
                message += " " + KEPT_SETTERS_AS_GENERATED.format("-" + this.optionRemoveSetters.getArgument(), "-" + this.optionAdoptSetters.getArgument(), "-" + this.optionCollectionSetters.getArgument(),
                                                                  "-" + this.optionFinalSetters.getArgument(), "-" + this.optionBinaryAssignments.getArgument());
            }
            if (this.optionFinalFields.isActivated()) {
                message += " " + KEPT_GETTERS_ADOPTED.format("-" + this.optionFinalFields.getArgument(), "-" + this.optionAdoptGetters.getArgument());
            }
            try {
                this.errorHandler().warning(new SAXParseException(message, null));
            } catch (final SAXException abort) {
                throw new AbortException();
            }
        }
        return true;
    }

    private final void setFieldsPrivate(final ClassOutline clazz) {
        final var $ImplClass = clazz.getImplClass();
        for (final var $field : generatedPropertiesOf(clazz).values()) {
            LOG.info(MODIFY_PROPERTY, "accessibility", fullNameOf(clazz), $field.name(), "private");
            this.appendGeneratedAnnotation($ImplClass, $field, PRIVATE_FIELD_COMMENT.format(PropertyPlugin.class.getName()));
            note($ImplClass, FIELDS, PRIVATE_FIELD_NOTE);
            $field.mods().setPrivate();
        }
    }

    private final void setFieldsFinal(final ClassOutline clazz) {
        final var $ImplClass = clazz.getImplClass();
        for (final var property : generatedPropertiesOf(clazz).entrySet()) {
            final var field = property.getKey();
            final var $field = property.getValue();
            LOG.info(MODIFY_PROPERTY, "mutability", fullNameOf(clazz), $field.name(), "final");
            this.appendGeneratedAnnotation($ImplClass, $field, FINAL_FIELD_COMMENT.format(PropertyPlugin.class.getName()));
            note($ImplClass, FIELDS, FINAL_FIELD_NOTE);
            $field.mods().setFinal(true);
            // A final field must be assigned exactly once. Each constructor generated by the construction plug-in assigns each field, and so the eager instantiation of XJC
            // at the field's declaration (e.g., "= new Vector<String>()") must be removed. (Without any constructor, it remains the only assignment.)
            if (eagerCollectionClassOf(field).isPresent() && $ImplClass.constructors().hasNext()) {
                LOG.info(REMOVE_EAGER_INSTANTIATION, fullNameOf(clazz), $field.name());
                $field.init(null);
            }
        }
    }

    private final void setGettersFinal(final ClassOutline clazz) {
        final var $ImplClass = clazz.getImplClass();
        // the isSetXyz() methods (generated by XJC due to the global binding customisation generateIsSetMethod) are getters, too
        for (final var getter : concat(generatedGettersOf(clazz).values().stream(), generatedIsSettersOf(clazz).values().stream()).collect(toList())) {
            final var $getter = getter.getValue();
            LOG.info(MODIFY_METHOD, "mutability", fullNameOf(clazz), $getter, "final");
            this.appendGeneratedAnnotation($ImplClass, $getter, FINAL_GETTER_COMMENT.format(PropertyPlugin.class.getName()));
            note($ImplClass, GETTERS, FINAL_GETTER_NOTE);
            $getter.mods().setFinal(true);
        }
    }

    private final void setSettersFinal(final ClassOutline clazz) {
        final var $ImplClass = clazz.getImplClass();
        // the unset methods (generated by XJC due to the global binding customisation generateIsSetMethod) are setters, too
        for (final var setter : concat(generatedSettersOf(clazz).values().stream(), generatedUnsettersOf(clazz).values().stream()).collect(toList())) {
            final var $setter = setter.getValue();
            LOG.info(MODIFY_METHOD, "mutability", fullNameOf(clazz), $setter, "final");
            this.appendGeneratedAnnotation($ImplClass, $setter, FINAL_SETTER_COMMENT.format(PropertyPlugin.class.getName()));
            note($ImplClass, SETTERS, FINAL_SETTER_NOTE);
            $setter.mods().setFinal(true);
        }
    }

    /**
     * Refactors the setter methods generated by XJC itself (for single values, i.e., non-collection fields) to store the
     * {@linkplain #effectiveExpressionForNonNull(com.sun.codemodel.JType, com.sun.codemodel.JExpression) effective expression} of the given value, i.e., a defensive copy if
     * {@link #optionDefensiveCopies} is activated and such copy exists for the field's type (e.g., for arrays and {@link Cloneable} types). Setters of all other fields (e.g., of
     * primitive or immutable types) remain untouched, since their assignment would not change. A {@code null} value remains allowed and is stored as it is.
     *
     * @param clazz
     *            the class to refactor
     */
    private final void refactorSetters(final ClassOutline clazz) {
        final var $ImplClass = clazz.getImplClass();
        for (final var property : filter(generatedPropertiesOf(clazz), k -> !k.getPropertyInfo().isCollection()).entrySet()) {
            final var field = property.getKey();
            final var $field = property.getValue();
            // Skip fields whose assignment would not change as early as possible, i.e., before looking up the setter (whose parameter type may differ for primitive types).
            if (sameRendering(this.effectiveExpressionForNonNull($field.type(), $this.ref($field)), $this.ref($field))) {
                continue;
            }
            final var setterName = guessSetterName(field);
            final var $lookup = accessorTypesOf(field, $field).stream().map($t -> getMethod(clazz, setterName, $t)).flatMap(Optional::stream).findFirst();
            if ($lookup.isEmpty()) {
                LOG.warn(SKIP_ADOPTED_SETTER, fullNameOf(clazz), setterName, $field.type(), $field.name());
                continue;
            }
            final var $setter = $lookup.get();
            final var $value = $setter.params().get(0);
            LOG.info(REFACTOR_SETTER, fullNameOf(clazz), setterName, $field.type());
            this.appendGeneratedAnnotation($ImplClass, $setter, ADOPTED_SETTER_COMMENT.format(PropertyPlugin.class.getName()));
            javadocSection($setter).append(ADOPTED_SETTER_HINT.text());
            note($ImplClass, SETTERS, ADOPTED_SETTER_NOTE);
            // the setter's parameter may have the exposed type instead of the field's type (see OutlineAnalysis#accessorTypesOf(FieldOutline, JFieldVar)), so cast it as XJC
            // does (e.g., "(BaseImpl) value") before copying (the exposed type, e.g., an interface, may lack the copying method, e.g., clone())
            final var $stored = $value.type().equals($field.type()) ? $value : cast($field.type(), $value);
            eraseBody($setter).assign($this.ref($field), cond($value.eq($null), $null, this.effectiveExpressionForNonNull($field.type(), $stored)));
        }
    }

    private final void removeSetter(final ClassOutline clazz) {
        final var $ImplClass = clazz.getImplClass();
        // the unset methods (generated by XJC due to the global binding customisation generateIsSetMethod) are setters, too
        final var setters = concat(generatedSettersOf(clazz).values().stream(), generatedUnsettersOf(clazz).values().stream()).collect(toList());
        if (!setters.isEmpty()) {
            this.appendGeneratedAnnotation($ImplClass, $ImplClass, REMOVED_SETTERS_COMMENT.format(PropertyPlugin.class.getName()));
            note($ImplClass, SETTERS, REMOVED_SETTERS_NOTE);
            for (final var setter : setters) {
                final var $setter = setter.getValue();
                LOG.info(REMOVE_SETTER, fullNameOf(clazz), $setter.name());
                $ImplClass.methods().remove($setter);
                // a separate interface (generateValueClass="false") must not keep declaring the removed setter
                removeAtInterface(clazz, $setter);
            }
        }
    }

    private final void refactorGetter(final ClassOutline clazz) {
        for (final var getter : generatedGettersOf(clazz).entrySet()) {
            if (isIndexed(getter.getKey())) {
                LOG.info(SKIP_INDEXED_PROPERTY, "refactoring of getter method", fullNameOf(clazz), getter.getValue().getKey().name());
                continue;
            }
            if (isOptionalMethod(getter.getValue().getValue())) {
                // another plug-in has already refactored this getter, or this plug-in has done so during a previous run
                LOG.info(SKIP_OPTIONAL_GETTER, fullNameOf(clazz), getter.getValue().getValue().name(), getter.getValue().getValue().type().name());
                continue;
            }
            final var bricks = new GetterBricks(this, new PropertyAccessor(getter));
            // 1/3: Annotate
            this.hijackGeneratedAnnotation(bricks.$ImplClass, bricks.$getter, PropertyPlugin.class, GETTER_COMMENT.text());
            // 2/3: Refactor getter method (the original description remains the first part of its Javadoc)
            if (bricks.$field.type().isPrimitive()) {
                assertNoCollectionMethod(bricks.$getter);
                assertNoOptionalMethod(bricks.$getter);
                assertPrimitive(bricks.$returnType);
                assertNoReference(bricks.$returnType);
                LOG.info(REFACTOR_JUST_STRAIGHT, fullNameOf(bricks.clazz), bricks.$getter.name());
                GetterRefactoring.PRIMITIVE_PROPERTY.supersedeGetter(bricks);
            } else if (bricks.info.isCollection()) {
                assertCollectionMethod(bricks.$getter);
                assertNoOptionalMethod(bricks.$getter);
                assertNoPrimitive(bricks.$returnType);
                assertReference(bricks.$returnType);
                if (bricks.$default.isPresent() && this.optionUnmodifiableCollections.isActivated()) {
                    LOG.info(REFACTOR_AS_UNMODIFIABLE_AND_DEFAULTED, fullNameOf(bricks.clazz), bricks.$getter.name());
                    GetterRefactoring.DEFAULTED_UNMODIFIABLE_COLLECTION_PROPERTY.supersedeGetter(bricks);
                } else if (bricks.$default.isPresent()) {
                    assertDeactivated(this.optionUnmodifiableCollections);
                    LOG.info(REFACTOR_AS_DEFAULTED, fullNameOf(bricks.clazz), bricks.$getter.name());
                    GetterRefactoring.DEFAULTED_MODIFIABLE_COLLECTION_PROPERTY.supersedeGetter(bricks);
                } else if (this.optionOptionalGetters.isActivated() && isOptional(bricks.field) && this.optionUnmodifiableCollections.isActivated()) {
                    LOG.info(REFACTOR_AS_UNMODIFIABLE_AND_OPTIONAL, fullNameOf(bricks.clazz), bricks.$getter.name());
                    GetterRefactoring.OPTIONAL_UNMODIFIABLE_COLLECTION_PROPERTY.supersedeGetter(bricks);
                } else if (this.optionOptionalGetters.isActivated() && isOptional(bricks.field)) {
                    assertDeactivated(this.optionUnmodifiableCollections);
                    LOG.info(REFACTOR_AS_OPTIONAL, fullNameOf(bricks.clazz), bricks.$getter.name());
                    GetterRefactoring.OPTIONAL_MODIFIABLE_COLLECTION_PROPERTY.supersedeGetter(bricks);
                } else if (this.optionUnmodifiableCollections.isActivated()) {
                    LOG.info(REFACTOR_AS_UNMODIFIABLE, fullNameOf(bricks.clazz), bricks.$getter.name());
                    GetterRefactoring.UNMODIFIABLE_COLLECTION_PROPERTY.supersedeGetter(bricks);
                } else {
                    assertDeactivated(this.optionUnmodifiableCollections);
                    LOG.info(REFACTOR_JUST_STRAIGHT, fullNameOf(bricks.clazz), bricks.$getter.name());
                    GetterRefactoring.MODIFIABLE_COLLECTION_PROPERTY.supersedeGetter(bricks);
                }
            // } else if ($.$returnType.isArray()) { // TODO: handle array type similar to collections (defensive copies, non-modifiable, etc.)
            } else {
                assertNoCollectionMethod(bricks.$getter);
                assertNoOptionalMethod(bricks.$getter);
                // assertNoPrimitive(bricks.$returnType); // TODO: return type may be primitive, even if property is not
                // assertReference(bricks.$returnType);   // TODO: return type may be primitive, even if property is not
                if (bricks.$default.isPresent()) {
                    LOG.info(REFACTOR_AS_DEFAULTED, fullNameOf(bricks.clazz), bricks.$getter.name());
                    GetterRefactoring.DEFAULTED_PROPERTY.supersedeGetter(bricks);
                } else if (this.optionOptionalGetters.isActivated() && isOptional(bricks.field)) {
                    assertNoOptionalMethod(bricks.$getter);
                    LOG.info(REFACTOR_AS_OPTIONAL, fullNameOf(bricks.clazz), bricks.$getter.name());
                    GetterRefactoring.OPTIONAL_PROPERTY.supersedeGetter(bricks);
                } else {
                    LOG.info(REFACTOR_JUST_STRAIGHT, fullNameOf(bricks.clazz), bricks.$getter.name());
                    GetterRefactoring.STRAIGHT_PROPERTY.supersedeGetter(bricks);
                }
            }
            // 3/3: Note the change
            note(bricks.$ImplClass, GETTERS, REFACTORED_GETTER_NOTE);
            if (isOptionalMethod(bricks.$getter)) {
                note(bricks.$ImplClass, GETTERS, OPTIONAL_GETTER_NOTE);
            }
        }
    }

    private final void generateOrDefaultGetters(final ClassOutline clazz) {
        for (final var getter : generatedGettersOf(clazz).entrySet()) {
            if (isOptionalMethod(getter.getValue().getValue())) {
                final var accessor = new PropertyAccessor(getter);
                final var $getOrDefault = this.generateOrDefaultGetter(accessor);
                this.generateOrBuiltinGetter(accessor, $getOrDefault);
            }
        }
    }

    private final JMethod generateOrDefaultGetter(final PropertyAccessor accessor) {
        final var methodName = accessor.$method.name() + "OrDefault";
        final var $type = deoptionalisedTypeFor(accessor.$method.type().boxify()).orElse(accessor.$field.type());
        // 0/4: Skip as necessary
        final var $lookup = getMethod(accessor.clazz, methodName, $type);
        if ($lookup.isPresent()) {
            LOG.warn(SKIP_ORDEFAULT, fullNameOf(accessor.clazz), methodName, $type, accessor.$field.name(), BECAUSE_METHOD_ALREADY_EXISTS);
            return $lookup.get();
        }
        // 1/4: Declare
        assertAbsent($lookup, () -> "There must not be any method #" + methodName + "(...) yet.");
        LOG.info(GENERATE_ORDEFAULT, fullNameOf(accessor.clazz), methodName, $type, accessor.$field.name());
        final var methodMods = accessor.$method.mods().getValue();
        final var $getOrDefault = accessor.$ImplClass.method(methodMods, $type, methodName);
        final var $defaultValue = $getOrDefault.param(FINAL, this.parameterTypeOf($type), "defaultValue");
        // 2/4: Annotate
        this.hijackGeneratedAnnotation(accessor.$ImplClass, $getOrDefault, PropertyPlugin.class, ORDEFAULT_COMMENT.text());
        // 3/4: Document
        javadocSection($getOrDefault).append(ORDEFAULT_JAVADOC.format(javadocNameOf(accessor.clazz), javadocNameOf(accessor.$method), $defaultValue.name()));
        note(accessor.$ImplClass, GETTERS, ORDEFAULT_NOTE);
        javadocSection($getOrDefault.javadoc().addParam($defaultValue)).append(ORDEFAULT_PARAM.format(javadocNameOf(accessor.clazz), javadocNameOf(accessor.$method)));
        javadocSection($getOrDefault.javadoc().addReturn()).append(ORDEFAULT_RETURN.format(javadocNameOf(accessor.clazz), javadocNameOf(accessor.$method), $defaultValue.name()));
        // 4/4: Implement
        // (the default value is returned but not stored, so a collection is treated as the getter treats the stored one, i.e., it is viewed instead of copied)
        final var $nonNull = isCollectionType($type) && this.optionUnmodifiableCollections.isActivated()
            ? unmodifiableViewFactoryFor($type).arg($defaultValue)
            : this.effectiveExpressionForNonNull(accessor.field, $type, $defaultValue);
        final var other = $type.isPrimitive() ? $defaultValue : cond($defaultValue.eq($null), $null, $nonNull);
        $getOrDefault.body()._return($this.invoke(accessor.$method).invoke("orElse").arg(other));
        // a separate interface (generateValueClass="false") declares the new method, too
        declareAtInterface(accessor.clazz, $getOrDefault, $getOrDefault.type());
        return $getOrDefault;
    }

    private final Optional<JMethod> generateOrBuiltinGetter(final PropertyAccessor accessor, final JMethod $getOrDefault) {
        final var methodName = isCollectionMethod($getOrDefault) ? accessor.$method.name() + "OrEmpty" : $getOrDefault.name();
        // 0/4: Skip as necessary
        final var $lookup = getMethod(accessor.clazz, methodName);
        if ($lookup.isPresent()) {
            LOG.warn(SKIP_ORDEFAULT, fullNameOf(accessor.clazz), methodName, "", accessor.$field.name(), BECAUSE_METHOD_ALREADY_EXISTS);
            return $lookup;
        }
        final var $default = OutlineAnalysis.defaultExpressionFor(accessor.field, true, this.optionUnmodifiableCollections.isActivated());
        if ($default.isEmpty()) {
            LOG.info(SKIP_ORDEFAULT, fullNameOf(accessor.clazz), methodName, "", accessor.$field.name(), BECAUSE_NO_DEFAULT_EXISTS);
            return Optional.empty();
        }
        // 1/4: Declare
        assertAbsent($lookup, () -> "There must not be any method #" + methodName + "(...) yet.");
        assertDefault($default);
        LOG.info(GENERATE_ORDEFAULT, fullNameOf(accessor.clazz), methodName, "", accessor.$field.name());
        final var methodMods = $getOrDefault.mods().getValue();
        final var $type = $getOrDefault.type();
        final var $getOrBuiltin = accessor.$ImplClass.method(methodMods, $type, methodName);
        final var $builtin = $default.get();
        // 2/4: Annotate
        this.hijackGeneratedAnnotation(accessor.$ImplClass, $getOrBuiltin, PropertyPlugin.class, ORBUILTIN_COMMENT.text());
        // 3/4: Document
        javadocSection($getOrBuiltin).append(ORBUILTIN_JAVADOC.format(javadocNameOf(accessor.clazz), javadocNameOf(accessor.$method), render($builtin)));
        note(accessor.$ImplClass, GETTERS, ORBUILTIN_NOTE);
        javadocSection($getOrBuiltin.javadoc().addReturn()).append(ORBUILTIN_RETURN.format(javadocNameOf(accessor.clazz), javadocNameOf(accessor.$method), render($builtin)));
        // 4/4: Implement
        $getOrBuiltin.body()._return($this.invoke($getOrDefault).arg($builtin));
        // a separate interface (generateValueClass="false") declares the new method, too
        declareAtInterface(accessor.clazz, $getOrBuiltin, $getOrBuiltin.type());
        return Optional.of($getOrBuiltin);
    }

    /**
     * Generates the view methods for each {@code byte[]} property. They never copy the value. As the general options decide <em>how</em> a value is handed out, the views follow
     * the semantics of the getters: Without {@link #optionDefensiveCopies}, they hand out the live value (the {@link ByteBuffer} allows to modify it, as the array returned by the
     * getter does). With {@link #optionDefensiveCopies}, nobody outside the instance can modify the value: The {@link ByteBuffer} is read-only, and the {@link InputStream} never
     * hands out the array (see {@link #copyFreeInputStreamOf(ClassOutline)}).
     */
    private final void generateBinaryViews(final ClassOutline clazz) {
        final var readonly = this.optionDefensiveCopies.isActivated();
        for (final var getter : generatedGettersOf(clazz).entrySet()) {
            final var accessor = new PropertyAccessor(getter);
            if (this.isBinaryType(accessor.$field.type())) {
                final var bufferJavadoc = readonly ? READONLY_BYTEBUFFER_VIEW_JAVADOC : BYTEBUFFER_VIEW_JAVADOC;
                final var bufferReturn = readonly ? READONLY_BYTEBUFFER_VIEW_RETURN : BYTEBUFFER_VIEW_RETURN;
                this.generateBinaryView(accessor, ByteBuffer.class, bufferJavadoc.format(javadocNameOf(accessor.clazz), accessor.$field.name()),
                                        bufferReturn.format(javadocNameOf(accessor.clazz), accessor.$field.name()), $bytes -> {
                                            final var $buffer = this.reference(ByteBuffer.class).staticInvoke("wrap").arg($bytes);
                                            return readonly ? $buffer.invoke("asReadOnlyBuffer") : $buffer;
                                        });
                this.generateBinaryView(accessor, InputStream.class, INPUTSTREAM_VIEW_JAVADOC.format(javadocNameOf(accessor.clazz), accessor.$field.name()),
                                        INPUTSTREAM_VIEW_RETURN.format(javadocNameOf(accessor.clazz), accessor.$field.name()),
                                        $bytes -> readonly ? invoke(this.copyFreeInputStreamOf(accessor.clazz)).arg($bytes)
                                                           : _new(this.reference(ByteArrayInputStream.class)).arg($bytes));
            }
        }
    }

    /**
     * Generates a view method for the given {@code byte[]} property, which hands out the value of the field without copying it. The return type follows the getter: an
     * {@link Optional} of the view type if the getter returns an {@link Optional}, the view type itself otherwise. If the field is {@code null}, the method views the default
     * value (if any; XJC creates a new array for each default value, e.g., {@code DatatypeConverter.parseBase64Binary("...")}), or returns the empty {@link Optional} resp.
     * {@code null}.
     */
    private final void generateBinaryView(final PropertyAccessor accessor, final Class<?> viewType, final String javadoc, final String returnJavadoc,
                                          final Function<JExpression, JExpression> view) {
        final var methodName = "view" + accessor.field.getPropertyInfo().getName(true) + "As" + viewType.getSimpleName();
        // 0/4: Skip as necessary
        final var $lookup = getMethod(accessor.clazz, methodName);
        if ($lookup.isPresent()) {
            LOG.warn(SKIP_VIEW, fullNameOf(accessor.clazz), methodName, accessor.$field.name(), BECAUSE_METHOD_ALREADY_EXISTS);
            return;
        }
        // 1/4: Declare
        LOG.info(GENERATE_VIEW, fullNameOf(accessor.clazz), methodName, accessor.$field.name());
        final var optional = isOptionalMethod(accessor.$method);
        final var $default = OutlineAnalysis.defaultExpressionFor(accessor.field, false, false);
        assertFalse(optional && $default.isPresent(), "An optional getter is generated for fields without default value only.");
        final var $ViewType = this.reference(viewType);
        final var $type = optional ? optionalTypeFor($ViewType) : $ViewType;
        final var $view = accessor.$ImplClass.method(accessor.$method.mods().getValue(), $type, methodName);
        // 2/4: Annotate
        this.hijackGeneratedAnnotation(accessor.$ImplClass, $view, PropertyPlugin.class, BINARY_VIEW_COMMENT.text());
        // 3/4: Document
        final var nullCase = optional ? VIEW_OF_OPTIONAL.text() : $default.isPresent() ? VIEW_OF_DEFAULT.text() : VIEW_OF_NULL.text();
        javadocSection($view).append(javadoc);
        javadocSection($view).append(this.optionDefensiveCopies.isActivated() ? READONLY_BINARY_VIEW_HINT.text() : BINARY_VIEW_HINT.text());
        note(accessor.$ImplClass, VIEWS, BINARY_VIEW_NOTE);
        javadocSection($view.javadoc().addReturn()).append(returnJavadoc + nullCase);
        // 4/4: Implement
        final var $value = $this.ref(accessor.$field);
        if (optional) {
            final var $Optional = this.reference(Optional.class);
            $view.body()._return(cond($value.eq($null), $Optional.staticInvoke("empty"), $Optional.staticInvoke("of").arg(view.apply($value))));
        } else if ($default.isPresent()) {
            $view.body()._return(view.apply(cond($value.eq($null), $default.get(), $value)));
        } else {
            $view.body()._return(cond($value.eq($null), $null, view.apply($value)));
        }
        // a separate interface (generateValueClass="false") declares the new method, too
        declareAtInterface(accessor.clazz, $view, $view.type());
    }

    /**
     * The name of the method that tells the chosen alternative (followed by the name of the choice if a class has several ones).
     */
    private static final String WHICH = "which";

    /**
     * Generates an enum with a constant for each alternative, and a method telling the chosen one, for each {@code xs:choice} (see
     * {@link de.informaticum.xjc.util.ChoiceAnalysis}). The values remain within the fields (JAXB needs them), and they are read by the getters as before.
     */
    private final void generateChoiceEnums(final ClassOutline clazz) {
        obstaclesOf(clazz).forEach(obstacle -> LOG.warn(SKIP_CHOICE, fullNameOf(clazz), obstacle));
        choicesOf(clazz).forEach(this::generateChoiceEnum);
    }

    private final void generateChoiceEnum(final Choice choice) {
        final var clazz = choice.clazz();
        final var $ImplClass = clazz.getImplClass();
        final var enumName = choice.name().orElse("") + CHOICE;
        final var methodName = WHICH + choice.name().orElse("");
        // 0/4: Skip as necessary
        if (getMethod(clazz, methodName).isPresent()) {
            LOG.warn(SKIP_CHOICE, fullNameOf(clazz), BECAUSE_METHOD_ALREADY_EXISTS);
            return;
        }
        // 1/4: Declare (the enum belongs to the API, i.e., to a separate interface if there is one due to generateValueClass="false")
        LOG.info(GENERATE_CHOICE, fullNameOf(clazz), enumName, fullNameOf(clazz), methodName, choice.fieldNames());
        final JDefinedClass $Enum;
        try {
            $Enum = (hasSeparateInterface(clazz) ? clazz.ref : $ImplClass)._enum(PUBLIC, enumName);
        } catch (final JClassAlreadyExistsException alreadyExists) {
            LOG.warn(SKIP_CHOICE, fullNameOf(clazz), alreadyExists.getMessage());
            return;
        }
        final var $constants = new LinkedHashMap<FieldOutline, JEnumConstant>();
        for (final var alternative : choice.alternatives().entrySet()) {
            var constantName = clazz.parent().getModel().getNameConverter().toConstantName(alternative.getKey().getPropertyInfo().getName(true));
            while ($constants.values().stream().map(JEnumConstant::getName).anyMatch(($Enum.fullName() + "." + constantName)::equals)) {
                constantName += "_";
            }
            $constants.put(alternative.getKey(), $Enum.enumConstant(constantName));
        }
        final var $which = $ImplClass.method(PUBLIC, choice.isOptional() ? optionalTypeFor($Enum) : $Enum, methodName);
        $which._throws(IllegalStateException.class);
        // 2/4: Annotate
        this.hijackGeneratedAnnotation($ImplClass, $Enum, PropertyPlugin.class, CHOICE_ENUM_COMMENT.text());
        this.hijackGeneratedAnnotation($ImplClass, $which, PropertyPlugin.class, WHICH_COMMENT.text());
        // 3/4: Document
        javadocSection($Enum).append(CHOICE_ENUM_JAVADOC.format(javadocNameOf($ImplClass)));
        javadocSection($Enum).append(CHOICE_ENUM_HINT.text());
        noteGenerated($Enum);
        note($ImplClass, CHOICES, CHOICE_ENUM_NOTE, javadocNameOf($Enum), methodName);
        choice.alternatives().forEach((field, $field) -> javadocSection($constants.get(field).javadoc()).append(CHOICE_CONSTANT_JAVADOC.format(javadocNameOf($ImplClass), $field.name())));
        final var rule = (choice.isOptional() ? "At most" : "Exactly") + " one of " + choice.fieldNames() + " must be set, but found ";
        javadocSection($which).append(WHICH_JAVADOC.text());
        javadocSection($which).append(WHICH_HINT.text());
        javadocSection($which.javadoc().addReturn()).append(choice.isOptional() ? WHICH_OPTIONAL_RETURN.text() : WHICH_RETURN.text());
        javadocSection($which.javadoc().addThrows(IllegalStateException.class)).append(WHICH_THROWS.format(choice.isOptional() ? "" : "none or "));
        // 4/4: Implement
        final var $EnumSet = this.reference(EnumSet.class);
        final var $chosen = $which.body().decl(FINAL, $EnumSet.narrow($Enum), "chosen", $EnumSet.staticInvoke("noneOf").arg($Enum.dotclass()));
        choice.alternatives().forEach((field, $field) -> $which.body()._if(Choice.isChosen(field, $this.ref($field)))._then().add($chosen.invoke("add").arg($constants.get(field))));
        final var $size = $chosen.invoke("size");
        $which.body()._if(choice.isOptional() ? $size.gt(lit(1)) : $size.ne(lit(1)))._then()
                     ._throw(_new(this.reference(IllegalStateException.class)).arg(lit(rule).plus($chosen.invoke("size")).plus(lit(": ")).plus($chosen)));
        $which.body()._return(choice.isOptional() ? $chosen.invoke("stream").invoke("findFirst") : $chosen.invoke("iterator").invoke("next"));
        // a separate interface (generateValueClass="false") declares the new method, too
        declareAtInterface(clazz, $which, $which.type());
    }

    private final void generateBinaryAssignments(final ClassOutline clazz) {
        for (final var setter : generatedSettersOf(clazz).entrySet()) {
            final var accessor = new PropertyAccessor(setter);
            if (this.isBinaryType(accessor.$field.type())) {
                final var $ByteBuffer = this.reference(ByteBuffer.class);
                final var $InputStream = this.reference(InputStream.class);
                this.generateBinaryAssignment(accessor, $ByteBuffer, BYTEBUFFER_ASSIGNMENT_JAVADOC.format(javadocNameOf(accessor.clazz), accessor.$field.name()),
                                              BYTEBUFFER_ASSIGNMENT_PARAM.text(), $source -> invoke(this.remainingBytesOf(accessor.clazz)).arg($source));
                final var $fromStream = this.generateBinaryAssignment(accessor, $InputStream,
                                                                      INPUTSTREAM_ASSIGNMENT_JAVADOC.format(javadocNameOf(accessor.clazz), accessor.$field.name()),
                                                                      INPUTSTREAM_ASSIGNMENT_PARAM.text(), $source -> $source.invoke("readAllBytes"));
                $fromStream.ifPresent($m -> {
                    final var $IOException = this.reference(IOException.class);
                    $m._throws($IOException);
                    javadocSection($m.javadoc().addThrows($IOException)).append(INPUTSTREAM_ASSIGNMENT_THROWS.text());
                    // a separate interface (generateValueClass="false") declares the new method, too
                    declareAtInterface(accessor.clazz, $m, $m.type()).ifPresent($i -> $i._throws($IOException));
                });
            }
        }
    }

    /**
     * Generates an assignment method for the given {@code byte[]} property, which reads the bytes of the given source into a new array and stores this array (without a further
     * copy, since nobody else knows it). A {@code null} source assigns {@code null}, as the setter does.
     */
    private final Optional<JMethod> generateBinaryAssignment(final PropertyAccessor accessor, final JClass $SourceType, final String javadoc, final String paramJavadoc,
                                                             final Function<JExpression, JExpression> read) {
        final var methodName = "assign" + accessor.field.getPropertyInfo().getName(true) + "From";
        // 0/4: Skip as necessary
        final var $lookup = getMethod(accessor.clazz, methodName, $SourceType);
        if ($lookup.isPresent()) {
            LOG.warn(SKIP_ASSIGNMENT, fullNameOf(accessor.clazz), methodName, $SourceType.name(), accessor.$field.name(), BECAUSE_METHOD_ALREADY_EXISTS);
            return Optional.empty();
        }
        // 1/4: Declare
        LOG.info(GENERATE_ASSIGNMENT, fullNameOf(accessor.clazz), methodName, $SourceType.name(), accessor.$field.name());
        final var $assignment = accessor.$ImplClass.method(accessor.$method.mods().getValue(), this.codeModel().VOID, methodName);
        final var $source = $assignment.param(FINAL, $SourceType, accessor.$field.name());
        // 2/4: Annotate
        this.hijackGeneratedAnnotation(accessor.$ImplClass, $assignment, PropertyPlugin.class, BINARY_ASSIGNMENT_COMMENT.text());
        // 3/4: Document
        javadocSection($assignment).append(javadoc);
        javadocSection($assignment).append(BINARY_ASSIGNMENT_HINT.text());
        note(accessor.$ImplClass, SETTERS, BINARY_ASSIGNMENT_NOTE);
        javadocSection($assignment.javadoc().addParam($source)).append(paramJavadoc);
        // 4/4: Implement
        $assignment.body().assign($this.ref(accessor.$field), cond($source.eq($null), $null, read.apply($source)));
        if (!$SourceType.equals(this.reference(InputStream.class))) {
            // a separate interface (generateValueClass="false") declares the new method, too (the stream variant declares its exception before)
            declareAtInterface(accessor.clazz, $assignment, $assignment.type());
        }
        return Optional.of($assignment);
    }

    private final void generateCollectionSetters(final ClassOutline clazz) {
        for (final var property : filter(generatedPropertiesOf(clazz), k -> k.getPropertyInfo().isCollection()).entrySet()) {
            final var field = property.getKey();
            final var $field = property.getValue();
            if (isIndexed(field)) {
                LOG.info(SKIP_INDEXED_PROPERTY, "creation of collection setter method", fullNameOf(clazz), $field.name());
                continue;
            }
            assertCollectionType($field.type());
            final var setterName = guessSetterName(field);
            // 0/4: Skip as necessary
            final var $lookup = accessorTypesOf(field, $field).stream().map($t -> getMethod(clazz, setterName, $t)).flatMap(Optional::stream).findFirst();
            if ($lookup.isPresent()) {
                LOG.warn(SKIP_SETTER, fullNameOf(clazz), setterName, $field.type(), $field.name(), BECAUSE_METHOD_ALREADY_EXISTS);
                continue;
            }
            // 1/4: Declare
            assertAbsent($lookup, () -> "There must not be any method #" + setterName + "(...) yet.");
            LOG.info(GENERATE_SETTER, fullNameOf(clazz), setterName, $field.type(), $field.name());
            final var $ImplClass = clazz.getImplClass();
            final var $setter = $ImplClass.method(PUBLIC, this.codeModel().VOID, setterName);
            final var $param = $setter.param(FINAL, this.parameterTypeOf($field), $field.name());
            // 2/4: Annotate
            this.hijackGeneratedAnnotation($ImplClass, $setter, PropertyPlugin.class, COLLECTION_SETTER_COMMENT.text());
            // 3/4: Document
            javadocSection($setter).append(COLLECTION_SETTER_JAVADOC.format(javadocNameOf($ImplClass), javadocNameOf($field)));
            note($ImplClass, SETTERS, COLLECTION_SETTER_NOTE);
            // 4/4: Implement
            this.accordingAssignmentAndJavadoc(property, $setter, $param);
            // a separate interface (generateValueClass="false") declares the new setter, too
            declareAtInterface(clazz, $setter, $setter.type());
        }
    }

}
