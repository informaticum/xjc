package de.informaticum.xjc.util;

import static com.sun.codemodel.JExpr._new;
import static com.sun.codemodel.JExpr.lit;
import static com.sun.codemodel.JJavaName.isJavaIdentifier;
import static de.informaticum.xjc.util.Assertions.assertFalse;
import static de.informaticum.xjc.util.Assertions.assertPresent;
import static de.informaticum.xjc.util.Assertions.assertTrue;
import static de.informaticum.xjc.util.Assertions.assertVoidMethod;
import static de.informaticum.xjc.util.Assertions.fail;
import static de.informaticum.xjc.util.CodeModelAnalysis.deoptionalisedTypeFor;
import static de.informaticum.xjc.util.CodeModelAnalysis.emptyImmutableInstanceOf;
import static de.informaticum.xjc.util.CodeModelAnalysis.emptyModifiableInstanceOf;
import static de.informaticum.xjc.util.Lenience.LENIENT;
import static de.informaticum.xjc.util.Lenience.LENIENT_BREAKPOINT_MESSAGE;
import static de.informaticum.xjc.util.ReflectionUtil.readInternalField;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;
import static org.slf4j.LoggerFactory.getLogger;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import javax.xml.namespace.QName;
import com.sun.codemodel.JCommentPart;
import com.sun.codemodel.JClass;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JExpression;
import com.sun.codemodel.JFieldVar;
import com.sun.codemodel.JJavaName;
import com.sun.codemodel.JMethod;
import com.sun.codemodel.JMod;
import com.sun.codemodel.JType;
import com.sun.codemodel.JVar;
import com.sun.tools.xjc.generator.bean.field.IsSetField;
import com.sun.tools.xjc.generator.bean.field.IsSetFieldRenderer;
import com.sun.tools.xjc.generator.bean.field.UntypedListFieldRenderer;
import com.sun.tools.xjc.model.CAttributePropertyInfo;
import com.sun.tools.xjc.model.CBuiltinLeafInfo;
import com.sun.tools.xjc.model.CElementInfo;
import com.sun.tools.xjc.model.CElementPropertyInfo;
import com.sun.tools.xjc.model.CPropertyInfo;
import com.sun.tools.xjc.model.CReferencePropertyInfo;
import com.sun.tools.xjc.model.CValuePropertyInfo;
import com.sun.tools.xjc.model.nav.NClass;
import com.sun.tools.xjc.outline.Aspect;
import com.sun.tools.xjc.outline.ClassOutline;
import com.sun.tools.xjc.outline.CustomizableOutline;
import com.sun.tools.xjc.outline.FieldOutline;
import com.sun.tools.xjc.outline.Outline;
import com.sun.tools.xjc.outline.PackageOutline;
import com.sun.tools.xjc.reader.xmlschema.bindinfo.BindInfo;
import com.sun.xml.xsom.XSAnnotation;
import com.sun.xml.xsom.XSAttributeUse;
import com.sun.xml.xsom.XSComponent;
import javax.xml.bind.annotation.W3CDomHandler;
import com.sun.xml.xsom.XSParticle;
import org.slf4j.Logger;
import com.sun.xml.bind.v2.model.core.ID;

/**
 * Util class (technically a non-instantiable enum container) to provide some helper functions according to {@code com.sun.tools.xjc.outline.*} types.
 */
public enum OutlineAnalysis {
    ;

    private static final Logger LOG = getLogger(OutlineAnalysis.class);
    private static final String OMITTED_DEFAULT_VALUE = "The XSD default value of [{}#{}] has no Java representation (type [{}]); as XJC does, it is omitted.";
    private static final Pattern PREFORMATTED = Pattern.compile("\n<pre>\n.*?\n</pre>\n", Pattern.DOTALL);

    /**
     * Whether XJC itself escapes {@link CPropertyInfo#javadoc} when writing the Javadoc. This applies to XJC 4 (which also adopts the documentation of the declarations on its
     * own), but not to its predecessors. It is recognised by the method the code model offers for that purpose.
     */
    static final boolean XJC_ESCAPES_DOCUMENTATION = stream(JCommentPart.class.getMethods()).anyMatch(m -> "appendXML".equals(m.getName()));

    private static final String UNKNOWN_PROPERTY_KIND = "Unexpectedly, the property [{}#{}] is of unknown kind [{}]!";
    private static final String UNEXPECTED_DOM_HANDLER = "Unexpectedly, the wildcard property [{}] is processed by DOM handler [{}] instead of [{}]!";

    /**
     * Returns the fully-qualified name of the given {@linkplain PackageOutline package}.
     *
     * @param pakkage
     *            the requested package
     * @return the fully-qualified name of the given package
     */
    public static final String fullNameOf(final PackageOutline pakkage) {
        return pakkage._package().name();
    }

    /**
     * Returns the fully-qualified name of the given {@linkplain CustomizableOutline type}.
     *
     * @param type
     *            the requested type
     * @return the fully-qualified name of the given type
     */
    public static final String fullNameOf(final CustomizableOutline type) {
        return type.getImplClass().fullName();
    }

    /**
     * Returns the fully-qualified Javadoc name of the given {@linkplain CustomizableOutline type}. Nested classes will be written as {@code de.package.OuterClass.NestedClass},
     * generic types (e.g., {@code java.util.Collection<String>}) will be erased (e.g., {@code java.util.Collection}).
     *
     * @param type
     *            the requested type
     * @return the fully-qualified Javadoc name of the given type
     */
    public static final String javadocNameOf(final CustomizableOutline type) {
        return CodeModelAnalysis.javadocNameOf(type.getImplClass());
    }

    /**
     * Returns the {@linkplain Outline outline} the given {@linkplain FieldOutline field} belongs to.
     *
     * @param field
     *            the requested field
     * @return the outline the given field belongs to
     */
    public static final Outline outlineOf(final FieldOutline field) {
        return field.parent().parent();
    }

    /**
     * Returns {@code true} iff this field is required (a.k.a. mandatory).
     *
     * @param field
     *            the field to analyse
     * @return {@code true} if this field is required; {@code false} otherwise
     * @see #isOptional(FieldOutline)
     */
    public static final boolean isRequired(final FieldOutline field) {
        final var property = field.getPropertyInfo();
        if (property instanceof CElementPropertyInfo) {
            // case (1/4): CElementPropertyInfo extends CPropertyInfo
            return ((CElementPropertyInfo) property).isRequired();
        } else if (property instanceof CReferencePropertyInfo) {
            // case (2/4): CReferencePropertyInfo extends CPropertyInfo
            return ((CReferencePropertyInfo) property).isRequired();
        } else if (property instanceof CAttributePropertyInfo) {
            // case (3/4): CAttributePropertyInfo extends CSingleTypePropertyInfo extends CPropertyInfo
            return ((CAttributePropertyInfo) property).isRequired();
        } else if (property instanceof CValuePropertyInfo) {
            // case (4/4): CValuePropertyInfo extends CSingleTypePropertyInfo extends CPropertyInfo
            // There is no "#isRequired()" for "CValuePropertyInfo", so this does not work:
            // return ((CValuePropertyInfo) property).isRequired();
            return false;
        } else {
            // Unreachable for XJC itself: The four kinds above are (at the moment) the only (final) sub-classes of CPropertyInfo created by XJC.
            LOG.error(UNKNOWN_PROPERTY_KIND, fullNameOf(field.parent()), property.getName(false), property.getClass().getName());
            if (!LENIENT) {
                fail(LENIENT_BREAKPOINT_MESSAGE);
            }
            return false;
        }
    }

    /**
     * Returns {@code true} iff this field is optional (a.k.a. not required/not mandatory).
     *
     * @param field
     *            the field to analyse
     * @return {@code true} if this field is optional; {@code false} otherwise
     * @see #isRequired(FieldOutline)
     */
    public static final boolean isOptional(final FieldOutline field) {
        return !isRequired(field);
    }

    /**
     * @see #eagerCollectionClassOf(FieldOutline)
     */
    /*pkg*/ static final String CORE_FIELD = "core";

    /**
     * The name XJC specifies for the field of an attribute wildcard (see {@code com.sun.tools.xjc.generator.bean.BeanGenerator#generateAttributeWildcard}).
     *
     * @see #attributeWildcardOf(ClassOutline)
     */
    private static final String OTHER_ATTRIBUTES = "otherAttributes";

    /**
     * @see #eagerCollectionClassOf(FieldOutline)
     */
    /*pkg*/ static final String CORE_LIST_FIELD = "coreList";

    /**
     * The collection class that XJC instantiates lazily (i.e., within the getter); XJC instantiates any other collection class eagerly (i.e., at the field's declaration).
     *
     * @see #eagerCollectionClassOf(FieldOutline)
     * @see com.sun.tools.xjc.generator.bean.field.UntypedListField
     */
    /*pkg*/ static final String LAZILY_INSTANTIATED_COLLECTION_CLASS = "java.util.ArrayList";

