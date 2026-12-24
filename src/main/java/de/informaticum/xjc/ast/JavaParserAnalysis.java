package de.informaticum.xjc.ast;

import static java.util.Collections.unmodifiableList;
import java.util.List;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.resolution.types.ResolvedIntersectionType;
import com.github.javaparser.resolution.types.ResolvedType;

/**
 * Util class (technically a non-instantiable enum container) to provide some helper functions according to {@code com.github.javaparser.*} types.
 */
public enum JavaParserAnalysis {
    ;

    /*pkg*/ static final String ELEMENTS_FIELD = "elements";

    /**
     * Reflectively inspects all bound types of the given {@linkplain ResolvedIntersectionType intersetion type}.
     *
     * @param type
     *            the intersetion type to analyse
     * @return set of all exception types thrown by the given method/constructor
     */
    public static final List<ResolvedType> boundTypesOf(final ResolvedIntersectionType type) {
        try {
            final var elementsField = ResolvedIntersectionType.class.getDeclaredField(ELEMENTS_FIELD);
            elementsField.setAccessible(true);
            final var elements = (List<ResolvedType>) elementsField.get(type);
            return unmodifiableList(elements);
        } catch (final IllegalArgumentException | IllegalAccessException | NoSuchFieldException | SecurityException seriousProblem) {
            throw new RuntimeException(seriousProblem);
        }
    }

    /**
     * Returns the root scope of the given type, e.g., {@code java} for {@code java.util.Map}.
     *
     * @param type
     *            the type to get the (intermediate) {@link ClassOrInterfaceType#getScope() scope}
     * @return the root scope of the given type
     */
    public static final ClassOrInterfaceType rootScope(final ClassOrInterfaceType type) {
        return type.getScope().map(JavaParserAnalysis::rootScope).orElse(type);
    }

}
