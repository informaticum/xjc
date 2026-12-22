package de.informaticum.xjc.plugins.i18n;

import static java.util.Arrays.asList;
import de.informaticum.xjc.api.ResourceBundleKeyTest;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Parameterized.class)
public class ClassNotesMessagesTest
extends ResourceBundleKeyTest<ClassNotesMessages> {

    @Parameters(name = "{0}")
    public static Iterable<ClassNotesMessages> keys() {
        return asList(ClassNotesMessages.values());
    }

    @Parameter(0)
    public ClassNotesMessages key;

    @Override
    protected ClassNotesMessages getSUT() {
        return this.key;
    }

}
