package de.informaticum.xjc.testing;

import static java.util.Collections.unmodifiableList;
import static java.util.Map.entry;
import static java.util.stream.Collectors.toList;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * The catalogue of all golden-master test cases: each plug-in option on its own, plus the relevant option combinations (in particular the ones activating/deactivating
 * other options). Each case is one single XJC run over all catalogue schemas (see {@link #CATALOGUE}), except the root package cases.
 */
public final class SnapshotCase {

    /**
     * All catalogue schemas with an own package customisation and without global binding customisations; processed together within one single XJC run.
     *
     * @implNote The schema {@code globalbindings.xsd} is excluded, because global binding customisations apply to all schemas of an XJC run (and would change the code
     *           generated for all other schemas, too). It is covered by {@link #GLOBAL_BINDINGS} cases instead.
     */
    public static final List<String> CATALOGUE = List.of("/xsd/fields.xsd", "/xsd/collections.xsd", "/xsd/inheritance.xsd", "/xsd/nested.xsd", "/xsd/elements.xsd",
                                                         "/xsd/primitives.xsd");

    /**
     * The catalogue schemas combined with the global binding customisations of {@code globalbindings.xsd} (i.e., java.util.Vector as collection type, isSet/unset methods,
     * fixed attributes as constants); processed together within one single XJC run.
     */
    public static final List<String> GLOBAL_BINDINGS = List.of("/xsd/fields.xsd", "/xsd/collections.xsd", "/xsd/inheritance.xsd", "/xsd/nested.xsd", "/xsd/elements.xsd",
                                                               "/xsd/primitives.xsd", "/xsd/globalbindings.xsd");

    /**
     * Collection properties declared by super types (inherited collections); kept apart from {@link #CATALOGUE} to not change all other cases.
     */
    public static final List<String> INHERITED_COLLECTIONS = List.of("/xsd/inheritedcollections.xsd");

    /**
     * Global elements with an own element class (global binding customisation {@code generateElementClass="true"}), i.e., element outlines.
     */
    public static final List<String> ELEMENT_CLASSES = List.of("/xsd/elementclasses.xsd");

    /**
     * Indexed properties, i.e., arrays instead of lists (global binding customisation {@code collectionType="indexed"}).
     */
    public static final List<String> INDEXED = List.of("/xsd/indexed.xsd");

    /**
     * Special cases of the outline analysis (simple content value, class named "Builder"); kept apart from {@link #CATALOGUE} to not change all other cases.
     */
    public static final List<String> SPECIAL_CASES = List.of("/xsd/specialcases.xsd");

    /**
     * The simple binding mode (global binding customisation {@code <xjc:simple/>}, needs the XJC argument {@code -extension}), i.e., pluralised collection properties and
     * classes renamed after their only global element.
     */
    public static final List<String> SIMPLE = List.of("/xsd/simple.xsd");

    /**
     * All kinds of {@code xs:choice}; kept apart from {@link #CATALOGUE} to not change all other cases.
     */
    public static final List<String> CHOICES = List.of("/xsd/choices.xsd");

    /**
     * Attribute wildcards ({@code xs:anyAttribute}); kept apart from {@link #CATALOGUE} to not change all other cases.
     */
    public static final List<String> ANY_ATTRIBUTE = List.of("/xsd/anyattribute.xsd");

    private static final List<String> ROOT_PACKAGE = List.of("/xsd/rootpackage.xsd");

    private static final String BOILERPLATE = "-informaticum-xjc-boilerplate";

    private static final String CONSTRUCTION = "-informaticum-xjc-construction";

    private static final String PROPERTIES = "-informaticum-xjc-properties";

    private static final String REUSE = "-informaticum-xjc-reuse";

    private static final String TRACE = "-informaticum-xjc-trace";

    private static final List<String> GENERAL_OPTIONS = List.of("-general-initialise-collections", "-general-unmodifiable-collections", "-general-defensive-copies",
                                                                "-general-pecs-parameters");

    private static final List<String> BOILERPLATE_OPTIONS = List.of("-boilerplate-equals", "-boilerplate-hashCode", "-boilerplate-toString");

    private static final List<String> PROPERTIES_OPTIONS = List.of("-properties-private-fields", "-properties-final-fields", "-properties-adopt-getters",
                                                                   "-properties-optional-getters", "-properties-optional-ordefault", "-properties-final-getters",
                                                                   "-properties-schema-documentation",
                                                                   "-properties-binary-views", "-properties-choice-enums", "-properties-collection-setters",
                                                                   "-properties-adopt-setters", "-properties-final-setters",
                                                                   "-properties-binary-assignments", "-properties-remove-setters");

    private static final List<String> CONSTRUCTION_OPTIONS = List.of("-construction-default-constructor", "-construction-hide-default-constructor",
                                                                     "-construction-basic-constructor", "-construction-values-constructor",
                                                                     "-construction-copy-constructor", "-construction-clone", "-construction-builder",
                                                                     "-construction-instance-withers", "-construction-additional-builder-withers",
                                                                     "-construction-binary-builder-withers", "-construction-additional-instance-withers",
                                                                     "-construction-binary-instance-withers", "-construction-choice-checks",
                                                                     "-construction-choice-factories", "-construction-hide-default-factories", "-construction-remove-default-factories");

    /**
     * Known option combinations that make the generated code of a case uncompilable and that are documented as incompatible (e.g., {@code clone()} with final fields):
     * case name to the exact set of locale-independent {@code javac} diagnostic codes, each prefixed by a short label of the according combination. When such a
     * combination becomes supported, the according entries must be removed (and the case must compile).
     */
    public static final Map<String, Set<String>> KNOWN_COMPILE_FAILURES = Map.ofEntries(
        entry("all-plugins",                            Set.of("final-collection-fields/clone-of-final-fields compiler.err.cant.assign.val.to.var")),
        entry("rootpackage-all-plugins",                Set.of("final-collection-fields/clone-of-final-fields compiler.err.cant.assign.val.to.var")),
        entry("inheritedcollections-all-plugins",       Set.of("final-collection-fields/clone-of-final-fields compiler.err.cant.assign.val.to.var")),
        entry("elementclasses-all-plugins",             Set.of("final-collection-fields/clone-of-final-fields compiler.err.cant.assign.val.to.var")),
        entry("globalbindings-all-plugins",             Set.of("final-collection-fields/clone-of-final-fields compiler.err.cant.assign.val.to.var")),
        entry("indexed-all-plugins",                    Set.of("final-collection-fields/clone-of-final-fields compiler.err.cant.assign.val.to.var")),
        entry("simple-all-plugins",                     Set.of("final-collection-fields/clone-of-final-fields compiler.err.cant.assign.val.to.var")),
        entry("properties-final-fields",                Set.of("final-collection-fields compiler.err.var.not.initialized.in.default.constructor", "final-collection-fields compiler.err.cant.assign.val.to.var")),
        entry("globalbindings-properties-final-fields", Set.of("final-collection-fields compiler.err.cant.assign.val.to.var")),
        entry("properties-all-but-remove-setters",      Set.of("final-collection-fields compiler.err.cant.assign.val.to.var")),
        entry("choices-all-plugins",                    Set.of("final-collection-fields/clone-of-final-fields compiler.err.cant.assign.val.to.var")),
        entry("specialcases-all-plugins",               Set.of("clone-of-final-fields compiler.err.cant.assign.val.to.var")));

    /**
     * All golden-master test cases.
     */
    public static final List<SnapshotCase> ALL;

    static {
        final var cases = new ArrayList<SnapshotCase>();
        // plain XJC, for reference
        cases.add(new SnapshotCase("baseline", CATALOGUE));
        // trace and reuse plug-ins
        cases.add(new SnapshotCase("trace", CATALOGUE, TRACE));
        cases.add(new SnapshotCase("reuse", CATALOGUE, REUSE));
        cases.add(new SnapshotCase("reuse-qnames", CATALOGUE, REUSE, "-reuse-qnames"));
        // boilerplate plug-in: activation only, each option on its own, all options
        cases.add(new SnapshotCase("boilerplate", CATALOGUE, BOILERPLATE));
        BOILERPLATE_OPTIONS.forEach(o -> cases.add(new SnapshotCase(name(o), CATALOGUE, BOILERPLATE, o)));
        cases.add(new SnapshotCase("boilerplate-all", CATALOGUE, concat(BOILERPLATE, BOILERPLATE_OPTIONS)));
        cases.add(new SnapshotCase("boilerplate-toString-abbreviate", List.of("/xsd/binaries.xsd", "/xsd/references.xsd", "/xsd/anyattribute.xsd"), BOILERPLATE,
                                   "-boilerplate-toString-abbreviate-texts", "20", "10", "5", "-boilerplate-toString-abbreviate-elements", "7", "3", "2"));
        // properties plug-in: activation only, each option on its own, each general option, relevant combinations, all options
        cases.add(new SnapshotCase("properties", CATALOGUE, PROPERTIES));
        PROPERTIES_OPTIONS.forEach(o -> cases.add(new SnapshotCase(name(o), CATALOGUE, PROPERTIES, o)));
        GENERAL_OPTIONS.forEach(o -> cases.add(new SnapshotCase("properties" + o, CATALOGUE, PROPERTIES, o)));
        // collection getter refactorings: adopted/optional getters combined with each general option
        GENERAL_OPTIONS.forEach(o -> cases.add(new SnapshotCase("properties-adopt-getters" + o, CATALOGUE, PROPERTIES, "-properties-adopt-getters", o)));
        GENERAL_OPTIONS.forEach(o -> cases.add(new SnapshotCase("properties-optional-getters" + o, CATALOGUE, PROPERTIES, "-properties-optional-getters", o)));
        // setter refactoring: adopted setters combined with each general option
        GENERAL_OPTIONS.forEach(o -> cases.add(new SnapshotCase("properties-adopt-setters" + o, CATALOGUE, PROPERTIES, "-properties-adopt-setters", o)));
        cases.add(new SnapshotCase("properties-optional-getters-ordefault", CATALOGUE, PROPERTIES, "-properties-optional-getters", "-properties-optional-ordefault"));
        cases.add(new SnapshotCase("properties-optional-getters-ordefault-general-unmodifiable-collections", CATALOGUE, PROPERTIES, "-properties-optional-getters",
                                   "-properties-optional-ordefault", "-general-unmodifiable-collections"));
        cases.add(new SnapshotCase("properties-remove-setters-vs-setter-options", CATALOGUE, PROPERTIES, "-properties-remove-setters", "-properties-final-setters",
                                   "-properties-collection-setters", "-properties-adopt-setters", "-properties-binary-assignments",
                                   "-general-defensive-copies"));
        cases.add(new SnapshotCase("properties-collection-setters-general-all", CATALOGUE, concat(PROPERTIES, List.of("-properties-collection-setters"), GENERAL_OPTIONS)));
        cases.add(new SnapshotCase("properties-all-but-remove-setters", CATALOGUE,
                                   concat(PROPERTIES, PROPERTIES_OPTIONS.stream().filter(o -> !o.equals("-properties-remove-setters")).collect(toList()), GENERAL_OPTIONS)));
        // construction plug-in: activation only, each option on its own, each general option, relevant combinations, all options
        cases.add(new SnapshotCase("construction", CATALOGUE, CONSTRUCTION));
        CONSTRUCTION_OPTIONS.forEach(o -> cases.add(new SnapshotCase(name(o), CATALOGUE, CONSTRUCTION, o)));
        GENERAL_OPTIONS.forEach(o -> cases.add(new SnapshotCase("construction" + o, CATALOGUE, CONSTRUCTION, "-construction-values-constructor",
                                                                "-construction-copy-constructor", "-construction-builder", o)));
        cases.add(new SnapshotCase("construction-builder-withers", CATALOGUE, CONSTRUCTION, "-construction-builder", "-construction-instance-withers",
                                   "-construction-additional-instance-withers"));
        // hiding of the default constructor/factory, with the different alternatives (according Javadoc)
        cases.add(new SnapshotCase("construction-hide-defaults-with-values-constructor", CATALOGUE, CONSTRUCTION, "-construction-hide-default-constructor",
                                   "-construction-hide-default-factories", "-construction-values-constructor"));
        cases.add(new SnapshotCase("construction-hide-defaults-with-builder", CATALOGUE, CONSTRUCTION, "-construction-hide-default-constructor",
                                   "-construction-hide-default-factories", "-construction-builder"));
        cases.add(new SnapshotCase("construction-hide-defaults-with-values-constructor-and-builder", CATALOGUE, CONSTRUCTION, "-construction-hide-default-constructor",
                                   "-construction-hide-default-factories", "-construction-values-constructor", "-construction-builder"));
        cases.add(new SnapshotCase("construction-remove-vs-hide-default-factories", CATALOGUE, CONSTRUCTION, "-construction-remove-default-factories",
                                   "-construction-hide-default-factories"));
        cases.add(new SnapshotCase("construction-all", CATALOGUE, concat(CONSTRUCTION, CONSTRUCTION_OPTIONS.stream().filter(o -> !o.equals("-construction-hide-default-factories"))
                                                                                                          .collect(toList()), GENERAL_OPTIONS)));
        // adopted @Generated annotation (cadger arguments of all informaticum's plug-ins)
        cases.add(new SnapshotCase("mark-generated", CATALOGUE, "-mark-generated", BOILERPLATE, "-boilerplate-toString"));
        cases.add(new SnapshotCase("mark-generated-noDate", CATALOGUE, "-mark-generated", "-noDate", BOILERPLATE, "-boilerplate-toString"));
        cases.add(new SnapshotCase("mark-generated-Xann", CATALOGUE, "-mark-generated", "-noDate", "-Xann", "javax.annotation.processing.Generated", BOILERPLATE,
                                   "-boilerplate-toString"));
        // XJC's own "-mark-generated" plug-in running after the informaticum's plug-ins: these plug-ins do not annotate at all
        cases.add(new SnapshotCase("mark-generated-after-plugins", CATALOGUE, BOILERPLATE, "-boilerplate-toString", "-mark-generated", "-noDate"));
        // all plug-ins together
        cases.add(new SnapshotCase("all-plugins", CATALOGUE, allPluginsAllOptions()));
        // global binding customisations (isSet/unset methods: see PrimitiveSetterOfWrapperFieldTest)
        cases.add(new SnapshotCase("globalbindings-baseline", GLOBAL_BINDINGS));
        cases.add(new SnapshotCase("globalbindings-boilerplate-all", GLOBAL_BINDINGS, concat(BOILERPLATE, BOILERPLATE_OPTIONS)));
        PROPERTIES_OPTIONS.forEach(o -> cases.add(new SnapshotCase("globalbindings-" + name(o), GLOBAL_BINDINGS, PROPERTIES, o)));
        cases.add(new SnapshotCase("globalbindings-construction-all", GLOBAL_BINDINGS, concat(CONSTRUCTION, CONSTRUCTION_OPTIONS.stream()
                                                                                                                         .filter(o -> !o.equals("-construction-hide-default-factories"))
                                                                                                                         .collect(toList()), GENERAL_OPTIONS)));
        cases.add(new SnapshotCase("globalbindings-all-plugins", GLOBAL_BINDINGS, allPluginsAllOptions()));
        // inherited collection properties
        cases.add(new SnapshotCase("inheritedcollections-baseline", INHERITED_COLLECTIONS));
        cases.add(new SnapshotCase("inheritedcollections-construction-builder-withers", INHERITED_COLLECTIONS, CONSTRUCTION, "-construction-builder",
                                   "-construction-instance-withers", "-construction-additional-instance-withers"));
        cases.add(new SnapshotCase("inheritedcollections-all-plugins", INHERITED_COLLECTIONS, allPluginsAllOptions()));
        // element classes (element outlines)
        cases.add(new SnapshotCase("elementclasses-baseline", ELEMENT_CLASSES));
        cases.add(new SnapshotCase("elementclasses-all-plugins", ELEMENT_CLASSES, allPluginsAllOptions()));
        // indexed properties (arrays)
        cases.add(new SnapshotCase("indexed-baseline", INDEXED));
        cases.add(new SnapshotCase("indexed-boilerplate-all", INDEXED, concat(BOILERPLATE, BOILERPLATE_OPTIONS)));
        cases.add(new SnapshotCase("indexed-all-plugins", INDEXED, allPluginsAllOptions()));
        // special cases of the outline analysis
        cases.add(new SnapshotCase("specialcases-baseline", SPECIAL_CASES));
        cases.add(new SnapshotCase("specialcases-all-plugins", SPECIAL_CASES, allPluginsAllOptions()));
        // simple binding mode
        cases.add(new SnapshotCase("simple-baseline", SIMPLE, "-extension"));
        cases.add(new SnapshotCase("simple-all-plugins", SIMPLE, concat("-extension", allPluginsAllOptions())));
        // choices
        cases.add(new SnapshotCase("choices-baseline", CHOICES));
        cases.add(new SnapshotCase("choices-properties-choice-enums", CHOICES, PROPERTIES, "-properties-choice-enums"));
        cases.add(new SnapshotCase("choices-construction-choice-checks", CHOICES, CONSTRUCTION, "-construction-choice-checks", "-construction-copy-constructor",
                                   "-construction-instance-withers", "-construction-additional-instance-withers", "-construction-binary-instance-withers"));
        cases.add(new SnapshotCase("choices-construction-choice-factories", CHOICES, CONSTRUCTION, "-construction-choice-factories"));
        cases.add(new SnapshotCase("choices-all-plugins", CHOICES, allPluginsAllOptions()));
        // schema documentation
        cases.add(new SnapshotCase("documented-properties-schema-documentation", List.of("/xsd/documented.xsd"), PROPERTIES, "-properties-schema-documentation"));
        // attribute wildcards
        cases.add(new SnapshotCase("anyattribute-baseline", ANY_ATTRIBUTE));
        cases.add(new SnapshotCase("anyattribute-boilerplate-all", ANY_ATTRIBUTE, concat(BOILERPLATE, BOILERPLATE_OPTIONS)));
        cases.add(new SnapshotCase("anyattribute-construction-copies", ANY_ATTRIBUTE, CONSTRUCTION, "-construction-copy-constructor", "-construction-clone",
                                   "-construction-instance-withers"));
        // root package (namespace-less schema)
        cases.add(new SnapshotCase("rootpackage-baseline", ROOT_PACKAGE, "-p", ""));
        cases.add(new SnapshotCase("rootpackage-all-plugins", ROOT_PACKAGE, concat("-p", List.of(""), allPluginsAllOptions())));
        ALL = unmodifiableList(cases);
    }

    private final String name;

    private final List<String> schemas;

    private final List<String> arguments;

    private SnapshotCase(final String name, final List<String> schemas, final String... arguments) {
        this(name, schemas, List.of(arguments));
    }

    private SnapshotCase(final String name, final List<String> schemas, final List<String> arguments) {
        this.name = name;
        this.schemas = schemas;
        this.arguments = arguments;
    }

    private static String name(final String option) {
        return option.substring(1);
    }

    @SafeVarargs
    @SuppressWarnings("varargs")
    private static List<String> concat(final String first, final List<String>... others) {
        return Stream.concat(Stream.of(first), Stream.of(others).flatMap(List::stream)).collect(toList());
    }

    private static List<String> allPluginsAllOptions() {
        return concat("-mark-generated", List.of("-noDate", TRACE, REUSE, "-reuse-qnames", BOILERPLATE), BOILERPLATE_OPTIONS, List.of(PROPERTIES),
                      PROPERTIES_OPTIONS.stream().filter(o -> !o.equals("-properties-remove-setters")).collect(toList()), List.of(CONSTRUCTION),
                      CONSTRUCTION_OPTIONS.stream().filter(o -> !o.equals("-construction-hide-default-factories")).collect(toList()), GENERAL_OPTIONS);
    }

    /**
     * @return the name of this case, also the name of its snapshot file
     */
    public String name() {
        return this.name;
    }

    /**
     * @return the schemas of this case
     */
    public List<String> schemas() {
        return this.schemas;
    }

    /**
     * @return the XJC arguments of this case
     */
    public List<String> arguments() {
        return this.arguments;
    }

    /**
     * @return the result of running XJC for this case
     */
    public XjcRunner.XjcResult run() {
        return XjcRunner.forSchemas(this.schemas.toArray(String[]::new)).args(this.arguments.toArray(String[]::new)).run();
    }

    @Override
    public String toString() {
        return this.name;
    }

}
