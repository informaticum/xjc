package de.informaticum.xjc.testing;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import com.sun.tools.xjc.model.CElementInfo;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Guards the XSD catalogue (see {@code src/test/resources/xsd/}) used by the plug-in tests: Each schema must be processed by plain XJC (i.e., without any informaticum's
 * plug-in) without errors, the generated code must compile, and the generated code must actually show the characteristics the schema is intended for. Thus, if a schema
 * (or the XJC version) changes such that a characteristic gets lost, the plug-in tests would silently lose coverage -- this test prevents that.
 */
public class XsdCatalogueTest {

    private static XjcResult plainXjc(final String schema, final String... arguments) {
        final var result = XjcRunner.forSchema("/xsd/" + schema).args(arguments).run();
        assertThat(result.errors()).as("errors of plain XJC run for %s", schema).isEmpty();
        assertThat(result.isSuccessful()).isTrue();
        try (final var compiled = result.compile()) {
            assertThat(compiled).isNotNull();
        } catch (final Exception e) {
            throw new AssertionError(e);
        }
        return result;
    }

    @Test
    public void testFields() {
        final var fields = plainXjc("fields.xsd").source("catalogue/fields/Fields.java");
        assertThat(fields).contains("protected String requiredString;", "protected String optionalString;", "protected String defaultedString;")
                          .contains("protected int requiredInt;", "protected Integer optionalInt;", "protected Integer defaultedInt;")
                          .contains("protected boolean requiredBoolean;", "protected Boolean optionalBoolean;")
                          .contains("protected BigDecimal requiredDecimal;", "protected XMLGregorianCalendar optionalDate;")
                          .contains("protected String nillableString;", "protected JAXBElement<String> optionalNillableString;")
                          .contains("protected String requiredAttribute;", "protected String optionalAttribute;", "protected Long defaultedAttribute;")
                          .contains("protected String fixedAttribute;")
                          // element defaults are annotated only, whereas attribute defaults (and fixed values) are implemented within the getters
                          .contains("@XmlElement(defaultValue = \"Hello World\")", "@XmlElement(defaultValue = \"42\")")
                          .contains("return  4711L;", "return \"constant\";");
        assertThat(plainXjc("fields.xsd").source("catalogue/fields/EmptyType.java")).doesNotContain("protected ");
    }

    @Test
    public void testCollections() {
        final var collections = plainXjc("collections.xsd").source("catalogue/collections/Collections.java");
        assertThat(collections).contains("protected List<String> optionalStrings;", "protected List<String> requiredStrings;", "protected List<Integer> boundedInts;")
                               .contains("protected List<Item> items;", "protected List<Serializable> textOrNumber;")
                               // lazy initialisation within the getter, no setter
                               .contains("optionalStrings = new ArrayList<String>();")
                               .doesNotContain("public void setOptionalStrings(");
    }

    @Test
    public void testBinaries() {
        final var result = plainXjc("binaries.xsd");
        assertThat(result.source("catalogue/binaries/Binaries.java")).contains("protected byte[] document;", "protected byte[] optionalDocument;")
                                                                      .contains("protected JAXBElement<byte[]> nillableDocument;", "protected List<byte[]> attachment;")
                                                                      .contains("protected byte[] signature;", "protected byte[] checksum;")
                                                                      // XJC creates a new array for each default value
                                                                      .contains("DatatypeConverter.parseBase64Binary(\"AQID\")", "new HexBinaryAdapter().unmarshal(\"CAFE\")");
        assertThat(result.source("catalogue/binaries/ArchivedBinaries.java")).contains("extends Binaries").contains("protected String label;");
    }

    @Test
    public void testChoices() {
        final var result = plainXjc("choices.xsd");
        // one field for each alternative, without any relation between them
        assertThat(result.source("catalogue/choices/Payment.java")).contains("protected String iban;", "protected String cardNumber;", "protected String voucher;");
        assertThat(result.source("catalogue/choices/FieldTypes.java")).contains("protected List<String> values;", "protected byte[] document;")
                                                                      .contains("protected JAXBElement<String> nillable;", "protected Object untyped;", "protected Object any;");
    }

    @Test
    public void testValueClassBinaries() {
        final var result = plainXjc("valueclass-binaries.xsd");
        assertThat(result.source("catalogue/valueclassbinaries/Payload.java")).contains("public interface Payload").contains("byte[] getContent();");
        assertThat(result.source("catalogue/valueclassbinaries/impl/PayloadImpl.java")).contains("implements Payload").contains("protected byte[] content;");
    }

