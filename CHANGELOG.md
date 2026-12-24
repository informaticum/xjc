# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

The changes of each version are divided into two parts:

* **For Plugin Users** describes the changes for everyone who generates code by the plugins.
* **For Plugin Developers** describes the additional changes for everyone who writes own plugins based on this project.

Changes that may require you to adapt your configuration or your code are marked as **Breaking**.

## [Unreleased]

These changes will be released as version 3.0.0.

### For Plugin Users

#### Added

* `-properties-adopt-setters` stores defensive copies within the setters of `xjc`.
* `-properties-binary-views`, `-properties-binary-assignments`, `-construction-binary-builder-withers`, and `-construction-binary-instance-withers` read and write `byte[]` fields without superfluous copies.
* `-properties-choice-enums`, `-construction-choice-checks`, and `-construction-choice-factories` support `xs:choice`.
* `-properties-schema-documentation` describes the getters by the documentation of the schema (`xs:documentation`), even if it is given at the declaration of an element or attribute. (For Jakarta EE 10 and 11, `xjc` itself already does so; there, the option only adds the documentation of all elements if a property is made of several ones.)
* `-boilerplate-toString-abbreviate-texts <max> <first> <last>` and `-boilerplate-toString-abbreviate-elements <max> <first> <last>` abbreviate long texts resp. large collections and arrays within `#toString()`, e.g., `[abc, def, ghi, ..., uvw, xyz]`.
* `-construction-additional-instance-withers` generates the methods `#withAdditionalXyz(T)` and `#withoutSpecificXyz(T)` of the instance (previously part of `-construction-additional-withers`).
* A plugin that is activated without any of its own options is reported as a warning.
* The README describes each option by an example, recommends combinations of the options, explains the usage without Apache CXF, and is available in German, too.
* The license is part of the binary and the sources JAR.

#### Changed

* **Breaking:** The artifact `xjc-plugins` is replaced by one artifact per Jakarta EE version: `xjc-plugins-jakarta8` (`javax.xml.bind`), `xjc-plugins-jakarta9`, `xjc-plugins-jakarta10`, and `xjc-plugins-jakarta11` (`jakarta.xml.bind`). Choose the one matching your version of Apache CXF resp. JAXB.
* **Breaking:** `-properties-straight-getters` is called `-properties-adopt-getters` now; `xjc` rejects the former name.
* **Breaking:** `-construction-factory-withers` is called `-construction-instance-withers` now; `xjc` rejects the former name.
* **Breaking:** `-construction-additional-withers` is called `-construction-additional-builder-withers` now and only affects the builder; `xjc` rejects the former name. For the according methods of the instance, add `-construction-additional-instance-withers`.
* **Breaking:** The all-values constructor and the builder are `public` only if you ask for them. If another option merely activates them, they are `protected`:
  * If you use `-construction-builder` and call `new Xyz(…)` with all values, add `-construction-values-constructor`.
  * If you use `-construction-instance-withers` and call `#builder()` or `#toBuilder()`, add `-construction-builder`.
* **Breaking:** `-construction-hide-default-constructor` hides the default constructor only if there is another `public` way to an instance.
* **Breaking:** The methods for a single element are named in the singular if `xjc` has pluralised the name of the collection property (e.g., because of `xjc:simple`), i.e., `addItem(Item item)` instead of `addItems(Item items)`. This affects `#addXyz(T)` and `#removeXyz(T)` of the builder as well as `#withAdditionalXyz(T)` and `#withoutSpecificXyz(T)` of the instance.
* **Breaking:** `-general-unmodifiable-collections` activates `-general-defensive-copies`. The fields hold modifiable collections of their own, and only the getters return unmodifiable views.
* **Breaking:** The copy constructor always copies, regardless of `-general-defensive-copies` (as `#clone()` and the builder already did).
* **Breaking:** `-properties-remove-setters` and `-properties-final-setters` affect the `#unsetXyz()` methods, too. (`xjc` generates them due to the global binding customisation `generateIsSetMethod`.)
* **Breaking:** With `-mark-generated`, the default annotation is the same as in `xjc` itself, i.e., `javax.annotation.Generated` for Jakarta EE 8 and `jakarta.annotation.Generated` since Jakarta EE 9. (Previously, it always was `javax.annotation.Generated`.) Use `-Xann <annotation>` to choose another one.
* **Breaking:** If `-mark-generated` runs after the plugins (as with the option `markGenerated` of Apache CXF), the plugins do not annotate their code any longer; `xjc` alone does.
* **Breaking:** The plugins always run in a fixed order (trace, reuse, boilerplate, construction, properties), regardless of the order of the `xjc` arguments.
* `-construction-additional-builder-withers` activates `-construction-builder`. (Without the builder, the option silently had no effect.)
* `-properties-final-getters` makes the `#isSetXyz()` methods `final`, too. (`xjc` generates them due to the global binding customisation `generateIsSetMethod`.)
* `-reuse-qnames` makes the constant `NAME` of each element class `public`, too. (`xjc` generates these classes due to the global binding customisation `generateElementClass`.)
* `#toBuilder()` accepts an incomplete instance, i.e., a missing required value can be completed by the builder or by the according method of the instance. It is `#build()` that checks the result.
* `#hashCode()` is calculated in a simpler way, so its values differ from those of the previous versions.
* The changes of the plugins are described by one single note per class instead of a note per member.
* Update of Apache CXF to 3.6.14 (Jakarta EE 8), 4.0.11 (Jakarta EE 9), 4.1.10 (Jakarta EE 10), and 4.2.5 (Jakarta EE 11).

