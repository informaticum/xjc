package de.informaticum.xjc.impl;

import static com.sun.codemodel.JMod.PROTECTED;
import static com.sun.codemodel.JMod.PUBLIC;
import static com.sun.codemodel.JMod.STATIC;
import static de.informaticum.xjc.impl.Compliance.bindTypeArguments;
import static de.informaticum.xjc.impl.Compliance.findImplementation;
import static de.informaticum.xjc.impl.Compliance.isCompliantReturnType;
import static de.informaticum.xjc.impl.Compliance.isCompliantThrows;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import de.informaticum.xjc.impl.Compliance.Signature;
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

    @Test
    public void arrayReturnTypes() {
        final var m = this.model;
        final var $Strings = m.ref(String.class).array();
        assertThat(isCompliantReturnType(m.ref(Object.class).array(), $Strings)).isTrue();
        assertThat(isCompliantReturnType(m.INT.array(), m.INT.array())).isTrue();
        assertThat(isCompliantReturnType(m.ref(Object.class), $Strings)).isTrue();
        assertThat(isCompliantReturnType(m.ref(Number.class), $Strings)).isFalse();
        assertThat(isCompliantReturnType($Strings, m.ref(String.class))).isFalse();
    }

    @Test
    public void parameterisedReturnTypes() {
        final var m = this.model;
        final var $List = m.ref(List.class);
        final var $Integer = m.ref(Integer.class);
        assertThat(isCompliantReturnType($List.narrow(m.ref(Number.class).wildcard()), $List.narrow($Integer))).isTrue();
        assertThat(isCompliantReturnType($List.narrow(m.ref(Number.class).wildcard()), $List.narrow($Integer.wildcard()))).isTrue();
        assertThat(isCompliantReturnType($List.narrow(m.ref(Number.class).wildcard()), $List.narrow(String.class))).isFalse();
        assertThat(isCompliantReturnType($List.narrow(Number.class), $List.narrow($Integer))).as("invariant").isFalse();
        assertThat(isCompliantReturnType($List.narrow(Number.class), $List.narrow(m.ref(Number.class).wildcard()))).isFalse();
        assertThat(isCompliantReturnType($List, $List.narrow(String.class))).as("raw").isTrue();
        assertThat(isCompliantReturnType($List.narrow(String.class), $List)).isFalse();
        assertThat(isCompliantReturnType(m.ref(Collection.class).narrow(String.class), $List.narrow(String.class))).as("via defined super type").isFalse();
        assertThat(isCompliantReturnType(m.ref(Object.class).wildcard(), $Integer)).as("wildcards are type arguments only").isFalse();
    }

    @Test
    public void parameterisedReturnTypeOfDefinedSuperType()
    throws Exception {
        final var $Names = this.model._class("test.Names");
        final var $T = $Names.generify("T");
        $Names._extends(this.model.ref(ArrayList.class).narrow($T));
        final var $List = this.model.ref(List.class);
        // the code model does not substitute the type parameters of super types (Names<String> extends ArrayList<T>), and a runtime class's super types are raw types: so,
        // parameterised super types are not identified (conservatively), but raw ones are
        assertThat(isCompliantReturnType(this.model.ref(ArrayList.class).narrow(String.class), $Names.narrow(String.class))).isFalse();
        assertThat(isCompliantReturnType($List.narrow(String.class), $Names.narrow(String.class))).isFalse();
        assertThat(isCompliantReturnType($List, $Names.narrow(String.class))).isTrue();
    }

    @Test
    public void typeArgumentsAreBound()
    throws Exception {
        final var m = this.model;
        final var $T = m._class("test.Scratch").generify("T");
        final var $String = m.ref(String.class);
        this.$Person.method(PUBLIC, String.class, "getName");
        this.$Person.method(PUBLIC, void.class, "setName").param(String.class, "name");
        this.$Person.method(PUBLIC, void.class, "setNames").param(m.ref(List.class).narrow(m.ref(Number.class).wildcard()), "names");
        this.$Person.method(PUBLIC, int.class, "getAge");
        final var getName = new Signature("getName", $T, List.of(), List.of());
        final var setName = new Signature("setName", m.VOID, List.of($T), List.of());
        final var setNames = new Signature("setNames", m.VOID, List.of(m.ref(List.class).narrow($T.wildcard())), List.of());
        final var getAge = new Signature("getAge", $T, List.of(), List.of());
        final var throwing = new Signature("getName", m.ref(String.class), List.of(), List.of($T));
        assertThat(bindTypeArguments(this.$Person, List.of($T), List.of(getName, setName))).contains(List.of($String));
        assertThat(bindTypeArguments(this.$Person, List.of($T), List.of(setName, getName))).contains(List.of($String));
        assertThat(bindTypeArguments(this.$Person, List.of($T), List.of(setNames)).get()).extracting(t -> t.fullName()).containsExactly("java.lang.Number");
        assertThat(bindTypeArguments(this.$Person, List.of($T), List.of(getAge))).as("primitive").isEmpty();
        assertThat(bindTypeArguments(this.$Person, List.of($T), List.of(throwing))).as("unbound").isEmpty();
        assertThat(bindTypeArguments(this.$Person, List.of(), List.of(throwing))).contains(List.of());
    }

}
