package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.util.IterationUtil.iterableOf;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import com.sun.codemodel.JClass;
import de.informaticum.xjc.testing.IsolatedClasses;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;
import de.informaticum.xjc.testing.interfaces.GenericMethod;
import de.informaticum.xjc.testing.interfaces.HasName;
import de.informaticum.xjc.testing.interfaces.HasNameAndAge;
import de.informaticum.xjc.testing.interfaces.HasNameAndDefaultGreeting;
import de.informaticum.xjc.testing.interfaces.HasNameAndStaticFactory;
import de.informaticum.xjc.testing.interfaces.HasNickname;
import de.informaticum.xjc.testing.interfaces.HasNicknames;
import de.informaticum.xjc.testing.interfaces.HasNicknamesOfSuperType;
import de.informaticum.xjc.testing.interfaces.HasText;
import de.informaticum.xjc.testing.interfaces.InconsistentGetters;
import de.informaticum.xjc.testing.interfaces.NameSetter;
import de.informaticum.xjc.testing.interfaces.NamedSetter;
import de.informaticum.xjc.testing.interfaces.UnboundMarker;
import de.informaticum.xjc.testing.interfaces.ValueGetter;

/**
 * Functional tests of the {@link AutoInterfacesPlugin} with interface candidates given by {@code -autointerfaces-candidates} (resolved as runtime classes, see
 * {@link de.informaticum.xjc.impl.ClassBasedInterfaceCandidate}).
 * <p>
 * The tests named {@code draft_*} prove the fixes of the flaws of the draft.
 */
public class AutoInterfacesPluginTest {

    private static final String SMOKE = "/xsd/smoke.xsd";
    private static final String PERSON = "smoke.Person";

    private static XjcResult runSmoke(final String candidates) {
        return XjcRunner.forSchema(SMOKE).args("-p", "smoke", "-informaticum-xjc-autointerfaces", "-autointerfaces-candidates", candidates).run();
    }

    static List<String> interfacesOf(final XjcResult result, final String fqcn) {
        final var $Class = result.outline().getClasses().stream().map(c -> c.getImplClass()).filter(c -> c.fullName().equals(fqcn)).findFirst().orElseThrow();
        final var names = new ArrayList<String>();
        for (final JClass $Interface : iterableOf($Class._implements())) {
            names.add($Interface.fullName());
        }
        return names;
    }

    private static void assertCompiles(final XjcResult result) {
        try (final var compiled = result.compile()) {
            assertThat(compiled).isNotNull();
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Test
    public void addsCompliantInterface() {
        final var result = runSmoke(HasName.class.getName());
        assertThat(result.isSuccessful()).isTrue();
        assertThat(interfacesOf(result, PERSON)).containsExactly(HasName.class.getName());
        assertThat(result.source("smoke/Person.java")).contains("implements HasName");
        assertCompiles(result);
    }

    @Test
    public void addsInterfaceCompliedByIncludingItsSuperInterface() {
        final var result = runSmoke(HasNameAndAge.class.getName());
        assertThat(interfacesOf(result, PERSON)).containsExactly(HasNameAndAge.class.getName());
        assertCompiles(result);
    }

    @Test
    public void addsInterfaceWithCovariantReturnType() {
        final var result = runSmoke("de.informaticum.xjc.testing.interfaces.HasNameAsCharSequence");
        assertThat(interfacesOf(result, PERSON)).containsExactly("de.informaticum.xjc.testing.interfaces.HasNameAsCharSequence");
        assertCompiles(result);
    }

    @Test
    public void skipsInterfaceWithIncompatibleReturnType() {
        final var result = runSmoke("de.informaticum.xjc.testing.interfaces.HasNameAsInteger");
        assertThat(result.isSuccessful()).isTrue();
        assertThat(interfacesOf(result, PERSON)).isEmpty();
    }

    @Test
    public void skipsInterfaceWithMissingMethodInSuperInterface() {
        final var result = runSmoke("de.informaticum.xjc.testing.interfaces.HasNameAndBirthday, de.informaticum.xjc.testing.interfaces.HasBirthdayAndName");
        assertThat(result.isSuccessful()).isTrue();
        assertThat(interfacesOf(result, PERSON)).isEmpty();
    }

    @Test
    public void handlesSeveralCommaSeparatedCandidates() {
        final var result = runSmoke(" " + HasName.class.getName() + " , de.informaticum.xjc.testing.interfaces.HasNameAsInteger," + HasNameAndAge.class.getName());
        assertThat(interfacesOf(result, PERSON)).containsExactlyInAnyOrder(HasName.class.getName(), HasNameAndAge.class.getName());
        assertCompiles(result);
    }

    /**
     * Proof of the fix of a known flaw: An unknown interface candidate (e.g., a misspelt name) was skipped silently.
     */
    @Test
    public void warnsAboutUnknownCandidate() {
        final var result = runSmoke("no.such.Interface");
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.errors()).isEmpty();
        assertThat(result.warnings()).extracting(Throwable::getMessage)
                                     .containsExactly("The interface candidate 'no.such.Interface' is neither a loadable class nor a class of the code model; "
                                                      + "it is not added to any class (check its name and whether it is on the classpath of XJC).");
        assertThat(interfacesOf(result, PERSON)).isEmpty();
    }

    /**
     * Proof of the fix of a known flaw: An interface candidate was loaded by the class loader of the plug-ins only, whereas the super classes of the generated classes are
     * loaded by the context class loader first. Thus, an interface known by the context class loader only (e.g., a dependency of the project as set by a Maven plug-in) was
     * not considered.
     */
    @Test
    public void addsCandidateKnownByContextClassLoaderOnly()
    throws Exception {
        try (final var isolated = IsolatedClasses.compile(Map.of("isolated/HasName.java", "package isolated;\n"
                                                                                          + "public interface HasName {\n"
                                                                                          + "    String getName();\n"
                                                                                          + "}\n"))) {
            final var result = isolated.asContextClassLoader(() -> runSmoke("isolated.HasName"));
            assertThat(result.isSuccessful()).isTrue();
            assertThat(interfacesOf(result, PERSON)).containsExactly("isolated.HasName");
        }
    }

    @Test
    public void doesNotWarnAboutKnownCandidates() {
        final var result = runSmoke(HasName.class.getName() + "," + HasNameAndAge.class.getName());
        assertThat(result.warnings()).isEmpty();
    }

    @Test
    public void reportsCandidateThatIsNoInterface() {
        final var result = runSmoke(String.class.getName());
        assertThat(result.isSuccessful()).isFalse();
        assertThat(result.errors()).extracting(Throwable::getMessage).containsExactly("The given class [java.lang.String] must represent an interface!");
    }

    @Test
    public void reportsBlankCandidate() {
        final var result = runSmoke(" ");
        assertThat(result.isSuccessful()).isFalse();
        assertThat(result.errors()).extracting(Throwable::getMessage).containsExactly("The given FQCN [] must be not blank!");
    }

    @Test
    public void addsInterfaceToNestedClass() {
        final var result = XjcRunner.forSchema("/xsd/nested.xsd").args("-informaticum-xjc-autointerfaces", "-autointerfaces-candidates", HasText.class.getName()).run();
        assertThat(interfacesOf(result, "catalogue.nested.Outer.Inner")).containsExactly(HasText.class.getName());
        assertThat(interfacesOf(result, "catalogue.nested.Outer")).isEmpty();
        assertCompiles(result);
    }

    @Test
    public void draft_doesNotAddInterfaceToSubClassIfAlreadyInheritedFromSuperClass() {
        final var result = XjcRunner.forSchema("/xsd/inheritance.xsd").args("-informaticum-xjc-autointerfaces", "-autointerfaces-candidates", HasName.class.getName()).run();
        assertThat(interfacesOf(result, "catalogue.inheritance.Middle")).containsExactly(HasName.class.getName());
        assertThat(interfacesOf(result, "catalogue.inheritance.Leaf")).isEmpty();
        assertCompiles(result);
    }

    @Test
    public void draft_doesNotAddInterfaceIfSubInterfaceIsAlreadyAdded() {
        final var result = runSmoke(HasNameAndAge.class.getName() + "," + HasName.class.getName());
        assertThat(interfacesOf(result, PERSON)).containsExactly(HasNameAndAge.class.getName());
        assertCompiles(result);
    }

    @Test
    public void draft_withoutCandidatesNothingIsAddedButAWarningIsReported() {
        final var result = XjcRunner.forSchema(SMOKE).args("-p", "smoke", "-informaticum-xjc-autointerfaces").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.warnings()).extracting(Throwable::getMessage)
                                     .containsExactly("The plug-in '-informaticum-xjc-autointerfaces' has been activated, but none of its options "
                                                      + "[-autointerfaces-candidates]; thus, it neither generates nor modifies any code.");
        assertThat(interfacesOf(result, PERSON)).isEmpty();
    }

