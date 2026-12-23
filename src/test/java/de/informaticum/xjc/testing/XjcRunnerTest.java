package de.informaticum.xjc.testing;

import static de.informaticum.xjc.util.OutlineAnalysis.fullNameOf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import com.sun.tools.xjc.Plugin;

/**
 * Smoke tests for the {@link XjcRunner} test infrastructure itself.
 */
public class XjcRunnerTest {

    private static final String SMOKE = "/xsd/smoke.xsd";

    @Test
    public void testPlainXjcRunGeneratesAndCompiles()
    throws Exception {
        final var result = XjcRunner.forSchema(SMOKE).args("-p", "smoke").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.errors()).isEmpty();
        assertThat(result.sources()).containsKeys("smoke/Person.java", "smoke/ObjectFactory.java", "smoke/package-info.java");
        assertThat(result.source("smoke/Person.java")).contains("public class Person").contains("protected String name;").contains("protected int age;");
        assertThat(result.outline()).isNotNull();
        assertThat(result.outline().getClasses()).extracting(c -> fullNameOf(c)).containsExactly("smoke.Person");
        try (final var compiled = result.compile()) {
            final var person = compiled.loadClass("smoke.Person").getConstructor().newInstance();
            assertThat(person.getClass().getMethod("getNickname").invoke(person)).isInstanceOf(List.class);
        }
    }

    @Test
    public void testFlawedJavadocIsRejected() {
        final var result = XjcRunner.forSchema(SMOKE).args("-p", "smoke").run();
        final var brokenLink = Map.of("smoke/BrokenLink.java", "package smoke; /** {@link Person#getName()()} */ class BrokenLink {}");
        assertThatExceptionOfType(AssertionError.class).isThrownBy(() -> result.compile(brokenLink)).withMessageContaining("BrokenLink.java:1:");
        final var brokenHtml = Map.of("smoke/BrokenHtml.java", "package smoke; /** <b>unclosed */ class BrokenHtml {}");
        assertThatExceptionOfType(AssertionError.class).isThrownBy(() -> result.compile(brokenHtml)).withMessageContaining("BrokenHtml.java:1:");
        final var emptyTag = Map.of("smoke/EmptyTag.java", "package smoke; /** Only a warning: <p></p> */ class EmptyTag {}");
        assertThatExceptionOfType(AssertionError.class).isThrownBy(() -> result.compile(emptyTag)).withMessageContaining("EmptyTag.java:1:");
    }

    @Test
    public void testGeneratedSourceIsStable() {
        final var first = XjcRunner.forSchema(SMOKE).args("-p", "smoke").run();
        final var second = XjcRunner.forSchema(SMOKE).args("-p", "smoke").run();
        assertThat(second.sources()).isEqualTo(first.sources());
        assertThat(first.source("smoke/Person.java")).doesNotContain("This file was generated");
    }

    @Test
    public void testAllInformaticumPluginsAreDiscoverable() {
        final var result = XjcRunner.forSchema(SMOKE).args("-p", "smoke").run();
        assertThat(result.options().getAllPlugins()).extracting(Plugin::getOptionName)
                                                     .contains("informaticum-xjc-boilerplate",
                                                               "informaticum-xjc-construction",
                                                               "informaticum-xjc-properties",
                                                               "informaticum-xjc-reuse",
                                                               "informaticum-xjc-trace");
    }

    @Test
    public void testPluginIsActivatedAndRun()
    throws Exception {
        final var result = XjcRunner.forSchema(SMOKE).args("-p", "smoke", "-informaticum-xjc-boilerplate", "-boilerplate-equals").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.options().activePlugins).extracting(Plugin::getOptionName).containsExactly("informaticum-xjc-boilerplate");
        assertThat(result.source("smoke/Person.java")).contains("public boolean equals(").contains("public int hashCode()");
        try (final var compiled = result.compile()) {
            final var personClass = compiled.loadClass("smoke.Person");
            final var a = personClass.getConstructor().newInstance();
            final var b = personClass.getConstructor().newInstance();
            assertThat(a).isEqualTo(b).hasSameHashCodeAs(b);
        }
    }

    @Test
    public void testOptionStateIsResetBetweenRunsByDefault() {
        final var first = XjcRunner.forSchema(SMOKE).args("-p", "smoke", "-informaticum-xjc-boilerplate", "-boilerplate-toString").run();
        assertThat(first.source("smoke/Person.java")).contains("public String toString()");
        final var second = XjcRunner.forSchema(SMOKE).args("-p", "smoke", "-informaticum-xjc-boilerplate").run();
        assertThat(second.source("smoke/Person.java")).doesNotContain("public String toString()");
    }

    @Test
    public void testInvalidArgumentsAreRejected() {
        assertThatThrownBy(() -> XjcRunner.forSchema(SMOKE).args("-no-such-xjc-option").run()).isInstanceOf(IllegalArgumentException.class)
                                                                                         .hasMessageContaining("-no-such-xjc-option");
    }

    @Test
    public void testMissingSchemaIsRejected() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> XjcRunner.forSchema("/xsd/no-such-schema.xsd").run());
    }

    @Test
    public void testUnknownGeneratedFileIsRejected() {
        final var result = XjcRunner.forSchema(SMOKE).args("-p", "smoke").run();
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> result.source("smoke/NoSuchClass.java"))
                                                                 .withMessageContaining("smoke/Person.java");
    }

    @Test
    public void testMemberIsExtractedUpToItsClosingBrace() {
        final var result = XjcRunner.forSchema(SMOKE).args("-p", "smoke").run();
        final var getter = result.member("smoke/Person.java", "public List<String> getNickname()");
        assertThat(getter).startsWith("public List<String> getNickname()").contains("nickname = new ArrayList<String>();").endsWith("}");
        assertThat(result.source("smoke/Person.java")).contains(getter);
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> result.member("smoke/Person.java", "public void noSuchMethod("))
                                                                 .withMessageContaining("public void noSuchMethod(");
    }

    @Test
    public void testLateArgumentsArePluggedInAfterAllOtherArguments() {
        final var result = XjcRunner.forSchema(SMOKE).args("-p", "smoke", "-informaticum-xjc-boilerplate").lateArgs("-mark-generated").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.options().activePlugins).extracting(Plugin::getOptionName).containsExactly("informaticum-xjc-boilerplate", "mark-generated");
        assertThatThrownBy(() -> XjcRunner.forSchema(SMOKE).lateArgs("-no-such-xjc-option").run()).isInstanceOf(IllegalArgumentException.class);
    }

}
