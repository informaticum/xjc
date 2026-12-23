package de.informaticum.xjc.plugins;

import static com.sun.codemodel.JExpr.FALSE;
import static com.sun.codemodel.JExpr.TRUE;
import static com.sun.codemodel.JExpr._new;
import static com.sun.codemodel.JExpr.cast;
import static com.sun.codemodel.JExpr.invoke;
import static com.sun.codemodel.JExpr.lit;
import static com.sun.codemodel.JMod.FINAL;
import static com.sun.codemodel.JMod.PRIVATE;
import static com.sun.codemodel.JMod.PUBLIC;
import static com.sun.codemodel.JMod.STATIC;
import static com.sun.codemodel.JOp.cond;
import static com.sun.codemodel.JOp.not;
import static de.informaticum.xjc.plugins.ClassNotes.note;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.ABBREVIATE_COMMENT;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.ABBREVIATE_ELEMENTS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.ABBREVIATE_ELEMENTS_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.ABBREVIATE_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.ABBREVIATE_PARAM;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.ABBREVIATE_RETURN;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.ABBREVIATE_TEXTS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.ABBREVIATE_TEXTS_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_BINARY_NOTE;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_DOM_NOTE;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_ELEMENT_NOTE;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_EQUALS_DOM_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_HASHCODE_DOM_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_TOSTRING_DOM_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.DOM_ATTRIBUTES_COMMENT;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.DOM_ATTRIBUTES_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.DOM_ATTRIBUTES_RETURN;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.DOM_CHILDREN_COMMENT;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.DOM_CHILDREN_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.DOM_CHILDREN_RETURN;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.DOM_ELEMENT_PARAM;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.DOM_EQUALS_COMMENT;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.DOM_EQUALS_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.DOM_EQUALS_RETURN;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_EQUALS_COMMENT;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_EQUALS_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_EQUALS_RETURN;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_HASHCODE_COMMENT;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_HASHCODE_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_HASHCODE_RETURN;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_TOSTRING_COMMENT;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_TOSTRING_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_TOSTRING_RETURN;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_VALUE_PARAM;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.EQUALS_COMMENT;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.EQUALS_NOTE;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.GENERATE_EQUALS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.GENERATE_HASHCODE_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.GENERATE_TOSTRING_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.HASHCODE_COMMENT;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.HASHCODE_NOTE;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.OPTION_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.TOSTRING_COMMENT;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.TOSTRING_NOTE;
import static de.informaticum.xjc.plugins.i18n.ClassNotesMessages.OBJECT_METHODS;
import static de.informaticum.xjc.util.Assertions.assertAbsent;
import static de.informaticum.xjc.util.Assertions.assertNoPrimitive;
import static de.informaticum.xjc.util.Assertions.assertTrue;
import static de.informaticum.xjc.util.CodeModelAnalysis.$null;
import static de.informaticum.xjc.util.CodeModelAnalysis.$super;
import static de.informaticum.xjc.util.CodeModelAnalysis.$this;
import static de.informaticum.xjc.util.CodeModelAnalysis.isCollectionType;
import static de.informaticum.xjc.util.OutlineAnalysis.attributeWildcardOf;
import static de.informaticum.xjc.util.OutlineAnalysis.fullNameOf;
import static de.informaticum.xjc.util.OutlineAnalysis.generatedPropertiesOf;
import static de.informaticum.xjc.util.OutlineAnalysis.getMethod;
import static de.informaticum.xjc.util.OutlineAnalysis.holdsBinaryItems;
import static de.informaticum.xjc.util.OutlineAnalysis.holdsUntypedElements;
import static de.informaticum.xjc.util.OutlineAnalysis.isReferenceProperty;
import static java.lang.Integer.parseInt;
import static java.lang.String.format;
import static java.util.Arrays.asList;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Stream.concat;
import static org.slf4j.LoggerFactory.getLogger;
import java.lang.reflect.Array;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.StringJoiner;
import javax.xml.XMLConstants;
import javax.xml.namespace.QName;
import com.sun.codemodel.JExpression;
import com.sun.codemodel.JClass;
import com.sun.codemodel.JMethod;
import com.sun.codemodel.JType;
import com.sun.tools.xjc.outline.ClassOutline;
import com.sun.tools.xjc.outline.FieldOutline;
import de.informaticum.xjc.api.CommandLineArgument;
import de.informaticum.xjc.api.XjcOption;
import de.informaticum.xjc.util.OutlineAnalysis;
import javax.xml.bind.JAXBElement;
import org.slf4j.Logger;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

/**
 * Specific {@linkplain com.sun.tools.xjc.Plugin XJC plug-in} to generate common boilerplate code, i.e., the methods {@code equals(Object)}, {@code hashCode()}, and
 * {@code toString()}.
 */