    /**
     * Returns the collection class that XJC instantiates eagerly (i.e., at the field's declaration, e.g., {@code protected List<String> values = new Vector<String>();}) for this
     * field. XJC does so for each collection class that is configured by the global binding customisation (or the property customisation) {@code collectionType} other than
     * {@value #LAZILY_INSTANTIATED_COLLECTION_CLASS} (and other than {@code indexed}). This is the only way to learn the configured collection class: XJC keeps it within the
     * field renderer of the property (possibly wrapped by an {@link IsSetFieldRenderer}), which is read reflectively.
     *
     * @param field
     *            the field to analyse
     * @return an {@link Optional} holding the eagerly instantiated collection class (e.g., {@code java.util.Vector}); the {@linkplain Optional#empty() empty Optional} if XJC
     *         does not instantiate this field eagerly
     */
    public static final Optional<JClass> eagerCollectionClassOf(final FieldOutline field) {
        var renderer = field.getPropertyInfo().realization;
        if (renderer instanceof IsSetFieldRenderer) {
            renderer = readInternalField(IsSetFieldRenderer.class, CORE_FIELD, renderer);
        }
        if (renderer instanceof UntypedListFieldRenderer) {
            final JClass $coreList = readInternalField(UntypedListFieldRenderer.class, CORE_LIST_FIELD, renderer);
            if (!LAZILY_INSTANTIATED_COLLECTION_CLASS.equals($coreList.fullName())) {
                return Optional.of($coreList);
            }
        }
        return Optional.empty();
    }

    /**
     * Returns the code to create a modifiable empty collection instance for the given collection field, i.e., an instance of the
     * {@linkplain #eagerCollectionClassOf(FieldOutline) collection class configured for XJC} (e.g., {@code new Vector<>()}) if any, or an instance of the
     * {@linkplain CodeModelAnalysis#emptyModifiableInstanceOf(JType) default collection class} (e.g., {@code new ArrayList<>()}) otherwise.
     *
     * @param field
     *            the collection field to analyse
     * @return the code to create a modifiable empty collection instance for the given field
     */
    public static final JExpression emptyModifiableCollectionFor(final FieldOutline field) {
        return eagerCollectionClassOf(field).<JExpression>map($coreList -> _new($coreList.narrow(new JClass[0]))).orElseGet(() -> emptyModifiableInstanceOf(field.getRawType()));
    }

    /**
     * Returns the user-specified implementation classes (JAXB class customisation {@code <jaxb:class implClass="…"/>}) that extend the given class, either directly (the given
     * class is the generated class of a type with such customisation) or indirectly (the given class is a generated super-class of such a type). Such a user-specified class is
     * an explicit specification of the user, and so the plug-ins must not hinder its use, e.g., by final or private members or removed methods of the classes it extends (see
     * the design decision D-54).
     *
     * @param clazz
     *            the class to analyse
     * @return the user-specified implementation classes extending the given class; an empty list if there is none
     * @see com.sun.tools.xjc.model.CClassInfo#getUserSpecifiedImplClass()
     * @see ClassOutline#implRef
     */
    public static final List<JClass> userClassesExtending(final ClassOutline clazz) {
        final var userClasses = new ArrayList<JClass>();
        for (final var candidate : clazz.parent().getClasses()) {
            if (candidate.target.getUserSpecifiedImplClass() != null) {
                for (var current = candidate; current != null; current = current.getSuperClass()) {
                    if (current == clazz) {
                        userClasses.add(candidate.implRef);
                        break;
                    }
                }
            }
        }
        return userClasses;
    }

    /**
     * Returns {@code true} iff XJC has generated a separate interface for the given class, i.e., with the global binding customisation {@code generateValueClass="false"}
     * (code generation strategy {@code INTF_AND_IMPL}): Then, {@link ClassOutline#ref} is the interface (e.g., {@code Order}) and {@link ClassOutline#implClass} is the
     * implementation class (e.g., {@code OrderImpl}). The interface is the API the users work with (the object factory hands it out); thus, each change of the implementation
     * class' API must be applied to the interface, too (see the design decision D-55).
     *
     * @param clazz
     *            the class to analyse
     * @return {@code true} if XJC has generated a separate interface for the given class; {@code false} otherwise
     */
    public static final boolean hasSeparateInterface(final ClassOutline clazz) {
        return clazz.ref != clazz.implClass;
    }

    /**
     * Returns the factory method of the object factory next to the {@linkplain #hasSeparateInterface(ClassOutline) separate interface} of the given class, i.e., the one that hands
     * out the interface (e.g., {@code public Order createOrder() { return new OrderImpl(); }}). XJC generates it in addition to the equally named factory method of the object
     * factory next to the implementation class ({@link PackageOutline#objectFactory()}). Since both packages differ, it only has access to public constructors.
     *
     * @param clazz
     *            the class to analyse
     * @return an {@link Optional} holding the factory method; the {@linkplain Optional#empty() empty Optional} if there is no separate interface, if the class is abstract, or if a
     *         user-specified implementation class is instantiated instead
     */
    public static final Optional<JMethod> interfaceFactoryMethodOf(final ClassOutline clazz) {
        if (!hasSeparateInterface(clazz) || clazz.implRef != clazz.implClass) {
            return Optional.empty();
        }
        return Optional.ofNullable(clazz._package()._package()._getClass(clazz._package().objectFactory().name())).flatMap($f -> CodeModelAnalysis.getMethod($f, guessFactoryName(clazz)));
    }

    /**
     * Returns {@code true} iff the given type refers to an implementation class that has a {@linkplain #hasSeparateInterface(ClassOutline) separate interface} (e.g.,
     * {@code OrderImpl}, {@code List<? extends OrderImpl>}, or the nested {@code OrderImpl.Builder}). Such a type does not belong to the API of an interface.
     *
     * @param outline
     *            the outline to analyse
     * @param $type
     *            the type to analyse
     * @return {@code true} if the given type refers to an implementation class with a separate interface; {@code false} otherwise
     */
    public static final boolean isImplementationType(final Outline outline, final JType $type) {
        final var name = $type.fullName();
        return outline.getClasses().stream().filter(OutlineAnalysis::hasSeparateInterface)
                      .anyMatch(c -> Pattern.compile("(?<![\\w.$])" + Pattern.quote(c.implClass.fullName()) + "(?![\\w$])").matcher(name).find());
    }

    /**
     * Removes the method of the given class' {@linkplain #hasSeparateInterface(ClassOutline) separate interface} (if any) that corresponds to the given method of the
     * implementation class (same name and parameter types).
     *
     * @param clazz
     *            the class whose method has been removed
     * @param $method
     *            the removed method of the implementation class
     */
    public static final void removeAtInterface(final ClassOutline clazz, final JMethod $method) {
        if (hasSeparateInterface(clazz)) {
            interfaceMethodOf(clazz, $method).ifPresent($declaration -> {
                LOG.info("Remove method [{}#{}] of the interface according to its implementation class.", clazz.ref.fullName(), $declaration.name());
                clazz.ref.methods().remove($declaration);
            });
        }
    }

    /**
     * Sets the return type of the method of the given class' {@linkplain #hasSeparateInterface(ClassOutline) separate interface} (if any) that corresponds to the given
     * method of the implementation class (same name and parameter types) onto the given method's return type.
     *
     * @param clazz
     *            the class whose method has been refactored
     * @param $method
     *            the refactored method of the implementation class
     */
    public static final void retypeAtInterface(final ClassOutline clazz, final JMethod $method) {
        if (hasSeparateInterface(clazz)) {
            interfaceMethodOf(clazz, $method).ifPresent($declaration -> {
                LOG.info("Set return type of method [{}#{}] of the interface to [{}] according to its implementation class.", clazz.ref.fullName(), $declaration.name(),
                         $method.type().fullName());
                $declaration.type($method.type());
            });
        }
    }

