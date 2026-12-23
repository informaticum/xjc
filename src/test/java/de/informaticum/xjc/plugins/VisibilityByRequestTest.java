package de.informaticum.xjc.plugins;

import static java.lang.reflect.Modifier.isProtected;
import static java.lang.reflect.Modifier.isPublic;
import static java.util.stream.Stream.concat;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.stream.Stream;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.CompiledClasses;

/**
 * Proof of the intended behaviour: The all-values constructor and the embedded builder are {@code public} only if the user asks for them. If another option merely activates them,
 * they are {@code protected}, but there always remains a public way to a complete instance (all-values constructor, builder, or a factory method for each alternative).
 */
public class VisibilityByRequestTest {

    private static final String LEAF = "catalogue.inheritance.Leaf";

    private static final String BASE = "catalogue.inheritance.AbstractBase";

    private static CompiledClasses compile(final String schema, final String... options) {
        final var result = XjcRunner.forSchema(schema).args(concat(Stream.of("-informaticum-xjc-construction"), Stream.of(options)).toArray(String[]::new)).run();
        assertThat(result.isSuccessful()).isTrue();
        return result.compile();
    }

    private static void assertConstructor(final Class<?> type, final int parameters, final boolean isPublic) {
        assertThat(type.getDeclaredConstructors()).filteredOn(c -> c.getParameterCount() == parameters).hasSize(1)
                                                  .allMatch(c -> isPublic ? isPublic(c.getModifiers()) : isProtected(c.getModifiers()));
    }

    private static void assertBuilder(final Class<?> type, final boolean isPublic)
    throws Exception {
        assertThat(type.getDeclaredClasses()).hasSize(1).allMatch(b -> isPublic ? isPublic(b.getModifiers()) : isProtected(b.getModifiers()));
        assertThat(type.getDeclaredMethods()).filteredOn(m -> !m.isBridge() && (m.getName().equals("builder") || m.getName().equals("toBuilder"))).isNotEmpty()
                                             .allMatch(m -> isPublic ? isPublic(m.getModifiers()) : isProtected(m.getModifiers()));
    }

    @Test
    public void testConstructorOnlyActivatedByTheBuilderIsProtected()
    throws Exception {
        try (final var classes = compile("/xsd/inheritance.xsd", "-construction-builder")) {
            assertConstructor(classes.loadClass(LEAF), 4, false);
            assertConstructor(classes.loadClass(LEAF), 0, true);
            assertBuilder(classes.loadClass(LEAF), true);
        }
    }

    @Test
    public void testRequestedConstructorIsPublicRegardlessOfTheOrderOfTheOptions()
    throws Exception {
        for (final var options : new String[][] { { "-construction-builder", "-construction-values-constructor" }, { "-construction-values-constructor", "-construction-builder" } }) {
            try (final var classes = compile("/xsd/inheritance.xsd", options)) {
                assertConstructor(classes.loadClass(LEAF), 4, true);
                assertBuilder(classes.loadClass(LEAF), true);
            }
        }
    }

    @Test
    public void testBuilderOnlyActivatedByTheInstanceWithersIsProtectedButTheConstructorRemainsPublic()
    throws Exception {
        try (final var classes = compile("/xsd/inheritance.xsd", "-construction-instance-withers")) {
            assertConstructor(classes.loadClass(LEAF), 4, true);
            assertBuilder(classes.loadClass(LEAF), false);
            assertBuilder(classes.loadClass(BASE), false);
        }
    }

    @Test
    public void testOptionsExtendingTheBuilderKeepItPublic()
    throws Exception {
        for (final var option : new String[] { "-construction-additional-builder-withers", "-construction-binary-builder-withers" }) {
            try (final var classes = compile("/xsd/inheritance.xsd", "-construction-instance-withers", option)) {
                assertConstructor(classes.loadClass(LEAF), 4, false);
                assertBuilder(classes.loadClass(LEAF), true);
            }
        }
    }

    @Test
    public void testFurtherInstanceWithersAloneDoNotPublishTheBuilder()
    throws Exception {
        for (final var option : new String[] { "-construction-additional-instance-withers", "-construction-binary-instance-withers" }) {
            try (final var classes = compile("/xsd/inheritance.xsd", option)) {
                assertConstructor(classes.loadClass(LEAF), 4, true);
                assertBuilder(classes.loadClass(LEAF), false);
            }
        }
    }

    @Test
    public void testChoiceChecksAloneKeepTheConstructorPublic()
    throws Exception {
        try (final var classes = compile("/xsd/choices.xsd", "-construction-choice-checks")) {
            assertConstructor(classes.loadClass("catalogue.choices.Payment"), 4, true);
        }
    }

    @Test
    public void testChoiceFactoriesReplaceTheConstructorOnlyWhereTheyExist()
    throws Exception {
        try (final var classes = compile("/xsd/choices.xsd", "-construction-choice-factories", "-construction-hide-default-constructor")) {
            assertConstructor(classes.loadClass("catalogue.choices.RecordState"), 3, false);
            assertConstructor(classes.loadClass("catalogue.choices.RecordState"), 0, false);
            assertConstructor(classes.loadClass("catalogue.choices.Payment"), 4, true); // the amount is no alternative, so there is no factory method
        }
    }

    @Test
    public void testBasicConstructorOfTheSameParametersRemainsPublic()
    throws Exception {
        try (final var classes = compile("/xsd/packages-derived.xsd", "-construction-basic-constructor", "-construction-builder")) {
            assertConstructor(classes.loadClass("catalogue.packages.derived.Truck"), 2, true);
        }
    }

    @Test
    public void testHiddenDefaultConstructor()
    throws Exception {
        for (final var option : new String[] { "-construction-builder", "-construction-instance-withers" }) {
            try (final var classes = compile("/xsd/inheritance.xsd", option, "-construction-hide-default-constructor")) {
                assertConstructor(classes.loadClass(LEAF), 0, false);
                assertThat(classes.loadClass("catalogue.inheritance.FieldlessBase").getConstructor()).isNotNull(); // equals the all-values constructor
            }
        }
    }

    @Test
    public void testProtectedMembersAcrossPackages()
    throws Exception {
        try (final var classes = compile("/xsd/packages-derived.xsd", "-construction-instance-withers")) {
            final var type = classes.loadClass("catalogue.packages.derived.Truck");
            final var truck = type.getConstructor(String.class, int.class).newInstance("ABC", 2);
            final var other = type.getMethod("withPlate", String.class).invoke(type.getMethod("withAxles", int.class).invoke(truck, 3), "XYZ");
            assertThat(other).isExactlyInstanceOf(type);
            assertThat(type.getMethod("getPlate").invoke(other)).isEqualTo("XYZ");
            assertThat(type.getMethod("getAxles").invoke(other)).isEqualTo(3);
        }
        try (final var classes = compile("/xsd/packages-derived.xsd", "-construction-builder")) {
            final var type = classes.loadClass("catalogue.packages.derived.Truck");
            var builder = type.getMethod("builder").invoke(null);
            builder = builder.getClass().getMethod("withPlate", String.class).invoke(builder, "ABC");
            builder = builder.getClass().getMethod("withAxles", int.class).invoke(builder, 2);
            final var truck = builder.getClass().getMethod("build").invoke(builder);
            assertThat(truck).isExactlyInstanceOf(type);
            assertThat(type.getMethod("getPlate").invoke(truck)).isEqualTo("ABC");
        }
    }

}
