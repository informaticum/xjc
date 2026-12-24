package de.informaticum.xjc.plugins;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Map;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import com.sun.codemodel.ClassType;
import com.sun.codemodel.JClass;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JEnumConstant;
import com.sun.codemodel.JMethod;
import com.sun.codemodel.JMod;
import com.sun.codemodel.JType;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;
import de.informaticum.xjc.util.CodeModelAnalysis;
import de.informaticum.xjc.util.ReflectionUtil;

/**
 * End-to-end test of the {@link IncludeSourcesPlugin}: XJC runs with the plug-in against a test schema, and the hand-written Java sources in
 * {@code src/test/include-sources/} (not compiled, available as source files only) must become hidden, fully-stubbed code-model classes.
 */
public class IncludeSourcesPluginTest {

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private static final String SOURCES_FOLDER = "src/test/include-sources";

    private static XjcResult runWithSources(final String folder) {
        return XjcRunner.forSchema("/xsd/smoke.xsd").args("-informaticum-xjc-sources", "-sources-folder", folder).run();
    }

    private static JDefinedClass definedClass(final XjcResult result, final String fullName) {
        final var $Class = result.codeModel()._getClass(fullName);
        assertThat($Class).as("code-model class %s", fullName).isNotNull();
        return $Class;
    }

    private static JMethod method(final JDefinedClass $Class, final String name) {
        return $Class.methods().stream().filter(m -> m.name().equals(name)).findFirst().orElseThrow();
    }

    @Test
    public void testSourceTypesBecomeHiddenCodeModelClasses() {
        final var result = runWithSources(SOURCES_FOLDER);
        assertThat(result.errors()).isEmpty();
        assertThat(result.isSuccessful()).isTrue();
        final var $Identifiable = definedClass(result, "catalogue.sources.Identifiable");
        final var $AbstractEntity = definedClass(result, "catalogue.sources.AbstractEntity");
        final var $EntityException = definedClass(result, "catalogue.sources.EntityException");
        // hidden: no Java file is generated for them ...
        assertThat($Identifiable.isHidden()).isTrue();
        assertThat($AbstractEntity.isHidden()).isTrue();
        assertThat($EntityException.isHidden()).isTrue();
        assertThat(result.sources().keySet()).noneMatch(path -> path.startsWith("catalogue/sources/"));
        // ... and unmarked: the temporary skeleton marker has been removed
        assertThat($Identifiable.annotations()).isEmpty();
        assertThat($AbstractEntity.annotations()).isEmpty();
        // type kinds, modifiers, and super types
        assertThat($Identifiable.getClassType()).isEqualTo(ClassType.INTERFACE);
        assertThat($AbstractEntity.getClassType()).isEqualTo(ClassType.CLASS);
        assertThat($AbstractEntity.mods().getValue() & JMod.ABSTRACT).isNotZero();
        assertThat($EntityException._extends().fullName()).isEqualTo("java.lang.Exception");
        assertThat($AbstractEntity._implements()).toIterable().containsExactly($Identifiable);
        assertThat($Identifiable.isAssignableFrom($AbstractEntity)).isTrue();
        // type parameters
        assertThat($AbstractEntity.typeParams()).extracting(JClass::name).containsExactly("K");
        assertThat($AbstractEntity.typeParams()[0]._extends().fullName()).isEqualTo("java.lang.Comparable<K>");
        // constructors and method signatures, but no fields
        assertThat(CodeModelAnalysis.getConstructor($AbstractEntity, $AbstractEntity.owner().ref(String.class))).isPresent();
        assertThat(method($Identifiable, "getId").type().fullName()).isEqualTo("java.lang.String");
        assertThat(method($AbstractEntity, "key").type()).isSameAs($AbstractEntity.typeParams()[0]);
        assertThat(method($AbstractEntity, "validate").type().fullName()).isEqualTo("void");
        assertThat(Arrays.stream(method($AbstractEntity, "validate").listParams())).isEmpty();
        assertThat(CodeModelAnalysis.allThrows(method($AbstractEntity, "validate")).stream().map(JType::fullName).collect(toList())).containsExactly("catalogue.sources.EntityException");
        // fields (without initial values), enum constants, and annotation elements
        assertThat($AbstractEntity.fields()).containsOnlyKeys("MAX", "id", "count", "counts");
        assertThat($AbstractEntity.fields().get("MAX").type().fullName()).isEqualTo("int");
        assertThat($AbstractEntity.fields().get("MAX").mods().getValue()).isEqualTo(JMod.PUBLIC | JMod.STATIC | JMod.FINAL);
        assertThat($AbstractEntity.fields().get("id").type().fullName()).isEqualTo("java.lang.String");
        assertThat($AbstractEntity.fields().get("id").mods().getValue()).isEqualTo(JMod.PRIVATE | JMod.FINAL);
        assertThat($AbstractEntity.fields().get("counts").type().fullName()).isEqualTo("int[]");
        assertThat($Identifiable.fields()).containsOnlyKeys("PREFIX");
        final var $Status = definedClass(result, "catalogue.sources.Status");
        assertThat($Status.getClassType()).isEqualTo(ClassType.ENUM);
        assertThat(ReflectionUtil.<Map<String, JEnumConstant>>readInternalField(JDefinedClass.class, "enumConstantsByName", $Status)).containsOnlyKeys("ACTIVE", "INACTIVE");
        // the method of the constant's class body is not added to the enum
        assertThat($Status.methods()).extracting(JMethod::name).containsExactly("isFinal");
        final var $Audited = definedClass(result, "catalogue.sources.Audited");
        assertThat($Audited.getClassType()).isEqualTo(ClassType.ANNOTATION_TYPE_DECL);
        assertThat(method($Audited, "value").type().fullName()).isEqualTo("java.lang.String");
        assertThat(method($Audited, "level").type().fullName()).isEqualTo("int");
    }

