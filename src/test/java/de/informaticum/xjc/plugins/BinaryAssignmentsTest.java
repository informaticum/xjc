package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.nio.ByteBuffer;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.CompiledClasses;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of the intended behaviour of {@code -properties-binary-assignments}: Next to the setter of each {@code byte[]} field, the properties plug-in generates the methods
 * {@code assignXxxFrom(ByteBuffer)} and {@code assignXxxFrom(InputStream)}, which read the bytes into a new array and store that array without a further copy. As usual for NIO,
 * the buffer's position is advanced to its limit; the stream is read to its end, but not closed. A {@code null} source assigns {@code null}, as the setter does. Fields without
 * a setter and other field types holding binary data (e.g., {@code List<byte[]>} and {@code JAXBElement<byte[]>}) are not considered, and {@code -properties-remove-setters}
 * deactivates the option. A separate interface (global binding customisation {@code generateValueClass="false"}) declares the assignments, too, including
 * the checked exception.
 */
public class BinaryAssignmentsTest {

    private static final String SCHEMA = "/xsd/binaries.xsd";

    private static final String BINARIES_JAVA = "catalogue/binaries/Binaries.java";

    private static final String BINARIES = "catalogue.binaries.Binaries";

    private static XjcResult run(final String... arguments) {
        return XjcRunner.forSchema(SCHEMA).args(arguments).run();
    }

    private static Object newBinaries(final CompiledClasses compiled)
    throws Exception {
        return compiled.loadClass(BINARIES).getConstructor().newInstance();
    }

    private static byte[] field(final Object instance, final String name)
    throws Exception {
        final var field = instance.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return (byte[]) field.get(instance);
    }

    private static void assign(final Object instance, final String methodName, final Class<?> sourceType, final Object source)
    throws Exception {
        try {
            instance.getClass().getMethod(methodName, sourceType).invoke(instance, source);
        } catch (final InvocationTargetException e) {
            throw (Exception) e.getCause();
        }
    }

