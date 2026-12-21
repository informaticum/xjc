package de.informaticum.xjc.plugins;

import static com.sun.codemodel.JExpr._new;
import static com.sun.codemodel.JExpr.newArray;
import static com.sun.codemodel.JExpr.cast;
import static com.sun.codemodel.JExpr.lit;
import static com.sun.codemodel.JMod.FINAL;
import static com.sun.codemodel.JMod.PRIVATE;
import static com.sun.codemodel.JMod.PUBLIC;
import static com.sun.codemodel.JMod.STATIC;
import static com.sun.codemodel.JMod.SYNCHRONIZED;
import static com.sun.codemodel.JOp.cond;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.COPY_FREE_STREAM_COMMENT;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.COPY_FREE_STREAM_IMPLNOTE;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.COPY_FREE_STREAM_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.COPY_FREE_STREAM_PARAM;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.COPY_FREE_STREAM_RETURN;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.DEFAULTED_FIELD;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.DEFENSIVE_COPIES_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.FIELD_INITIALISATION;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.ILLEGAL_ARGUMENT;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.INITIALISATION_BEGIN;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.INITIALISATION_END;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.NOTNULL_COLLECTIONS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.OPTIONAL_FIELD;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.PECS_PARAMETERS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.PRIMITIVE_FIELD;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.REMAINING_BYTES_COMMENT;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.REMAINING_BYTES_IMPLNOTE;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.REMAINING_BYTES_JAVADOC;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.REMAINING_BYTES_PARAM;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.REMAINING_BYTES_RETURN;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.REQUIRED_FIELD;
import static de.informaticum.xjc.plugins.i18n.AssignmentPluginMessages.UNMODIFIABLE_COLLECTIONS_DESCRIPTION;
import static de.informaticum.xjc.util.CodeModelAnalysis.$null;
import static de.informaticum.xjc.util.CodeModelAnalysis.$this;
import static de.informaticum.xjc.util.CodeModelAnalysis.cloneExpressionFor;
import static de.informaticum.xjc.util.CodeModelAnalysis.doesThrow;
import static de.informaticum.xjc.util.CodeModelAnalysis.javadocNameOf;
import static de.informaticum.xjc.util.CodeModelAnalysis.pecsProducerTypeOf;
import static de.informaticum.xjc.util.CodeModelAnalysis.render;
import static de.informaticum.xjc.util.CodeModelAnalysis.sameRendering;
import static de.informaticum.xjc.util.CodeRetrofit.javadocBreak;
import static de.informaticum.xjc.util.CodeRetrofit.javadocSection;
import static de.informaticum.xjc.util.OutlineAnalysis.eagerCollectionClassOf;
import static de.informaticum.xjc.util.OutlineAnalysis.fullNameOf;
import static de.informaticum.xjc.util.OutlineAnalysis.isOptional;
import static de.informaticum.xjc.util.OutlineAnalysis.isRequired;
import static de.informaticum.xjc.util.OutlineAnalysis.javadocNameOf;
import static de.informaticum.xjc.util.OutlineAnalysis.outlineOf;
import static java.util.function.Predicate.not;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.slf4j.LoggerFactory.getLogger;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import com.sun.codemodel.JClass;
import com.sun.codemodel.JExpression;
import com.sun.codemodel.JFieldVar;
import com.sun.codemodel.JMethod;
import com.sun.codemodel.JType;
import com.sun.codemodel.JVar;
import com.sun.tools.xjc.Plugin;
import com.sun.tools.xjc.outline.ClassOutline;
import com.sun.tools.xjc.outline.FieldOutline;
import de.informaticum.xjc.api.CommandLineArgument;
import de.informaticum.xjc.api.XjcOption;
import de.informaticum.xjc.util.OutlineAnalysis;
import org.slf4j.Logger;

/**
 * Base class for custom {@linkplain Plugin XJC plug-ins} for the purpose of generating (field) assignments. It supports three XJC options, namely {@link #NOTNULL_COLLECTIONS},
 * {@link #UNMODIFIABLE_COLLECTIONS}, and {@link #DEFENSIVE_COPIES}. Depending on whether they are activated or not, the code will be generated accordingly.
 */
