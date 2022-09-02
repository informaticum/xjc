package de.informaticum.xjc.util;

import static com.sun.codemodel.JExpr._new;
import static com.sun.codemodel.JExpr._null;
import static com.sun.codemodel.JExpr._super;
import static com.sun.codemodel.JExpr._this;
import static com.sun.codemodel.JExpr.cast;
import static com.sun.codemodel.JExpr.direct;
import static de.informaticum.xjc.util.Assertions.assertTrue;
import static de.informaticum.xjc.util.IterationUtil.iterableOf;
import static de.informaticum.xjc.util.IterationUtil.streamOf;
import static de.informaticum.xjc.util.ReflectionUtil.invokeInternalMethod;
import static de.informaticum.xjc.util.ReflectionUtil.readInternalField;
import static java.lang.String.format;
import static java.lang.String.join;
import static java.util.Arrays.stream;
import static java.util.Collections.emptyList;
import static java.util.Collections.emptyMap;
import static java.util.Collections.emptyNavigableSet;
import static java.util.Collections.emptySet;
import static java.util.Collections.emptySortedSet;
import static java.util.Collections.unmodifiableCollection;
import static java.util.Collections.unmodifiableList;
import static java.util.Collections.unmodifiableMap;
import static java.util.Collections.unmodifiableNavigableSet;
import static java.util.Collections.unmodifiableSet;
import static java.util.Collections.unmodifiableSortedSet;
import static java.util.List.of;
import static java.util.stream.Collectors.toList;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.Set;
import java.util.SortedSet;
import java.util.stream.Collectors;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.lang.model.SourceVersion;
import com.sun.codemodel.JClass;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JCommentPart;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JDocComment;
import com.sun.codemodel.JExpression;
import com.sun.codemodel.JFormatter;
import com.sun.codemodel.JGenerable;
import com.sun.codemodel.JInvocation;
import com.sun.codemodel.JMethod;
import com.sun.codemodel.JMod;
import com.sun.codemodel.JMods;
import com.sun.codemodel.JPackage;
import com.sun.codemodel.JType;
import com.sun.codemodel.JTypeVar;
import com.sun.codemodel.JVar;
import javax.xml.bind.JAXBElement;

/**
 * Util class (technically a non-instantiable enum container) to provide some helper functions according to {@code com.sun.codemodel.*} types.
 */
public enum CodeModelAnalysis {
    ;

    /*pkg*/ static final String ATTHROWS_FIELD = "atThrows";
    /*pkg*/ static final String ATPARAMS_FIELD = "atParams";
    /*pkg*/ static final String GETTHROWS_METHOD = "getThrows";
    /*pkg*/ static final String JDOC_FIELD = "jdoc";
    /*pkg*/ static final String OUTER_FIELD = "outer";

    private static final JClass[] DIAMOND = {};

    /**
     * Syntactic sugar, actually just a synonym of {@link com.sun.codemodel.JExpr#_super()}.
     */
    public static final JExpression $super = _super();

    /**
     * Syntactic sugar, actually just a synonym of {@link com.sun.codemodel.JExpr#_this()}.
     */
    public static final JExpression $this = _this();

    /**
     * Syntactic sugar, actually just a synonym of {@link com.sun.codemodel.JExpr#_null()}.
     */
    public static final JExpression $null = _null();

    private static boolean hasModifier(final JMods mods, final int lookup) {
        return (mods.getValue() & lookup) != 0;
    }

    /**
     * Checks whether or not a given {@linkplain JMods modifier group} includes the {@link JMod#PUBLIC} value.
     * 
     * @param mods
     *            the modifier group to analyse
     * @return {@code true} iff the given modifier group includes {@code public}
     * @see #isProtected(JMods)
     * @see #isPrivate(JMods)
     * @see #isFinal(JMods)
     * @see #isStatic(JMods)
     * @see JMods#isAbstract()
     * @see JMods#isNative()
     * @see JMods#isSynchronized()
     * @see #isTransient(JMods)
     * @see #isVolatile(JMods)
     */
    public static boolean isPublic(final JMods mods) {
        return hasModifier(mods, JMod.PUBLIC);
    }

    /**
     * Checks whether or not a given {@linkplain JMods modifier group} includes the {@link JMod#PROTECTED} value.
     * 
     * @param mods
     *            the modifier group to analyse
     * @return {@code true} iff the given modifier group includes {@code protected}
     * @see #isPublic(JMods)
     * @see #isPrivate(JMods)
     * @see #isFinal(JMods)
     * @see #isStatic(JMods)
     * @see JMods#isAbstract()
     * @see JMods#isNative()
     * @see JMods#isSynchronized()
     * @see #isTransient(JMods)
     * @see #isVolatile(JMods)
     */
    public static boolean isProtected(final JMods mods) {
        return hasModifier(mods, JMod.PROTECTED);
    }

    /**
     * Checks whether or not a given {@linkplain JMods modifier group} includes the {@link JMod#PRIVATE} value.
     * 
     * @param mods
     *            the modifier group to analyse
     * @return {@code true} iff the given modifier group includes {@code private}
     * @see #isPublic(JMods)
     * @see #isProtected(JMods)
     * @see #isFinal(JMods)
     * @see #isStatic(JMods)
     * @see JMods#isAbstract()
     * @see JMods#isNative()
     * @see JMods#isSynchronized()
     * @see #isTransient(JMods)
     * @see #isVolatile(JMods)
     */
    public static boolean isPrivate(final JMods mods) {
        return hasModifier(mods, JMod.PRIVATE);
    }

    /**
     * Checks whether or not a given {@linkplain JMods modifier group} includes the {@link JMod#FINAL} value.
     * 
     * @param mods
     *            the modifier group to analyse
     * @return {@code true} iff the given modifier group includes {@code final}
     * @see #isPublic(JMods)
     * @see #isProtected(JMods)
     * @see #isPrivate(JMods)
     * @see #isStatic(JMods)
     * @see JMods#isAbstract()
     * @see JMods#isNative()
     * @see JMods#isSynchronized()
     * @see #isTransient(JMods)
     * @see #isVolatile(JMods)
     */
    public static boolean isFinal(final JMods mods) {
        return hasModifier(mods, JMod.FINAL);
    }

