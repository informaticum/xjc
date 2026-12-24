# xjc-plugins für Enthusiasten

Dieses Dokument richtet sich an alle, die eigene `xjc`-Plugins schreiben und dafür die API dieses Projekts nachnutzen möchten.
Wie die fertigen Plugins verwendet werden, beschreibt die [README](README.de.md).

* [Einrichtung](#einrichtung)
* [Ein erstes Plugin](#ein-erstes-plugin)
* [Ablauf](#ablauf)
* [Optionen](#optionen)
* [Ausführungsreihenfolge](#ausführungsreihenfolge)
* [Warnungen und Fehler](#warnungen-und-fehler)
* [Übersetzbare Texte](#übersetzbare-texte)
* [Die nachnutzbare API](#die-nachnutzbare-api)
* [Ein Plugin, das die API nutzt](#ein-plugin-das-die-api-nutzt)

## Einrichtung

Ein eigenes Plugin ist ein eigenes Maven-Projekt (oder ein beliebiges anderes JAR) mit diesen Abhängigkeiten:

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

Ersetzen Sie `${current-jakarta-version}` durch die Jakarta-EE-Version, für die Sie entwickeln (siehe [Artefakte je Jakarta-EE-Version](README.de.md#artefakte-je-jakarta-ee-version)).
`jaxb-xjc` ist `provided`, denn zur Laufzeit bringt `xjc` es selbst mit. Verwenden Sie die Version, mit der dieses Projekt gebaut ist (siehe `version.jaxb-xjc` in der [pom.xml](pom.xml)).

`xjc` findet Plugins über die Datei `META-INF/services/com.sun.tools.xjc.Plugin` im JAR. Sie enthält den vollständigen Namen jeder Plugin-Klasse, einen je Zeile; jede Klasse braucht einen öffentlichen Konstruktor ohne Parameter:

```
com.example.xjc.ExamplePlugin
com.example.xjc.CompletenessPlugin
```

Legen Sie das JAR schließlich in den Klassenpfad von `xjc`, neben `xjc-plugins` und SLF4J.

## Ein erstes Plugin

Die Klasse `de.informaticum.xjc.api.BasePlugin` übernimmt die Argumente, den Hilfetext, die Fehlerbehandlung und das Durchlaufen aller Klassen. Das Plugin selbst enthält daher nur noch das Eigentliche:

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

Die Argumente `-example -example-deprecate-classes` aktivieren das Plugin und seine Option. Das Ergebnis ist:

```java
@Deprecated
public class Person {
```

Ohne `-example-deprecate-classes` tut das Plugin nichts, und `xjc` meldet das als Warnung. Beide Argumente zeigt `xjc -help` an.

## Ablauf

`BasePlugin` ruft je `xjc`-Lauf die folgenden Methoden auf. Von sich aus tun sie nichts, abgesehen von der oben genannten Warnung; überschreiben Sie nur, was Sie brauchen.

| Schritt | Methode | Aufruf für |
|---|---|---|
| 1 | `postProcessModel(Model, ErrorHandler)` | das Modell, bevor `xjc` Code erzeugt (`super` aufrufen, da es die Warnung meldet) |
| 2 | `prepareRun()` | den Lauf, bevor Code geändert wird |
| 3 | `runPackage(PackageOutline)`, `runObjectFactory(JDefinedClass)` | jedes Package und seine Object-Factory |
| 4 | `runClass(ClassOutline)` | jede Klasse; eine Oberklasse kommt immer vor ihren Unterklassen |
| 5 | `runEnum(EnumOutline)` | jedes Enum |
| 6 | `runElement(ElementOutline)` | jedes globale Element mit eigener Klasse |
| 7 | `runElementInfo(CElementInfo)` | jedes globale Element ohne eigene Klasse |

Während der Schritte 2 bis 7 liefern `outline()`, `options()` und `errorHandler()` die Objekte des aktuellen Laufs.

`xjc` legt je Lauf eine Instanz des Plugins an. Mehrere Läufe können sich eine JVM teilen, halten Sie also nie einen Zustand in statischen Feldern.

## Optionen

Eine Option ist ein `CommandLineArgument`, das in einem Instanzfeld steht und von `getPluginArguments()` geliefert wird.

* **Ausführen:** `doOnActivation(...)` führt eine Aktion nur aus, wenn die Option aktiviert ist. `getOnActivation(...)` liefert zusätzlich deren Ergebnis als `Optional`.
* **Parameter:** `new CommandLineArgument("example-limit", "...", "max")` verlangt einen Wert hinter der Option; `getParameterValues()` liefert ihn.
* **Abhängigkeiten:** `this.optionA.activates(this.optionB)` in `prepareRun()` aktiviert `optionB` immer dann, wenn `optionA` aktiviert ist; `deactivates(...)` bewirkt das Gegenteil. `isRequested()` verrät, ob der Benutzer die Option ausdrücklich angegeben hat.
* **Ob oder wie:** Bestimmen manche Optionen nur, *wie* der Code erzeugt wird, überschreiben Sie `getGeneratingArguments()` so, dass es die übrigen liefert. Darauf beruht die Warnung vor einem wirkungslosen Plugin.
* **Gemeinsame Optionen:** Haben mehrere Plugins eine Option gleichen Namens, reicht `getSharedArguments()` sie an alle weiter. Sonst erhält sie nur das erste Plugin.

Die Namen des Plugins und aller Optionen müssen über alle Plugins hinweg eindeutig sein.

## Ausführungsreihenfolge

`xjc` führt die Plugins in der Reihenfolge ihrer Argumente aus. Baut ein Plugin auf dem Code eines anderen auf, überschreiben Sie `getExecutionPosition()`: Alle Plugins mit einer Position werden danach sortiert, niedrige zuerst; die übrigen behalten ihren Platz. Die Plugins dieses Projekts haben diese Positionen:

| Position | Plugin |
|---|---|
| 100 | `-informaticum-xjc-trace` |
| 200 | `-informaticum-xjc-reuse` |
| 300 | `-informaticum-xjc-boilerplate` |
| 400 | `-informaticum-xjc-construction` |
| 500 | `-informaticum-xjc-properties` |

Ein Plugin, das zum Beispiel die fertigen Getter braucht, verwendet also `OptionalInt.of(600)`.

## Warnungen und Fehler

* **Warnung:** `this.errorHandler().warning(new SAXParseException("...", null))`
* **Fehler:** `this.errorHandler().error(new SAXParseException("...", null))`; der übrige Code wird noch durchlaufen, am Ende scheitert `xjc` aber.
* **Abbruch:** Jede geworfene Exception bricht den Lauf ab und wird als schwerer Fehler gemeldet.

Die `run...`-Methoden liefern nach der Konvention von `xjc` ein `boolean`, `xjc` ignoriert diesen Wert aber. `false` zurückzugeben genügt also nicht: Melden Sie den Fehler.

Verwenden Sie SLF4J für Log-Meldungen.

## Übersetzbare Texte

Ein Enum, das `de.informaticum.xjc.api.ResourceBundleEntry` implementiert, macht übersetzbare Texte zugänglich. Sein Paket heißt `....i18n`, die zugehörige `.properties`-Datei liegt im parallelen Paket `....l10n`:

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

`text()` liefert einen Text, `format(...)` setzt zusätzlich Werte ein. Die Texte sind Muster von `java.text.MessageFormat`, Apostrophe müssen daher verdoppelt werden.

## Die nachnutzbare API

| Klasse | Zweck |
|---|---|
| `api.BasePlugin` | Grundlage jedes Plugins (siehe oben) |
| `plugins.AdoptAnnotationsPlugin` | ein `BasePlugin`, das erzeugten Code genau dann mit `@Generated` markiert, wenn `xjc` es tut (`-mark-generated`, `-noDate`, `-Xann`) |
| `plugins.AssignmentPlugin` | ein `AdoptAnnotationsPlugin`, das Zuweisungen gemäß den `-general-*`-Optionen erzeugt (defensive Kopien, unveränderliche und initialisierte Collections) |
| `util.OutlineAnalysis` | Fragen zu Klassen und Properties: `generatedPropertiesOf`, `generatedGettersOf`, `generatedSettersOf`, `isRequired`, `isOptional`, `guessBuilderName`, `getMethod`, ... |
| `util.CodeModelAnalysis` | Fragen zu Typen und Ausdrücken: `isCollectionType`, `isOptionalType`, `cloneExpressionFor`, `copyFactoryFor`, `$this`, `$super`, `$null`, ... |
| `util.CodeRetrofit` | nachträgliche Änderungen an erzeugtem Code: `eraseBody`, `eraseJavadoc`, `javadocSection`, `copyAnnotation`, `relayThrows`, ... |
| `util.ChoiceAnalysis` | die Alternativen eines `xs:choice`: `choicesOf`, `choiceOf` |
| `util.IterationUtil` | Streams und Listen zu beliebigen Iterables: `streamOf`, `listOf` |
| `util.Assertions` | Prüfungen mit sprechender Meldung: `assertTrue`, `assertPresent`, `assertOptional`, ... |

Alle Pakete beginnen mit `de.informaticum.xjc`. Die Einzelheiten beschreibt das Javadoc.

Variablen des erzeugten Codes beginnen in diesem Projekt mit `$` (z. B. `$Class`) und sind so leicht von denen des Plugins selbst zu unterscheiden.

## Ein Plugin, das die API nutzt

Dieses Plugin ergänzt jede Klasse um eine Methode `isComplete()`, die verrät, ob alle Pflichtfelder einen Wert haben. Es nutzt die Analyse der Properties, die übersetzbaren Texte von oben, die Ausführungsreihenfolge und die `@Generated`-Annotation:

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

Die Argumente `-completeness -completeness-method` erzeugen zum [Beispielschema der README](README.de.md#beispielschema):

```java
    /**
     * <p>Tells whether each required field of this instance has a value.</p>
     * 
     */
    public boolean isComplete() {
        return (this.name!= null);
    }
```

Eine Unterklasse ruft zusätzlich `super.isComplete()` auf.
