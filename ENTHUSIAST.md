# xjc-plugins for Enthusiasts

This document is for those who want to write their own `xjc` plugins and to reuse the API of this project for that purpose.
How to use the ready-made plugins is described in the [README](README.md).

* [Setup](#setup)
* [A First Plugin](#a-first-plugin)
* [Life Cycle](#life-cycle)
* [Options](#options)
* [Execution Order](#execution-order)
* [Warnings and Errors](#warnings-and-errors)
* [Localised Texts](#localised-texts)
* [The Reusable API](#the-reusable-api)
* [A Plugin Using the API](#a-plugin-using-the-api)

## Setup

An own plugin is a Maven project of its own (or any other JAR) with these dependencies:

```xml
<dependencies>
  <dependency>
    <groupId>de.informaticum.xjc</groupId>
    <artifactId>xjc-plugins-jakarta${current-jakarta-version}</artifactId>
    <version>${current-project-version}</version>
  </dependency>
  <dependency>
    <groupId>org.glassfish.jaxb</groupId>
    <artifactId>jaxb-xjc</artifactId>
    <version>${jaxb-version}</version>
    <scope>provided</scope>
  </dependency>
</dependencies>
```

Replace `${current-jakarta-version}` by the Jakarta EE version you develop for (see [Artifacts per Jakarta EE Version](README.md#artifacts-per-jakarta-ee-version)).
`jaxb-xjc` is `provided`, since `xjc` itself brings it along at runtime. Use the version this project is built with (see `version.jaxb-xjc` in the [pom.xml](pom.xml)).

`xjc` finds plugins by the file `META-INF/services/com.sun.tools.xjc.Plugin` within the JAR. It contains the full name of each plugin class, one per line; each class needs a public constructor without parameters:

```
com.example.xjc.ExamplePlugin
com.example.xjc.CompletenessPlugin
```

Finally, put the JAR into the classpath of `xjc`, next to `xjc-plugins` and SLF4J.

## A First Plugin

The class `de.informaticum.xjc.api.BasePlugin` handles the arguments, the help text, the errors, and the iteration over all classes. So, the plugin itself only contains what is specific:

```java
package com.example.xjc;

import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.List;
import java.util.Map.Entry;
import com.sun.tools.xjc.outline.ClassOutline;
import de.informaticum.xjc.api.BasePlugin;
import de.informaticum.xjc.api.CommandLineArgument;
import de.informaticum.xjc.api.XjcOption;

public final class ExamplePlugin
extends BasePlugin {

    // an instance field, never a static one, since the option holds its activation state
    private final CommandLineArgument optionDeprecateClasses = new CommandLineArgument("example-deprecate-classes", "Marks each generated class as deprecated. Default: false");

    @Override
    public Entry<String, String> getOptionEntry() {
        return new SimpleImmutableEntry<>("example", "Demonstrates an own XJC plug-in.");
    }

    @Override
    public List<XjcOption> getPluginArguments() {
        return List.of(this.optionDeprecateClasses);
    }

    @Override
    protected boolean runClass(final ClassOutline clazz) {
        this.optionDeprecateClasses.doOnActivation(this::deprecate, clazz);
        return true;
    }

    private void deprecate(final ClassOutline clazz) {
        clazz.getImplClass().annotate(Deprecated.class);
    }

}
```

The arguments `-example -example-deprecate-classes` activate the plugin and its option. The result is:

```java
@Deprecated
public class Person {
```

Without `-example-deprecate-classes`, the plugin does nothing, and `xjc` reports this as a warning. Both arguments are listed by `xjc -help`.

## Life Cycle

`BasePlugin` calls the following methods for each `xjc` run. All of them do nothing by default, except for the warning mentioned above; override only those you need.

| Step | Method | Called for |
|---|---|---|
| 1 | `postProcessModel(Model, ErrorHandler)` | the model, before `xjc` generates any code (call `super`, as it reports the warning) |
| 2 | `prepareRun()` | the run, before any code is modified |
| 3 | `runPackage(PackageOutline)`, `runObjectFactory(JDefinedClass)` | each package and its object factory |
| 4 | `runClass(ClassOutline)` | each class; a super-class always precedes its sub-classes |
| 5 | `runEnum(EnumOutline)` | each enum |
| 6 | `runElement(ElementOutline)` | each global element with a class of its own |
| 7 | `runElementInfo(CElementInfo)` | each global element without such a class |

During the steps 2 to 7, `outline()`, `options()`, and `errorHandler()` return the objects of the current run.

`xjc` creates an instance of the plugin per run. Several runs may share one JVM, so never keep any state in static fields.

## Options

An option is a `CommandLineArgument`, held by an instance field and returned by `getPluginArguments()`.

* **Execute:** `doOnActivation(...)` runs an action only if the option is activated. `getOnActivation(...)` additionally returns its result as an `Optional`.
* **Parameters:** `new CommandLineArgument("example-limit", "...", "max")` requires a value following the option; `getParameterValues()` returns it.
* **Dependencies:** `this.optionA.activates(this.optionB)` within `prepareRun()` activates `optionB` whenever `optionA` is activated; `deactivates(...)` does the opposite. `isRequested()` tells whether the user has given the option explicitly.
* **Whether or how:** If some options only decide *how* the code is generated, override `getGeneratingArguments()` to return the others. The warning on a plugin without any effect is based on them.
* **Shared options:** If several plugins have an option of the same name, `getSharedArguments()` hands it over to all of them. Otherwise, only the first plugin gets it.

The names of the plugin and of all options must be unique among all plugins.

## Execution Order

`xjc` runs the plugins in the order of their arguments. If a plugin relies on the code of another one, override `getExecutionPosition()`: All plugins with a position are sorted by it, the lower ones first; the others keep their place. The plugins of this project have these positions:

| Position | Plugin |
|---|---|
| 100 | `-informaticum-xjc-trace` |
| 200 | `-informaticum-xjc-reuse` |
| 300 | `-informaticum-xjc-boilerplate` |
| 400 | `-informaticum-xjc-construction` |
| 500 | `-informaticum-xjc-properties` |

For example, a plugin that needs the getters to be complete uses `OptionalInt.of(600)`.

## Warnings and Errors

* **Warning:** `this.errorHandler().warning(new SAXParseException("...", null))`
* **Error:** `this.errorHandler().error(new SAXParseException("...", null))`; the remaining code is still visited, but `xjc` fails in the end.
* **Abort:** Any exception thrown aborts the run and is reported as a fatal error.

The `run...` methods return `boolean` by convention of `xjc`, but `xjc` ignores this value. So returning `false` is not enough: report the error.

Use SLF4J for log messages.

## Localised Texts

An enum implementing `de.informaticum.xjc.api.ResourceBundleEntry` gives access to translatable texts. Its package is named `....i18n`, and the according `.properties` file is located within the parallel package `....l10n`:

```java
package com.example.xjc.i18n;

import static de.informaticum.xjc.api.ResourceBundleEntry.defaultLocalisedBundleFor;
import java.util.ResourceBundle;
import de.informaticum.xjc.api.ResourceBundleEntry;

public enum CompletenessMessages
implements ResourceBundleEntry {

    OPTION_DESCRIPTION, COMPLETE_DESCRIPTION, COMPLETE_JAVADOC, COMPLETE_COMMENT;

    private static final ResourceBundle RB = defaultLocalisedBundleFor(CompletenessMessages.class);

    @Override
    public ResourceBundle bundle() {
        return RB;
    }

}
```

```properties
OPTION_DESCRIPTION=Tells whether an instance is complete.
COMPLETE_DESCRIPTION=Generates a method ''isComplete()'' for each class. Default: false
COMPLETE_JAVADOC=<p>Tells whether each required field of this instance has a value.</p>
COMPLETE_COMMENT=This method has been generated by {0}.
```

`text()` returns a text, `format(...)` additionally inserts values. The texts are patterns of `java.text.MessageFormat`, so apostrophes must be doubled.

## The Reusable API

| Class | Purpose |
|---|---|
| `api.BasePlugin` | base of each plugin (see above) |
| `plugins.AdoptAnnotationsPlugin` | a `BasePlugin` that marks generated code by `@Generated`, exactly if `xjc` does so (`-mark-generated`, `-noDate`, `-Xann`) |
| `plugins.AssignmentPlugin` | an `AdoptAnnotationsPlugin` that generates assignments according to the `-general-*` options (defensive copies, unmodifiable and initialised collections) |
| `util.OutlineAnalysis` | questions about classes and properties: `generatedPropertiesOf`, `generatedGettersOf`, `generatedSettersOf`, `isRequired`, `isOptional`, `guessBuilderName`, `getMethod`, ... |
| `util.CodeModelAnalysis` | questions about types and expressions: `isCollectionType`, `isOptionalType`, `cloneExpressionFor`, `copyFactoryFor`, `$this`, `$super`, `$null`, ... |
| `util.CodeRetrofit` | subsequent changes of generated code: `eraseBody`, `eraseJavadoc`, `javadocSection`, `copyAnnotation`, `relayThrows`, ... |
| `util.ChoiceAnalysis` | the alternatives of an `xs:choice`: `choicesOf`, `choiceOf` |
| `util.IterationUtil` | streams and lists of any iterable: `streamOf`, `listOf` |
| `util.Assertions` | assertions with a speaking message: `assertTrue`, `assertPresent`, `assertOptional`, ... |

All packages start with `de.informaticum.xjc`. The details are described by the Javadoc.

Variables of the generated code start with `$` within this project (e.g., `$Class`), so they are easy to tell apart from those of the plugin itself.

## A Plugin Using the API

This plugin adds a method `isComplete()` to each class, which tells whether all required fields have a value. It makes use of the property analysis, the localised texts from above, the execution order, and the `@Generated` annotation:

```java
package com.example.xjc;

import static com.example.xjc.i18n.CompletenessMessages.COMPLETE_COMMENT;
import static com.example.xjc.i18n.CompletenessMessages.COMPLETE_DESCRIPTION;
import static com.example.xjc.i18n.CompletenessMessages.COMPLETE_JAVADOC;
import static com.example.xjc.i18n.CompletenessMessages.OPTION_DESCRIPTION;
import static com.sun.codemodel.JExpr.TRUE;
import static com.sun.codemodel.JMod.PUBLIC;
import static de.informaticum.xjc.util.CodeModelAnalysis.$null;
import static de.informaticum.xjc.util.CodeModelAnalysis.$super;
import static de.informaticum.xjc.util.CodeModelAnalysis.$this;
import static de.informaticum.xjc.util.CodeRetrofit.javadocSection;
import static de.informaticum.xjc.util.OutlineAnalysis.generatedPropertiesOf;
import static de.informaticum.xjc.util.OutlineAnalysis.isRequired;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.List;
import java.util.Map.Entry;
import java.util.OptionalInt;
import java.util.stream.Stream;
import com.sun.codemodel.JExpression;
import com.sun.tools.xjc.outline.ClassOutline;
import de.informaticum.xjc.api.CommandLineArgument;
import de.informaticum.xjc.api.XjcOption;
import de.informaticum.xjc.plugins.AdoptAnnotationsPlugin;

public final class CompletenessPlugin
extends AdoptAnnotationsPlugin {

    private static final String IS_COMPLETE = "isComplete";

    private final CommandLineArgument optionMethod = new CommandLineArgument("completeness-method", COMPLETE_DESCRIPTION.text());

    @Override
    public Entry<String, String> getOptionEntry() {
        return new SimpleImmutableEntry<>("completeness", OPTION_DESCRIPTION.text());
    }

    @Override
    public List<XjcOption> getPluginArguments() {
        return List.of(this.optionMethod);
    }

    @Override
    protected OptionalInt getExecutionPosition() {
        return OptionalInt.of(350); // between the boilerplate plug-in and the construction plug-in
    }

    @Override
    protected boolean runClass(final ClassOutline clazz) {
        this.optionMethod.doOnActivation(this::generateIsComplete, clazz);
        return true;
    }

    private void generateIsComplete(final ClassOutline clazz) {
        final var $Class = clazz.getImplClass();
        final var $isComplete = $Class.method(PUBLIC, $Class.owner().BOOLEAN, IS_COMPLETE);
        final Stream<JExpression> $inherited = clazz.getSuperClass() == null ? Stream.empty() : Stream.of($super.invoke(IS_COMPLETE));
        final Stream<JExpression> $checks = generatedPropertiesOf(clazz).entrySet().stream()
                                                                        .filter(property -> isRequired(property.getKey()) && !property.getValue().type().isPrimitive())
                                                                        .map(property -> $this.ref(property.getValue()).ne($null));
        $isComplete.body()._return(Stream.concat($inherited, $checks).reduce(JExpression::cand).orElse(TRUE));
        javadocSection($isComplete).append(COMPLETE_JAVADOC.text());
        this.appendGeneratedAnnotation($Class, $isComplete, COMPLETE_COMMENT.format(CompletenessPlugin.class.getName()));
    }

}
```

The arguments `-completeness -completeness-method` generate for the [example schema of the README](README.md#example-schema):

```java
    /**
     * <p>Tells whether each required field of this instance has a value.</p>
     * 
     */
    public boolean isComplete() {
        return (this.name!= null);
    }
```

A sub-class additionally calls `super.isComplete()`.
