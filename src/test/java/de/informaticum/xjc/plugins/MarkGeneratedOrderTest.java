package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;
import org.junit.Test;
import org.xml.sax.SAXParseException;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of the fix of a known flaw: XJC runs the activated plug-ins in the order of their activation. If XJC's own {@code -mark-generated} plug-in ran after the informaticum's
 * plug-ins, it annotated the elements generated or modified by these plug-ins a second time, and the generated code did not compile. With Apache CXF's option
 * {@code markGenerated} (which activates {@code -mark-generated} after all other XJC arguments), whether the informaticum's plug-ins noticed {@code -mark-generated} depended on
 * the other XJC arguments (and on the order of the plug-ins on the classpath), so the generated code did or did not compile. Now, the informaticum's plug-ins do not annotate their
 * code at all if XJC's plug-in runs after them, so XJC alone annotates the elements (i.e., the classes, their methods, and their fields, but neither constructors nor nested
 * classes). A multiple activation of {@code -mark-generated} (by which XJC annotates each element more than once) is reported as a warning.
 */
public class MarkGeneratedOrderTest {

    private static final String SINGLE_COLLECTION = "catalogue/collections/SingleCollection.java";

    private static final String ITEM = "catalogue/collections/Item.java";

    private static final String DRIVER = "@Generated(value = \"com.sun.tools.xjc.Driver\"";

    private static final String BOILERPLATE = "@Generated(value = \"de.informaticum.xjc.plugins.BoilerplatePlugin\"";

    private static final String CONSTRUCTION = "@Generated(value = \"de.informaticum.xjc.plugins.ConstructionPlugin\"";

    private static final String[] PLUGINS = { "-informaticum-xjc-construction", "-construction-builder", "-informaticum-xjc-boilerplate", "-boilerplate-toString" };

    /**
     * @param source
     *            the generated source
     * @param declaration
     *            the beginning of a declaration within the generated source
     * @return the annotations (and modifiers) between the end of the preceding Javadoc (or the preceding blank line if there is no Javadoc) and the given declaration
     */
    private static String annotationsOf(final String source, final String declaration) {
        final var end = source.indexOf(declaration);
        assertThat(end).isNotNegative();
        return source.substring(Math.max(source.lastIndexOf("*/", end), source.lastIndexOf("\n\n", end)), end);
    }

    private static void assertAnnotatedByPlugins(final XjcResult result)
    throws Exception {
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.errors()).isEmpty();
        assertThat(result.warnings()).isEmpty();
        final var single = result.source(SINGLE_COLLECTION);
        assertThat(annotationsOf(single, "public class SingleCollection")).contains(DRIVER);
        assertThat(annotationsOf(single, "public String toString()")).contains(BOILERPLATE).doesNotContain(DRIVER);
        assertThat(annotationsOf(single, "protected SingleCollection(final List<String> values)")).contains(CONSTRUCTION);
        assertThat(annotationsOf(single, "public static class Builder")).contains(CONSTRUCTION);
        assertThat(annotationsOf(single, "public SingleCollection build()")).contains(CONSTRUCTION);
        try (final var compiled = result.compile()) {
            assertThat(compiled.loadClass("catalogue.collections.SingleCollection")).isNotNull();
        }
    }

    private static void assertAnnotatedByXjcOnly(final XjcResult result)
    throws Exception {
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.errors()).isEmpty();
        assertThat(result.warnings()).isEmpty();
        final var single = result.source(SINGLE_COLLECTION);
        assertThat(single).doesNotContain("de.informaticum.xjc.plugins.");
        assertThat(annotationsOf(single, "public class SingleCollection")).containsOnlyOnce("@Generated").contains(DRIVER);
        assertThat(annotationsOf(single, "public String toString()")).containsOnlyOnce("@Generated").contains(DRIVER);
        // XJC neither annotates constructors nor nested classes
        assertThat(annotationsOf(single, "protected SingleCollection(final List<String> values)")).doesNotContain("@Generated");
        assertThat(annotationsOf(single, "public static class Builder")).doesNotContain("@Generated");
        assertThat(annotationsOf(single, "public SingleCollection build()")).doesNotContain("@Generated");
        try (final var compiled = result.compile()) {
            assertThat(compiled.loadClass("catalogue.collections.SingleCollection")).isNotNull();
        }
    }

    @Test
    public void testMarkGeneratedPrecedingThePluginArgumentsIsAdopted()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/collections.xsd").args("-mark-generated", "-noDate").args(PLUGINS).run();
        assertAnnotatedByPlugins(result);
    }

    @Test
    public void testMarkGeneratedFollowingThePluginArgumentsLeavesTheAnnotationsToXjc()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/collections.xsd").args(PLUGINS).args("-mark-generated", "-noDate").run();
        assertAnnotatedByXjcOnly(result);
    }

    @Test
    public void testMarkGeneratedFollowingThePropertiesArgumentsLeavesNoAnnotationWithoutValue()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/collections.xsd").args("-informaticum-xjc-properties", "-properties-private-fields", "-mark-generated", "-noDate").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source(ITEM)).doesNotContain("@Generated(comments").doesNotContain("PropertyPlugin");
        try (final var compiled = result.compile()) {
            assertThat(compiled.loadClass("catalogue.collections.Item")).isNotNull();
        }
    }

    @Test
    public void testMarkGeneratedOfCxfLeavesTheAnnotationsToXjcRegardlessOfTheOtherArguments()
    throws Exception {
        // formerly, the result depended on whether "-noDate" (or "-informaticum-xjc-trace") called all of the informaticum's plug-ins in advance
        for (final var leading : List.of(new String[] {}, new String[] { "-noDate" }, new String[] { "-informaticum-xjc-trace" })) {
            final var result = XjcRunner.forSchema("/xsd/collections.xsd").args(leading).args(PLUGINS).lateArgs("-mark-generated").run();
            assertAnnotatedByXjcOnly(result);
        }
    }

    @Test
    public void testMultipleMarkGeneratedIsWarned() {
        final var result = XjcRunner.forSchema("/xsd/collections.xsd").args("-mark-generated").args(PLUGINS).lateArgs("-mark-generated").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.warnings()).extracting(SAXParseException::getMessage).singleElement().asString().contains("activated 2 times");
        // XJC itself annotates each element twice; the informaticum's plug-ins do not annotate at all
        assertThat(result.source(SINGLE_COLLECTION)).doesNotContain("de.informaticum.xjc.plugins.");
    }

    @Test
    public void testDetectionOfLaterMarkGenerated() {
        final var plugins = XjcRunner.forSchema("/xsd/collections.xsd").args("-informaticum-xjc-trace", "-mark-generated", "-informaticum-xjc-boilerplate").run().options()
                                     .activePlugins;
        // the trace plug-in does not annotate, thus XJC's plug-in does not run after an annotating plug-in
        assertThat(AdoptAnnotationsPlugin.isMarkGeneratedRunningLater(plugins)).isFalse();
        final var later = XjcRunner.forSchema("/xsd/collections.xsd").args("-informaticum-xjc-boilerplate", "-mark-generated", "-informaticum-xjc-properties").run().options()
                                   .activePlugins;
        assertThat(AdoptAnnotationsPlugin.isMarkGeneratedRunningLater(later)).isTrue();
        assertThat(AdoptAnnotationsPlugin.isMarkGeneratedRunningLater(List.of())).isFalse();
    }

}
