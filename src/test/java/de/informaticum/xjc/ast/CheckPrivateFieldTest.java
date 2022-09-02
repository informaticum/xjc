package de.informaticum.xjc.ast;

import static de.informaticum.xjc.ast.JavaParserAnalysis.ELEMENTS_FIELD;
import static java.lang.reflect.Modifier.isPrivate;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;
import com.github.javaparser.resolution.types.ResolvedIntersectionType;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Parameterized.class)
public class CheckPrivateFieldTest {

    @Parameters(name = "{0}#{1}")
    public static List<Object[]> data() {
        return asList(new Object[][]{
            {ResolvedIntersectionType.class, ELEMENTS_FIELD},
        });
    }

    @Parameter(0)
    public Class<?> clazz;

    @Parameter(1)
    public String fieldName;

    @Test
    public void testDeclaredField()
    throws Exception {
        assertThat(this.clazz).withFailMessage("This assertion checks if the %s class still has a field with name %s. " +
                                               "If this fails, the implementation of XJC-Plugins must be adopted.", this.clazz, this.fieldName)
                              .hasDeclaredFields(this.fieldName);
        final var field = this.clazz.getDeclaredField(this.fieldName);
        assertThat(isPrivate(field.getModifiers())).withFailMessage("This assertion checks if the %s field of %s is still private. " +
                                                                    "If this fails, the implementation of XJC-Plugins most likely should be adopted.", this.fieldName, this.clazz)
                                                   .isTrue();
    }

}