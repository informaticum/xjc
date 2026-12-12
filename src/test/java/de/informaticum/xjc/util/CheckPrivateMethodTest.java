package de.informaticum.xjc.util;

import static de.informaticum.xjc.util.CodeModelAnalysis.GETTHROWS_METHOD;
import static java.lang.reflect.Modifier.isPrivate;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;
import com.sun.codemodel.JMethod;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Parameterized.class)
public class CheckPrivateMethodTest {

    @Parameters(name = "{0}#{1}")
    public static List<Object[]> data() {
        return asList(new Object[][]{
            {JMethod.class, GETTHROWS_METHOD, "java.util.Set<com.sun.codemodel.JClass>"},
        });
    }

    @Parameter(0)
    public Class<?> clazz;

    @Parameter(1)
    public String methodName;

    /**
     * The (generic) return type of the parameter-less method, as expected by the reflective access (i.e., the type cast) of the XJC-Plugins.
     */
    @Parameter(2)
    public String returnType;

    @Test
    public void testDeclaredMethod()
    throws Exception {
        assertThat(this.clazz).withFailMessage("This assertion checks if the %s class still has a method with name %s. " +
                                               "If this fails, the implementation of CodeModelAnalysis must be adopted.", this.clazz, this.methodName)
                              .hasDeclaredMethods(this.methodName);
        final var field = this.clazz.getDeclaredMethod(this.methodName);
        assertThat(isPrivate(field.getModifiers())).withFailMessage("This assertion checks if the %s method of %s is still private. " +
                                                                    "If this fails, the implementation of CodeModelAnalysis most likely should be adopted.", this.methodName, this.clazz)
                                                   .isTrue();
    }

    @Test
    public void testDeclaredMethodReturnType()
    throws Exception {
        final var method = this.clazz.getDeclaredMethod(this.methodName);
        assertThat(method.getGenericReturnType().getTypeName()).withFailMessage("This assertion checks if the %s method of %s still returns %s (but it returns %s). "
                                                                               + "If this fails, the reflective access (type cast) of CodeModelAnalysis must be adopted.",
                                                                               this.methodName, this.clazz, this.returnType, method.getGenericReturnType().getTypeName())
                                                               .isEqualTo(this.returnType);
    }

}
