package de.informaticum.xjc.plugins;

import static com.sun.codemodel.JExpr._null;
import static com.sun.codemodel.JExpr.lit;
import static com.sun.codemodel.JMod.PUBLIC;
import static de.informaticum.xjc.util.CodeModelAnalysis.render;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.Map.Entry;
import java.util.Optional;
import com.sun.codemodel.JExpression;
import com.sun.codemodel.JFieldVar;
import com.sun.codemodel.JMethod;
import com.sun.tools.xjc.outline.ClassOutline;
import com.sun.tools.xjc.outline.FieldOutline;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.util.OutlineAnalysis;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * Tests the assignment logic of {@link AssignmentPlugin} directly, incl. the cases the informaticum's plug-ins currently never use (i.e., assigning a {@code null} literal).
 */
public class AssignmentPluginTest {

    private static ClassOutline fields;

    @BeforeClass
    public static void loadOutline() {
        final var outline = XjcRunner.forSchema("/xsd/fields.xsd").run().outline();
        fields = outline.getClasses().stream().filter(c -> c.getImplClass().name().equals("Fields")).findFirst().orElseThrow();
    }

    private static Entry<FieldOutline, JFieldVar> property(final String name) {
        return OutlineAnalysis.generatedPropertiesOf(fields).entrySet().stream().filter(e -> e.getValue().name().equals(name)).findFirst()
                              .map(e -> new SimpleImmutableEntry<>(e.getKey(), e.getValue())).orElseThrow();
    }

    private static String assign(final String name, final JExpression $expression, final Optional<JExpression> $default) {
        final JMethod $setter = fields.getImplClass().method(PUBLIC, void.class, "test" + name + System.nanoTime());
        AssignmentPlugin.accordingAssignment(property(name), $setter, $expression, $default, $expression);
        return render($setter.body()).replaceAll("\\s+", " ").trim();
    }

    @Test
    public void testNullLiteralWithDefaultAssignsTheDefault() {
        assertThat(assign("defaultedString", _null(), Optional.of(lit("Hello World")))).isEqualTo("{ this.defaultedString = \"Hello World\"; }");
    }

    @Test
    public void testNullLiteralOfOptionalFieldAssignsNull() {
        assertThat(assign("optionalString", _null(), Optional.empty())).isEqualTo("{ this.optionalString = null; }");
    }

    @Test
    public void testIllegalArgumentExceptionCandidatesConsiderDefaultsOnlyIfEnabled() {
        final var properties = OutlineAnalysis.generatedPropertiesOf(fields);
        final var withDefaults = AssignmentPlugin.filterIllegalArgumentExceptionCandidates(properties, true);
        final var withoutDefaults = AssignmentPlugin.filterIllegalArgumentExceptionCandidates(properties, false);
        // required non-primitive fields are candidates, optional ones are not
        assertThat(withDefaults.values()).extracting(JFieldVar::name).contains("requiredString").doesNotContain("optionalString", "requiredInt");
        assertThat(withoutDefaults.values()).extracting(JFieldVar::name).contains("requiredString").doesNotContain("optionalString", "requiredInt");
    }

}
