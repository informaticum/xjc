package de.informaticum.xjc.plugins.i18n;

import static java.util.Arrays.asList;
import de.informaticum.xjc.api.ResourceBundleKeyTest;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Parameterized.class)
public class AutoInterfacesPluginMessagesTest
extends ResourceBundleKeyTest<AutoInterfacesPluginMessages> {

    @Parameters(name = "{0}")
    public static Iterable<AutoInterfacesPluginMessages> keys() {
        return asList(AutoInterfacesPluginMessages.values());
    }

    @Parameter(0)
    public AutoInterfacesPluginMessages key;

    @Override
    protected AutoInterfacesPluginMessages getSUT() {
        return this.key;
    }

}