    /**
     * Declares the given method of the implementation class at the given class' {@linkplain #hasSeparateInterface(ClassOutline) separate interface} (if any), with the given
     * return type (e.g., the interface instead of the implementation class), unless the signature refers to an {@linkplain #isImplementationType(Outline, JType)
     * implementation type}: Such a method remains at the implementation class only. (The declaration gets no Javadoc, since the Javadoc of the implementation class' method
     * may refer to implementation types.)
     *
     * @param clazz
     *            the class whose method has been generated
     * @param $method
     *            the generated method of the implementation class
     * @param $returnType
     *            the return type of the declaration at the interface
     * @return an {@link Optional} holding the declaration at the interface; the {@linkplain Optional#empty() empty Optional} if there is no separate interface or if the
     *         signature refers to an implementation type
     */
    public static final Optional<JMethod> declareAtInterface(final ClassOutline clazz, final JMethod $method, final JType $returnType) {
        if (!hasSeparateInterface(clazz)) {
            return Optional.empty();
        }
        final var outline = clazz.parent();
        if (isImplementationType(outline, $returnType) || $method.params().stream().anyMatch($p -> isImplementationType(outline, $p.type()))) {
            LOG.info("Skip declaration of method [{}#{}] at the interface, since its signature refers to an implementation type.", clazz.ref.fullName(), $method.name());
            return Optional.empty();
        }
        final var $existing = interfaceMethodOf(clazz, $method);
        if ($existing.isPresent()) {
            return $existing;
        }
        LOG.info("Declare method [{}#{}] at the interface according to its implementation class.", clazz.ref.fullName(), $method.name());
        final var $declaration = clazz.ref.method(JMod.NONE, $returnType, $method.name());
        for (final var $param : $method.params()) {
            $declaration.param($param.type(), $param.name());
        }
        return Optional.of($declaration);
    }

    private static final Optional<JMethod> interfaceMethodOf(final ClassOutline clazz, final JMethod $method) {
        final var paramTypes = stream($method.listParamTypes()).map(JType::fullName).collect(toList());
        return clazz.ref.methods().stream()
                        .filter($m -> $m.name().equals($method.name()) && stream($m.listParamTypes()).map(JType::fullName).collect(toList()).equals(paramTypes))
                        .findFirst();
    }

    /**
     * Returns {@code true} iff this field is an indexed property, i.e., a collection property that XJC maps onto an array (global binding customisation
     * {@code collectionType="indexed"}) instead of a {@link java.util.List}. XJC generates its own indexed getter and setter methods for such properties, which already copy the
     * array and never return {@code null}.
     *
     * @param field
     *            the field to analyse
     * @return {@code true} if this field is an indexed property; {@code false} otherwise
     */
    public static final boolean isIndexed(final FieldOutline field) {
        return field.getPropertyInfo().isCollection() && field.getRawType().isArray();
    }

    /**
     * Returns the types the getter and setter methods generated by XJC may use for the given field, i.e., the type of the declared Java field and, if different, the exposed
     * type of the property ({@link FieldOutline#getRawType()}). Both differ if XJC stores an implementation class but exposes another type, i.e., with the global binding
     * customisation {@code generateValueClass="false"} (e.g., field {@code CustomerImpl customer}, but {@code Customer getCustomer()} and {@code setCustomer(Customer value)})
     * and with the class customisation {@code <jaxb:class implClass="…"/>} (e.g., field {@code MyCustomerImpl customer}, accessors as before).
     *
     * @param field
     *            the field outline to analyse
     * @param $field
     *            the according declared Java field
     * @return the type of the declared Java field, followed by the exposed type of the property if different
     */
    public static final List<JType> accessorTypesOf(final FieldOutline field, final JFieldVar $field) {
        final var $exposed = field.getRawType();
        return $exposed.equals($field.type()) ? List.of($field.type()) : List.of($field.type(), $exposed);
    }

    /**
     * Returns {@code true} iff this field is a reference property, i.e., XJC models it by a {@link CReferencePropertyInfo} (annotated with {@code @XmlElementRef},
     * {@code @XmlElementRefs}, {@code @XmlMixed}, or {@code @XmlAnyElement}). Only such a field may hold {@link javax.xml.bind.JAXBElement} values, either as a single value
     * (e.g., an optional nillable element, an element reference, or a substitution group) or as items of a list (e.g., a repeated choice of elements of the same type, mixed
     * content, or a lax wildcard).
     *
     * @param field
     *            the field to analyse
     * @return {@code true} if this field is a reference property; {@code false} otherwise
     */
    public static final boolean isReferenceProperty(final FieldOutline field) {
        return field.getPropertyInfo() instanceof CReferencePropertyInfo;
    }

    /**
     * Returns {@code true} iff this field is a list that may contain binary data ({@code byte[]}, the only array type XJC uses for the items of a list), i.e., a repeated element
     * of type {@code xs:base64Binary} or {@code xs:hexBinary}, or a repeated choice of several elements with at least one of them.
     *
     * @param field
     *            the field to analyse
     * @return {@code true} if this field is a list that may contain binary data; {@code false} otherwise
     */
    public static final boolean holdsBinaryItems(final FieldOutline field) {
        final var property = field.getPropertyInfo();
        if (!property.isCollection() || isIndexed(field)) {
            return false;
        }
        final var $bytes = outlineOf(field).getCodeModel().BYTE.array();
        return field.getRawType().boxify().getTypeParameters().stream().anyMatch($bytes::equals)
            || property.ref().stream().anyMatch(type -> $bytes.equals(type.toType(outlineOf(field), Aspect.EXPOSED)));
    }

    /**
     * Returns the name of the element this field is mapped onto if the element has no type (i.e., {@code xs:anyType}) and so may be empty. XJC maps such an element onto a field of
     * type {@link Object}.
     *
     * @param field
     *            the field to analyse
     * @return an {@link Optional} holding the name of the untyped element; the {@linkplain Optional#empty() empty Optional} if the field is mapped onto anything else
     */
    public static final Optional<QName> untypedElementNameOf(final FieldOutline field) {
        final var property = field.getPropertyInfo();
        if (!(property instanceof CElementPropertyInfo) || property.isCollection() || !(property.getSchemaComponent() instanceof XSParticle)) {
            return Optional.empty();
        }
        final var term = ((XSParticle) property.getSchemaComponent()).getTerm();
        final var types = ((CElementPropertyInfo) property).getTypes();
        final var untyped = term.isElementDecl() && term.asElementDecl().getType() == term.asElementDecl().getType().getBaseType(); // only xs:anyType is its own base type
        return untyped && types.size() == 1 && !types.get(0).isNillable() ? Optional.of(types.get(0).getTagName()) : Optional.empty();
    }

    /**
     * Returns {@code true} iff this field is a wildcard property ({@code xs:any}) whose DOM content consists of {@link org.w3c.dom.Element}s. XJC types the DOM content of each
     * wildcard as {@link org.w3c.dom.Element} ({@link com.sun.tools.xjc.model.CWildcardTypeInfo}), and JAXB creates it by the property's DOM handler, which XJC always sets to
     * {@link W3CDomHandler}. Since this is the only case occurring in practice, it is assumed and secured: Any other DOM handler is unexpected (a lenient breakpoint); in lenient
     * mode, such a field is not considered to hold DOM elements.
     *
     * @param field
     *            the field to analyse
     * @return {@code true} if this field is a wildcard property holding DOM elements; {@code false} otherwise
     */
    public static final boolean holdsDomElements(final FieldOutline field) {
        if (!(field.getPropertyInfo() instanceof CReferencePropertyInfo)) {
            return false;
        }
        final var property = (CReferencePropertyInfo) field.getPropertyInfo();
        return property.getWildcard() != null && isW3CDomHandler(fullNameOf(field.parent()) + "#" + property.getName(false), property.getDOMHandler());
    }

    /**
     * Returns {@code true} iff this field may hold the content of an element without a type (i.e., {@code xs:anyType}, or {@code xs:anySimpleType}), either as a single value, as
     * value of a {@link javax.xml.bind.JAXBElement}, or as items of a list. XJC maps such an element onto {@link Object}, and JAXB unmarshals its content as
     * {@link org.w3c.dom.Element} (unless the document names another type by {@code xsi:type}). A reference ({@code xs:IDREF}) is mapped onto {@link Object}, too, but it holds the
     * referenced instance; an adapter ({@code javaType}) replaces the DOM element by an instance of its own type. Thus, neither of them is considered here.
     *
     * @param field
     *            the field to analyse
     * @return {@code true} if this field may hold the content of an element without a type; {@code false} otherwise
     */
    public static final boolean holdsUntypedElements(final FieldOutline field) {
        final var property = field.getPropertyInfo();
        if (property instanceof CReferencePropertyInfo) {
            return property.ref().stream().filter(CElementInfo.class::isInstance).map(e -> ((CElementInfo) e).getProperty()).anyMatch(OutlineAnalysis::isUntyped);
        }
        return property instanceof CElementPropertyInfo && isUntyped((CElementPropertyInfo) property);
    }

    private static final boolean isUntyped(final CElementPropertyInfo property) {
        return property.id() != ID.IDREF && property.getAdapter() == null && property.ref().contains(CBuiltinLeafInfo.ANYTYPE);
    }

    static final boolean isW3CDomHandler(final String propertyName, final NClass handler) {
        final var expected = W3CDomHandler.class.getName();
        if (handler != null && expected.equals(handler.fullName())) {
            return true;
        }
        LOG.error(UNEXPECTED_DOM_HANDLER, propertyName, handler == null ? null : handler.fullName(), expected);
        if (!LENIENT) {
            fail(LENIENT_BREAKPOINT_MESSAGE);
        }
        return false;
    }