    @Test
    public void draft_staticMethodIsNotMandatory() {
        final var result = runSmoke(HasNameAndStaticFactory.class.getName());
        assertThat(interfacesOf(result, PERSON)).containsExactly(HasNameAndStaticFactory.class.getName());
        assertCompiles(result);
    }

    @Test
    public void draft_defaultMethodIsNotMandatory() {
        final var result = runSmoke(HasNameAndDefaultGreeting.class.getName());
        assertThat(interfacesOf(result, PERSON)).containsExactly(HasNameAndDefaultGreeting.class.getName());
        assertCompiles(result);
    }

    @Test
    public void draft_typeParameterIsBoundByParameterType() {
        final var result = runSmoke(NameSetter.class.getName());
        assertThat(interfacesOf(result, PERSON)).containsExactly(NameSetter.class.getName() + "<java.lang.String>");
        assertThat(result.source("smoke/Person.java")).contains("implements NameSetter<String>");
        assertCompiles(result);
    }

    @Test
    public void draft_typeParameterIsBoundByReturnType() {
        final var result = runSmoke(ValueGetter.class.getName());
        assertThat(interfacesOf(result, PERSON)).containsExactly(ValueGetter.class.getName() + "<java.lang.String>");
        assertCompiles(result);
    }

    @Test
    public void draft_parameterisedReturnTypeComplies() {
        final var result = runSmoke(HasNickname.class.getName() + "," + HasNicknames.class.getName());
        assertThat(interfacesOf(result, PERSON)).containsExactlyInAnyOrder(HasNickname.class.getName(), HasNicknames.class.getName());
        assertCompiles(result);
    }

    @Test
    public void draft_undecidableTypeArgumentsAreNotComplied() {
        final var result = runSmoke(UnboundMarker.class.getName() + "," + InconsistentGetters.class.getName());
        assertThat(result.isSuccessful()).isTrue();
        assertThat(interfacesOf(result, PERSON)).isEmpty();
    }

    @Test
    public void draft_unsupportedSignaturesAreNotComplied() {
        // methods with own type parameters, parameterised super interfaces, and lower bounded wildcards are not supported (yet)
        final var result = runSmoke(GenericMethod.class.getName() + "," + NamedSetter.class.getName() + "," + HasNicknamesOfSuperType.class.getName());
        assertThat(result.isSuccessful()).isTrue();
        assertThat(interfacesOf(result, PERSON)).isEmpty();
    }

}
