package de.informaticum.xjc.impl;

import static com.sun.codemodel.ClassType.INTERFACE;
import static com.sun.codemodel.JMod.PRIVATE;
import static com.sun.codemodel.JMod.PUBLIC;
import static com.sun.codemodel.JMod.STATIC;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.LocalDate;
import org.junit.Before;
import org.junit.Test;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;

/**
 * Tests of {@link JDefinedClassBasedInterfaceCandidate}, i.e., of interface candidates defined in the code model (such as the hidden classes created by the
 * {@code IncludeSourcesPlugin}).
 * <p>
 * The test named {@code draft_*} proves the fix of a flaw of the draft.
 */
public class JDefinedClassBasedInterfaceCandidateTest {

    private JCodeModel model;
    private JDefinedClass $HasName;
    private JDefinedClass $Person;

    @Before
    public void prepare()
    throws Exception {
        this.model = new JCodeModel();
        this.$HasName = this.model._class(PUBLIC, "test.HasName", INTERFACE);
        this.$HasName.method(PUBLIC, String.class, "getName");
        this.$Person = this.model._class("test.Person");
        this.$Person.method(PUBLIC, String.class, "getName");
        this.$Person.method(PUBLIC, int.class, "getAge");
    }

    private JDefinedClass anInterface(final String name, final JDefinedClass... $supers)
    throws Exception {
        final var $Interface = this.model._class(PUBLIC, "test." + name, INTERFACE);
        for (final var $Super : $supers) {
            $Interface._implements($Super);
        }
        return $Interface;
    }

    /**
     * Proof of the fix of a known flaw: The messages named the rejected class a "generated class", although a class of the code model may also be a hidden class (e.g.,
     * created by the {@code IncludeSourcesPlugin}), and the message on a non-interface did not name the class.
     */
    @Test
    public void rejectsNullAndNonInterfaces() {
        assertThatIllegalArgumentException().isThrownBy(() -> new JDefinedClassBasedInterfaceCandidate(null)).withMessage("The given code-model class must be not null!");
        assertThatIllegalArgumentException().isThrownBy(() -> new JDefinedClassBasedInterfaceCandidate(this.$Person))
                                            .withMessage("The given code-model class [test.Person] must represent an interface!");
    }

    @Test
    public void nameIsFullName() {
        assertThat(new JDefinedClassBasedInterfaceCandidate(this.$HasName).name()).isEqualTo("test.HasName");
    }

    @Test
    public void classWithAllMethodsComplies() {
        assertThat(new JDefinedClassBasedInterfaceCandidate(this.$HasName).isCompliedBy(this.$Person)).isTrue();
    }

    @Test
    public void classWithCovariantReturnTypeComplies()
    throws Exception {
        final var $HasNameAsCharSequence = this.anInterface("HasNameAsCharSequence");
        $HasNameAsCharSequence.method(PUBLIC, CharSequence.class, "getName");
        assertThat(new JDefinedClassBasedInterfaceCandidate($HasNameAsCharSequence).isCompliedBy(this.$Person)).isTrue();
    }

    @Test
    public void classWithIncompatibleReturnTypeDoesNotComply()
    throws Exception {
        final var $HasNameAsInteger = this.anInterface("HasNameAsInteger");
        $HasNameAsInteger.method(PUBLIC, Integer.class, "getName");
        assertThat(new JDefinedClassBasedInterfaceCandidate($HasNameAsInteger).isCompliedBy(this.$Person)).isFalse();
    }

    @Test
    public void classWithMissingMethodDoesNotComply()
    throws Exception {
        final var $HasBirthday = this.anInterface("HasBirthday");
        $HasBirthday.method(PUBLIC, LocalDate.class, "getBirthday");
        assertThat(new JDefinedClassBasedInterfaceCandidate($HasBirthday).isCompliedBy(this.$Person)).isFalse();
    }

    @Test
    public void classWithParameterMatchComplies()
    throws Exception {
        this.$Person.method(PUBLIC, void.class, "setName").param(String.class, "name");
        final var $NameSetter = this.anInterface("NameSetter");
        $NameSetter.method(PUBLIC, void.class, "setName").param(String.class, "value");
        assertThat(new JDefinedClassBasedInterfaceCandidate($NameSetter).isCompliedBy(this.$Person)).isTrue();
    }

    @Test
    public void classImplementingTheInterfaceComplies() {
        final var $Named = this.$Person._implements(this.$HasName);
        assertThat(new JDefinedClassBasedInterfaceCandidate(this.$HasName).isCompliedBy($Named)).isTrue();
    }

    @Test
    public void superInterfaceDoesNotComplyWithSubInterface()
    throws Exception {
        final var $HasNameAndAge = this.anInterface("HasNameAndAge", this.$HasName);
        $HasNameAndAge.method(PUBLIC, int.class, "getAge");
        assertThat(new JDefinedClassBasedInterfaceCandidate($HasNameAndAge).isCompliedBy(this.$HasName)).isFalse();
    }

