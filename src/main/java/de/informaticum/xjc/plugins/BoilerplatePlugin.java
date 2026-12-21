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
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_BINARY_IMPLNOTE;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_EQUALS_COMMENT;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_EQUALS_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_EQUALS_RETURN;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_GENERATED_IMPLNOTE;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_HASHCODE_COMMENT;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_HASHCODE_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_HASHCODE_RETURN;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_IMPLNOTE;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_TOSTRING_COMMENT;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_TOSTRING_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_TOSTRING_RETURN;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.CONTENT_VALUE_PARAM;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.EQUALS_COMMENT;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.EQUALS_IMPLNOTE;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.GENERATE_EQUALS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.GENERATE_HASHCODE_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.GENERATE_TOSTRING_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.HASHCODE_COMMENT;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.HASHCODE_IMPLNOTE;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.OPTION_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.TOSTRING_COMMENT;
import static de.informaticum.xjc.plugins.i18n.BoilerplatePluginMessages.TOSTRING_IMPLNOTE;
import static de.informaticum.xjc.util.CodeModelAnalysis.$null;
import static de.informaticum.xjc.util.CodeModelAnalysis.$super;
import static de.informaticum.xjc.util.CodeModelAnalysis.$this;
import static de.informaticum.xjc.util.CodeRetrofit.javadocSection;
import static de.informaticum.xjc.util.OutlineAnalysis.fullNameOf;
import static de.informaticum.xjc.util.OutlineAnalysis.generatedPropertiesOf;
import static de.informaticum.xjc.util.OutlineAnalysis.getMethod;
import static de.informaticum.xjc.util.OutlineAnalysis.holdsBinaryItems;
import static de.informaticum.xjc.util.OutlineAnalysis.isReferenceProperty;
import static java.lang.String.format;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.slf4j.LoggerFactory.getLogger;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.StringJoiner;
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

