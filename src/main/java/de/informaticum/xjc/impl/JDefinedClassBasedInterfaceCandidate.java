package de.informaticum.xjc.impl;

import static de.informaticum.xjc.impl.ClassBasedInterfaceCandidate.ADDITIONAL_CHECK_COMPLIANCE_OF_WITH_SUPER;
import static de.informaticum.xjc.impl.ClassBasedInterfaceCandidate.ADD_INTERFACE_TO;
import static de.informaticum.xjc.impl.ClassBasedInterfaceCandidate.ALREADY_IMPLEMENTED;
import static de.informaticum.xjc.impl.ClassBasedInterfaceCandidate.CHECK_COMPLIANCE_OF_WITH;
import static de.informaticum.xjc.impl.ClassBasedInterfaceCandidate.FAILED_COMPLIANCE_OF_WITH;
import static de.informaticum.xjc.impl.ClassBasedInterfaceCandidate.SUCCEEDED_COMPLIANCE_OF_WITH;
import static com.sun.codemodel.JMod.PRIVATE;
import static com.sun.codemodel.JMod.STATIC;
import static de.informaticum.xjc.impl.Compliance.findImplementation;
import static de.informaticum.xjc.impl.Compliance.isCompliantReturnType;
import static de.informaticum.xjc.impl.Compliance.isCompliantThrows;
import static de.informaticum.xjc.util.CodeModelAnalysis.allThrows;
import static de.informaticum.xjc.util.IterationUtil.iterableOf;
import static java.util.function.Predicate.not;
import static org.slf4j.LoggerFactory.getLogger;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JMethod;
import de.informaticum.xjc.api.InterfaceCandidate;
import org.slf4j.Logger;

/**
 * An {@linkplain InterfaceCandidate interface candidate} is either:
 * <ul>
 * <li>a resolvable JRE class, put into {@link ClassBasedInterfaceCandidate};</li>
 * <li><strong>a code-model defined class put into {@link JDefinedClassBasedInterfaceCandidate}.</strong> Since all methods, in/out types, and super classes/interfaces are well
 * known it provides a full implementation of {@link #isCompliedBy(JDefinedClass)} and {@link #addInterfaceInto(JDefinedClass)};</li>
 * <li>anything else (without some knowledge about the interface API) put into {@link NoopInterfaceCandidate};</li>
 * </ul>
 */
public final class JDefinedClassBasedInterfaceCandidate
implements InterfaceCandidate {

    private static final Logger LOG = getLogger(JDefinedClassBasedInterfaceCandidate.class);
    private static final String NOT_ANALYSABLE = "At least one of the parent interfaces of [{}] is not analysable (i.e., [{}]). Thus, the compliance of [{}] with [{}] cannot be decided.";

    private final JDefinedClass $Candidate;

    /**
     * Creates a new interface candidate, based on the given code-model class.
     *
     * @param $Candidate
     *            the code-model class that represents the interface
     * @throws IllegalArgumentException
     *             iff the given code-model class is {@code null} or does not represent an interface
     */
    public JDefinedClassBasedInterfaceCandidate(final JDefinedClass $Candidate) {
        if ($Candidate == null) {
            throw new IllegalArgumentException("The given generated class must be not null!");
        }
        if (!$Candidate.isInterface()) {
            throw new IllegalArgumentException("The given generated class must represent an interface!");
        }
        this.$Candidate = $Candidate;
    }

    @Override
    public final String name() {
        return this.$Candidate.fullName();
    }

    @Override
    public final boolean isCompliedBy(final JDefinedClass $Class) {
        LOG.trace(CHECK_COMPLIANCE_OF_WITH, $Class.fullName(), this.name());
        if (this.$Candidate.isAssignableFrom($Class)) {
            LOG.debug(SUCCEEDED_COMPLIANCE_OF_WITH, $Class.fullName(), this.name());
            return true;
        } else if ($Class.isAssignableFrom(this.$Candidate)) {
            LOG.debug(FAILED_COMPLIANCE_OF_WITH, $Class.fullName(), this.name(), "reverse hierarchy");
            return false;
        } else if (this.$Candidate.methods().stream().filter(JDefinedClassBasedInterfaceCandidate::isMandatory).anyMatch(not(m -> hasCompliantMethod($Class, m)))) {
            LOG.debug(FAILED_COMPLIANCE_OF_WITH, $Class.fullName(), this.name(), "at least one method mismatches");
            return false;
        } else {
            for (final var superInterface : iterableOf(this.$Candidate._implements())) {
                if (!(superInterface instanceof JDefinedClass)) {
                    LOG.error(NOT_ANALYSABLE, this.name(), superInterface.fullName(), $Class.fullName(), this.name());
                    return false;
                } else {
                    final var superCandidate = InterfaceCandidate.of((JDefinedClass) superInterface);
                    LOG.debug(ADDITIONAL_CHECK_COMPLIANCE_OF_WITH_SUPER, $Class.fullName(), superCandidate.name(), this.name());
                    if (!superCandidate.isCompliedBy($Class)) {
                        LOG.debug(FAILED_COMPLIANCE_OF_WITH, $Class.fullName(), this.name(), "super interface failed");
                        return false;
                    }
                }
            }
            LOG.debug(SUCCEEDED_COMPLIANCE_OF_WITH, $Class.fullName(), this.name());
            return true;
        }
    }

    /**
     * @param $method
     *            a method declared by the interface candidate
     * @return {@code true} iff the method must be implemented by each compliant class, i.e., it is neither {@code static} nor {@code private}
     * @implNote {@code default} methods cannot be excluded here: the code model knows no {@code default} modifier, so a {@code default} method of an interface
     *           cannot be distinguished from an abstract one. Thus, such interface candidates are only identified if the generated class (re-)implements the
     *           {@code default} methods too.
     */
    private static final boolean isMandatory(final JMethod $method) {
        return ($method.mods().getValue() & (STATIC | PRIVATE)) == 0;
    }

    private static final boolean hasCompliantMethod(final JDefinedClass $Class, final JMethod method) {
        LOG.trace("Check method {}", method.name());
        final var candidate = findImplementation($Class, method.name(), method.listParamTypes());
        LOG.trace("According method is present?: {}", candidate.isPresent());
        final var covariant = candidate.filter(impl -> {
            LOG.trace("Covariance check -- type of method of interface candidate?: {}", method.type());
            LOG.trace("Covariance check -- type of actual method?: {}", impl.returnType);
            return isCompliantReturnType(method.type(), impl.returnType);
        });
        LOG.trace("According covariance is present?: {}", covariant.isPresent());
        return covariant.filter(impl -> isCompliantThrows(allThrows(method), impl.thrown)).isPresent();
    }

    @Override
    public final void addInterfaceInto(final JDefinedClass $Target) {
        if (this.$Candidate.isAssignableFrom($Target)) {
            // already implemented, e.g., by a super class or by a sub-interface added before
            LOG.debug(ALREADY_IMPLEMENTED, this.name(), $Target.fullName());
        } else {
            LOG.info(ADD_INTERFACE_TO, this.name(), $Target.fullName());
            $Target._implements(this.$Candidate);
            // Parent interfaces of this interface (already added to the target) are not removed on purpose: they are redundant but harmless, and they may stem from
            // somewhere else (e.g., the schema's bindings or another plug-in).
        }
        // TODO: Add @Generated onto each overridden method
    }

}
