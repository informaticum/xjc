package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.testing.GeneratedCode.call;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import de.informaticum.xjc.testing.GeneratedCode;

/**
 * Proof of a known flaw: With {@code -general-defensive-copies} alone, assignments of collections create a copy ({@code new ArrayList<>(value)}). In combination with
 * {@code -general-unmodifiable-collections}, the assignment only wraps the given collection ({@code Collections.unmodifiableList(value)}), i.e., it is a view without copy.
 * Thus, a caller modifying its collection afterwards modifies the state of the generated instance.
 * <p>
 * This test is green as long as the bug exists. When fixing it, it must be rewritten to prove that the instance's state is not affected.
 */
public class DefensiveCopyLostWithUnmodifiableCollectionsTest {

    private static final String COLLECTIONS = "catalogue.collections.Collections";

    @Test
    @SuppressWarnings("unchecked")
    public void collectionSetterKeepsViewOfCallersList() {
        final var code = GeneratedCode.of("properties-collection-setters-general-all");
        final var collections = code.create(COLLECTIONS);
        final var strings = new ArrayList<>(List.of("a"));
        call(collections, "setOptionalStrings", strings);
        strings.add("b");
        assertThat((List<String>) call(collections, "getOptionalStrings")).containsExactly("a", "b");
    }

    @Test
    @SuppressWarnings("unchecked")
    public void valuesConstructorKeepsViewOfCallersList() {
        final var code = GeneratedCode.of("construction-all");
        final var strings = new ArrayList<>(List.of("a"));
        final var collections = code.create(COLLECTIONS, strings, List.of("r"), List.of(1, 2), List.of(), List.of());
        strings.add("b");
        assertThat((List<String>) call(collections, "getOptionalStrings")).containsExactly("a", "b");
    }

}