    /**
     * Regression test of a fixed flaw: A resolved lower-bounded wildcard ({@code ? super K}) was mapped onto an upper-bounded wildcard ({@code ? extends K}) and vice versa,
     * because {@code AST2CodeModelUtil} swapped {@code ResolvedWildcard.isLowerBounded()} ({@code super}) and {@code isUpperBounded()} ({@code extends}).
     */
    @Test
    public void testWildcardBounds() {
        final var result = runWithSources(SOURCES_FOLDER);
        final var $AbstractEntity = definedClass(result, "catalogue.sources.AbstractEntity");
        // source: public abstract List<? super K> keys();
        assertThat(method($AbstractEntity, "keys").type().fullName()).isEqualTo("java.util.List<? super K>");
        // source: public abstract List<? extends K> otherKeys();
        assertThat(method($AbstractEntity, "otherKeys").type().fullName()).isEqualTo("java.util.List<? extends K>");
        // source: public abstract List<? super Unavailable> unavailables(); (Unavailable cannot be resolved)
        assertThat(method($AbstractEntity, "unavailables").type().fullName()).startsWith("java.util.List<? super ").endsWith("Unavailable>");
    }

    @Test
    public void testGeneratedCodeIsUnchanged() {
        final var withSources = runWithSources(SOURCES_FOLDER);
        final var without = XjcRunner.forSchema("/xsd/smoke.xsd").run();
        assertThat(withSources.sources()).isEqualTo(without.sources());
    }

    @Test
    public void testWithoutSourcesFolderNothingIsIncluded() {
        final var result = XjcRunner.forSchema("/xsd/smoke.xsd").args("-informaticum-xjc-sources").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.codeModel()._getClass("catalogue.sources.Identifiable")).isNull();
    }

    /**
     * Regression test of a fixed flaw: The visitors descended into the bodies of methods and constructors. Thus, the methods of an anonymous class within a method body were
     * added to the enclosing class, and a local class was created as nested class of the enclosing class. Now, bodies do not contribute to the stubs.
     */
    @Test
    public void testBodiesDoNotContributeToTheStubs()
    throws IOException {
        final var root = this.folder.getRoot().toPath();
        final var pkg = Files.createDirectories(root.resolve("catalogue/sources"));
        Files.writeString(pkg.resolve("Holder.java"), "package catalogue.sources; public class Holder {\n"
                                                    + "    public Runnable make() { return new Runnable() { public void run() {} public void leaked(String s) {} }; }\n"
                                                    + "    public void local() { class Local { void inner() {} } }\n"
                                                    + "    private final Object field = new Object() { class Hidden {} };\n"
                                                    + "    static { class Static {} }\n"
                                                    + "}");
        final var result = runWithSources(root.toString());
        assertThat(result.isSuccessful()).isTrue();
        final var $Holder = definedClass(result, "catalogue.sources.Holder");
        assertThat($Holder.methods()).extracting(JMethod::name).containsExactly("make", "local");
        assertThat($Holder.classes()).toIterable().isEmpty();
        assertThat($Holder.fields()).containsOnlyKeys("field");
    }

    @Test
    public void testUnparsableSourceIsReportedAsWarning()
    throws IOException {
        final var root = this.folder.getRoot().toPath();
        final var pkg = Files.createDirectories(root.resolve("catalogue/sources"));
        Files.writeString(pkg.resolve("Valid.java"), "package catalogue.sources; public interface Valid {}");
        final var broken = Files.writeString(pkg.resolve("Broken.java"), "package catalogue.sources; this is no Java");
        final var result = runWithSources(root.toString());
        // the run goes on, the valid source is included ...
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.codeModel()._getClass("catalogue.sources.Valid")).isNotNull();
        // ... and the unparsable source is reported exactly once as warning
        assertThat(result.warnings()).hasSize(1);
        assertThat(result.warnings().get(0).getSystemId()).isEqualTo(broken.toUri().toString());
        assertThat(result.warnings().get(0).getMessage()).contains("Broken.java", "cannot be parsed");
    }

    @Test
    public void testSourcesPathBeingAFileAbortsTheRun() {
        final var result = runWithSources(SOURCES_FOLDER + "/catalogue/sources/Identifiable.java");
        assertThat(result.isSuccessful()).isFalse();
        assertThat(result.errors()).hasSize(1);
    }

    @Test
    public void testMissingSourcesFolderAbortsTheRun() {
        final var result = runWithSources("src/test/no-such-folder");
        assertThat(result.isSuccessful()).isFalse();
        assertThat(result.errors()).hasSize(1);
    }

}
