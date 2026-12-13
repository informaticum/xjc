package de.informaticum.xjc.ast;

import static org.slf4j.LoggerFactory.getLogger;
import com.github.javaparser.resolution.declarations.ResolvedReferenceTypeDeclaration;
import com.github.javaparser.resolution.model.SymbolReference;
import com.github.javaparser.resolution.TypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;
import org.slf4j.Logger;

/**
 * This is a simple extension of {@link CombinedTypeSolver} with additional log messages (trace level) for {@link #tryToSolveType(String)}. Thus, with trace level enabled,
 * each type resolution request (and its result) of the {@link AstWorker} becomes visible, e.g., when analysing why a type of the included sources cannot be resolved.
 *
 * @implNote Only the constructor needed by {@link AstWorker} is provided; the further constructors of {@link CombinedTypeSolver} (custom exception handler, custom cache) are
 *           not needed so far.
 */
public final class TracingTypeSolver
extends CombinedTypeSolver {

    private static final Logger LOG = getLogger(TracingTypeSolver.class);

    /**
     * See {@link CombinedTypeSolver#CombinedTypeSolver(TypeSolver...)}.
     *
     * @param elements
     *            see {@link CombinedTypeSolver#CombinedTypeSolver(TypeSolver...)}
     */
    public TracingTypeSolver(final TypeSolver... elements) {
        super(elements);
    }

    @Override
    public final SymbolReference<ResolvedReferenceTypeDeclaration> tryToSolveType(final String name) {
        LOG.trace("Incoming resolve request for type name [{}].", name);
        final var result = super.tryToSolveType(name);
        if (LOG.isTraceEnabled()) {
            if (result.isSolved()) {
                LOG.trace("Resolved type name [{}] with [{}].", name, result.getCorrespondingDeclaration().getQualifiedName());
            } else {
                LOG.trace("Failed to resolve type name [{}].", name);
            }
        }
        return result;
    }

}