    /**
     * Checks whether or not a given {@linkplain JMods modifier group} includes the {@link JMod#STATIC} value.
     * 
     * @param mods
     *            the modifier group to analyse
     * @return {@code true} iff the given modifier group includes {@code static}
     * @see #isPublic(JMods)
     * @see #isProtected(JMods)
     * @see #isPrivate(JMods)
     * @see #isFinal(JMods)
     * @see JMods#isAbstract()
     * @see JMods#isNative()
     * @see JMods#isSynchronized()
     * @see #isTransient(JMods)
     * @see #isVolatile(JMods)
     */
    public static boolean isStatic(final JMods mods) {
        return hasModifier(mods, JMod.STATIC);
    }

    /**
     * Checks whether or not a given {@linkplain JMods modifier group} includes the {@link JMod#TRANSIENT} value.
     * 
     * @param mods
     *            the modifier group to analyse
     * @return {@code true} iff the given modifier group includes {@code transient}
     * @see #isPublic(JMods)
     * @see #isProtected(JMods)
     * @see #isPrivate(JMods)
     * @see #isFinal(JMods)
     * @see #isStatic(JMods)
     * @see JMods#isAbstract()
     * @see JMods#isNative()
     * @see JMods#isSynchronized()
     * @see #isVolatile(JMods)
     */
    public static boolean isTransient(final JMods mods) {
        return hasModifier(mods, JMod.TRANSIENT);
    }

    /**
     * Checks whether or not a given {@linkplain JMods modifier group} includes the {@link JMod#VOLATILE} value.
     * 
     * @param mods
     *            the modifier group to analyse
     * @return {@code true} iff the given modifier group includes {@code volatile}
     * @see #isPublic(JMods)
     * @see #isProtected(JMods)
     * @see #isPrivate(JMods)
     * @see #isFinal(JMods)
     * @see #isStatic(JMods)
     * @see JMods#isAbstract()
     * @see JMods#isNative()
     * @see JMods#isSynchronized()
     * @see #isTransient(JMods)
     */
    public static boolean isVolatile(final JMods mods) {
        return hasModifier(mods, JMod.VOLATILE);
    }

    /**
     * Returns the erasure of all types.
     * 
     * @param $types
     *            the given types
     * @return the erasure of all types
     * @see JType#erasure()
     */
    public static JType[] erasure(final JType... $types) {
        return stream($types).map(JType::erasure).toArray(JType[]::new);
    }

    /**
     * Checks whether or not a given {@linkplain JType type} represents any of {@link OptionalDouble}, {@link OptionalInt}, or {@link OptionalLong}.
     * 
     * @param $type
     *            the type to analyse
     * @return {@code true} iff the given type is assignable to {@link OptionalDouble}, {@link OptionalInt}, or {@link OptionalLong}
     */
    public static final boolean isPrimitiveOptionalType(final JType $type) {
        final var $model = $type.owner();
        final var $raw = $type.erasure();
        return $model.ref(OptionalDouble.class).equals($raw) || $model.ref(OptionalInt.class).equals($raw) || $model.ref(OptionalLong.class).equals($raw);
    }

    /**
     * Checks whether or not a given {@linkplain JType type} represents any of {@link OptionalDouble}, {@link OptionalInt}, {@link OptionalLong}, or {@link Optional}.
     * 
     * @param $type
     *            the type to analyse
     * @return {@code true} iff the given type is assignable to {@link OptionalDouble}, {@link OptionalInt}, {@link OptionalLong}, or {@link Optional}
     */
    public static final boolean isOptionalType(final JType $type) {
        final var $model = $type.owner();
        final var $raw = $type.erasure();
        return isPrimitiveOptionalType($type) || $model.ref(Optional.class).equals($raw);
    }

    /**
     * Identifies the according {@code OptionalX} container class for the given {@linkplain JType type}.
     * 
     * @param $type
     *            the type to analyse
     * @return the according optional type (i.e., {@link JClass} of either {@link OptionalDouble} for {@code double}/{@link Double} type, {@link OptionalInt} for
     *         {@code int}/{@link Integer} type, {@link OptionalLong} for {@code long}/{@link Long} type, or {@link Optional Optional&lt;T&gt;} in any other case)
     */
    public static final JClass optionalTypeFor(final JType $type) {
        final var $model = $type.owner();
        final var $primitive = $type.unboxify();
        if ($model.DOUBLE.equals($primitive)) {
            assertTrue(OptionalDouble.empty().isEmpty(), "OptionalDouble#empty() must not have any value.");
            assertTrue(OptionalDouble.of(0.0d).getAsDouble() == 0.0d, "OptionalDouble#of(0.0d) must have the given value.");
            return $model.ref(OptionalDouble.class);
        } else if ($model.INT.equals($primitive)) {
            assertTrue(OptionalInt.empty().isEmpty(), "OptionalInt#empty() must not have any value.");
            assertTrue(OptionalInt.of(0).getAsInt() == 0, "OptionalInt#of(0) must have the given value.");
            return $model.ref(OptionalInt.class);
        } else if ($model.LONG.equals($primitive)) {
            assertTrue(OptionalLong.empty().isEmpty(), "OptionalLong#empty() must not have any value.");
            assertTrue(OptionalLong.of(0L).getAsLong() == 0L, "OptionalLong#of(0L) must have the given value.");
            return $model.ref(OptionalLong.class);
        } else {
            assertTrue(Optional.empty().isEmpty(), "Optional#empty() must not have any value.");
            assertTrue(Optional.of("").get().isEmpty(), "Optional#of(\"\") must have the given value.");
            return $model.ref(Optional.class).narrow($type.boxify());
        }
    }

