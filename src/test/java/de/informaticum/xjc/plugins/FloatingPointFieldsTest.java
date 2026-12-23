package de.informaticum.xjc.plugins;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.Test;
import de.informaticum.xjc.testing.GeneratedCode;

/**
 * Proof of the fix of a known flaw: The generated {@code equals(Object)} compared the primitive {@code float} and {@code double} fields by {@code ==}, but the generated
 * {@code hashCode()} is based on {@link Float#hashCode(float)} and {@link Double#hashCode(double)}. Now, both methods agree for {@code 0.0} and {@code -0.0} (different values)
 * as well as for {@link Double#NaN} (same value).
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
        assertThat(primitives(0.0f, 0.0)).isNotEqualTo(primitives(-0.0f, 0.0)).doesNotHaveSameHashCodeAs(primitives(-0.0f, 0.0));
        assertThat(primitives(0.0f, 0.0)).isNotEqualTo(primitives(0.0f, -0.0)).doesNotHaveSameHashCodeAs(primitives(0.0f, -0.0));
    }

    @Test
    public void testNotANumber()
    throws ReflectiveOperationException {
        assertThat(primitives(Float.NaN, 0.0)).isEqualTo(primitives(Float.NaN, 0.0)).hasSameHashCodeAs(primitives(Float.NaN, 0.0));
        assertThat(primitives(0.0f, Double.NaN)).isEqualTo(primitives(0.0f, Double.NaN)).hasSameHashCodeAs(primitives(0.0f, Double.NaN));
    }

}
