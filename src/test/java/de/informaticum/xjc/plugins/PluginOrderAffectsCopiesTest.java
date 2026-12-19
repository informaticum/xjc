package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of a known flaw: With {@code -general-defensive-copies}, whether a value of a generated class is copied depends on whether that class already implements
 * {@link Cloneable} at the moment the copying code is generated. The construction plug-in adds {@link Cloneable} to all generated classes (with {@code -construction-clone}) only
 * when it runs itself, and XJC runs the plug-ins in the order of their options on the command line. Thus, if the properties plug-in runs first, its refactored getters hand out
 * the stored instance, whereas they hand out a clone if the construction plug-in runs first.
 * <p>
 * This test is green as long as the flaw exists. When fixing it, it must be rewritten to prove that the generated getter is the same in both orders.
 */
public class PluginOrderAffectsCopiesTest {

    private static final String[] PROPERTIES = { "-informaticum-xjc-properties", "-properties-straight-getters" };

    private static final String[] CONSTRUCTION = { "-informaticum-xjc-construction", "-construction-clone" };

    private static final String DEFENSIVE_COPIES = "-general-defensive-copies";

    @Test
    public void testPropertiesBeforeConstructionDoesNotCopy() {
        final var getter = getHomeAddress(PROPERTIES[0], PROPERTIES[1], CONSTRUCTION[0], CONSTRUCTION[1], DEFENSIVE_COPIES);
        assertThat(getter).contains("return this.homeAddress;").doesNotContain("clone()");
    }

    @Test
    public void testConstructionBeforePropertiesDoesCopy() {
        final var getter = getHomeAddress(CONSTRUCTION[0], CONSTRUCTION[1], PROPERTIES[0], PROPERTIES[1], DEFENSIVE_COPIES);
        assertThat(getter).contains("((Address) this.homeAddress.clone())");
    }

    private static String getHomeAddress(final String... args) {
        final var result = XjcRunner.forSchema("/xsd/elements.xsd").args(args).run();
        assertThat(result.isSuccessful()).isTrue();
        final var customer = result.source("catalogue/elements/Customer.java");
        final var begin = customer.indexOf("public Address getHomeAddress()");
        assertThat(begin).isNotNegative();
        return customer.substring(begin, customer.indexOf("}", begin));
    }

}
