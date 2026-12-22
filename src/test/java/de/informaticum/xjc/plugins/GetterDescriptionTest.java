package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of the intended behaviour: The original description of a property (i.e., the schema documentation, or XJC's own sentence without any documentation) remains the first part
 * of the Javadoc of an adopted getter. XJC's further explanation of the live list is dropped, since it does not apply to an adopted getter, but the types allowed within the list
 * are kept.
 */
public class GetterDescriptionTest {

    private static final String SOURCE = "catalogue/documented/Documented.java";

    /** @return the Javadoc of the given method */
    private static String javadocOf(final String source, final String declaration) {
        final var end = source.indexOf(declaration);
        assertThat(end).as(declaration).isPositive();
        return source.substring(source.lastIndexOf("/**", end), source.lastIndexOf("*/", end));
    }

    private static void assertFirst(final String javadoc, final String description) {
        final var firstLine = javadoc.lines().skip(1).findFirst().orElseThrow().strip();
        assertThat(firstLine).isEqualTo("* " + description);
        assertThat(javadoc).contains("; plus notably:").doesNotContain("<del>").doesNotContain("live list").doesNotContain("newItem");
    }

    @Test
    public void testDocumentationRemainsFirst() {
        final var source = XjcRunner.forSchema("/xsd/documented.xsd").args("-informaticum-xjc-properties", "-properties-optional-getters", "-general-unmodifiable-collections")
                                    .run().source(SOURCE);
        assertFirst(javadocOf(source, " getGender() {"), "The gender of the insured person: M, W, X, or D.");
        assertFirst(javadocOf(source, " getPhone() {"), "The phone numbers in descending priority.");
        assertThat(javadocOf(source, " getPhone() {")).contains("Objects of the following type(s) are allowed in the list").contains("{@link String }");
    }

    @Test
    public void testSentenceOfXjcRemainsFirst() {
        final var origin = XjcRunner.forSchema("/xsd/documented.xsd").run().source(SOURCE);
        final var source = XjcRunner.forSchema("/xsd/documented.xsd").args("-informaticum-xjc-properties", "-properties-adopt-getters").run().source(SOURCE);
        final var sentence = javadocOf(origin, " getPlain() {").lines().skip(1).findFirst().orElseThrow().strip().substring(2);
        assertThat(sentence).contains("plain");
        assertFirst(javadocOf(source, " getPlain() {"), sentence);
        assertThat(javadocOf(origin, " getTag() {")).contains("live list");
        assertFirst(javadocOf(source, " getTag() {"), "Gets the value of the tag property.");
    }

}