    /**
     * Identifies the according {@linkplain JType value type} represented by the given {@code OptionalX} container class. If there is such a value type, an {@link Optional} of that
     * value type is returned. If the given {@linkplain JClass class} neither represents {@link OptionalDouble}, {@link OptionalInt}, {@link OptionalLong}, nor {@link Optional
     * Optional&lt;T&gt;} an {@linkplain Optional#empty() empty Optional} is returned.
     * 
     * @param $Class
     *            the {@code OptionalX} container class to deoptionalise
     * @return the deoptionalised type of the given class (i.e., {@link com.sun.codemodel.JCodeModel#DOUBLE double}/{@link com.sun.codemodel.JCodeModel#INT
     *         int}/{@link com.sun.codemodel.JCodeModel#LONG long} for {@link OptionalDouble}/{@link OptionalInt}/{@link OptionalLong}, or {@code T} for bound {@link Optional
     *         Optional&lt;T&gt;}, or {@code Object} for wildcard {@code Optional}/unbound {@code Optional})
     */
    public static final Optional<JType> deoptionalisedTypeFor(final JClass $Class) {
        final var $model = $Class.owner();
        final var $Raw = $Class.erasure();
        if ($model.ref(OptionalDouble.class).equals($Raw)) {
            return Optional.of($model.DOUBLE);
        } else if ($model.ref(OptionalInt.class).equals($Raw)) {
            return Optional.of($model.INT);
        } else if ($model.ref(OptionalLong.class).equals($Raw)) {
            return Optional.of($model.LONG);
        } else if ($model.ref(Optional.class).equals($Raw)) {
            final var $Narrowed = $Class.getTypeParameters();
            if ($Narrowed.isEmpty()) {
                return Optional.of($model.ref(Object.class));
            } else {
                assertTrue($Narrowed.size() == 1, () -> "An Optional must have exactly one type parameter, but found: " + $Narrowed);
                return Optional.of($Narrowed.get(0));
            }
        } else {
            return Optional.empty();
        }
    }

    /**
     * The supported collection kinds, each with the according JDK factories and implementation types used within the generated code. Each factory is also anchored by a
     * check (a method reference resp. lambda that is executed on usage), so a modified JDK factory is noticed at compile time resp. run time.
     */
    private static enum CollectionKind {
        // the order matters: the kinds are declared from the most specific to the most general one, and the first assignable kind wins
        NAVIGABLE_SET(NavigableSet.class,
                      "emptyNavigableSet", Collections::emptyNavigableSet,
                      TreeSet.class, TreeSet::new, () -> new TreeSet<>(emptySortedSet()),
                      "unmodifiableNavigableSet", () -> unmodifiableNavigableSet(emptyNavigableSet())),
        SORTED_SET(SortedSet.class,
                   "emptySortedSet", Collections::emptySortedSet,
                   TreeSet.class, TreeSet::new, () -> new TreeSet<>(emptySortedSet()),
                   "unmodifiableSortedSet", () -> unmodifiableSortedSet(emptySortedSet())),
        SET(Set.class,
            "emptySet", Collections::emptySet,
            HashSet.class, HashSet::new, () -> new HashSet<>(emptySet()),
            "unmodifiableSet", () -> unmodifiableSet(emptySet())),
        LIST(List.class,
             "emptyList", Collections::emptyList,
             ArrayList.class, ArrayList::new, () -> new ArrayList<>(emptyList()),
             "unmodifiableList", () -> unmodifiableList(emptyList())),
        COLLECTION(Collection.class,
                   "emptyList", Collections::emptyList,
                   ArrayList.class, ArrayList::new, () -> new ArrayList<>(emptyList()),
                   "unmodifiableCollection", () -> unmodifiableCollection(emptyList()));
        // TODO: Handle <a href="https://docs.oracle.com/javase/tutorial/jaxb/intro/custom.html">jxb:globalBindings collectionType="java.util.Vector"</a> accordingly

        private final Class<?> interfaceType;
        private final String emptyImmutableFactory;
        private final Supplier<? extends Collection<?>> emptyImmutableCheck;
        private final Class<?> modifiableType;
        private final Supplier<? extends Collection<?>> modifiableCheck;
        private final Supplier<? extends Collection<?>> copyCheck;
        private final String unmodifiableViewFactory;
        private final Supplier<? extends Collection<?>> unmodifiableViewCheck;

        private CollectionKind(final Class<?> interfaceType,
                               final String emptyImmutableFactory, final Supplier<? extends Collection<?>> emptyImmutableCheck,
                               final Class<?> modifiableType, final Supplier<? extends Collection<?>> modifiableCheck, final Supplier<? extends Collection<?>> copyCheck,
                               final String unmodifiableViewFactory, final Supplier<? extends Collection<?>> unmodifiableViewCheck) {
            this.interfaceType = interfaceType;
            this.emptyImmutableFactory = emptyImmutableFactory;
            this.emptyImmutableCheck = emptyImmutableCheck;
            this.modifiableType = modifiableType;
            this.modifiableCheck = modifiableCheck;
            this.copyCheck = copyCheck;
            this.unmodifiableViewFactory = unmodifiableViewFactory;
            this.unmodifiableViewCheck = unmodifiableViewCheck;
        }

    }

    /**
     * @param $type
     *            the type to analyse
     * @return the most specific collection kind the given type is assignable to (empty if the type is not a collection type)
     */
    private static final Optional<CollectionKind> collectionKindOf(final JType $type) {
        final var $model = $type.owner();
        final var $Raw = $type.boxify().erasure();
        // TODO: Optional<T> instead of IllegalArgumentException within the according factory methods
        return stream(CollectionKind.values()).filter(kind -> $model.ref(kind.interfaceType).isAssignableFrom($Raw)).findFirst();
    }

    /**
     * Checks whether or not a given {@linkplain JType type} represents a {@link Collection} type.
     * 
     * @param $type
     *            the type to analyse
     * @return {@code true} iff the given type is assignable to {@link Collection}
     */
    public static final boolean isCollectionType(final JType $type) {
        return collectionKindOf($type).isPresent();
    }