    @Test
    public void superInterfacesAreChecked()
    throws Exception {
        final var $HasNameAndAge = this.anInterface("HasNameAndAge", this.$HasName);
        $HasNameAndAge.method(PUBLIC, int.class, "getAge");
        assertThat(new JDefinedClassBasedInterfaceCandidate($HasNameAndAge).isCompliedBy(this.$Person)).isTrue();
        final var $HasBirthday = this.anInterface("HasBirthday");
        $HasBirthday.method(PUBLIC, LocalDate.class, "getBirthday");
        final var $HasAgeAndBirthday = this.anInterface("HasAgeAndBirthday", $HasBirthday);
        $HasAgeAndBirthday.method(PUBLIC, int.class, "getAge");
        assertThat(new JDefinedClassBasedInterfaceCandidate($HasAgeAndBirthday).isCompliedBy(this.$Person)).isFalse();
    }

    @Test
    public void superInterfaceNotDefinedInTheCodeModelIsNotAnalysable()
    throws Exception {
        // even though Person declares run(), the referred super interface Runnable is no defined class and thus cannot be analysed
        final var $NamedRunnable = this.anInterface("NamedRunnable");
        $NamedRunnable._implements(Runnable.class);
        this.$Person.method(PUBLIC, void.class, "run");
        assertThat(new JDefinedClassBasedInterfaceCandidate($NamedRunnable).isCompliedBy(this.$Person)).isFalse();
    }

    @Test
    public void addsTheInterface() {
        new JDefinedClassBasedInterfaceCandidate(this.$HasName).addInterfaceInto(this.$Person);
        assertThat(this.$Person._implements()).toIterable().containsExactly(this.$HasName);
    }

    @Test
    public void doesNotAddTheInterfaceIfAlreadyImplemented()
    throws Exception {
        final var $HasNameAndAge = this.anInterface("HasNameAndAge", this.$HasName);
        this.$Person._implements($HasNameAndAge);
        new JDefinedClassBasedInterfaceCandidate(this.$HasName).addInterfaceInto(this.$Person);
        assertThat(this.$Person._implements()).toIterable().containsExactly($HasNameAndAge);
    }

    @Test
    public void draft_staticAndPrivateMethodsAreNotMandatory()
    throws Exception {
        final var $HasNameAndStaticFactory = this.anInterface("HasNameAndStaticFactory");
        $HasNameAndStaticFactory.method(PUBLIC, String.class, "getName");
        $HasNameAndStaticFactory.method(PUBLIC | STATIC, String.class, "defaultName");
        $HasNameAndStaticFactory.method(PRIVATE, String.class, "helper");
        assertThat(new JDefinedClassBasedInterfaceCandidate($HasNameAndStaticFactory).isCompliedBy(this.$Person)).isTrue();
    }

    @Test
    public void draft_checkedExceptionsMustBeDeclaredByTheInterface()
    throws Exception {
        final var $Thrower = this.model._class("test.Thrower");
        $Thrower.method(PUBLIC, String.class, "getName")._throws(FileNotFoundException.class);
        assertThat(new JDefinedClassBasedInterfaceCandidate(this.$HasName).isCompliedBy($Thrower)).isFalse();
        final var $HasNameThrowing = this.anInterface("HasNameThrowing");
        $HasNameThrowing.method(PUBLIC, String.class, "getName")._throws(IOException.class);
        assertThat(new JDefinedClassBasedInterfaceCandidate($HasNameThrowing).isCompliedBy($Thrower)).isTrue();
    }

    @Test
    public void draft_genericInterfaceIsAddedWithTypeArguments()
    throws Exception {
        final var $NameSetter = this.anInterface("NameSetter");
        final var $T = $NameSetter.generify("T");
        $NameSetter.method(PUBLIC, void.class, "setName").param($T, "value");
        this.$Person.method(PUBLIC, void.class, "setName").param(String.class, "name");
        final var candidate = new JDefinedClassBasedInterfaceCandidate($NameSetter);
        assertThat(candidate.isCompliedBy(this.$Person)).isTrue();
        candidate.addInterfaceInto(this.$Person);
        assertThat(this.$Person._implements()).toIterable().extracting(i -> i.fullName()).containsExactly("test.NameSetter<java.lang.String>");
        assertThat(candidate.isCompliedBy(this.$Person)).as("already implemented").isTrue();
    }

    @Test
    public void draft_unsupportedSignaturesAreNotComplied()
    throws Exception {
        final var $GenericMethod = this.anInterface("GenericMethod");
        final var $getName = $GenericMethod.method(PUBLIC, String.class, "getName");
        $getName.generify("F");
        assertThat(new JDefinedClassBasedInterfaceCandidate($GenericMethod).isCompliedBy(this.$Person)).isFalse();
        final var $Getter = this.anInterface("Getter");
        final var $T = $Getter.generify("T");
        $Getter.method(PUBLIC, $T, "getName");
        final var $NamedGetter = this.anInterface("NamedGetter");
        final var $U = $NamedGetter.generify("U");
        $NamedGetter._implements($Getter.narrow($U));
        $NamedGetter.method(PUBLIC, $U, "getName");
        assertThat(new JDefinedClassBasedInterfaceCandidate($Getter).isCompliedBy(this.$Person)).isTrue();
        assertThat(new JDefinedClassBasedInterfaceCandidate($NamedGetter).isCompliedBy(this.$Person)).as("parameterised super interface").isFalse();
    }

