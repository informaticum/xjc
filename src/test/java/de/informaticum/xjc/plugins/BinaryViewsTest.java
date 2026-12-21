package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.testing.GeneratedCode.call;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;
import java.util.Optional;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.CompiledClasses;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of the intended behaviour of {@code -properties-binary-views}: For each {@code byte[]} field with a getter, the properties plug-in generates the methods
 * {@code viewXxxAsByteBuffer()} and {@code viewXxxAsInputStream()}, which hand out the field's value without copying it. As the getter does, they hand out the live value unless
 * {@code -general-defensive-copies} is activated; with that option, the getter hands out a copy, whereas the views still do not copy but do not allow to modify the value either.
 * Their return types follow the getter, a {@code null} field is viewed as its default value (if any), and other field types holding binary data (e.g., {@code List<byte[]>} and
 * {@code JAXBElement<byte[]>}) are not considered. A separate interface (global binding customisation {@code generateValueClass="false"}) declares the views, too.
 */
public class BinaryViewsTest {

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

    private static void assign(final Object instance, final String name, final Object value)
    throws Exception {
        final var field = instance.getClass().getSuperclass().equals(Object.class) ? instance.getClass().getDeclaredField(name)
                                                                                   : instance.getClass().getSuperclass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(instance, value);
    }

    private static byte[] bytesOf(final ByteBuffer buffer) {
        final var bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        return bytes;
    }