    /**
     * Identifies/supposes the first type parameter for the given class. If there is no type parameter, {@link Object} is supposed. If there is exactly one type parameter, that
     * parameter is returned. If there is more than one type parameter, the first parameter is returned.
     * 
     * @param $Class
     *            the class to analyse
     * @return the identified/supposed type parameter
     */
    public static final JClass typeParameterOf(final JClass $Class) {
        final var $model = $Class.owner();
        final var $Narrowed = $Class.getTypeParameters();
        if ($Narrowed.isEmpty()) {
            return $model.ref(Object.class);
        } else {
            return $Narrowed.get(0);
        }
    }

    /**
     * Generates the according PECS-compliant producer type (covariance) for the given parameterised type. For example, {@code List<String>} becomes {@code List<? extends String>}.
     * If the given type is not parameterised or is primitive, it will be returned immediately.
     * 
     * @param $type
     *            the given parameterised type
     * @return the according PECS-compliant producer type
     */
    public static final JType pecsProducerTypeOf(final JType $type) {
        final var $model = $type.owner();
        final var $JAXBElement = $model.ref(JAXBElement.class);
        final var $Class = $type.boxify();
        final var typeParameters = $Class.getTypeParameters();
        if (typeParameters.isEmpty()) {
            return $type;
        } else if ($JAXBElement.isAssignableFrom($Class.erasure())) {
            // TODO: Learn more about the nature of JAXBElement<X> parameters. When/Why do they appear?
            return $type;
        } else {
            // TODO: Do not build wildcard type of already-wildcard type
            return $Class.erasure().narrow(typeParameters.stream().map(JClass::wildcard).collect(toList()));
        }
    }

    /**
     * Returns the expression to create an unmodifiable empty instance of the given collection type.
     *
     * @param $type
     *            the collection type to analyse
     * @return the according invocation code to create an unmodifiable empty instance of the given type
     * @throws IllegalArgumentException
     *             iff there is no empty-collection instance of the given type
     */
    public static final JInvocation emptyImmutableInstanceOf(final JType $type)
    throws IllegalArgumentException {
        final var kind = collectionKindOf($type).orElseThrow(() -> new IllegalArgumentException("There is no empty-collection instance of type " + $type));
        assertTrue(kind.emptyImmutableCheck.get().isEmpty(), () -> "Collections#" + kind.emptyImmutableFactory + "() must be empty.");
        return $type.owner().ref(Collections.class).staticInvoke(kind.emptyImmutableFactory);
    }

    /**
     * Returns the expression to create a modifiable empty instance of the given collection type.
     *
     * @param $type
     *            the collection type to analyse
     * @return the according invocation code to create a modifiable empty instance of the given type
     * @throws IllegalArgumentException
     *             iff there is no default-collection instance of the given type
     */
    public static final JInvocation emptyModifiableInstanceOf(final JType $type)
    throws IllegalArgumentException {
        final var kind = collectionKindOf($type).orElseThrow(() -> new IllegalArgumentException("There is no default-collection instance of type " + $type));
        assertTrue(kind.modifiableCheck.get().isEmpty(), () -> "A new instance of " + kind.modifiableType.getName() + " must be empty.");
        return _new($type.owner().ref(kind.modifiableType).narrow(DIAMOND));
    }

    /**
     * Returns the expression to create a modifiable copy of a collection of the given type. The original collection must be appended as argument.
     *
     * @param $type
     *            the collection type to analyse
     * @return the according invocation code to create a factory for a modifiable copy instance of the given type
     * @throws IllegalArgumentException
     *             if there is no copy-collection factory for the given type
     */
    public static final JInvocation copyFactoryFor(final JType $type)
    throws IllegalArgumentException {
        final var kind = collectionKindOf($type).orElseThrow(() -> new IllegalArgumentException("There is no copy-collection factory for type " + $type));
        assertTrue(kind.copyCheck.get().isEmpty(), () -> "The copy of an empty collection as " + kind.modifiableType.getName() + " must be empty.");
        return _new($type.owner().ref(kind.modifiableType).narrow(DIAMOND));
    }

    /**
     * Returns the expression to create an unmodifiable view of a collection of the given type. The original collection must be appended as argument.
     *
     * @param $type
     *            the collection type to analyse
     * @return the according invocation code to create a factory for an unmodifiable view instance of the given type
     * @throws IllegalArgumentException
     *             if there is no unmodifiable-view-collection factory for the given type
     */
    public static final JInvocation unmodifiableViewFactoryFor(final JType $type)
    throws IllegalArgumentException {
        final var kind = collectionKindOf($type).orElseThrow(() -> new IllegalArgumentException("There is no unmodifiable-view-collection factory for type " + $type));
        assertTrue(kind.unmodifiableViewCheck.get().isEmpty(), () -> "Collections#" + kind.unmodifiableViewFactory + "(...) must be empty for an empty collection.");
        return $type.owner().ref(Collections.class).staticInvoke(kind.unmodifiableViewFactory);
    }

