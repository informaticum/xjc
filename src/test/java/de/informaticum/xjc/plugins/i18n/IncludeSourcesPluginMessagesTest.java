package de.informaticum.xjc.plugins.i18n;

import static java.util.Arrays.asList;
import de.informaticum.xjc.api.ResourceBundleKeyTest;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Parameterized.class)
public class IncludeSourcesPluginMessagesTest
extends ResourceBundleKeyTest<IncludeSourcesPluginMessages> {

    @Parameters(name = "{0}")
    public static Iterable<IncludeSourcesPluginMessages> keys() {
        return asList(IncludeSourcesPluginMessages.values());
    }

    @Parameter(0)
    public IncludeSourcesPluginMessages key;

    @Override
    protected IncludeSourcesPluginMessages getSUT() {
        return this.key;
    }

}
