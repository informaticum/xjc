package de.informaticum.xjc.util;

import static com.sun.codemodel.JOp.not;
import static de.informaticum.xjc.util.CodeModelAnalysis.$null;
import static java.util.Collections.unmodifiableMap;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import com.sun.codemodel.JExpr;
import com.sun.codemodel.JExpression;
import com.sun.codemodel.JFieldVar;
import com.sun.tools.xjc.outline.ClassOutline;
import com.sun.tools.xjc.outline.FieldOutline;

/**
 * An {@code xs:choice} whose alternatives XJC maps onto one field each. According to the schema, at most one of these fields has a value. See
 * {@link ChoiceAnalysis#choicesOf(ClassOutline)}.
 */
public final class Choice {

    private final ClassOutline clazz;

    private final Map<FieldOutline, JFieldVar> alternatives;

    private final boolean optional;

    private final Optional<String> name;

    Choice(final ClassOutline clazz, final Map<FieldOutline, JFieldVar> alternatives, final boolean optional, final Optional<String> name) {
        this.clazz = clazz;
        this.alternatives = unmodifiableMap(new LinkedHashMap<>(alternatives));
        this.optional = optional;
        this.name = name;
    }

    /**
     * Returns the class this choice belongs to.
     *
     * @return the class that declares the fields of this choice
     */
    public final ClassOutline clazz() {
        return this.clazz;
    }

    /**
     * Returns the alternatives of this choice.
     *
     * @return the field of each alternative, in the order of the schema
     */
    public final Map<FieldOutline, JFieldVar> alternatives() {
        return this.alternatives;
    }

    /**
     * Checks whether this choice is optional.
     *
     * @return {@code true} if the schema also allows none of the alternatives (i.e., the choice or any of its alternatives is optional); {@code false} if exactly one of them
     *         is required
     */
    public final boolean isOptional() {
        return this.optional;
    }

    /**
     * Returns the name of this choice.
     *
     * @return the name to tell this choice apart from the other ones (e.g., {@code "IbanOrCardNumber"}); the {@linkplain Optional#empty() empty Optional} if this is the one
     *         and only choice of the class (including its super-classes), and there is no need for such a name
     */
    public final Optional<String> name() {
        return this.name;
    }

    /**
     * Returns the field names of this choice, mainly intended to be used within messages.
     *
     * @return the names of the fields of all alternatives, e.g., {@code "[iban, cardNumber]"}
     */
    public final String fieldNames() {
        return this.alternatives.values().stream().map(JFieldVar::name).collect(joining(", ", "[", "]"));
    }

    /**
     * Returns the alternatives of this choice except for the given one.
     *
     * @param field
     *            one of the alternatives
     * @return all other alternatives
     */
    public final List<Entry<FieldOutline, JFieldVar>> othersThan(final FieldOutline field) {
        return this.alternatives.entrySet().stream().filter(a -> !a.getKey().equals(field)).collect(toList());
    }

    /**
     * Returns the expression to check whether an alternative is chosen by the given value: a value other than {@code null}, and a non-empty one for a collection (or an array
     * of an indexed property), since an empty collection does not result in any XML element.
     *
     * @param field
     *            the field of the alternative
     * @param $value
     *            the value to check (of the field's type)
     * @return the boolean expression
     */
    public static final JExpression isChosen(final FieldOutline field, final JExpression $value) {
        final var $present = $value.ne($null);
        if (!field.getPropertyInfo().isCollection()) {
            return $present;
        }
        return OutlineAnalysis.isIndexed(field) ? $present.cand($value.ref("length").gt(JExpr.lit(0))) : $present.cand(not($value.invoke("isEmpty")));
    }

    /**
     * Returns the opposite of {@link #isChosen(FieldOutline, JExpression)}.
     *
     * @param field
     *            the field of the alternative
     * @param $value
     *            the value to check (of the field's type)
     * @return the boolean expression
     */
    public static final JExpression isNotChosen(final FieldOutline field, final JExpression $value) {
        final var $absent = $value.eq($null);
        if (!field.getPropertyInfo().isCollection()) {
            return $absent;
        }
        return $absent.cor(OutlineAnalysis.isIndexed(field) ? $value.ref("length").eq(JExpr.lit(0)) : $value.invoke("isEmpty"));
    }

}
