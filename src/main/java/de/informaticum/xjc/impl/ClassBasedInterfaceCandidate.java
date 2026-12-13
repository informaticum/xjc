package de.informaticum.xjc.impl;

import static de.informaticum.xjc.impl.Compliance.findImplementation;
import static de.informaticum.xjc.impl.Compliance.isCompliantReturnType;
import static de.informaticum.xjc.impl.Compliance.isCompliantThrows;
import static java.lang.reflect.Modifier.isAbstract;
import static java.util.Arrays.stream;
import static java.util.function.Predicate.not;
import static java.util.stream.Collectors.toList;
import static org.slf4j.LoggerFactory.getLogger;
import java.lang.reflect.Method;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JType;
import de.informaticum.xjc.api.InterfaceCandidate;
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
            throw new IllegalArgumentException("The given generated class must be not null!");
        }
        if (!candidate.isInterface()) {
            throw new IllegalArgumentException("The given generated class must represent an interface!");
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
        final var $Candidate = $Class.owner().ref(this.candidate);
        // Unlike JDefinedClassBasedInterfaceCandidate, there is no check for a reverse hierarchy here: a runtime class never is a sub-type of a class defined in the code
        // model, i.e., $Class.isAssignableFrom($Candidate) is always false.
        if ($Candidate.isAssignableFrom($Class)) {
            LOG.debug(SUCCEEDED_COMPLIANCE_OF_WITH, $Class.fullName(), this.name());
            return true;
        } else if (stream(this.candidate.getDeclaredMethods()).filter(ClassBasedInterfaceCandidate::isMandatory).anyMatch(not(m -> hasCompliantMethod($Class, m)))) {
            LOG.debug(FAILED_COMPLIANCE_OF_WITH, $Class.fullName(), this.name(), "at least one method mismatches");
            return false;
        } else {
            for (final var superInterface : this.candidate.getInterfaces()) {
                LOG.debug(ADDITIONAL_CHECK_COMPLIANCE_OF_WITH_SUPER, $Class.fullName(), superInterface.getName(), this.name());
                if (!InterfaceCandidate.of(superInterface).isCompliedBy($Class)) {
                    LOG.debug(FAILED_COMPLIANCE_OF_WITH, $Class.fullName(), this.name(), "super interface failed");
                    return false;
                }
            }
            LOG.debug(SUCCEEDED_COMPLIANCE_OF_WITH, $Class.fullName(), this.name());
            return true;
        }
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

    private static final boolean hasCompliantMethod(final JDefinedClass $Class, final Method method) {
        final var $parameters = stream(method.getParameterTypes()).map($Class.owner()::_ref).toArray(JType[]::new);
        final var candidate = findImplementation($Class, method.getName(), $parameters);
        final var covariant = candidate.filter(impl -> isCompliantReturnType($Class.owner()._ref(method.getReturnType()), impl.returnType));
        final var $allowed = stream(method.getExceptionTypes()).map($Class.owner()::ref).collect(toList());
        return covariant.filter(impl -> isCompliantThrows($allowed, impl.thrown)).isPresent();
    }

    @Override
    public final void addInterfaceInto(final JDefinedClass $Target) {
        if ($Target.owner().ref(this.candidate).isAssignableFrom($Target)) {
            // already implemented, e.g., by a super class or by a sub-interface added before
            LOG.debug(ALREADY_IMPLEMENTED, this.name(), $Target.fullName());
        } else {
            LOG.info(ADD_INTERFACE_TO, this.name(), $Target.fullName());
            $Target._implements(this.candidate);
            // Parent interfaces of this interface (already added to the target) are not removed on purpose: they are redundant but harmless, and they may stem from
            // somewhere else (e.g., the schema's bindings or another plug-in).
        }
        // TODO: Add @Generated onto each overridden method
    }

}
