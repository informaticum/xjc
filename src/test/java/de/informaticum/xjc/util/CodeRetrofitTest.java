package de.informaticum.xjc.util;

import static com.sun.codemodel.JMod.PUBLIC;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import org.junit.Before;
import org.junit.Test;
import com.sun.codemodel.JClassAlreadyExistsException;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JMethod;

/**
 * Tests {@link CodeRetrofit}: Javadoc helpers, body erasure, relaying of thrown exceptions and parameter Javadoc, and copying of annotations (partly based on reflective access
 * to codemodel internals).
 */
public class CodeRetrofitTest {

    private JCodeModel model;

    private JDefinedClass $Foo;

    private JMethod $origin;

    private JMethod $caller;

    @Before
    public void setUp()
    throws JClassAlreadyExistsException {
        this.model = new JCodeModel();
        this.$Foo = this.model._package("my.pakkage")._class(PUBLIC, "Foo");
        this.$origin = this.$Foo.method(PUBLIC, void.class, "origin");
        this.$caller = this.$Foo.method(PUBLIC, void.class, "caller");
    }

    @Test
    public void testJavadocSectionAndBreak() {
        // empty Javadoc stays empty
        assertThat(CodeRetrofit.javadocSection(this.$origin).isEmpty()).isTrue();
        assertThat(CodeRetrofit.javadocBreak(this.$origin).isEmpty()).isTrue();
        // non-empty Javadoc gets a hard (paragraph) or soft (line) break
        this.$origin.javadoc().append("Text.");
        CodeRetrofit.javadocSection(this.$origin);
        assertThat(this.$origin.javadoc()).containsExactly("Text.", format("%n%n"));
        CodeRetrofit.javadocBreak(this.$origin);
        assertThat(this.$origin.javadoc()).containsExactly("Text.", format("%n%n"), format("%n"));
        final var $part = this.$origin.javadoc().addReturn().append("Value.");
        CodeRetrofit.javadocSection($part);
        CodeRetrofit.javadocBreak($part);
        assertThat($part).containsExactly("Value.", format("%n%n"), format("%n"));
        assertThat(CodeRetrofit.eraseJavadoc($part)).isEmpty();
    }

    @Test
    public void testSortJavadocThrows() {
        final var $IllegalStateException = this.model.ref(IllegalStateException.class);
        final var $IOException = this.model.ref(java.io.IOException.class);
        final var $IllegalArgumentException = this.model.ref(IllegalArgumentException.class);
        this.$origin.javadoc().addThrows($IllegalStateException).append("state");
        assertThat(CodeRetrofit.sortJavadocThrows(this.$origin)).isSameAs(this.$origin);
        this.$origin.javadoc().addThrows($IllegalArgumentException).append("argument");
        this.$origin.javadoc().addThrows($IOException).append("io");
        // sorted by the exceptions' full names, regardless of the order of addition; repeated sorting keeps the tags
        assertThat(CodeModelAnalysis.allJavadocThrows(CodeRetrofit.sortJavadocThrows(this.$origin)).keySet()).containsExactly($IOException, $IllegalArgumentException,
                                                                                                                              $IllegalStateException);
    }

    @Test
    public void testEraseBody() {
        this.$origin.body().directStatement("doSomething();");
        final var $body = CodeRetrofit.eraseBody(this.$origin);
        assertThat($body.isEmpty()).isTrue();
        assertThat(this.$origin.body()).isSameAs($body);
    }

    @Test
    public void testRelayThrows() {
        final var $IOException = this.model.ref(IOException.class);
        this.$origin._throws($IOException);
        this.$origin.javadoc().addThrows($IOException).append("on I/O failure");
        // without Javadoc
        CodeRetrofit.relayThrows(this.$origin, this.$caller);
        assertThat(CodeModelAnalysis.allThrows(this.$caller)).containsExactly($IOException);
        assertThat(CodeModelAnalysis.allJavadocThrows(this.$caller)).isEmpty();
        // without Javadoc, explicitly by a null reason
        final var $silent = this.$Foo.method(PUBLIC, void.class, "silent");
        CodeRetrofit.relayThrows(this.$origin, $silent, null);
        assertThat(CodeModelAnalysis.allThrows($silent)).containsExactly($IOException);
        assertThat(CodeModelAnalysis.allJavadocThrows($silent)).isEmpty();
        // with copied Javadoc
        final var $copier = this.$Foo.method(PUBLIC, void.class, "copier");
        CodeRetrofit.relayThrows(this.$origin, $copier, CodeRetrofit.COPY_JAVADOC);
        assertThat($copier.javadoc().addThrows($IOException)).containsExactly("on I/O failure");
        // with custom reason
        final var $reasoner = this.$Foo.method(PUBLIC, void.class, "reasoner");
        CodeRetrofit.relayThrows(this.$origin, $reasoner, "because of origin");
        assertThat($reasoner.javadoc().addThrows($IOException)).containsExactly("because of origin");
    }

    @Test
    public void testRelayParamDoc() {
        final var $param = this.$origin.param(String.class, "value");
        this.$origin.javadoc().addParam($param).append("the value");
        final var $callerParam = this.$caller.param(String.class, "value");
        CodeRetrofit.relayParamDoc(this.$origin, this.$caller, $callerParam);
        assertThat(this.$caller.javadoc().addParam($callerParam)).containsExactly("the value");
    }

    @Test
    public void testCopyAnnotation() {
        final var $original = this.$origin.annotate(Deprecated.class).param("since", "1.0").param("forRemoval", true);
        final var $copy = CodeRetrofit.copyAnnotation($original, this.$caller);
        assertThat($copy).isNotSameAs($original);
        assertThat($copy.getAnnotationClass()).isEqualTo($original.getAnnotationClass());
        assertThat($copy.getAnnotationMembers()).containsOnlyKeys("since", "forRemoval");
        assertThat(CodeModelAnalysis.render($copy)).isEqualTo(CodeModelAnalysis.render($original));
        assertThat(this.$caller.annotations()).containsExactly($copy);
        // changing the copy does not change the original
        $copy.param("since", "2.0");
        assertThat(CodeModelAnalysis.render($original)).contains("1.0").doesNotContain("2.0");
    }

    @Test
    public void testCopyAnnotationWithoutMembers() {
        final var $original = this.$origin.annotate(Deprecated.class);
        final var $copy = CodeRetrofit.copyAnnotation($original, this.$caller);
        assertThat($copy.getAnnotationMembers()).isEmpty();
        // neither the original nor the copy is rendered with parentheses
        assertThat(CodeModelAnalysis.render($original)).isEqualTo("@java.lang.Deprecated");
        assertThat(CodeModelAnalysis.render($copy)).isEqualTo("@java.lang.Deprecated");
    }

}
