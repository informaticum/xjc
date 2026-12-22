package de.informaticum.xjc.plugins;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.regex.Pattern;
import org.junit.Test;
import de.informaticum.xjc.testing.SnapshotCase;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of the intended behaviour: All plug-ins together describe their changes by one single paragraph within the Javadoc of each class (see {@link ClassNotes}), and none of
 * the members gets such a note of its own. There is no {@code @implNote}, since the {@code javadoc} tool rejects that tag as unknown.
 */
public class OneNotePerClassTest {

    private static final Pattern JAVADOC = Pattern.compile("/\\*\\*(.*?)\\*/", Pattern.DOTALL);

    /** the first line behind a Javadoc (and its annotations) that starts with a modifier */
    private static final Pattern DECLARATION = Pattern.compile("^\\s*(?:public|protected|private|static|abstract|final)\\b.*$", Pattern.MULTILINE);

    @Test
    public void testNotesOfAllPlugins() {
        final var cases = SnapshotCase.ALL.stream().filter(c -> c.name().endsWith("all-plugins")).collect(toList());
        assertThat(cases).isNotEmpty();
        for (final var snapshotCase : cases) {
            var notes = 0;
            for (final var source : snapshotCase.run().sources().values()) {
                assertThat(source).doesNotContain("@implNote");
                final var javadocs = JAVADOC.matcher(source);
                while (javadocs.find()) {
                    if (javadocs.group(1).contains("Implementation Note:")) {
                        notes++;
                        assertThat(javadocs.group(1)).containsOnlyOnce("Implementation Note:");
                        final var declaration = DECLARATION.matcher(source);
                        assertThat(declaration.find(javadocs.end())).isTrue();
                        assertThat(declaration.group()).containsPattern("\\b(class|enum) ");
                    }
                }
            }
            assertThat(notes).as(snapshotCase.name()).isPositive();
        }
    }

    /** The options of one run must not appear within the notes of another run, although both generate the very same class within the very same JVM. */
    @Test
    public void testNotesOfSeveralRuns() {
        final var first = XjcRunner.forSchema("/xsd/fields.xsd").args("-informaticum-xjc-properties", "-properties-remove-setters").run().source("catalogue/fields/Fields.java");
        final var second = XjcRunner.forSchema("/xsd/fields.xsd").args("-informaticum-xjc-properties", "-properties-private-fields").run().source("catalogue/fields/Fields.java");
        assertThat(first).contains("<li>Setters: they have been removed</li>").doesNotContain("<li>Fields: ");
        assertThat(second).contains("<li>Fields: they are {@code private} now</li>").doesNotContain("<li>Setters: ");
    }

}
