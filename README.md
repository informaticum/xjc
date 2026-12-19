Admittedly, XML/SOAP and Web-Services might be old school techniques -- but they are still relevant ...

... thus, easy to operate [JAXB](https://jcp.org/en/jsr/detail?id=222) and [JAX-WS](https://jcp.org/en/jsr/detail?id=224) code is also still a reasonable objective to pursue:

# Informaticum's Plugins for customised JAXB/JAX-WS Java Code

This project offers some plugins to be used in conjunction with code generation by, e.g., the [Apache CXF WSDL-to-Java Plugin](https://cxf.apache.org/docs/maven-cxf-codegen-plugin-wsdl-to-java.html).

## Trace Plugin

This plugin traces all generated sources, mainly intended to enable debugging purposes.
(For this, the plugin -- like all other plugins -- uses [SLF4J](http://www.slf4j.org/) as the logging API.)
Just put the plugin into the [`wsdl2java`](https://cxf.apache.org/docs/wsdl-to-java.html)'s classpath and activate it by providing the `xjc` argument `-informaticum-xjc-trace`.
The plugin parameter(s) are:

* none so far

In case you are using Maven and the CXF plugin, the configuration (exemplarily in combination with [logback](http://logback.qos.ch/) and a [custom logback configuration](http://logback.qos.ch/manual/configuration.html))
is:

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

In result, the logging messages will be printed wherever said by the logback configuration.

## Code-Reuse Plugin

Some of the generated code is kept `private` even though it is immutable.
For example, there are several [QName](https://docs.oracle.com/en/java/javase/17/docs/api/java.xml/javax/xml/namespace/QName.html) instances you might be interested in.

This plugin manipulates the access modifier of such code.
Just put the plugin into the [`wsdl2java`](https://cxf.apache.org/docs/wsdl-to-java.html)'s classpath and activate it by providing the `xjc` argument `-informaticum-xjc-reuse`.
The plugin parameter(s) are:

* `-reuse-qnames`: Modifies QName constants' accessibility to `public`. Default: false

In case you are using Maven and the CXF plugin, the configuration is:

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

In result, you will see Code similar to:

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

## Boilerplate Plugin

The generated classes lack some common methods, e.g., `equals(Object)`, `hashCode()`, and `toString()`.

This plugin generates such boilerplate code.
Just put the plugin into the [`wsdl2java`](https://cxf.apache.org/docs/wsdl-to-java.html)'s classpath and activate it by providing the `xjc` argument `-informaticum-xjc-boilerplate`.
The plugin parameter(s) are:

* `-boilerplate-equals`: Generates `#equals(Object)` method (automatically activates option `-boilerplate-hashCode`). Default: false
* `-boilerplate-hashCode`: Generates `#hashCode()` method (automatically activates option `-boilerplate-equals`). Default: false
* `-boilerplate-toString`: Generates `#toString()` method. Default: false

In case you are using Maven and the CXF plugin, the configuration is:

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

In result, you will see Code similar to:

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

## Construction Plugin

The generated classes can only be instantiated by their default constructor (or by the according factory methods of the `ObjectFactory`), and all values must be assigned afterwards.

This plugin generates construction code, i.e., constructors, builders, clones, and factory methods.
Just put the plugin into the [`wsdl2java`](https://cxf.apache.org/docs/wsdl-to-java.html)'s classpath and activate it by providing the `xjc` argument `-informaticum-xjc-construction`.
The plugin parameter(s) are:

* `-construction-default-constructor`: Generates default constructor. Default: false
* `-construction-hide-default-constructor`: Makes the default constructors `protected` (automatically activates option `-construction-default-constructor`). Default: false
* `-construction-values-constructor`: Generates all-values constructor (automatically activates option `-construction-default-constructor`). Default: false
* `-construction-basic-constructor`: Generates basic-values constructor, based on all required fields (automatically activates option `-construction-default-constructor`). Default: false
* `-construction-copy-constructor`: Generates copy constructor (automatically activates option `-construction-default-constructor`). Default: false
* `-construction-clone`: Generates `#clone()` method. (Before activating this option, think about your idea twice. For example, read Effective Java, 3rd edition, Item 13: Override clone judiciously.) Note, for some fields the current generic clone method may not return a perfect deep clone but a shallow clone. Default: false
* `-construction-builder`: Generates builder (automatically activates option `-construction-values-constructor`). Default: false
* `-construction-factory-withers`: Generates `#withXyz(T)` factory methods (automatically activates option `-construction-builder`). Default: false
* `-construction-additional-withers`: Generates additional Builder `#withXyz(T)` methods for collection fields (has no effect if `-construction-builder` is deactivated); Further, generates additional `#withXyz(T)` factory methods (has no effect if `-construction-factory-withers` is deactivated). Default: false
* `-construction-hide-default-factories`: Hides default factory methods of object factories. Default: false
* `-construction-remove-default-factories`: Removes default factory methods of object factories (automatically deactivates option `-construction-hide-default-factories`). Default: false
* further, the [general parameters](#general-parameters-of-the-construction-and-properties-plugin) are respected

In case you are using Maven and the CXF plugin, the configuration is:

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

In result, you will see Code similar to:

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

## Properties Plugin

The generated fields and their according getter/setter methods follow the JAXB conventions; e.g., there are no setter methods for collection fields, but the getter methods return live lists.

This plugin adds, refactors, and removes the code of fields and their according getter/setter methods.
Just put the plugin into the [`wsdl2java`](https://cxf.apache.org/docs/wsdl-to-java.html)'s classpath and activate it by providing the `xjc` argument `-informaticum-xjc-properties`.
The plugin parameter(s) are:

* `-properties-private-fields`: Makes the generated fields `private`. Default: false
* `-properties-final-fields`: Makes the generated fields `final` (automatically activates option `-properties-straight-getters`). Default: false
* `-properties-straight-getters`: Refactors collection fields' getter methods with immediate return statement, i.e., without previous implicit field assignment in case of an actual `null` value. Default: false
* `-properties-optional-getters`: Replaces return type `T` of optional default-less fields' getter methods with `OptionalDouble`/`OptionalInt`/`OptionalLong`/`Optional<T>` (automatically activates option `-properties-straight-getters`). Default: false
* `-properties-optional-ordefault`: Generates `#getXxxOrDefault(T)` methods for all optional getters and also generates `#getXxxOrEmpty()` methods for all optional collection getters (has no effect if `-properties-optional-getters` is deactivated). Default: false
* `-properties-final-getters`: Makes the getter methods `final`. Default: false
* `-properties-collection-setters`: Generates setter methods for collection fields. Default: false
* `-properties-final-setters`: Makes the setter methods `final`. Default: false
* `-properties-remove-setters`: Removes all property setters (automatically deactivates options `-properties-final-setters` and `-properties-collection-setters`). Default: false
* further, the [general parameters](#general-parameters-of-the-construction-and-properties-plugin) are respected

In case you are using Maven and the CXF plugin, the configuration is:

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

In result, you will see Code similar to:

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

## General Parameters of the Construction and Properties Plugin

Both the construction plugin and the properties plugin generate (field) assignments.
Thus, they share some general parameters that affect the code each of them generates.
(These parameters have no effect unless at least one of both plugins is activated.)
The general parameter(s) are:

* `-general-initialise-collections`: Each time a collection instance is initialised, the generated code shall instantiate an empty collection instance (instead of leaving it `null`); Each time a collection field will be assigned to some given value/parameter, the generated code shall check for `null` values and use an empty collection instance instead. Default: false
* `-general-unmodifiable-collections`: Whenever possible, the generated code shall treat collections as unmodifiable. Default: false
* `-general-defensive-copies`: Whenever possible, the generated code shall create defensive copies; Though due to the Java way of copying/cloning instances, the current generic code may not return perfect deep copies for some fields (e.g., multidimensional arrays). Default: false
* `-general-pecs-parameters`: Wherever suitable, generic parameters will be upgraded to their PECS version (automatically activates option `-general-defensive-copies`). Default: false

In result, e.g., with `-informaticum-xjc-properties -properties-collection-setters -general-pecs-parameters`, you will see Code similar to:

```java
public class SingleCollection {

    protected List<String> values;

    [...]

    public void setValues(final List<? extends String> values) {
        this.values = ((values == null)?null:new ArrayList<>(values));
    }

}
```

## Generated Annotations

All plugins (except the trace plugin) additionally respect the intention of the `xjc` arguments `-mark-generated`, `-noDate`, and `-Xann <annotation>`.
That is, if `-mark-generated` is provided, the code generated or modified by these plugins is marked by a `@Generated` annotation, too.
By default, these plugins use the same annotation as `xjc` itself, i.e., `javax.annotation.Generated`; another annotation can be chosen by `-Xann <annotation>`.
Further, `-mark-generated` must be provided before the arguments that activate these plugins.
Otherwise, the methods generated by these plugins are annotated twice (and the generated code does not compile).
