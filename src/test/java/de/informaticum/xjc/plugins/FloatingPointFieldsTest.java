package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.GeneratedCode;

/**
 * Proof of a known flaw: The generated {@code equals(Object)} compares the primitive {@code float} and {@code double} fields by {@code ==}, but the generated {@code hashCode()}
 * is based on {@link Float#hashCode(float)} and {@link Double#hashCode(double)}. Thus, both contradict each other: Instances with {@code 0.0} and {@code -0.0} are equal but have
 * different hash codes, and instances with {@link Double#NaN} are not equal in spite of the same content.
 * <p>
 * This test is green as long as the flaw exists. When fixing it, it must be rewritten to prove that both methods agree.
 */
public class FloatingPointFieldsTest {

    private static Object primitives(final float aFloat, final double aDouble)
    throws ReflectiveOperationException {
        final var type = GeneratedCode.of("boilerplate-all").type("catalogue.primitives.Primitives");
        final var instance = type.getConstructor().newInstance();
        type.getMethod("setAFloat", float.class).invoke(instance, aFloat);
        type.getMethod("setADouble", double.class).invoke(instance, aDouble);
        return instance;
    }

    @Test
    public void testPositiveAndNegativeZero()
    throws ReflectiveOperationException {
        assertThat(primitives(0.0f, 0.0)).isEqualTo(primitives(-0.0f, 0.0)).doesNotHaveSameHashCodeAs(primitives(-0.0f, 0.0));
        assertThat(primitives(0.0f, 0.0)).isEqualTo(primitives(0.0f, -0.0)).doesNotHaveSameHashCodeAs(primitives(0.0f, -0.0));
    }

    @Test
    public void testNotANumber()
    throws ReflectiveOperationException {
        assertThat(primitives(Float.NaN, 0.0)).isNotEqualTo(primitives(Float.NaN, 0.0)).hasSameHashCodeAs(primitives(Float.NaN, 0.0));
        assertThat(primitives(0.0f, Double.NaN)).isNotEqualTo(primitives(0.0f, Double.NaN)).hasSameHashCodeAs(primitives(0.0f, Double.NaN));
    }

}
