package de.informaticum.xjc.testing;

import static com.sun.codemodel.JMod.PUBLIC;
import static de.informaticum.xjc.util.CodeModelAnalysis.getDefinedClass;
import static de.informaticum.xjc.util.CodeRetrofit.eraseBody;
import org.xml.sax.ErrorHandler;
import com.sun.codemodel.JDefinedClass;
import com.sun.tools.xjc.Options;
import com.sun.tools.xjc.Plugin;
import com.sun.tools.xjc.outline.Outline;

/**
 * Test-only XJC plug-ins that prepare a specific situation in the generated code before the informaticum's plug-ins run (thus, their options must be listed first). They are
 * registered in {@code src/test/resources/META-INF/services/com.sun.tools.xjc.Plugin}, i.e., within the test classpath only.
 */
public final class PreparationPlugins {

    private PreparationPlugins() {
        throw new UnsupportedOperationException();
    }

    private static JDefinedClass definedClass(final Outline outline, final String fullName) {
        return getDefinedClass(outline.getCodeModel(), fullName).orElseThrow(() -> new IllegalStateException("No such generated class: " + fullName));
    }

    /**
     * Adds a setter {@code setOptionalStrings(List<String>)} to {@code catalogue.collections.Collections}.
     */
    public static final class CollectionSetter
    extends Plugin {

        @Override
        public String getOptionName() {
            return "test-prepare-collection-setter";
        }

        @Override
        public String getUsage() {
            return "  -test-prepare-collection-setter : (test only)";
        }

        @Override
        public boolean run(final Outline outline, final Options options, final ErrorHandler errorHandler) {
            final var $Collections = definedClass(outline, "catalogue.collections.Collections");
            final var $field = $Collections.fields().get("optionalStrings");
            final var $setter = $Collections.method(PUBLIC, void.class, "setOptionalStrings");
            final var $param = $setter.param($field.type(), "value");
            $setter.body().assign($field, $param);
            return true;
        }

    }

    /**
     * Changes the getter {@code getOptionalString()} of {@code catalogue.fields.Fields} to return {@code Optional<String>}.
     */
    public static final class OptionalGetter
    extends Plugin {

        @Override
        public String getOptionName() {
            return "test-prepare-optional-getter";
        }

        @Override
        public String getUsage() {
            return "  -test-prepare-optional-getter : (test only)";
        }

        @Override
        public boolean run(final Outline outline, final Options options, final ErrorHandler errorHandler) {
            final var $Fields = definedClass(outline, "catalogue.fields.Fields");
            final var $model = outline.getCodeModel();
            final var $getter = $Fields.getMethod("getOptionalString", new com.sun.codemodel.JType[0]);
            $getter.type($model.ref(java.util.Optional.class).narrow(String.class));
            eraseBody($getter)._return($model.ref(java.util.Optional.class).staticInvoke("ofNullable").arg($Fields.fields().get("optionalString")));
            return true;
        }

    }

    /**
     * Adds the methods {@code getOptionalStringOrDefault(String)} to {@code catalogue.fields.Fields} and {@code getOptionalStringsOrEmpty()} to
     * {@code catalogue.collections.Collections}, i.e., the methods {@code -properties-optional-ordefault} intends to generate.
     */
    public static final class OrDefaultGetters
    extends Plugin {

        @Override
        public String getOptionName() {
            return "test-prepare-ordefault-getters";
        }

        @Override
        public String getUsage() {
            return "  -test-prepare-ordefault-getters : (test only)";
        }

        @Override
        public boolean run(final Outline outline, final Options options, final ErrorHandler errorHandler) {
            final var $model = outline.getCodeModel();
            final var $Fields = definedClass(outline, "catalogue.fields.Fields");
            final var $orDefault = $Fields.method(PUBLIC, String.class, "getOptionalStringOrDefault");
            $orDefault.param(String.class, "prepared");
            $orDefault.body()._return(com.sun.codemodel.JExpr.lit("prepared"));
            final var $Collections = definedClass(outline, "catalogue.collections.Collections");
            final var $orEmpty = $Collections.method(PUBLIC, $model.ref(java.util.List.class).narrow(String.class), "getOptionalStringsOrEmpty");
            $orEmpty.body()._return(com.sun.codemodel.JExpr._null());
            return true;
        }

    }


    /**
     * Removes the setter {@code setBase64(byte[])} from {@code catalogue.primitives.Binaries}.
     */
    public static final class RemovedSetter
    extends Plugin {

        @Override
        public String getOptionName() {
            return "test-prepare-removed-setter";
        }

        @Override
        public String getUsage() {
            return "  -test-prepare-removed-setter : (test only)";
        }

        @Override
        public boolean run(final Outline outline, final Options options, final ErrorHandler errorHandler) {
            final var $Binaries = definedClass(outline, "catalogue.primitives.Binaries");
            $Binaries.methods().removeIf($m -> $m.name().equals("setBase64"));
            return true;
        }

    }

    /**
     * Adds the methods {@code viewDocumentAsByteBuffer()} and {@code assignDocumentFrom(ByteBuffer)} to {@code catalogue.binaries.Binaries}, i.e., methods
     * {@code -properties-binary-views} and {@code -properties-binary-assignments} intend to generate.
     */
    public static final class BinaryMethods
    extends Plugin {

        @Override
        public String getOptionName() {
            return "test-prepare-binary-methods";
        }

        @Override
        public String getUsage() {
            return "  -test-prepare-binary-methods : (test only)";
        }

        @Override
        public boolean run(final Outline outline, final Options options, final ErrorHandler errorHandler) {
            final var $Binaries = definedClass(outline, "catalogue.binaries.Binaries");
            final var $view = $Binaries.method(PUBLIC, java.nio.ByteBuffer.class, "viewDocumentAsByteBuffer");
            $view.body()._return(com.sun.codemodel.JExpr._null());
            final var $assignment = $Binaries.method(PUBLIC, void.class, "assignDocumentFrom");
            $assignment.param(java.nio.ByteBuffer.class, "prepared");
            return true;
        }

    }

}
