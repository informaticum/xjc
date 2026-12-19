package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import com.sun.tools.xjc.Plugin;
import org.junit.Test;
import de.informaticum.xjc.testing.XjcRunner;

/**
 * Proof of the fix of a known flaw: With {@code -general-defensive-copies}, whether a value of a generated class is copied depends on whether that class already implements
 * {@link Cloneable} at the moment the copying code is generated. The construction plug-in adds {@link Cloneable} to all generated classes (with {@code -construction-clone}) only
 * when it runs itself, and XJC runs the plug-ins in the order of their options on the command line. Thus, if the properties plug-in ran first, its refactored getters handed out
 * the stored instance, whereas they handed out a clone if the construction plug-in ran first. Now, the informaticum's XJC plug-ins run in a fixed order, regardless of the
 * command line, and the construction plug-in runs before the properties plug-in.
 */
public class CopiesIndependentOfPluginOrderTest {

    private static final String[] PROPERTIES = { "-informaticum-xjc-properties", "-properties-straight-getters" };

    private static final String[] CONSTRUCTION = { "-informaticum-xjc-construction", "-construction-clone" };

    private static final String DEFENSIVE_COPIES = "-general-defensive-copies";

    @Test
    public void testPropertiesBeforeConstructionDoesCopy() {
        final var getter = getHomeAddress(PROPERTIES[0], PROPERTIES[1], CONSTRUCTION[0], CONSTRUCTION[1], DEFENSIVE_COPIES);
        assertThat(getter).contains("((Address) this.homeAddress.clone())");
    }

    @Test
    public void testConstructionBeforePropertiesDoesCopy() {
        final var getter = getHomeAddress(CONSTRUCTION[0], CONSTRUCTION[1], PROPERTIES[0], PROPERTIES[1], DEFENSIVE_COPIES);
        assertThat(getter).contains("((Address) this.homeAddress.clone())");
    }

    @Test
    public void testInformaticumPluginsRunInFixedOrder() {
        final var result = XjcRunner.forSchema("/xsd/elements.xsd")
                                    .args("-informaticum-xjc-properties", "-mark-generated", "-informaticum-xjc-construction", "-informaticum-xjc-boilerplate",
                                          "-informaticum-xjc-reuse", "-informaticum-xjc-trace")
                                    .run();
        assertThat(result.isSuccessful()).isTrue();
        // the informaticum's XJC plug-ins take the places of each other, XJC's own plug-in keeps its place
        assertThat(result.options().activePlugins).extracting(Plugin::getOptionName)
                                                  .containsExactly("informaticum-xjc-trace", "mark-generated", "informaticum-xjc-reuse", "informaticum-xjc-boilerplate",
                                                                   "informaticum-xjc-construction", "informaticum-xjc-properties");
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