    /**
     * Returns {@code true} iff XJC has rendered this field due to the global binding customisation {@code generateIsSetMethod="true"}, i.e., as an {@link IsSetField}. For such a
     * field, XJC generates an {@code isSetXyz()} method and possibly an {@code unsetXyz()} method (for collections and for optional attributes of a type with a primitive Java
     * counterpart). In the latter case, the field keeps its wrapper type (e.g., {@link Long}) whereas the getter and setter use the primitive type (e.g., {@code long}).
     *
     * @param field
     *            the field to analyse
     * @return {@code true} if XJC has rendered this field as an {@link IsSetField}; {@code false} otherwise
     */
    public static final boolean isIsSetField(final FieldOutline field) {
        return field instanceof IsSetField;
    }

    /* Do not (!) assign the following values. Instead, let Java do the initialisation. */
    /* In result, each field's value will be defaulted as specified by the JLS.         */
    /* --> https://docs.oracle.com/javase/tutorial/java/nutsandbolts/datatypes.html     */
    private static boolean DEFAULT_BOOLEAN; /* no assignment, defaulted by Java instead */
    private static byte    DEFAULT_BYTE   ; /* no assignment, defaulted by Java instead */
    private static char    DEFAULT_CHAR   ; /* no assignment, defaulted by Java instead */
    private static double  DEFAULT_DOUBLE ; /* no assignment, defaulted by Java instead */
    private static float   DEFAULT_FLOAT  ; /* no assignment, defaulted by Java instead */
    private static int     DEFAULT_INT    ; /* no assignment, defaulted by Java instead */
    private static long    DEFAULT_LONG   ; /* no assignment, defaulted by Java instead */
    private static short   DEFAULT_SHORT  ; /* no assignment, defaulted by Java instead */

    /**
     * Returns the default value for the given field if such a value exists. In detail, this means (in order):
     * <dl>
     * <dt>for any field with a given lexical value</dt>
     * <dd>{@linkplain com.sun.tools.xjc.model.CDefaultValue#compute(com.sun.tools.xjc.outline.Outline) the according Java expression} is chosen if it can be computed (otherwise,
     * as XJC does, the XSD default value is omitted with a warning, and the following cases apply),</dd>
     * <dt>for any primitive type</dt>
     * <dd><a href="https://docs.oracle.com/javase/tutorial/java/nutsandbolts/datatypes.html">the according Java default value</a> is chosen,</dd>
     * <dt>for any collection type (but not for {@linkplain #isIndexed(FieldOutline) indexed properties})</dt>
     * <dd>if requested (see parameter {@code initCollections}), the according {@linkplain de.informaticum.xjc.util.CodeModelAnalysis#emptyModifiableInstanceOf(JType) modifiable}
     * (of the {@linkplain #eagerCollectionClassOf(FieldOutline) collection class configured for XJC}, if any)
     * or {@linkplain de.informaticum.xjc.util.CodeModelAnalysis#emptyImmutableInstanceOf(JType) unmodifiable} empty instance will be chosen (see parameter
     * {@code unmodifiableCollections}),</dd>
     * <dt>in any other case</dt>
     * <dd>the {@linkplain Optional#empty() empty Optional} is returned.</dd>
     * </dl>
     *
     * @param field
     *            the field to analyse
     * @param initCollections
     *            whether to initialise collections or not
     * @param unmodifiableCollections
     *            if collections are initialised this specifies whether to return an unmodifiable or a modifiable collection
     * @return an {@link Optional} holding the default value for the given field if such a value exists; the {@linkplain Optional#empty() empty Optional} otherwise
     * @see <a href="https://docs.oracle.com/javase/tutorial/java/nutsandbolts/datatypes.html">The Java™ Tutorials :: Primitive Data Types</a>
     */
    public static final Optional<JExpression> defaultExpressionFor(final FieldOutline field, final boolean initCollections, final boolean unmodifiableCollections) {
        final var outline = outlineOf(field);
        final var $model = outline.getCodeModel();
        final var property = field.getPropertyInfo();
        if (property.defaultValue != null) {
            assertFalse(property.isCollection(), () -> "The collection property [" + fullNameOf(field.parent()) + "#" + property.getName(false) + "] must not have any default value.");
            final var $default = property.defaultValue.compute(outline);
            if ($default != null) {
                return Optional.of($default);
            } else {
                // XJC cannot represent some XSD default values in Java: CDefaultValue#compute(Outline) yields null for the types without constants (NoConstantBuiltin
                // within CBuiltinLeafInfo, e.g., XMLGregorianCalendar for xs:dateTime and Duration for xs:duration). XJC itself omits such a default (see SingleField),
                // so the plug-ins do the same: The field is treated as a field without XSD default value.
                LOG.warn(OMITTED_DEFAULT_VALUE, fullNameOf(field.parent()), property.getName(false), field.getRawType().fullName());
            }
        }
        final var $raw = field.getRawType();
        // TODO: Checken, ob es einen Fall gibt, wo einem Non-Primitive-Boolean (etc.) ein false zugewiesen wird, ohne
        //       dass ein Default-Wert existiert. Das darf nicht passieren. Ein "Boolean" ist initial "null".
        //       (Vgl. com.sun.tools.xjc.model.CBuiltinLeafInfo#BOOLEAN_ZERO_OR_ONE oder
        //       com.sun.tools.xjc.runtime.ZeroOneBooleanAdapter)
        // TODO: Consider property.isUnboxable()? What to do in that case?
        // TODO: Consider property.isOptionalPrimitive()? What to do in that case?
        if      ($raw.equals($model.BOOLEAN)) { return Optional.of(lit(DEFAULT_BOOLEAN)); }
        else if ($raw.equals($model.BYTE   )) { return Optional.of(lit(DEFAULT_BYTE   )); }
        else if ($raw.equals($model.CHAR   )) { return Optional.of(lit(DEFAULT_CHAR   )); }
        else if ($raw.equals($model.DOUBLE )) { return Optional.of(lit(DEFAULT_DOUBLE )); }
        else if ($raw.equals($model.FLOAT  )) { return Optional.of(lit(DEFAULT_FLOAT  )); }
        else if ($raw.equals($model.INT    )) { return Optional.of(lit(DEFAULT_INT    )); }
        else if ($raw.equals($model.LONG   )) { return Optional.of(lit(DEFAULT_LONG   )); }
        else if ($raw.equals($model.SHORT  )) { return Optional.of(lit(DEFAULT_SHORT  )); }
        else if (property.isCollection() && !isIndexed(field) && initCollections) {
            if (unmodifiableCollections) {
                return Optional.of(emptyImmutableInstanceOf($raw));
            } else {
                // respect the collection class configured for XJC (e.g., java.util.Vector), if any
                return Optional.of(emptyModifiableCollectionFor(field));
            }
        } else {
            return Optional.empty();
        }
    }

    /**
     * The prefix of the factory methods of the object factories.
     *
     * @see #guessFactoryName(ClassOutline)
     * @see com.sun.tools.xjc.generator.bean.ObjectFactoryGeneratorImpl#populate(com.sun.tools.xjc.model.CElementInfo, com.sun.tools.xjc.outline.Aspect,
     *      com.sun.tools.xjc.outline.Aspect)
     * @see com.sun.tools.xjc.generator.bean.ObjectFactoryGeneratorImpl#populate(com.sun.tools.xjc.generator.bean.ClassOutlineImpl, com.sun.codemodel.JClass)
     */
    public static final String CREATE = "create";

    /**
     * The simple name of the embedded builder.
     *
     * @see #guessBuilderName(ClassOutline)
     */
    public static final String BUILDER = "Builder";

    /**
     * The prefix of the getter methods.
     *
     * @see #guessGetterName(FieldOutline)
     * @see com.sun.tools.xjc.generator.bean.field.AbstractFieldWithVar#getGetterMethod()
     */
    public static final String GET = "get";

    /**
     * The prefix of the getter methods of {@code boolean} properties.
     *
     * @see #guessGetterName(FieldOutline)
     * @see com.sun.tools.xjc.generator.bean.field.AbstractFieldWithVar#getGetterMethod()
     */
    public static final String IS = "is";

    /**
     * The prefix of the setter methods.
     *
     * @see #guessSetterName(FieldOutline)
     * @see com.sun.tools.xjc.generator.bean.field.AbstractFieldWithVar.Accessor#fromRawValue(com.sun.codemodel.JBlock, String, com.sun.codemodel.JExpression)
     */
    public static final String SET = "set";

