package de.informaticum.xjc.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;
import java.util.Map;
import com.sun.codemodel.JCodeModel;
import org.junit.Test;

/**
 * This test class contains tests proving the existence of detected bugs. As long as these tests succeed, each according bug still exists. If a 3rd-party-library version update
 * causes any of these tests to fail, the according bug is probably fixed. (In this case just remove/refactor the test.)
 */
public class JCodeModelTest {

    /**
     * The correct package of {@link Map.Entry} is {@code java.util}. Because of the bug, the package is identified as {@code java.util.Map}.
     */
    @Test(expected = AssertionError.class)
    public void thereIsABugForPackageOfNestedClasses() {
        final var $model = new JCodeModel();
        final var nestedClass = $model.ref(Map.Entry.class);
        final var $wrongPackage = $model._package("java.util.Map");
        assertThat(nestedClass._package()).isNotEqualTo($wrongPackage);
        final var $correctPakage = $model._package("java.util");
        assertThat(nestedClass._package()).isEqualTo($correctPakage);
    }

    /**
     * {@link JCodeModel#ref(String)} works for classes, class arrays, primitive type arrays -- but not for primitive types.
     */
    @Test(expected = AssertionError.class)
    public void thereIsABugForSimpleTypesByNameButNotForSimpleTypeArraysByName()
    throws Exception {
        final var $model = new JCodeModel();
        {
            final var $stringArrayClass = $model.ref("[Ljava.lang.String;");
            assertThat($stringArrayClass.isArray()).isTrue();
            assertThat($stringArrayClass).isInstanceOf(Class.forName("com.sun.codemodel.JArrayClass"));
            assertThat($stringArrayClass.elementType()).isInstanceOf(Class.forName("com.sun.codemodel.JCodeModel$JReferencedClass"));
        }
        {
            final var $booleanArray = $model.ref("[Z");
            assertThat($booleanArray.isArray()).isTrue();
            assertThat($booleanArray).isInstanceOf(Class.forName("com.sun.codemodel.JArrayClass"));
            assertThat($booleanArray.elementType()).isEqualTo($model.BOOLEAN);
        }
        {
            final var $stringClass = $model.ref("java.lang.String");
            assertThat($stringClass.isArray()).isFalse();
            assertThat($stringClass).isInstanceOf(Class.forName("com.sun.codemodel.JCodeModel$JReferencedClass"));
        }
        {
            final var $boolean = $model.ref("boolean");
            assertThat($boolean.isArray()).isFalse();
            assertThat($boolean).isEqualTo($model.BOOLEAN);
        }
    }

    @Test(expected = AssertionError.class)
    public void thereIsABugForKeywordClassNames() {
        try {
            final var $model = new JCodeModel();
            $model.ref("enum");
            fail("The keyword 'enum' should fail because it is an invalid class name.");
        } catch (final Exception expected) {}
    }

    @Test(expected = AssertionError.class)
    public void thereIsABugForInvalidClassNames() {
        try {
            final var $model = new JCodeModel();
            $model.ref("§");
            fail("The character '§' should fail because it is an invalid class name.");
        } catch (final Exception expected) {}
    }

    @Test(expected = AssertionError.class)
    public void thereIsABugForSpaceCharacterClassNames() {
        try {
            final var $model = new JCodeModel();
            $model.ref(" ");
            fail("The character ' ' should fail because it is an invalid class name.");
        } catch (final Exception expected) {}
    }

    @Test(expected = AssertionError.class)
    public void thereIsABugForEmptyClassNames() {
        try {
            final var $model = new JCodeModel();
            $model.ref("");
            fail("The empty string should fail because it is an invalid class name.");
        } catch (final Exception expected) {}
    }

}