public final class BoilerplatePlugin
extends AdoptAnnotationsPlugin {

    private static final Logger LOG = getLogger(BoilerplatePlugin.class);
    protected static final String GENERATE_METHOD = "Generate method [{}#{}].";
    protected static final String SKIP_METHOD = "Skip creation of method [{}#{}] because {}.";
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

    private static final String OPTION_NAME = "informaticum-xjc-boilerplate";
    private static final CommandLineArgument GENERATE_EQUALS   = new CommandLineArgument("boilerplate-equals",   GENERATE_EQUALS_DESCRIPTION  .format(EQUALS_SIGNATURE,   "-boilerplate-hashCode"));
    private static final CommandLineArgument GENERATE_HASHCODE = new CommandLineArgument("boilerplate-hashCode", GENERATE_HASHCODE_DESCRIPTION.format(HASHCODE_SIGNATURE, "-boilerplate-equals"));
    private static final CommandLineArgument GENERATE_TOSTRING = new CommandLineArgument("boilerplate-toString", GENERATE_TOSTRING_DESCRIPTION.format(TOSTRING_SIGNATURE));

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
        return asList(GENERATE_EQUALS, GENERATE_HASHCODE, GENERATE_TOSTRING);
    }

    @Override
    public final boolean prepareRun() {
        GENERATE_EQUALS.activates(GENERATE_HASHCODE);
        GENERATE_HASHCODE.activates(GENERATE_EQUALS);
        return true;
    }

    @Override
    protected final boolean runClass(final ClassOutline clazz) {
        GENERATE_EQUALS  .doOnActivation(this::generateEquals,   clazz);
        GENERATE_HASHCODE.doOnActivation(this::generateHashCode, clazz);
        GENERATE_TOSTRING.doOnActivation(this::generateToString, clazz);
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
        assertThat($lookup).isNotPresent();
        LOG.info(GENERATE_METHOD, fullNameOf(clazz), EQUALS_SIGNATURE);
        final var $ImplClass = clazz.getImplClass();
        final var $equals = $ImplClass.method(PUBLIC, boolean.class, equals);
        final var $Object = this.reference(Object.class);
        final var $other = $equals.param(FINAL, $Object, "other");
        // 2/4: Annotate
        $equals.annotate(Override.class);
        this.hijackGeneratedAnnotation($ImplClass, $equals, BoilerplatePlugin.class, EQUALS_COMMENT.format($other.name()));
        // 3/4: Document
        javadocSection($equals).append(EQUALS_IMPLNOTE.format($other.name())); // No further method/@param Javadoc; will be inherited instead
        if (hasBinaryItems(clazz)) {
            javadocSection($equals).append(CONTENT_BINARY_IMPLNOTE.format(contentEquals, ", Object"));
        }
        if (hasReferenceProperties(clazz)) {
            javadocSection($equals).append(CONTENT_IMPLNOTE.format(contentEquals, ", Object"));
        }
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
        if (!properties.isEmpty()) {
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
                    assertThat($field.type().elementType().isPrimitive()).isFalse();
                    $comparisons.add($Arrays.staticInvoke("deepEquals").arg($this.ref($field)).arg($that.ref($field)));
                } else {
                    // invoke Objects#equals(Object,Object) in any other case
                    $comparisons.add($Objects.staticInvoke("equals").arg($this.ref($field)).arg($that.ref($field)));
                }
            }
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
        assertThat($lookup).isNotPresent();
        LOG.info(GENERATE_METHOD, fullNameOf(clazz), HASHCODE_SIGNATURE);
        final var $ImplClass = clazz.getImplClass();
        final var $hashCode = $ImplClass.method(PUBLIC, int.class, hashCode);
        // 2/4: Annotate
        $hashCode.annotate(Override.class);
        this.hijackGeneratedAnnotation($ImplClass, $hashCode, BoilerplatePlugin.class, HASHCODE_COMMENT.text());
        // 3/4: Document
        javadocSection($hashCode).append(HASHCODE_IMPLNOTE.text()); // No further method Javadoc; will be inherited instead
        if (hasBinaryItems(clazz)) {
            javadocSection($hashCode).append(CONTENT_BINARY_IMPLNOTE.format(contentHashCode, ""));
        }
        if (hasReferenceProperties(clazz)) {
            javadocSection($hashCode).append(CONTENT_IMPLNOTE.format(contentHashCode, ""));
        }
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
                assertThat($field.type().elementType().isPrimitive()).isFalse();
                $hashCodeArgs.arg($Arrays.staticInvoke("deepHashCode").arg($this.ref($field)));
            } else {
                // collect this non-primitive field as an argument for subsequent Arrays#hashCode(Object[]) in any other case
                $straightHashFields.arg($this.ref($field));
            }
        }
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
        assertThat($lookup).isNotPresent();
        LOG.info(GENERATE_METHOD, fullNameOf(clazz), TOSTRING_SIGNATURE);
        final var $ImplClass = clazz.getImplClass();
        final var $toString = $ImplClass.method(PUBLIC, String.class, toString);
        // 2/4: Annotate
        $toString.annotate(Override.class);
        this.hijackGeneratedAnnotation($ImplClass, $toString, BoilerplatePlugin.class, TOSTRING_COMMENT.text());
        // 3/4: Document
        javadocSection($toString).append(TOSTRING_IMPLNOTE.text()); // No further method Javadoc; will be inherited instead
        if (hasBinaryItems(clazz)) {
            javadocSection($toString).append(CONTENT_BINARY_IMPLNOTE.format(contentToString, ""));
        }
        if (hasReferenceProperties(clazz)) {
            javadocSection($toString).append(CONTENT_IMPLNOTE.format(contentToString, ""));
        }
        // 4/4: Implement
        final var $Arrays = this.reference(Arrays.class);
        final var $Objects = this.reference(Objects.class);
        final var $StringJoiner = this.reference(StringJoiner.class);
        var $pieces = _new($StringJoiner).arg(", ").arg($ImplClass.name() + "[").arg("]");
        for (final var property : generatedPropertiesOf(clazz).entrySet() /* TODO: Also consider constant fields */) {
            final var field = property.getKey();
            final var name = field.getPropertyInfo().getName(true);
            final var $field = property.getValue();
            if (isComparedByContent(field)) {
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
                assertThat($field.type().elementType().isPrimitive()).isFalse();
                $pieces = $pieces.invoke("add").arg(lit(name + ": ").plus($Arrays.staticInvoke("deepToString").arg($this.ref($field))));
            } else {
                // invoke Objects#toString(Object) in any other case
                $pieces = $pieces.invoke("add").arg(lit(name + ": ").plus($Objects.staticInvoke("toString").arg($this.ref($field))));
            }
        }
        if (clazz.getSuperClass() != null) {
            $pieces = $pieces.invoke("add").arg(lit("Super: ").plus($super.invoke(toString)));
        }
        $toString.body()._return($pieces.invoke(toString));
    }

    /**
     * Checks whether the values of the given field do not provide a suitable {@code equals(Object)} method on their own, either directly or as items of a list: A reference
     * property may contain {@link JAXBElement} values, and a list may contain binary data.
     */
    private static final boolean isComparedByContent(final FieldOutline field) {
        return isReferenceProperty(field) || holdsBinaryItems(field);
    }

    private static final boolean hasBinaryItems(final ClassOutline clazz) {
        return generatedPropertiesOf(clazz).keySet().stream().anyMatch(f -> !isReferenceProperty(f) && holdsBinaryItems(f));
    }

    private static final boolean hasReferenceProperties(final ClassOutline clazz) {
        return generatedPropertiesOf(clazz).keySet().stream().anyMatch(OutlineAnalysis::isReferenceProperty);
    }

    private final JMethod contentHelperOf(final ClassOutline clazz, final String name, final Class<?> returnType, final int parameters, final String javadoc,
                                          final String returnJavadoc, final String comment) {
        final var $ImplClass = clazz.getImplClass();
        final var $Object = this.reference(Object.class);
        LOG.info(GENERATE_METHOD, fullNameOf(clazz), format(parameters == 2 ? "#%s(Object, Object)" : "#%s(Object)", name));
        final var $method = $ImplClass.method(PRIVATE | STATIC, returnType, name);
        final var parameterNames = parameters == 2 ? List.of("one", "two") : List.of("value");
        for (final var parameterName : parameterNames) {
            $method.param(FINAL, $Object, parameterName);
            $method.javadoc().addParam(parameterName).append(CONTENT_VALUE_PARAM.text());
        }
        this.hijackGeneratedAnnotation($ImplClass, $method, BoilerplatePlugin.class, comment);
        $method.javadoc().append(javadoc);
        $method.javadoc().addReturn().append(returnJavadoc);
        javadocSection($method).append(CONTENT_GENERATED_IMPLNOTE.format(format(parameters == 2 ? "%s(Object, Object)" : "%s(Object)", name)));
        return $method;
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
        final var $method = this.contentHelperOf(clazz, contentEquals, boolean.class, 2, CONTENT_EQUALS_JAVADOC.format(contentEquals), CONTENT_EQUALS_RETURN.text(),
                                                 CONTENT_EQUALS_COMMENT.format(contentEquals));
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
        final var $method = this.contentHelperOf(clazz, contentHashCode, int.class, 1, CONTENT_HASHCODE_JAVADOC.format(contentEquals), CONTENT_HASHCODE_RETURN.text(),
                                                 CONTENT_HASHCODE_COMMENT.format(contentHashCode));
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
        final var $method = this.contentHelperOf(clazz, contentToString, String.class, 1, CONTENT_TOSTRING_JAVADOC.text(), CONTENT_TOSTRING_RETURN.text(),
                                                 CONTENT_TOSTRING_COMMENT.format(contentToString));
        final var $value = $method.params().get(0);
        final var $body = $method.body();
        final var $JAXBElement = this.anyJAXBElement();
        final var $element = $body._if($value._instanceof(this.reference(JAXBElement.class)))._then();
        final var $e = $element.decl(FINAL, $JAXBElement, "element", cast($JAXBElement, $value));
        $element._return($e.invoke("getName").invoke("getLocalPart").plus(lit("=")).plus(cond($e.invoke("isNil"), lit("nil"), invoke($method).arg($e.invoke("getValue")))));
        final var $list = $body._if($value._instanceof(this.reference(List.class)))._then();
        final var $StringJoiner = this.reference(StringJoiner.class);
        final var $items = $list.decl(FINAL, $StringJoiner, "items", _new($StringJoiner).arg(", ").arg("[").arg("]"));
        final var $loop = $list.forEach(this.reference(Object.class), "item", cast(this.anyList(), $value));
        $loop.body().invoke($items, "add").arg(invoke($method).arg($loop.var()));
        $list._return($items.invoke(toString));
        $body._if($value._instanceof(this.codeModel().BYTE.array()))._then()._return(this.reference(Arrays.class).staticInvoke(toString).arg(cast(this.codeModel().BYTE.array(), $value)));
        $body._return(this.reference(Objects.class).staticInvoke(toString).arg($value));
        return $method;
    }

}