    /**
     * The prefix of the unset methods, which XJC generates due to the global binding customisation {@code generateIsSetMethod}.
     *
     * @see #guessUnsetterName(FieldOutline)
     * @see com.sun.tools.xjc.generator.bean.field.IsSetField
     */
    public static final String UNSET = "unset";

    /**
     * The prefix of XJC's {@code isSetXyz()} methods.
     *
     * @see #generatedIsSettersOf(ClassOutline)
     * @see com.sun.tools.xjc.generator.bean.field.IsSetField
     */
    public static final String IS_SET = "isSet";

    /**
     * The prefix of the "wither"-methods.
     *
     * @see #guessWitherName(FieldOutline)
     */
    public static final String WITH = "with";

    /**
     * The prefix of the "withouter"-methods.
     *
     * @see #guessWitherName(FieldOutline)
     */
    public static final String WITHOUT = "without";

    /**
     * The prefix of the adder methods.
     *
     * @see #guessAdderName(FieldOutline)
     */
    public static final String ADD = "add";

    /**
     * The prefix of the remover methods.
     *
     * @see #guessRemoverName(FieldOutline)
     */
    public static final String REMOVE = "remove";

    /**
     * @see #guessWithAdditionalName(FieldOutline)
     */
    private static final String WITH_ADDITIONAL = "withAdditional";

    /**
     * @see #guessWithoutSpecificName(FieldOutline)
     */
    private static final String WITHOUT_SPECIFIC = "withoutSpecific";

    /**
     * Guesses the name of the according getter method for a given field. Whether or not the field is boolean, the return value may start with prefix {@value #IS} or with prefix
     * {@value #GET}. Further, the value of {@link com.sun.tools.xjc.Options#enableIntrospection} is also considered to decide that prefix. Doing so, this method should return
     * similar values compared to the names used for the generated getter methods.
     *
     * @param field
     *            the given field
     * @return the name of the according getter method
     * @see com.sun.tools.xjc.generator.bean.field.AbstractFieldWithVar#getGetterMethod()
     */
    public static final String guessGetterName(final FieldOutline field) {
        final var isBoolean = outlineOf(field).getCodeModel().BOOLEAN.equals(field.getRawType().boxify().getPrimitiveType());
        if (outlineOf(field).getModel().options.enableIntrospection) {
            return (field.getRawType().isPrimitive() && isBoolean ? IS : GET) + field.getPropertyInfo().getName(true);
        } else {
            return (isBoolean ? IS : GET) + field.getPropertyInfo().getName(true);
        }
    }

    /**
     * Guesses the name of the according setter method for a given field. The return value will start with prefix {@value #SET}. Doing so, this method should return similar values
     * compared to the names used for the generated setter methods.
     *
     * @param field
     *            the given field
     * @return the name of the according setter method
     * @see com.sun.tools.xjc.generator.bean.field.AbstractFieldWithVar.Accessor#fromRawValue(com.sun.codemodel.JBlock, String, com.sun.codemodel.JExpression)
     */
    public static final String guessSetterName(final FieldOutline field) {
        return SET + field.getPropertyInfo().getName(true);
    }

    /**
     * Guesses the name of the according unset method for a given field. The return value will start with prefix {@value #UNSET}. Doing so, this method should return similar values
     * compared to the names used for the unset methods generated by XJC if the global binding customisation {@code generateIsSetMethod="true"} is given (see
     * {@link #isIsSetField(FieldOutline)}).
     *
     * @param field
     *            the given field
     * @return the name of the according unset method
     * @see com.sun.tools.xjc.generator.bean.field.IsSetField
     */
    public static final String guessUnsetterName(final FieldOutline field) {
        return UNSET + field.getPropertyInfo().getName(true);
    }

    /**
     * Guesses the name of the according wither method for a given field. The return value will start with prefix {@value #WITH}.
     *
     * @param field
     *            the given field
     * @return the name of the according wither method
     */
    public static final String guessWitherName(final FieldOutline field) {
        return WITH + field.getPropertyInfo().getName(true);
    }

    /**
     * Guesses the name of the according withouter method for a given field. The return value will start with prefix {@value #WITHOUT}.
     *
     * @param field
     *            the given field
     * @return the name of the according withouter method
     */
    public static final String guessWithouterName(final FieldOutline field) {
        return WITHOUT + field.getPropertyInfo().getName(true);
    }

    /**
     * Returns the name of a single item of the given collection field, i.e., the name of the according element (or of the attribute of a list type), but only if XJC has named
     * the property after its plural (which it does in the simple binding mode, i.e., due to the global binding customisation {@code <xjc:simple/>}).
     *
     * @param field
     *            the given field
     * @return the public name of a single item (e.g., {@code Item} for property {@code Items}); empty if the property is not pluralised, if it is made of several elements, or if
     *         any other property of the same class (including the inherited ones) already has that name
     */
    public static final Optional<String> singularOf(final FieldOutline field) {
        final var property = field.getPropertyInfo();
        final var component = property.getSchemaComponent();
        final var names = component instanceof XSParticle ? elementsOf((XSParticle) component).stream().map(e -> e.getTerm().asElementDecl().getName()).distinct().collect(toList())
                        : component instanceof XSAttributeUse ? List.of(((XSAttributeUse) component).getDecl().getName()) : List.<String>of();
        if (!property.isCollection() || names.size() != 1) {
            return Optional.empty();
        }
        final var singular = field.parent().parent().getModel().getNameConverter().toClassName(names.get(0));
        final var isPluralised = !property.getName(true).equals(singular) && property.getName(true).equals(JJavaName.getPluralForm(singular));
        final var isUnique = superAndGeneratedPropertiesOf(field.parent()).keySet().stream().map(f -> f.getPropertyInfo().getName(true)).noneMatch(singular::equals);
        return Optional.of(singular).filter(s -> isPluralised && isUnique);
    }

    /**
     * Guesses the name of a parameter that takes a single item of the given collection field.
     *
     * @param field
     *            the given field
     * @param $field
     *            the according Java field
     * @return the name of a {@linkplain #singularOf(FieldOutline) single item} if the property is pluralised (prefixed by an underscore if it is a reserved word, e.g.,
     *         {@code default}, as XJC does it for fields); the name of the Java field otherwise
     */
    public static final String guessItemName(final FieldOutline field, final JFieldVar $field) {
        return singularOf(field).map(field.parent().parent().getModel().getNameConverter()::toVariableName).map(n -> isJavaIdentifier(n) ? n : "_" + n).orElseGet($field::name);
    }

    /**
     * Guesses the name of the according adder method for a given field. The return value will start with prefix {@value #ADD}.
     *
     * @param field
     *            the given field
     * @return the name of the according adder method
     */
    public static final String guessAdderName(final FieldOutline field) {
        return ADD + singularOf(field).orElse(field.getPropertyInfo().getName(true));
    }

    /**
     * Guesses the name of the according remover method for a given field. The return value will start with prefix {@value #REMOVE}.
     *
     * @param field
     *            the given field
     * @return the name of the according remover method
     */
    public static final String guessRemoverName(final FieldOutline field) {
        return REMOVE + singularOf(field).orElse(field.getPropertyInfo().getName(true));
    }

    /**
     * Guesses the name of the according adder method for a given field. The return value will start with prefix {@value #WITH_ADDITIONAL}.
     *
     * @param field
     *            the given field
     * @return the name of the according adder method
     */
    public static final String guessWithAdditionalName(final FieldOutline field) {
        return WITH_ADDITIONAL + singularOf(field).orElse(field.getPropertyInfo().getName(true));
    }

    /**
     * Guesses the name of the according remover method for a given field. The return value will start with prefix {@value #WITHOUT_SPECIFIC}.
     *
     * @param field
     *            the given field
     * @return the name of the according remover method
     */
    public static final String guessWithoutSpecificName(final FieldOutline field) {
        return WITHOUT_SPECIFIC + singularOf(field).orElse(field.getPropertyInfo().getName(true));
    }

    /**
     * Guesses the name of the according factory method for a given class. The return value will start with prefix {@value #CREATE}. Further, the
     * {@linkplain com.sun.tools.xjc.model.CClassInfo#getSqueezedName() whole class hierarchy} is considered to create the factory name. Doing so, this method should return similar
     * values compared to the names used for the object-factories' population methods.
     *
     * @param clazz
     *            the given class
     * @return the name of the according factory method
     * @see com.sun.tools.xjc.model.CClassInfo#getSqueezedName()
     * @see com.sun.tools.xjc.generator.bean.ObjectFactoryGeneratorImpl#populate(com.sun.tools.xjc.model.CElementInfo, com.sun.tools.xjc.outline.Aspect,
     *      com.sun.tools.xjc.outline.Aspect)
     * @see com.sun.tools.xjc.generator.bean.ObjectFactoryGeneratorImpl#populate(com.sun.tools.xjc.generator.bean.ClassOutlineImpl, com.sun.codemodel.JClass)
     */
    public static final String guessFactoryName(final ClassOutline clazz) {
        return CREATE + clazz.target.getSqueezedName();
    }

