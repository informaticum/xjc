package de.informaticum.xjc.api.i18n;

import static java.util.Arrays.asList;
import de.informaticum.xjc.api.ResourceBundleKeyTest;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Parameterized.class)
public class BasePluginMessagesTest
extends ResourceBundleKeyTest<BasePluginMessages> {

    @Parameters(name = "{0}")
    public static Iterable<BasePluginMessages> keys() {
        return asList(BasePluginMessages.values());
    }

    @Parameter(0)
    public BasePluginMessages key;

    @Override
    protected BasePluginMessages getSUT() {
        return this.key;
    }

}
