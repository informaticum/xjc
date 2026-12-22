package de.informaticum.xjc.util;

import static de.informaticum.xjc.util.Lenience.LENIENT;
import static de.informaticum.xjc.util.Lenience.LENIENT_BREAKPOINT_MESSAGE;
import static de.informaticum.xjc.util.OutlineAnalysis.fullNameOf;
import static de.informaticum.xjc.util.OutlineAnalysis.generatedPropertiesOf;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toSet;
import static java.util.stream.Stream.concat;
import static org.assertj.core.api.Assertions.assertThat;
import static org.slf4j.LoggerFactory.getLogger;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import com.sun.codemodel.JClass;
import com.sun.codemodel.JFieldVar;
import com.sun.tools.xjc.outline.ClassOutline;
import com.sun.tools.xjc.outline.FieldOutline;
import com.sun.xml.xsom.XSComplexType;
import com.sun.xml.xsom.XSElementDecl;
import com.sun.xml.xsom.XSModelGroup;
import com.sun.xml.xsom.XSModelGroupDecl;
import com.sun.xml.xsom.XSParticle;
import org.slf4j.Logger;

/**
 * Util class (technically a non-instantiable enum container) to find out which fields of a class are the alternatives of an {@code xs:choice}.
 * <p>
 * XJC maps each alternative onto a field of its own, without any relation between them. However, each of these fields refers to the very {@link XSParticle} of the schema model
 * it has been created for (see {@code com.sun.tools.xjc.reader.xmlschema.DefaultParticleBinder}), so the fields are found within the particle tree of the class' complex type
 * by identity.
 * <p>
 * There is no need to consider repeated choices, name collisions, mixed content, and the binding customisation {@code choiceContentProperty}: XJC maps all of them onto one
 * single field (e.g., {@code content}), i.e., there are no alternatives to tell apart.
 */
public enum ChoiceAnalysis {
    ;

    private static final Logger LOG = getLogger(ChoiceAnalysis.class);

    private static final String AMBIGUOUS_ALTERNATIVES = "The choices of class [{}] have several alternatives of the same field name {}; XJC is expected to map such choices onto one single field.";

    /**
     * The simple name of the nested enum if a class (including its super-classes) has a single choice only.
     */
    public static final String CHOICE = "Choice";

    /**
     * The maximum number of alternatives to build a name of, as specified by JAXB (see {@code com.sun.tools.xjc.reader.xmlschema.ParticleBinder#getSpecDefaultName}).
     */
    private static final int NAME_LIMIT = 3;

    /**
     * A choice as found within the schema model.
     */
    private static final class Candidate {

        private final Map<FieldOutline, JFieldVar> alternatives = new LinkedHashMap<>();

        private boolean optional;

        private Optional<String> group = Optional.empty();

        private Optional<String> obstacle = Optional.empty();

        private final String alternativeNames() {
            return this.alternatives.values().stream().map(JFieldVar::name).collect(joining(", ", "[", "]"));
        }

    }

    /**
     * Returns all choices whose alternatives are declared by the given class, in the order of the schema. Directly nested choices are merged, since {@code (a | (b | c))} is
     * equivalent to {@code (a | b | c)}. The result does neither contain choices with less than two alternatives nor the {@linkplain #obstaclesOf(ClassOutline) unsupported
     * ones}.
     *
     * @param clazz
     *            the class to analyse
     * @return a list of all choices declared by the given class (empty list if {@code clazz} is {@code null})
     */
    public static final List<Choice> choicesOf(final ClassOutline clazz) {
        if (clazz == null) {
            return new ArrayList<>();
        }
        final var candidates = candidatesOf(clazz).stream().filter(c -> c.obstacle.isEmpty() && c.alternatives.size() > 1).collect(toList());
        final var inherited = superAndDeclaredChoicesOf(clazz.getSuperClass());
        final var names = concat(inherited.stream().map(Choice::alternatives), candidates.stream().map(c -> c.alternatives)).flatMap(a -> a.values().stream()).map(JFieldVar::name)
                                                                                                                           .collect(toList());
        if (!candidates.isEmpty() && !hasDistinctFields(fullNameOf(clazz), names)) {
            return new ArrayList<>();
        }
        final var unnamed = candidates.size() == 1 && inherited.isEmpty() && !namesAround(clazz).contains(CHOICE);
        final var occupied = new HashSet<>(namesAround(clazz));
        inherited.stream().map(Choice::name).flatMap(Optional::stream).map(n -> n + CHOICE).forEach(occupied::add);
        final var choices = new ArrayList<Choice>();
        for (final var candidate : candidates) {
            final var name = unnamed ? Optional.<String>empty() : Optional.of(distinctName(clazz, candidate, occupied));
            name.map(n -> n + CHOICE).ifPresent(occupied::add);
            choices.add(new Choice(clazz, candidate.alternatives, candidate.optional, name));
        }
        return choices;
    }