    /**
     * Guesses the name of the according embedded builder class for a given class. Returns {@value #BUILDER} in general. However, different names are essential because nested type
     * {@code XYZ} cannot hide an enclosing type {@code XYZ}. Thus, in the very rare case where the class name equals the embedded builder's name, the return value of this method
     * gets prefixed with the class name.
     * 
     * @param clazz
     *            the given class
     * @return the name of the according builder class
     */
    public static final String guessBuilderName(final ClassOutline clazz) {
        final var prefix = BUILDER.equals(clazz.getImplClass().name()) ? clazz.getImplClass().name() : "";
        return prefix + BUILDER;
    }

    /*
     * Values of the returned {@link LinkedHashMap} might be {@code null}: A {@linkplain FieldOutline field outline} might not map onto an according {@linkplain JFieldVar property}
     * (for whatever reason).
     *
     * Further, the result map is ordered similarly to the result order of {@link ClassOutline#getDeclaredFields()}.
     */
    private static final LinkedHashMap<FieldOutline, JFieldVar> declaredPropertiesOf(final ClassOutline clazz) {
        final var properties = new LinkedHashMap<FieldOutline, JFieldVar>();
        if (clazz == null) {
            return properties;
        }
        for (final var field : clazz.getDeclaredFields()) {
            final var name = field.getPropertyInfo().getName(false);
            final var $field = clazz.getImplClass().fields().get(name);
            if ($field == null) {
                LOG.warn("There is no according Java field in class [{}] for declared outline field [{}].", fullNameOf(clazz), name);
            }
            properties.put(field, $field);
        }
        final var $fields = new HashMap<>(clazz.getImplClass().fields());
        $fields.values().removeAll(properties.values());
        attributeWildcardOf(clazz).ifPresent($fields.values()::remove);
        if (!$fields.isEmpty()) {
            LOG.warn("Java class [{}] contains fields that are not caused by declared outline fields: {}", fullNameOf(clazz), $fields.keySet());
        }
        return properties;
    }

    /**
     * Returns the field that holds the attributes of an attribute wildcard ({@code xs:anyAttribute}), i.e., {@code Map<QName, String> otherAttributes}. XJC generates this field
     * (and its getter method, which hands out the live map) without representing it by a {@linkplain FieldOutline field outline}, and so it is not part of
     * {@link #generatedPropertiesOf(ClassOutline)}. The map is instantiated at the field's declaration, i.e., it never is {@code null}.
     *
     * @param clazz
     *            the class to analyse
     * @return an {@link Optional} holding the field if the given class itself declares it; the {@linkplain Optional#empty() empty Optional} if there is no attribute wildcard or
     *         if a super-class declares it (or if {@code clazz} is {@code null})
     * @see com.sun.tools.xjc.model.CClassInfo#declaresAttributeWildcard()
     */
    public static final Optional<JFieldVar> attributeWildcardOf(final ClassOutline clazz) {
        return clazz != null && clazz.target.declaresAttributeWildcard() ? Optional.ofNullable(clazz.getImplClass().fields().get(OTHER_ATTRIBUTES)) : Optional.empty();
    }

    /**
     * Returns the field that holds the attributes of an attribute wildcard ({@code xs:anyAttribute}), declared by the given class or by any of its super-classes.
     *
     * @param clazz
     *            the class to analyse
     * @return an {@link Optional} holding the field of the attribute wildcard if the given class or any of its super-classes declares it; the {@linkplain Optional#empty() empty
     *         Optional} otherwise
     * @see #attributeWildcardOf(ClassOutline)
     */
    public static final Optional<JFieldVar> superOrDeclaredAttributeWildcardOf(final ClassOutline clazz) {
        return clazz == null ? Optional.empty() : attributeWildcardOf(clazz).or(() -> superOrDeclaredAttributeWildcardOf(clazz.getSuperClass()));
    }

    /**
     * Returns all declared properties of a given {@link ClassOutline class outline}, but only those with an according generated field variable.
     *
     * Values of the returned {@link LinkedHashMap} cannot be {@code null}: If a {@linkplain FieldOutline field outline} is not mapped onto an according {@linkplain JFieldVar
     * property} (for whatever reason), it is not contained in the returned result.
     *
     * Further, the result map is ordered similarly to the result order of {@link ClassOutline#getDeclaredFields()}.
     *
     * @param clazz
     *            the class to analyse
     * @return a map of all declared properties (each with its according field-outline and the generated field-variable, empty map if {@code clazz} is {@code null})
     */
    public static final LinkedHashMap<FieldOutline, JFieldVar> generatedPropertiesOf(final ClassOutline clazz) {
        final var properties = declaredPropertiesOf(clazz);
        properties.entrySet().removeIf(property -> property.getValue() == null);
        return properties;
    }

    /*
     * Values of the returned {@link LinkedHashMap} might be {@code null}: A {@linkplain FieldOutline field outline} might not map onto an according {@linkplain JFieldVar property}
     * (for whatever reason).
     *
     * Further, the result map is ordered similarly to the result order of {@link ClassOutline#getDeclaredFields()} and super class' fields come first.
     */
    private static final LinkedHashMap<FieldOutline, JFieldVar> superAndDeclaredPropertiesOf(final ClassOutline clazz) {
        final var properties = new LinkedHashMap<FieldOutline, JFieldVar>();
        if (clazz != null) {
            properties.putAll(superAndDeclaredPropertiesOf(clazz.getSuperClass()));
            properties.putAll(declaredPropertiesOf(clazz));
        }
        return properties;
    }

    /**
     * Returns all declared properties and all super properties of a given {@link ClassOutline class outline}, but only those with an according generated field variable.
     *
     * Values of the returned {@link LinkedHashMap} cannot be {@code null}: If a {@linkplain FieldOutline field outline} is not mapped onto an according {@linkplain JFieldVar
     * property} (for whatever reason), it is not contained in the returned result.
     *
     * Further, the result map is ordered similarly to the result order of {@link ClassOutline#getDeclaredFields()} and super class' fields come first.
     *
     * @param clazz
     *            the class to analyse
     * @return a map of all declared and all super properties (each with its according field-outline and the generated field-variable, empty map if {@code clazz} is {@code null})
     */
    public static final LinkedHashMap<FieldOutline, JFieldVar> superAndGeneratedPropertiesOf(final ClassOutline clazz) {
        final var properties = superAndDeclaredPropertiesOf(clazz);
        properties.entrySet().removeIf(property -> property.getValue() == null);
        return properties;
    }

    /**
     * Runs a filter predicate in order to remove all entries where the entry's key does not match.
     *
     * @param all
     *            a map of all values so far
     * @param filter
     *            the filter to apply
     * @param <K>
     *            map key type
     * @param <M>
     *            map type
     * @return a map of all values that satisfy the filter predicate
     */
    public static final <K, M extends Map<? extends K, ?>> M filter(final M all, final Predicate<? super K> filter) {
        // TODO: Is there anything we can reuse instead of providing this custom filter function?
        all.entrySet().removeIf(e -> filter.negate().test(e.getKey()));
        return all;
    }

    /**
     * Inspects the default constructor of the given class.
     *
     * @param clazz
     *            the class to analyse
     * @return the default constructor if it exists
     */
    public static final Optional<JMethod> getConstructor(final ClassOutline clazz) {
        return CodeModelAnalysis.getConstructor(clazz.getImplClass());
    }

    /**
     * Inspects a specific value constructor of the given class.
     *
     * @param clazz
     *            the class to analyse
     * @param argumentTypes
     *            the constructor's signature types
     * @return the specific value constructor if it exists
     */
    public static final Optional<JMethod> getConstructor(final ClassOutline clazz, final ClassOutline... argumentTypes) {
        final var $types = stream(argumentTypes).map(ClassOutline::getImplClass).toArray(JType[]::new);
        return CodeModelAnalysis.getConstructor(clazz.getImplClass(), $types);
    }

    /**
     * Inspects a specific value constructor of the given class.
     *
     * @param clazz
     *            the class to analyse
     * @param argumentTypes
     *            the constructor's signature types
     * @return the specific value constructor if it exists
     */
    public static final Optional<JMethod> getConstructor(final ClassOutline clazz, final Class<?>... argumentTypes) {
        return CodeModelAnalysis.getConstructor(clazz.getImplClass(), argumentTypes);
    }

    /**
     * Inspects a specific value constructor of the given class.
     *
     * @param clazz
     *            the class to analyse
     * @param $argumentTypes
     *            the constructor's signature types
     * @return the specific value constructor if it exists
     */
    public static final Optional<JMethod> getConstructor(final ClassOutline clazz, final JVar... $argumentTypes) {
        return CodeModelAnalysis.getConstructor(clazz.getImplClass(), $argumentTypes);
    }

