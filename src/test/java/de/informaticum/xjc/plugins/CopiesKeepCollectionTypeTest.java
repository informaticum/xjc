package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.LinkedList;
import java.util.List;
import java.util.Stack;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.CompiledClasses;

/**
 * Proof of the fix of a known flaw: With a global binding customisation {@code collectionType} (here: {@code java.util.LinkedList}, and {@code java.util.Stack} that has no
 * copy constructor), the copies of the plug-ins and the builder's adders ignored the configured collection class and stored a {@link java.util.ArrayList} instead, because the
 * copy logic derived the collection class from the declared type ({@code List}) only. The code compiled, but the behaviour of the configured class was silently lost. Now, the
 * copies are collected into a new instance of the configured class (which XJC requires to have a default constructor only), and the stored collections (and the copies handed
 * out by the adopted getters) are instances of the configured class.
 */
public class CopiesKeepCollectionTypeTest {

    private static CompiledClasses compile(final String schema, final String... arguments) {
        final var result = XjcRunner.forSchema(schema).args(arguments).run();
        assertThat(result.isSuccessful()).isTrue();
        return result.compile();
    }

    private static Class<?> storedClass(final Class<?> type, final Object instance)
    throws Exception {
        final var field = type.getDeclaredField("items");
        field.setAccessible(true);
        return field.get(instance).getClass();
    }

    private static void assertCopiesKeep(final String schema, final String className, final Class<?> collectionClass)
    throws Exception {
        try (final var compiled = compile(schema, "-informaticum-xjc-properties", "-properties-collection-setters", "-properties-adopt-getters",
                                          "-informaticum-xjc-construction", "-construction-values-constructor", "-construction-clone", "-general-defensive-copies")) {
            final var type = compiled.loadClass(className);
            final var given = List.of("a");
            // default value
            final var plain = type.getConstructor().newInstance();
            assertThat(storedClass(type, plain)).isEqualTo(collectionClass);
            // values constructor
            final var constructed = type.getConstructor(List.class).newInstance(given);
            assertThat(storedClass(type, constructed)).isEqualTo(collectionClass);
            // collection setter
            type.getMethod("setItems", List.class).invoke(plain, given);
            assertThat(storedClass(type, plain)).isEqualTo(collectionClass);
            // clone()
            assertThat(storedClass(type, type.getMethod("clone").invoke(constructed))).isEqualTo(collectionClass);
            // the adopted getter hands out a copy of the configured class, too
            assertThat(type.getMethod("getItems").invoke(constructed)).isInstanceOf(collectionClass).isNotSameAs(given).isEqualTo(given);
        }
    }

    private static void assertBuilderKeeps(final String schema, final String className, final Class<?> collectionClass)
    throws Exception {
        try (final var compiled = compile(schema, "-informaticum-xjc-construction", "-construction-builder", "-construction-additional-builder-withers")) {
            final var type = compiled.loadClass(className);
            final var builderType = compiled.loadClass(className + "$Builder");
            final var given = List.of("a");
            // the builder's wither copies (regardless of -general-defensive-copies)
            final var withered = builderType.getMethod("withItems", List.class).invoke(type.getMethod("builder").invoke(null), given);
            assertThat(storedClass(type, builderType.getMethod("build").invoke(withered))).isEqualTo(collectionClass);
            // the builder's adder (after resetting the collection)
            final var reset = builderType.getMethod("withItems", List.class).invoke(type.getMethod("builder").invoke(null), (Object) null);
            final var added = builderType.getMethod("addItems", String.class).invoke(reset, "a");
            assertThat(storedClass(type, builderType.getMethod("build").invoke(added))).isEqualTo(collectionClass);
        }
    }

    @Test
    public void copiesKeepLinkedList()
    throws Exception {
        assertCopiesKeep("/xsd/collectiontype-linkedlist.xsd", "catalogue.collectiontype.linkedlist.Order", LinkedList.class);
    }

    @Test
    public void builderKeepsLinkedList()
    throws Exception {
        assertBuilderKeeps("/xsd/collectiontype-linkedlist.xsd", "catalogue.collectiontype.linkedlist.Order", LinkedList.class);
    }

    @Test
    public void copiesKeepStackWithoutCopyConstructor()
    throws Exception {
        assertCopiesKeep("/xsd/collectiontype-stack.xsd", "catalogue.collectiontype.stack.Order", Stack.class);
    }

    @Test
    public void builderKeepsStackWithoutCopyConstructor()
    throws Exception {
        assertBuilderKeeps("/xsd/collectiontype-stack.xsd", "catalogue.collectiontype.stack.Order", Stack.class);
    }

}
