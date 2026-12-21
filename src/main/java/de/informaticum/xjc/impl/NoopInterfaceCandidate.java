package de.informaticum.xjc.impl;

import static java.lang.String.format;
import static org.slf4j.LoggerFactory.getLogger;
import javax.lang.model.SourceVersion;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import de.informaticum.xjc.api.InterfaceCandidate;
import org.slf4j.Logger;

/**
 * An {@linkplain InterfaceCandidate interface candidate} is either:
 * <ul>
 * <li>a resolvable JRE class, put into {@link ClassBasedInterfaceCandidate};</li>
 * <li>a code-model defined class put into {@link JDefinedClassBasedInterfaceCandidate};</li>
 * <li><strong>anything else (without some knowledge about the interface API) put into {@link NoopInterfaceCandidate}.</strong> Since there is no knowledge about the interface
 * candidate {@linkplain #isCompliedBy(JDefinedClass) it is not complied} to any class) and {@linkplain #addInterfaceInto(JDefinedClass) will not be added} into any target
 * class;</li>
 * </ul>
 */
public final class NoopInterfaceCandidate
implements InterfaceCandidate {

    private static final Logger LOG = getLogger(NoopInterfaceCandidate.class);
    private static final String SKIP_CHECK_COMPLIANCE_OF_WITH = "Skip checking compliance of [{}] with [{}] (because of NOOP mode).";
    private static final String SKIP_ADD_INTERFACE_TO = "Skip adding interface [{}] to [{}] (because of NOOP mode).";

    private final String candidate;

    /**
     * Creates a new interface candidate, based on the given name.
     *
     * @param candidate
     *            the fully-qualified name of the interface
     * @throws IllegalArgumentException
     *             iff the given name is {@code null}, blank, or not a syntactically valid qualified name in Java
     */
    public NoopInterfaceCandidate(final String candidate) {
        if (candidate == null) {
            throw new IllegalArgumentException(format("The given FQCN [%s] must be not null!", candidate));
        }
        if (candidate.isBlank()) {
            throw new IllegalArgumentException(format("The given FQCN [%s] must be not blank!", candidate));
        }
        if (!SourceVersion.isName(candidate)) {
            throw new IllegalArgumentException(format("The given FQCN [%s] must be a syntactically valid qualified name in Java!", candidate));
        }
        this.candidate = candidate;
    }

    @Override
    public final String name() {
        return this.candidate;
    }

    /**
     * @implNote Since there is no knowledge about {@code this} interface candidate it is not complied to any class.
     * @return {@code false} always
     */
    @Override
    public final boolean isCompliedBy(final JDefinedClass $Class) {
        LOG.debug(SKIP_CHECK_COMPLIANCE_OF_WITH, $Class.fullName(), this.name());
        return false;
    }

    /**
     * @implNote Since there is no knowledge about {@code this} interface candidate it is unknown within the scope of any code model.
     * @return {@code false} always
     */
    @Override
    public final boolean isKnownIn(final JCodeModel $model) {
        return false;
    }

    /**
     * @implNote Since there is no knowledge about {@code this} interface candidate it will not be added into any target class.
     */
    @Override
    public final void addInterfaceInto(final JDefinedClass $Target) {
        LOG.info(SKIP_ADD_INTERFACE_TO, this.name(), $Target.fullName());
    }

}
