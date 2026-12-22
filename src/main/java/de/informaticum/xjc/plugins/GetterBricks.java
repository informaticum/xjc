package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.util.CodeModelAnalysis.$this;
import static de.informaticum.xjc.util.CodeModelAnalysis.optionalTypeFor;
import static de.informaticum.xjc.util.CodeModelAnalysis.unmodifiableViewFactoryFor;
import static java.util.stream.Collectors.joining;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import com.sun.codemodel.JClass;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JExpression;
import com.sun.codemodel.JFieldRef;
import com.sun.codemodel.JFieldVar;
import com.sun.codemodel.JInvocation;
import com.sun.codemodel.JMethod;
import com.sun.codemodel.JType;
import com.sun.tools.xjc.model.CPropertyInfo;
import com.sun.tools.xjc.outline.ClassOutline;
import com.sun.tools.xjc.outline.FieldOutline;
import de.informaticum.xjc.util.CodeModelAnalysis;

/*package*/ final class GetterBricks {

    private static final String ALLOWED_TYPES = "Objects of the following type(s) are allowed";

    private static final Pattern PARAGRAPH = Pattern.compile("\\R\\s*\\R");

    /*package*/ final ClassOutline clazz;

    /*package*/ final JDefinedClass $ImplClass;

    /*package*/ final FieldOutline field;

    /*package*/ final CPropertyInfo info;

    /*package*/ final JFieldVar $field;
    
    /*package*/ final JMethod $getter;

    /*package*/ final JType $returnType;

    /*package*/ final JClass $OptionalType;

    /*package*/ final JFieldRef $prop;

    /*package*/ final Optional<JExpression> $default;

    /*package*/ final JExpression $nonNull;

    /*package*/ final JInvocation $optionalEmpty;

    /*package*/ final JInvocation $optionalOf;

    /**
     * The original description of the property: the schema documentation ({@code xs:documentation}) if existing, otherwise the first paragraph of XJC's own description. (For
     * collections, XJC further explains that the getter returns a live list. This is not appropriate any longer as soon as the getter has been refactored.)
     */
    /*package*/ final String description;

    /**
     * The paragraph of XJC's own description that lists the types allowed within a collection (its elements are {@link String}s and {@link JClass}es); empty for all other
     * properties. It must be kept, since the item type itself may tell nothing (e.g., {@code List<Object>}).
     */
    /*package*/ final List<Object> allowedTypes;

    /*package*/ final JInvocation $view() {
        // no precalculation, on-demand only ($returnType might be non-collection type and that causes an IllegalArgumentException)
        assertThat(this.$returnType).matches(CodeModelAnalysis::isCollectionType);
        return unmodifiableViewFactoryFor(this.$returnType).arg(this.$prop);
    }

    /*package*/ GetterBricks(final PropertyPlugin plugin, final PropertyAccessor accessor) {
        this.clazz = accessor.clazz;
        this.$ImplClass = accessor.$ImplClass;
        this.field = accessor.field;
        this.info = this.field.getPropertyInfo();
        this.$field = accessor.$field;
        this.$getter = accessor.$method;
        this.$returnType = this.$getter.type();
        this.$OptionalType = optionalTypeFor(this.$returnType);
        this.$prop = $this.ref(this.$field);
        this.$default = plugin.defaultResultExpressionFor(this.field);
        this.$nonNull = plugin.effectiveExpressionForNonNull(this.field, this.$field.type(), this.$prop);
        this.$optionalEmpty = this.$OptionalType.erasure().staticInvoke("empty");
        this.$optionalOf = this.$OptionalType.erasure().staticInvoke("of");
        this.description = descriptionOf(this.info, this.$getter);
        this.allowedTypes = allowedTypesOf(this.$getter);
    }

    private static final List<Object> allowedTypesOf(final JMethod $getter) {
        final var origin = new ArrayList<>($getter.javadoc());
        return origin.stream().filter(o -> o instanceof String && ((String) o).contains(ALLOWED_TYPES)).findFirst().map(o -> origin.subList(origin.indexOf(o), origin.size())).orElse(List.of());
    }

    private static final String descriptionOf(final CPropertyInfo info, final JMethod $getter) {
        final var documentation = info.javadoc == null ? "" : info.javadoc.strip();
        if (!documentation.isEmpty()) {
            return documentation;
        }
        final var origin = $getter.javadoc().stream().filter(String.class::isInstance).map(String.class::cast).collect(joining()).strip();
        return PARAGRAPH.split(origin, 2)[0];
    }

}
