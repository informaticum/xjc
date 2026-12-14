package de.informaticum.xjc.util;

import static de.informaticum.xjc.util.ReflectionUtil.invokeInternalMethod;
import static de.informaticum.xjc.util.ReflectionUtil.readInternalField;
import static de.informaticum.xjc.util.ReflectionUtil.writeInternalField;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import org.junit.Test;

public class ReflectionUtilTest {

    private static final class Internals {

        private String value = "initial";

        private String value() {
            return this.value;
        }

        private void setValue(final String newValue) {
            this.value = newValue;
        }

        private static String shared = "initial";

        private static String shared() {
            return shared;
        }

        private static void setShared(final String newShared) {
            shared = newShared;
        }

    }

    @Test
    public void testReadWriteAndInvokeInternals() {
        final var internals = new Internals();
        assertThat((String) readInternalField(Internals.class, "value", internals)).isEqualTo("initial");
        writeInternalField(Internals.class, "value", internals, "changed");
        assertThat((String) readInternalField(Internals.class, "value", internals)).isEqualTo("changed");
        assertThat((String) invokeInternalMethod(Internals.class, "value", internals)).isEqualTo("changed");
    }

    @Test
    public void testWriteNullIntoInternalField() {
        final var internals = new Internals();
        internals.setValue("changed");
        writeInternalField(Internals.class, "value", internals, null);
        assertThat((String) readInternalField(Internals.class, "value", internals)).isNull();
        assertThat((String) invokeInternalMethod(Internals.class, "value", internals)).isNull();
    }

    @Test
    public void testStaticInternalsWithoutTarget() {
        Internals.setShared("initial");
        assertThat((String) readInternalField(Internals.class, "shared", null)).isEqualTo("initial");
        writeInternalField(Internals.class, "shared", null, "changed");
        assertThat((String) readInternalField(Internals.class, "shared", null)).isEqualTo("changed");
        assertThat((String) invokeInternalMethod(Internals.class, "shared", null)).isEqualTo("changed");
    }

    @Test
    public void testUnknownInternalsAreSeriousProblems() {
        final var internals = new Internals();
        assertThatExceptionOfType(RuntimeException.class).isThrownBy(() -> readInternalField(Internals.class, "unknown", internals))
                                                         .withCauseInstanceOf(NoSuchFieldException.class);
        assertThatExceptionOfType(RuntimeException.class).isThrownBy(() -> writeInternalField(Internals.class, "unknown", internals, null))
                                                         .withCauseInstanceOf(NoSuchFieldException.class);
        assertThatExceptionOfType(RuntimeException.class).isThrownBy(() -> invokeInternalMethod(Internals.class, "unknown", internals))
                                                         .withCauseInstanceOf(NoSuchMethodException.class);
    }

}
