package de.informaticum.xjc.impl;

import static de.informaticum.xjc.impl.Compliance.bindTypeArguments;
import static de.informaticum.xjc.impl.Compliance.isSubType;
import static java.lang.String.format;
import static java.lang.reflect.Modifier.isAbstract;
import static java.util.Arrays.asList;
import static org.slf4j.LoggerFactory.getLogger;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import com.sun.codemodel.JClass;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JType;
import com.sun.codemodel.JTypeVar;
import de.informaticum.xjc.api.InterfaceCandidate;
import de.informaticum.xjc.impl.Compliance.Signature;
import de.informaticum.xjc.impl.Compliance.UnsupportedSignatureException;
import org.slf4j.Logger;

/**
 * An {@linkplain InterfaceCandidate interface candidate} is either:
 * <ul>
 * <li><strong>a resolvable JRE class, put into {@link ClassBasedInterfaceCandidate}.</strong> Since all methods, in/out types, and super classes/interfaces are well known it
 * provides a full implementation of {@link #isCompliedBy(JDefinedClass)} and {@link #addInterfaceInto(JDefinedClass)};</li>
 * <li>a code-model defined class put into {@link JDefinedClassBasedInterfaceCandidate};</li>
 * <li>anything else (without some knowledge about the interface API) put into {@link NoopInterfaceCandidate};</li>
 * </ul>
 */
