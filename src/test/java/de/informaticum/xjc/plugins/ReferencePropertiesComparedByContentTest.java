package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.StringReader;
import javax.xml.transform.stream.StreamSource;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.CompiledClasses;
import javax.xml.bind.JAXBContext;

/**
 * Proves that {@code -boilerplate-equals}, {@code -boilerplate-hashCode}, and {@code -boilerplate-toString} compare and represent the {@link javax.xml.bind.JAXBElement}
 * values of reference properties by their content, also within lists: a substitution group (the element name distinguishes the substitutes), a repeated choice of elements of
 * the same type (a list of {@code JAXBElement}s), and mixed content (a list of texts and {@code JAXBElement}s).
 */
public class ReferencePropertiesComparedByContentTest {

    private static final String BEGIN = "<contact xmlns='urn:informaticum:xjc:test:references'>";

    private static final String END = "</contact>";

    private static final String CREDIT_CARD = "<creditCard><number>42</number></creditCard>";

    private static final String VOUCHER = "<voucher><number>42</number></voucher>";

    private static final String HOME_WORK = "<home>A</home><work>B</work>";

    private static final String WORK_HOME = "<work>A</work><home>B</home>";

    private static final String NOTE = "<note>Call <em>after</em> noon</note>";

    private static CompiledClasses classes;

    private static Class<?> contact;

    @BeforeClass
    public static void generate()
    throws Exception {
        final var result = XjcRunner.forSchema("/xsd/references.xsd")
                                    .args("-informaticum-xjc-boilerplate", "-boilerplate-equals", "-boilerplate-hashCode", "-boilerplate-toString")
                                    .run();
        assertThat(result.isSuccessful()).isTrue();
        classes = result.compile();
        contact = classes.loadClass("catalogue.references.Contact");
    }

    @AfterClass
    public static void dispose()
    throws Exception {
        classes.close();
    }

    private static Object unmarshal(final String content)
    throws Exception {
        final var unmarshaller = JAXBContext.newInstance(contact).createUnmarshaller();
        return unmarshaller.unmarshal(new StreamSource(new StringReader(BEGIN + content + END)), contact).getValue();
    }

    private static void assertEqual(final String content)
    throws Exception {
        final var first = unmarshal(content);
        final var second = unmarshal(content);
        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    @Test
    public void testEqualDocumentsAreEqual()
    throws Exception {
        assertEqual(CREDIT_CARD + HOME_WORK);
        assertEqual(CREDIT_CARD + HOME_WORK + NOTE);
        assertEqual(VOUCHER + WORK_HOME + NOTE);
    }

    @Test
    public void testSubstitutesAreDistinguishedByElementName()
    throws Exception {
        assertThat(unmarshal(CREDIT_CARD + HOME_WORK)).isNotEqualTo(unmarshal(VOUCHER + HOME_WORK));
    }

    @Test
    public void testChoicesAreDistinguishedByElementName()
    throws Exception {
        assertThat(unmarshal(CREDIT_CARD + HOME_WORK)).isNotEqualTo(unmarshal(CREDIT_CARD + WORK_HOME));
        assertThat(unmarshal(CREDIT_CARD + HOME_WORK)).isNotEqualTo(unmarshal(CREDIT_CARD + HOME_WORK + "<home>C</home>"));
    }

    @Test
    public void testMixedContentIsCompared()
    throws Exception {
        assertThat(unmarshal(CREDIT_CARD + HOME_WORK + NOTE)).isNotEqualTo(unmarshal(CREDIT_CARD + HOME_WORK + "<note>Call <em>before</em> noon</note>"));
    }

    @Test
    public void testToStringShowsElementNamesAndValues()
    throws Exception {
        final var text = unmarshal(CREDIT_CARD + HOME_WORK + NOTE).toString();
        assertThat(text).contains("Payment: creditCard=Card[Number: 42]")
                        .contains("HomeOrWork: [home=A, work=B]")
                        .contains("Content: [Call , em=after,  noon]")
                        .doesNotContain("JAXBElement@");
    }

}
