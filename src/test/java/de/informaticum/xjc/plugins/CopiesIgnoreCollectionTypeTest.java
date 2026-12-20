package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.CompiledClasses;

/**
 * Proof of a known flaw: With a global binding customisation {@code collectionType} (here: {@code java.util.LinkedList}), the copies of the plug-ins and the builder's adders
 * ignore the configured collection class and store a {@link java.util.ArrayList} instead, because the copy logic derives the collection class from the declared type
 * ({@code List}) only. The code compiles, but the behaviour of the configured class is silently lost. In contrast, the default values respect the configured class.
 * <p>
 * This test is green as long as the bug exists. When fixing it, it must be rewritten to prove that the stored collections are instances of the configured class.
 */
public class CopiesIgnoreCollectionTypeTest {

    private static final String ORDER = "catalogue.collectiontype.linkedlist.Order";

    private static final String BUILDER = ORDER + "$Builder";

    private static CompiledClasses compile(final String... arguments) {
        final var result = XjcRunner.forSchema("/xsd/collectiontype-linkedlist.xsd").args(arguments).run();
        assertThat(result.isSuccessful()).isTrue();
        return result.compile();
    }

    private static Class<?> storedClass(final Class<?> type, final Object instance)
    throws Exception {
        final var field = type.getDeclaredField("items");
        field.setAccessible(true);
        return field.get(instance).getClass();
    }

    @Test
    public void copiesStoreArrayList()
    throws Exception {
        try (final var compiled = compile("-informaticum-xjc-properties", "-properties-collection-setters", "-informaticum-xjc-construction", "-construction-values-constructor",
                                          "-construction-clone", "-general-defensive-copies")) {
            final var type = compiled.loadClass(ORDER);
            final var given = new LinkedList<>(List.of("a"));
            // default value: respects the configured class (counter-check)
            final var plain = type.getConstructor().newInstance();
            assertThat(storedClass(type, plain)).isEqualTo(LinkedList.class);
            // values constructor
            final var constructed = type.getConstructor(List.class).newInstance(given);
            assertThat(storedClass(type, constructed)).isEqualTo(ArrayList.class);
            // collection setter
            type.getMethod("setItems", List.class).invoke(plain, given);
            assertThat(storedClass(type, plain)).isEqualTo(ArrayList.class);
            // clone()
            final var original = type.getConstructor().newInstance();
            assertThat(storedClass(type, type.getMethod("clone").invoke(original))).isEqualTo(ArrayList.class);
        }
    }

    @Test
    public void builderStoresArrayList()
    throws Exception {
        try (final var compiled = compile("-informaticum-xjc-construction", "-construction-builder", "-construction-additional-withers")) {
            final var type = compiled.loadClass(ORDER);
            final var builderType = compiled.loadClass(BUILDER);
            final var given = new LinkedList<>(List.of("a"));
            // the builder's wither copies (regardless of -general-defensive-copies)
            final var withered = builderType.getMethod("withItems", List.class).invoke(type.getMethod("builder").invoke(null), given);
            assertThat(storedClass(type, builderType.getMethod("build").invoke(withered))).isEqualTo(ArrayList.class);
            // the builder's adder (after resetting the collection)
            final var reset = builderType.getMethod("withItems", List.class).invoke(type.getMethod("builder").invoke(null), (Object) null);
            final var added = builderType.getMethod("addItems", String.class).invoke(reset, "a");
            assertThat(storedClass(type, builderType.getMethod("build").invoke(added))).isEqualTo(ArrayList.class);
        }
    }

}