    @Test
    public void viewsAreGeneratedForByteArrayFieldsOnly() {
        final var result = run("-informaticum-xjc-properties", "-properties-binary-views");
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source(BINARIES_JAVA)).contains("public ByteBuffer viewDocumentAsByteBuffer() {", "public InputStream viewDocumentAsInputStream() {",
                                                         "public ByteBuffer viewOptionalDocumentAsByteBuffer() {", "public ByteBuffer viewSignatureAsByteBuffer() {",
                                                         "public ByteBuffer viewChecksumAsByteBuffer() {")
                                                .doesNotContain("viewNillableDocument", "viewAttachment");
        assertThat(result.source("catalogue/binaries/ArchivedBinaries.java")).doesNotContain("view", "copyFreeInputStreamOf");
    }

    @Test
    public void viewsFollowTheGetter() {
        final var result = run("-informaticum-xjc-properties", "-properties-binary-views", "-properties-optional-getters", "-properties-final-getters");
        assertThat(result.source(BINARIES_JAVA)).contains("public final ByteBuffer viewDocumentAsByteBuffer() {",
                                                         "public final Optional<ByteBuffer> viewOptionalDocumentAsByteBuffer() {",
                                                         "public final Optional<InputStream> viewOptionalDocumentAsInputStream() {",
                                                         "public final ByteBuffer viewSignatureAsByteBuffer() {");
    }

    @Test
    public void viewsFollowTheDefensiveCopiesOption() {
        final var without = run("-informaticum-xjc-properties", "-properties-binary-views").source(BINARIES_JAVA);
        assertThat(without).contains("return ((this.document == null)?null:ByteBuffer.wrap(this.document));",
                                     "return ((this.document == null)?null:new ByteArrayInputStream(this.document));")
                           .doesNotContain("asReadOnlyBuffer", "copyFreeInputStreamOf");
        final var with = run("-informaticum-xjc-properties", "-properties-binary-views", "-general-defensive-copies").source(BINARIES_JAVA);
        assertThat(with).contains("return ((this.document == null)?null:ByteBuffer.wrap(this.document).asReadOnlyBuffer());",
                                  "return ((this.document == null)?null:copyFreeInputStreamOf(this.document));",
                                  "private static InputStream copyFreeInputStreamOf(final byte[] bytes) {", "public synchronized long transferTo(final OutputStream out)",
                                  "// keep until the baseline is Java 25: ByteArrayInputStream#transferTo of earlier JDKs hands its internal array to the given stream");
    }

    @Test
    public void viewsHandOutTheLiveValueWithoutDefensiveCopies()
    throws Exception {
        final var result = run("-informaticum-xjc-properties", "-properties-binary-views");
        try (final var compiled = result.compile()) {
            final var binaries = newBinaries(compiled);
            final var bytes = new byte[] { 1, 2, 3 };
            assign(binaries, "document", bytes);
            // as the getter does, the view refers to the very same array, so any modification affects the instance
            final var buffer = (ByteBuffer) call(binaries, "viewDocumentAsByteBuffer");
            assertThat(buffer.array()).isSameAs(bytes).isSameAs(call(binaries, "getDocument"));
            buffer.put(0, (byte) 7);
            assertThat((byte[]) call(binaries, "getDocument")).containsExactly(7, 2, 3);
            assertThat(((InputStream) call(binaries, "viewDocumentAsInputStream")).readAllBytes()).containsExactly(7, 2, 3);
        }
    }

    @Test
    public void viewsNeitherCopyNorAllowToModifyTheBytes()
    throws Exception {
        final var result = run("-informaticum-xjc-properties", "-properties-binary-views", "-properties-adopt-getters", "-general-defensive-copies");
        try (final var compiled = result.compile()) {
            final var binaries = newBinaries(compiled);
            final var bytes = new byte[] { 1, 2, 3 };
            assign(binaries, "document", bytes);
            // the getter hands out a defensive copy, the views do not copy
            assertThat((byte[]) call(binaries, "getDocument")).isNotSameAs(bytes).containsExactly(1, 2, 3);
            final var buffer = (ByteBuffer) call(binaries, "viewDocumentAsByteBuffer");
            final var stream = (InputStream) call(binaries, "viewDocumentAsInputStream");
            bytes[0] = 42;
            assertThat(bytesOf(buffer.duplicate())).containsExactly(42, 2, 3);
            assertThat(stream.readAllBytes()).containsExactly(42, 2, 3);
            // the view does not allow to modify the bytes
            assertThat(buffer.isReadOnly()).isTrue();
            assertThat(buffer.hasArray()).isFalse();
            assertThatThrownBy(buffer::array).isInstanceOf(ReadOnlyBufferException.class);
            assertThatThrownBy(() -> buffer.put(0, (byte) 7)).isInstanceOf(ReadOnlyBufferException.class);
            assertThat(bytes).containsExactly(42, 2, 3);
        }
    }

    @Test
    public void streamTransfersWithoutHandingOutTheBytes()
    throws Exception {
        final var result = run("-informaticum-xjc-properties", "-properties-binary-views", "-general-defensive-copies");
        try (final var compiled = result.compile()) {
            final var binaries = newBinaries(compiled);
            final var bytes = new byte[] { 1, 2, 3 };
            assign(binaries, "document", bytes);
            final var stream = (InputStream) call(binaries, "viewDocumentAsInputStream");
            final var received = new ByteArrayOutputStream();
            // a malicious resp. faulty stream that modifies the array it is given (ByteArrayInputStream#transferTo of JDK < 25 hands out its internal array)
            final var transferred = stream.transferTo(new OutputStream() {
                @Override
                public void write(final int b) {
                    received.write(b);
                }

                @Override
                public void write(final byte[] b, final int off, final int len) {
                    received.write(b, off, len);
                    b[off] = 99;
                }
            });
            assertThat(transferred).isEqualTo(3);
            assertThat(received.toByteArray()).containsExactly(1, 2, 3);
            assertThat(bytes).containsExactly(1, 2, 3);
        }
    }

    @Test
    public void viewsHandleNullAndDefaults()
    throws Exception {
        final var result = run("-informaticum-xjc-properties", "-properties-binary-views", "-properties-optional-getters");
        try (final var compiled = result.compile()) {
            final var binaries = newBinaries(compiled);
            assertThat(call(binaries, "viewDocumentAsByteBuffer")).isNull();
            assertThat(call(binaries, "viewDocumentAsInputStream")).isNull();
            assertThat(call(binaries, "viewOptionalDocumentAsByteBuffer")).isEqualTo(Optional.empty());
            assertThat(call(binaries, "viewOptionalDocumentAsInputStream")).isEqualTo(Optional.empty());
            assertThat(bytesOf((ByteBuffer) call(binaries, "viewSignatureAsByteBuffer"))).containsExactly(1, 2, 3);
            assertThat(((InputStream) call(binaries, "viewChecksumAsInputStream")).readAllBytes()).containsExactly(0xCA, 0xFE);
            assign(binaries, "optionalDocument", new byte[] { 5 });
            assertThat(((Optional<?>) call(binaries, "viewOptionalDocumentAsByteBuffer")).map(b -> bytesOf((ByteBuffer) b))).hasValueSatisfying(b -> assertThat(b).containsExactly(5));
        }
    }

    @Test
    public void existingViewIsSkipped() {
        final var result = run("-test-prepare-binary-methods", "-informaticum-xjc-properties", "-properties-binary-views");
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source(BINARIES_JAVA)).contains("public ByteBuffer viewDocumentAsByteBuffer() {\n        return null;\n    }",
                                                         "public InputStream viewDocumentAsInputStream() {");
    }

    @Test
    public void separateInterfaceDeclaresTheViews()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/valueclass-binaries.xsd").args("-informaticum-xjc-properties", "-properties-binary-views").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source("catalogue/valueclassbinaries/Payload.java")).contains("ByteBuffer viewContentAsByteBuffer();", "InputStream viewContentAsInputStream();");
        try (final var compiled = result.compile()) {
            assertThat(compiled.loadClass("catalogue.valueclassbinaries.Payload").getMethod("viewContentAsByteBuffer").getReturnType()).isEqualTo(ByteBuffer.class);
        }
    }

}
