package de.informaticum.xjc.plugins;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;
import java.util.stream.Stream;
import org.junit.Test;
import com.sun.codemodel.JCommentPart;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of the intended behaviour: The original description of a property (i.e., the schema documentation, or XJC's own sentence without any documentation) remains the first part
 * of the Javadoc of an adopted getter. XJC's further explanation of the live list is dropped, since it does not apply to an adopted getter, but the types allowed within the list
 * are kept.
 */
public class GetterDescriptionTest {

    /** XJC 4 itself escapes the documentation when writing the Javadoc. */
    private static final boolean XJC_ESCAPES = Stream.of(JCommentPart.class.getMethods()).anyMatch(m -> "appendXML".equals(m.getName()));

    private static final String SOURCE = "catalogue/documented/Documented.java";

    /** @return the Javadoc of the given method */
    private static String javadocOf(final String source, final String declaration) {
        final var end = source.indexOf(declaration);
        assertThat(end).as(declaration).isPositive();
        return source.substring(source.lastIndexOf("/**", end), source.lastIndexOf("*/", end));
    }

    /** @return the content of the given Javadoc without the leading asterisks */
    private static List<String> linesOf(final String javadoc) {
        return javadoc.lines().skip(1).map(String::strip).filter(l -> l.startsWith("*")).map(l -> l.substring(1).strip()).collect(toList());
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
    public void testDocumentationOfTheDeclaration() {
        final var source = XjcRunner.forSchema("/xsd/documented.xsd").args("-informaticum-xjc-properties", "-properties-adopt-getters", "-properties-schema-documentation")
                                    .run().source("catalogue/documented/Declared.java");
        assertFirst(javadocOf(source, " getBirthday() {"), "The birthday as given by the patient.");
        assertFirst(javadocOf(source, " getInsurance() {"), "The insurance company.");
        assertFirst(javadocOf(source, " isActive() {"), "Whether or not the record is active.");
        assertFirst(javadocOf(source, " getVersion() {"), "The version of the record.");
        assertThat(javadocOf(source, " getAllergy() {")).contains("Die bekannten Allergien.").doesNotContain("The known allergies."); // XJC only keeps the last documentation
    }

    @Test
    public void testDocumentationOfSeveralElements() {
        for (final var adopted : new boolean[] { false, true }) {
            final var args = adopted ? new String[] { "-informaticum-xjc-properties", "-properties-schema-documentation", "-properties-adopt-getters" }
                                     : new String[] { "-informaticum-xjc-properties", "-properties-schema-documentation" };
            final var result = XjcRunner.forSchema("/xsd/documented.xsd").args(args).run();
            // the documentation of the group is the first paragraph, and there is no item for an element without documentation
            assertThat(linesOf(javadocOf(result.source("catalogue/documented/Declared.java"), " getFaxOrMail() {")))
                .startsWith(XJC_ESCAPES ? new String[] { "The contacts.", "", "fax: The fax number.", "" }
                                        : new String[] { "The contacts.", "", "<ul>", "<li>{@code fax}: The fax number.</li>", "</ul>", "" });
            // nested groups are considered, and the documentation at a reference takes precedence
            assertThat(linesOf(javadocOf(result.source("catalogue/documented/Special.java"), " getInsuranceAndPagerOrInsurance() {")))
                .startsWith(XJC_ESCAPES ? new String[] { "insurance: The preferred insurance.", "pager: The pager, see &#064;office.", "insurance: The insurance company.", "" }
                                        : new String[] { "<ul>", "<li>{@code insurance}: The preferred insurance.</li>", "<li>{@code pager}: The pager, see &#064;office.</li>",
                                                         "<li>{@code insurance}: The insurance company.</li>", "</ul>", "" });
        }
    }

    @Test
    public void testSpecialCharactersAreEscaped()
    throws Exception {
        for (final var adopted : new boolean[] { false, true }) {
            final var args = adopted ? new String[] { "-informaticum-xjc-properties", "-properties-schema-documentation", "-properties-adopt-getters" }
                                     : new String[] { "-informaticum-xjc-properties", "-properties-schema-documentation" };
            final var result = XjcRunner.forSchema("/xsd/documented.xsd").args(args).run();
            final var source = result.source("catalogue/documented/Special.java");
            assertThat(linesOf(javadocOf(source, " getRule() {")))
                .startsWith("Either &lt; 5 &amp; even, or &gt; 10; &#064;deprecated {&#064;code rule} *<!---->/ &lt;b&gt;"); // XJC itself escapes the end of the comment
            // XJC itself writes XML elements into an (already escaped) block, but XJC 4 escapes that block of its own getters once more
            if (adopted || !XJC_ESCAPES) {
                assertThat(linesOf(javadocOf(source, " getMarkup() {"))).startsWith("A &lt; B:", "<pre>").contains("</pre>", "done &amp; dusted")
                                                                       .anyMatch(l -> l.endsWith("&gt;bold &#064;home&lt;/b&gt;")).noneMatch(l -> l.contains("&amp;lt;"));
            }
            result.compile().close();
        }
    }

    @Test
    public void testDocumentationOfTheDeclarationWithoutAdoptedGetters() {
        final var source = XjcRunner.forSchema("/xsd/documented.xsd").args("-informaticum-xjc-properties", "-properties-schema-documentation").run().source("catalogue/documented/Declared.java");
        assertThat(javadocOf(source, " getBirthday() {")).contains("The birthday as given by the patient.").doesNotContain("plus notably");
        assertThat(javadocOf(source, " getAllergy() {")).contains("* Die bekannten Allergien.\n").contains("live list");
        final var documented = XjcRunner.forSchema("/xsd/documented.xsd").args("-informaticum-xjc-properties", "-properties-schema-documentation").run().source(SOURCE);
        assertThat(javadocOf(documented, " getGender() {")).contains("The gender of the insured person: M, W, X, or D.");
        assertThat(javadocOf(documented, " getPlain() {")).contains("plain").doesNotContain("null");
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
