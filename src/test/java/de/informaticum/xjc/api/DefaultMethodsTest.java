package de.informaticum.xjc.api;

import static org.assertj.core.api.Assertions.assertThat;
import com.sun.tools.xjc.Options;
import com.sun.tools.xjc.outline.Outline;
import de.informaticum.xjc.testing.XjcRunner;
import org.junit.Test;

/**
 * Tests the default methods of {@link InitialisedOutline} and {@link XjcOption} that are not covered elsewhere.
 */
public class DefaultMethodsTest {

    @Test
    public void testInitialisedOutlineShortcuts() {
        final var outline = XjcRunner.forSchema("/xsd/fields.xsd").run().outline();
        final InitialisedOutline sut = new InitialisedOutline() {
            @Override
            public Outline outline() {
                return outline;
            }
        };
        assertThat(sut.model()).isSameAs(outline.getModel());
        assertThat(sut.codeModel()).isSameAs(outline.getCodeModel());
        assertThat(sut._reference(String.class)).isSameAs(outline.getCodeModel().ref(String.class));
        assertThat(sut._reference(int.class)).isSameAs(outline.getCodeModel().INT);
    }

    @Test
    public void testXjcOptionWithoutParameters() {
        final XjcOption sut = new XjcOption() {
            @Override
            public boolean isActivated() {
                return false;
            }

            @Override
            public String getArgument() {
                return "-sut";
            }

            @Override
            public String getDescription() {
                return "System under test.";
            }

            @Override
            public int parseArgument(final Options options, final String[] arguments, final int index) {
                return 0;
            }
        };
        assertThat(sut.getParameters()).isEmpty();
        assertThat(sut.getParameterValues()).isEmpty();
    }

}