    /**
     * This method returns the clone expression for the given type and for the given actual {@linkplain JExpression expression} if such a clone expression exists. In detail, this
     * means (in order):
     * <dl>
     * <dt>for any array</dt>
     * <dd>a shallow {@linkplain Object#clone() clone} but not a deep clone (multi-dimensional arrays are not cloned in deep, neither are the arrays' elements),</dd>
     * <dt>for any {@link Cloneable} type</dt>
     * <dd>a clone of this instance (either shallow or deep clone, depending on the specific internal {@link Object#clone()} implementation),</dd>
     * <dt>for any collection type</dt>
     * <dd>a {@linkplain de.informaticum.xjc.util.CodeModelAnalysis#copyFactoryFor(JType) modifiable} collection copy</dd>
     * <dd>(note, the copy most likely won't be a real clone as the collection type may differ and collection elements won't be cloned),</dd>
     * <dt>in any other case</dt>
     * <dd>the {@linkplain Optional#empty() empty Optional} is returned.</dd>
     * </dl>
     *
     * Note: The generated expression most likely cannot deal with a {@code null} argument accordingly.
     *
     * @param $type
     *            the type to analyse
     * @param $expression
     *            the actual expression
     * @return an {@link Optional} holding the clone expression for the actual expression if such a clone expression exists; the {@linkplain Optional#empty() empty Optional}
     *         otherwise
     */
    public static final Optional<JExpression> cloneExpressionFor(final JType $type, final JExpression $expression) {
        if ($type.isArray()) {
            // TODO: Deep copy (instead of shallow copy) for multi-dimensional arrays; Or even further, cloning the array's elements in general (a.k.a. deep clone)
            return Optional.of(cast($type, $expression.invoke("clone")));
        } else if ($type.owner().ref(Cloneable.class).isAssignableFrom($type.boxify())) {
            // TODO: Get deep clone (instead of shallow copy) even if the original type does not? (for example ArrayList#clone() only returns a shallow copy)
            return Optional.of(cast($type, $expression.invoke("clone")));
        } else if (isCollectionType($type)) {
            // TODO: Cloning the collection's elements (a.k.a. deep clone instead of shallow copy)
            return Optional.of(copyFactoryFor($type).arg($expression));
// TODO } else if ($type instanceof JDefinedClass /* copy-constructor? */) {
//          final var $class = (JDefinedClass) $type;
//          final var model = $type.owner();
//          final var $AnonymousUnary = model.anonymousClass(model.ref(UnaryOperator.class).narrow($class));
//          final var $apply = $AnonymousUnary.method(JMod.PUBLIC, $class, "apply");
//          $apply.annotate(Override.class);
//          $apply.javadoc().append("@implNote This implementation queries the actual class and tries to invoke the copy constructor. If no such constructor exists or cannot be
//          invoked for any reason, the original value is returned."); final var $arg = $apply.param($type, "arg");
//          final var $reflectiveInvocation = $apply.body()._try();
//          $reflectiveInvocation.body()._return($arg.invoke("getClass").invoke("getConstructor").arg($arg.invoke("getClass")).invoke("newInstance").arg($arg));
//          final var $fallback = $reflectiveInvocation._catch(model.ref(Exception.class));
//          $fallback.param("any").mods().setFinal(true);
//          $fallback.body()._return($arg);
//          return Optional.of(JExpr._new($AnonymousUnary).invoke("apply").arg($expression));
// TODO } else if (copy-factory-method (in some util class)?) {
        }
        return Optional.empty();
    }

    /**
     * Returns the {@linkplain #cloneExpressionFor(JType, JExpression) clone expression} for the given expression of the given type, but creates a collection copy as an instance of
     * the given collection class (if any). Such collection class (e.g., {@code java.util.Vector}) may be configured for XJC (global binding customisation {@code collectionType}),
     * and the copy shall keep this class (and its behaviour). Since XJC only requires a default constructor of such a class (but not a copy constructor; e.g.,
     * {@link java.util.Stack} has none), the copy is collected into a new instance: {@code expression.stream().collect(Collectors.toCollection(java.util.Vector::new))}. (As the
     * code model does not support method references, the constructor reference is rendered directly, with the fully qualified class name.)
     *
     * Note: The generated expression most likely cannot deal with a {@code null} argument accordingly.
     *
     * @param $type
     *            the type to analyse
     * @param $expression
     *            the actual expression
     * @param $collectionClass
     *            the collection class of the copy if the type is a collection type; the {@linkplain Optional#empty() empty Optional} for the default collection class
     * @return an {@link Optional} holding the clone expression for the actual expression if such a clone expression exists; the {@linkplain Optional#empty() empty Optional}
     *         otherwise
     */
    public static final Optional<JExpression> cloneExpressionFor(final JType $type, final JExpression $expression, final Optional<? extends JClass> $collectionClass) {
        if (!$type.isArray() && isCollectionType($type) && $collectionClass.isPresent()) {
            final var $constructorReference = direct($collectionClass.get().erasure().fullName() + "::new");
            return Optional.of($expression.invoke("stream").invoke("collect").arg($type.owner().ref(Collectors.class).staticInvoke("toCollection").arg($constructorReference)));
        }
        return cloneExpressionFor($type, $expression);
    }

    /**
     * Inspects a specific {@linkplain JTypeVar type variable} within the scope of the given method. Such type variable may be declared directly at the method, or at the enclosing
     * class, or at any outer class if nested.
     *
     * @param $scope
     *            the scoping method
     * @param stvn
     *            the simple type variable name
     * @return the specific type variable if it exists
     * @throws IllegalArgumentException
     *             if the given name is not a valid type identifier
     */
    public static final Optional<JTypeVar> getTypeVariable(final JMethod $scope, final String stvn)
    throws IllegalArgumentException {
        if (SourceVersion.isIdentifier(stvn)) {
            if (!SourceVersion.isKeyword(stvn)) {
                final var $typeVars = stream($scope.typeParams());
                final var $lookup = $typeVars.filter($tv -> $tv.name().equals(stvn));
                final var $result = $lookup.findFirst();
                return $result.or(() -> getTypeVariable(enclosingClass($scope), stvn));
            } else {
                throw new IllegalArgumentException(format("Illegally, the given type variable name [%s] is a keyword in Java %s!", stvn, SourceVersion.latest()));
            }
        } else {
            throw new IllegalArgumentException(format("Illegally, the given type variable name [%s] is not a syntactically valid identifier (simple name) in Java %s!", stvn, SourceVersion.latest()));
        }
    }

