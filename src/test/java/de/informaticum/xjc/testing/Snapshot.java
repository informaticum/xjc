package de.informaticum.xjc.testing;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Golden-master support: Renders an {@link XjcResult} into one single, stable text (all generated files plus all reported errors) and compares it with an approved snapshot
 * file located in {@code src/test/resources/snapshots/}.
 * <p>
 * The text of each executed case is also written to {@code target/snapshots/}. To (re-)write the approved snapshot files, run the tests and copy these files:
 * {@code cp target/snapshots/*.snapshot src/test/resources/snapshots/}. Any resulting change of a snapshot file must be reviewed and committed deliberately.
 */
public final class Snapshot {

    /**
     * Directory of the approved snapshot files (relative to the project base directory, which is the working directory when running the tests by Maven).
     */
    public static final Path SNAPSHOT_DIR = Path.of("src", "test", "resources", "snapshots");

    /**
     * Directory of the actual snapshot texts of the latest test run.
     */
    public static final Path ACTUAL_DIR = Path.of("target", "snapshots");

    private static final Pattern GENERATED_DATE = Pattern.compile("date = \"[0-9]{4}-[0-9]{2}-[0-9]{2}T[^\"]*\"");

    private Snapshot() {
        throw new UnsupportedOperationException();
    }

    /**
     * @param caseName
     *            the name of the test case
     * @param schemas
     *            the schemas of the XJC run
     * @param arguments
     *            the XJC arguments of the XJC run
     * @param result
     *            the XJC result
     * @return the stable text representation of the given XJC result
     */
    public static String render(final String caseName, final List<String> schemas, final List<String> arguments, final XjcResult result) {
        final var text = new StringBuilder();
        text.append("# Snapshot of case: ").append(caseName).append('\n');
        text.append("# Schemas: ").append(String.join(" ", schemas)).append('\n');
        text.append("# XJC arguments: ").append(String.join(" ", arguments)).append('\n');
        text.append("# Successful: ").append(result.isSuccessful()).append('\n');
        if (!result.errors().isEmpty()) {
            text.append("=== ERRORS (").append(result.errors().size()).append(") ===\n");
            result.errors().forEach(e -> text.append(e.getMessage()).append(e.getCause() == null ? "" : " [cause: " + e.getCause().getClass().getName() + "]").append('\n'));
        }
        result.sources().forEach((path, content) -> text.append("=== FILE ").append(path).append(" ===\n").append(content).append(content.endsWith("\n") ? "" : "\n"));
        return normalise(text.toString());
    }

    private static String normalise(final String text) {
        return GENERATED_DATE.matcher(text.replace("\r\n", "\n")).replaceAll("date = \"<DATE>\"");
    }

    /**
     * Writes the given actual snapshot text into {@link #ACTUAL_DIR} and compares it with the approved snapshot file of the given case.
     *
     * @param caseName
     *            the name of the test case, also the name of the snapshot file (without extension)
     * @param actual
     *            the actual snapshot text
     */
    public static void assertMatches(final String caseName, final String actual) {
        final var fileName = caseName + ".snapshot";
        try {
            Files.createDirectories(ACTUAL_DIR);
            final var file = Files.writeString(ACTUAL_DIR.resolve(fileName), actual, UTF_8);
            assertThat(file).as("generated code of case '%s' (if intended, copy %s to %s and review the diff)", caseName, file, SNAPSHOT_DIR)
                            .hasSameTextualContentAs(SNAPSHOT_DIR.resolve(fileName), UTF_8);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

}
