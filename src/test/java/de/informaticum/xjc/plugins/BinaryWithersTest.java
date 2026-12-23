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
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of the intended behaviour of {@code -construction-binary-builder-withers}: For each {@code byte[]} field, the embedded builder gets the methods
 * {@code withXxxFrom(ByteBuffer)} and {@code withXxxFrom(InputStream)}, which read the bytes into a new array and store that array without a further copy (as usual for NIO,
 * the buffer's position is advanced to its limit; the stream is read to its end, but not closed). As the builder's other "wither"-methods, they reject {@code null} for a
 * required field. The option activates the builder, and only with {@code -construction-binary-instance-withers}, the instance gets according methods. Further,
 * a separate interface (global binding customisation {@code generateValueClass="false"}) declares these methods, too, including their checked exception.
 */
public class BinaryWithersTest {

    private static final String SCHEMA = "/xsd/binaries.xsd";

    private static final String BINARIES_JAVA = "catalogue/binaries/Binaries.java";

    private static final String ARCHIVED_BINARIES_JAVA = "catalogue/binaries/ArchivedBinaries.java";

    private static XjcResult run(final String... arguments) {
        return XjcRunner.forSchema(SCHEMA).args(arguments).run();
    }

    private static Object invoke(final Object target, final String methodName, final Class<?> parameterType, final Object argument)
    throws Exception {
        try {
            return target.getClass().getMethod(methodName, parameterType).invoke(target, argument);
        } catch (final InvocationTargetException e) {
            throw (Exception) e.getCause();
        }
    }

    private static Object invoke(final Object target, final String methodName)
    throws Exception {
        return target.getClass().getMethod(methodName).invoke(target);
    }

    private static byte[] field(final Object instance, final String name)
    throws Exception {
        final var field = instance.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return (byte[]) field.get(instance);
    }

    @Test
    public void binaryWithersActivateTheBuilderAndAreGeneratedForByteArrayFieldsOnly() {
        final var result = run("-informaticum-xjc-construction", "-construction-binary-builder-withers");
        assertThat(result.isSuccessful()).isTrue();
        final var source = result.source(BINARIES_JAVA);
        assertThat(source).contains("public static class Builder", "public Binaries.Builder withDocumentFrom(final ByteBuffer document)",
                                    "public Binaries.Builder withDocumentFrom(final InputStream document)\n            throws IOException, IllegalArgumentException\n        {",
                                    "public Binaries.Builder withOptionalDocumentFrom(final ByteBuffer optionalDocument) {",
                                    "public Binaries.Builder withChecksumFrom(final InputStream checksum)", "private static byte[] remainingBytesOf(final ByteBuffer buffer) {")
                          .doesNotContain("withNillableDocumentFrom", "withAttachmentFrom")
                          // without its own option, the class itself gets no binary withers
                          .doesNotContain("public Binaries withDocumentFrom(");
        assertThat(result.source(ARCHIVED_BINARIES_JAVA)).contains("public ArchivedBinaries.Builder withDocumentFrom(final ByteBuffer document)",
                                                                  "public ArchivedBinaries.Builder withOptionalDocumentFrom(final InputStream optionalDocument)",
                                                                  "super.withOptionalDocumentFrom(optionalDocument);");
    }

    @Test
    public void instanceBinaryWithersComeWithTheirOwnOption() {
        final var result = run("-informaticum-xjc-construction", "-construction-binary-instance-withers");
        assertThat(result.source(BINARIES_JAVA)).contains("public Binaries withDocumentFrom(final ByteBuffer document)",
                                                         "return this.toBuilder().withDocumentFrom(document).build();",
                                                         "public Binaries withSignatureFrom(final InputStream signature)\n        throws IOException, IllegalArgumentException\n    {")
                                               // the option is independent of the common instance withers
                                               .doesNotContain("public Binaries withDocument(");
        assertThat(result.source(ARCHIVED_BINARIES_JAVA)).contains("public ArchivedBinaries withChecksumFrom(final ByteBuffer checksum)\n        throws IllegalArgumentException\n    {");
    }

    @Test
    public void builderStoresTheReadBytes()
    throws Exception {
        final var result = run("-informaticum-xjc-construction", "-construction-binary-builder-withers", "-construction-binary-instance-withers");
        try (final var compiled = result.compile()) {
            final var type = compiled.loadClass("catalogue.binaries.Binaries");
            final var builder = type.getMethod("builder").invoke(null);
            final var buffer = ByteBuffer.wrap(new byte[] { 0, 1, 2, 3 });
            buffer.position(1);
            invoke(builder, "withDocumentFrom", ByteBuffer.class, buffer);
            assertThat(buffer.position()).isEqualTo(buffer.limit());
            final var closed = new boolean[] { false };
            invoke(builder, "withOptionalDocumentFrom", InputStream.class, new ByteArrayInputStream(new byte[] { 4, 5 }) {
                @Override
                public void close()
                throws IOException {
                    closed[0] = true;
                    super.close();
                }
            });
            assertThat(closed[0]).isFalse();
            final var binaries = invoke(builder, "build");
            assertThat(field(binaries, "document")).containsExactly(1, 2, 3);
            assertThat(field(binaries, "optionalDocument")).containsExactly(4, 5);
            // the method of the instance returns a new instance with the read bytes
            final var other = invoke(binaries, "withSignatureFrom", ByteBuffer.class, ByteBuffer.wrap(new byte[] { 6 }));
            assertThat(field(other, "signature")).containsExactly(6);
            // the original instance keeps its value (here the default value the builder starts with)
            assertThat(field(binaries, "signature")).containsExactly(1, 2, 3);
            // optional fields accept null, required fields do not (as the builder's other "wither"-methods)
            invoke(builder, "withOptionalDocumentFrom", ByteBuffer.class, null);
            assertThat(field(invoke(builder, "build"), "optionalDocument")).isNull();
            assertThatThrownBy(() -> invoke(builder, "withDocumentFrom", ByteBuffer.class, null)).isInstanceOf(IllegalArgumentException.class);
            final var failing = new InputStream() {
                @Override
                public int read()
                throws IOException {
                    throw new IOException("broken");
                }
            };
            assertThatThrownBy(() -> invoke(builder, "withDocumentFrom", InputStream.class, failing)).isInstanceOf(IOException.class).hasMessage("broken");
        }
    }

    @Test
    public void separateInterfaceDeclaresTheInstanceBinaryWithers()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/valueclass-binaries.xsd")
                                    .args("-informaticum-xjc-construction", "-construction-binary-instance-withers").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source("catalogue/valueclassbinaries/Payload.java")).contains("Payload withContentFrom(ByteBuffer content)",
                                                                                       "Payload withContentFrom(InputStream content)\n        throws IOException, IllegalArgumentException\n    ;");
        try (final var compiled = result.compile()) {
            assertThat(compiled.loadClass("catalogue.valueclassbinaries.Payload").getMethod("withContentFrom", InputStream.class).getExceptionTypes())
                .contains(IOException.class);
        }
    }

}
