package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.StringReader;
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
 * Proof of a known flaw: The plug-ins ignore the attributes of an attribute wildcard ({@code xs:anyAttribute}), since XJC does not represent the according field
 * {@code Map<QName, String> otherAttributes} by a field outline. Thus, the copy constructor, the builder created by {@code toBuilder()}, and the "wither" factory methods silently
 * lose these attributes, a clone shares them with its original, and {@code equals(Object)}, {@code hashCode()}, and {@code toString()} do not consider them.
 * <p>
 * This test is green as long as the flaw exists. When fixing it, it must be rewritten to prove that all copies keep the attributes and that they are compared.
 */
public class AttributeWildcardIgnoredTest {

    private static final String NAMESPACE = "urn:informaticum:xjc:test:anyattribute";

    private static final QName LANG = new QName("urn:informaticum:xjc:test:unknown", "lang");

    private static CompiledClasses classes;

    @BeforeClass
    public static void generate()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/anyattribute.xsd")
                                    .args("-informaticum-xjc-boilerplate", "-boilerplate-equals", "-boilerplate-toString", "-informaticum-xjc-construction",
                                          "-construction-copy-constructor", "-construction-clone", "-construction-factory-withers")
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

    @Test
    public void testCopiesLoseTheAttributes()
    throws Exception {
        for (final var className : List.of("Token", "SignedToken")) {
            final var token = token(className, "en");
            assertThat(attributes(token)).containsOnly(Map.entry(LANG, "en"));
            assertThat(attributes(token.getClass().getConstructor(token.getClass()).newInstance(token))).isEmpty();
            assertThat(attributes(rebuild(token))).isEmpty();
            assertThat(attributes(token.getClass().getMethod("withId", String.class).invoke(token, "4711"))).isEmpty();
        }
    }

    @Test
    public void testCloneSharesTheAttributes()
    throws Exception {
        final var token = token("Token", "en");
        final var clone = token.getClass().getMethod("clone").invoke(token);
        attributes(clone).put(LANG, "de");
        assertThat(attributes(token)).containsOnly(Map.entry(LANG, "de"));
    }

    @Test
    public void testAttributesAreNotCompared()
    throws Exception {
        assertThat(token("Token", "en")).isEqualTo(token("Token", "de"));
        assertThat(token("Token", "en").toString()).doesNotContain("lang");
    }

}
