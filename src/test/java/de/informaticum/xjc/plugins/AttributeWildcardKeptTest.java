package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.StringReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.namespace.QName;
import javax.xml.transform.stream.StreamSource;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.CompiledClasses;
import javax.xml.bind.JAXBContext;

/**
 * Proof of the fix of a known flaw: The attributes of an attribute wildcard ({@code xs:anyAttribute}) are kept by the copy constructor, by {@code clone()}, by the builder created
 * by {@code toBuilder()}, and by the "wither" factory methods, each time as an independent copy; and {@code equals(Object)}, {@code hashCode()}, and {@code toString()} consider
 * them. Before, the plug-ins ignored them, since XJC does not represent the according field {@code Map<QName, String> otherAttributes} by a field outline. The constructors still
 * do not take these attributes, but the builder and the class get a method {@code withOtherAttributes(Map)}.
 */
public class AttributeWildcardKeptTest {

    private static final String NAMESPACE = "urn:informaticum:xjc:test:anyattribute";

    private static final QName LANG = new QName("urn:informaticum:xjc:test:unknown", "lang");

    private static CompiledClasses classes;

    @BeforeClass
    public static void generate()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/anyattribute.xsd")
                                    .args("-informaticum-xjc-boilerplate", "-boilerplate-equals", "-boilerplate-toString", "-informaticum-xjc-construction",
                                          "-construction-copy-constructor", "-construction-clone", "-construction-builder", "-construction-factory-withers")
                                    .run();
        assertThat(result.isSuccessful()).isTrue();
        classes = result.compile();
    }

    @AfterClass
    public static void dispose()
    throws Exception {
        classes.close();
    }

    private static Object unmarshal(final String className, final String attribute, final String content)
    throws Exception {
        final var type = classes.loadClass("catalogue.anyattribute." + className);
        final var document = "<t xmlns='" + NAMESPACE + "' xmlns:x='" + LANG.getNamespaceURI() + "' x:lang='" + attribute + "'>" + content + "</t>";
        return JAXBContext.newInstance(type).createUnmarshaller().unmarshal(new StreamSource(new StringReader(document)), type).getValue();
    }

    private static Object token(final String className, final String attribute)
    throws Exception {
        return unmarshal(className, attribute, "<value>v</value>" + (className.equals("SignedToken") ? "<signature>s</signature>" : ""));
    }

    @SuppressWarnings("unchecked")
    private static Map<QName, String> attributes(final Object instance)
    throws Exception {
        return (Map<QName, String>) instance.getClass().getMethod("getOtherAttributes").invoke(instance);
    }

    private static Object rebuild(final Object instance)
    throws Exception {
        final var builder = instance.getClass().getMethod("toBuilder").invoke(instance);
        return builder.getClass().getMethod("build").invoke(builder);
    }

    private static Object with(final Object target, final Map<QName, String> attributes)
    throws Exception {
        return target.getClass().getMethod("withOtherAttributes", Map.class).invoke(target, attributes);
    }

    @Test
    public void testCopiesKeepTheAttributes()
    throws Exception {
        for (final var className : List.of("Token", "SignedToken")) {
            final var token = token(className, "en");
            for (final var copy : List.of(token.getClass().getConstructor(token.getClass()).newInstance(token), rebuild(token),
                                          token.getClass().getMethod("withId", String.class).invoke(token, new Object[] { null }), token.getClass().getMethod("clone").invoke(token))) {
                assertThat(copy).isExactlyInstanceOf(token.getClass()).isEqualTo(token).hasSameHashCodeAs(token);
                // each copy is independent of its original
                attributes(copy).put(LANG, "de");
                assertThat(attributes(token)).containsOnly(Map.entry(LANG, "en"));
                assertThat(copy).isNotEqualTo(token);
            }
        }
    }

    @Test
    public void testBuilderReplacesTheAttributes()
    throws Exception {
        for (final var className : List.of("Token", "SignedToken")) {
            final var token = token(className, "en");
            final var attributes = new HashMap<>(Map.of(new QName("urn:x", "a"), "1"));
            final var other = with(token, attributes);
            assertThat(other).isExactlyInstanceOf(token.getClass());
            assertThat(attributes(other)).isEqualTo(attributes);
            attributes.clear();
            assertThat(attributes(other)).hasSize(1);
            assertThat(attributes(with(token, null))).isEmpty();
            assertThat(attributes(token)).containsOnly(Map.entry(LANG, "en"));
        }
    }

    @Test
    public void testAbstractClassAndClassWithoutAnyOtherField()
    throws Exception {
        assertThat(attributes(rebuild(unmarshal("Ticket", "en", "<number>1</number>")))).containsOnly(Map.entry(LANG, "en"));
        final var marker = unmarshal("Marker", "en", "");
        assertThat(attributes(rebuild(marker))).containsOnly(Map.entry(LANG, "en"));
        assertThat(marker).isEqualTo(unmarshal("Marker", "en", "")).isNotEqualTo(unmarshal("Marker", "de", ""));
    }

    @Test
    public void testAttributesAreCompared()
    throws Exception {
        assertThat(token("Token", "en")).isEqualTo(token("Token", "en")).isNotEqualTo(token("Token", "de"));
        assertThat(token("SignedToken", "en")).isNotEqualTo(token("SignedToken", "de"));
        assertThat(token("Token", "en").toString()).contains("OtherAttributes: {{" + LANG.getNamespaceURI() + "}lang=en}");
    }

    @Test
    public void testSeparateInterfaceDeclaresTheWither()
    throws Exception {
        final var schemas = new String[] { "/xsd/anyattribute.xsd", "/xsd/valueclass-binaries.xsd" }; // the latter one provides generateValueClass="false"
        final var result = XjcRunner.forSchemas(schemas).args("-informaticum-xjc-construction", "-construction-factory-withers").run();
        assertThat(result.isSuccessful()).isTrue();
        assertThat(result.source("catalogue/anyattribute/Token.java")).contains("public interface Token", "Token withOtherAttributes(Map<QName, String> otherAttributes);");
        result.compile().close();
    }

}
