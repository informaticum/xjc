package de.informaticum.xjc.plugins;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of the intended behaviour: With {@code -boilerplate-toString-abbreviate-texts <max> <first> <last>}, the method {@code toString()} only prints the beginning and the end of
 * each text that is longer than the given maximum; with {@code -boilerplate-toString-abbreviate-elements <max> <first> <last>}, the same applies to the elements of each collection
 * and each array. Both options are independent of each other, and each value is written the same way as without them.
 */
public class AbbreviatedToStringTest {

    private static final String TEXTS = "-boilerplate-toString-abbreviate-texts";

    private static final String ELEMENTS = "-boilerplate-toString-abbreviate-elements";

    private static XjcRunner.XjcResult run(final String schema, final String... abbreviation) {
        return XjcRunner.forSchema(schema).args(Stream.concat(Stream.of("-informaticum-xjc-boilerplate"), Stream.of(abbreviation)).toArray(String[]::new)).run();
    }

    private static void assertPerson(final String name, final List<String> nicknames, final byte[] photo, final String expected, final String... abbreviation)
    throws Exception {
        final var args = Stream.concat(Stream.of("-p", "example", "-informaticum-xjc-boilerplate"), Stream.of(abbreviation)).toArray(String[]::new);
        final var result = XjcRunner.forSchema("/xsd/readme-example.xsd").args(args).run();
        assertThat(result.isSuccessful()).isTrue();
        try (final var classes = result.compile()) {
            final var type = classes.loadClass("example.Person");
            final var person = type.getConstructor().newInstance();
            assertThat(person).hasToString("Person[Name: null, Email: null, Nicknames: null, Photo: null]");
            type.getMethod("setName", String.class).invoke(person, name);
            type.getMethod("setPhoto", byte[].class).invoke(person, photo);
            @SuppressWarnings("unchecked")
            final var list = (List<String>) type.getMethod("getNicknames").invoke(person);
            list.addAll(nicknames);
            assertThat(person).hasToString(expected);
        }
    }

    private static final List<String> MANY = IntStream.rangeClosed(1, 100).mapToObj(i -> "entry number " + i).collect(toList());

    @Test
    public void testValuesUpToTheMaximumAreComplete()
    throws Exception {
        assertPerson("0123456", List.of("a", "b", "c", "d", "e", "f", "g"), new byte[7],
                     "Person[Name: 0123456, Email: null, Nicknames: [a, b, c, d, e, f, g], Photo: [0, 0, 0, 0, 0, 0, 0]]", TEXTS, "7", "3", "2", ELEMENTS, "7", "3", "2");
    }

    @Test
    public void testElementsOnly()
    throws Exception {
        assertPerson("a very long name", List.of("abc", "def", "ghi", "jkl", "mno", "pqr", "uvw", "xyz"), new byte[] { 37, 80, 68, 70, 0, 0, -1, 10 },
                     "Person[Name: a very long name, Email: null, Nicknames: [abc, def, ghi, ..., uvw, xyz], Photo: [37, 80, 68, ..., -1, 10]]", ELEMENTS, "7", "3", "2");
        assertPerson("x", MANY, null, "Person[Name: x, Email: null, Nicknames: [entry number 1, entry number 2, entry number 3, ..., entry number 99, entry number 100], Photo: null]",
                     ELEMENTS, "7", "3", "2");
    }

    @Test
    public void testTextsOnly()
    throws Exception {
        assertPerson("Quarterly report 2026", List.of("Quarterly report", "Quarterly report 2026", "a", "b", "c", "d", "e", "f"), new byte[8],
                     "Person[Name: Quarterly ... 2026, Email: null, Nicknames: [Quarterly report, Quarterly ... 2026, a, b, c, d, e, f], Photo: [0, 0, 0, 0, 0, 0, 0, 0]]",
                     TEXTS, "16", "10", "5");
    }