#### Removed

* AssertJ is no runtime dependency of the plugins any longer, so there is no need to declare it for the Maven plugin of Apache CXF.

#### Fixed

* **Breaking:** `#equals(Object)` compares `float` and `double` fields in accordance with `#hashCode()`, i.e., `NaN` is equal to itself, and `0.0` is not equal to `-0.0`.
* `#equals(Object)`, `#hashCode()`, and `#toString()` compare and print `JAXBElement` values, DOM elements, and binary data by their content.
* The attributes of `xs:anyAttribute` are considered by copies, by the builder, and by comparisons.
* The JAXB customisations `implClass`, `generateValueClass="false"`, `generateIsSetMethod="true"`, `collectionType`, and indexed properties are supported.
* XSD defaults without a Java representation do not abort the `xjc` run any longer.
* Getters that already return an `Optional` (e.g., because of another plugin) remain as they are and do not abort the `xjc` run any longer.
* An already existing setter does not prevent the collection setters of the remaining fields any longer.
* The state of the options does not leak into subsequent `xjc` runs within the same JVM any longer.
* The note on the changes within the Javadoc is an ordinary paragraph (`<p>`) instead of an `@implNote`, which the `javadoc` tool rejects as an unknown tag.
* Several links within the generated Javadoc were broken.

### For Plugin Developers

#### Added

* `ENTHUSIAST.md` describes how to write own plugins based on this project (in German, too).
* `BasePlugin#getExecutionPosition()` places a plugin within a fixed execution order, regardless of the order of the `xjc` arguments.
* `BasePlugin#getGeneratingArguments()` tells which options decide whether a plugin generates any code. If none of them is given, the activated plugin is reported as a warning.
* `CommandLineArgument#isRequested()` tells whether an option has been given explicitly, instead of being activated by another option.

#### Changed

* **Breaking:** All variants of `XjcOption#doOnActivation(…)` that return a result are called `#getOnActivation(…)`. (Otherwise, the compiler rejects simple lambda expressions as ambiguous.)
* **Breaking:** `BasePlugin#sayHi(Consumer)` is called `#sayHi(Consumer, List)`, since all plugins are introduced by one single banner per build.
* **Breaking:** `InitialisedOutline#reference(String)` returns a `JClass` again. Use `#_reference(String)` to get any `JType`, e.g., a primitive type.
* **Breaking:** Options must be instance fields of their plugin, never `static` ones, since they hold their activation state.
* Building this project requires at least Maven 3.9.0 and exactly Java 11 (for Jakarta EE 8 and 9) resp. Java 17 (for Jakarta EE 10 and 11).

#### Removed

* **Breaking:** AssertJ is no transitive dependency any longer. If your own plugin uses it, declare it yourself.

## [2.0.0] - 2023-10-09

### For Plugin Users

The options of the plugins are the same as in version 1.0.1.

#### Changed

* **Breaking:** Update from Apache CXF 3.5.2 to 4.0.3, i.e., from JAXB 2.3 to JAXB 3.0. The generated code uses the packages `jakarta.xml.bind` instead of `javax.xml.bind`. If you still need `javax.xml.bind`, use `xjc-plugins-jakarta8` (since version 3.0.0); until its release, stay with version 1.0.1.

