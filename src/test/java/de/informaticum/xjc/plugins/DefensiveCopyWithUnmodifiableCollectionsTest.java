package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.testing.GeneratedCode.call;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import de.informaticum.xjc.testing.GeneratedCode;

/**
 * With {@code -general-defensive-copies} and {@code -general-unmodifiable-collections}, each assignment of a collection first copies the given collection and then wraps that copy
 * ({@code Collections.unmodifiableList(new ArrayList<>(value))}). Thus, whoever still holds a reference to the given collection (the caller, or a builder) cannot modify the
 * state of the generated instance by modifying that collection afterwards. (The getters just hand out an unmodifiable view, which is sufficient since the stored collection is
 * owned by the instance alone.)
 */
public class DefensiveCopyWithUnmodifiableCollectionsTest {

    private static final String COLLECTIONS = "catalogue.collections.Collections";

    @Test
    @SuppressWarnings("unchecked")
    public void testCollectionSetterStoresCopyOfCallersList() {
        final var code = GeneratedCode.of("properties-collection-setters-general-all");
        final var collections = code.create(COLLECTIONS);
        final var strings = new ArrayList<>(List.of("a"));
        call(collections, "setOptionalStrings", strings);
        strings.add("b");
        assertThat((List<String>) call(collections, "getOptionalStrings")).containsExactly("a");
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testValuesConstructorStoresCopyOfCallersList() {
        final var code = GeneratedCode.of("construction-all");
        final var strings = new ArrayList<>(List.of("a"));
        final var collections = code.create(COLLECTIONS, strings, List.of("r"), List.of(1, 2), List.of(), List.of());
        strings.add("b");
        assertThat((List<String>) call(collections, "getOptionalStrings")).containsExactly("a");
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testBuiltInstanceIsNotAffectedByReusedBuilder() {
        final var code = GeneratedCode.of("construction-all");
        final var builder = call(code.type(COLLECTIONS), "builder");
        call(builder, "withOptionalStrings", List.of("a"));
        final var collections = call(builder, "build");
        // the builder keeps its own (modifiable) list, which is then handed over to the values constructor
        call(builder, "addOptionalStrings", "b");
        assertThat((List<String>) call(collections, "getOptionalStrings")).containsExactly("a");
    }

}
