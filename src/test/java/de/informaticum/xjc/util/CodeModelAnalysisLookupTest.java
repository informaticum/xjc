package de.informaticum.xjc.util;

import static com.sun.codemodel.JMod.FINAL;
import static com.sun.codemodel.JMod.PRIVATE;
import static com.sun.codemodel.JMod.PROTECTED;
import static com.sun.codemodel.JMod.PUBLIC;
import static com.sun.codemodel.JMod.STATIC;
import static com.sun.codemodel.JMod.TRANSIENT;
import static com.sun.codemodel.JMod.VOLATILE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;
import com.sun.codemodel.JClassAlreadyExistsException;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JMethod;
import com.sun.codemodel.JVar;

/**
 * Tests the lookup and analysis methods of {@link CodeModelAnalysis} for constructors, methods, type variables, modifiers, thrown exceptions, and Javadoc (partly based on
 * reflective access to codemodel internals).
 */
public class CodeModelAnalysisLookupTest {

    private JCodeModel model;

    private JDefinedClass $Foo;

    private JMethod $defaultConstructor;

    private JMethod $valueConstructor;

    private JVar $value;

    private JMethod $plainMethod;

    private JMethod $stringMethod;

    private JMethod $optionalMethod;

    private JMethod $collectionMethod;

    @Before
    public void setUp()
    throws JClassAlreadyExistsException {
        this.model = new JCodeModel();
        this.$Foo = this.model._package("my.pakkage")._class(PUBLIC, "Foo");
        this.$defaultConstructor = this.$Foo.constructor(PUBLIC);
        this.$valueConstructor = this.$Foo.constructor(PUBLIC);
        this.$value = this.$valueConstructor.param(String.class, "value");
        this.$plainMethod = this.$Foo.method(PUBLIC, void.class, "doIt");
        this.$stringMethod = this.$Foo.method(PUBLIC, void.class, "doIt");
        this.$stringMethod.param(String.class, "arg");
        this.$optionalMethod = this.$Foo.method(PUBLIC, this.model.ref(Optional.class).narrow(String.class), "getOptional");
        this.$collectionMethod = this.$Foo.method(PUBLIC, this.model.ref(List.class).narrow(String.class), "getList");
    }

    @Test
    public void testGetConstructorVariants() {
        assertThat(CodeModelAnalysis.getConstructor(this.$Foo)).contains(this.$defaultConstructor);
        assertThat(CodeModelAnalysis.getConstructor(this.$Foo, String.class)).contains(this.$valueConstructor);
        assertThat(CodeModelAnalysis.getConstructor(this.$Foo, this.$value)).contains(this.$valueConstructor);
        assertThat(CodeModelAnalysis.getConstructor(this.$Foo, List.of(this.$value))).contains(this.$valueConstructor);
        assertThat(CodeModelAnalysis.getConstructor(this.$Foo, this.model.ref(String.class))).contains(this.$valueConstructor);
        assertThat(CodeModelAnalysis.getConstructor(this.$Foo, Integer.class)).isEmpty();
        assertThat(CodeModelAnalysis.getConstructors(this.$Foo, $c -> true)).containsExactly(this.$defaultConstructor, this.$valueConstructor);
    }

    @Test
    public void testGetMethodVariants() {
        assertThat(CodeModelAnalysis.getMethod(this.$Foo, "doIt")).contains(this.$plainMethod);
        assertThat(CodeModelAnalysis.getMethod(this.$Foo, "doIt", String.class)).contains(this.$stringMethod);
        assertThat(CodeModelAnalysis.getMethod(this.$Foo, "doIt", this.$value)).contains(this.$stringMethod);
        assertThat(CodeModelAnalysis.getMethod(this.$Foo, "doIt", List.of(this.$value))).contains(this.$stringMethod);
        assertThat(CodeModelAnalysis.getMethod(this.$Foo, "doIt", this.model.ref(String.class))).contains(this.$stringMethod);
        // no boxing/unboxing within the lookup
        assertThat(CodeModelAnalysis.getMethod(this.$Foo, "doIt", Integer.class)).isEmpty();
        assertThat(CodeModelAnalysis.getMethod(this.$Foo, "noSuchMethod")).isEmpty();
        assertThat(CodeModelAnalysis.getMethods(this.$Foo, $m -> $m.name().equals("doIt"))).containsExactly(this.$plainMethod, this.$stringMethod);
    }

    @Test
    public void testOptionalAndCollectionMethods() {
        assertThat(CodeModelAnalysis.isOptionalMethod(this.$optionalMethod)).isTrue();
        assertThat(CodeModelAnalysis.isOptionalMethod(this.$collectionMethod)).isFalse();
        assertThat(CodeModelAnalysis.isCollectionMethod(this.$collectionMethod)).isTrue();
        assertThat(CodeModelAnalysis.isCollectionMethod(this.$plainMethod)).isFalse();
    }