public final class BoilerplatePlugin
extends AdoptAnnotationsPlugin {

    private static final Logger LOG = getLogger(BoilerplatePlugin.class);

    /**
     * The log message if a method is generated (parameters: the class and the signature of the method).
     */
    protected static final String GENERATE_METHOD = "Generate method [{}#{}].";

    /**
     * The log message if a method is not generated (parameters: the class, the signature of the method, and the reason).
     */
    protected static final String SKIP_METHOD = "Skip creation of method [{}#{}] because {}.";

    /**
     * The reason for {@link #SKIP_METHOD} if the class already declares such a method.
     */
    protected static final String BECAUSE_METHOD_ALREADY_EXISTS = "such a method already exists";

    private static final String equals = "equals";
    private static final String EQUALS_SIGNATURE = format("#%s(Object)", equals);
    private static final String hashCode = "hashCode";
    private static final String HASHCODE_SIGNATURE = format("#%s()", hashCode);
    private static final String toString = "toString";
    private static final String TOSTRING_SIGNATURE = format("#%s()", toString);
    private static final String contentEquals = "contentEquals";
    private static final String contentHashCode = "contentHashCode";
    private static final String contentToString = "contentToString";
    private static final String abbreviate = "abbreviate";
    private static final String ELLIPSIS = "...";
    private static final String ILLEGAL_ABBREVIATION = "The arguments of option '%s' must be three numbers <max> <first> <last>, and <first> plus <last> must not exceed <max>, but they were: %s";
    private static final String domEquals = "domEquals";
    private static final String domAttributesOf = "domAttributesOf";
    private static final String domChildrenOf = "domChildrenOf";

    private static final String OPTION_NAME = "informaticum-xjc-boilerplate";
    private final CommandLineArgument optionGenerateEquals   = new CommandLineArgument("boilerplate-equals",   GENERATE_EQUALS_DESCRIPTION  .format(EQUALS_SIGNATURE,   "-boilerplate-hashCode"));
    private final CommandLineArgument optionGenerateHashCode = new CommandLineArgument("boilerplate-hashCode", GENERATE_HASHCODE_DESCRIPTION.format(HASHCODE_SIGNATURE, "-boilerplate-equals"));
    private final CommandLineArgument optionGenerateToString = new CommandLineArgument("boilerplate-toString", GENERATE_TOSTRING_DESCRIPTION.format(TOSTRING_SIGNATURE));
    private final CommandLineArgument optionAbbreviateTexts    = new CommandLineArgument("boilerplate-toString-abbreviate-texts",    ABBREVIATE_TEXTS_DESCRIPTION.format(this.optionGenerateToString),    "max", "first", "last");
    private final CommandLineArgument optionAbbreviateElements = new CommandLineArgument("boilerplate-toString-abbreviate-elements", ABBREVIATE_ELEMENTS_DESCRIPTION.format(this.optionGenerateToString), "max", "first", "last");

    /**
     * Creates a new instance of this XJC plug-in.
     */
    public BoilerplatePlugin() {
    }

    @Override
    public final Entry<String, String> getOptionEntry() {
        return new SimpleImmutableEntry<>(OPTION_NAME, OPTION_DESCRIPTION.text());
    }

    /**
     * @implNote Runs before the construction and the properties plug-ins. Its generated code does not depend on their code, but its position fixes the order of the generated
     *           methods.
     */
    @Override
    protected final OptionalInt getExecutionPosition() {
        return OptionalInt.of(300);
    }

    @Override
    public final List<XjcOption> getPluginArguments() {
        return asList(this.optionGenerateEquals, this.optionGenerateHashCode, this.optionGenerateToString, this.optionAbbreviateTexts, this.optionAbbreviateElements);
    }

    @Override
    public final boolean prepareRun() {
        this.optionGenerateEquals.activates(this.optionGenerateHashCode);
        this.optionGenerateHashCode.activates(this.optionGenerateEquals);
        for (final var option : List.of(this.optionAbbreviateTexts, this.optionAbbreviateElements)) {
            option.activates(this.optionGenerateToString);
            option.doOnActivation(() -> assertTrue(isAbbreviation(option.getParameterValues()), () -> format(ILLEGAL_ABBREVIATION, option, option.getParameterValues())));
        }
        return true;
    }

    @Override
    protected final boolean runClass(final ClassOutline clazz) {
        this.optionGenerateEquals  .doOnActivation(this::generateEquals,   clazz);
        this.optionGenerateHashCode.doOnActivation(this::generateHashCode, clazz);
        this.optionGenerateToString.doOnActivation(this::generateToString, clazz);
        return true;
    }

    private final void generateEquals(final ClassOutline clazz) {
        // 0/4: Skip as necessary
        final var $lookup = getMethod(clazz, equals, Object.class);
        if ($lookup.isPresent()) {
            LOG.warn(SKIP_METHOD, fullNameOf(clazz), EQUALS_SIGNATURE, BECAUSE_METHOD_ALREADY_EXISTS);
            return;
        };
        // 1/4: Declare
        assertAbsent($lookup, "There must not be any method #equals(Object) yet.");
        LOG.info(GENERATE_METHOD, fullNameOf(clazz), EQUALS_SIGNATURE);
        final var $ImplClass = clazz.getImplClass();
        final var $equals = $ImplClass.method(PUBLIC, boolean.class, equals);
        final var $Object = this.reference(Object.class);
        final var $other = $equals.param(FINAL, $Object, "other");
        // 2/4: Annotate
        $equals.annotate(Override.class);
        this.hijackGeneratedAnnotation($ImplClass, $equals, BoilerplatePlugin.class, EQUALS_COMMENT.format($other.name()));
        // 3/4: Document
        // (no Javadoc at all, so it will be inherited)
        note($ImplClass, OBJECT_METHODS, EQUALS_NOTE);
        noteContentProcessing(clazz);
        // 4/4: Implement
        $equals.body()._if($other.eq($null))._then()._return(lit(false));
        $equals.body()._if($this.eq($other))._then()._return(lit(true));
        $equals.body()._if(not($this.invoke("getClass").invoke(equals).arg($other.invoke("getClass"))))._then()._return(lit(false));
        final var $Arrays = this.reference(Arrays.class);
        final var $Objects = this.reference(Objects.class);
        final var $comparisons = new ArrayList<JExpression>();
        if (clazz.getSuperClass() != null) {
            $comparisons.add($super.invoke(equals).arg($other));
        }
        final var properties = generatedPropertiesOf(clazz).entrySet();
        final var $attributes = attributeWildcardOf(clazz);
        if (!properties.isEmpty() || $attributes.isPresent()) {
            final var $that = $equals.body().decl(FINAL, $ImplClass, "that", cast($ImplClass, $other));
            for (final var property : properties) {
                final var $field = property.getValue();
                if (isComparedByContent(property.getKey())) {
                    // compare by the content, since neither JAXBElement nor any array overrides Object#equals(Object)
                    $comparisons.add(invoke(this.contentEqualsOf(clazz)).arg($this.ref($field)).arg($that.ref($field)));
                } else if ($field.type() == $field.type().owner().FLOAT || $field.type() == $field.type().owner().DOUBLE) {
                    // invoke Primitivewrapper#compare(primitive,primitive) comparison for floating-point fields, in accordance with the calculated hash code; in contrast,
                    // "==" considers 0.0 and -0.0 to be equal, and NaN to be unequal to itself (see "Effective Java", 3rd edition, Item 10)
                    $comparisons.add($field.type().boxify().staticInvoke("compare").arg($this.ref($field)).arg($that.ref($field)).eq(lit(0)));
                } else if ($field.type().isPrimitive()) {
                    // compare any other primitive fields directly
                    $comparisons.add($this.ref($field).eq($that.ref($field)));
                } else if ($field.type().isArray() && $field.type().elementType().isPrimitive()) {
                    // invoke Arrays#equals(primitive[],primitive[]) comparison for arrays of primitive types
                    $comparisons.add($Arrays.staticInvoke("equals").arg($this.ref($field)).arg($that.ref($field)));
                } else if ($field.type().isArray()) {
                    // invoke Arrays#deepEquals(Object[],Object[]) comparison for arrays of non-primitive types
                    assertNoPrimitive($field.type().elementType());
                    $comparisons.add($Arrays.staticInvoke("deepEquals").arg($this.ref($field)).arg($that.ref($field)));
                } else {
                    // invoke Objects#equals(Object,Object) in any other case
                    $comparisons.add($Objects.staticInvoke("equals").arg($this.ref($field)).arg($that.ref($field)));
                }
            }
            $attributes.ifPresent($field -> $comparisons.add($Objects.staticInvoke("equals").arg($this.ref($field)).arg($that.ref($field))));
        }
        $equals.body()._return($comparisons.stream().reduce(JExpression::cand).orElseGet(() -> lit(true)));
    }

    private final void generateHashCode(final ClassOutline clazz) {
        // 0/4: Skip as necessary
        final var $lookup = getMethod(clazz, hashCode);
        if ($lookup.isPresent()) {
            LOG.warn(SKIP_METHOD, fullNameOf(clazz), HASHCODE_SIGNATURE, BECAUSE_METHOD_ALREADY_EXISTS);
            return;
        };
        // 1/4: Declare
        assertAbsent($lookup, "There must not be any method #hashCode() yet.");
        LOG.info(GENERATE_METHOD, fullNameOf(clazz), HASHCODE_SIGNATURE);
        final var $ImplClass = clazz.getImplClass();
        final var $hashCode = $ImplClass.method(PUBLIC, int.class, hashCode);
        // 2/4: Annotate
        $hashCode.annotate(Override.class);
        this.hijackGeneratedAnnotation($ImplClass, $hashCode, BoilerplatePlugin.class, HASHCODE_COMMENT.text());
        // 3/4: Document
        // (no Javadoc at all, so it will be inherited)
        note($ImplClass, OBJECT_METHODS, HASHCODE_NOTE);
        noteContentProcessing(clazz);
        // 4/4: Implement
        final var $int = this.codeModel().INT;
        final var $Object = this.reference(Object.class);
        final var $Arrays = this.reference(Arrays.class);
        final var $Objects = this.reference(Objects.class);
        final var $straightHashFields = _new($Object.array());
        final var $hashCodeArgs = _new($int.array());
        if (clazz.getSuperClass() != null) {
            $hashCodeArgs.arg($super.invoke(hashCode));
        }
        for (final var property : generatedPropertiesOf(clazz).entrySet()) {
            final var $field = property.getValue();
            if (isComparedByContent(property.getKey())) {
                // compute the hash-code by the content, since neither JAXBElement nor any array overrides Object#hashCode()
                $hashCodeArgs.arg(invoke(this.contentHashCodeOf(clazz)).arg($this.ref($field)));
            } else if ($field.type().isPrimitive()) {
                // invoke Primitivewrapper#hashCode(primitive) calculation for primitive fields
                $hashCodeArgs.arg($field.type().boxify().staticInvoke("hashCode").arg($this.ref($field)));
            } else if ($field.type().isArray() && $field.type().elementType().isPrimitive()) {
                // invoke Arrays#hashCode(primitive[]) calculation for arrays of primitive types
                $hashCodeArgs.arg($Arrays.staticInvoke("hashCode").arg($this.ref($field)));
            } else if ($field.type().isArray()) {
                // invoke Arrays#deepHashCode(Object[]) calculation for arrays of non-primitive types
                assertNoPrimitive($field.type().elementType());
                $hashCodeArgs.arg($Arrays.staticInvoke("deepHashCode").arg($this.ref($field)));
            } else {
                // collect this non-primitive field as an argument for subsequent Arrays#hashCode(Object[]) in any other case
                $straightHashFields.arg($this.ref($field));
            }
        }
        attributeWildcardOf(clazz).ifPresent($field -> $straightHashFields.arg($this.ref($field)));
        if ($straightHashFields.listArgs().length == 0) {
            // if there is no non-primitive field, add nothing
        } else if ($straightHashFields.listArgs().length == 1) {
            // invoke/add Objects#hashCode(Object) calculation for single non-primitive fields
            $hashCodeArgs.arg($Objects.staticInvoke("hashCode").arg($straightHashFields.listArgs()[0]));
        } else if ($straightHashFields.listArgs().length > 0) {
            // invoke/add Arrays#hashCode(Object[]) calculation for multiple non-primitive fields
            $hashCodeArgs.arg($Arrays.staticInvoke("hashCode").arg($straightHashFields));
        }
        if ($hashCodeArgs.listArgs().length == 0) {
            // if there is no hashCode argument at all, calculate the class' hashCode
            $hashCode.body()._return($this.invoke("getClass").invoke(hashCode));
        } else if ($hashCodeArgs.listArgs().length == 1) {
            // if there is one calculation only, return this value immediately
            $hashCode.body()._return($hashCodeArgs.listArgs()[0]);
        } else {
            // invoke Arrays#hashCode(int[]) in any other case
            $hashCode.body()._return($Arrays.staticInvoke("hashCode").arg($hashCodeArgs));
        }
    }

    private final void generateToString(final ClassOutline clazz) {
        // 0/4: Skip as necessary
        final var $lookup = getMethod(clazz, toString);
        if ($lookup.isPresent()) {
            LOG.warn(SKIP_METHOD, fullNameOf(clazz), TOSTRING_SIGNATURE, BECAUSE_METHOD_ALREADY_EXISTS);
            return;
        };
        // 1/4: Declare
        assertAbsent($lookup, "There must not be any method #toString() yet.");
        LOG.info(GENERATE_METHOD, fullNameOf(clazz), TOSTRING_SIGNATURE);
        final var $ImplClass = clazz.getImplClass();
        final var $toString = $ImplClass.method(PUBLIC, String.class, toString);
        // 2/4: Annotate
        $toString.annotate(Override.class);
        this.hijackGeneratedAnnotation($ImplClass, $toString, BoilerplatePlugin.class, TOSTRING_COMMENT.text());
        // 3/4: Document
        // (no Javadoc at all, so it will be inherited)
        note($ImplClass, OBJECT_METHODS, TOSTRING_NOTE);
        noteContentProcessing(clazz);
        // 4/4: Implement
        final var $Arrays = this.reference(Arrays.class);
        final var $Objects = this.reference(Objects.class);
        final var $StringJoiner = this.reference(StringJoiner.class);
        var $pieces = _new($StringJoiner).arg(", ").arg($ImplClass.name() + "[").arg("]");
        for (final var property : generatedPropertiesOf(clazz).entrySet() /* TODO: Also consider constant fields */) {
            final var field = property.getKey();
            final var name = field.getPropertyInfo().getName(true);
            final var $field = property.getValue();
            if (this.isAbbreviated(field, $field.type())) {
                // represent by the abbreviated content
                $pieces = $pieces.invoke("add").arg(lit(name + ": ").plus(invoke(this.abbreviateOf(clazz)).arg($this.ref($field))));
            } else if (isComparedByContent(field)) {
                // represent by the content, since neither JAXBElement nor any array overrides Object#toString()
                $pieces = $pieces.invoke("add").arg(lit(name + ": ").plus(invoke(this.contentToStringOf(clazz)).arg($this.ref($field))));
            } else if ($field.type().isPrimitive()) {
                // invoke Primitivewrapper#toString(primitive) calculation for primitive fields
                $pieces = $pieces.invoke("add").arg(lit(name + ": ").plus($field.type().boxify().staticInvoke("toString").arg($this.ref($field))));
// TODO: Print char[] as String immediately?
//          } else if ($property.type().isArray() && (this.codeModel().CHAR.compareTo($property.type().elementType()) == 0)) {
//              // invoke String#valueOf(char[]) calculation for char arrays
//              $pieces.invoke("add").arg(lit(info.getName(true) + ": ").plus(this.reference(String.class).staticInvoke("valueOf").arg($this.ref($property))));
            } else if ($field.type().isArray() && $field.type().elementType().isPrimitive()) {
                // invoke Arrays#toString(primitive[]) calculation for arrays of primitive types
                $pieces = $pieces.invoke("add").arg(lit(name + ": ").plus($Arrays.staticInvoke("toString").arg($this.ref($field))));
            } else if ($field.type().isArray()) {
                // invoke Arrays#deepToString(Object[]) calculation for arrays of non-primitive types
                assertNoPrimitive($field.type().elementType());
                $pieces = $pieces.invoke("add").arg(lit(name + ": ").plus($Arrays.staticInvoke("deepToString").arg($this.ref($field))));
            } else {
                // invoke Objects#toString(Object) in any other case
                $pieces = $pieces.invoke("add").arg(lit(name + ": ").plus($Objects.staticInvoke("toString").arg($this.ref($field))));
            }
        }
        final var $attributes = attributeWildcardOf(clazz);
        if ($attributes.isPresent()) {
            $pieces = $pieces.invoke("add").arg(lit("OtherAttributes: ").plus($Objects.staticInvoke("toString").arg($this.ref($attributes.get()))));
        }
        if (clazz.getSuperClass() != null) {
            $pieces = $pieces.invoke("add").arg(lit("Super: ").plus($super.invoke(toString)));
        }
        $toString.body()._return($pieces.invoke(toString));
    }

    /**
     * Checks whether the value of the given field may be abbreviated according to the activated options, i.e., whether it is a text, a collection, an array, or a value of an
     * unknown type. (Numbers, dates, enumeration constants etc. are short, and the instances of generated classes abbreviate their own values.)
     */
    private final boolean isAbbreviated(final FieldOutline field, final JType $type) {
        final var texts = this.optionAbbreviateTexts.isActivated();
        final var elements = this.optionAbbreviateElements.isActivated();
        if ($type.isArray() && $type.elementType().isPrimitive()) {
            return elements; // these elements are no texts
        } else if ($type.equals(this.reference(String.class))) {
            return texts;
        } else {
            return (texts || elements) && (isComparedByContent(field) || isCollectionType($type) || $type.isArray() || $type.equals(this.reference(Object.class)));
        }
    }

    private static final boolean isAbbreviation(final List<String> values) {
        return values.stream().allMatch(v -> v.matches("\\d{1,9}")) && parseInt(values.get(1)) + parseInt(values.get(2)) <= parseInt(values.get(0));
    }

    /**
     * @return the numbers {@code max}, {@code first}, and {@code last} of the given option
     */
    private static final int[] numbersOf(final CommandLineArgument option) {
        return option.getParameterValues().stream().mapToInt(Integer::parseInt).toArray();
    }

    /**
     * @implNote The abbreviated text is composed immediately, i.e., without rendering the whole value first.
     */
    private final JMethod abbreviateOf(final ClassOutline clazz) {
        final var $Object = this.reference(Object.class);
        final var $existing = clazz.getImplClass().getMethod(abbreviate, new JType[] { $Object });
        if ($existing != null) {
            return $existing;
        }
        final var texts = this.optionAbbreviateTexts.getOnActivation(() -> numbersOf(this.optionAbbreviateTexts));
        final var elements = this.optionAbbreviateElements.getOnActivation(() -> numbersOf(this.optionAbbreviateElements));
        final var javadoc = concat(texts.map(n -> ABBREVIATE_TEXTS_JAVADOC.format(n[0], n[1], n[2])).stream(),
                                   elements.map(n -> ABBREVIATE_ELEMENTS_JAVADOC.format(n[0], n[1], n[2])).stream()).collect(joining(" "));
        final var $method = this.helperOf(clazz, abbreviate, this.reference(String.class), ABBREVIATE_JAVADOC.format(javadoc), ABBREVIATE_RETURN.text(),
                                          ABBREVIATE_COMMENT.format(abbreviate), $Object, ABBREVIATE_PARAM.text(), "value");
        final var $value = $method.params().get(0);
        final var $body = $method.body();
        // texts (counted by code points, so no surrogate pair will be split)
        texts.ifPresent(n -> {
            final var $String = this.reference(String.class);
            final var $texts = $body._if($value._instanceof($String))._then();
            final var $text = $texts.decl(FINAL, $String, "text", cast($String, $value));
            $texts._if($text.invoke("codePointCount").arg(lit(0)).arg($text.invoke("length")).lte(lit(n[0])))._then()._return($text);
            $texts._return($text.invoke("substring").arg(lit(0)).arg($text.invoke("offsetByCodePoints").arg(lit(0)).arg(lit(n[1])))
                                .plus(lit(ELLIPSIS))
                                .plus($text.invoke("substring").arg($text.invoke("offsetByCodePoints").arg($text.invoke("length")).arg(lit(-n[2])))));
        });
        // collections (without abbreviating the elements, there may be texts to abbreviate)
        final var $Collection = this.reference(Collection.class);
        final var $AnyCollection = $Collection.narrow(this.codeModel().wildcard());
        final var $collections = $body._if($value._instanceof($Collection))._then();
        final var $StringJoiner = this.reference(StringJoiner.class);
        if (elements.isPresent()) {
            final var n = elements.orElseThrow();
            final var $size = $collections.decl(FINAL, this.codeModel().INT, "size", ((JExpression) cast($AnyCollection, $value)).invoke("size"));
            final var $items = $collections.decl(FINAL, $StringJoiner, "items", _new($StringJoiner).arg(", ").arg("[").arg("]"));
            final var $index = $collections.decl(this.codeModel().INT, "index", lit(0));
            final var $loop = $collections.forEach($Object, "item", cast($AnyCollection, $value));
            final var $shown = $loop.body()._if($size.lte(lit(n[0])).cor($index.lt(lit(n[1]))).cor($index.gte($size.minus(lit(n[2])))));
            $shown._then().invoke($items, "add").arg(invoke($method).arg($loop.var()));
            $shown._elseif($index.eq(lit(n[1])))._then().invoke($items, "add").arg(lit(ELLIPSIS));
            $loop.body().assign($index, $index.plus(lit(1)));
            $collections._return($items.invoke(toString));
        } else {
            final var $items = $collections.decl(FINAL, $StringJoiner, "items", _new($StringJoiner).arg(", ").arg("[").arg("]"));
            final var $loop = $collections.forEach($Object, "item", cast($AnyCollection, $value));
            $loop.body().invoke($items, "add").arg(invoke($method).arg($loop.var()));
            $collections._return($items.invoke(toString));
        }
        // values without any suitable #toString() on their own (see #contentToStringOf(ClassOutline))
        if (hasReferenceProperties(clazz)) {
            final var $JAXBElement = this.anyJAXBElement();
            final var $elements = $body._if($value._instanceof(this.reference(JAXBElement.class)))._then();
            final var $element = $elements.decl(FINAL, $JAXBElement, "element", cast($JAXBElement, $value));
            $elements._return($element.invoke("getName").invoke("getLocalPart").plus(lit("=")).plus(cond($element.invoke("isNil"), lit("nil"), invoke($method).arg($element.invoke("getValue")))));
        }
        if (holdsDomElements(clazz)) {
            final var $Element = this.reference(Element.class);
            final var $nodes = $body._if($value._instanceof($Element))._then();
            final var $node = $nodes.decl(FINAL, $Element, "element", cast($Element, $value));
            $nodes._return($node.invoke("getLocalName").plus(lit("=")).plus(invoke($method).arg($node.invoke("getTextContent"))));
        }
        // arrays
        if (generatedPropertiesOf(clazz).entrySet().stream().anyMatch(p -> isComparedByContent(p.getKey()) || (p.getValue().type().isArray() && this.isAbbreviated(p.getKey(), p.getValue().type())))) {
            final var $Array = this.reference(Array.class);
            final var $arrays = $body._if($value.ne($null).cand($value.invoke("getClass").invoke("isArray")))._then();
            final var $length = $arrays.decl(FINAL, this.codeModel().INT, "length", $Array.staticInvoke("getLength").arg($value));
            final var $elements = $arrays.decl(FINAL, $StringJoiner, "elements", _new($StringJoiner).arg(", ").arg("[").arg("]"));
            final var $each = $arrays._for();
            final var $position = $each.init(this.codeModel().INT, "position", lit(0));
            $each.test($position.lt($length));
            $each.update($position.incr());
            final var $element = invoke($method).arg($Array.staticInvoke("get").arg($value).arg($position));
            if (elements.isPresent()) {
                final var n = elements.orElseThrow();
                final var $omitted = $each.body()._if($length.gt(lit(n[0])).cand($position.eq(lit(n[1]))));
                $omitted._then().invoke($elements, "add").arg(lit(ELLIPSIS));
                $omitted._then().assign($position, $length.minus(lit(n[2] + 1)));
                $omitted._else().invoke($elements, "add").arg($element);
            } else {
                $each.body().invoke($elements, "add").arg($element);
            }
            $arrays._return($elements.invoke(toString));
        }
        $body._return(this.reference(Objects.class).staticInvoke(toString).arg($value));
        return $method;
    }

    /**
     * Checks whether the values of the given field do not provide a suitable {@code equals(Object)} method on their own, either directly or as items of a list: A reference
     * property may contain {@link JAXBElement} values, a list may contain binary data, and an element without a type is held as DOM element.
     */
    private static final boolean isComparedByContent(final FieldOutline field) {
        return isReferenceProperty(field) || holdsBinaryItems(field) || holdsUntypedElements(field);
    }

    /**
     * Notes the kinds of values that do not provide a suitable {@code equals(Object)}, {@code hashCode()}, or {@code toString()} on their own.
     */
    private static final void noteContentProcessing(final ClassOutline clazz) {
        final var $ImplClass = clazz.getImplClass();
        if (hasReferenceProperties(clazz)) {
            note($ImplClass, OBJECT_METHODS, CONTENT_ELEMENT_NOTE);
        }
        if (hasBinaryItems(clazz)) {
            note($ImplClass, OBJECT_METHODS, CONTENT_BINARY_NOTE);
        }
        if (holdsDomElements(clazz)) {
            note($ImplClass, OBJECT_METHODS, CONTENT_DOM_NOTE);
        }
    }

    private static final boolean hasBinaryItems(final ClassOutline clazz) {
        return generatedPropertiesOf(clazz).keySet().stream().anyMatch(f -> !isReferenceProperty(f) && holdsBinaryItems(f));
    }

    private static final boolean hasReferenceProperties(final ClassOutline clazz) {
        return generatedPropertiesOf(clazz).keySet().stream().anyMatch(OutlineAnalysis::isReferenceProperty);
    }

    private final JMethod contentHelperOf(final ClassOutline clazz, final String name, final Class<?> returnType, final int parameters, final String javadoc,
                                          final String returnJavadoc, final String comment) {
        final var parameterNames = parameters == 2 ? new String[] { "one", "two" } : new String[] { "value" };
        return this.helperOf(clazz, name, this.codeModel()._ref(returnType), javadoc, returnJavadoc, comment, this.reference(Object.class), CONTENT_VALUE_PARAM.text(),
                             parameterNames);
    }

    private final JMethod helperOf(final ClassOutline clazz, final String name, final JType $returnType, final String javadoc, final String returnJavadoc,
                                   final String comment, final JType $parameterType, final String parameterJavadoc, final String... parameterNames) {
        final var $ImplClass = clazz.getImplClass();
        final var signature = format("%s(%s)", name, String.join(", ", Collections.nCopies(parameterNames.length, $parameterType.name())));
        LOG.info(GENERATE_METHOD, fullNameOf(clazz), "#" + signature);
        final var $method = $ImplClass.method(PRIVATE | STATIC, $returnType, name);
        for (final var parameterName : parameterNames) {
            $method.param(FINAL, $parameterType, parameterName);
            $method.javadoc().addParam(parameterName).append(parameterJavadoc);
        }
        this.hijackGeneratedAnnotation($ImplClass, $method, BoilerplatePlugin.class, comment);
        $method.javadoc().append(javadoc);
        $method.javadoc().addReturn().append(returnJavadoc);
        return $method;
    }

    private static final boolean holdsDomElements(final ClassOutline clazz) {
        return generatedPropertiesOf(clazz).keySet().stream().anyMatch(BoilerplatePlugin::mayHoldDomElements);
    }

    private static final boolean mayHoldDomElements(final FieldOutline field) {
        return OutlineAnalysis.holdsDomElements(field) || holdsUntypedElements(field);
    }

    private final JClass anyJAXBElement() {
        return this.reference(JAXBElement.class).narrow(this.codeModel().wildcard());
    }

    private final JClass anyList() {
        return this.reference(List.class).narrow(this.codeModel().wildcard());
    }

    private final JMethod contentEqualsOf(final ClassOutline clazz) {
        final var $existing = clazz.getImplClass().getMethod(contentEquals, new JType[] { this.reference(Object.class), this.reference(Object.class) });
        if ($existing != null) {
            return $existing;
        }
        final var dom = holdsDomElements(clazz);
        final var javadoc = CONTENT_EQUALS_JAVADOC.format(contentEquals) + (dom ? " " + CONTENT_EQUALS_DOM_JAVADOC.format(domEquals) : "");
        final var $method = this.contentHelperOf(clazz, contentEquals, boolean.class, 2, javadoc, CONTENT_EQUALS_RETURN.text(), CONTENT_EQUALS_COMMENT.format(contentEquals));
        final var $one = $method.params().get(0);
        final var $two = $method.params().get(1);
        final var $body = $method.body();
        $body._if($one.eq($two))._then()._return(TRUE);
        $body._if($one.eq($null).cor($two.eq($null)))._then()._return(FALSE);
        final var $JAXBElement = this.anyJAXBElement();
        final var $elements = $body._if($one._instanceof(this.reference(JAXBElement.class)).cand($two._instanceof(this.reference(JAXBElement.class))))._then();
        final var $a = $elements.decl(FINAL, $JAXBElement, "a", cast($JAXBElement, $one));
        final var $b = $elements.decl(FINAL, $JAXBElement, "b", cast($JAXBElement, $two));
        $elements._return($a.invoke("getName").invoke(equals).arg($b.invoke("getName"))
                             .cand($a.invoke("getDeclaredType").invoke(equals).arg($b.invoke("getDeclaredType")))
                             .cand($a.invoke("isNil").eq($b.invoke("isNil")))
                             .cand(invoke($method).arg($a.invoke("getValue")).arg($b.invoke("getValue"))));
        if (dom) {
            final var $Element = this.reference(Element.class);
            $body._if($one._instanceof($Element).cand($two._instanceof($Element)))._then()._return(invoke(this.domEqualsOf(clazz)).arg(cast($Element, $one)).arg(cast($Element, $two)));
        }
        final var $List = this.anyList();
        final var $lists = $body._if($one._instanceof(this.reference(List.class)).cand($two._instanceof(this.reference(List.class))))._then();
        final var $these = $lists.decl(FINAL, $List, "these", cast($List, $one));
        final var $those = $lists.decl(FINAL, $List, "those", cast($List, $two));
        $lists._if($these.invoke("size").ne($those.invoke("size")))._then()._return(FALSE);
        final var $Iterator = this.reference(Iterator.class).narrow(this.codeModel().wildcard());
        final var $i = $lists.decl(FINAL, $Iterator, "i", $these.invoke("iterator"));
        final var $j = $lists.decl(FINAL, $Iterator, "j", $those.invoke("iterator"));
        $lists._while($i.invoke("hasNext")).body()._if(not(invoke($method).arg($i.invoke("next")).arg($j.invoke("next"))))._then()._return(FALSE);
        $lists._return(TRUE);
        final var $bytes = this.codeModel().BYTE.array();
        $body._if($one._instanceof($bytes).cand($two._instanceof($bytes)))._then()
             ._return(this.reference(Arrays.class).staticInvoke(equals).arg(cast($bytes, $one)).arg(cast($bytes, $two)));
        $body._return($one.invoke(equals).arg($two));
        return $method;
    }

    private final JMethod contentHashCodeOf(final ClassOutline clazz) {
        final var $existing = clazz.getImplClass().getMethod(contentHashCode, new JType[] { this.reference(Object.class) });
        if ($existing != null) {
            return $existing;
        }
        final var dom = holdsDomElements(clazz);
        final var javadoc = CONTENT_HASHCODE_JAVADOC.format(contentEquals) + (dom ? " " + CONTENT_HASHCODE_DOM_JAVADOC.text() : "");
        final var $method = this.contentHelperOf(clazz, contentHashCode, int.class, 1, javadoc, CONTENT_HASHCODE_RETURN.text(), CONTENT_HASHCODE_COMMENT.format(contentHashCode));
        final var $value = $method.params().get(0);
        final var $body = $method.body();
        final var $int = this.codeModel().INT;
        $body._if($value.eq($null))._then()._return(lit(0));
        final var $JAXBElement = this.anyJAXBElement();
        final var $element = $body._if($value._instanceof(this.reference(JAXBElement.class)))._then();
        final var $e = $element.decl(FINAL, $JAXBElement, "element", cast($JAXBElement, $value));
        $element._return(this.reference(Arrays.class).staticInvoke("hashCode").arg(_new($int.array()).arg($e.invoke("getName").invoke(hashCode))
                                                                                                       .arg($e.invoke("getDeclaredType").invoke(hashCode))
                                                                                                       .arg(this.reference(Boolean.class).staticInvoke(hashCode).arg($e.invoke("isNil")))
                                                                                                       .arg(invoke($method).arg($e.invoke("getValue")))));
        if (dom) {
            final var $Element = this.reference(Element.class);
            final var $node = $body._if($value._instanceof($Element))._then();
            final var $n = $node.decl(FINAL, $Element, "element", cast($Element, $value));
            $node._return(this.reference(Arrays.class).staticInvoke("hashCode").arg(_new(this.reference(Object.class).array()).arg($n.invoke("getNamespaceURI"))
                                                                                                                        .arg($n.invoke("getLocalName"))
                                                                                                                        .arg($n.invoke("getTextContent"))));
        }
        final var $list = $body._if($value._instanceof(this.reference(List.class)))._then();
        final var $hash = $list.decl($int, "hash", lit(1));
        final var $loop = $list.forEach(this.reference(Object.class), "item", cast(this.anyList(), $value));
        $loop.body().assign($hash, lit(31).mul($hash).plus(invoke($method).arg($loop.var())));
        $list._return($hash);
        $body._if($value._instanceof(this.codeModel().BYTE.array()))._then()._return(this.reference(Arrays.class).staticInvoke(hashCode).arg(cast(this.codeModel().BYTE.array(), $value)));
        $body._return($value.invoke(hashCode));
        return $method;
    }

    private final JMethod contentToStringOf(final ClassOutline clazz) {
        final var $existing = clazz.getImplClass().getMethod(contentToString, new JType[] { this.reference(Object.class) });
        if ($existing != null) {
            return $existing;
        }
        final var dom = holdsDomElements(clazz);
        final var javadoc = CONTENT_TOSTRING_JAVADOC.text() + (dom ? " " + CONTENT_TOSTRING_DOM_JAVADOC.text() : "");
        final var $method = this.contentHelperOf(clazz, contentToString, String.class, 1, javadoc, CONTENT_TOSTRING_RETURN.text(), CONTENT_TOSTRING_COMMENT.format(contentToString));
        final var $value = $method.params().get(0);
        final var $body = $method.body();
        final var $JAXBElement = this.anyJAXBElement();
        final var $element = $body._if($value._instanceof(this.reference(JAXBElement.class)))._then();
        final var $e = $element.decl(FINAL, $JAXBElement, "element", cast($JAXBElement, $value));
        $element._return($e.invoke("getName").invoke("getLocalPart").plus(lit("=")).plus(cond($e.invoke("isNil"), lit("nil"), invoke($method).arg($e.invoke("getValue")))));
        if (dom) {
            final var $Element = this.reference(Element.class);
            final var $node = $body._if($value._instanceof($Element))._then();
            final var $n = $node.decl(FINAL, $Element, "element", cast($Element, $value));
            $node._return($n.invoke("getLocalName").plus(lit("=")).plus($n.invoke("getTextContent")));
        }
        final var $list = $body._if($value._instanceof(this.reference(List.class)))._then();
        final var $StringJoiner = this.reference(StringJoiner.class);
        final var $items = $list.decl(FINAL, $StringJoiner, "items", _new($StringJoiner).arg(", ").arg("[").arg("]"));
        final var $loop = $list.forEach(this.reference(Object.class), "item", cast(this.anyList(), $value));
        $loop.body().invoke($items, "add").arg(invoke($method).arg($loop.var()));
        $list._return($items.invoke(toString));
        final var $bytes = cast(this.codeModel().BYTE.array(), $value);
        $body._if($value._instanceof(this.codeModel().BYTE.array()))._then()
             ._return(this.reference(Arrays.class).staticInvoke(toString).arg($bytes));
        $body._return(this.reference(Objects.class).staticInvoke(toString).arg($value));
        return $method;
    }

    private final JMethod domEqualsOf(final ClassOutline clazz) {
        final var $Element = this.reference(Element.class);
        final var $existing = clazz.getImplClass().getMethod(domEquals, new JType[] { $Element, $Element });
        if ($existing != null) {
            return $existing;
        }
        final var $method = this.helperOf(clazz, domEquals, this.codeModel().BOOLEAN, DOM_EQUALS_JAVADOC.format(domAttributesOf, domChildrenOf, contentEquals),
                                          DOM_EQUALS_RETURN.text(), DOM_EQUALS_COMMENT.format(domEquals), $Element, DOM_ELEMENT_PARAM.text(), "one", "two");
        final var $one = $method.params().get(0);
        final var $two = $method.params().get(1);
        final var $Objects = this.reference(Objects.class);
        $method.body()._return($Objects.staticInvoke(equals).arg($one.invoke("getNamespaceURI")).arg($two.invoke("getNamespaceURI"))
                                       .cand($Objects.staticInvoke(equals).arg($one.invoke("getLocalName")).arg($two.invoke("getLocalName")))
                                       .cand(invoke(this.domAttributesOf(clazz)).arg($one).invoke(equals).arg(invoke(this.domAttributesOf(clazz)).arg($two)))
                                       .cand(invoke(this.contentEqualsOf(clazz)).arg(invoke(this.domChildrenOf(clazz)).arg($one)).arg(invoke(this.domChildrenOf(clazz)).arg($two))));
        return $method;
    }

    private final JMethod domAttributesOf(final ClassOutline clazz) {
        final var $Element = this.reference(Element.class);
        final var $existing = clazz.getImplClass().getMethod(domAttributesOf, new JType[] { $Element });
        if ($existing != null) {
            return $existing;
        }
        final var $QName = this.reference(QName.class);
        final var $String = this.reference(String.class);
        final var $Map = this.reference(Map.class).narrow($QName, $String);
        final var $method = this.helperOf(clazz, domAttributesOf, $Map, DOM_ATTRIBUTES_JAVADOC.text(), DOM_ATTRIBUTES_RETURN.text(), DOM_ATTRIBUTES_COMMENT.format(domAttributesOf),
                                          $Element, DOM_ELEMENT_PARAM.text(), "element");
        final var $element = $method.params().get(0);
        final var $body = $method.body();
        final var $attributes = $body.decl(FINAL, $Map, "attributes", _new(this.reference(HashMap.class).narrow(new JClass[0])));
        final var $all = $body.decl(FINAL, this.reference(NamedNodeMap.class), "all", $element.invoke("getAttributes"));
        final var $loop = $body._for();
        final var $i = $loop.init(this.codeModel().INT, "i", lit(0));
        $loop.test($i.lt($all.invoke("getLength")));
        $loop.update($i.incr());
        final var $Node = this.reference(Node.class);
        final var $attribute = $loop.body().decl(FINAL, $Node, "attribute", $all.invoke("item").arg($i));
        $loop.body()._if(not(this.reference(XMLConstants.class).staticRef("XMLNS_ATTRIBUTE_NS_URI").invoke(equals).arg($attribute.invoke("getNamespaceURI"))))._then()
             .invoke($attributes, "put").arg(_new($QName).arg($attribute.invoke("getNamespaceURI")).arg($attribute.invoke("getLocalName"))).arg($attribute.invoke("getNodeValue"));
        $body._return($attributes);
        return $method;
    }

    private final JMethod domChildrenOf(final ClassOutline clazz) {
        final var $Element = this.reference(Element.class);
        final var $existing = clazz.getImplClass().getMethod(domChildrenOf, new JType[] { $Element });
        if ($existing != null) {
            return $existing;
        }
        final var $List = this.reference(List.class).narrow(Object.class);
        final var $method = this.helperOf(clazz, domChildrenOf, $List, DOM_CHILDREN_JAVADOC.text(), DOM_CHILDREN_RETURN.text(), DOM_CHILDREN_COMMENT.format(domChildrenOf),
                                          $Element, DOM_ELEMENT_PARAM.text(), "element");
        final var $element = $method.params().get(0);
        final var $body = $method.body();
        final var $children = $body.decl(FINAL, $List, "children", _new(this.reference(ArrayList.class).narrow(new JClass[0])));
        final var $StringBuilder = this.reference(StringBuilder.class);
        final var $text = $body.decl(FINAL, $StringBuilder, "text", _new($StringBuilder));
        final var $nodes = $body.decl(FINAL, this.reference(NodeList.class), "nodes", $element.invoke("getChildNodes"));
        final var $loop = $body._for();
        final var $i = $loop.init(this.codeModel().INT, "i", lit(0));
        $loop.test($i.lt($nodes.invoke("getLength")));
        $loop.update($i.incr());
        final var $Node = this.reference(Node.class);
        final var $Text = this.reference(Text.class);
        final var $node = $loop.body().decl(FINAL, $Node, "node", $nodes.invoke("item").arg($i));
        final var $isText = $loop.body()._if($node._instanceof($Text));
        $isText._then().invoke($text, "append").arg(cast($Text, $node).invoke("getData"));
        final var $other = $isText._else();
        final var $flush = $other._if($text.invoke("length").gt(lit(0)))._then();
        $flush.invoke($children, "add").arg($text.invoke(toString));
        $flush.invoke($text, "setLength").arg(lit(0));
        $other.invoke($children, "add").arg($node);
        $body._if($text.invoke("length").gt(lit(0)))._then().invoke($children, "add").arg($text.invoke(toString));
        $body._return($children);
        return $method;
    }

}
