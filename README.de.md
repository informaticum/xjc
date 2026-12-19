Zugegeben, XML/SOAP und Web-Services mögen altmodische Techniken sein -- aber sie sind immer noch relevant ...

... daher ist leicht handhabbarer [JAXB](https://jcp.org/en/jsr/detail?id=222)- und [JAX-WS](https://jcp.org/en/jsr/detail?id=224)-Code auch weiterhin ein lohnendes Ziel:

# Informaticums Plugins für angepassten JAXB/JAX-WS-Java-Code

Dieses Projekt bietet einige Plugins, die zusammen mit der Code-Generierung verwendet werden können, z. B. durch das [Apache CXF WSDL-to-Java Plugin](https://cxf.apache.org/docs/maven-cxf-codegen-plugin-wsdl-to-java.html).

## Trace-Plugin

Dieses Plugin protokolliert alle generierten Quellen, vor allem um die Fehlersuche zu ermöglichen.
(Dafür nutzt das Plugin -- wie alle anderen Plugins auch -- [SLF4J](http://www.slf4j.org/) als Logging-API.)
Legen Sie das Plugin einfach in den Classpath von [`wsdl2java`](https://cxf.apache.org/docs/wsdl-to-java.html) und aktivieren Sie es über das `xjc`-Argument `-informaticum-xjc-trace`.
Die Parameter des Plugins sind:

* bisher keine

Falls Sie Maven und das CXF-Plugin verwenden, lautet die Konfiguration (beispielhaft in Kombination mit [logback](http://logback.qos.ch/) und einer [eigenen logback-Konfiguration](http://logback.qos.ch/manual/configuration.html))
wie folgt:

```xml
<plugin>
  <groupId>org.apache.cxf</groupId>
  <artifactId>cxf-codegen-plugin</artifactId>
  <version>${current-cxf-version}</version>
  <dependencies>
    <dependency>
      <groupId>de.informaticum.xjc</groupId>
      <artifactId>xjc-plugins</artifactId>
      <version>${current-project-version}</version>
    </dependency>
    <dependency>
      <groupId>ch.qos.logback</groupId>
      <artifactId>logback-classic</artifactId>
      <version>${current-logback-version}</version>
    </dependency>
    [...]
  </dependencies>
  <executions>
    <execution>
      <id>generate-gematik-api-webservices</id>
      <phase>generate-sources</phase>
      <goals>
        <goal>wsdl2java</goal>
      </goals>
      [...]
      <configuration>
        <additionalJvmArgs>-Dlogback.configurationFile=${project.basedir}/src/main/cxf/logback-for-cxf-plugin.xml</additionalJvmArgs>
        <defaultOptions>
          <xjcargs>
            <xjcarg>-informaticum-xjc-trace</xjcarg>
          </xjcargs>
        </defaultOptions>
        [...]
      </configuration>
    </execution>
  </executions>
</plugin>
```

Im Ergebnis werden die Log-Meldungen dort ausgegeben, wo es die logback-Konfiguration vorsieht.

## Code-Reuse-Plugin

Ein Teil des generierten Codes bleibt `private`, obwohl er unveränderlich ist.
Zum Beispiel gibt es mehrere [QName](https://docs.oracle.com/en/java/javase/17/docs/api/java.xml/javax/xml/namespace/QName.html)-Instanzen, die für Sie interessant sein könnten.

Dieses Plugin ändert den Zugriffsmodifikator solchen Codes.
Legen Sie das Plugin einfach in den Classpath von [`wsdl2java`](https://cxf.apache.org/docs/wsdl-to-java.html) und aktivieren Sie es über das `xjc`-Argument `-informaticum-xjc-reuse`.
Die Parameter des Plugins sind:

* `-reuse-qnames`: Ändert die Sichtbarkeit der QName-Konstanten auf `public`. Standard: false

Falls Sie Maven und das CXF-Plugin verwenden, lautet die Konfiguration:

```xml
<plugin>
  <groupId>org.apache.cxf</groupId>
  <artifactId>cxf-codegen-plugin</artifactId>
  <version>${current-cxf-version}</version>
  <dependencies>
    <dependency>
      <groupId>de.informaticum.xjc</groupId>
      <artifactId>xjc-plugins</artifactId>
      <version>${current-project-version}</version>
    </dependency>
    <dependency>
      <groupId>ch.qos.logback</groupId>
      <artifactId>logback-classic</artifactId>
      <version>${current-logback-version}</version>
    </dependency>
    [...]
  </dependencies>
  <executions>
    <execution>
      <id>generate-gematik-api-webservices</id>
      <phase>generate-sources</phase>
      <goals>
        <goal>wsdl2java</goal>
      </goals>
      [...]
      <configuration>
        <defaultOptions>
          <xjcargs>
            <xjcarg>-informaticum-xjc-reuse</xjcarg>
            <xjcarg>-reuse-qnames</xjcarg>
          </xjcargs>
        </defaultOptions>
        [...]
      </configuration>
    </execution>
  </executions>
</plugin>
```

Im Ergebnis sehen Sie Code ähnlich diesem:

```java
package org.w3._2006._05.addressing.wsdl;

import javax.xml.bind.annotation.XmlRegistry;
import javax.xml.namespace.QName;

@XmlRegistry
public class ObjectFactory {

    public final static QName _ServiceName_QNAME = new QName("http://www.w3.org/2006/05/addressing/wsdl", "ServiceName");
    public final static QName _InterfaceName_QNAME = new QName("http://www.w3.org/2006/05/addressing/wsdl", "InterfaceName");

    [...]
```

## Boilerplate-Plugin

Den generierten Klassen fehlen einige gängige Methoden, z. B. `equals(Object)`, `hashCode()` und `toString()`.

Dieses Plugin erzeugt solchen Boilerplate-Code.
Legen Sie das Plugin einfach in den Classpath von [`wsdl2java`](https://cxf.apache.org/docs/wsdl-to-java.html) und aktivieren Sie es über das `xjc`-Argument `-informaticum-xjc-boilerplate`.
Die Parameter des Plugins sind:

* `-boilerplate-equals`: Erzeugt die Methode `#equals(Object)` (aktiviert automatisch die Option `-boilerplate-hashCode`). Standard: false
* `-boilerplate-hashCode`: Erzeugt die Methode `#hashCode()` (aktiviert automatisch die Option `-boilerplate-equals`). Standard: false
* `-boilerplate-toString`: Erzeugt die Methode `#toString()`. Standard: false

Falls Sie Maven und das CXF-Plugin verwenden, lautet die Konfiguration:

```xml
<plugin>
  <groupId>org.apache.cxf</groupId>
  <artifactId>cxf-codegen-plugin</artifactId>
  <version>${current-cxf-version}</version>
  <dependencies>
    <dependency>
      <groupId>de.informaticum.xjc</groupId>
      <artifactId>xjc-plugins</artifactId>
      <version>${current-project-version}</version>
    </dependency>
    <dependency>
      <groupId>ch.qos.logback</groupId>
      <artifactId>logback-classic</artifactId>
      <version>${current-logback-version}</version>
    </dependency>
    [...]
  </dependencies>
  <executions>
    <execution>
      <id>generate-gematik-api-webservices</id>
      <phase>generate-sources</phase>
      <goals>
        <goal>wsdl2java</goal>
      </goals>
      [...]
      <configuration>
        <defaultOptions>
          <xjcargs>
            <xjcarg>-informaticum-xjc-boilerplate</xjcarg>
            <xjcarg>-boilerplate-equals</xjcarg>
            <xjcarg>-boilerplate-hashCode</xjcarg>
            <xjcarg>-boilerplate-toString</xjcarg>
          </xjcargs>
        </defaultOptions>
        [...]
      </configuration>
    </execution>
  </executions>
</plugin>
```

Im Ergebnis sehen Sie Code ähnlich diesem:

```java
public class SingleCollection {

    protected List<String> values;

    [...]

    @Override
    public boolean equals(final Object other) {
        if (other == null) {
            return false;
        }
        if (this == other) {
            return true;
        }
        if (!this.getClass().equals(other.getClass())) {
            return false;
        }
        final SingleCollection that = ((SingleCollection) other);
        return Objects.equals(this.values, that.values);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.values);
    }

    @Override
    public String toString() {
        return new StringJoiner(", ", "SingleCollection[", "]").add(("Values: "+ Objects.toString(this.values))).toString();
    }

}
```

## Construction-Plugin

Die generierten Klassen lassen sich nur über ihren Default-Konstruktor (oder über die entsprechenden Factory-Methoden der `ObjectFactory`) instanziieren, und alle Werte müssen anschließend zugewiesen werden.

Dieses Plugin erzeugt Code zur Instanziierung, d. h. Konstruktoren, Builder, Klone und Factory-Methoden.
Legen Sie das Plugin einfach in den Classpath von [`wsdl2java`](https://cxf.apache.org/docs/wsdl-to-java.html) und aktivieren Sie es über das `xjc`-Argument `-informaticum-xjc-construction`.
Die Parameter des Plugins sind:

* `-construction-default-constructor`: Erzeugt einen Default-Konstruktor. Standard: false
* `-construction-hide-default-constructor`: Ändert die Sichtbarkeit der Default-Konstruktoren auf `protected` (aktiviert automatisch die Option `-construction-default-constructor`). Standard: false
* `-construction-values-constructor`: Erzeugt einen Konstruktor für alle Werte (aktiviert automatisch die Option `-construction-default-constructor`). Standard: false
* `-construction-basic-constructor`: Erzeugt einen Konstruktor für die Basiswerte, d. h. für alle Pflichtfelder (aktiviert automatisch die Option `-construction-default-constructor`). Standard: false
* `-construction-copy-constructor`: Erzeugt einen Copy-Konstruktor (aktiviert automatisch die Option `-construction-default-constructor`). Standard: false
* `-construction-clone`: Erzeugt die Methode `#clone()`. (Überlegen Sie es sich zweimal, bevor Sie diese Option aktivieren. Lesen Sie zum Beispiel Effective Java, 3. Auflage, Item 13: Override clone judiciously.) Hinweis: Für manche Felder liefert die aktuelle generische `clone`-Methode womöglich keinen perfekten tiefen, sondern nur einen flachen Klon. Standard: false
* `-construction-builder`: Erzeugt einen Builder (aktiviert automatisch die Option `-construction-values-constructor`). Standard: false
* `-construction-factory-withers`: Erzeugt `#withXyz(T)`-Factory-Methoden (aktiviert automatisch die Option `-construction-builder`). Standard: false
* `-construction-additional-withers`: Erzeugt zusätzliche `#withXyz(T)`-Methoden des Builders für Collection-Felder (ohne Wirkung, wenn `-construction-builder` deaktiviert ist); außerdem erzeugt es zusätzliche `#withXyz(T)`-Factory-Methoden (ohne Wirkung, wenn `-construction-factory-withers` deaktiviert ist). Standard: false
* `-construction-hide-default-factories`: Verbirgt die Default-Factory-Methoden der Object-Factories. Standard: false
* `-construction-remove-default-factories`: Entfernt die Default-Factory-Methoden der Object-Factories (deaktiviert automatisch die Option `-construction-hide-default-factories`). Standard: false
* außerdem werden die [gemeinsamen Parameter](#gemeinsame-parameter-von-construction-plugin-und-properties-plugin) berücksichtigt

Falls Sie Maven und das CXF-Plugin verwenden, lautet die Konfiguration:

```xml
<plugin>
  <groupId>org.apache.cxf</groupId>
  <artifactId>cxf-codegen-plugin</artifactId>
  <version>${current-cxf-version}</version>
  <dependencies>
    <dependency>
      <groupId>de.informaticum.xjc</groupId>
      <artifactId>xjc-plugins</artifactId>
      <version>${current-project-version}</version>
    </dependency>
    <dependency>
      <groupId>ch.qos.logback</groupId>
      <artifactId>logback-classic</artifactId>
      <version>${current-logback-version}</version>
    </dependency>
    [...]
  </dependencies>
  <executions>
    <execution>
      <id>generate-gematik-api-webservices</id>
      <phase>generate-sources</phase>
      <goals>
        <goal>wsdl2java</goal>
      </goals>
      [...]
      <configuration>
        <defaultOptions>
          <xjcargs>
            <xjcarg>-informaticum-xjc-construction</xjcarg>
            <xjcarg>-construction-builder</xjcarg>
          </xjcargs>
        </defaultOptions>
        [...]
      </configuration>
    </execution>
  </executions>
</plugin>
```

Im Ergebnis sehen Sie Code ähnlich diesem:

```java
public class SingleCollection {

    protected List<String> values;

    public SingleCollection() {
        // below fields are assigned with their according initial value
        this.values = null;
    }

    public SingleCollection(final List<String> values) {
        // below fields are assigned with their according parameter
        this.values = values;
    }

    [...]

    public SingleCollection.Builder toBuilder() {
        return new SingleCollection.Builder(this);
    }

    public static SingleCollection.Builder builder() {
        return new SingleCollection.Builder();
    }

    public static class Builder {

        protected List<String> values = null;

        [...]

        public SingleCollection build() {
            return new SingleCollection(this.values);
        }

        public SingleCollection.Builder withValues(final List<String> values) {
            this.values = ((values == null)?null:new ArrayList<>(values));
            return this;
        }

    }

}
```

## Properties-Plugin

Die generierten Felder und ihre zugehörigen Getter/Setter-Methoden folgen den JAXB-Konventionen; z. B. gibt es keine Setter-Methoden für Collection-Felder, dafür liefern die Getter-Methoden Live-Listen.

Dieses Plugin fügt den Code von Feldern und ihren zugehörigen Getter/Setter-Methoden hinzu, baut ihn um oder entfernt ihn.
Legen Sie das Plugin einfach in den Classpath von [`wsdl2java`](https://cxf.apache.org/docs/wsdl-to-java.html) und aktivieren Sie es über das `xjc`-Argument `-informaticum-xjc-properties`.
Die Parameter des Plugins sind:

* `-properties-private-fields`: Ändert die Sichtbarkeit der generierten Felder auf `private`. Standard: false
* `-properties-final-fields`: Macht die generierten Felder `final` (aktiviert automatisch die Option `-properties-straight-getters`). Standard: false
* `-properties-straight-getters`: Baut die Getter-Methoden von Collection-Feldern so um, dass sie den Wert unmittelbar zurückgeben, d. h. ohne vorherige implizite Zuweisung an das Feld, falls dessen Wert `null` ist. Standard: false
* `-properties-optional-getters`: Ersetzt den Rückgabetyp `T` der Getter-Methoden optionaler Felder ohne Default-Wert durch `OptionalDouble`/`OptionalInt`/`OptionalLong`/`Optional<T>` (aktiviert automatisch die Option `-properties-straight-getters`). Standard: false
* `-properties-optional-ordefault`: Erzeugt `#getXxxOrDefault(T)`-Methoden für alle optionalen Getter und außerdem `#getXxxOrEmpty()`-Methoden für alle optionalen Collection-Getter (ohne Wirkung, wenn `-properties-optional-getters` deaktiviert ist). Standard: false
* `-properties-final-getters`: Macht die Getter-Methoden `final`. Standard: false
* `-properties-collection-setters`: Erzeugt Setter-Methoden für Collection-Felder. Standard: false
* `-properties-final-setters`: Macht die Setter-Methoden `final`. Standard: false
* `-properties-remove-setters`: Entfernt alle Setter der Properties (deaktiviert automatisch die Optionen `-properties-final-setters` und `-properties-collection-setters`). Standard: false
* außerdem werden die [gemeinsamen Parameter](#gemeinsame-parameter-von-construction-plugin-und-properties-plugin) berücksichtigt

Falls Sie Maven und das CXF-Plugin verwenden, lautet die Konfiguration:

```xml
<plugin>
  <groupId>org.apache.cxf</groupId>
  <artifactId>cxf-codegen-plugin</artifactId>
  <version>${current-cxf-version}</version>
  <dependencies>
    <dependency>
      <groupId>de.informaticum.xjc</groupId>
      <artifactId>xjc-plugins</artifactId>
      <version>${current-project-version}</version>
    </dependency>
    <dependency>
      <groupId>ch.qos.logback</groupId>
      <artifactId>logback-classic</artifactId>
      <version>${current-logback-version}</version>
    </dependency>
    [...]
  </dependencies>
  <executions>
    <execution>
      <id>generate-gematik-api-webservices</id>
      <phase>generate-sources</phase>
      <goals>
        <goal>wsdl2java</goal>
      </goals>
      [...]
      <configuration>
        <defaultOptions>
          <xjcargs>
            <xjcarg>-informaticum-xjc-properties</xjcarg>
            <xjcarg>-properties-optional-getters</xjcarg>
            <xjcarg>-properties-collection-setters</xjcarg>
          </xjcargs>
        </defaultOptions>
        [...]
      </configuration>
    </execution>
  </executions>
</plugin>
```

Im Ergebnis sehen Sie Code ähnlich diesem:

```java
public class Fields {

    [...]
    protected String optionalString;
    [...]

    public Optional<String> getOptionalString() {
        return ((this.optionalString == null)?Optional.empty():Optional.of(this.optionalString));
    }

    [...]

}
```

```java
public class SingleCollection {

    protected List<String> values;

    [...]

    public void setValues(final List<String> values) {
        this.values = values;
    }

}
```

## Gemeinsame Parameter von Construction-Plugin und Properties-Plugin

Sowohl das Construction-Plugin als auch das Properties-Plugin erzeugen (Feld-)Zuweisungen.
Daher teilen sie sich einige gemeinsame Parameter, die sich auf den Code auswirken, den jedes von ihnen erzeugt.
(Diese Parameter haben keine Wirkung, solange nicht mindestens eines der beiden Plugins aktiviert ist.)
Die gemeinsamen Parameter sind:

* `-general-initialise-collections`: Jedes Mal, wenn eine Collection initialisiert wird, soll der generierte Code eine leere Collection-Instanz anlegen (statt sie `null` zu lassen); jedes Mal, wenn einem Collection-Feld ein übergebener Wert/Parameter zugewiesen wird, soll der generierte Code auf `null` prüfen und stattdessen eine leere Collection-Instanz verwenden. Standard: false
* `-general-unmodifiable-collections`: Wo immer möglich, soll der generierte Code Collections als unveränderbar behandeln. Standard: false
* `-general-defensive-copies`: Wo immer möglich, soll der generierte Code defensive Kopien anlegen; aufgrund der Art, wie Java Instanzen kopiert/klont, liefert der aktuelle generische Code für manche Felder (z. B. mehrdimensionale Arrays) allerdings womöglich keine perfekten tiefen Kopien. Standard: false
* `-general-pecs-parameters`: Wo sinnvoll, werden generische Parameter auf ihre PECS-Variante erweitert (aktiviert automatisch die Option `-general-defensive-copies`). Standard: false

Im Ergebnis sehen Sie, z. B. mit `-informaticum-xjc-properties -properties-collection-setters -general-pecs-parameters`, Code ähnlich diesem:

```java
public class SingleCollection {

    protected List<String> values;

    [...]

    public void setValues(final List<? extends String> values) {
        this.values = ((values == null)?null:new ArrayList<>(values));
    }

}
```

## Generierte Annotationen

Alle Plugins (außer dem Trace-Plugin) berücksichtigen zusätzlich die Absicht der `xjc`-Argumente `-mark-generated`, `-noDate` und `-Xann <annotation>`.
Das heißt, wenn `-mark-generated` angegeben ist, wird auch der von diesen Plugins erzeugte oder veränderte Code mit einer `@Generated`-Annotation markiert.
Standardmäßig verwenden diese Plugins dieselbe Annotation wie `xjc` selbst, d. h. `javax.annotation.Generated`; eine andere Annotation lässt sich über `-Xann <annotation>` wählen.
Außerdem muss `-mark-generated` vor den Argumenten angegeben werden, die diese Plugins aktivieren.
Andernfalls werden die von diesen Plugins erzeugten Methoden doppelt annotiert (und der generierte Code kompiliert nicht).