### For Plugin Developers

#### Added

* `InitialisedOutline#reference(String)` also finds the classes that are currently generated, arrays, and primitive types.
* The new class `IterationUtil`.

#### Changed

* **Breaking:** Own plugins have to be based on JAXB 3.0 (`jakarta.xml.bind`), too.
* **Breaking:** `InitialisedOutline#reference(String)` returns a `JType` instead of a `JClass`.

#### Fixed

* `#getConstructor(…)` and `#getMethod(…)` of `CodeModelAnalysis` and `OutlineAnalysis` also find constructors and methods by parameters of a primitive type given as `Class`.

## [1.0.1] - 2022-06-17

### For Plugin Users

The options of the plugins are the same as in version 1.0.0.

#### Added

* The trace plugin logs the elements of the schema, too.

#### Fixed

* An unexpected situation is reported by its actual message, even if the system property of the lenience mode is not set. (Previously, the evaluation of that property failed itself.)
* The message on the lenience mode names the system property instead of an unresolved placeholder `{}`.

### For Plugin Developers

#### Added

* `BasePlugin#runElement(ElementOutline)` and `#runElementInfo(CElementInfo)` handle the elements of the schema.
* `BasePlugin#sayHi()` and `#sayHi(Consumer)` can be overridden to change the introduction of a plugin.
* Further variants of `#getConstructor(…)` and `#getMethod(…)` in `CodeModelAnalysis` and `OutlineAnalysis`, and `OutlineAnalysis#getMethods(ClassOutline, Predicate)`.

## [1.0.0] - 2022-05-23

First release, based on Apache CXF 3.5.2 (JAXB 2.3, `javax.xml.bind`) and Java 11.

### For Plugin Users

#### Added

* The trace plugin (`-informaticum-xjc-trace`) logs the generated packages, object factories, classes, and enums.
* The reuse plugin (`-informaticum-xjc-reuse`) makes the `QName` constants `public` by `-reuse-qnames`.
* The boilerplate plugin (`-informaticum-xjc-boilerplate`) generates common methods:
  * `-boilerplate-equals`, `-boilerplate-hashCode`, and `-boilerplate-toString`.
* The construction plugin (`-informaticum-xjc-construction`) generates constructors, builders, clones, and factory methods:
  * `-construction-default-constructor`, `-construction-hide-default-constructor`, `-construction-basic-constructor`, `-construction-values-constructor`, and `-construction-copy-constructor` for the constructors,
  * `-construction-clone` for the method `#clone()`,
  * `-construction-builder` for a builder, `-construction-factory-withers` for methods `#withXyz(T)` of the instance, and `-construction-additional-withers` for further methods on collections,
  * `-construction-hide-default-factories` and `-construction-remove-default-factories` for the methods of the object factories.
* The properties plugin (`-informaticum-xjc-properties`) refactors the fields and their getters and setters:
  * `-properties-private-fields` and `-properties-final-fields` for the fields,
  * `-properties-straight-getters`, `-properties-final-getters`, `-properties-optional-getters`, and `-properties-optional-ordefault` for the getters,
  * `-properties-collection-setters`, `-properties-remove-setters`, and `-properties-final-setters` for the setters.
* General options of the construction and the properties plugin decide how values are stored and returned:
  * `-general-initialise-collections`, `-general-defensive-copies`, `-general-unmodifiable-collections`, and `-general-pecs-parameters`.
* The plugins annotate their code in accordance with the `xjc` options `-mark-generated`, `-noDate`, and `-Xann`.

### For Plugin Developers

#### Added

* `BasePlugin` is the base class of own plugins: It handles the options and iterates over all packages, object factories, classes, and enums.
* `CommandLineArgument` represents an option of a plugin, with or without parameters.
* `AdoptAnnotationsPlugin` is a base class for plugins that annotate their code in accordance with `-mark-generated`, `-noDate`, and `-Xann`.
* `CodeModelAnalysis`, `OutlineAnalysis`, and `CodeRetrofit` provide methods to analyse and to modify the generated code.

[unreleased]: https://github.com/informaticum/xjc/compare/2.0.0...HEAD
[2.0.0]: https://github.com/informaticum/xjc/compare/1.0.1...2.0.0
[1.0.1]: https://github.com/informaticum/xjc/compare/1.0.0...1.0.1
[1.0.0]: https://github.com/informaticum/xjc/releases/tag/1.0.0