    @Test
    public void assignmentsAreGeneratedNextToTheSettersOfByteArrayFieldsOnly() {
        final var result = run("-informaticum-xjc-properties", "-properties-binary-assignments");
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source(BINARIES_JAVA)).contains("public void assignDocumentFrom(final ByteBuffer document) {",
                                                         "public void assignDocumentFrom(final InputStream document)\n        throws IOException\n    {",
                                                         "public void assignOptionalDocumentFrom(final ByteBuffer optionalDocument) {",
                                                         "public void assignSignatureFrom(final ByteBuffer signature) {",
                                                         "public void assignChecksumFrom(final InputStream checksum)",
                                                         "private static byte[] remainingBytesOf(final ByteBuffer buffer) {")
                                                .doesNotContain("assignNillableDocument", "assignAttachment");
        assertThat(result.source("catalogue/binaries/ArchivedBinaries.java")).doesNotContain("assign", "remainingBytesOf");
    }

    @Test
    public void assignmentsFollowTheSetter() {
        final var result = run("-informaticum-xjc-properties", "-properties-binary-assignments", "-properties-final-setters");
        assertThat(result.source(BINARIES_JAVA)).contains("public final void assignDocumentFrom(final ByteBuffer document) {",
                                                         "public final void assignDocumentFrom(final InputStream document)");
    }

    @Test
    public void removedSettersDeactivateTheAssignments() {
        final var result = run("-informaticum-xjc-properties", "-properties-remove-setters", "-properties-binary-assignments");
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source(BINARIES_JAVA)).doesNotContain("setDocument(", "assignDocumentFrom(", "remainingBytesOf");
    }

    @Test
    public void bufferAssignmentStoresTheRemainingBytesAndAdvancesThePosition()
    throws Exception {
        final var result = run("-informaticum-xjc-properties", "-properties-binary-assignments");
        try (final var compiled = result.compile()) {
            final var binaries = newBinaries(compiled);
            final var backing = new byte[] { 1, 2, 3, 4, 5 };
            final var buffer = ByteBuffer.wrap(backing);
            buffer.position(1).limit(4);
            assign(binaries, "assignDocumentFrom", ByteBuffer.class, buffer);
            assertThat(field(binaries, "document")).containsExactly(2, 3, 4);
            assertThat(buffer.position()).isEqualTo(buffer.limit());
            // the stored array is a new one, independent of the buffer
            backing[1] = 42;
            assertThat(field(binaries, "document")).containsExactly(2, 3, 4);
            // read-only and direct buffers work as well
            final var direct = ByteBuffer.allocateDirect(2).put((byte) 7).put((byte) 8).flip();
            assign(binaries, "assignDocumentFrom", ByteBuffer.class, direct.asReadOnlyBuffer());
            assertThat(field(binaries, "document")).containsExactly(7, 8);
            assign(binaries, "assignDocumentFrom", ByteBuffer.class, direct);
            assertThat(field(binaries, "document")).containsExactly(7, 8);
            assertThat(direct.position()).isEqualTo(direct.limit());
            // null assigns null, as the setter does
            assign(binaries, "assignDocumentFrom", ByteBuffer.class, null);
            assertThat(field(binaries, "document")).isNull();
        }
    }

    @Test
    public void streamAssignmentStoresTheBytesWithoutClosingTheStream()
    throws Exception {
        final var result = run("-informaticum-xjc-properties", "-properties-binary-assignments", "-properties-adopt-setters", "-general-defensive-copies");
        try (final var compiled = result.compile()) {
            final var binaries = newBinaries(compiled);
            final var closed = new boolean[] { false };
            final var stream = new ByteArrayInputStream(new byte[] { 1, 2, 3 }) {
                @Override
                public void close()
                throws IOException {
                    closed[0] = true;
                    super.close();
                }
            };
            assign(binaries, "assignOptionalDocumentFrom", InputStream.class, stream);
            assertThat(field(binaries, "optionalDocument")).containsExactly(1, 2, 3);
            assertThat(stream.available()).isZero();
            assertThat(closed[0]).isFalse();
            assign(binaries, "assignOptionalDocumentFrom", InputStream.class, null);
            assertThat(field(binaries, "optionalDocument")).isNull();
        }
    }

    @Test
    public void failingStreamKeepsTheValue()
    throws Exception {
        final var result = run("-informaticum-xjc-properties", "-properties-binary-assignments");
        try (final var compiled = result.compile()) {
            final var binaries = newBinaries(compiled);
            assign(binaries, "assignSignatureFrom", ByteBuffer.class, ByteBuffer.wrap(new byte[] { 9 }));
            final var failing = new InputStream() {
                @Override
                public int read()
                throws IOException {
                    throw new IOException("broken");
                }
            };
            assertThatThrownBy(() -> assign(binaries, "assignSignatureFrom", InputStream.class, failing)).isInstanceOf(IOException.class).hasMessage("broken");
            assertThat(field(binaries, "signature")).containsExactly(9);
        }
    }

    @Test
    public void existingAssignmentIsSkipped() {
        final var result = run("-test-prepare-binary-methods", "-informaticum-xjc-properties", "-properties-binary-assignments");
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source(BINARIES_JAVA)).contains("public void assignDocumentFrom(ByteBuffer prepared) {", "public void assignDocumentFrom(final InputStream document)")
                                                .doesNotContain("public void assignDocumentFrom(final ByteBuffer document)");
    }

    @Test
    public void separateInterfaceDeclaresTheAssignments()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/valueclass-binaries.xsd").args("-informaticum-xjc-properties", "-properties-binary-assignments").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source("catalogue/valueclassbinaries/Payload.java")).contains("void assignContentFrom(ByteBuffer content);",
                                                                                       "void assignContentFrom(InputStream content)\n        throws IOException\n    ;");
        try (final var compiled = result.compile()) {
            assertThat(compiled.loadClass("catalogue.valueclassbinaries.Payload").getMethod("assignContentFrom", InputStream.class).getExceptionTypes())
                .containsExactly(IOException.class);
        }
    }

}
