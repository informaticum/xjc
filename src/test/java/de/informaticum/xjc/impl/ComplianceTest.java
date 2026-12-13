package de.informaticum.xjc.impl;

import static com.sun.codemodel.JMod.PROTECTED;
import static com.sun.codemodel.JMod.PUBLIC;
import static com.sun.codemodel.JMod.STATIC;
import static de.informaticum.xjc.impl.Compliance.findImplementation;
import static de.informaticum.xjc.impl.Compliance.isCompliantReturnType;
import static de.informaticum.xjc.impl.Compliance.isCompliantThrows;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import de.informaticum.xjc.testing.interfaces.NamedBase;

public class ComplianceTest {

    private JCodeModel model;
    private JDefinedClass $Person;

    @Before
    public void prepare()
    throws Exception {
        this.model = new JCodeModel();
        this.$Person = this.model._class("test.Person");
    }

    @Test
    public void returnTypes() {
        final var m = this.model;
        assertThat(isCompliantReturnType(m.INT, m.INT)).isTrue();
        assertThat(isCompliantReturnType(m.VOID, m.VOID)).isTrue();
        assertThat(isCompliantReturnType(m.ref(Number.class), m.INT)).isFalse();
        assertThat(isCompliantReturnType(m.INT, m.ref(Integer.class))).isFalse();
        assertThat(isCompliantReturnType(m.ref(CharSequence.class), m.ref(String.class))).isTrue();
        assertThat(isCompliantReturnType(m.ref(String.class), m.ref(CharSequence.class))).isFalse();
    }

    @Test
    public void ownMethodIsFound() {
        this.$Person.method(PUBLIC, String.class, "getName")._throws(IOException.class);
        final var impl = findImplementation(this.$Person, "getName");
        assertThat(impl).isPresent();
        assertThat(impl.get().returnType.fullName()).isEqualTo("java.lang.String");
        assertThat(impl.get().thrown).extracting(t -> t.fullName()).containsExactly("java.io.IOException");
    }

    @Test
    public void ownMethodMustBePublicInstanceMethod() {
        this.$Person.method(PROTECTED, String.class, "getName");
        this.$Person.method(PUBLIC | STATIC, int.class, "getAge");
        assertThat(findImplementation(this.$Person, "getName")).isEmpty();
        assertThat(findImplementation(this.$Person, "getAge")).isEmpty();
    }

    @Test
    public void ownMethodHidesInheritedMethod()
    throws Exception {
        final var $Base = this.model._class("test.Base");
        $Base.method(PUBLIC, String.class, "getName");
        this.$Person._extends($Base).method(PROTECTED, String.class, "getName");
        assertThat(findImplementation(this.$Person, "getName")).isEmpty();
    }

    @Test
    public void methodOfDefinedSuperClassIsFound()
    throws Exception {
        final var $Base = this.model._class("test.Base");
        $Base.method(PUBLIC, void.class, "setName").param(String.class, "name");
        this.$Person._extends($Base);
        assertThat(findImplementation(this.$Person, "setName", this.model.ref(String.class))).isPresent();
        assertThat(findImplementation(this.$Person, "setName", this.model.ref(Object.class))).isEmpty();
    }

    @Test
    public void methodOfRuntimeSuperClassIsFound() {
        this.$Person._extends(NamedBase.class);
        final var impl = findImplementation(this.$Person, "getName");
        assertThat(impl).isPresent();
        assertThat(impl.get().returnType.fullName()).isEqualTo("java.lang.String");
        assertThat(findImplementation(this.$Person, "getNickname")).as("protected").isEmpty();
        assertThat(findImplementation(this.$Person, "getAge")).as("static").isEmpty();
        assertThat(findImplementation(this.$Person, "getBirthday")).as("missing").isEmpty();
    }

    @Test
    public void methodOfObjectIsFound() {
        final var impl = findImplementation(this.$Person, "equals", this.model.ref(Object.class));
        assertThat(impl).isPresent();
        assertThat(impl.get().returnType).isSameAs(this.model.BOOLEAN);
        assertThat(impl.get().thrown).isEmpty();
        assertThat(findImplementation(this.$Person, "wait", this.model.LONG).get().thrown).extracting(t -> t.fullName())
                                                                                         .containsExactly("java.lang.InterruptedException");
    }

    @Test
    public void unknownSuperClassIsNotAnalysable() {
        this.$Person._extends(this.model.ref("no.such.Base"));
        assertThat(findImplementation(this.$Person, "equals", this.model.ref(Object.class))).isEmpty();
    }

    @Test
    public void throwsClauses()
    throws Exception {
        final var m = this.model;
        final var $IO = m.ref(IOException.class);
        final var $FileNotFound = m.ref(FileNotFoundException.class);
        final var $Custom = m._class("test.CustomException")._extends(IOException.class);
        final var $Unknown = m.ref("no.such.UnknownException");
        assertThat(isCompliantThrows(List.of(), List.of())).isTrue();
        assertThat(isCompliantThrows(List.of(), List.of($IO))).isFalse();
        assertThat(isCompliantThrows(List.of($IO), List.of($FileNotFound, $Custom))).isTrue();
        assertThat(isCompliantThrows(List.of($FileNotFound), List.of($IO))).isFalse();
        assertThat(isCompliantThrows(List.of(m.ref(Exception.class)), List.of($IO))).isTrue();
        assertThat(isCompliantThrows(List.of(), List.of(m.ref(IllegalStateException.class), m.ref(AssertionError.class)))).as("unchecked").isTrue();
        assertThat(isCompliantThrows(List.of(), List.of($Unknown))).as("unknown is considered checked").isFalse();
        assertThat(isCompliantThrows(List.of($Unknown), List.of($Unknown))).isTrue();
    }

}
