package de.informaticum.xjc.util;

import static com.sun.codemodel.ClassType.ENUM;
import static com.sun.codemodel.JMod.PUBLIC;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JMod;
import org.junit.Test;

public class CodeModelAnalysisTest {

    @Test(expected = IllegalArgumentException.class)
    public void testPrimitive()
    throws Exception {
        final var $model = new JCodeModel();
        CodeModelAnalysis.getClass($model, "boolean");
        fail("Loading a primitive class (i.e., boolean) by its type name must fail!");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFQPrimitive()
    throws Exception {
        final var $model = new JCodeModel();
        CodeModelAnalysis.getClass($model, "java.lang.boolean");
        fail("Loading a primitive class (i.e., boolean) by some invented fully-qualified name must fail!");
    }

    @Test
    public void testExistingFQCN()
    throws Exception {
        final var $model = new JCodeModel();
        final var $class = CodeModelAnalysis.getClass($model, "java.lang.String");
        assertThat($class).isInstanceOf(Class.forName("com.sun.codemodel.JCodeModel$JReferencedClass"));
    }

    @Test
    public void testMissingFQCN()
    throws Exception {
        final var $model = new JCodeModel();
        final var $class = CodeModelAnalysis.getClass($model, "java.lang.NotExisting");
        assertThat($class).isInstanceOf(Class.forName("com.sun.codemodel.JDirectClass"));
    }

    @Test
    public void testExistingFQRN()
    throws Exception {
        final var $model = new JCodeModel();
        final var $class = CodeModelAnalysis.getClass($model, "RootPackageLocatedClassForTesting");
        assertThat($class).isInstanceOf(Class.forName("com.sun.codemodel.JCodeModel$JReferencedClass"));
    }

    @Test
    public void testMissingFQRN()
    throws Exception {
        final var $model = new JCodeModel();
        final var $class = CodeModelAnalysis.getClass($model, "NotExistingRootPackageLocatedClassForTesting");
        assertThat($class).isInstanceOf(Class.forName("com.sun.codemodel.JDirectClass"));
    }

    @Test
    public void testDefinedPackageClass()
    throws Exception {
        final var $model = new JCodeModel();
        final var $package = $model._package("my.namespace");
        final var $Colors = $package._class(PUBLIC, "Colors", ENUM);
        final var $class = CodeModelAnalysis.getClass($model, "my.namespace.Colors");
        assertThat($class).isInstanceOf(JDefinedClass.class);
    }

    @Test
    public void testNestedInDefinedPackageClass()
    throws Exception {
        final var $model = new JCodeModel();
        final var $package = $model._package("my.namespace");
        final var $Colors = $package._class(PUBLIC, "Colors", ENUM);
        final var $Shapes = $Colors._class(PUBLIC & JMod.STATIC, "Shapes", ENUM);
        final var $class = CodeModelAnalysis.getClass($model, "my.namespace.Colors.Shapes");
        assertThat($class).isInstanceOf(JDefinedClass.class);
    }

    @Test
    public void testDefinedRootPackageClass()
    throws Exception {
        final var $model = new JCodeModel();
        final var $package = $model.rootPackage();
        final var $Colors = $package._class(PUBLIC, "Colors", ENUM);
        final var $class = CodeModelAnalysis.getClass($model, "Colors");
        assertThat($class).isInstanceOf(JDefinedClass.class);
    }

    @Test
    public void testNestedInDefinedRootPackageClass()
    throws Exception {
        final var $model = new JCodeModel();
        final var $package = $model.rootPackage();
        final var $Colors = $package._class(PUBLIC, "Colors", ENUM);
        final var $Shapes = $Colors._class(PUBLIC & JMod.STATIC, "Shapes", ENUM);
        final var $class = CodeModelAnalysis.getClass($model, "Colors.Shapes");
        assertThat($class).isInstanceOf(JDefinedClass.class);
    }

}
