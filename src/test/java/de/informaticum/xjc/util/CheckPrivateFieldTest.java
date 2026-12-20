package de.informaticum.xjc.util;

import static de.informaticum.xjc.util.CodeModelAnalysis.ATPARAMS_FIELD;
import static de.informaticum.xjc.util.CodeModelAnalysis.ATTHROWS_FIELD;
import static de.informaticum.xjc.util.CodeModelAnalysis.JDOC_FIELD;
import static de.informaticum.xjc.util.CodeModelAnalysis.OUTER_FIELD;
import static de.informaticum.xjc.util.CodeRetrofit.ANNOTATION_MEMBERS;
import static de.informaticum.xjc.util.CodeRetrofit.BODY_FIELD;
import static de.informaticum.xjc.util.OutlineAnalysis.CORE_FIELD;
import static de.informaticum.xjc.util.OutlineAnalysis.CORE_LIST_FIELD;
import static java.lang.reflect.Modifier.isPrivate;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;
import com.sun.codemodel.JAnnotationUse;
import com.sun.codemodel.JDocComment;
import com.sun.codemodel.JMethod;
import com.sun.tools.xjc.generator.bean.field.IsSetFieldRenderer;
import com.sun.tools.xjc.generator.bean.field.UntypedListFieldRenderer;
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
            {JDocComment.class, ATTHROWS_FIELD, "java.util.Map<com.sun.codemodel.JClass, com.sun.codemodel.JCommentPart>"},
            {JDocComment.class, ATPARAMS_FIELD, "java.util.Map<java.lang.String, com.sun.codemodel.JCommentPart>"},
            {JAnnotationUse.class, ANNOTATION_MEMBERS, "java.util.Map<java.lang.String, com.sun.codemodel.JAnnotationValue>"},
            {JMethod.class, BODY_FIELD, "com.sun.codemodel.JBlock"},
            {JMethod.class, JDOC_FIELD, "com.sun.codemodel.JDocComment"},
            {JMethod.class, OUTER_FIELD, "com.sun.codemodel.JDefinedClass"},
            {IsSetFieldRenderer.class, CORE_FIELD, "com.sun.tools.xjc.generator.bean.field.FieldRenderer"},
            {UntypedListFieldRenderer.class, CORE_LIST_FIELD, "com.sun.codemodel.JClass"},
        });
    }

    @Parameter(0)
    public Class<?> clazz;

    @Parameter(1)
    public String fieldName;

    /**
     * The (generic) type of the field, as expected by the reflective access (i.e., the type cast) of the XJC-Plugins.
     */
    @Parameter(2)
    public String fieldType;

    @Test
    public void testDeclaredField()
    throws Exception {
        assertThat(this.clazz).withFailMessage("This assertion checks if the %s class still has a field with name %s. " +
                                               "If this fails, the implementation of XJC-Plugins must be adapted.", this.clazz, this.fieldName)
                              .hasDeclaredFields(this.fieldName);
        final var field = this.clazz.getDeclaredField(this.fieldName);
        assertThat(isPrivate(field.getModifiers())).withFailMessage("This assertion checks if the %s field of %s is still private. " +
                                                                    "If this fails, the implementation of XJC-Plugins most likely should be adapted.", this.fieldName, this.clazz)
                                                   .isTrue();
    }

    @Test
    public void testDeclaredFieldType()
    throws Exception {
        final var field = this.clazz.getDeclaredField(this.fieldName);
        assertThat(field.getGenericType().getTypeName()).withFailMessage("This assertion checks if the %s field of %s still has the type %s (but it is %s). "
                                                                        + "If this fails, the reflective access (type cast) of the XJC-Plugins must be adapted.",
                                                                        this.fieldName, this.clazz, this.fieldType, field.getGenericType().getTypeName())
                                                        .isEqualTo(this.fieldType);
    }

}
