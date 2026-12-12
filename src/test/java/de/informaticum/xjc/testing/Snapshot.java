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
 * To (re-)write the approved snapshot files, run the tests with {@code -Dxjc.snapshots.update=true}. Any resulting change of a snapshot file must be reviewed and committed
 * deliberately.
 */
public final class Snapshot {

    /**
     * Name of the system property that enables (re-)writing the approved snapshot files instead of comparing against them.
     */
    public static final String UPDATE_PROPERTY = "xjc.snapshots.update";

    /**
     * Directory of the approved snapshot files (relative to the project base directory, which is the working directory when running the tests by Maven).
     */
    public static final Path SNAPSHOT_DIR = Path.of("src", "test", "resources", "snapshots");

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
     * Compares the given actual snapshot text with the approved snapshot file of the given case, or (re-)writes that file if {@value #UPDATE_PROPERTY} is set.
     *
     * @param caseName
     *            the name of the test case, also the name of the snapshot file (without extension)
     * @param actual
     *            the actual snapshot text
     */
    public static void assertMatches(final String caseName, final String actual) {
        final var file = SNAPSHOT_DIR.resolve(caseName + ".snapshot");
        try {
            if (Boolean.getBoolean(UPDATE_PROPERTY)) {
                Files.createDirectories(SNAPSHOT_DIR);
                Files.writeString(file, actual, UTF_8);
                return;
            }
            assertThat(file).as("approved snapshot file %s (create it by running the tests with -D%s=true)", file, UPDATE_PROPERTY).exists();
            final var approved = Files.readString(file, UTF_8);
            assertThat(actual).as("generated code of case '%s' differs from approved snapshot %s (if intended, re-run with -D%s=true and review the diff)", caseName, file, UPDATE_PROPERTY)
                              .isEqualTo(approved);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

}
