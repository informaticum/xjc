package de.informaticum.xjc.api;

import static java.util.concurrent.Executors.newFixedThreadPool;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of the fix of a known flaw: The activation state of the XJC options was held in static fields and was never reset. Thus, a subsequent XJC run within the same JVM (e.g.,
 * several {@code wsdlOption} elements of the CXF Maven plug-in, or several executions of the JAXB Maven plug-in) inherited all options of the previous runs. Now, each XJC run only
 * knows its own options, even if several runs are interleaved or run concurrently (e.g., {@code mvn -T}).
 */
public class OptionsOfSeveralRunsTest {

    private static final String PERSON = "smoke/Person.java";

    private static XjcRunner runner(final String... arguments) {
        return XjcRunner.forSchema("/xsd/smoke.xsd").args("-p", "smoke").args(arguments);
    }

    @Test
    public void testOptionOfPreviousRun() {
        final var first = runner("-informaticum-xjc-properties", "-properties-remove-setters").run();
        assertThat(first.source(PERSON)).doesNotContain("void set");
        final var second = runner("-informaticum-xjc-properties", "-properties-collection-setters").run();
        assertThat(second.source(PERSON)).contains("void setNickname(");
    }

    @Test
    public void testGeneralOptionOfPreviousRun() {
        final var arguments = new String[] { "-informaticum-xjc-construction", "-construction-values-constructor" };
        runner(arguments).args("-general-defensive-copies").run();
        assertThat(runner(arguments).run().source(PERSON)).doesNotContain("new ArrayList<>(nickname)");
    }

    @Test
    public void testAdoptedOptionOfPreviousRun() {
        final var arguments = new String[] { "-informaticum-xjc-boilerplate", "-boilerplate-toString" };
        runner("-mark-generated", "-noDate").args(arguments).run();
        assertThat(runner(arguments).run().source(PERSON)).doesNotContain("@Generated");
    }

    @Test
    public void testOptionOfInterleavedRun() {
        final var first = runner("-informaticum-xjc-properties", "-properties-remove-setters").parse();
        final var second = runner("-informaticum-xjc-properties", "-properties-collection-setters").parse();
        assertThat(XjcRunner.generate(first).source(PERSON)).doesNotContain("void set");
        assertThat(XjcRunner.generate(second).source(PERSON)).contains("void setNickname(");
    }

    @Test
    public void testOptionsOfConcurrentRuns()
    throws Exception {
        final var threads = newFixedThreadPool(4);
        try {
            final var runs = new ArrayList<Callable<Boolean>>();
            for (var i = 0; i < 20; i++) {
                runs.add(() -> !runner("-informaticum-xjc-properties", "-properties-remove-setters").run().source(PERSON).contains("void set"));
                runs.add(() -> runner("-informaticum-xjc-properties", "-properties-collection-setters").run().source(PERSON).contains("void setNickname("));
            }
            for (final var asRequested : threads.invokeAll(runs)) {
                assertThat(asRequested.get()).isTrue();
            }
        } finally {
            threads.shutdown();
        }
    }

    /** Both assignment plug-ins evaluate the general options, although XJC hands over each argument to one plug-in only. */
    @Test
    public void testGeneralOptionAffectsBothPlugins() {
        for (final var general : List.of(0, 2, 4)) {
            final var arguments = new ArrayList<>(List.of("-informaticum-xjc-construction", "-construction-values-constructor", "-informaticum-xjc-properties", "-properties-adopt-getters"));
            arguments.add(general, "-general-defensive-copies");
            assertThat(runner(arguments.toArray(String[]::new)).run().source(PERSON)).contains("new ArrayList<>(nickname)").contains("new ArrayList<>(this.nickname)");
        }
    }

}