    @Test
    public void testTextsAndElementsWithDifferentNumbers()
    throws Exception {
        assertPerson("Quarterly report 2026", MANY, new byte[1024],
                     "Person[Name: Quarterly ... 2026, Email: null, Nicknames: [entry number 1, ..., entry number 100], Photo: [0, ..., 0]]",
                     TEXTS, "16", "10", "5", ELEMENTS, "3", "1", "1");
    }

    @Test
    public void testArraysAreAbbreviatedLikeCollections()
    throws Exception {
        for (final var texts : new boolean[] { false, true }) {
            final var result = texts ? run("/xsd/indexed.xsd", ELEMENTS, "4", "2", "1", TEXTS, "4", "2", "1") : run("/xsd/indexed.xsd", ELEMENTS, "4", "2", "1");
            assertThat(result.isSuccessful()).isTrue();
            try (final var classes = result.compile()) {
                final var type = classes.loadClass("catalogue.indexed.Indexed");
                final var indexed = type.getConstructor().newInstance();
                type.getMethod("setNumbers", int[].class).invoke(indexed, IntStream.range(0, 1000).toArray());
                type.getMethod("setNames", String[].class).invoke(indexed, (Object) new String[] { "a", "b", "c", "a long name" });
                assertThat(indexed).hasToString("Indexed[Names: [a, b, c, " + (texts ? "a ...e" : "a long name") + "], Numbers: [0, 1, ..., 999], Label: null]");
            }
        }
    }

    @Test
    public void testOnlyTheBeginningOrOnlyTheEnd()
    throws Exception {
        assertPerson("abcdef", List.of("a", "b", "c", "d", "e"), null, "Person[Name: abcd..., Email: null, Nicknames: [a, b, c, d, ...], Photo: null]", TEXTS, "4", "4", "0", ELEMENTS, "4", "4", "0");
        assertPerson("abcdef", List.of("a", "b", "c", "d", "e"), null, "Person[Name: ...cdef, Email: null, Nicknames: [..., b, c, d, e], Photo: null]", TEXTS, "4", "0", "4", ELEMENTS, "4", "0", "4");
    }

    @Test
    public void testSurrogatePairsAreNotSplit()
    throws Exception {
        final var smiley = "\uD83D\uDE00"; // a single character made of two code units
        assertPerson(smiley.repeat(5), List.of(), null, "Person[Name: " + smiley.repeat(5) + ", Email: null, Nicknames: [], Photo: null]", TEXTS, "5", "1", "1");
        assertPerson(smiley.repeat(6), List.of(), null, "Person[Name: " + smiley + "..." + smiley + ", Email: null, Nicknames: [], Photo: null]", TEXTS, "5", "1", "1");
    }

    @Test
    public void testOtherKindsOfValuesCompile()
    throws Exception {
        for (final var schema : new String[] { "/xsd/fields.xsd", "/xsd/references.xsd", "/xsd/binaries.xsd", "/xsd/indexed.xsd", "/xsd/anyattribute.xsd", "/xsd/elements.xsd" }) {
            for (final var abbreviation : new String[][] { { TEXTS, "7", "3", "2" }, { ELEMENTS, "7", "3", "2" }, { TEXTS, "7", "3", "2", ELEMENTS, "7", "3", "2" } }) {
                final var result = run(schema, abbreviation);
                assertThat(result.isSuccessful()).as(schema).isTrue();
                result.compile().close();
            }
        }
    }

    @Test
    public void testIllegalNumbers() {
        for (final var option : new String[] { TEXTS, ELEMENTS }) {
            assertThat(run("/xsd/fields.xsd", option, "7", "5", "2").isSuccessful()).isTrue();
            assertThat(run("/xsd/fields.xsd", option, "7", "5", "3").isSuccessful()).as("first and last exceed the maximum").isFalse();
            assertThat(run("/xsd/fields.xsd", option, "some", "3", "2").isSuccessful()).isFalse();
        }
    }

}