    @Test
    public void parameterOfTypeVariableDoesNotComplyWithItsErasure()
    throws Exception {
        final var $Box = this.model._class("test.Box");
        $Box.method(PUBLIC, void.class, "setValue").param($Box.generify("T"), "value");
        final var $ObjectSetter = this.anInterface("ObjectSetter");
        $ObjectSetter.method(PUBLIC, void.class, "setValue").param(Object.class, "value");
        assertThat(new JDefinedClassBasedInterfaceCandidate($ObjectSetter).isCompliedBy($Box)).isFalse();
        final var $NumberBox = this.model._class("test.NumberBox");
        $NumberBox.method(PUBLIC, void.class, "setValue").param($NumberBox.generify("N", Number.class), "value");
        final var $NumberSetter = this.anInterface("NumberSetter");
        $NumberSetter.method(PUBLIC, void.class, "setValue").param(Number.class, "value");
        assertThat(new JDefinedClassBasedInterfaceCandidate($NumberSetter).isCompliedBy($NumberBox)).isFalse();
    }

    /**
     * Proof of the fix of a known flaw: Type variables were compared by their names, so that two distinct type variables of the same name were taken for the same type. Here,
     * {@code Box<T> extends Base<String>} inherits {@code setValue(T)} of {@code Base<T>} (i.e., {@code setValue(String)}) and declares {@code T getValue()} with its own
     * {@code T}. Thus, {@code Box} does not comply with {@code Property<V>}, but the type variable {@code T} of {@code Base} was taken for the type variable {@code T} of
     * {@code Box}, and {@code implements Property<T>} was added, which does not compile.
     */
    @Test
    public void distinctTypeVariablesOfTheSameNameDiffer()
    throws Exception {
        final var $Base = this.model._class("test.Base");
        $Base.method(PUBLIC, void.class, "setValue").param($Base.generify("T"), "value");
        final var $Box = this.model._class("test.Box");
        $Box._extends($Base.narrow(String.class));
        $Box.method(PUBLIC, $Box.generify("T"), "getValue");
        final var $Property = this.anInterface("Property");
        final var $V = $Property.generify("V");
        $Property.method(PUBLIC, void.class, "setValue").param($V, "value");
        $Property.method(PUBLIC, $V, "getValue");
        assertThat(new JDefinedClassBasedInterfaceCandidate($Property).isCompliedBy($Box)).isFalse();
    }

    /**
     * Proof of the fix of a known flaw: The compliance check failed with a {@link NullPointerException} on the return type of an unbounded type variable (here {@code T}
     * of {@code Box<T>}), since the code model fails on the interfaces of such a type variable. This exception aborted the whole XJC run.
     */
    @Test
    public void returnTypeOfUnboundedTypeVariable()
    throws Exception {
        final var $Box = this.model._class("test.Box");
        $Box.method(PUBLIC, $Box.generify("T"), "getValue");
        final var $TextGetter = this.anInterface("TextGetter");
        $TextGetter.method(PUBLIC, CharSequence.class, "getValue");
        assertThat(new JDefinedClassBasedInterfaceCandidate($TextGetter).isCompliedBy($Box)).isFalse();
        final var $ObjectGetter = this.anInterface("ObjectGetter");
        $ObjectGetter.method(PUBLIC, Object.class, "getValue");
        assertThat(new JDefinedClassBasedInterfaceCandidate($ObjectGetter).isCompliedBy($Box)).isTrue();
        final var $NumberBox = this.model._class("test.NumberBox");
        $NumberBox.method(PUBLIC, $NumberBox.generify("N", Number.class), "getValue");
        final var $NumberGetter = this.anInterface("NumberGetter");
        $NumberGetter.method(PUBLIC, Number.class, "getValue");
        assertThat(new JDefinedClassBasedInterfaceCandidate($NumberGetter).isCompliedBy($NumberBox)).isTrue();
    }

    @Test
    public void typeParameterOfCandidateBindsTypeVariableOfClass()
    throws Exception {
        final var $Box = this.model._class("test.Box");
        final var $T = $Box.generify("T");
        $Box.method(PUBLIC, void.class, "setValue").param($T, "value");
        final var $Setter = this.anInterface("Setter");
        final var $V = $Setter.generify("V");
        $Setter.method(PUBLIC, void.class, "setValue").param($V, "value");
        final var candidate = new JDefinedClassBasedInterfaceCandidate($Setter);
        assertThat(candidate.isCompliedBy($Box)).isTrue();
        candidate.addInterfaceInto($Box);
        assertThat($Box._implements()).toIterable().extracting(c -> c.fullName()).containsExactly("test.Setter<T>");
    }

}