    /**
     * Inspects a specific {@linkplain JTypeVar type variable} within the scope of the given class. Such type variable may be declared directly at the enclosing class, or at any
     * outer class if nested.
     *
     * @param $Scope
     *            the scoping class
     * @param stvn
     *            the simple type variable name
     * @return the specific type variable if it exists
     * @throws IllegalArgumentException
     *             if the given name is not a valid type identifier
     */
    public static final Optional<JTypeVar> getTypeVariable(final JDefinedClass $Scope, final String stvn)
    throws IllegalArgumentException {
        if (SourceVersion.isIdentifier(stvn)) {
            if (!SourceVersion.isKeyword(stvn)) {
                final var $typeVars = stream($Scope.typeParams());
                final var $lookup = $typeVars.filter($tv -> $tv.name().equals(stvn));
                final var $result = $lookup.findFirst();
                return $result.or(() -> {
                    final var $parent = $Scope.parentContainer();
                    if ($parent.isClass()) {
                        assertTrue($parent instanceof JDefinedClass, () -> "The parent container of the class [" + $Scope.fullName() + "] must be a defined class, too.");
                        return getTypeVariable((JDefinedClass) $parent, stvn);
                    } else {
                        return Optional.empty();
                    }
                });
            } else {
                throw new IllegalArgumentException(format("Illegally, the given type variable name [%s] is a keyword in Java %s!", stvn, SourceVersion.latest()));
            }
        } else {
            throw new IllegalArgumentException(format("Illegally, the given type variable name [%s] is not a syntactically valid identifier (simple name) in Java %s!", stvn, SourceVersion.latest()));
        }
    }

    /**
     * Inspects a specific {@linkplain JDefinedClass defined class} within the scope of the given code model. This method also finds nested classes.
     *
     * @param $model
     *            the code model to use for lookup
     * @param fqcn
     *            the fully qualified class name
     * @return the according defined class
     * @throws IllegalArgumentException
     *             if the given name is not a syntactically valid qualified name
     */
    public static final Optional<JDefinedClass> getDefinedClass(final JCodeModel $model, final String fqcn)
    throws IllegalArgumentException {
        if (SourceVersion.isName(fqcn)) {
            for (final var $package : iterableOf($model.packages())) {
                final var prefix = $package.isUnnamed(/* a.k.a. is root package */) ? "" : $package.name() + ".";
                if (fqcn.startsWith(prefix)) {
                    final var hierarchySuffix = fqcn.substring(prefix.length());
                    final var hierarchyNesting = hierarchySuffix.split("\\.");
                    final var lookup = find($package, hierarchyNesting);
                    if (lookup != null) {
                        return Optional.of(lookup);
                    }
                }
            }
            return Optional.empty();
        } else {
            throw new IllegalArgumentException(format("Illegally, the given FQCN [%s] is not a syntactically valid qualified name in Java %s!", fqcn, SourceVersion.latest()));
        }
    }

    private static JDefinedClass find(final JPackage $package, final String[] hierarchyNesting) {
        assert $package != null;
        assert hierarchyNesting != null;
        assert hierarchyNesting.length > 0;
        final var nesting = new ArrayList<>(of(hierarchyNesting));
        final var hit = $package._getClass(nesting.get(0));
        if (hit == null) {
            return null;
        } else {
            nesting.remove(0);
            return find(hit, nesting);
        }
    }

    private static JDefinedClass find(final JDefinedClass $Class, final List<String> hierarchyNesting) {
        assert $Class != null;
        assert hierarchyNesting != null;
        if (hierarchyNesting.isEmpty()) {
            return $Class;
        } else {
            final var hit = getEmbeddedClass($Class, hierarchyNesting.get(0));
            if (hit.isPresent()) {
                hierarchyNesting.remove(0);
                return find(hit.get(), hierarchyNesting);
            } else {
                return null;
            }
        }
    }

    /**
     * Inspects a specific {@linkplain JClass class} within the scope of the given code model. The return value is either (a) a currently {@linkplain JDefinedClass created class},
     * or (b) an {@linkplain com.sun.codemodel.JCodeModel.JReferencedClass existing Java class} identified by the given FQCN, or (c) is {@linkplain com.sun.codemodel.JDirectClass
     * unknown} to the current code generating process.
     *
     * @implNote This implementation is way better than {@link JCodeModel#_getClass(String)} because it can find nested classes.
     * @param $model
     *            the code model to use for lookup
     * @param fqcn
     *            the fully qualified class name
     * @return the according class
     * @throws IllegalArgumentException
     *             if the given name is not a syntactically valid qualified name
     */
    public static final JClass getClass(final JCodeModel $model, final String fqcn)
    throws IllegalArgumentException {
        return getDefinedClass($model, fqcn).map($Class -> (JClass) $Class).orElseGet(() -> $model.ref(fqcn));
    }

    /**
     * Inspects the default constructor of the given class.
     *
     * @param $Class
     *            the class to analyse
     * @return the default constructor if it exists
     */
    public static final Optional<JMethod> getConstructor(final JDefinedClass $Class) {
        final var $types = new JType[0];
        return getConstructor($Class, $types);
    }

    /**
     * Inspects a specific value constructor of the given class.
     *
     * @param $Class
     *            the class to analyse
     * @param argumentTypes
     *            the constructor's signature types
     * @return the specific value constructor if it exists
     */
    public static final Optional<JMethod> getConstructor(final JDefinedClass $Class, final Class<?>... argumentTypes) {
        final var $types = stream(argumentTypes).map($Class.owner()::_ref).toArray(JType[]::new);
        return getConstructor($Class, $types);
    }

    /**
     * Inspects a specific value constructor of the given class.
     *
     * @param $Class
     *            the class to analyse
     * @param $argumentTypes
     *            the constructor's signature types
     * @return the specific value constructor if it exists
     */
    public static final Optional<JMethod> getConstructor(final JDefinedClass $Class, final JVar... $argumentTypes) {
        final var $types = stream($argumentTypes).map(JVar::type).toArray(JType[]::new);
        return getConstructor($Class, $types);
    }

    /**
     * Inspects a specific value constructor of the given class.
     *
     * @param $Class
     *            the class to analyse
     * @param $argumentTypes
     *            the constructor's signature types
     * @return the specific value constructor if it exists
     */
    public static final Optional<JMethod> getConstructor(final JDefinedClass $Class, final Collection<? extends JVar> $argumentTypes) {
        final var $types = $argumentTypes.stream().map(JVar::type).toArray(JType[]::new);
        return getConstructor($Class, $types);
    }

