package de.informaticum.xjc.ast;

import java.util.Optional;
import com.sun.codemodel.JAnnotatable;
import com.sun.codemodel.JAnnotationUse;
import de.informaticum.xjc.api.GeneratedSkeleton;

/**
 * Helper methods to {@linkplain #markSkeleton(JAnnotatable) mark} and {@linkplain #unmarkSkeleton(JAnnotatable) unmark} any {@linkplain JAnnotatable annotatable target} as a
 * {@linkplain GeneratedSkeleton generated skeleton}.
 */
public abstract interface SkeletalMarker {

    /**
     * Marks a given {@linkplain JAnnotatable annotatable target} as a {@linkplain GeneratedSkeleton generated skeleton} (if not marked already).
     *
     * @param $target
     *            the target to annotate
     * @return the attached annotation expression
     */
    public default JAnnotationUse markSkeleton(final JAnnotatable $target) {
        return this.findSkeletonMarker($target).orElseGet(() -> $target.annotate(GeneratedSkeleton.class));
    }

    /**
     * Returns the {@linkplain GeneratedSkeleton generated skeleton marker annotation} iff found.
     *
     * @param $target
     *            the annotated target
     * @return the attached annotation expression if found
     */
    public default Optional<JAnnotationUse> findSkeletonMarker(final JAnnotatable $target) {
        return $target.annotations().stream().filter($a -> $a.getAnnotationClass().equals($a.getAnnotationClass().owner().ref(GeneratedSkeleton.class))).findFirst();
    }

    /**
     * Unmarks a given {@linkplain JAnnotatable annotatable target} as a {@linkplain GeneratedSkeleton generated skeleton}.
     *
     * @param $target
     *            the annotated target
     * @return the attached annotation expression if {@linkplain #findSkeletonMarker(JAnnotatable) found} and removed
     */
    public default Optional<JAnnotationUse> unmarkSkeleton(final JAnnotatable $target) {
        final var $marker = this.findSkeletonMarker($target);
        $marker.ifPresent($a -> $target.removeAnnotation($a));
        return $marker;
    }

}
