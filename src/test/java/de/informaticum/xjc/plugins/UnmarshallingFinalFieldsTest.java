package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.testing.GeneratedCode.call;
import static java.lang.reflect.Modifier.isFinal;
import static java.lang.reflect.Modifier.isPrivate;
import static java.lang.reflect.Modifier.isProtected;
import static java.lang.reflect.Modifier.isStatic;
import static org.assertj.core.api.Assertions.assertThat;
import java.io.StringReader;
import java.util.List;
import java.util.stream.Stream;
import javax.xml.transform.stream.StreamSource;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.CompiledClasses;
import javax.xml.bind.JAXBContext;

/**
 * Guards that the current combination of Java and JAXB is able to unmarshal into final fields ({@code -properties-final-fields}): JAXB creates the instance by its default
 * constructor (even if it is hidden), which already assigns each final field, and then overwrites these final fields by reflection. Newer JDKs restrict this step by step (JEP
 * 500, "Prepare to Make Final Mean Final"): As soon as the JDK used for the build denies the mutation of final fields by default, this test fails. In that case, see the note on
 * {@code -properties-final-fields} within the README, which names the options to use instead.
 */
public class UnmarshallingFinalFieldsTest {

    private static final String[] FINAL_FIELDS = { "-informaticum-xjc-properties", "-properties-private-fields", "-properties-final-fields", "-properties-remove-setters",
                                                   "-informaticum-xjc-construction", "-construction-values-constructor", "-construction-hide-default-constructor" };

    private static CompiledClasses compile(final String schema) {
        final var result = XjcRunner.forSchema(schema).args(FINAL_FIELDS).run();
        assertThat(result.isSuccessful()).isTrue();
        return result.compile();
    }

    private static Object unmarshal(final Class<?> type, final String document)
    throws Exception {
        // guard the precondition: JAXB has no other way than to use the hidden constructor and to overwrite the final fields (there are no setters)
        assertThat(isProtected(type.getDeclaredConstructor().getModifiers())).isTrue();
        for (var t = type; t != Object.class; t = t.getSuperclass()) {
            assertThat(t.getDeclaredFields()).isNotEmpty().allMatch(f -> isStatic(f.getModifiers()) || (isPrivate(f.getModifiers()) && isFinal(f.getModifiers())));
        }
        assertThat(Stream.of(type.getMethods())).noneMatch(m -> m.getName().startsWith("set"));
        return JAXBContext.newInstance(type).createUnmarshaller().unmarshal(new StreamSource(new StringReader(document)), type).getValue();
    }

    @Test
    public void testFinalFieldsOfSingleValues()
    throws Exception {
        try (final var compiled = compile("/xsd/fields.xsd")) {
            final var fields = unmarshal(compiled.loadClass("catalogue.fields.Fields"),
                                         "<fields xmlns='urn:informaticum:xjc:test:fields' defaultedAttribute='7'>"
                                         + "<requiredString>a</requiredString><requiredInt>1</requiredInt><optionalInt>2</optionalInt><requiredBoolean>true</requiredBoolean></fields>");
            assertThat(call(fields, "getRequiredString")).isEqualTo("a");
            assertThat(call(fields, "getRequiredInt")).isEqualTo(1);
            assertThat(call(fields, "getOptionalInt")).isEqualTo(2);
            assertThat(call(fields, "isRequiredBoolean")).isEqualTo(true);
            // an assigned field differs from its default value, an unassigned field keeps the value of the default constructor
            assertThat(call(fields, "getDefaultedAttribute")).isEqualTo(7L);
            assertThat(call(fields, "getOptionalString")).isNull();
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testFinalFieldsOfArraysAndCollectionsAndOfSuperClass()
    throws Exception {
        try (final var compiled = compile("/xsd/binaries.xsd")) {
            final var binaries = unmarshal(compiled.loadClass("catalogue.binaries.ArchivedBinaries"),
                                           "<binaries xmlns='urn:informaticum:xjc:test:binaries' checksum='0A0B'>"
                                           + "<document>AQI=</document><attachment>Aw==</attachment><attachment>BA==</attachment><label>b</label></binaries>");
            assertThat(call(binaries, "getLabel")).isEqualTo("b");
            assertThat((byte[]) call(binaries, "getDocument")).containsExactly(1, 2);
            assertThat((byte[]) call(binaries, "getChecksum")).containsExactly(10, 11);
            assertThat((List<byte[]>) call(binaries, "getAttachment")).containsExactly(new byte[] { 3 }, new byte[] { 4 });
        }
    }

}