    /**
     * Inspects a specific value constructor of the given class.
     *
     * @param $Class
     *            the class to analyse
     * @param $argumentTypes
     *            the constructor's signature types
     * @return the specific value constructor if it exists
     * @see JDefinedClass#getConstructor(JType[])
     */
    public static final Optional<JMethod> getConstructor(final JDefinedClass $Class, final JType... $argumentTypes) {
        var $constructor = $Class.getConstructor($argumentTypes);
        if ($constructor == null) {
            $constructor = $Class.getConstructor(erasure($argumentTypes));
        }
        return Optional.ofNullable($constructor);
    }

    /**
     * Looks for all constructors that match a specific predicate.
     *
     * @param $Class
     *            the class to analyse
     * @param filter
     *            the predicate to use when filtering the list of all constructors
     * @return a list of all constructors matching the given predicate
     */
    public static final List<JMethod> getConstructors(final JDefinedClass $Class, final Predicate<? super JMethod> filter) {
        return streamOf($Class.constructors()).filter(filter).collect(toList());
    }

    /**
     * Inspects a specific method of the given class.
     *
     * @param $Class
     *            the class to analyse
     * @param name
     *            the method name
     * @return the specific method if it exists
     */
    public static final Optional<JMethod> getMethod(final JDefinedClass $Class, final String name) {
        final var $types = new JType[0];
        return getMethod($Class, name, $types);
    }

    /**
     * Inspects a specific method of the given class.
     *
     * @param $Class
     *            the class to analyse
     * @param name
     *            the method name
     * @param argumentTypes
     *            the method's signature types
     * @return the specific method if it exists
     */
    public static final Optional<JMethod> getMethod(final JDefinedClass $Class, final String name, final Class<?>... argumentTypes) {
        final var $types = stream(argumentTypes).map($Class.owner()::_ref).toArray(JType[]::new);
        return getMethod($Class, name, $types);
    }

    /**
     * Inspects a specific method of the given class.
     *
     * @param $Class
     *            the class to analyse
     * @param name
     *            the method name
     * @param $argumentTypes
     *            the method's signature types
     * @return the specific method if it exists
     */
    public static final Optional<JMethod> getMethod(final JDefinedClass $Class, final String name, final JVar... $argumentTypes) {
        final var $types = stream($argumentTypes).map(JVar::type).toArray(JType[]::new);
        return getMethod($Class, name, $types);
    }

    /**
     * Inspects a specific method of the given class.
     *
     * @param $Class
     *            the class to analyse
     * @param name
     *            the method name
     * @param $argumentTypes
     *            the method's signature types
     * @return the specific method if it exists
     */
    public static final Optional<JMethod> getMethod(final JDefinedClass $Class, final String name, final Collection<? extends JVar> $argumentTypes) {
        final var $types = $argumentTypes.stream().map(JVar::type).toArray(JType[]::new);
        return getMethod($Class, name, $types);
    }

    /**
     * Inspects a specific method of the given class.
     *
     * @param $Class
     *            the class to analyse
     * @param name
     *            the method name
     * @param $argumentTypes
     *            the method's signature types
     * @return the specific method if it exists
     * @see JDefinedClass#getMethod(String, JType[])
     */
    public static final Optional<JMethod> getMethod(final JDefinedClass $Class, final String name, final JType... $argumentTypes) {
        var $method = $Class.getMethod(name, $argumentTypes);
        if ($method == null) {
            $method = $Class.getMethod(name, erasure($argumentTypes));
        }
        return Optional.ofNullable($method);
    }

    /**
     * Looks for all methods that match a specific predicate.
     *
     * @param $Class
     *            the class to analyse
     * @param filter
     *            the predicate to use when filtering the list of all methods
     * @return a list of all methods matching the given predicate
     */
    public static final List<JMethod> getMethods(final JDefinedClass $Class, final Predicate<? super JMethod> filter) {
        return $Class.methods().stream().filter(filter).collect(toList());
    }

    /**
     * Looks for an embedded class and returns it.
     *
     * @param $Class
     *            the class to analyse
     * @param name
     *            the name of the embedded class to look for
     * @return an {@link Optional} holding the embedded class if found; an {@linkplain Optional#empty() empty Optional} if not found
     */
    public static final Optional<JDefinedClass> getEmbeddedClass(final JDefinedClass $Class, final String name) {
        final var embedded = streamOf($Class.classes()).filter(c -> name.equals(c.name())).collect(toList());
        assertTrue(embedded.size() <= 1, () -> "The class [" + $Class.fullName() + "] must have at most one nested class [" + name + "].");
        return (embedded.isEmpty()) ? Optional.empty() : Optional.of(embedded.get(0)); 
    }

    /**
     * Checks whether or not the return type of a given {@linkplain JMethod method} is an {@linkplain #isOptionalType(JType) optional type}.
     * 
     * @param $method
     *            the method to analyse
     * @return {@code true} iff the given method's return type is assignable to {@link OptionalDouble}, {@link OptionalInt}, {@link OptionalLong}, or {@link Optional
     *         Optional&lt;T&gt;}
     */
    public static final boolean isOptionalMethod(final JMethod $method) {
        return isOptionalType($method.type());
    }

    /**
     * Checks whether or not the return type of a given {@linkplain JMethod method} is a {@linkplain #isCollectionType(JType) collection type}.
     * 
     * @param $method
     *            the method to analyse
     * @return {@code true} iff the given method's return type is assignable to {@link Collection}
     */
    public static final boolean isCollectionMethod(final JMethod $method) {
        return isCollectionType($method.type());
    }

    /**
     * As far as I can see a given {@link JMethod} does not tell about its enclosing class; Thus, this helper method reflectively inspects that enclosing class.
     * 
     * @param $method
     *            the method to analyse
     * @return the enclosing class
     */
    public static final JDefinedClass enclosingClass(final JMethod $method) {
        return readInternalField(JMethod.class, OUTER_FIELD, $method);
    }

