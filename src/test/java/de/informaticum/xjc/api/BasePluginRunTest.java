package de.informaticum.xjc.api;

import static de.informaticum.xjc.util.OutlineAnalysis.fullNameOf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import java.io.IOException;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import org.junit.BeforeClass;
import org.junit.Test;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import com.sun.codemodel.JDefinedClass;
import com.sun.tools.xjc.Options;
import com.sun.tools.xjc.model.CElementInfo;
import com.sun.tools.xjc.outline.ClassOutline;
import com.sun.tools.xjc.outline.ElementOutline;
import com.sun.tools.xjc.outline.EnumOutline;
import com.sun.tools.xjc.outline.Outline;
import com.sun.tools.xjc.outline.PackageOutline;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Tests the main entry point {@link BasePlugin#run(Outline, Options, ErrorHandler)}: the order of the sub-method calls, the result combination, the accessibility of the
 * current outline/options/error handler, and the error behaviour (since d8214b1).
 */
public class BasePluginRunTest {

    private static Outline outline;

    private static Options options;

    @BeforeClass
    public static void loadOutline() {
        final var result = XjcRunner.forSchemas("/xsd/inheritance.xsd", "/xsd/nested.xsd", "/xsd/elements.xsd").run();
        assertThat(result.isSuccessful()).isTrue();
        outline = result.outline();
        options = result.options();
    }

    private static class RecordingPlugin
    extends BasePlugin {

        final List<String> calls = new ArrayList<>();

        Exception exceptionToThrow = null;

        Error errorToThrow = null;

        boolean prepareResult = true;

        @Override
        public Entry<String, String> getOptionEntry() {
            return new SimpleImmutableEntry<>("recording", "Records all calls.");
        }

        @Override
        protected boolean prepareRun()
        throws Exception {
            this.calls.add("prepare");
            assertThat(this.outline()).isSameAs(outline);
            assertThat(this.options()).isSameAs(options);
            assertThat(this.errorHandler()).isNotNull();
            return this.prepareResult;
        }

        @Override
        protected boolean runPackage(final PackageOutline pakkage) {
            this.calls.add("package " + fullNameOf(pakkage));
            return true;
        }

        @Override
        protected boolean runObjectFactory(final JDefinedClass $Factory) {
            this.calls.add("factory " + $Factory.fullName());
            return true;
        }

        @Override
        protected boolean runClass(final ClassOutline clazz)
        throws Exception {
            this.calls.add("class " + fullNameOf(clazz));
            if (this.exceptionToThrow != null) {
                throw this.exceptionToThrow;
            }
            if (this.errorToThrow != null) {
                throw this.errorToThrow;
            }
            return true;
        }

        @Override
        protected boolean runEnum(final EnumOutline enumeration) {
            this.calls.add("enum " + enumeration.clazz.fullName());
            return true;
        }

        @Override
        protected boolean runElement(final ElementOutline element) {
            this.calls.add("element " + element.implClass.fullName());
            return true;
        }

        @Override
        protected boolean runElementInfo(final CElementInfo elementInfo) {
            this.calls.add("elementInfo " + elementInfo.getElementName().getLocalPart());
            return true;
        }

    }

    private static final class RecordingErrorHandler
    implements ErrorHandler {

        final List<SAXParseException> fatalErrors = new ArrayList<>();

        RuntimeException exceptionToThrow = null;

        @Override
        public void warning(final SAXParseException exception) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void error(final SAXParseException exception) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void fatalError(final SAXParseException exception) {
            this.fatalErrors.add(exception);
            if (this.exceptionToThrow != null) {
                throw this.exceptionToThrow;
            }
        }

    }

    @Test
    public void testAccessorsFailOutsideOfRun() {
        final var plugin = new RecordingPlugin();
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(plugin::outline);
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(plugin::options);
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(plugin::errorHandler);
    }

    @Test
    public void testOrderOfCalls()
    throws Exception {
        final var plugin = new RecordingPlugin();
        assertThat(plugin.run(outline, options, new RecordingErrorHandler())).isTrue();
        final var calls = plugin.calls;
        // 1. prepare; 2. each package (sorted by name) directly followed by its object factory; 3. classes; 4. enums; 5. element infos
        assertThat(calls.get(0)).isEqualTo("prepare");
        assertThat(calls.subList(1, 7)).containsExactly("package catalogue.elements", "factory catalogue.elements.ObjectFactory",
                                                         "package catalogue.inheritance", "factory catalogue.inheritance.ObjectFactory",
                                                         "package catalogue.nested", "factory catalogue.nested.ObjectFactory");
        final var lastClass = calls.lastIndexOf(calls.stream().filter(c -> c.startsWith("class ")).reduce((a, b) -> b).orElseThrow());
        assertThat(calls.indexOf("enum catalogue.nested.Colour")).isGreaterThan(lastClass);
        assertThat(calls.subList(calls.indexOf("enum catalogue.nested.Colour") + 1, calls.size())).allMatch(c -> c.startsWith("elementInfo "));
        // classes in hierarchical order: super classes first
        assertThat(calls).containsSubsequence("class catalogue.inheritance.AbstractBase", "class catalogue.inheritance.Middle", "class catalogue.inheritance.Leaf");
        assertThat(calls).containsSubsequence("class catalogue.inheritance.Middle", "class catalogue.inheritance.FieldlessDerived");
        assertThat(calls).containsSubsequence("class catalogue.inheritance.FieldlessBase", "class catalogue.inheritance.DerivedFromFieldless");
        // nested classes are visited as classes, too
        assertThat(calls).contains("class catalogue.nested.Outer.Inner", "class catalogue.nested.Outer.Inner.Innermost");
        // all elements without own class are visited as element infos
        assertThat(calls).contains("elementInfo homeAddress", "elementInfo workAddress", "elementInfo comment");
        assertThat(calls.stream().filter(c -> c.startsWith("element "))).isEmpty();
        // phases do not interleave
        assertThat(calls.lastIndexOf(calls.stream().filter(c -> c.startsWith("factory ")).reduce((a, b) -> b).orElseThrow()))
            .isLessThan(calls.indexOf(calls.stream().filter(c -> c.startsWith("class ")).findFirst().orElseThrow()));
    }

    @Test
    public void testElementsWithOwnClassAreVisitedAsElements()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/elementclasses.xsd").run();
        assertThat(result.isSuccessful()).isTrue();
        final var plugin = new RecordingPlugin() {
            @Override
            protected boolean prepareRun() {
                this.calls.add("prepare");
                return true;
            }
        };
        assertThat(plugin.run(result.outline(), result.options(), new RecordingErrorHandler())).isTrue();
        // elements with own class (i.e., element outlines) are visited as elements after the classes, in order of appearance (not sorted)
        assertThat(plugin.calls).containsSubsequence("class catalogue.elementclasses.Shape", "element catalogue.elementclasses.Origin",
                                                     "element catalogue.elementclasses.Label");
        assertThat(plugin.calls.stream().filter(c -> c.startsWith("element "))).containsExactly("element catalogue.elementclasses.Origin",
                                                                                                "element catalogue.elementclasses.Label");
        assertThat(plugin.calls.stream().filter(c -> c.startsWith("elementInfo "))).isEmpty();
    }

    @Test
    public void testResultIsCombinationOfAllSubResults()
    throws Exception {
        final var plugin = new RecordingPlugin();
        plugin.prepareResult = false;
        assertThat(plugin.run(outline, options, new RecordingErrorHandler())).isFalse();
        // a "false" sub-result does not stop the run
        assertThat(plugin.calls).anyMatch(c -> c.startsWith("class "));
    }

    @Test
    public void testSaxParseExceptionIsRethrownWithoutReport() {
        final var plugin = new RecordingPlugin();
        final var handler = new RecordingErrorHandler();
        final var original = new SAXParseException("original", null);
        plugin.exceptionToThrow = original;
        final var thrown = catchThrowableOfType(() -> plugin.run(outline, options, handler), SAXParseException.class);
        assertThat(thrown).isSameAs(original);
        assertThat(handler.fatalErrors).isEmpty();
    }

    @Test
    public void testRuntimeExceptionIsWrappedAndReported() {
        assertWrappedAndReported(new IllegalStateException("runtime"), false);
    }

    @Test
    public void testCheckedExceptionIsWrappedAndReported() {
        assertWrappedAndReported(new IOException("checked"), false);
    }

    @Test
    public void testOtherSaxExceptionIsWrappedAndReported() {
        assertWrappedAndReported(new SAXException("sax"), false);
    }

    @Test
    public void testAssertionErrorIsWrappedAndReported() {
        assertWrappedAndReported(new AssertionError("assertion"), true);
    }

    private static void assertWrappedAndReported(final Throwable cause, final boolean isError) {
        final var plugin = new RecordingPlugin();
        final var handler = new RecordingErrorHandler();
        if (isError) {
            plugin.errorToThrow = (Error) cause;
        } else {
            plugin.exceptionToThrow = (Exception) cause;
        }
        final var thrown = catchThrowableOfType(() -> plugin.run(outline, options, handler), SAXParseException.class);
        assertThat(thrown).isNotNull().hasMessage(cause.getMessage());
        if (isError) {
            // an AssertionError is wrapped within a RuntimeException first
            assertThat(thrown.getCause()).isExactlyInstanceOf(RuntimeException.class).hasCause(cause);
        } else {
            assertThat(thrown.getCause()).isSameAs(cause);
        }
        assertThat(handler.fatalErrors).containsExactly(thrown);
    }

    @Test
    public void testExceptionOfErrorHandlerAbortsTheRun() {
        final var plugin = new RecordingPlugin();
        final var handler = new RecordingErrorHandler();
        plugin.exceptionToThrow = new IllegalStateException("runtime");
        handler.exceptionToThrow = new IllegalArgumentException("handler gives up");
        final var thrown = catchThrowableOfType(() -> plugin.run(outline, options, handler), IllegalArgumentException.class);
        assertThat(thrown).isSameAs(handler.exceptionToThrow);
        assertThat(handler.fatalErrors).hasSize(1);
    }

    @Test
    public void testOtherErrorsAreNotCaught() {
        final var plugin = new RecordingPlugin();
        final var handler = new RecordingErrorHandler();
        plugin.errorToThrow = new StackOverflowError("other error");
        assertThatExceptionOfType(StackOverflowError.class).isThrownBy(() -> plugin.run(outline, options, handler));
        assertThat(handler.fatalErrors).isEmpty();
    }

}
