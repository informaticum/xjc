package de.informaticum.xjc.api;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JType;
import com.sun.tools.xjc.Options;
import com.sun.tools.xjc.outline.ClassOutline;
import com.sun.tools.xjc.outline.PackageOutline;
import de.informaticum.xjc.testing.XjcRunner;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * Tests all variants of {@link XjcOption#doOnActivation(Runnable)} for both an activated and a deactivated option.
 */
public class XjcOptionTest {

    private static ClassOutline clazz;

    private static PackageOutline pakkage;

    private static final JType TYPE = new JCodeModel().ref(String.class);

    @BeforeClass
    public static void loadOutline() {
        final var outline = XjcRunner.forSchema("/xsd/fields.xsd").run().outline();
        clazz = outline.getClasses().iterator().next();
        pakkage = outline.getAllPackageContexts().iterator().next();
    }

    private static CommandLineArgument option(final boolean activated)
    throws Exception {
        final var option = new CommandLineArgument("foo", "Foo.");
        if (activated) {
            option.parseArgument(new Options(), new String[] { "-foo" }, 0);
        }
        return option;
    }

    @Test
    public void testRunnableAndSupplier()
    throws Exception {
        final var calls = new ArrayList<String>();
        option(true).doOnActivation(() -> calls.add("run"));
        option(false).doOnActivation(() -> calls.add("skipped"));
        assertThat(calls).containsExactly("run");
        assertThat(option(true).doOnActivation(() -> "result")).contains("result");
        assertThat(option(true).doOnActivation(() -> null)).isEmpty();
        assertThat(option(false).doOnActivation(() -> "result")).isEmpty();
    }

    @Test
    public void testConsumers()
    throws Exception {
        for (final var activated : List.of(true, false)) {
            final var calls = new ArrayList<Object>();
            final var option = option(activated);
            option.doOnActivation((ClassOutline c) -> { calls.add(c); }, clazz);
            option.doOnActivation((PackageOutline p) -> { calls.add(p); }, pakkage);
            option.doOnActivation((JType t) -> { calls.add(t); }, TYPE);
            option.doOnActivation((ClassOutline c, String p) -> { calls.add(p); }, clazz, "c");
            option.doOnActivation((PackageOutline c, String p) -> { calls.add(p); }, pakkage, "p");
            option.doOnActivation((JType c, String p) -> { calls.add(p); }, TYPE, "t");
            assertThat(calls).isEqualTo(activated ? List.of(clazz, pakkage, TYPE, "c", "p", "t") : List.of());
        }
    }

    @Test
    public void testFunctions()
    throws Exception {
        for (final var activated : List.of(true, false)) {
            final var option = option(activated);
            final List<Optional<?>> results = List.of(option.doOnActivation((ClassOutline c) -> c, clazz),
                                                      option.doOnActivation((PackageOutline p) -> p, pakkage),
                                                      option.doOnActivation((JType t) -> t, TYPE),
                                                      option.doOnActivation((ClassOutline c, String p) -> p, clazz, "c"),
                                                      option.doOnActivation((PackageOutline c, String p) -> p, pakkage, "p"),
                                                      option.doOnActivation((JType c, String p) -> p, TYPE, "t"),
                                                      option.doOnActivation((JType c) -> null, TYPE));
            if (activated) {
                assertThat(results).containsExactly(Optional.of(clazz), Optional.of(pakkage), Optional.of(TYPE), Optional.of("c"), Optional.of("p"), Optional.of("t"),
                                                    Optional.empty());
            } else {
                assertThat(results).allMatch(Optional::isEmpty);
            }
        }
    }

}