    /**
     * Inspects a specific value constructor of the given class.
     *
     * @param clazz
     *            the class to analyse
     * @param $argumentTypes
     *            the constructor's signature types
     * @return the specific value constructor if it exists
     */
    public static final Optional<JMethod> getConstructor(final ClassOutline clazz, final JType... $argumentTypes) {
        return CodeModelAnalysis.getConstructor(clazz.getImplClass(), $argumentTypes);
    }

    /**
     * Inspects a specific value constructor of the given class.
     *
     * @param clazz
     *            the class to analyse
     * @param properties
     *            the properties indicating the constructor's signature types
     * @return the specific value constructor if it exists
     */
    public static final Optional<JMethod> getConstructor(final ClassOutline clazz, final LinkedHashMap<? extends FieldOutline, ? extends JFieldVar> properties) {
        return CodeModelAnalysis.getConstructor(clazz.getImplClass(), properties.values());
    }

    /**
     * Looks for all constructors that match a specific predicate.
     *
     * @param clazz
     *            the class to analyse
     * @param filter
     *            the predicate to use when filtering the list of all constructors
     * @return a list of all constructors matching the given predicate
     */
    public static final List<JMethod> getConstructors(final ClassOutline clazz, final Predicate<? super JMethod> filter) {
        return CodeModelAnalysis.getConstructors(clazz.getImplClass(), filter);
    }

    /**
     * Inspects a specific method of the given class.
     *
     * @param clazz
     *            the class to analyse
     * @param name
     *            the method name
     * @return the specific method if it exists
     */
    public static final Optional<JMethod> getMethod(final ClassOutline clazz, final String name) {
        return CodeModelAnalysis.getMethod(clazz.getImplClass(), name);
    }

    /**
     * Inspects a specific method of the given class.
     *
     * @param clazz
     *            the class to analyse
     * @param name
     *            the method name
     * @param argumentTypes
     *            the method's signature types
     * @return the specific method if it exists
     */
    public static final Optional<JMethod> getMethod(final ClassOutline clazz, final String name, final ClassOutline... argumentTypes) {
        final var $types = stream(argumentTypes).map(ClassOutline::getImplClass).toArray(JType[]::new);
        return CodeModelAnalysis.getMethod(clazz.getImplClass(), name, $types);
    }

    /**
     * Inspects a specific method of the given class.
     *
     * @param clazz
     *            the class to analyse
     * @param name
     *            the method name
     * @param argumentTypes
     *            the method's signature types
     * @return the specific method if it exists
     */
    public static final Optional<JMethod> getMethod(final ClassOutline clazz, final String name, final Class<?>... argumentTypes) {
        return CodeModelAnalysis.getMethod(clazz.getImplClass(), name, argumentTypes);
    }

    /**
     * Inspects a specific method of the given class.
     *
     * @param clazz
     *            the class to analyse
     * @param name
     *            the method name
     * @param $argumentTypes
     *            the method's signature types
     * @return the specific method if it exists
     */
    public static final Optional<JMethod> getMethod(final ClassOutline clazz, final String name, final JVar... $argumentTypes) {
        return CodeModelAnalysis.getMethod(clazz.getImplClass(), name, $argumentTypes);
    }

    /**
     * Inspects a specific method of the given class.
     *
     * @param clazz
     *            the class to analyse
     * @param name
     *            the method name
     * @param $argumentTypes
     *            the method's signature types
     * @return the specific method if it exists
     */
    public static final Optional<JMethod> getMethod(final ClassOutline clazz, final String name, final JType... $argumentTypes) {
        return CodeModelAnalysis.getMethod(clazz.getImplClass(), name, $argumentTypes);
    }

    /**
     * Inspects a specific method of the given class.
     *
     * @param clazz
     *            the class to analyse
     * @param name
     *            the method name
     * @param properties
     *            the properties indicating the method's signature types
     * @return the specific method if it exists
     */
    public static final Optional<JMethod> getMethod(final ClassOutline clazz, final String name, final LinkedHashMap<? extends FieldOutline, ? extends JFieldVar> properties) {
        return CodeModelAnalysis.getMethod(clazz.getImplClass(), name, properties.values());
    }

    /**
     * Looks for all methods that match a specific predicate.
     *
     * @param clazz
     *            the class to analyse
     * @param filter
     *            the predicate to use when filtering the list of all methods
     * @return a list of all methods matching the given predicate
     */
    public static final List<JMethod> getMethods(final ClassOutline clazz, final Predicate<? super JMethod> filter) {
        return CodeModelAnalysis.getMethods(clazz.getImplClass(), filter);
    }

    /**
     * Returns {@linkplain #generatedPropertiesOf(ClassOutline) all declared fields} and each according getter method of a given {@link ClassOutline class outline}.
     *
     * The returned {@link LinkedHashMap} is ordered similarly to the result order of {@link ClassOutline#getDeclaredFields()}.
     *
     * @param clazz
     *            the class to analyse
     * @return a map of all declared fields and their according getter methods
     */
    public static final LinkedHashMap<FieldOutline, Entry<JFieldVar, JMethod>> generatedGettersOf(final ClassOutline clazz) {
        final var getters = new LinkedHashMap<FieldOutline, Entry<JFieldVar, JMethod>>();
        for (final var property : generatedPropertiesOf(clazz).entrySet()) {
            final var field = property.getKey();
            final var $field = property.getValue();
            final var getterName = guessGetterName(field);
            final var $getterLookup = getMethod(clazz, getterName);
            if ($getterLookup.isPresent()) {
                final var $getter = $getterLookup.get();
                final var $returned = $getter.type().boxify();
                final var $deoptionalised = deoptionalisedTypeFor($returned);
                assertTrue(accessorTypesOf(field, $field).stream().map(JType::boxify).anyMatch($t ->
                  // this is the obvious assertion:
                  $returned.equals($t) ||
                  // this is the alternative assertion (because PropertyPlugin modifies the getter methods):
                  $deoptionalised.map($d -> $d.boxify().equals($t)).orElse(false)
                ), () -> "The getter [" + fullNameOf(clazz) + "#" + getterName + "()] must return the type of its field, but returns: " + $returned.fullName());
                getters.put(field, new SimpleImmutableEntry<>($field, $getter));
            } else {
                LOG.error("Unexpectedly, there is no getter method [#{}()] for declared field {} of class [{}].", getterName, $field.name(), fullNameOf(clazz));
                if (!LENIENT) {
                    assertPresent($getterLookup, LENIENT_BREAKPOINT_MESSAGE);
                }
            }
        }
        return getters;
    }

    /**
     * Returns {@linkplain #generatedPropertiesOf(ClassOutline) all declared fields} and each according setter method of a given {@link ClassOutline class outline}.
     *
     * The returned {@link LinkedHashMap} is ordered similarly to the result order of {@link ClassOutline#getDeclaredFields()}.
     *
     * @param clazz
     *            the class to analyse
     * @return a map of all declared fields and their according setter methods
     */
    public static final LinkedHashMap<FieldOutline, Entry<JFieldVar, JMethod>> generatedSettersOf(final ClassOutline clazz) {
        final var setters = new LinkedHashMap<FieldOutline, Entry<JFieldVar, JMethod>>();
        for (final var property : generatedPropertiesOf(clazz).entrySet()) {
            final var field = property.getKey();
            final var $field = property.getValue();
            final var setterName = guessSetterName(field);
            // the accessor types may differ from the field's type (see #accessorTypesOf(FieldOutline, JFieldVar)); further, an IsSetField may keep a wrapper type field (e.g.,
            // Long) but expose a primitive type setter (e.g., long), see #isIsSetField(FieldOutline)
            final var $setterLookup = accessorTypesOf(field, $field).stream().map($t -> getMethod(clazz, setterName, $t)).flatMap(Optional::stream).findFirst()
                                                                    .or(() -> isIsSetField(field) ? getMethod(clazz, setterName, $field.type().unboxify()) : Optional.empty());
            if ($setterLookup.isPresent()) {
                final var $setter = $setterLookup.get();
                assertVoidMethod($setter);
                setters.put(field, new SimpleImmutableEntry<>($field, $setter));
            } else if (field.getPropertyInfo().isCollection()) {
                LOG.info("Expectedly, there is no setter method [{}#{}({})] for declared collection field [{}].", fullNameOf(clazz), setterName, $field.type(), $field.name());
            } else {
                LOG.error("Unexpectedly, there is no setter method [{}#{}({})] for declared field [{}].", fullNameOf(clazz), setterName, $field.type(), $field.name());
                if (!LENIENT) {
                    assertPresent($setterLookup, LENIENT_BREAKPOINT_MESSAGE);
                }
            }
        }
        return setters;
    }