    /**
     * Returns all choices whose alternatives are declared by the given class or by any of its super-classes.
     *
     * @param clazz
     *            the class to analyse
     * @return a list of all choices declared by the given class and its super-classes, the ones of the super-classes come first (empty list if {@code clazz} is {@code null})
     * @see #choicesOf(ClassOutline)
     */
    public static final List<Choice> superAndDeclaredChoicesOf(final ClassOutline clazz) {
        if (clazz == null) {
            return new ArrayList<>();
        }
        final var choices = superAndDeclaredChoicesOf(clazz.getSuperClass());
        choices.addAll(choicesOf(clazz));
        return choices;
    }

    /**
     * Returns the choice the given field belongs to.
     *
     * @param clazz
     *            the class to analyse
     * @param field
     *            a field of the given class or of any of its super-classes
     * @return an {@link Optional} holding the choice the given field is an alternative of; the {@linkplain Optional#empty() empty Optional} if there is no such choice
     */
    public static final Optional<Choice> choiceOf(final ClassOutline clazz, final FieldOutline field) {
        return superAndDeclaredChoicesOf(clazz).stream().filter(c -> c.alternatives().containsKey(field)).findFirst();
    }

    /**
     * Returns the reasons why some choices of the given class are not supported, e.g., because an alternative consists of several fields (i.e., a sequence of elements).
     *
     * @param clazz
     *            the class to analyse
     * @return a list of messages, one for each unsupported choice
     */
    public static final List<String> obstaclesOf(final ClassOutline clazz) {
        return candidatesOf(clazz).stream().map(c -> c.obstacle).flatMap(Optional::stream).collect(toList());
    }

    private static final List<Candidate> candidatesOf(final ClassOutline clazz) {
        final var candidates = new ArrayList<Candidate>();
        contentOf(clazz).ifPresent(content -> {
            final var fields = new IdentityHashMap<XSParticle, FieldOutline>();
            for (final var field : clazz.getDeclaredFields()) {
                final var component = field.getPropertyInfo().getSchemaComponent();
                if (component instanceof XSParticle) {
                    fields.put((XSParticle) component, field);
                }
            }
            collect(content, false, clazz, fields, candidates);
        });
        return candidates;
    }

    private static final Optional<XSParticle> contentOf(final ClassOutline clazz) {
        final var component = clazz.target.getSchemaComponent();
        // an element with an anonymous type may be represented by its declaration
        final var type = component instanceof XSElementDecl ? ((XSElementDecl) component).getType() : component;
        return type instanceof XSComplexType ? Optional.ofNullable(((XSComplexType) type).getContentType().asParticle()) : Optional.empty();
    }

    private static final Optional<XSModelGroup> groupOf(final XSParticle particle) {
        final var term = particle.getTerm();
        return Optional.ofNullable(term.isModelGroupDecl() ? term.asModelGroupDecl().getModelGroup() : term.isModelGroup() ? term.asModelGroup() : null);
    }

    private static final boolean isOptional(final XSParticle particle) {
        return particle.getMinOccurs().signum() == 0;
    }

    private static final boolean isChoice(final XSModelGroup group) {
        return group.getCompositor() == XSModelGroup.CHOICE;
    }

    /**
     * Collects all choices within the given particle, except for the ones that are merged into their outer choice.
     */
    private static final void collect(final XSParticle particle, final boolean optional, final ClassOutline clazz, final Map<XSParticle, FieldOutline> fields,
                                      final List<Candidate> candidates) {
        final var group = groupOf(particle);
        if (!containsField(particle, fields) || fields.containsKey(particle) || group.isEmpty()) {
            // the content of a super-class, a single field, or a single field for a whole group (e.g., a repeated choice)
            return;
        }
        if (isChoice(group.get())) {
            final var candidate = new Candidate();
            candidate.optional = optional || isOptional(particle);
            candidate.group = Optional.ofNullable(particle.getTerm().asModelGroupDecl()).map(XSModelGroupDecl::getName);
            candidates.add(candidate);
            for (final var alternative : group.get().getChildren()) {
                addAlternative(candidate, alternative, clazz, fields, candidates);
            }
        } else {
            for (final var child : group.get().getChildren()) {
                collect(child, optional || isOptional(particle), clazz, fields, candidates);
            }
        }
    }

