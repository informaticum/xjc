Admittedly, XML/SOAP and Web-Services might be old school techniques -- but they are still relevant ...

... thus, easy to operate [JAXB](https://jcp.org/en/jsr/detail?id=222) and [JAX-WS](https://jcp.org/en/jsr/detail?id=224) code is also still a reasonable objective to pursue:

# Informaticum's Plugins for customised JAXB/JAX-WS Java Code

This project offers some plugins to be used in conjunction with code generation by, e.g., the [Apache CXF WSDL-to-Java Plugin](https://cxf.apache.org/docs/maven-cxf-codegen-plugin-wsdl-to-java.html).

## Example Schema

The examples of the parameters in detail are based on the following XML schema, generated into the package `example` (i.e., by the `xjc` arguments `-p example`). It declares a class `Person` with a required field `name`, an optional field `email`, a collection field `nicknames`, and an optional array field `photo` (binary data, i.e., `byte[]`):

```xml
<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" targetNamespace="urn:example" xmlns="urn:example" elementFormDefault="qualified">
  <xs:element name="person" type="Person"/>
  <xs:complexType name="Person">
    <xs:sequence>
      <xs:element name="name" type="xs:string"/>
      <xs:element name="email" type="xs:string" minOccurs="0"/>
      <xs:element name="nicknames" type="xs:string" minOccurs="0" maxOccurs="unbounded"/>
      <xs:element name="photo" type="xs:base64Binary" minOccurs="0"/>
    </xs:sequence>
  </xs:complexType>
</xs:schema>
```

Without any plugin, `xjc` generates the following class (Javadoc omitted):

```java
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Person", propOrder = {
    "name",
    "email",
    "nicknames",
    "photo"
})
public class Person {

    @XmlElement(required = true)
    protected String name;
    protected String email;
    protected List<String> nicknames;
    protected byte[] photo;

    public String getName() {
        return name;
    }

    public void setName(String value) {
        this.name = value;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String value) {
        this.email = value;
    }

    public List<String> getNicknames() {
        if (nicknames == null) {
            nicknames = new ArrayList<String>();
        }
        return this.nicknames;
    }

    public byte[] getPhoto() {
        return photo;
    }

    public void setPhoto(byte[] value) {
        this.photo = value;
    }

}
```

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

### Parameters in Detail

All examples are based on the [example schema](#example-schema). (Javadoc is omitted, and `[...]` stands for unchanged code.)

#### `-reuse-qnames`

The `QName` constants of the object factories become `public`.

Without this parameter:

```java
public class ObjectFactory {

    private final static QName _Person_QNAME = new QName("urn:example", "person");

    [...]

}
```

With this parameter:

```java
public class ObjectFactory {

    public final static QName _Person_QNAME = new QName("urn:example", "person");

    [...]

}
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

### Parameters in Detail

All examples are based on the [example schema](#example-schema). (Javadoc is omitted, and `[...]` stands for unchanged code.)

#### `-boilerplate-equals`

Generates `#equals(Object)`, based on all fields. Since `#equals(Object)` and `#hashCode()` must be consistent, `-boilerplate-hashCode` is activated, too.

Without this parameter:

```java
public class Person {

    [...]

    // (no #equals(Object) and no #hashCode(), i.e., the identity-based methods of Object apply)

}
```

With this parameter:

```java
public class Person {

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
        final Person that = ((Person) other);
        return (((Objects.equals(this.name, that.name)&&Objects.equals(this.email, that.email))&&Objects.equals(this.nicknames, that.nicknames))&&Arrays.equals(this.photo, that.photo));
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(new int[] {Arrays.hashCode(this.photo), Arrays.hashCode(new Object[] {this.name, this.email, this.nicknames })});
    }

}
```

#### `-boilerplate-hashCode`

Generates `#hashCode()`, based on all fields. Since `#equals(Object)` and `#hashCode()` must be consistent, `-boilerplate-equals` is activated, too (i.e., the result equals the one of `-boilerplate-equals`).

Without this parameter:

```java
public class Person {

    [...]

    // (no #equals(Object) and no #hashCode(), i.e., the identity-based methods of Object apply)

}
```

With this parameter:

```java
public class Person {

    [...]

    @Override
    public int hashCode() {
        return Arrays.hashCode(new int[] {Arrays.hashCode(this.photo), Arrays.hashCode(new Object[] {this.name, this.email, this.nicknames })});
    }

    [...] // #equals(Object), see -boilerplate-equals

}
```

#### `-boilerplate-toString`

Generates `#toString()`, listing all fields.

Without this parameter:

```java
public class Person {

    [...]

    // (no #toString(), i.e., the method of Object applies)

}
```

With this parameter:

```java
public class Person {

    [...]

    @Override
    public String toString() {
        return new StringJoiner(", ", "Person[", "]").add(("Name: "+ Objects.toString(this.name))).add(("Email: "+ Objects.toString(this.email))).add(("Nicknames: "+ Objects.toString(this.nicknames))).add(("Photo: "+ Arrays.toString(this.photo))).toString();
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

### Parameters in Detail

All examples are based on the [example schema](#example-schema). (Javadoc is omitted, and `[...]` stands for unchanged code.)

#### `-construction-default-constructor`

Generates an explicit default constructor that assigns the initial value of each field.

Without this parameter:

```java
public class Person {

    @XmlElement(required = true)
    protected String name;
    protected String email;
    protected List<String> nicknames;
    protected byte[] photo;

    // (no constructor, i.e., the implicit default constructor applies)

    [...]

}
```

With this parameter:

```java
public class Person {

    @XmlElement(required = true)
    protected String name;
    protected String email;
    protected List<String> nicknames;
    protected byte[] photo;

    public Person() {
        // below fields are assigned with their according initial value
        this.name = null;
        this.email = null;
        this.nicknames = null;
        this.photo = null;
    }

    [...]

}
```

#### `-construction-hide-default-constructor`

Makes the default constructor `protected` (and activates `-construction-default-constructor`). This happens only if there is an alternative to instantiate the class, e.g., another constructor or a builder; the examples therefore use `-construction-values-constructor` in addition.

Without this parameter:

```java
public class Person {

    [...]

    public Person() {
        // below fields are assigned with their according initial value
        this.name = null;
        this.email = null;
        this.nicknames = null;
        this.photo = null;
    }

    [...]

}
```

With this parameter:

```java
public class Person {

    [...]

    protected Person() {
        // below fields are assigned with their according initial value
        this.name = null;
        this.email = null;
        this.nicknames = null;
        this.photo = null;
    }

    [...]

}
```

#### `-construction-values-constructor`

Generates a constructor with a parameter for each field (and activates `-construction-default-constructor`). Required fields are checked for `null` values.

Without this parameter:

```java
public class Person {

    @XmlElement(required = true)
    protected String name;
    protected String email;
    protected List<String> nicknames;
    protected byte[] photo;

    // (no constructor, i.e., the implicit default constructor applies)

    [...]

}
```

With this parameter:

```java
public class Person {

    @XmlElement(required = true)
    protected String name;
    protected String email;
    protected List<String> nicknames;
    protected byte[] photo;

    [...]

    public Person(final String name, final String email, final List<String> nicknames, final byte[] photo)
        throws IllegalArgumentException
    {
        // below fields are assigned with their according parameter
        if (name == null) {
            throw new IllegalArgumentException("Required field 'name' cannot be assigned to null!");
        } else {
            this.name = name;
        }
        this.email = email;
        this.nicknames = nicknames;
        this.photo = photo;
    }

    [...]

}
```

#### `-construction-basic-constructor`

Generates a constructor with a parameter for each required field only (and activates `-construction-default-constructor`); all other fields are assigned their initial value.

Without this parameter:

```java
public class Person {

    @XmlElement(required = true)
    protected String name;
    protected String email;
    protected List<String> nicknames;
    protected byte[] photo;

    // (no constructor, i.e., the implicit default constructor applies)

    [...]

}
```

With this parameter:

```java
public class Person {

    @XmlElement(required = true)
    protected String name;
    protected String email;
    protected List<String> nicknames;
    protected byte[] photo;

    [...]

    public Person(final String name)
        throws IllegalArgumentException
    {
        // below fields are assigned with their according parameter
        if (name == null) {
            throw new IllegalArgumentException("Required field 'name' cannot be assigned to null!");
        } else {
            this.name = name;
        }
        // below fields are assigned with their according initial value
        this.email = null;
        this.nicknames = null;
        this.photo = null;
    }

    [...]

}
```

#### `-construction-copy-constructor`

Generates a constructor that copies the values of a given instance (and activates `-construction-default-constructor`).

Without this parameter:

```java
public class Person {

    @XmlElement(required = true)
    protected String name;
    protected String email;
    protected List<String> nicknames;
    protected byte[] photo;

    // (no constructor, i.e., the implicit default constructor applies)

    [...]

}
```

With this parameter:

```java
public class Person {

    @XmlElement(required = true)
    protected String name;
    protected String email;
    protected List<String> nicknames;
    protected byte[] photo;

    [...]

    public Person(final Person blueprint)
        throws IllegalArgumentException
    {
        if (blueprint == null) {
            throw new IllegalArgumentException("Required argument 'blueprint' must not be null!");
        }
        // below fields are assigned with their according blueprint value
        if (blueprint.name == null) {
            throw new IllegalArgumentException("Required field 'name' cannot be assigned to null!");
        } else {
            this.name = blueprint.name;
        }
        this.email = blueprint.email;
        this.nicknames = blueprint.nicknames;
        this.photo = blueprint.photo;
    }

    [...]

}
```

#### `-construction-clone`

Implements `Cloneable` and generates `#clone()`. Collections and arrays are copied, their elements are not (i.e., shallow copies).

Without this parameter:

```java
public class Person {

    [...]

}
```

With this parameter:

```java
public class Person implements Cloneable
{

    [...]

    @Override
    public Person clone() {
        try {
            final Person replica = ((Person) super.clone());
            replica.name = this.name;
            replica.email = this.email;
            replica.nicknames = ((this.nicknames == null)?null:new ArrayList<>(this.nicknames));
            replica.photo = ((this.photo == null)?null:((byte[]) this.photo.clone()));
            return replica;
        } catch (final CloneNotSupportedException bug) {
            throw new RuntimeException("Seriously?!? Super's #clone() failed, although this class implements the Cloneable interface.", bug);
        }
    }

}
```

#### `-construction-builder`

Generates a builder, i.e., a nested class `Builder` with a `#withXyz(T)` method for each field, plus `#builder()` and `#toBuilder()` (and activates `-construction-values-constructor`, which the builder uses).

Without this parameter:

```java
public class Person {

    [...]

    // (no builder)

}
```

With this parameter:

```java
public class Person {

    [...]

    public Person.Builder toBuilder()
        throws IllegalArgumentException
    {
        return new Person.Builder(this);
    }

    public static Person.Builder builder() {
        return new Person.Builder();
    }

    public static class Builder {

        [...]

        public Person build()
            throws IllegalArgumentException
        {
            return new Person(this.name, this.email, this.nicknames, this.photo);
        }

        public Person.Builder withName(final String name)
            throws IllegalArgumentException
        {
            if (name == null) {
                throw new IllegalArgumentException("Required field 'name' cannot be assigned to null!");
            } else {
                this.name = name;
            }
            return this;
        }

        [...]

    }

}
```

#### `-construction-factory-withers`

Generates a `#withXyz(T)` factory method for each field, which returns a new instance with the given value (and activates `-construction-builder`, which these methods use).

Without this parameter:

```java
public class Person {

    [...]

    // (no factory withers)

}
```

With this parameter:

```java
public class Person {

    [...]

    public Person withName(final String name)
        throws IllegalArgumentException
    {
        return this.toBuilder().withName(name).build();
    }

    public Person withEmail(final String email) {
        return this.toBuilder().withEmail(email).build();
    }

    public Person withNicknames(final List<String> nicknames) {
        return this.toBuilder().withNicknames(nicknames).build();
    }

    [...]

}
```

#### `-construction-additional-withers`

Generates additional methods to add and remove single elements of collection fields, both within the builder and as factory methods (if `-construction-builder` or `-construction-factory-withers`, respectively, is activated). The examples use both in addition.

Without this parameter:

```java
public class Person {

    [...]

    public Person withNicknames(final List<String> nicknames) {
        return this.toBuilder().withNicknames(nicknames).build();
    }

    public static class Builder {

        [...]

        public Person.Builder withNicknames(final List<String> nicknames) {
            this.nicknames = ((nicknames == null)?null:new ArrayList<>(nicknames));
            return this;
        }

        [...]

    }

}
```

With this parameter:

```java
public class Person {

    [...]

    public Person withNicknames(final List<String> nicknames) {
        return this.toBuilder().withNicknames(nicknames).build();
    }

    public Person withAdditionalNicknames(final String nicknames) {
        return this.toBuilder().addNicknames(nicknames).build();
    }

    public Person withoutSpecificNicknames(final String nicknames) {
        return this.toBuilder().removeNicknames(nicknames).build();
    }

    public static class Builder {

        [...]

        public Person.Builder withNicknames(final List<String> nicknames) {
            this.nicknames = ((nicknames == null)?null:new ArrayList<>(nicknames));
            return this;
        }

        public Person.Builder addNicknames(final String nicknames) {
            if (this.nicknames == null) {
                this.nicknames = new ArrayList<>();
            }
            this.nicknames.add(nicknames);
            return this;
        }

        public Person.Builder removeNicknames(final String nicknames) {
            if (!(this.nicknames == null)) {
                this.nicknames.remove(nicknames);
            }
            return this;
        }

        [...]

    }

}
```

#### `-construction-hide-default-factories`

The default factory methods of the object factories become `private`.
JAXB still finds them, so `JAXBContext.newInstance("…")` with the name of the package keeps working.

Without this parameter:

```java
public class ObjectFactory {

    [...]

    public Person createPerson() {
        return new Person();
    }

    [...]

}
```

With this parameter:

```java
public class ObjectFactory {

    [...]

    @SuppressWarnings("unused")
    private Person createPerson() {
        return new Person();
    }

    [...]

}
```

#### `-construction-remove-default-factories`

Removes the default factory methods of the object factories (and deactivates `-construction-hide-default-factories`).
JAXB finds the classes of a package by the methods of its object factory. Thus, `JAXBContext.newInstance("…")` with the name of the package no longer knows a class unless another factory method (e.g., `createPerson(Person)` of a global element) or another known class refers to it; hand over the classes themselves instead (e.g., `JAXBContext.newInstance(Person.class)`), or use `-construction-hide-default-factories`.

Without this parameter:

```java
public class ObjectFactory {

    [...]

    public Person createPerson() {
        return new Person();
    }

    [...]

}
```

With this parameter:

```java
public class ObjectFactory {

    [...]

    // (no #createPerson())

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

### Parameters in Detail

All examples are based on the [example schema](#example-schema). (Javadoc is omitted, and `[...]` stands for unchanged code.)

#### `-properties-private-fields`

The fields become `private`.

Without this parameter:

```java
public class Person {

    @XmlElement(required = true)
    protected String name;
    protected String email;
    protected List<String> nicknames;
    protected byte[] photo;

    [...]

}
```

With this parameter:

```java
public class Person {

    @XmlElement(required = true)
    private String name;
    private String email;
    private List<String> nicknames;
    private byte[] photo;

    [...]

}
```

#### `-properties-final-fields`

The fields become `final` (and `-properties-straight-getters` is activated). Note, final fields must be assigned exactly once by each constructor; thus, the generated code compiles only if the setters are removed (`-properties-remove-setters`) and if the fields are assigned by constructors (e.g., of the construction plugin).

Without this parameter:

```java
public class Person {

    @XmlElement(required = true)
    protected String name;
    protected String email;
    protected List<String> nicknames;
    protected byte[] photo;

    [...]

}
```

With this parameter:

```java
public class Person {

    @XmlElement(required = true)
    protected final String name;
    protected final String email;
    protected final List<String> nicknames;
    protected final byte[] photo;

    [...]

}
```

#### `-properties-straight-getters`

The collection getters return the field's value immediately, i.e., without assigning a new list to the field in case of a `null` value.

Without this parameter:

```java
public class Person {

    [...]

    public List<String> getNicknames() {
        if (nicknames == null) {
            nicknames = new ArrayList<String>();
        }
        return this.nicknames;
    }

    [...]

}
```

With this parameter:

```java
public class Person {

    [...]

    public List<String> getNicknames() {
        return this.nicknames;
    }

    [...]

}
```

#### `-properties-optional-getters`

The getters of optional fields (without default value) return an `Optional` (and `-properties-straight-getters` is activated).

Without this parameter:

```java
public class Person {

    [...]

    public String getEmail() {
        return email;
    }

    [...]

    public List<String> getNicknames() {
        if (nicknames == null) {
            nicknames = new ArrayList<String>();
        }
        return this.nicknames;
    }

    public byte[] getPhoto() {
        return photo;
    }

    [...]

}
```

With this parameter:

```java
public class Person {

    [...]

    public Optional<String> getEmail() {
        return ((this.email == null)?Optional.empty():Optional.of(this.email));
    }

    [...]

    public Optional<List<String>> getNicknames() {
        return ((this.nicknames == null)?Optional.empty():Optional.of(this.nicknames));
    }

    public Optional<byte[]> getPhoto() {
        return ((this.photo == null)?Optional.empty():Optional.of(this.photo));
    }

    [...]

}
```

#### `-properties-optional-ordefault`

Generates an additional `#getXxxOrDefault(T)` method for each optional getter and an additional `#getXxxOrEmpty()` method for each optional collection getter (only together with `-properties-optional-getters`, which the examples use in addition).

Without this parameter:

```java
public class Person {

    [...]

    // (only the optional getters, see -properties-optional-getters)

}
```

With this parameter:

```java
public class Person {

    [...]

    public String getEmailOrDefault(final String defaultValue) {
        return this.getEmail().orElse(((defaultValue == null)?null:defaultValue));
    }

    public List<String> getNicknamesOrDefault(final List<String> defaultValue) {
        return this.getNicknames().orElse(((defaultValue == null)?null:defaultValue));
    }

    public List<String> getNicknamesOrEmpty() {
        return this.getNicknamesOrDefault(new ArrayList<>());
    }

    [...]

}
```

#### `-properties-final-getters`

The getters become `final` (here shown for `#getName()`).

Without this parameter:

```java
public class Person {

    [...]

    public String getName() {
        return name;
    }

    [...]

}
```

With this parameter:

```java
public class Person {

    [...]

    public final String getName() {
        return name;
    }

    [...]

}
```

#### `-properties-collection-setters`

Generates a setter for each collection field.

Without this parameter:

```java
public class Person {

    [...]

    // (no setter for the collection field, i.e., only the getter returning the live list)

}
```

With this parameter:

```java
public class Person {

    [...]

    public void setNicknames(final List<String> nicknames) {
        this.nicknames = nicknames;
    }

    [...]

}
```

#### `-properties-final-setters`

The setters become `final` (here shown for `#setName(String)`).

Without this parameter:

```java
public class Person {

    [...]

    public void setName(String value) {
        this.name = value;
    }

    [...]

}
```

With this parameter:

```java
public class Person {

    [...]

    public final void setName(String value) {
        this.name = value;
    }

    [...]

}
```

#### `-properties-remove-setters`

Removes all setters (and deactivates `-properties-final-setters` and `-properties-collection-setters`).

Without this parameter:

```java
public class Person {

    [...]

    public void setName(String value) {
        this.name = value;
    }

    public void setEmail(String value) {
        this.email = value;
    }

    [...]

}
```

With this parameter:

```java
public class Person {

    [...]

    // (no setters)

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

### Parameters in Detail

All examples are based on the [example schema](#example-schema), generated by the properties plugin with `-properties-straight-getters` and `-properties-collection-setters`. (Javadoc is omitted, and `[...]` stands for unchanged code.)

#### `-general-initialise-collections`

Collection fields are never assigned `null`: An empty collection is used instead. (The construction plugin's default constructor, e.g., then assigns an empty list, too.)

Without this parameter:

```java
public class Person {

    [...]

    public List<String> getNicknames() {
        return this.nicknames;
    }

    public void setNicknames(final List<String> nicknames) {
        this.nicknames = nicknames;
    }

    [...]

}
```

With this parameter:

```java
public class Person {

    [...]

    public List<String> getNicknames() {
        return ((this.nicknames == null)?new ArrayList<>():this.nicknames);
    }

    public void setNicknames(final List<String> nicknames) {
        this.nicknames = ((nicknames == null)?new ArrayList<>():nicknames);
    }

    [...]

}
```

#### `-general-unmodifiable-collections`

The getters (refactored by the properties plugin) return unmodifiable views of collections.

Without this parameter:

```java
public class Person {

    [...]

    public List<String> getNicknames() {
        return this.nicknames;
    }

    public void setNicknames(final List<String> nicknames) {
        this.nicknames = nicknames;
    }

    [...]

}
```

With this parameter:

```java
public class Person {

    [...]

    public List<String> getNicknames() {
        return ((this.nicknames == null)?null:Collections.unmodifiableList(this.nicknames));
    }

    public void setNicknames(final List<String> nicknames) {
        this.nicknames = nicknames;
    }

    [...]

}
```

#### `-general-defensive-copies`

The code generated or refactored by the plugins stores and returns defensive copies of mutable values, e.g., of collections and arrays. Code that no plugin generates or refactors remains untouched, e.g., the setters generated by `xjc` itself (here `#setPhoto(byte[])`), since no option of the properties plugin refactors them. (The construction plugin's constructors and builders, e.g., then copy the given values, too.)

Without this parameter:

```java
public class Person {

    [...]

    public List<String> getNicknames() {
        return this.nicknames;
    }

    public void setNicknames(final List<String> nicknames) {
        this.nicknames = nicknames;
    }

    public byte[] getPhoto() {
        return this.photo;
    }

    public void setPhoto(byte[] value) {
        this.photo = value;
    }

    [...]

}
```

With this parameter:

```java
public class Person {

    [...]

    public List<String> getNicknames() {
        return ((this.nicknames == null)?null:new ArrayList<>(this.nicknames));
    }

    public void setNicknames(final List<String> nicknames) {
        this.nicknames = ((nicknames == null)?null:new ArrayList<>(nicknames));
    }

    public byte[] getPhoto() {
        return ((this.photo == null)?null:((byte[]) this.photo.clone()));
    }

    public void setPhoto(byte[] value) {
        this.photo = value;
    }

    [...]

}
```

#### `-general-pecs-parameters`

Collection parameters accept covariant collections (according to the PECS principle). Since such a collection cannot be assigned to a field directly, `-general-defensive-copies` is activated, too.

Without this parameter:

```java
public class Person {

    [...]

    public List<String> getNicknames() {
        return this.nicknames;
    }

    public void setNicknames(final List<String> nicknames) {
        this.nicknames = nicknames;
    }

    public byte[] getPhoto() {
        return this.photo;
    }

    public void setPhoto(byte[] value) {
        this.photo = value;
    }

    [...]

}
```

With this parameter:

```java
public class Person {

    [...]

    public List<String> getNicknames() {
        return ((this.nicknames == null)?null:new ArrayList<>(this.nicknames));
    }

    public void setNicknames(final List<? extends String> nicknames) {
        this.nicknames = ((nicknames == null)?null:new ArrayList<>(nicknames));
    }

    public byte[] getPhoto() {
        return ((this.photo == null)?null:((byte[]) this.photo.clone()));
    }

    public void setPhoto(byte[] value) {
        this.photo = value;
    }

    [...]

}
```

## Generated Annotations

All plugins (except the trace plugin) additionally respect the intention of the `xjc` arguments `-mark-generated`, `-noDate`, and `-Xann <annotation>`.
That is, if `-mark-generated` is provided, the code generated or modified by these plugins is marked by a `@Generated` annotation, too.
By default, these plugins use the same annotation as `xjc` itself, i.e., `javax.annotation.Generated`; another annotation can be chosen by `-Xann <annotation>`.
Further, `-mark-generated` must be provided before the arguments that activate these plugins.
Otherwise, the methods generated by these plugins are annotated twice (and the generated code does not compile).
