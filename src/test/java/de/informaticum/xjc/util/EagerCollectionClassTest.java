package de.informaticum.xjc.util;

import static de.informaticum.xjc.testing.XjcRunner.classOutline;
import static de.informaticum.xjc.util.OutlineAnalysis.LAZILY_INSTANTIATED_COLLECTION_CLASS;
import static de.informaticum.xjc.util.OutlineAnalysis.eagerCollectionClassOf;
import static de.informaticum.xjc.util.OutlineAnalysis.emptyModifiableCollectionFor;
import static java.util.Arrays.stream;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.Optional;
import java.util.regex.Pattern;
import org.junit.Test;
import com.sun.codemodel.JClass;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Tests {@link OutlineAnalysis#eagerCollectionClassOf(com.sun.tools.xjc.outline.FieldOutline)}, which reads the collection class configured for XJC (global binding customisation
 * {@code collectionType}) reflectively from the field renderer. Each test also guards XJC's behaviour this method relies on: XJC instantiates a collection field eagerly (at its
 * declaration) if and only if the configured collection class is not {@code java.util.ArrayList}. If one of these tests fails after an update of XJC, the implementation of
 * the method must be adapted.
 */
public class EagerCollectionClassTest {

    private static void assertEagerCollectionClass(final String schema, final String className, final String fieldName, final Optional<String> expected) {
        final var result = XjcRunner.forSchema(schema).run();
        assertThat(result.isSuccessful()).isTrue();
        final var clazz = classOutline(result.outline(), className);
        final var field = stream(clazz.getDeclaredFields()).filter(f -> f.getPropertyInfo().getName(false).equals(fieldName)).findFirst().orElseThrow();
        assertThat(eagerCollectionClassOf(field).map(JClass::fullName)).isEqualTo(expected);
        // guard of XJC's behaviour: the field is instantiated at its declaration if and only if there is an eagerly instantiated collection class
        final var source = result.source(className.replace('.', '/') + ".java");
        if (expected.isPresent()) {
            final var simpleName = expected.get().substring(expected.get().lastIndexOf('.') + 1);
            assertThat(source).containsPattern("List<\\w+> " + fieldName + " = new " + simpleName + "<\\w+>\\(\\);");
        } else {
            assertThat(source).doesNotContainPattern("(List<\\w+>|\\[\\]) " + fieldName + " = new \\w+");
        }
    }

    @Test
    public void testDefaultCollectionType() {
        assertEagerCollectionClass("/xsd/collections.xsd", "catalogue.collections.SingleCollection", "values", Optional.empty());
    }

    /**
     * Guards the default collection class of the plug-ins against XJC's default: Without any {@code collectionType}, XJC instantiates the collection lazily within its getter
     * (e.g., {@code values = new ArrayList<String>();}). Both {@link OutlineAnalysis#LAZILY_INSTANTIATED_COLLECTION_CLASS} and the empty instance the plug-ins create for such a
     * field ({@link OutlineAnalysis#emptyModifiableCollectionFor(com.sun.tools.xjc.outline.FieldOutline)}, based on
     * {@link CodeModelAnalysis#emptyModifiableInstanceOf(com.sun.codemodel.JType)}) must use the very same class. If this test fails after an update of XJC, the default
     * collection class of the plug-ins must be adapted.
     */
    @Test
    public void testDefaultCollectionClassMatchesXjc() {
        final var result = XjcRunner.forSchema("/xsd/collections.xsd").run();
        assertThat(result.isSuccessful()).isTrue();
        final var source = result.source("catalogue/collections/SingleCollection.java");
        final var lazy = Pattern.compile(" values = new ([\\w.]+)<String>\\(\\);").matcher(source);
        assertThat(lazy.find()).as("XJC's lazy instantiation within the getter").isTrue();
        final var xjcClass = lazy.group(1);
        final var simpleName = LAZILY_INSTANTIATED_COLLECTION_CLASS.substring(LAZILY_INSTANTIATED_COLLECTION_CLASS.lastIndexOf('.') + 1);
        assertThat(xjcClass).as("XJC's default collection class").isIn(simpleName, LAZILY_INSTANTIATED_COLLECTION_CLASS);
        final var clazz = classOutline(result.outline(), "catalogue.collections.SingleCollection");
        final var field = stream(clazz.getDeclaredFields()).filter(f -> f.getPropertyInfo().getName(false).equals("values")).findFirst().orElseThrow();
        assertThat(CodeModelAnalysis.render(emptyModifiableCollectionFor(field))).as("the plug-ins' empty collection instance")
                                                                              .contains("new " + LAZILY_INSTANTIATED_COLLECTION_CLASS + "<>()");
    }

    @Test
    public void testExplicitArrayList() {
        assertEagerCollectionClass("/xsd/collectiontype-arraylist.xsd", "catalogue.collectiontype.arraylist.Order", "items", Optional.empty());
    }

    @Test
    public void testLinkedList() {
        assertEagerCollectionClass("/xsd/collectiontype-linkedlist.xsd", "catalogue.collectiontype.linkedlist.Order", "items", Optional.of("java.util.LinkedList"));
    }

    @Test
    public void testVectorBehindIsSetFieldRenderer() {
        // globalbindings.xsd additionally sets generateIsSetMethod="true", i.e., the list renderer is wrapped by an IsSetFieldRenderer
        assertEagerCollectionClass("/xsd/globalbindings.xsd", "catalogue.globalbindings.Customised", "values", Optional.of("java.util.Vector"));
    }

    @Test
    public void testIndexedProperty() {
        assertEagerCollectionClass("/xsd/indexed.xsd", "catalogue.indexed.Indexed", "names", Optional.empty());
    }

}