    private static final void addAlternative(final Candidate candidate, final XSParticle alternative, final ClassOutline clazz, final Map<XSParticle, FieldOutline> fields,
                                             final List<Candidate> candidates) {
        candidate.optional |= isOptional(alternative);
        final var field = fields.get(alternative);
        final var group = groupOf(alternative);
        if (field != null) {
            final var $field = generatedPropertiesOf(clazz).get(field);
            if ($field == null || $field.type().isPrimitive()) {
                candidate.obstacle = Optional.of("the alternative '" + field.getPropertyInfo().getName(false) + "' has no field that is able to be 'null'");
            } else {
                candidate.alternatives.put(field, $field);
            }
        } else if (group.isEmpty()) {
            candidate.obstacle = Optional.of("an alternative next to " + candidate.alternativeNames() + " has no field");
        } else if (group.get().getSize() == 0) {
            // an empty alternative, i.e., none of the other ones is chosen
            candidate.optional = true;
        } else if (isChoice(group.get()) || group.get().getSize() == 1) {
            for (final var nested : group.get().getChildren()) {
                addAlternative(candidate, nested, clazz, fields, candidates);
            }
        } else {
            candidate.obstacle = Optional.of("an alternative next to " + candidate.alternativeNames() + " consists of several fields");
            collect(alternative, true, clazz, fields, candidates); // any choice within that alternative is relevant only if that alternative is chosen
        }
    }

    private static final boolean containsField(final XSParticle particle, final Map<XSParticle, FieldOutline> fields) {
        return fields.containsKey(particle) || groupOf(particle).map(XSModelGroup::getChildren).stream().flatMap(Stream::of).anyMatch(child -> containsField(child, fields));
    }

    /**
     * Checks the assumption that each alternative of all choices of a class (including its super-classes) has a field name of its own. If the very same element occurs in
     * several choices, XJC gives up on separate fields: It maps the whole content onto one single field ({@code content}, or {@code rest} within a sub-class). In case a
     * future version of XJC behaves differently, this is reported instead of generating wrong code.
     *
     * @param className
     *            the name of the class
     * @param names
     *            the field names of all alternatives
     * @return {@code true} if all names are distinct; {@code false} otherwise (in lenient mode only)
     */
    static final boolean hasDistinctFields(final String className, final List<String> names) {
        final var seen = new HashSet<String>();
        final var duplicates = names.stream().filter(n -> !seen.add(n)).collect(toList());
        if (duplicates.isEmpty()) {
            return true;
        }
        LOG.error(AMBIGUOUS_ALTERNATIVES, className, duplicates);
        if (!LENIENT) {
            assertThat(duplicates).withFailMessage(LENIENT_BREAKPOINT_MESSAGE).isEmpty();
        }
        return false;
    }

    /**
     * Returns the names of all classes that hinder a nested class of the same name: the class itself, its enclosing classes, and its nested classes generated by XJC.
     */
    private static final Set<String> namesAround(final ClassOutline clazz) {
        final var names = new HashSet<String>();
        for (final var $class : List.of(clazz.getImplClass(), clazz.ref)) {
            for (JClass $enclosing = $class; $enclosing != null; $enclosing = $enclosing.outer()) {
                names.add($enclosing.name());
            }
            final var outline = clazz.parent();
            names.addAll(concat(outline.getClasses().stream().flatMap(c -> Stream.of(c.getImplClass(), c.ref)), outline.getEnums().stream().map(e -> e.clazz))
                         .filter($c -> $class.equals($c.outer())).map(JClass::name).collect(toSet()));
        }
        return names;
    }

    /**
     * Returns the name of the {@code xs:group} if the choice is defined by such a group; otherwise the names of the first three alternatives, as XJC names a whole group (but
     * with the names of the properties instead of the elements, so customised names are respected). In the very rare case that this name is already in use, a number is added.
     */
    private static final String distinctName(final ClassOutline clazz, final Candidate candidate, final Set<String> occupied) {
        final var name = candidate.group.map(clazz.parent().getModel().getNameConverter()::toClassName)
                                        .orElseGet(() -> candidate.alternatives.keySet().stream().limit(NAME_LIMIT).map(f -> f.getPropertyInfo().getName(true)).collect(joining("Or")));
        var distinct = name;
        for (var number = 2; occupied.contains(distinct + CHOICE); number++) {
            distinct = name + number;
        }
        return distinct;
    }

}
