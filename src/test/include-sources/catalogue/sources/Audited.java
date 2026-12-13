package catalogue.sources;

/**
 * Hand-written annotation type, available as Java source file only (for the end-to-end test of the IncludeSourcesPlugin).
 */
public @interface Audited {

    String value() default "";

    int level();

}
