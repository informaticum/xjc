package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.regex.Pattern;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of the fix of a known flaw: With a global binding customisation {@code collectionType} other than {@code java.util.ArrayList} (here: {@code java.util.Vector}), XJC
 * initialises the collection field at its declaration (e.g., {@code protected List<String> values = new Vector<String>();}). With {@code -properties-final-fields}, any further
 * assignment of that field did not compile -- even within the combination recommended for final fields ({@code -properties-remove-setters} and a constructor of the
 * construction plug-in). Now, {@code -properties-final-fields} removes the eager instantiation at the declaration as soon as the class has constructors (which assign each field),
 * and these constructors initialise the field like XJC does (e.g., {@code this.values = new Vector<>();}).
 */
public class EagerCollectionOfFinalFieldTest {

    /**
     * The eager instantiation of the field {@code values} at its declaration, regardless of whether XJC writes the type argument ({@code new Vector<String>()}, JAXB 2 and 3)
     * or the diamond ({@code new Vector<>()}, JAXB 4).
     */
    private static final Pattern EAGER_VALUES = Pattern.compile("List<String> values = new Vector<(String)?>\\(\\);");

    /**
     * The instantiation of an {@link java.util.ArrayList}, regardless of whether XJC writes the type argument ({@code new ArrayList<String>()}, JAXB 2 and 3) or the diamond
     * ({@code new ArrayList<>()}, JAXB 4).
     */
    private static final Pattern EAGER_ARRAY_LIST = Pattern.compile("= new ArrayList<(String)?>\\(\\)");

    private static final String CUSTOMISED = "catalogue/globalbindings/Customised.java";

    private static XjcResult runAndCompile(final String schema, final String... arguments) {
        final var result = XjcRunner.forSchema(schema).args(arguments).run();
        assertThat(result.errors()).isEmpty();
        assertThat(result.isSuccessful()).isTrue();
        try (final var compiled = result.compile()) {
            assertThat(compiled).isNotNull();
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
        return result;
    }

    private static XjcResult run(final String constructor) {
        return runAndCompile("/xsd/globalbindings.xsd", "-informaticum-xjc-properties", "-properties-final-fields", "-properties-remove-setters",
                             "-informaticum-xjc-construction", constructor);
    }

    @Test
    public void defaultConstructorInitialisesFinalFieldLikeXjc() {
        final var result = run("-construction-default-constructor");
        assertThat(result.source(CUSTOMISED)).contains("protected final List<String> values;")
                                             .doesNotContainPattern(EAGER_VALUES)
                                             .contains("this.values = new Vector<>();");
    }

    @Test
    public void valuesConstructorInitialisesFinalFieldLikeXjc() {
        final var result = run("-construction-values-constructor");
        assertThat(result.source(CUSTOMISED)).contains("protected final List<String> values;")
                                             .contains("this.values = new Vector<>();")
                                             .contains("this.values = ((values == null)?new Vector<>():values);");
    }

    @Test
    public void withoutConstructorTheEagerInstantiationRemains() {
        // (a schema with a single eagerly instantiated collection field only, because any other final field remains uninitialised without a constructor)
        final var result = runAndCompile("/xsd/collectiontype-linkedlist.xsd", "-informaticum-xjc-properties", "-properties-final-fields", "-properties-remove-setters");
        assertThat(result.source("catalogue/collectiontype/linkedlist/Order.java")).contains("protected final List<String> items = new LinkedList<String>();");
    }

    @Test
    public void defaultCollectionTypeIsInitialisedLazily() {
        final var result = runAndCompile("/xsd/collections.xsd", "-informaticum-xjc-properties", "-properties-final-fields", "-properties-remove-setters",
                                         "-informaticum-xjc-construction", "-construction-values-constructor");
        assertThat(result.sources().values()).noneMatch(s -> EAGER_ARRAY_LIST.matcher(s).find());
    }

}
