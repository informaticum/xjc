package de.informaticum.xjc.api;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.SOURCE;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 * Marker annotation to identify those {@linkplain com.sun.codemodel.JDefinedClass code-model types} that have been created by the
 * {@link de.informaticum.xjc.ast.AST2CodeModelSkeleton}. Subsequently it is respected by the {@link de.informaticum.xjc.ast.AST2CodeModelStub}. And this annotation is intended to
 * be removed concludingly by {@link de.informaticum.xjc.ast.AST2CodeModelUnmarker}.
 */
@Retention(SOURCE)
@Target({TYPE})
public @interface GeneratedSkeleton {
}