public final class ClassBasedInterfaceCandidate
implements InterfaceCandidate {

    private static final Logger LOG = getLogger(ClassBasedInterfaceCandidate.class);
    static final String CHECK_COMPLIANCE_OF_WITH = "Check compliance of [{}] with [{}].";
    static final String ADDITIONAL_CHECK_COMPLIANCE_OF_WITH_SUPER = "Additionally, check compliance of [{}] with [{}] (a super interface of [{}]).";
    static final String SUCCEEDED_COMPLIANCE_OF_WITH = "Class [{}] has been identified to comply with [{}].";
    static final String FAILED_COMPLIANCE_OF_WITH = "Class [{}] does not comply with [{}] because {}.";
    static final String ADD_INTERFACE_TO = "Add interface [{}] to [{}].";
    static final String ALREADY_IMPLEMENTED = "Skip adding interface [{}] to [{}] (because already implemented).";
    static final String PARAMETERISED_SUPER_INTERFACE = "parameterised super interfaces are not supported (yet)";

    private final Class<?> candidate;

    /**
     * Creates a new interface candidate, based on the given runtime class.
     *
     * @param candidate
     *            the class that represents the interface
     * @throws IllegalArgumentException
     *             iff the given class is {@code null} or does not represent an interface
     */
    public ClassBasedInterfaceCandidate(final Class<?> candidate) {
        if (candidate == null) {
            throw new IllegalArgumentException("The given class must be not null!");
        }
        if (!candidate.isInterface()) {
            throw new IllegalArgumentException(format("The given class [%s] must represent an interface!", candidate.getName()));
        }
        this.candidate = candidate;
    }

    @Override
    public final String name() {
        return this.candidate.getName();
    }

    @Override
    public final boolean isCompliedBy(final JDefinedClass $Class) {
        LOG.trace(CHECK_COMPLIANCE_OF_WITH, $Class.fullName(), this.name());
        // Unlike JDefinedClassBasedInterfaceCandidate, there is no check for a reverse hierarchy here: a runtime class never is a sub-type of a class defined in the code
        // model.
        if (isSubType($Class, $Class.owner().ref(this.candidate))) {
            LOG.debug(SUCCEEDED_COMPLIANCE_OF_WITH, $Class.fullName(), this.name());
            return true;
        } else {
            return this.typeArgumentsFor($Class).isPresent();
        }
    }

    /**
     * @return the type arguments of this interface candidate (empty if not generic) if the given class complies with this interface candidate, or nothing otherwise
     */
    private final Optional<List<JClass>> typeArgumentsFor(final JDefinedClass $Class) {
        final var $model = $Class.owner();
        final var $scratch = new JCodeModel().anonymousClass(Object.class);
        final var $typeParameters = new HashMap<TypeVariable<?>, JTypeVar>();
        for (final var typeParameter : this.candidate.getTypeParameters()) {
            $typeParameters.put(typeParameter, $scratch.generify(typeParameter.getName()));
        }
        final var signatures = new ArrayList<Signature>();
        try {
            for (final var method : this.candidate.getDeclaredMethods()) {
                if (isMandatory(method)) {
                    signatures.add(signature(method, $model, $typeParameters));
                }
            }
        } catch (final UnsupportedSignatureException unsupported) {
            LOG.debug(FAILED_COMPLIANCE_OF_WITH, $Class.fullName(), this.name(), unsupported.getMessage());
            return Optional.empty();
        }
        final var $order = new ArrayList<JTypeVar>();
        for (final var typeParameter : this.candidate.getTypeParameters()) {
            $order.add($typeParameters.get(typeParameter));
        }
        final var arguments = bindTypeArguments($Class, $order, signatures);
        if (arguments.isEmpty()) {
            LOG.debug(FAILED_COMPLIANCE_OF_WITH, $Class.fullName(), this.name(), "at least one method mismatches");
            return Optional.empty();
        }
        for (final var superInterface : this.candidate.getGenericInterfaces()) {
            if (!(superInterface instanceof Class)) {
                LOG.debug(FAILED_COMPLIANCE_OF_WITH, $Class.fullName(), this.name(), PARAMETERISED_SUPER_INTERFACE);
                return Optional.empty();
            }
            LOG.debug(ADDITIONAL_CHECK_COMPLIANCE_OF_WITH_SUPER, $Class.fullName(), superInterface.getTypeName(), this.name());
            if (!InterfaceCandidate.of((Class<?>) superInterface).isCompliedBy($Class)) {
                LOG.debug(FAILED_COMPLIANCE_OF_WITH, $Class.fullName(), this.name(), "super interface failed");
                return Optional.empty();
            }
        }
        LOG.debug(SUCCEEDED_COMPLIANCE_OF_WITH, $Class.fullName(), this.name());
        return arguments;
    }

    /**
     * @param method
     *            a method declared by the interface candidate
     * @return {@code true} iff the method must be implemented by each compliant class, i.e., it is {@code abstract} (in contrast to {@code static}, {@code default}, and
     *         {@code private} methods, which are not abstract)
     */
    private static final boolean isMandatory(final Method method) {
        return isAbstract(method.getModifiers());
    }

    private static final Signature signature(final Method method, final JCodeModel $model, final Map<TypeVariable<?>, JTypeVar> $typeParameters)
    throws UnsupportedSignatureException {
        final var $parameters = new ArrayList<JType>();
        for (final var parameter : method.getGenericParameterTypes()) {
            $parameters.add(convert(parameter, $model, $typeParameters));
        }
        final var $thrown = new ArrayList<JClass>();
        for (final var thrown : method.getGenericExceptionTypes()) {
            $thrown.add((JClass) convert(thrown, $model, $typeParameters));
        }
        return new Signature(method.getName(), convert(method.getGenericReturnType(), $model, $typeParameters), $parameters, $thrown);
    }

    private static final JType convert(final Type type, final JCodeModel $model, final Map<TypeVariable<?>, JTypeVar> $typeParameters)
    throws UnsupportedSignatureException {
        if (type instanceof Class) {
            return $model._ref((Class<?>) type);
        } else if (type instanceof ParameterizedType) {
            final var parameterised = (ParameterizedType) type;
            final var $arguments = new ArrayList<JClass>();
            for (final var argument : parameterised.getActualTypeArguments()) {
                $arguments.add((JClass) convert(argument, $model, $typeParameters));
            }
            return ((JClass) convert(parameterised.getRawType(), $model, $typeParameters)).narrow($arguments);
        } else if (type instanceof TypeVariable) {
            final var $typeParameter = $typeParameters.get(type);
            if ($typeParameter == null) {
                // i.e., a type parameter of the method itself
                throw new UnsupportedSignatureException("methods with own type parameters (here [" + type + "]) are not supported (yet)");
            }
            return $typeParameter;
        } else if (type instanceof WildcardType) {
            final var wildcard = (WildcardType) type;
            if (wildcard.getLowerBounds().length > 0) {
                throw new UnsupportedSignatureException("lower bounded wildcard [" + type + "] is not supported (yet)");
            }
            return ((JClass) convert(wildcard.getUpperBounds()[0], $model, $typeParameters)).wildcard();
        } else {
            return convert(((GenericArrayType) type).getGenericComponentType(), $model, $typeParameters).array();
        }
    }

    @Override
    public final void addInterfaceInto(final JDefinedClass $Target) {
        final var $Candidate = $Target.owner().ref(this.candidate);
        if (isSubType($Target, $Candidate)) {
            // already implemented, e.g., by a super class or by a sub-interface added before
            LOG.debug(ALREADY_IMPLEMENTED, this.name(), $Target.fullName());
        } else {
            LOG.info(ADD_INTERFACE_TO, this.name(), $Target.fullName());
            final var $arguments = this.typeArgumentsFor($Target).orElse(asList());
            $Target._implements($arguments.isEmpty() ? $Candidate : $Candidate.narrow($arguments));
            // Parent interfaces of this interface (already added to the target) are not removed on purpose: they are redundant but harmless, and they may stem from
            // somewhere else (e.g., the schema's bindings or another plug-in).
        }
        // TODO: Add @Generated onto each overridden method
    }

}