    @Test
    public void testInheritance() {
        final var result = plainXjc("inheritance.xsd");
        assertThat(result.source("catalogue/inheritance/AbstractBase.java")).contains("public abstract class AbstractBase");
        assertThat(result.source("catalogue/inheritance/Middle.java")).contains("extends AbstractBase");
        assertThat(result.source("catalogue/inheritance/Leaf.java")).contains("extends Middle").contains("protected List<String> tags;");
        assertThat(result.source("catalogue/inheritance/FieldlessBase.java")).doesNotContain("protected ");
        assertThat(result.source("catalogue/inheritance/DerivedFromFieldless.java")).contains("extends FieldlessBase");
        assertThat(result.source("catalogue/inheritance/FieldlessDerived.java")).contains("extends Middle").doesNotContain("protected ");
    }

    @Test
    public void testInheritedCollections() {
        final var result = plainXjc("inheritedcollections.xsd");
        assertThat(result.source("catalogue/inheritedcollections/AbstractContainer.java")).contains("public abstract class AbstractContainer")
                                                                                       .contains("protected List<String> entries;");
        assertThat(result.source("catalogue/inheritedcollections/Container.java")).contains("extends AbstractContainer").contains("protected List<Integer> numbers;");
        assertThat(result.source("catalogue/inheritedcollections/SpecialContainer.java")).contains("extends Container").doesNotContain("protected ");
    }

    @Test
    public void testNested() {
        final var result = plainXjc("nested.xsd");
        assertThat(result.source("catalogue/nested/Colour.java")).contains("public enum Colour");
        assertThat(result.source("catalogue/nested/Outer.java")).contains("protected Colour colour;", "protected Outer.Inner inner;", "protected List<Outer.Inners> inners;")
                                                                 .contains("public static class Inner", "public static class Innermost", "public static class Inners")
                                                                 // anonymous enumeration is mapped to String by default
                                                                 .contains("protected String size;");
        assertThat(result.sources()).doesNotContainKey("catalogue/nested/Size.java");
    }

    @Test
    public void testElements() {
        final var result = plainXjc("elements.xsd");
        assertThat(result.source("catalogue/elements/Customer.java")).contains("@XmlRootElement(name = \"customer\")")
                                                                     .contains("protected Address homeAddress;", "protected Address workAddress;")
                                                                     .contains("protected List<String> comment;", "protected JAXBElement<String> nickname;");
        assertThat(result.source("catalogue/elements/Address.java")).doesNotContain("@XmlRootElement");
        assertThat(result.source("catalogue/elements/ObjectFactory.java")).contains("private final static QName _HomeAddress_QNAME", "private final static QName _Comment_QNAME")
                                                                          .contains("public JAXBElement<Address> createHomeAddress(Address value)");
    }

    @Test
    public void testElementClasses() {
        final var result = plainXjc("elementclasses.xsd");
        assertThat(result.source("catalogue/elementclasses/Origin.java")).contains("public class Origin", "extends JAXBElement<Point>");
        assertThat(result.source("catalogue/elementclasses/Label.java")).contains("public class Label", "extends JAXBElement<String>");
        assertThat(result.source("catalogue/elementclasses/Shape.java")).contains("@XmlRootElement(name = \"shape\")");
        assertThat(result.outline().getModel().getAllElements()).filteredOn(CElementInfo::hasClass).hasSize(2);
    }

    @Test
    public void testPrimitives() {
        final var result = plainXjc("primitives.xsd");
        assertThat(result.source("catalogue/primitives/Primitives.java")).contains("protected boolean aBoolean;", "protected byte aByte;", "protected short aShort;")
                                                                         .contains("protected int anInt;", "protected long aLong;", "protected float aFloat;", "protected double aDouble;")
                                                                         .contains("protected Boolean optionalBoolean;", "protected Byte optionalByte;", "protected Short optionalShort;")
                                                                         .contains("protected Integer optionalInt;", "protected Long optionalLong;")
                                                                         .contains("protected Float optionalFloat;", "protected Double optionalDouble;");
        assertThat(result.source("catalogue/primitives/Binaries.java")).contains("protected byte[] base64;", "protected byte[] optionalBase64;", "protected byte[] hex;")
                                                                       .contains("protected List<byte[]> base64S;", "protected List<Integer> ints;");
    }

    @Test
    public void testGlobalBindings() {
        final var customised = plainXjc("globalbindings.xsd").source("catalogue/globalbindings/Customised.java");
        assertThat(customised).contains("protected List<String> values = new Vector<String>();")
                              .contains("public boolean isSetName()", "public boolean isSetOptionalCount()", "public boolean isSetValues()", "public void unsetValues()")
                              .contains("public final static String VERSION = \"1.0\";");
    }

    @Test
    public void testRootPackage() {
        final var result = plainXjc("rootpackage.xsd", "-p", "");
        assertThat(result.sources()).containsKeys("RootLevel.java", "ObjectFactory.java");
        assertThat(result.source("RootLevel.java")).doesNotContain("package ").contains("public class RootLevel");
    }

    @Test
    public void testDefaultPackageOfNamespacelessSchema() {
        final var result = plainXjc("rootpackage.xsd");
        assertThat(result.sources()).containsKey("generated/RootLevel.java");
    }

}