    /**
     * Returns {@linkplain #generatedPropertiesOf(ClassOutline) all declared fields} that XJC has rendered as an {@link IsSetField} (see {@link #isIsSetField(FieldOutline)}) and
     * each according unset method of a given {@link ClassOutline class outline}. Fields without an unset method (XJC generates it only for collections and for optional attributes
     * of a type with a primitive Java counterpart) are omitted.
     *
     * The returned {@link LinkedHashMap} is ordered similarly to the result order of {@link ClassOutline#getDeclaredFields()}.
     *
     * @param clazz
     *            the class to analyse
     * @return a map of all declared fields with an unset method and the according unset method
     */
    public static final LinkedHashMap<FieldOutline, Entry<JFieldVar, JMethod>> generatedUnsettersOf(final ClassOutline clazz) {
        final var unsetters = new LinkedHashMap<FieldOutline, Entry<JFieldVar, JMethod>>();
        for (final var property : generatedPropertiesOf(clazz).entrySet()) {
            final var field = property.getKey();
            if (isIsSetField(field)) {
                final var $field = property.getValue();
                final var unsetterName = guessUnsetterName(field);
                final var $unsetterLookup = getMethod(clazz, unsetterName);
                if ($unsetterLookup.isPresent()) {
                    final var $unsetter = $unsetterLookup.get();
                    assertVoidMethod($unsetter);
                    unsetters.put(field, new SimpleImmutableEntry<>($field, $unsetter));
                } else {
                    LOG.debug("Expectedly, there is no unset method [{}#{}()] for declared field [{}].", fullNameOf(clazz), unsetterName, $field.name());
                }
            }
        }
        return unsetters;
    }

    /**
     * Returns {@linkplain #generatedPropertiesOf(ClassOutline) all declared fields} that XJC has rendered as an {@link IsSetField} (see {@link #isIsSetField(FieldOutline)}) and
     * each according {@code isSetXyz()} method of a given {@link ClassOutline class outline}.
     *
     * The returned {@link LinkedHashMap} is ordered similarly to the result order of {@link ClassOutline#getDeclaredFields()}.
     *
     * @param clazz
     *            the class to analyse
     * @return a map of all such declared fields and according {@code isSetXyz()} method
     */
    public static final LinkedHashMap<FieldOutline, Entry<JFieldVar, JMethod>> generatedIsSettersOf(final ClassOutline clazz) {
        final var isSetters = new LinkedHashMap<FieldOutline, Entry<JFieldVar, JMethod>>();
        for (final var property : generatedPropertiesOf(clazz).entrySet()) {
            final var field = property.getKey();
            if (isIsSetField(field)) {
                getMethod(clazz, IS_SET + field.getPropertyInfo().getName(true)).ifPresent($isSetter -> isSetters.put(field, new SimpleImmutableEntry<>(property.getValue(), $isSetter)));
            }
        }
        return isSetters;
    }

    /**
     * Looks for an embedded class and returns it.
     *
     * @param clazz
     *            the class to analyse
     * @param name
     *            the name of the embedded class to look for
     * @return an {@link Optional} holding the embedded class if found; an {@linkplain Optional#empty() empty Optional} if not found
     */
    public static final Optional<JDefinedClass> getEmbeddedClass(final ClassOutline clazz, final String name) {
        return CodeModelAnalysis.getEmbeddedClass(clazz.getImplClass(), name);
    }

    /**
     * Returns the schema documentation ({@code xs:documentation}) of the declaration of the given property, i.e., the one of the element or attribute declared in place, or the one
     * of the global declaration a reference refers to. (In comparison, {@link CPropertyInfo#javadoc} only contains the documentation given at such a reference.) For a property
     * that is made of several elements, this is the documentation of their common group (e.g., {@code xs:choice}).
     *
     * @param property
     *            the property to analyse
     * @return the documentation as required by {@link CPropertyInfo#javadoc} (i.e., escaped for Javadoc unless XJC does it), if there is any
     * @see #elementDocumentationsOf(CPropertyInfo)
     */
    public static final Optional<String> declaredDocumentationOf(final CPropertyInfo property) {
        final var component = property.getSchemaComponent();
        if (component instanceof XSParticle) {
            final var particle = (XSParticle) component;
            final var elements = elementsOf(particle);
            return documentationOf(elements.size() == 1 ? elements.get(0) : particle);
        } else if (component instanceof XSAttributeUse) {
            return documentationOf(((XSAttributeUse) component).getDecl());
        } else {
            return Optional.empty();
        }
    }

    /**
     * Returns the schema documentations ({@code xs:documentation}) of all elements that make up the given property (e.g., because of a repeated {@code xs:choice}).
     *
     * @param property
     *            the property to analyse
     * @return a list of the element names and their documentations as required by {@link CPropertyInfo#javadoc}, except for elements without any documentation; empty if there is
     *         no documentation at all, or if the property is not made of several elements
     * @implNote This is an HTML list. But if XJC itself escapes the documentation, it would escape the tags, too; and so, each element is just a line of its own in that case.
     * @see #declaredDocumentationOf(CPropertyInfo)
     */
    public static final Optional<String> elementDocumentationsOf(final CPropertyInfo property) {
        final var component = property.getSchemaComponent();
        final var elements = component instanceof XSParticle ? elementsOf((XSParticle) component) : List.<XSParticle>of();
        if (elements.size() <= 1) {
            return Optional.empty();
        }
        final var items = elements.stream().flatMap(e -> documentationOf(e).map(d -> itemOf(e.getTerm().asElementDecl().getName(), d)).stream())
                                  .distinct().collect(joining("\n"));
        return items.isEmpty() ? Optional.empty() : Optional.of(XJC_ESCAPES_DOCUMENTATION ? items : "<ul>\n" + items + "\n</ul>");
    }

    private static final String itemOf(final String name, final String documentation) {
        return XJC_ESCAPES_DOCUMENTATION ? name + ": " + documentation : "<li>{@code " + name + "}: " + documentation + "</li>";
    }

    /** @return the particles of all elements within the given particle, including those of nested groups; wildcards are ignored */
    private static final List<XSParticle> elementsOf(final XSParticle particle) {
        final var term = particle.getTerm();
        if (term.isElementDecl()) {
            return List.of(particle);
        } else if (term.isModelGroup() || term.isModelGroupDecl()) {
            final var group = term.isModelGroup() ? term.asModelGroup() : term.asModelGroupDecl().getModelGroup();
            return stream(group.getChildren()).flatMap(p -> elementsOf(p).stream()).collect(toList());
        } else {
            return List.of();
        }
    }

    /** @return the documentation given at the reference (which takes precedence), or the one of the term itself */
    private static final Optional<String> documentationOf(final XSParticle particle) {
        return documentationOf((XSComponent) particle).or(() -> documentationOf((XSComponent) particle.getTerm()));
    }

    private static final Optional<String> documentationOf(final XSComponent component) {
        return Optional.ofNullable(component.getAnnotation()).map(XSAnnotation::getAnnotation).filter(BindInfo.class::isInstance).map(BindInfo.class::cast)
                       .map(BindInfo::getDocumentation).map(String::strip).filter(d -> !d.isEmpty())
                       .map(d -> XJC_ESCAPES_DOCUMENTATION ? d : escapeForJavadoc(d));
    }

    /**
     * Returns the documentation of the given property in a form that can be directly appended to any Javadoc.
     *
     * @param property
     *            the property to analyse
     * @return the content of {@link CPropertyInfo#javadoc}, escaped if XJC relies on doing so itself; an empty string if there is no documentation
     */
    public static final String javadocOf(final CPropertyInfo property) {
        final var documentation = property.javadoc == null ? "" : property.javadoc.strip();
        return XJC_ESCAPES_DOCUMENTATION ? escapeForJavadoc(documentation) : documentation;
    }

    /**
     * Escapes all characters with a special meaning in Javadoc, so the text is displayed as it has been written within the schema. (The end of a comment is escaped by the code
     * model itself.)
     *
     * @implNote If the documentation contains XML elements, XJC writes them (already escaped) into {@code <pre>} blocks of their own. These blocks remain as they are, except for
     *           the at sign.
     */
    static final String escapeForJavadoc(final String documentation) {
        final var escaped = new StringBuilder();
        final var preformatted = PREFORMATTED.matcher(documentation);
        var end = 0;
        while (preformatted.find()) {
            escaped.append(escapeMarkup(documentation.substring(end, preformatted.start()))).append(preformatted.group());
            end = preformatted.end();
        }
        return escaped.append(escapeMarkup(documentation.substring(end))).toString().replace("@", "&#064;");
    }

    private static final String escapeMarkup(final String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

}
