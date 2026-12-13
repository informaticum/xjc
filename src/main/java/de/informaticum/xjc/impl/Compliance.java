package de.informaticum.xjc.impl;

import com.sun.codemodel.JClass;
import com.sun.codemodel.JType;

/**
 * Common compliance checks of the {@linkplain de.informaticum.xjc.api.InterfaceCandidate interface candidates}, i.e., whether a method of a generated class overrides a
 * method of an interface candidate.
 */
final class Compliance {

    private Compliance() {
        throw new UnsupportedOperationException();
    }

    /**
     * Checks whether a method's actual return type is compliant with the return type of the method of the interface candidate. A primitive return type (including
     * {@code void}) is compliant with the very same primitive type only (in particular, {@code int} does not override {@code Number} or {@code Integer}); a reference
     * return type is compliant with each of its super types (covariant return type).
     *
     * @param $Expected
     *            the return type of the method of the interface candidate
     * @param $Actual
     *            the return type of the method of the generated class
     * @return {@code true} iff the actual return type is compliant
     */
    static boolean isCompliantReturnType(final JType $Expected, final JType $Actual) {
        if ($Expected.isPrimitive() || $Actual.isPrimitive()) {
            return $Expected.fullName().equals($Actual.fullName());
        } else {
            return ((JClass) $Expected).isAssignableFrom((JClass) $Actual);
        }
    }

}