    /**
     * As far as I can see a given {@link JMethod} does not tell about its enclosing package; Thus, this helper method reflectively inspects the package of the enclosing class.
     * 
     * @param $method
     *            the method to analyse
     * @return the enclosing package
     */
    public static final JPackage _package(final JMethod $method) {
        return enclosingClass($method)._package(); 
    }

    /**
     * I'm pretty sure, the {@code protected} modifier of {@link JMethod#owner()} is a bug! As an opposite example, {@link JType#owner()} is {@code public}, which is the very much
     * better design decision. However, lets deal with this situation and provide a custom Getter.
     * 
     * @param $method
     *            the method to analyse
     * @return the owner code model object
     */
    public static final JCodeModel owner(final JMethod $method) {
        return enclosingClass($method).owner(); 
    }

    /**
     * Reflectively inspects all exception classes currently thrown by the given {@linkplain JMethod method/constructor}.
     * 
     * @param $method
     *            the method/constructor to analyse
     * @return set of all exception types thrown by the given method/constructor
     */
    public static final Set<JClass> allThrows(final JMethod $method) {
        final Set<JClass> $throws = invokeInternalMethod(JMethod.class, GETTHROWS_METHOD, $method);
        return unmodifiableSet($throws);
    }

    /**
     * Reflectively identifies if a given {@linkplain JMethod method/constructor} throws a specific exception type.
     * 
     * @param $method
     *            the method/constructor to analyse
     * @param exception
     *            the exception type to look for 
     * @return {@code true} iff the method/constructor throws a specific exception type
     * @see #allThrows(JMethod)
     */
    public static final boolean doesThrow(final JMethod $method, final JClass exception) {
        return allThrows($method).contains(exception);
    }

    /**
     * Returns the (reflectively inspected) current {@link JDocComment} of the given {@link JMethod}. To be exact, it does not call the side-effect-containing
     * {@link JMethod#javadoc()}.
     * 
     * @param $method
     *            the method to analyse
     * @return the current {@link JDocComment} if existing
     */
    public static final Optional<JDocComment> currentJavadoc(final JMethod $method) {
        final JDocComment $javadoc = readInternalField(JMethod.class, JDOC_FIELD, $method);
        return Optional.ofNullable($javadoc);
    }

    /**
     * Returns the (reflectively inspected) current {@code @param} map of the given {@link JMethod}'s Javadoc. To be exact, it does not call the side-effect-containing
     * {@link JMethod#javadoc()}.
     * 
     * @param $method
     *            the method to analyse
     * @return the current {@code @param} map
     */
    public static final Map<String, JCommentPart> allJavadocParams(final JMethod $method) {
        final var javadoc = currentJavadoc($method);
        if (javadoc.isPresent()) {
            final Map<String, JCommentPart> $javadocParams = readInternalField(JDocComment.class, ATPARAMS_FIELD, javadoc.get());
            return unmodifiableMap($javadocParams);
        } else {
            return emptyMap(); 
        }
    }

    /**
     * Returns the (reflectively inspected) current {@code @throws} map of the given {@link JMethod}'s Javadoc. To be exact, it does not call the side-effect-containing
     * {@link JMethod#javadoc()}.
     * 
     * @param $method
     *            the method to analyse
     * @return the current {@code @throws} map
     */
    public static final Map<JClass,JCommentPart> allJavadocThrows(final JMethod $method) {
        final var javadoc = currentJavadoc($method);
        if (javadoc.isPresent()) {
            final Map<JClass,JCommentPart> $javadocThrows = readInternalField(JDocComment.class, ATTHROWS_FIELD, javadoc.get());
            return unmodifiableMap($javadocThrows);
        } else {
            return emptyMap(); 
        }
    }

    /**
     * Renders the given code component as Java code.
     *
     * @param $component
     *            the requested code component
     * @return the according Java code (generated by the component itself)
     * @see JGenerable#generate(JFormatter)
     */
    public static final String render(final JGenerable $component) {
        final var out = new StringWriter();
        $component.generate(new JFormatter(out));
        return out.toString();
    }

    /**
     * Compares two code components by their {@linkplain #render(JGenerable) rendered} Java code, since code components do not provide an according {@code equals(Object)}.
     *
     * @param $a
     *            the first code component
     * @param $b
     *            the second code component
     * @return {@code true} iff both code components render the same Java code
     * @see #render(JGenerable)
     */
    public static final boolean sameRendering(final JGenerable $a, final JGenerable $b) {
        return render($a).equals(render($b));
    }

    /**
     * Returns the fully-qualified Javadoc name of the given type. Nested classes will be written as {@code de.package.OuterClass.NestedClass}, generic types (e.g.,
     * {@code java.util.Collection<String>}) will be erased (e.g., {@code java.util.Collection}).
     *
     * @param $type
     *            the requested type
     * @return the fully-qualified Javadoc name of the given type
     */
    public static final String javadocNameOf(final JType $type) {
        return $type.erasure().fullName();
    }

    /**
     * Returns the simple Javadoc name of the given type. Nested classes will be written as {@code NestedClass}, generic types (e.g.,
     * {@code java.util.Collection<String>}) will be erased (e.g., {@code Collection}).
     *
     * @param $type
     *            the requested type
     * @return the simple Javadoc name of the given type
     */
    public static final String javadocSimpleNameOf(final JType $type) {
        return $type.erasure().name();
    }

    /**
     * Returns the parameter-including Javadoc name of the given method. (Does not include the class-prefix of the enclosing class.)
     *
     * @param $method
     *            the requested method
     * @return the parameter-including Javadoc name of the given method
     */
    public static final String javadocNameOf(final JMethod $method) {
        return $method.name() + "(" + join(",", stream($method.listParamTypes()).map(CodeModelAnalysis::javadocNameOf).collect(toList())) + ")"; 
    }

    /**
     * Returns the Javadoc name of the given variable. (Does not include the class-prefix of the enclosing class.)
     *
     * @param $var
     *            the variable to consider
     * @return the Javadoc name of the given variable
     */
    public static final String javadocNameOf(final JVar $var) {
        return $var.name();
    }

}
