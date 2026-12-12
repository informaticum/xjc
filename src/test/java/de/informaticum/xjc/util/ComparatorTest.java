package de.informaticum.xjc.util;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.ArrayList;
import java.util.List;
import org.junit.BeforeClass;
import org.junit.Test;
import com.sun.tools.xjc.outline.Outline;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Tests {@link JClassComparator}, {@link CustomizableOutlineComparator}, and {@link PackageOutlineComparator}, which define the processing order of {@code BasePlugin#run()}.
 */
public class ComparatorTest {

    private static Outline outline;

    @BeforeClass
    public static void loadOutline() {
        outline = XjcRunner.forSchemas("/xsd/inheritance.xsd", "/xsd/collections.xsd").run().outline();
    }

    @Test
    public void testNullsFirst() {
        assertThat(JClassComparator.INSTANCE.compare(null, null)).isZero();
        assertThat(CustomizableOutlineComparator.INSTANCE.compare(null, null)).isZero();
        assertThat(PackageOutlineComparator.INSTANCE.compare(null, null)).isZero();
        final var someClass = outline.getClasses().iterator().next();
        final var somePackage = outline.getAllPackageContexts().iterator().next();
        assertThat(JClassComparator.INSTANCE.compare(null, someClass.getImplClass())).isNegative();
        assertThat(JClassComparator.INSTANCE.compare(someClass.getImplClass(), null)).isPositive();
        assertThat(CustomizableOutlineComparator.INSTANCE.compare(null, someClass)).isNegative();
        assertThat(CustomizableOutlineComparator.INSTANCE.compare(someClass, null)).isPositive();
        assertThat(PackageOutlineComparator.INSTANCE.compare(null, somePackage)).isNegative();
        assertThat(PackageOutlineComparator.INSTANCE.compare(somePackage, null)).isPositive();
    }

    @Test
    public void testClassesSortedBySuperClassChainThenName() {
        final var sorted = CustomizableOutlineComparator.sorted(outline.getClasses());
        final var names = new ArrayList<String>();
        sorted.forEach(c -> names.add(c.getImplClass().fullName()));
        assertThat(names).containsExactly("catalogue.collections.Collections", "catalogue.collections.Item", "catalogue.collections.SingleCollection",
                                          "catalogue.inheritance.AbstractBase", "catalogue.inheritance.FieldlessBase",
                                          "catalogue.inheritance.Middle", "catalogue.inheritance.DerivedFromFieldless",
                                          "catalogue.inheritance.FieldlessDerived", "catalogue.inheritance.Leaf");
        final var implClasses = new ArrayList<com.sun.codemodel.JDefinedClass>();
        outline.getClasses().forEach(c -> implClasses.add(c.getImplClass()));
        assertThat(JClassComparator.sorted(implClasses)).extracting(c -> c.fullName()).isEqualTo(names);
        assertThat(JClassComparator.sorted((Iterable<com.sun.codemodel.JDefinedClass>) implClasses)).extracting(c -> c.fullName()).isEqualTo(names);
        assertThat(CustomizableOutlineComparator.sorted(List.copyOf(outline.getClasses()))).isEqualTo(sorted);
        assertThat(CustomizableOutlineComparator.sorted((Iterable<com.sun.tools.xjc.outline.ClassOutline>) List.copyOf(outline.getClasses()))).isEqualTo(sorted);
    }

    @Test
    public void testPackagesSortedByName() {
        final var names = new ArrayList<String>();
        PackageOutlineComparator.sorted(outline.getAllPackageContexts()).forEach(p -> names.add(p._package().name()));
        assertThat(names).containsExactly("catalogue.collections", "catalogue.inheritance");
        assertThat(PackageOutlineComparator.sorted(IterationUtil.listOf(outline.getAllPackageContexts()))).extracting(p -> p._package().name()).isEqualTo(names);
    }

}