public abstract class AssignmentPlugin
extends AdoptAnnotationsPlugin {

    private static final Logger LOG = getLogger(AssignmentPlugin.class);

    private static final String GENERATE_HELPER = "Generate helper method [{}#{}].";

    /**
     * The name of the private static helper method that returns a stream over a {@code byte[]} without copying it (see {@link #copyFreeInputStreamOf(ClassOutline)}).
     */
    protected static final String COPY_FREE_INPUT_STREAM_OF = "copyFreeInputStreamOf";

    /**
     * The name of the private static helper method that reads the remaining bytes of a {@link ByteBuffer} into a new {@code byte[]} (see
     * {@link #remainingBytesOf(ClassOutline)}).
     */
    protected static final String REMAINING_BYTES_OF = "remainingBytesOf";

    /**
     * The size of the chunks the stream of {@link #copyFreeInputStreamOf(ClassOutline)} transfers to another stream.
     */
    private static final int TRANSFER_CHUNK_SIZE = 8192;

    /**
     * The intention of this XJC option is:
     * <ul>
     * <li>each time a collection instance is initialised, the code generated by the informaticum's XJC plug-ins shall instantiate an empty collection instance (instead of leaving
     * it {@code null}),</li>
     * <li>each time a collection field will be assigned to some given value/parameter, the code generated by the informaticum's XJC plug-ins shall check for {@code null} values
     * and use an empty collection instance instead.</li>
     * </ul>
     */
    protected static final CommandLineArgument NOTNULL_COLLECTIONS = new CommandLineArgument("general-initialise-collections", NOTNULL_COLLECTIONS_DESCRIPTION.text());

    /**
     * The intention of this XJC option is:
     * <ul>
     * <li>whenever possible, the code generated by the informaticum's XJC plug-ins shall create defensive copies,</li>
     * <li>though due to the Java way of copying/cloning instances, the current generic code may not return perfect deep copies for some fields (e.g., multidimensional
     * arrays).</li>
     * </ul>
     */
    protected static final CommandLineArgument DEFENSIVE_COPIES = new CommandLineArgument("general-defensive-copies", DEFENSIVE_COPIES_DESCRIPTION.text());

    /**
     * The intention of this XJC option is:
     * <ul>
     * <li>whenever possible, the code generated by the informaticum's XJC plug-ins shall treat collections as unmodifiable,</li>
     * <li>since an unmodifiable view of a collection still reflects each modification of the underlying collection, the stored collections must be owned by the instance alone;
     * thus, this option activates {@link #DEFENSIVE_COPIES}.</li>
     * </ul>
     */
    protected static final CommandLineArgument UNMODIFIABLE_COLLECTIONS = new CommandLineArgument("general-unmodifiable-collections",
                                                                                                  UNMODIFIABLE_COLLECTIONS_DESCRIPTION.format(DEFENSIVE_COPIES));

    /**
     * The intention of this XJC option is:
     * <ul>
     * <li>Provide more generic method signatures according to the PECS principle (i.e., covariance acceptance).</li>
     * </ul>
     */
    protected static final CommandLineArgument PECS_PARAMETERS = new CommandLineArgument("general-pecs-parameters", PECS_PARAMETERS_DESCRIPTION.format(DEFENSIVE_COPIES));

    /**
     * The general XJC options, which only decide <em>how</em> the code is generated, but not <em>whether</em>.
     */
    private static final List<XjcOption> GENERAL_ARGUMENTS = List.of(PECS_PARAMETERS, NOTNULL_COLLECTIONS, DEFENSIVE_COPIES, UNMODIFIABLE_COLLECTIONS);

    /**
     * @implNote If you extend this {@link AssignmentPlugin} you probably override this method. If you do so, you must
     *           <ul>
     *           <li>include {@link #NOTNULL_COLLECTIONS} if you reuse {@link #defaultExpressionFor(FieldOutline)}, {@link #defaultResultExpressionFor(FieldOutline)},
     *           {@link #accordingAssignmentAndJavadoc(Entry, JMethod, JExpression)}, or {@link #accordingInitialisationAndJavadoc(Map, JMethod)};</li>
     *           <li>include {@link #DEFENSIVE_COPIES} if you reuse {@link #effectiveExpressionForNonNull(JType, JExpression)}, or
     *           {@link #accordingAssignmentAndJavadoc(Entry, JMethod, JExpression)}; and</li>
     *           <li>include {@link #UNMODIFIABLE_COLLECTIONS} if you reuse {@link #defaultResultExpressionFor(FieldOutline)}, or if you hand out collections (e.g., within getters)
     *           and want them to be unmodifiable.</li>
     *           </ul>
     */
    @Override
    public List<XjcOption> getPluginArguments() {
        return GENERAL_ARGUMENTS;
    }

    /**
     * @implNote This implementation excludes the general XJC options (i.e., {@link #NOTNULL_COLLECTIONS}, {@link #DEFENSIVE_COPIES}, {@link #UNMODIFIABLE_COLLECTIONS}, and
     *           {@link #PECS_PARAMETERS}), since they only decide <em>how</em> the code is generated, but not <em>whether</em>.
     */
    @Override
    public List<XjcOption> getGeneratingArguments() {
        return super.getGeneratingArguments().stream().filter(not(GENERAL_ARGUMENTS::contains)).collect(toList());
    }

    @Override
    protected boolean prepareRun() {
        // Collection PECS wildcard parameters cannot be assigned directly to the non-wildcard fields:
        //   > incompatible types: java.util.List<capture#1 of ? extends X> cannot be converted to java.util.List<X>
        // Instead, they must be adopted by their copy statements. Thus, {@link #DEFENSIVE_COPIES} must be activated.
        PECS_PARAMETERS.activates(DEFENSIVE_COPIES);
        // An unmodifiable view of a collection still reflects each modification of the underlying collection. If that collection is the caller's one, the caller still can
        // modify the state of the instance. Instead, the stored collections must be owned by the instance alone. Thus, {@link #DEFENSIVE_COPIES} must be activated.
        UNMODIFIABLE_COLLECTIONS.activates(DEFENSIVE_COPIES);
        return true;
    }

    /**
     * Checks whether the given type is the type of binary data.
     *
     * @param $type
     *            the type to check
     * @return {@code true} if the given type is {@code byte[]} (i.e., the type of binary data, e.g., of {@code xs:base64Binary} and {@code xs:hexBinary}); {@code false}
     *         otherwise
     */
    protected final boolean isBinaryType(final JType $type) {
        return this.codeModel().BYTE.array().equals($type);
    }

    /**
     * Returns the private static helper method of the given class that returns a new stream over a given {@code byte[]} without copying it, and generates that method if it
     * does not exist yet. The stream is a {@link ByteArrayInputStream} whose {@link ByteArrayInputStream#transferTo(OutputStream) transferTo(OutputStream)} transfers the bytes
     * in chunks of a temporary buffer, so that neither the stream nor any other stream it transfers to can modify the given array.
     *
     * @param clazz
     *            the class to hold the helper method
     * @return the helper method
     */
    protected final JMethod copyFreeInputStreamOf(final ClassOutline clazz) {
        final var $ImplClass = clazz.getImplClass();
        final var $bytes = this.codeModel().BYTE.array();
        final var $existing = $ImplClass.getMethod(COPY_FREE_INPUT_STREAM_OF, new JType[] { $bytes });
        if ($existing != null) {
            return $existing;
        }
        LOG.info(GENERATE_HELPER, fullNameOf(clazz), COPY_FREE_INPUT_STREAM_OF + "(byte[])");
        final var $method = $ImplClass.method(PRIVATE | STATIC, InputStream.class, COPY_FREE_INPUT_STREAM_OF);
        final var $param = $method.param(FINAL, $bytes, "bytes");
        this.hijackGeneratedAnnotation($ImplClass, $method, this.getClass(), COPY_FREE_STREAM_COMMENT.format(COPY_FREE_INPUT_STREAM_OF));
        $method.javadoc().append(COPY_FREE_STREAM_JAVADOC.text());
        $method.javadoc().addParam($param).append(COPY_FREE_STREAM_PARAM.text());
        $method.javadoc().addReturn().append(COPY_FREE_STREAM_RETURN.text());
        javadocSection($method).append(COPY_FREE_STREAM_IMPLNOTE.format(COPY_FREE_INPUT_STREAM_OF));
        // Keep this sealed stream until the baseline is Java 25: Before Java 25, ByteArrayInputStream#transferTo(OutputStream) hands its internal array (i.e., the given bytes)
        // to the given stream, which then could modify the bytes. (Since Java 25, it copies the bytes into a temporary buffer unless the given stream is trusted.)
        final var $Stream = this.codeModel().anonymousClass(ByteArrayInputStream.class);
        final var $transferTo = $Stream.method(PUBLIC | SYNCHRONIZED, this.codeModel().LONG, "transferTo");
        $transferTo.annotate(Override.class);
        $transferTo._throws(IOException.class);
        final var $out = $transferTo.param(FINAL, OutputStream.class, "out");
        final var $body = $transferTo.body();
        $body.directStatement("// keep until the baseline is Java 25: ByteArrayInputStream#transferTo of earlier JDKs hands its internal array to the given stream");
        final var $chunk = $body.decl(FINAL, $bytes, "chunk", newArray(this.codeModel().BYTE, TRANSFER_CHUNK_SIZE));
        final var $total = $body.decl(this.codeModel().LONG, "total", lit(0L));
        final var $read = $this.invoke("read").arg($chunk).arg(lit(0)).arg($chunk.ref("length"));
        final var $n = $body.decl(this.codeModel().INT, "n", $read);
        final var $loop = $body._while($n.gte(lit(0))).body();
        $loop.invoke($out, "write").arg($chunk).arg(lit(0)).arg($n);
        $loop.assignPlus($total, $n);
        $loop.assign($n, $read);
        $body._return($total);
        $method.body()._return(_new($Stream).arg($param));
        return $method;
    }

    /**
     * Returns the private static helper method of the given class that reads the remaining bytes of a given {@link ByteBuffer} into a new {@code byte[]}, and generates that
     * method if it does not exist yet. As usual for NIO (e.g., {@link ByteBuffer#put(ByteBuffer)}), the buffer's position is advanced to its limit.
     *
     * @param clazz
     *            the class to hold the helper method
     * @return the helper method
     */
    protected final JMethod remainingBytesOf(final ClassOutline clazz) {
        final var $ImplClass = clazz.getImplClass();
        final var $ByteBuffer = this.reference(ByteBuffer.class);
        final var $existing = $ImplClass.getMethod(REMAINING_BYTES_OF, new JType[] { $ByteBuffer });
        if ($existing != null) {
            return $existing;
        }
        LOG.info(GENERATE_HELPER, fullNameOf(clazz), REMAINING_BYTES_OF + "(ByteBuffer)");
        final var $bytes = this.codeModel().BYTE.array();
        final var $method = $ImplClass.method(PRIVATE | STATIC, $bytes, REMAINING_BYTES_OF);
        final var $buffer = $method.param(FINAL, $ByteBuffer, "buffer");
        this.hijackGeneratedAnnotation($ImplClass, $method, this.getClass(), REMAINING_BYTES_COMMENT.format(REMAINING_BYTES_OF));
        $method.javadoc().append(REMAINING_BYTES_JAVADOC.text());
        $method.javadoc().addParam($buffer).append(REMAINING_BYTES_PARAM.text());
        $method.javadoc().addReturn().append(REMAINING_BYTES_RETURN.text());
        javadocSection($method).append(REMAINING_BYTES_IMPLNOTE.format(REMAINING_BYTES_OF));
        final var $result = $method.body().decl(FINAL, $bytes, "bytes", newArray(this.codeModel().BYTE, $buffer.invoke("remaining")));
        $method.body().invoke($buffer, "get").arg($result);
        $method.body()._return($result);
        return $method;
    }

    public static final JType parameterTypeOf(final JType $type) {
        return PECS_PARAMETERS.isActivated() ? pecsProducerTypeOf($type) : $type;
    }

    public static final JType parameterTypeOf(final JVar $var) {
        return parameterTypeOf($var.type());
    }

    public static final JType[] parameterTypesOf(final Collection<? extends JVar> $types) {
        return $types.stream().map(AssignmentPlugin::parameterTypeOf).toArray(JType[]::new);
    }

    /**
     * Returns the type of a parameter for the given field: the {@linkplain #parameterTypeOf(JType) parameter type} of the field's exposed type if it is an interface that
     * differs from the field's type, i.e., with the global binding customisation {@code generateValueClass="false"} (e.g., {@code Customer} for the field
     * {@code CustomerImpl customer}, as XJC's own setter does, see the design decision D-55); the parameter type of the field's type otherwise (e.g., the user-specified
     * implementation class of a JAXB class customisation {@code implClass}, which keeps the signature type-safe).
     *
     * @param field
     *            the field outline
     * @param $field
     *            the according declared Java field
     * @return the type of a parameter for the given field
     * @see #storedExpressionOf(FieldOutline, JFieldVar, JExpression)
     */
    public static final JType parameterTypeOf(final FieldOutline field, final JFieldVar $field) {
        final var $exposed = field.getRawType();
        final var exposedInterface = !$exposed.equals($field.type()) && $exposed instanceof JClass && ((JClass) $exposed).isInterface();
        return parameterTypeOf(exposedInterface ? $exposed : $field.type());
    }

    /**
     * Returns the types of the parameters for the given fields.
     *
     * @param properties
     *            the fields and the according declared Java fields
     * @return the {@linkplain #parameterTypeOf(FieldOutline, JFieldVar) parameter types} of the given fields
     */
    public static final JType[] parameterTypesOf(final Map<? extends FieldOutline, ? extends JFieldVar> properties) {
        return properties.entrySet().stream().map(p -> parameterTypeOf(p.getKey(), p.getValue())).toArray(JType[]::new);
    }

    /**
     * Returns the expression to store the given expression (of the {@linkplain #parameterTypeOf(FieldOutline, JFieldVar) parameter type}) within the given field, i.e., a cast
     * onto the field's type if the parameter type differs (e.g., {@code (CustomerImpl) customer}, as XJC's own setter does); the given expression otherwise.
     *
     * @param field
     *            the field outline
     * @param $field
     *            the according declared Java field
     * @param $expression
     *            the expression of the parameter type
     * @return the expression to store within the given field
     */
    public static final JExpression storedExpressionOf(final FieldOutline field, final JFieldVar $field, final JExpression $expression) {
        return parameterTypeOf(field, $field).equals(parameterTypeOf($field.type())) ? $expression : cast($field.type(), $expression);
    }

    /**
     * Returns {@linkplain de.informaticum.xjc.util.OutlineAnalysis#defaultExpressionFor(FieldOutline, boolean, boolean) the default value for the given field if such a value
     * exists}. The collection initialisation behaviour therefore is controlled by {@link #NOTNULL_COLLECTIONS}, except for a collection field that XJC instantiates eagerly
     * (see {@link de.informaticum.xjc.util.OutlineAnalysis#eagerCollectionClassOf(FieldOutline)}): Such field always is initialised like XJC does, i.e., by an empty instance of
     * the configured collection class (e.g., {@code new Vector<>()}). Since the default value is meant to be stored within a field, a
     * collection default value always is a modifiable collection, regardless of {@link #UNMODIFIABLE_COLLECTIONS}: The stored collection is owned by the instance alone, and JAXB's
     * unmarshalling as well as the generated builders add their elements to the collection they find within the field.
     *
     * @param field
     *            the field to analyse
     * @return an {@link Optional} holding the default value for the given field if such a value exists; the {@linkplain Optional#empty() empty Optional} otherwise
     * @see #NOTNULL_COLLECTIONS
     * @see de.informaticum.xjc.util.OutlineAnalysis#defaultExpressionFor(FieldOutline, boolean, boolean)
     */
    protected static final Optional<JExpression> defaultExpressionFor(final FieldOutline field) {
        // a collection field that XJC instantiates eagerly (see OutlineAnalysis#eagerCollectionClassOf(FieldOutline)) is initialised like XJC does, i.e., never 'null'
        return OutlineAnalysis.defaultExpressionFor(field, NOTNULL_COLLECTIONS.isActivated() || eagerCollectionClassOf(field).isPresent(), false);
    }

    /**
     * Returns {@linkplain de.informaticum.xjc.util.OutlineAnalysis#defaultExpressionFor(FieldOutline, boolean, boolean) the default value for the given field if such a value
     * exists}. In contrast to {@link #defaultExpressionFor(FieldOutline)}, the default value is meant to be handed out (e.g., by a getter if the field is {@code null}). The
     * collection initialisation behaviour therefore is controlled by {@link #NOTNULL_COLLECTIONS} and {@link #UNMODIFIABLE_COLLECTIONS}.
     *
     * @param field
     *            the field to analyse
     * @return an {@link Optional} holding the default value for the given field if such a value exists; the {@linkplain Optional#empty() empty Optional} otherwise
     * @see #NOTNULL_COLLECTIONS
     * @see #UNMODIFIABLE_COLLECTIONS
     * @see de.informaticum.xjc.util.OutlineAnalysis#defaultExpressionFor(FieldOutline, boolean, boolean)
     */
    protected static final Optional<JExpression> defaultResultExpressionFor(final FieldOutline field) {
        return OutlineAnalysis.defaultExpressionFor(field, NOTNULL_COLLECTIONS.isActivated(), UNMODIFIABLE_COLLECTIONS.isActivated());
    }

    /**
     * If {@link #DEFENSIVE_COPIES} is activated, this method returns {@linkplain de.informaticum.xjc.util.CodeModelAnalysis#cloneExpressionFor(JType, JExpression) the
     * clone expression for the given type and the given actual expression if such a clone expression exists}. Since the clone is meant to be stored within a field, a collection
     * clone always is a modifiable copy, regardless of {@link #UNMODIFIABLE_COLLECTIONS} (see {@link #defaultExpressionFor(FieldOutline)} for the reasons). If no such clone
     * expression exists or if {@link #DEFENSIVE_COPIES} is not activated, the actual expression is returned (without any modification). Note: The generated expression most likely
     * cannot deal with a {@code null} parameter accordingly, so you better generate a {@code null} check before executing this expression.
     *
     * @param $type
     *            the type to analyse
     * @param $expression
     *            the actual expression
     * @return the clone expression for the actual expression if {@link #DEFENSIVE_COPIES} is activated and such a clone expression exists; the actual expression otherwise
     * @see #DEFENSIVE_COPIES
     * @see de.informaticum.xjc.util.CodeModelAnalysis#cloneExpressionFor(JType, JExpression)
     */
    protected static final JExpression effectiveExpressionForNonNull(final JType $type, final JExpression $expression) {
        return DEFENSIVE_COPIES.isActivated() ? cloneExpressionFor($type, $expression).orElse($expression) : $expression;
    }

    /**
     * Returns {@linkplain #effectiveExpressionForNonNull(JType, JExpression) the effective expression} for the given field, i.e., a collection copy keeps the
     * {@linkplain de.informaticum.xjc.util.OutlineAnalysis#eagerCollectionClassOf(FieldOutline) collection class configured for XJC} (if any).
     *
     * @param field
     *            the field the expression belongs to
     * @param $type
     *            the type to analyse
     * @param $expression
     *            the actual expression
     * @return the clone expression for the actual expression if {@link #DEFENSIVE_COPIES} is activated and such a clone expression exists; the actual expression otherwise
     * @see #DEFENSIVE_COPIES
     * @see de.informaticum.xjc.util.CodeModelAnalysis#cloneExpressionFor(JType, JExpression, Optional)
     */
    protected static final JExpression effectiveExpressionForNonNull(final FieldOutline field, final JType $type, final JExpression $expression) {
        return DEFENSIVE_COPIES.isActivated() ? cloneExpressionFor($type, $expression, eagerCollectionClassOf(field)).orElse($expression) : $expression;
    }

    /**
     * Creates all property initialisations within the given {@linkplain JMethod setter method/constructor}, and also appends the according Javadoc messages. In detail, all
     * properties are initialised with their according {@linkplain #defaultExpressionFor(FieldOutline) default expression} or, if no such default expression exists, with
     * {@link de.informaticum.xjc.util.CodeModelAnalysis#$null null}.
     *
     * @param properties
     *            all properties to consider
     * @param $setter
     *            the method/constructor to put the assignment statements into
     */
    protected static final void accordingInitialisationAndJavadoc(final Map<? extends FieldOutline, ? extends JFieldVar> properties, final JMethod $setter) {
        javadocSection($setter).append(INITIALISATION_BEGIN.text());
        for (final var property : properties.entrySet()) {
            final var field = property.getKey();
            final var $field = property.getValue();
            final var $value = defaultExpressionFor(field).orElse($null);
            $setter.body().assign($this.ref($field), $value);
            javadocBreak($setter).append(FIELD_INITIALISATION.format(javadocNameOf(field.parent()), javadocNameOf($field), render($value)));
        }
        javadocBreak($setter).append(INITIALISATION_END.text());
    }

    /**
     * Creates a single property assignment statement within the given {@linkplain JMethod setter method/constructor}, and also appends the according Javadoc messages.
     *
     * @param property
     *            the property to consider
     * @param $setter
     *            the method/constructor to put the assignment statements into
     * @param $expression
     *            the current expression to use for the property assignment
     */
    protected static final void accordingAssignmentAndJavadoc(final Entry<? extends FieldOutline, ? extends JFieldVar> property, final JMethod $setter,
                                                              final JExpression $expression) {
        final var $default = defaultExpressionFor(property.getKey());
        final var $stored = storedExpressionOf(property.getKey(), property.getValue(), $expression);
        final var $nonNull = effectiveExpressionForNonNull(property.getKey(), property.getValue().type(), $stored);
        accordingAssignmentAndJavadoc(property, $setter, $expression, $default, $nonNull);
    }

    /**
     * Creates a single property assignment statement within the given {@linkplain JMethod setter method/constructor}, and also appends the according Javadoc messages.
     *
     * @param property
     *            the property to consider
     * @param $setter
     *            the method/constructor to put the assignment statements into
     * @param $expression
     *            the current expression to use for the property assignment
     * @param $default
     *            the fallback default value
     * @param $nonNull
     *            the effective expression to represent the non-{@code null}-case
     */
    protected static final void accordingAssignmentAndJavadoc(final Entry<? extends FieldOutline, ? extends JFieldVar> property, final JMethod $setter,
                                                              final JExpression $expression, final Optional<? extends JExpression> $default, final JExpression $nonNull) {
        accordingAssignment(property, $setter, $expression, $default, $nonNull);
        accordingAssignmentJavadoc(property, $setter, $default);
    }

    /**
     * Creates a single property assignment statement within the given {@linkplain JMethod setter method/constructor}.
     *
     * @param property
     *            the property to consider
     * @param $setter
     *            the method/constructor to put the assignment statements into
     * @param $expression
     *            the current expression to use for the property assignment
     * @param $default
     *            the fallback default value
     * @param $nonNull
     *            the effective expression to represent the non-{@code null}-case
     */
    protected static final void accordingAssignment(final Entry<? extends FieldOutline, ? extends JFieldVar> property, final JMethod $setter,
                                                    final JExpression $expression, final Optional<? extends JExpression> $default, final JExpression $nonNull) {
        final var field = property.getKey();
        final var $field = property.getValue();
        if ($field.type().isPrimitive()) {
            // TODO: Handle primitive $field with non-primitive $expression (that may be 'null')
            $setter.body().assign($this.ref($field), $expression);
        } else if ($default.isPresent()) {
            if (sameRendering($expression, $null)) {
                // in this case "this.$field = ($expression == null) ? $default : $nonNull;" is effectively similar to: "this.$field = $default;"
                $setter.body().assign($this.ref($field), $default.get());
            } else {
                // in this default case, a null-check is performed: "this.$field = ($expression == null) ? $default : $nonNull;"
                $setter.body().assign($this.ref($field), cond($expression.eq($null), $default.get(), $nonNull));
            }
        } else if (isRequired(field)) {
            assertThat($default).isNotPresent();
            assertThat(render($expression)).isNotEqualTo(render($null));
            final var $IllegalArgumentException = outlineOf(field).getCodeModel().ref(IllegalArgumentException.class);
            $setter._throws($IllegalArgumentException);
            assertThat(doesThrow($setter, $IllegalArgumentException)).isTrue();
            final var $condition = $setter.body()._if($expression.eq($null));
            $condition._then()._throw(_new($IllegalArgumentException).arg(lit("Required field '" + $field.name() + "' cannot be assigned to null!")));
            $condition._else().assign($this.ref($field), $nonNull);
        } else {
            assertThat($default).isNotPresent();
            assertThat(isOptional(field)).isTrue();
            // This is the target expression: "this.$field = ($expression == $null) ? $null : $nonNull;" ...
            if (sameRendering($expression, $null)) {
                // ... but in this case, the target expression is effectively similar to: "this.$field = $null;"
                $setter.body().assign($this.ref($field), $null);
            } else if (sameRendering($expression, $nonNull)) {
                // ... but in this case, the target expression is effectively similar to: "this.$field = $nonNull;"
                $setter.body().assign($this.ref($field), $nonNull);
            } else {
                // ... and in any other case, the target expression will be used without any optimisation/modification.
                $setter.body().assign($this.ref($field), cond($expression.eq($null), $null, $nonNull));
            }
        }
    }

    /**
     * Appends the according property-assignment's Javadoc messages.
     *
     * @param property
     *            the property to consider
     * @param $setter
     *            the method/constructor to append the Javadoc to
     * @param $default
     *            the fallback default value
     */
    private static final void accordingAssignmentJavadoc(final Entry<? extends FieldOutline, ? extends JFieldVar> property, final JMethod $setter,
                                                         final Optional<? extends JExpression> $default) {
        final var field = property.getKey();
        final var $field = property.getValue();
        final String javadoc;
        if ($field.type().isPrimitive()) {
            javadoc = PRIMITIVE_FIELD.format(javadocNameOf(field.parent()), javadocNameOf($field));
        } else if ($default.isPresent()) {
            javadoc = DEFAULTED_FIELD.format(javadocNameOf(field.parent()), javadocNameOf($field), render($default.get()));
        } else if (isRequired(field)) {
            assertThat($default).isNotPresent();
            javadoc = REQUIRED_FIELD.format(javadocNameOf(field.parent()), javadocNameOf($field));
            final var $IllegalArgumentException = outlineOf(field).getCodeModel().ref(IllegalArgumentException.class);
            assertThat(doesThrow($setter, $IllegalArgumentException)).isTrue();
            if (!$setter.javadoc().addThrows($IllegalArgumentException).contains(ILLEGAL_ARGUMENT.text())) {
                javadocSection($setter.javadoc().addThrows($IllegalArgumentException)).append(ILLEGAL_ARGUMENT.text());
            }
        } else {
            assertThat($default).isNotPresent();
            assertThat(isOptional(field)).isTrue();
            javadoc = OPTIONAL_FIELD.format(javadocNameOf(field.parent()), javadocNameOf($field));
        }
        javadocSection($setter.javadoc().addParam($field)).append(javadoc);
    }

    /**
     * Checks whether or not a given amount of fields contains a candidate causing an {@link IllegalArgumentException} when generating the according fields assignment code. Since
     * the generated code may or may not be aware of default values, this behaviour has to be specified as an additional parameter.
     *
     * @param properties
     *            the amount of fields to analyse
     * @param enableDefault
     *            a flag enabling/disabling the existence of default values
     * @return the subset of all fields that are able to cause an {@link IllegalArgumentException} within their according generated field assignment code
     */
    protected static final Map<FieldOutline, JFieldVar> filterIllegalArgumentExceptionCandidates(final Map<? extends FieldOutline, ? extends JFieldVar> properties, final boolean enableDefault) {
        final var candidates = new LinkedHashMap<FieldOutline, JFieldVar>();
        for (final Entry<? extends FieldOutline, ? extends JFieldVar> property : properties.entrySet()) {
            final var field = property.getKey();
            final var $field = property.getValue();
            final var $default = enableDefault ? defaultExpressionFor(field) : Optional.empty();
            if ($field.type().isPrimitive()) {
                // not a candidate
            } else if ($default.isPresent()) {
                // not a candidate
            } else if (isRequired(field)) {
                assertThat($default).isNotPresent();
                // this is a candidate
                candidates.put(field, $field);
            } else {
                assertThat($default).isNotPresent();
                assertThat(isOptional(field)).isTrue();
                // not a candidate
            }
        }
        return candidates;
    }

}
