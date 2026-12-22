package de.informaticum.xjc.api;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.BeforeClass;
import org.junit.Test;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JType;
import com.sun.tools.xjc.Options;
import com.sun.tools.xjc.outline.ClassOutline;
import com.sun.tools.xjc.outline.PackageOutline;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Tests all variants of {@link XjcOption#doOnActivation(Runnable)} and {@link XjcOption#getOnActivation(java.util.function.Supplier)} for both an activated and a deactivated
 * option. The lambda expressions deliberately declare no parameter types, since none of the variants must be ambiguous.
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
        assertThat(option(true).getOnActivation(() -> "result")).contains("result");
        assertThat(option(true).getOnActivation(() -> null)).isEmpty();
        assertThat(option(false).getOnActivation(() -> "result")).isEmpty();
    }

    @Test
    public void testConsumers()
    throws Exception {
        for (final var activated : List.of(true, false)) {
            final var calls = new ArrayList<Object>();
            final var option = option(activated);
            option.doOnActivation(c -> calls.add(c), clazz);
            option.doOnActivation(p -> calls.add(p), pakkage);
            option.doOnActivation(t -> calls.add(t), TYPE);
            option.doOnActivation((c, p) -> calls.add(p), clazz, "c");
            option.doOnActivation((c, p) -> calls.add(p), pakkage, "p");
            option.doOnActivation((c, p) -> calls.add(p), TYPE, "t");
            assertThat(calls).isEqualTo(activated ? List.of(clazz, pakkage, TYPE, "c", "p", "t") : List.of());
        }
    }

    @Test
    public void testFunctions()
    throws Exception {
        for (final var activated : List.of(true, false)) {
            final var option = option(activated);
            final var results = List.of(option.getOnActivation(c -> c, clazz),
                                        option.getOnActivation(p -> p, pakkage),
                                        option.getOnActivation(t -> t, TYPE),
                                        option.getOnActivation((c, p) -> p, clazz, "c"),
                                        option.getOnActivation((c, p) -> p, pakkage, "p"),
                                        option.getOnActivation((c, p) -> p, TYPE, "t"),
                                        option.getOnActivation(c -> null, TYPE));
            if (activated) {
                assertThat(results).containsExactly(Optional.of(clazz), Optional.of(pakkage), Optional.of(TYPE), Optional.of("c"), Optional.of("p"), Optional.of("t"),
                                                    Optional.empty());
            } else {
                assertThat(results).allMatch(Optional::isEmpty);
            }
        }
    }

}