    @Test
    public void testEnclosingAndEmbeddedClass()
    throws JClassAlreadyExistsException {
        assertThat(CodeModelAnalysis.enclosingClass(this.$plainMethod)).isSameAs(this.$Foo);
        final var $Bar = this.$Foo._class(PUBLIC | STATIC, "Bar");
        assertThat(CodeModelAnalysis.getEmbeddedClass(this.$Foo, "Bar")).contains($Bar);
        assertThat(CodeModelAnalysis.getEmbeddedClass(this.$Foo, "Baz")).isEmpty();
    }

    @Test
    public void testTypeVariables()
    throws JClassAlreadyExistsException {
        final var $Generic = this.model._package("my.pakkage")._class(PUBLIC, "Generic");
        final var $T = $Generic.generify("T");
        final var $Inner = $Generic._class(PUBLIC, "Inner");
        final var $I = $Inner.generify("I");
        final var $method = $Inner.method(PUBLIC, void.class, "generic");
        final var $M = $method.generify("M");
        assertThat(CodeModelAnalysis.getTypeVariable($method, "M")).contains($M);
        assertThat(CodeModelAnalysis.getTypeVariable($method, "I")).contains($I);
        assertThat(CodeModelAnalysis.getTypeVariable($method, "T")).contains($T);
        assertThat(CodeModelAnalysis.getTypeVariable($method, "X")).isEmpty();
        assertThat(CodeModelAnalysis.getTypeVariable($Inner, "T")).contains($T);
        assertThat(CodeModelAnalysis.getTypeVariable($Generic, "I")).isEmpty();
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> CodeModelAnalysis.getTypeVariable($method, "class"));
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> CodeModelAnalysis.getTypeVariable($Generic, "not valid"));
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> CodeModelAnalysis.getTypeVariable($method, "not valid"));
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> CodeModelAnalysis.getTypeVariable($Generic, "class"));
    }

    @Test
    public void testModifiers() {
        final var $field = this.$Foo.field(PRIVATE | STATIC | FINAL | TRANSIENT | VOLATILE, String.class, "field");
        final var mods = $field.mods();
        assertThat(CodeModelAnalysis.isPrivate(mods)).isTrue();
        assertThat(CodeModelAnalysis.isStatic(mods)).isTrue();
        assertThat(CodeModelAnalysis.isFinal(mods)).isTrue();
        assertThat(CodeModelAnalysis.isTransient(mods)).isTrue();
        assertThat(CodeModelAnalysis.isVolatile(mods)).isTrue();
        assertThat(CodeModelAnalysis.isPublic(mods)).isFalse();
        assertThat(CodeModelAnalysis.isProtected(mods)).isFalse();
        assertThat(CodeModelAnalysis.isProtected(this.$Foo.field(PROTECTED, int.class, "other").mods())).isTrue();
        assertThat(CodeModelAnalysis.isPublic(this.$plainMethod.mods())).isTrue();
    }

    @Test
    public void testThrowsAndJavadoc() {
        final var $IOException = this.model.ref(IOException.class);
        this.$plainMethod._throws($IOException);
        this.$plainMethod.javadoc().addThrows($IOException).append("on failure");
        this.$stringMethod.javadoc().addParam("arg").append("the argument");
        assertThat(CodeModelAnalysis.allThrows(this.$plainMethod)).containsExactly($IOException);
        assertThat(CodeModelAnalysis.doesThrow(this.$plainMethod, $IOException)).isTrue();
        assertThat(CodeModelAnalysis.doesThrow(this.$stringMethod, $IOException)).isFalse();
        assertThat(CodeModelAnalysis.allJavadocThrows(this.$plainMethod)).containsOnlyKeys($IOException);
        assertThat(CodeModelAnalysis.allJavadocParams(this.$stringMethod)).containsOnlyKeys("arg");
        // without any Javadoc yet
        assertThat(CodeModelAnalysis.currentJavadoc(this.$collectionMethod)).isEmpty();
        assertThat(CodeModelAnalysis.allJavadocParams(this.$collectionMethod)).isEmpty();
        assertThat(CodeModelAnalysis.allJavadocThrows(this.$collectionMethod)).isEmpty();
        assertThat(CodeModelAnalysis.currentJavadoc(this.$collectionMethod)).as("analysis must not create a Javadoc as a side effect").isEmpty();
        assertThat(CodeModelAnalysis.currentJavadoc(this.$plainMethod)).isPresent();
    }

    @Test
    public void testJavadocNames() {
        assertThat(CodeModelAnalysis.javadocNameOf(this.model.ref(String.class))).isEqualTo("java.lang.String");
        assertThat(CodeModelAnalysis.javadocSimpleNameOf(this.model.ref(String.class))).isEqualTo("String");
        // method names are rendered without the declaring class (i.e., for links within the same class)
        assertThat(CodeModelAnalysis.javadocNameOf(this.$stringMethod)).isEqualTo("doIt(java.lang.String)");
        assertThat(CodeModelAnalysis.javadocNameOf(this.$value)).isEqualTo("value");
    }

}
