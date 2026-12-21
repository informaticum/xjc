package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.testing.XjcRunner.classOutline;
import static de.informaticum.xjc.util.OutlineAnalysis.accessorTypesOf;
import static java.util.Arrays.stream;
import static java.util.regex.Pattern.compile;
import static java.util.stream.Collectors.toSet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.junit.Test;
import com.sun.codemodel.JType;
import de.informaticum.xjc.testing.XjcRunner;
import de.informaticum.xjc.testing.XjcRunner.XjcResult;

/**
 * Proof of the fix of a known flaw: With the global binding customisation {@code generateValueClass="false"}, XJC declares a property field of a generated type with the
 * implementation type (e.g., {@code protected BaseImpl parent;}), but the getter and setter with the exposed type (e.g., {@code Base getParent()},
 * {@code setParent(Base value)}). The getter and setter lookups of the plug-ins expected the field's type, failed by an assertion, and aborted the whole XJC run as soon as an
 * option needed them. Now, they also consider the exposed type ({@code FieldOutline#getRawType()}), and these options succeed. (With {@code -properties-remove-setters} and
 * {@code -properties-optional-getters}, the generated code still does not compile, because the interface keeps the original methods, see {@link ValueClassInterfacesTest}.)
 */
public class ImplementationTypedFieldTest {

    private static final String ORDER_IMPL = "catalogue/valueclassreference/impl/OrderImpl.java";

    private static XjcResult run(final String... arguments) {
        final var result = XjcRunner.forSchema("/xsd/valueclass-reference.xsd").args(arguments).run();
        assertThat(result.errors()).isEmpty();
        assertThat(result.isSuccessful()).isTrue();
        return result;
    }

    private static XjcResult runAndCompile(final String... arguments) {
        final var result = run(arguments);
        try (final var compiled = result.compile()) {
            assertThat(compiled).isNotNull();
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
        return result;
    }

    @Test
    public void xjcDeclaresFieldWithImplementationTypeButAccessorsWithExposedType() {
        final var result = runAndCompile();
        assertThat(result.source(ORDER_IMPL)).contains("protected BaseImpl parent;").contains("public Base getParent()").contains("public void setParent(Base value)");
        // the outline tells both apart: the field outline's raw type is the exposed type, the declared Java field's type is the implementation type
        final var order = classOutline(result.outline(), "catalogue.valueclassreference.impl.OrderImpl");
        final var parent = stream(order.getDeclaredFields()).filter(f -> f.getPropertyInfo().getName(false).equals("parent")).findFirst().orElseThrow();
        assertThat(parent.getRawType().fullName()).isEqualTo("catalogue.valueclassreference.Base");
        assertThat(order.implClass.fields().get("parent").type().fullName()).isEqualTo("catalogue.valueclassreference.impl.BaseImpl");
        assertThat(accessorTypesOf(parent, order.implClass.fields().get("parent")).stream().map(JType::fullName))
            .containsExactly("catalogue.valueclassreference.impl.BaseImpl", "catalogue.valueclassreference.Base");
    }

    @Test
    public void getterOptionsSucceed() {
        assertThat(runAndCompile("-informaticum-xjc-properties", "-properties-final-getters").source(ORDER_IMPL)).contains("public final Base getParent()");
        assertThat(runAndCompile("-informaticum-xjc-properties", "-properties-adopt-getters").source(ORDER_IMPL)).contains("public Base getParent()");
        runAndCompile("-informaticum-xjc-properties", "-properties-adopt-getters", "-general-defensive-copies");
    }

    @Test
    public void setterOptionsSucceed() {
        assertThat(runAndCompile("-informaticum-xjc-properties", "-properties-final-setters").source(ORDER_IMPL)).contains("public final void setParent(Base value)");
        assertThat(run("-informaticum-xjc-properties", "-properties-remove-setters").source(ORDER_IMPL)).doesNotContain("setParent(");
        // the adopted setter casts the value of the exposed type (an interface without clone()) to the field's type before copying it, as XJC itself does
        assertThat(runAndCompile("-informaticum-xjc-properties", "-properties-adopt-setters", "-general-defensive-copies", "-informaticum-xjc-construction", "-construction-clone")
                       .source(ORDER_IMPL)).contains("this.parent = ((value == null)?null:((BaseImpl)((BaseImpl) value).clone()));");
    }

    @Test
    public void interfaceMismatchRemains() {
        // the XJC run succeeds now, but the interface still declares the original methods (see ValueClassInterfacesTest)
        for (final var arguments : new String[][] { { "-informaticum-xjc-properties", "-properties-remove-setters" },
                                                    { "-informaticum-xjc-properties", "-properties-optional-getters" } }) {
            final var result = run(arguments);
            final var failure = catchThrowableOfType(() -> {
                try (final var compiled = result.compile()) {
                    assertThat(compiled).isNotNull();
                } catch (final IOException e) {
                    throw new UncheckedIOException(e);
                }
            }, AssertionError.class);
            assertThat(failure).isNotNull();
            assertThat(compile("\\[(compiler\\.err\\.[^\\]]+)\\]").matcher(failure.getMessage()).results().map(m -> m.group(1)).collect(toSet()))
                .contains("compiler.err.does.not.override.abstract");
        }
    }

    @Test
    public void otherOptionsCompile() {
        runAndCompile("-informaticum-xjc-properties", "-properties-adopt-setters", "-general-defensive-copies");
        runAndCompile("-informaticum-xjc-boilerplate", "-boilerplate-equals", "-boilerplate-hashCode", "-boilerplate-toString");
        runAndCompile("-informaticum-xjc-construction", "-construction-values-constructor", "-construction-copy-constructor", "-construction-clone", "-construction-builder",
                      "-general-defensive-copies");
    }

}
