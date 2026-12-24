Zugegeben, XML/SOAP und Web-Services mögen altmodische Techniken sein -- aber sie sind immer noch relevant ...

... daher ist leicht handhabbarer [JAXB](https://jcp.org/en/jsr/detail?id=222)- und [JAX-WS](https://jcp.org/en/jsr/detail?id=224)-Code auch weiterhin ein lohnendes Ziel:

# Informaticums Plugins für angepassten JAXB/JAX-WS-Java-Code

Dieses Projekt bietet einige Plugins, die zusammen mit der Code-Generierung verwendet werden können, z. B. durch das [Apache CXF WSDL-to-Java Plugin](https://cxf.apache.org/docs/maven-cxf-codegen-plugin-wsdl-to-java.html).
(Wie sich auf dieser Grundlage ein eigenes Plugin schreiben lässt, beschreibt [xjc-plugins für Enthusiasten](ENTHUSIAST.de.md).)
Die Änderungen jedes Releases, insbesondere die inkompatiblen, nennt das [Changelog](CHANGELOG.md) (auf Englisch).

Die Plugins werden in der Reihenfolge ihrer Ausführung vorgestellt.
Unabhängig von der Reihenfolge der `xjc`-Argumente laufen die Plugins immer in dieser Reihenfolge (trace, reuse, boilerplate, construction, properties), da einige von ihnen auf dem Code aufbauen, den ein vorheriges erzeugt hat.
(Die `xjc`-Plugins anderer Anbieter behalten ihren Platz in der durch die `xjc`-Argumente vorgegebenen Reihenfolge.)

Jedes Plugin muss über sein eigenes `xjc`-Argument aktiviert werden (z. B. `-informaticum-xjc-properties`), und mit Ausnahme des Trace-Plugins erzeugt oder ändert es nur dann Code, wenn zusätzlich mindestens eine seiner eigenen Optionen angegeben ist (z. B. `-properties-final-fields`); die `-general-*`-Optionen bestimmen nur, wie der Code erzeugt wird, nicht aber, ob.
Ein Plugin, das ohne eine seiner eigenen Optionen aktiviert wird, wird als Warnung gemeldet.
Eine Option hingegen, die ohne Aktivierung ihres Plugins angegeben wird, ist eine Fehlbedienung: Sie bleibt völlig wirkungslos und wird nicht gemeldet.
Welche Optionen sich gut kombinieren lassen, welche zusammen dringend empfohlen werden und von welchen abzuraten ist, zeigt der folgende Abschnitt.

## Artefakte je Jakarta-EE-Version

Für jede Jakarta-EE-Version gibt es ein eigenes Artefakt, da die Plugins zur Version von `xjc` passen müssen. Alle bieten dieselben Plugins und Optionen:

| Artefakt | Jakarta EE | Apache CXF | JAXB | Namensraum |
|---|---|---|---|---|
| `xjc-plugins-jakarta8` | 8 | 3.5.x, 3.6.x | 2.3 | `javax.xml.bind` |
| `xjc-plugins-jakarta9` | 9 | 4.0.x | 3.0 | `jakarta.xml.bind` |
| `xjc-plugins-jakarta10` | 10 | 4.1.x | 4.0 | `jakarta.xml.bind` |
| `xjc-plugins-jakarta11` | 11 | 4.2.x | 4.0 | `jakarta.xml.bind` |

Wählen Sie das Artefakt nach der Version von Apache CXF bzw. JAXB, mit der Sie den Code erzeugen. In den Beispielen dieses Dokuments ist `${current-jakarta-version}` durch `8`, `9`, `10` oder `11` zu ersetzen.
(Bis Version 2.0.0 gab es nur ein Artefakt namens `xjc-plugins`.)

## Empfehlungen: Kombinationen der Plugin-Optionen

Diese Matrix zeigt für jede Option der informaticum-XJC-Plugins (Zeile), wie sie sich mit jeder anderen Option (Spalte) kombinieren lässt: ob die Kombination möglich ist, ob die Spalten-Option vorausgesetzt oder dringend empfohlen wird, sobald die Zeilen-Option gesetzt ist, oder ob von der Kombination abzuraten ist.

Jede Option wirkt nur, wenn ihr Plugin aktiviert ist (z. B. `-informaticum-xjc-properties`); die `-general-*`-Optionen wirken mit dem Properties- oder dem Construction-Plugin. Ein Plugin, das ohne eine seiner eigenen Optionen aktiviert ist, wird als Warnung gemeldet. Die Empfehlungen folgen den Beschreibungen der Optionen und den Empfehlungsabschnitten am Ende dieses Dokuments.

### Legende

| | |
|---|---|
| ✅ | möglich (unabhängig voneinander) |
| ⚡ | automatisch aktiviert: die Zeilen-Option aktiviert die Spalten-Option |
| 🔗 | vorausgesetzt: ohne die Spalten-Option (oder eine ⛓️-Alternative derselben Zeile) bleibt die Zeilen-Option wirkungslos |
| ⛓️ | Alternative zur 🔗-Option derselben Zeile: sie aktiviert diese Option bzw. erfüllt denselben Zweck |
| ⭐ | dringend empfohlen: die Spalten-Option dazunehmen, sobald die Zeilen-Option gesetzt ist (Fußnoten nennen Bedingungen) |
| ✨ | Alternative zur ⭐-Option derselben Zeile: sie aktiviert diese Option bzw. erfüllt denselben Zweck |
| 💪 | erweitert: nur zusammen mit der Spalten-Option hat die Zeilen-Option ihre weitere Wirkung (siehe Gründe) |
| 🗑️ | wirkungslos: die entfernende Option (`-properties-remove-setters`, `-construction-remove-default-factories`) deaktiviert die andere automatisch, gleich ob sie in der Zeile oder in der Spalte steht |
| ⚠️ | möglich, aber überraschend (siehe Gründe) |
| ⛔ | abzuraten: der generierte Code kompiliert nicht |
| ➖ | dieselbe Option |

### Matrix

Jede Zeile liest sich als: „Ist die Zeilen-Option gesetzt, dann ist die Spalten-Option …“.

| | | `RQ` | `BE` | `BH` | `BT` | `BA` | `BL` | `CD` | `CH` | `CV` | `CB` | `CC` | `CL` | `CU` | `CF` | `CA` | `CW` | `CE` | `CI` | `CK` | `CY` | `CX` | `CR` | `PP` | `PF` | `PG` | `PO` | `PD` | `PI` | `PV` | `PE` | `PN` | `PC` | `PS` | `PT` | `PR` | `PA` | `GI` | `GU` | `GD` | `GP` |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| `-reuse-qnames` | `RQ` | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-boilerplate-equals` | `BE` | ✅ | ➖ | ⚡ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-boilerplate-hashCode` | `BH` | ✅ | ⚡ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-boilerplate-toString` | `BT` | ✅ | ✅ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-boilerplate-toString-abbreviate-texts` | `BA` | ✅ | ✅ | ✅ | ⚡ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-boilerplate-toString-abbreviate-elements` | `BL` | ✅ | ✅ | ✅ | ⚡ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-construction-default-constructor` | `CD` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-construction-hide-default-constructor` | `CH` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⚡ | ➖ | 🔗 | ⛓️ | ✅ | ✅ | ⛓️ | ⛓️ | ⛓️ | ⛓️ | ⛓️ | ⛓️ | ⛓️ | ⛓️ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-construction-values-constructor` | `CV` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⚡ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-construction-basic-constructor` | `CB` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⚡ | ✅ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-construction-copy-constructor` | `CC` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⚡ | ✅ | ✅ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-construction-clone` | `CL` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⛔ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-construction-builder` | `CU` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⚡ | ✅ | ⚡ | ✅ | ✅ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-construction-instance-withers` | `CF` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⚡ | ✅ | ⚡ | ✅ | ✅ | ✅ | ⚡ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-construction-additional-builder-withers` | `CA` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⚡ | ✅ | ⚡ | ✅ | ✅ | ✅ | ⚡ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-construction-binary-builder-withers` | `CW` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⚡ | ✅ | ⚡ | ✅ | ✅ | ✅ | ⚡ | ✅ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-construction-additional-instance-withers` | `CE` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⚡ | ✅ | ⚡ | ✅ | ✅ | ✅ | ⚡ | ✅ | ⚡ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-construction-binary-instance-withers` | `CI` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⚡ | ✅ | ⚡ | ✅ | ✅ | ✅ | ⚡ | ✅ | ✅ | ⚡ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-construction-choice-checks` | `CK` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⚡ | ✅ | ⚡ | ✅ | ✅ | ✅ | ✅ | 💪 | ✅ | ✅ | ✅ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-construction-choice-factories` | `CY` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⚡ | ✅ | ⚡ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-construction-hide-default-factories` | `CX` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ➖ | 🗑️ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-construction-remove-default-factories` | `CR` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | 🗑️ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-properties-private-fields` | `PP` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-properties-final-fields` | `PF` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⭐ | ✨ | ✨ | ✨ | ✨ | ⛔ | ✨ | ✨ | ✨ | ✨ | ✨ | ✨ | ✨ | ✨ | ✅ | ✅ | ✅ | ➖ | ⚡ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⛔ | ⛔ | ⛔ | ⭐ | ⛔ | ✅ | ✅ | ✅ | ✅ |
| `-properties-adopt-getters` | `PG` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⭐¹ | ✨¹ | ✨¹ | ✨¹ | ✨¹ | ✅ | ✨¹ | ✨¹ | ✨¹ | ✨¹ | ✨¹ | ✨¹ | ✨¹ | ✨¹ | ✅ | ✅ | ✅ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-properties-optional-getters` | `PO` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⚡ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⚠️ | ✅ | ✅ | ✅ |
| `-properties-optional-ordefault` | `PD` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | 🔗 | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-properties-final-getters` | `PI` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-properties-binary-views` | `PV` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-properties-schema-documentation` | `PE` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-properties-choice-enums` | `PN` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ➖ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-properties-collection-setters` | `PC` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⛔ | ⭐² | ✨² | ✅ | ✅ | ✅ | ✅ | ✅ | ➖ | ✅ | ✅ | 🗑️ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-properties-adopt-setters` | `PS` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⛔ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ➖ | ✅ | 🗑️ | ✅ | ✅ | ⛓️ | 🔗 | ⛓️ |
| `-properties-final-setters` | `PT` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⛔ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ➖ | 🗑️ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `-properties-remove-setters` | `PR` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | 🗑️ | 🗑️ | 🗑️ | ➖ | 🗑️ | ✅ | ✅ | ✅ | ✅ |
| `-properties-binary-assignments` | `PA` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⛔ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | 🗑️ | ➖ | ✅ | ✅ | ✅ | ✅ |
| `-general-initialise-collections` | `GI` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⭐³ | ✨³ | ✨³ | ✨³ | ✨³ | ✅ | ✨³ | ✨³ | ✨³ | ✨³ | ✨³ | ✨³ | ✨³ | ✨³ | ✅ | ✅ | ✅ | ✅ | ✅ | ⚠️ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ➖ | ✅ | ✅ | ✅ |
| `-general-unmodifiable-collections` | `GU` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⭐ | ✨ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⭐ | ✅ | ✅ | ✅ | ✅ | ➖ | ⚡ | ✅ |
| `-general-defensive-copies` | `GD` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⭐ | ✨ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⭐ | ✅ | ✅ | ✅ | ✅ | ✅ | ➖ | ✅ |
| `-general-pecs-parameters` | `GP` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⭐ | ✨ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ⭐ | ✅ | ✅ | ✅ | ✅ | ✅ | ⚡ | ➖ |

¹ nur zusammen mit `-general-initialise-collections`  
² nur zusammen mit `-general-defensive-copies` (oder einer Option, die sie aktiviert)  
³ nur zusammen mit `-properties-adopt-getters`

### Gründe

- **`-properties-final-fields` ⭐ `-properties-remove-setters`, `-construction-default-constructor`**: Andernfalls kompiliert der generierte Code nicht: Die Setter von `xjc` weisen den finalen Feldern zu, und ohne Konstruktor werden die finalen Felder nicht initialisiert.
- **`-properties-final-fields` ⛔ `-properties-collection-setters`, `-properties-adopt-setters`, `-properties-final-setters`, `-properties-binary-assignments`, `-construction-clone`**: Diese Setter bzw. `#clone()` weisen den finalen Feldern zu, der generierte Code kompiliert deshalb nicht.
- **`-properties-remove-setters` 🗑️ `-properties-collection-setters`, `-properties-adopt-setters`, `-properties-final-setters`, `-properties-binary-assignments`**: Entfernte Setter lassen sich weder erzeugen noch übernehmen noch `final` machen, und keine Zuweisungs-Methode begleitet sie; die entfernende Option hat Vorrang.
- **`-construction-remove-default-factories` 🗑️ `-construction-hide-default-factories`**: Entfernte Factory-Methoden lassen sich nicht verbergen; die entfernende Option hat Vorrang.
- **`-general-defensive-copies`, `-general-unmodifiable-collections`, `-general-pecs-parameters` ⭐ `-properties-adopt-getters`, `-properties-adopt-setters`**: Die allgemeinen Optionen wirken nur auf Code, den die Plugins erzeugen oder übernehmen; ohne diese Optionen geben die Getter von `xjc` weiterhin die internen Collections und Arrays heraus, und die Setter von `xjc` speichern weiterhin die Werte des Aufrufers.
- **`-properties-collection-setters` ⭐ `-properties-adopt-getters`**: Mit defensiven Kopien speichern die Collection-Setter Kopien, die Getter von `xjc` geben aber weiterhin die interne Collection heraus.
- **`-properties-adopt-setters` 🔗 `-general-defensive-copies`**: Ohne defensive Kopien weisen die übernommenen Setter wie bisher zu; die Option bleibt wirkungslos.
- **`-general-initialise-collections` ⭐ `-construction-default-constructor` (mit `-properties-adopt-getters`)**: Nur der Default-Konstruktor initialisiert die Felder; andernfalls liefern die übernommenen Getter jedes Mal eine neue Collection, die nicht gespeichert wird, sodass hinzugefügte Elemente verloren gehen.
- **`-properties-optional-getters` ⚠️ `-general-initialise-collections`**: Mit initialisierten Collections liefern die Collection-Getter den Collection-Typ statt `Optional`, da eine solche Collection nie `null` ist (so gewollt; das Hinzufügen oder Entfernen von `-general-initialise-collections` ändert damit den Rückgabetyp, siehe den Hinweis zu Optional-Gettern mit initialisierten Collections am Ende).
- **`-properties-optional-ordefault` 🔗 `-properties-optional-getters`**: Ohne Optional-Getter gibt es nichts, woraus `#getXxxOrDefault(T)` bzw. `#getXxxOrEmpty()` entstehen könnten; die Option bleibt wirkungslos.
- **`-construction-hide-default-constructor` 🔗 `-construction-values-constructor`**: Der Default-Konstruktor wird nur verborgen, wenn es eine andere Möglichkeit gibt, die Klasse zu instanziieren.
- **`-construction-choice-checks` 💪 `-construction-instance-withers`**: Die Option prüft die Choices immer in den Konstruktoren; nur mit Instanz-Withern ersetzen diese Methoden die gesetzte Alternative.
- **⚡ automatische Aktivierungen**: `-boilerplate-equals` ↔ `-boilerplate-hashCode`; `-boilerplate-toString-abbreviate-texts`, `-boilerplate-toString-abbreviate-elements` → `-boilerplate-toString`; `-construction-additional-instance-withers` → `-construction-additional-builder-withers`; `-construction-binary-instance-withers` → `-construction-binary-builder-withers`; `-construction-instance-withers`, `-construction-additional-builder-withers`, `-construction-binary-builder-withers` → `-construction-builder` → `-construction-values-constructor` → `-construction-default-constructor`; `-construction-choice-checks`, `-construction-choice-factories` → `-construction-values-constructor` → `-construction-default-constructor`; `-construction-hide-default-constructor`, `-construction-basic-constructor`, `-construction-copy-constructor` → `-construction-default-constructor`; `-properties-final-fields`, `-properties-optional-getters` → `-properties-adopt-getters`; `-general-unmodifiable-collections`, `-general-pecs-parameters` → `-general-defensive-copies`.

## Beispielschema

Die Beispiele zu den einzelnen Parametern beruhen auf dem folgenden XML-Schema, erzeugt in das Paket `example` (d. h. mit den `xjc`-Argumenten `-p example`). Es deklariert eine Klasse `Person` mit dem Pflichtfeld `name`, dem optionalen Feld `email`, dem Collection-Feld `nicknames` und dem optionalen Array-Feld `photo` (Binärdaten, d. h. `byte[]`):

```xml
<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" targetNamespace="urn:example" xmlns="urn:example" elementFormDefault="qualified">
  <xs:element name="person" type="Person"/>
  <xs:complexType name="Person">
    <xs:sequence>
      <xs:element name="name" type="xs:string"/>
      <xs:element name="email" type="xs:string" minOccurs="0">
        <xs:annotation>
          <xs:documentation>The preferred address of the person.</xs:documentation>
        </xs:annotation>
      </xs:element>
      <xs:element name="nicknames" type="xs:string" minOccurs="0" maxOccurs="unbounded"/>
      <xs:element name="photo" type="xs:base64Binary" minOccurs="0"/>
    </xs:sequence>
  </xs:complexType>
</xs:schema>
```

Ohne Plugin erzeugt `xjc` daraus die folgende Klasse (ohne Javadoc):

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

## Verwendung ohne Apache CXF

Die folgenden Abschnitte zeigen die Konfiguration des `cxf-codegen-plugin`. `xjc` findet die Plugins aber auch in jedem anderen Kontext, sofern sie in seinem Klassenpfad liegen, zusammen mit ihrer Abhängigkeit SLF4J (sonst lehnt `xjc` ihre Argumente als unbekannt ab). Die `xjc`-Argumente bleiben dieselben.

Beim `jaxb-maven-plugin` (dem Nachfolger des `maven-jaxb2-plugin`) haben die Plugins eine eigene Stelle:

```xml
<plugin>
  <groupId>org.jvnet.jaxb</groupId>
  <artifactId>jaxb-maven-plugin</artifactId>
  <version>2.0.16</version>
  <executions>
    <execution>
      <goals>
        <goal>generate</goal>
      </goals>
      <configuration>
        <generatePackage>example</generatePackage>
        <args>
          <arg>-informaticum-xjc-construction</arg>
          <arg>-construction-builder</arg>
        </args>
        <plugins>
          <plugin>
            <groupId>de.informaticum.xjc</groupId>
            <artifactId>xjc-plugins-jakarta${current-jakarta-version}</artifactId>
            <version>${current-project-version}</version>
          </plugin>
        </plugins>
      </configuration>
    </execution>
  </executions>
</plugin>
```

Beim `jaxb2-maven-plugin` sind die Plugins eine Abhängigkeit des Maven-Plugins:

```xml
<plugin>
  <groupId>org.codehaus.mojo</groupId>
  <artifactId>jaxb2-maven-plugin</artifactId>
  <version>2.5.0</version>
  <dependencies>
    <dependency>
      <groupId>de.informaticum.xjc</groupId>
      <artifactId>xjc-plugins-jakarta${current-jakarta-version}</artifactId>
      <version>${current-project-version}</version>
    </dependency>
  </dependencies>
  <executions>
    <execution>
      <goals>
        <goal>xjc</goal>
      </goals>
      <configuration>
        <packageName>example</packageName>
        <arguments>
          <argument>-informaticum-xjc-construction</argument>
          <argument>-construction-builder</argument>
        </arguments>
      </configuration>
    </execution>
  </executions>
</plugin>
```

Beide Versionen gehören zu JAXB 2 (`javax.xml.bind`), ebenso wie diese Plugins.

Auf der Kommandozeile (`[...]` sind die weiteren Abhängigkeiten von `jaxb-xjc`; `jaxb-runtime` braucht `xjc` für Schemas mit Annotationen; das Zielverzeichnis muss vorhanden sein):

```bash
mkdir -p target/generated
java -cp "xjc-plugins.jar:slf4j-api.jar:jaxb-xjc.jar:jaxb-runtime.jar:[...]" com.sun.tools.xjc.XJCFacade \
     -d target/generated -p example person.xsd \
     -informaticum-xjc-construction -construction-builder
```

Mit Apache Ant (der Klassenpfad `xjc.classpath` enthält dieselben Dateien):

```xml
<taskdef name="xjc" classname="com.sun.tools.xjc.XJC2Task" classpathref="xjc.classpath"/>
<target name="generate">
  <mkdir dir="target/generated"/>
  <xjc schema="person.xsd" destdir="target/generated" package="example">
    <arg line="-informaticum-xjc-construction -construction-builder"/>
  </xjc>
</target>
```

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
      <artifactId>xjc-plugins-jakarta${current-jakarta-version}</artifactId>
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

* `-reuse-qnames`: Ändert die Sichtbarkeit der QName-Konstanten auf `public`, sowohl in den Object-Factories als auch in den Element-Klassen (globale JAXB-Binding-Anpassung `generateElementClass="true"`). Standard: false

Falls Sie Maven und das CXF-Plugin verwenden, lautet die Konfiguration:

```xml
<plugin>
  <groupId>org.apache.cxf</groupId>
  <artifactId>cxf-codegen-plugin</artifactId>
  <version>${current-cxf-version}</version>
  <dependencies>
    <dependency>
      <groupId>de.informaticum.xjc</groupId>
      <artifactId>xjc-plugins-jakarta${current-jakarta-version}</artifactId>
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

### Parameter im Einzelnen

Alle Beispiele beruhen auf dem [Beispielschema](#beispielschema). (Javadoc ist weggelassen, und `[...]` steht für unveränderten Code.)

#### `-reuse-qnames`

Die `QName`-Konstanten der Object-Factories werden `public`. Mit der globalen Binding-Anpassung `generateElementClass="true"` gilt das auch für die Konstante `NAME` jeder Element-Klasse, da `xjc` den `QName` der globalen Elemente dorthin verlegt.

Ohne diesen Parameter (`-informaticum-xjc-reuse`):

```java
public class ObjectFactory {

    private final static QName _Person_QNAME = new QName("urn:example", "person");

    [...]

}
```

Mit diesem Parameter (`-informaticum-xjc-reuse -reuse-qnames`):

```java
public class ObjectFactory {

    public final static QName _Person_QNAME = new QName("urn:example", "person");

    [...]

}
```

## Boilerplate-Plugin

Den generierten Klassen fehlen einige gängige Methoden, z. B. `equals(Object)`, `hashCode()` und `toString()`.

Dieses Plugin erzeugt solchen Boilerplate-Code.
Legen Sie das Plugin einfach in den Classpath von [`wsdl2java`](https://cxf.apache.org/docs/wsdl-to-java.html) und aktivieren Sie es über das `xjc`-Argument `-informaticum-xjc-boilerplate`.
Die Parameter des Plugins sind:

* `-boilerplate-equals`: Erzeugt die Methode `#equals(Object)` (aktiviert automatisch die Option `-boilerplate-hashCode`). Standard: false
* `-boilerplate-hashCode`: Erzeugt die Methode `#hashCode()` (aktiviert automatisch die Option `-boilerplate-equals`). Standard: false
* `-boilerplate-toString`: Erzeugt die Methode `#toString()`. Standard: false
* `-boilerplate-toString-abbreviate-texts <max> <first> <last>`: Kürzt lange Texte in der Methode `toString()`, auch solche in Collections und Arrays (aktiviert automatisch die Option `-boilerplate-toString`): Von einem Text mit mehr als `max` Zeichen werden nur die `first` ersten und die `last` letzten ausgegeben (z. B. `Quarterly ... 2026` bei `16 10 5`). Sensible Daten werden dadurch nicht verborgen. Standard: false
* `-boilerplate-toString-abbreviate-elements <max> <first> <last>`: Kürzt große Collections und Arrays (auch Binärdaten) in der Methode `toString()` (aktiviert automatisch die Option `-boilerplate-toString`): Von einer Collection oder einem Array mit mehr als `max` Elementen werden nur die `first` ersten und die `last` letzten ausgegeben (z. B. `[abc, def, ghi, ..., uvw, xyz]` bei `7 3 2`). Sensible Daten werden dadurch nicht verborgen. Standard: false

Falls Sie Maven und das CXF-Plugin verwenden, lautet die Konfiguration:

```xml
<plugin>
  <groupId>org.apache.cxf</groupId>
  <artifactId>cxf-codegen-plugin</artifactId>
  <version>${current-cxf-version}</version>
  <dependencies>
    <dependency>
      <groupId>de.informaticum.xjc</groupId>
      <artifactId>xjc-plugins-jakarta${current-jakarta-version}</artifactId>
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
public class Person {

    @XmlElement(required = true)
    protected String name;
    protected String email;
    protected List<String> nicknames;
    protected byte[] photo;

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

    @Override
    public String toString() {
        return new StringJoiner(", ", "Person[", "]").add(("Name: "+ Objects.toString(this.name))).add(("Email: "+ Objects.toString(this.email))).add(("Nicknames: "+ Objects.toString(this.nicknames))).add(("Photo: "+ Arrays.toString(this.photo))).toString();
    }

}
```

### Parameter im Einzelnen

Alle Beispiele beruhen auf dem [Beispielschema](#beispielschema). (Javadoc ist weggelassen, und `[...]` steht für unveränderten Code.)

#### `-boilerplate-equals`

Erzeugt `#equals(Object)` auf Basis aller Felder. Da `#equals(Object)` und `#hashCode()` zueinander passen müssen, wird auch `-boilerplate-hashCode` aktiviert.

`JAXBElement` überschreibt weder `#equals(Object)` noch `#hashCode()` noch `#toString()`. Felder, die `JAXBElement`-Werte enthalten können (Reference-Properties, z. B. ein optionales `nillable` Element, eine Element-Referenz, eine Substitutionsgruppe, eine wiederholte Choice aus Elementen desselben Typs, Mixed Content oder eine Wildcard mit `lax`), werden deshalb über eine zusätzliche private Methode `contentEquals(Object, Object)` (bzw. `contentHashCode(Object)`) verglichen: Zwei `JAXBElement`s sind gleich, wenn Elementname, deklarierter Typ, `nil`-Zustand und Wert gleich sind; der Scope zählt nicht, da er im XML-Dokument nicht vorkommt. Listen werden Element für Element ebenso verglichen. Dasselbe gilt für Listen mit Binärdaten (z. B. `List<byte[]>`), da auch Arrays keine dieser Methoden überschreiben: Binärdaten werden Byte für Byte verglichen. Zwei aus demselben Dokument unmarshallte Instanzen sind damit gleich.
Ebenso werden DOM-Elemente (`org.w3c.dom.Element`), also der Inhalt einer Wildcard (`xs:any`) und eines Elements ohne Typ (`xs:anyType`, `xs:anySimpleType`), über eine zusätzliche private Methode `domEquals(Element, Element)` im Sinne der XML-Namensräume verglichen (nur in Klassen mit einem solchen Element): nach Namensraum-URI und lokalem Namen (nicht nach Präfix), nach ihren Attributen (unabhängig von deren Reihenfolge und von Namensraum-Deklarationen, da JAXB alle gültigen Namensraum-Deklarationen an das Element kopiert) und nach ihren Kindern (Text einschließlich Whitespace).

Auch die Attribute einer Attribut-Wildcard (`xs:anyAttribute`, d. h. die Map `otherAttributes`) werden verglichen.

Ohne diesen Parameter (`-informaticum-xjc-boilerplate`):

```java
public class Person {

    [...]

    // (kein #equals(Object) und kein #hashCode(), d. h. es gelten die identitätsbasierten Methoden von Object)

}
```

Mit diesem Parameter (`-informaticum-xjc-boilerplate -boilerplate-equals`):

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

Erzeugt `#hashCode()` auf Basis aller Felder. Da `#equals(Object)` und `#hashCode()` zueinander passen müssen, wird auch `-boilerplate-equals` aktiviert (das Ergebnis gleicht also dem von `-boilerplate-equals`).

Ohne diesen Parameter (`-informaticum-xjc-boilerplate`):

```java
public class Person {

    [...]

    // (kein #equals(Object) und kein #hashCode(), d. h. es gelten die identitätsbasierten Methoden von Object)

}
```

Mit diesem Parameter (`-informaticum-xjc-boilerplate -boilerplate-hashCode`):

```java
public class Person {

    [...]

    @Override
    public int hashCode() {
        return Arrays.hashCode(new int[] {Arrays.hashCode(this.photo), Arrays.hashCode(new Object[] {this.name, this.email, this.nicknames })});
    }

    [...] // #equals(Object), siehe -boilerplate-equals

}
```

#### `-boilerplate-toString`

Erzeugt `#toString()`, das alle Felder auflistet.

Ein `JAXBElement`-Wert (siehe `-boilerplate-equals`) erscheint über eine zusätzliche private Methode `contentToString(Object)` als lokaler Elementname mit Wert (oder `nil`), z. B. `Nickname: nickname=JD` oder `HomeOrWork: [home=A, work=B]`, ebenso Binärdaten in einer Liste, z. B. `Attachment: [[1, 2], [3]]`. Ein DOM-Element einer Wildcard oder eines Elements ohne Typ erscheint als lokaler Name mit Textinhalt, z. B. `Any: gift=red`.

Ohne diesen Parameter (`-informaticum-xjc-boilerplate`):

```java
public class Person {

    [...]

    // (kein #toString(), d. h. es gilt die Methode von Object)

}
```

Mit diesem Parameter (`-informaticum-xjc-boilerplate -boilerplate-toString`):

```java
public class Person {

    [...]

    @Override
    public String toString() {
        return new StringJoiner(", ", "Person[", "]").add(("Name: "+ Objects.toString(this.name))).add(("Email: "+ Objects.toString(this.email))).add(("Nicknames: "+ Objects.toString(this.nicknames))).add(("Photo: "+ Arrays.toString(this.photo))).toString();
    }

}
```

#### `-boilerplate-toString-abbreviate-texts`

Die drei Zahlen folgen als eigene `xjc`-Argumente; `first` und `last` dürfen zusammen nicht größer als `max` sein. Mit `0` als `last` bleibt nur der Anfang. Mit `16 10 5` sieht die Ausgabe so aus:

| Wert | Ausgabe |
|---|---|
| ein Text mit höchstens 16 Zeichen | `Quarterly report` |
| ein längerer Text | `Quarterly ... 2026` (für `Quarterly report 2026`) |
| Texte in einer Collection oder einem Array | `[Quarterly report, Quarterly ... 2026]` |

Zahlen, Datumswerte und Enum-Konstanten werden immer vollständig ausgegeben, und die Instanzen generierter Klassen kürzen ihre eigenen Werte. Zur Anzahl der Elemente siehe `-boilerplate-toString-abbreviate-elements`.
Die Ausgabe enthält weiterhin Anfang und Ende jedes Textes, z. B. die letzten Ziffern einer Kontonummer. Diese Option ist daher kein Mittel, um sensible Daten zu schützen.

Ohne diesen Parameter (`-informaticum-xjc-boilerplate -boilerplate-toString`):

```java
public class Person {

    [...]

    @Override
    public String toString() {
        return new StringJoiner(", ", "Person[", "]").add(("Name: "+ Objects.toString(this.name))).add(("Email: "+ Objects.toString(this.email))).add(("Nicknames: "+ Objects.toString(this.nicknames))).add(("Photo: "+ Arrays.toString(this.photo))).toString();
    }

}
```

Mit diesem Parameter (`-informaticum-xjc-boilerplate -boilerplate-toString -boilerplate-toString-abbreviate-texts 100 40 20`):

```java
public class Person {

    [...]

    @Override
    public String toString() {
        return new StringJoiner(", ", "Person[", "]").add(("Name: "+ abbreviate(this.name))).add(("Email: "+ abbreviate(this.email))).add(("Nicknames: "+ abbreviate(this.nicknames))).add(("Photo: "+ Arrays.toString(this.photo))).toString();
    }

    private static String abbreviate(final Object value) {
        if (value instanceof String) {
            final String text = ((String) value);
            if (text.codePointCount(0, text.length())<= 100) {
                return text;
            }
            return ((text.substring(0, text.offsetByCodePoints(0, 40))+"...")+ text.substring(text.offsetByCodePoints(text.length(), -20)));
        }
        if (value instanceof Collection) {
            final StringJoiner items = new StringJoiner(", ", "[", "]");
            for (Object item: ((Collection<?> ) value)) {
                items.add(abbreviate(item));
            }
            return items.toString();
        }
        return Objects.toString(value);
    }

}
```

#### `-boilerplate-toString-abbreviate-elements`

Große Collections und binäre Dokumente machen die Ausgabe sonst für Log-Dateien unbrauchbar. Die drei Zahlen folgen als eigene `xjc`-Argumente; `first` und `last` dürfen zusammen nicht größer als `max` sein. Mit `0` als `last` bleibt nur der Anfang. Mit `7 3 2` sieht die Ausgabe so aus:

| Wert | Ausgabe |
|---|---|
| eine Collection oder ein Array mit höchstens 7 Elementen | `[abc, def, ghi]` |
| eine größere Collection, ein größeres Array | `[abc, def, ghi, ..., uvw, xyz]` |
| Binärdaten mit mehr als 7 Bytes, auch in einer Collection | `[37, 80, 68, ..., 70, 10]` |

Jedes Element wird vollständig ausgegeben, sofern es nicht selbst eine Collection oder ein Array ist. Um auch lange Texte zu kürzen, ergänzen Sie `-boilerplate-toString-abbreviate-texts`.

Ohne diesen Parameter (`-informaticum-xjc-boilerplate -boilerplate-toString`):

```java
public class Person {

    [...]

    @Override
    public String toString() {
        return new StringJoiner(", ", "Person[", "]").add(("Name: "+ Objects.toString(this.name))).add(("Email: "+ Objects.toString(this.email))).add(("Nicknames: "+ Objects.toString(this.nicknames))).add(("Photo: "+ Arrays.toString(this.photo))).toString();
    }

}
```

Mit diesem Parameter (`-informaticum-xjc-boilerplate -boilerplate-toString -boilerplate-toString-abbreviate-elements 7 3 2`):

```java
public class Person {

    [...]

    @Override
    public String toString() {
        return new StringJoiner(", ", "Person[", "]").add(("Name: "+ Objects.toString(this.name))).add(("Email: "+ Objects.toString(this.email))).add(("Nicknames: "+ abbreviate(this.nicknames))).add(("Photo: "+ abbreviate(this.photo))).toString();
    }

    private static String abbreviate(final Object value) {
        if (value instanceof Collection) {
            final int size = ((Collection<?> ) value).size();
            final StringJoiner items = new StringJoiner(", ", "[", "]");
            int index = 0;
            for (Object item: ((Collection<?> ) value)) {
                if (((size<= 7)||(index< 3))||(index >= (size- 2))) {
                    items.add(abbreviate(item));
                } else {
                    if (index == 3) {
                        items.add("...");
                    }
                }
                index = (index + 1);
            }
            return items.toString();
        }
        if ((value!= null)&&value.getClass().isArray()) {
            final int length = Array.getLength(value);
            final StringJoiner elements = new StringJoiner(", ", "[", "]");
            for (int position = 0; (position<length); position ++) {
                if ((length > 7)&&(position == 3)) {
                    elements.add("...");
                    position = (length- 3);
                } else {
                    elements.add(abbreviate(Array.get(value, position)));
                }
            }
            return elements.toString();
        }
        return Objects.toString(value);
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
* `-construction-values-constructor`: Erzeugt einen Konstruktor für alle Werte (aktiviert automatisch die Option `-construction-default-constructor`); wird die Option nur durch eine andere aktiviert, ist der Konstruktor `protected`, solange ein Builder oder eine Factory-Methode je Alternative eine vollständige Instanz erzeugt. Standard: false
* `-construction-basic-constructor`: Erzeugt einen Konstruktor für die Basiswerte, d. h. für alle Pflichtfelder (aktiviert automatisch die Option `-construction-default-constructor`). Standard: false
* `-construction-copy-constructor`: Erzeugt einen Copy-Konstruktor (aktiviert automatisch die Option `-construction-default-constructor`); er kopiert die Werte der Vorlage (z. B. Collections und Arrays) unabhängig von `-general-defensive-copies`, da eine Kopie von ihrer Vorlage unabhängig sein soll. Standard: false
* `-construction-clone`: Erzeugt die Methode `#clone()`. (Überlegen Sie es sich zweimal, bevor Sie diese Option aktivieren. Lesen Sie zum Beispiel Effective Java, 3. Auflage, Item 13: Override clone judiciously.) Hinweis: Für manche Felder liefert die aktuelle generische `clone`-Methode womöglich keinen perfekten tiefen, sondern nur einen flachen Klon; sie kopiert die Werte (z. B. Collections und Arrays) unabhängig von `-general-defensive-copies`, da ein Klon von seinem Original unabhängig sein soll. Standard: false
* `-construction-builder`: Erzeugt einen Builder (aktiviert automatisch die Option `-construction-values-constructor`, der Konstruktor bleibt aber `protected`, sofern diese Option nicht ebenfalls angegeben ist); für einen Typ mit eigener Implementierungsklasse (JAXB-Klassen-Anpassung `implClass`) erzeugt der Builder eine Instanz dieser Klasse über deren Werte-Konstruktor, den diese Klasse bereitstellen muss; der Builder kopiert die übergebenen Werte (z. B. Collections und Arrays) unabhängig von `-general-defensive-copies`, da seine Adder seine Collections verändern und sie daher nie mit dem Aufrufer oder einer Vorlage teilen dürfen. Standard: false
* `-construction-instance-withers`: Erzeugt `#withXyz(T)`-Methoden an der Instanz, die eine neue Instanz liefern (aktiviert automatisch die Option `-construction-builder`, der Builder bleibt aber `protected`, sofern diese Option nicht ebenfalls angegeben ist). Standard: false
* `-construction-additional-builder-withers`: Erzeugt zusätzliche `#addXyz(T)`- und `#removeXyz(T)`-Methoden des Builders für Collection-Felder (aktiviert automatisch die Option `-construction-builder`). Standard: false
* `-construction-binary-builder-withers`: Erzeugt `#withXyzFrom(ByteBuffer)`- und `#withXyzFrom(InputStream)`-Methoden des Builders für `byte[]`-Felder, die die gelesenen Bytes ohne weitere Kopie speichern (aktiviert automatisch die Option `-construction-builder`); wie bei NIO üblich, rückt die Position des Buffers bis zu seinem Limit vor, und der Stream wird bis zu seinem Ende gelesen, aber nicht geschlossen. Standard: false
* `-construction-additional-instance-withers`: Erzeugt `#withAdditionalXyz(T)`- und `#withoutSpecificXyz(T)`-Methoden an der Instanz für Collection-Felder, die eine neue Instanz liefern (aktiviert automatisch die Option `-construction-additional-builder-withers`, der Builder bleibt aber `protected`, sofern diese Option nicht ebenfalls angegeben ist). Standard: false
* `-construction-binary-instance-withers`: Erzeugt `#withXyzFrom(ByteBuffer)`- und `#withXyzFrom(InputStream)`-Methoden an der Instanz für `byte[]`-Felder, die eine neue Instanz liefern (aktiviert automatisch die Option `-construction-binary-builder-withers`, der Builder bleibt aber `protected`, sofern diese Option nicht ebenfalls angegeben ist). Standard: false
* `-construction-choice-checks`: Prüft die Alternativen jeder `xs:choice` im Konstruktor mit allen Werten (aktiviert automatisch die Option `-construction-values-constructor`), im Copy-Konstruktor und damit auch in `#build()` des Builders: Widerspricht die Anzahl gesetzter Alternativen dem Schema, wird eine `IllegalArgumentException` geworfen; außerdem ersetzen die Methoden der Option `-construction-instance-withers` dann die gesetzte Alternative durch die übergebene, d. h. sie setzen alle übrigen Alternativen zurück; eine Choice mit einer Alternative aus mehreren Feldern (d. h. einer Sequenz von Elementen) wird nicht berücksichtigt, was eine Log-Meldung anzeigt. Standard: false
* `-construction-choice-factories`: Erzeugt zu jeder Alternative einer Klasse, deren Inhalt (abgesehen von optionalen Attributen) aus einer einzigen `xs:choice` besteht, eine statische Factory-Methode `#ofXyz(T)` (aktiviert automatisch die Option `-construction-values-constructor`); für ein Element ohne Typ zusätzlich `#ofXyz()`, das ein leeres Element setzt. Standard: false
* `-construction-hide-default-factories`: Verbirgt die Default-Factory-Methoden der Object-Factories (außer für Typen mit eigener Implementierungsklasse, JAXB-Klassen-Anpassung `implClass`, deren Factory-Methode als einzige eine Instanz dieser Klasse erzeugt; mit der globalen Binding-Anpassung `generateValueClass="false"` von JAXB werden die Factory-Methoden neben den Interfaces stattdessen entfernt, da JAXB sie nicht nutzt). Standard: false
* `-construction-remove-default-factories`: Entfernt die Default-Factory-Methoden der Object-Factories (außer für Typen mit eigener Implementierungsklasse, JAXB-Klassen-Anpassung `implClass`, deren Factory-Methode als einzige eine Instanz dieser Klasse erzeugt; deaktiviert automatisch die Option `-construction-hide-default-factories`). Standard: false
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
      <artifactId>xjc-plugins-jakarta${current-jakarta-version}</artifactId>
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

    protected Person(final String name, final String email, final List<String> nicknames, final byte[] photo)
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

    public Person.Builder toBuilder() {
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

### Wo die Parameter wirken

Die Tabelle zeigt, an welchen Stellen jeder Parameter Code erzeugt oder ändert (ohne die Wirkung automatisch aktivierter Parameter).
Eine Methode an der Instanz lässt die Instanz unverändert; die Wither (`#withXyz(T)` usw.) liefern eine neue Instanz. Die Methoden des Builders ändern dagegen den Builder selbst.

| Parameter | Konstruktoren | Methoden an der Instanz | statische Methoden der Klasse | Builder | `ObjectFactory` |
|---|---|---|---|---|---|
| `-construction-default-constructor` | Default-Konstruktor | – | – | – | – |
| `-construction-hide-default-constructor` | Default-Konstruktor | – | – | – | nur mit `generateValueClass="false"` |
| `-construction-values-constructor` | Konstruktor für alle Werte | – | – | – | – |
| `-construction-basic-constructor` | Konstruktor für die Pflichtfelder | – | – | – | – |
| `-construction-copy-constructor` | Copy-Konstruktor | – | – | – | – |
| `-construction-clone` | – | `#clone()` | – | – | – |
| `-construction-builder` | – | `#toBuilder()` | `#builder()` | `#withXyz(T)` | – |
| `-construction-instance-withers` | – | `#withXyz(T)` | – | – | – |
| `-construction-additional-builder-withers` | – | – | – | `#addXyz(T)`, `#removeXyz(T)` | – |
| `-construction-binary-builder-withers` | – | – | – | `#withXyzFrom(…)` | – |
| `-construction-additional-instance-withers` | – | `#withAdditionalXyz(T)`, `#withoutSpecificXyz(T)` | – | – | – |
| `-construction-binary-instance-withers` | – | `#withXyzFrom(…)` | – | – | – |
| `-construction-choice-checks` | Konstruktor für alle Werte, Copy-Konstruktor | Wither ersetzen die gesetzte Alternative | – | `#build()` (über den Konstruktor) | – |
| `-construction-choice-factories` | – | – | `#ofXyz(T)` | – | – |
| `-construction-hide-default-factories` | – | – | – | – | `#createXyz()` |
| `-construction-remove-default-factories` | – | – | – | – | `#createXyz()` |

### Parameter im Einzelnen

Alle Beispiele beruhen auf dem [Beispielschema](#beispielschema). (Javadoc ist weggelassen, und `[...]` steht für unveränderten Code.)

#### `-construction-default-constructor`

Erzeugt einen expliziten Default-Konstruktor, der jedem Feld seinen Anfangswert zuweist.
Mit `-general-initialise-collections` erhalten Collection-Felder eine leere Collection statt `null` (siehe [gemeinsame Parameter](#gemeinsame-parameter-von-construction-plugin-und-properties-plugin)).

Ohne diesen Parameter (`-informaticum-xjc-construction`):

```java
public class Person {

    @XmlElement(required = true)
    protected String name;
    protected String email;
    protected List<String> nicknames;
    protected byte[] photo;

    // (kein Konstruktor, d. h. es gilt der implizite Default-Konstruktor)

    [...]

}
```

Mit diesem Parameter (`-informaticum-xjc-construction -construction-default-constructor`):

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

Ändert die Sichtbarkeit des Default-Konstruktors auf `protected` (und aktiviert `-construction-default-constructor`). Das geschieht nur, wenn es eine andere öffentliche Möglichkeit gibt, die Klasse zu instanziieren, z. B. einen weiteren Konstruktor oder einen Builder; die Beispiele verwenden deshalb zusätzlich `-construction-values-constructor`.

Ohne diesen Parameter (`-informaticum-xjc-construction -construction-values-constructor`):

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

Mit diesem Parameter (`-informaticum-xjc-construction -construction-values-constructor -construction-hide-default-constructor`):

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

Erzeugt einen Konstruktor mit einem Parameter je Feld (und aktiviert `-construction-default-constructor`). Pflichtfelder werden auf `null` geprüft.
Der Konstruktor ist `public`, wenn dieser Parameter angegeben ist. Wird er nur durch einen anderen aktiviert (z. B. durch `-construction-builder`), ist der Konstruktor `protected`, da ihn niemand verlangt hat, aber nur, wenn es einen anderen öffentlichen Weg zu einer vollständigen Instanz gibt, d. h. den Builder oder eine Factory-Methode je Alternative (`-construction-choice-factories`).
Mit `-general-initialise-collections` wird für ein Collection-Feld aus einem übergebenen `null` eine leere Collection; mit `-general-defensive-copies` speichert der Konstruktor Kopien der übergebenen Werte (z. B. von Collections und Arrays); mit `-general-pecs-parameters` akzeptiert er kovariante Collections (siehe [gemeinsame Parameter](#gemeinsame-parameter-von-construction-plugin-und-properties-plugin)).

Ohne diesen Parameter (`-informaticum-xjc-construction`):

```java
public class Person {

    @XmlElement(required = true)
    protected String name;
    protected String email;
    protected List<String> nicknames;
    protected byte[] photo;

    // (kein Konstruktor, d. h. es gilt der implizite Default-Konstruktor)

    [...]

}
```

Mit diesem Parameter (`-informaticum-xjc-construction -construction-values-constructor`):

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

Erzeugt einen Konstruktor mit je einem Parameter nur für die Pflichtfelder (und aktiviert `-construction-default-constructor`); alle anderen Felder erhalten ihren Anfangswert.
Mit `-general-initialise-collections` wird für ein Collection-Feld aus einem übergebenen `null` eine leere Collection, und auch die übrigen Collection-Felder erhalten eine leere Collection statt `null`; mit `-general-defensive-copies` speichert der Konstruktor Kopien der übergebenen Werte (z. B. von Collections und Arrays); mit `-general-pecs-parameters` akzeptiert er kovariante Collections (siehe [gemeinsame Parameter](#gemeinsame-parameter-von-construction-plugin-und-properties-plugin)).

Ohne diesen Parameter (`-informaticum-xjc-construction`):

```java
public class Person {

    @XmlElement(required = true)
    protected String name;
    protected String email;
    protected List<String> nicknames;
    protected byte[] photo;

    // (kein Konstruktor, d. h. es gilt der implizite Default-Konstruktor)

    [...]

}
```

Mit diesem Parameter (`-informaticum-xjc-construction -construction-basic-constructor`):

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

Erzeugt einen Konstruktor, der die Werte einer übergebenen Instanz übernimmt (und aktiviert `-construction-default-constructor`).
Collections und Arrays werden dabei unabhängig von `-general-defensive-copies` kopiert (d. h. flache Kopien), da eine Kopie von ihrer Vorlage unabhängig sein soll, wie ein Klon.

Ohne diesen Parameter (`-informaticum-xjc-construction`):

```java
public class Person {

    @XmlElement(required = true)
    protected String name;
    protected String email;
    protected List<String> nicknames;
    protected byte[] photo;

    // (kein Konstruktor, d. h. es gilt der implizite Default-Konstruktor)

    [...]

}
```

Mit diesem Parameter (`-informaticum-xjc-construction -construction-copy-constructor`):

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
        this.nicknames = ((blueprint.nicknames == null)?null:new ArrayList<>(blueprint.nicknames));
        this.photo = ((blueprint.photo == null)?null:((byte[]) blueprint.photo.clone()));
    }

    [...]

}
```

#### `-construction-clone`

Implementiert `Cloneable` und erzeugt `#clone()`. Collections und Arrays werden kopiert, ihre Elemente nicht (d. h. flache Kopien), unabhängig von `-general-defensive-copies`, da ein Klon von seinem Original unabhängig sein soll.

Ohne diesen Parameter (`-informaticum-xjc-construction`):

```java
public class Person {

    [...]

}
```

Mit diesem Parameter (`-informaticum-xjc-construction -construction-clone`):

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

Erzeugt einen Builder, d. h. eine verschachtelte Klasse `Builder` mit einer `#withXyz(T)`-Methode je Feld, dazu `#builder()` und `#toBuilder()` (und aktiviert `-construction-values-constructor`, den der Builder verwendet). Ist dieser Parameter nicht ebenfalls angegeben, ist der Konstruktor `protected`.
Der Builder kopiert die übergebenen Werte (z. B. Collections und Arrays) unabhängig von `-general-defensive-copies`, da seine Adder seine Collections verändern und sie daher nie mit dem Aufrufer oder mit der Vorlage von `#toBuilder()` teilen dürfen.
`#toBuilder()` prüft die Werte der Instanz nicht. So lässt sich eine unvollständige Instanz (z. B. nach dem Einlesen eines ungültigen Dokuments) vervollständigen: `person.toBuilder().withName("Max").build()`. Einen fehlenden Pflichtwert weist erst `#build()` zurück.
Die Attribute einer Attribut-Wildcard (`xs:anyAttribute`, d. h. die Map `otherAttributes`) sind kein Parameter der Konstruktoren; stattdessen übernimmt der Builder sie mit `#toBuilder()` und ersetzt sie mit `#withOtherAttributes(Map)`.
Mit `-general-initialise-collections` beginnt der Builder mit leeren Collections statt `null`; mit `-general-defensive-copies` kopiert zusätzlich der Konstruktor, den `#build()` aufruft, sodass sich auch Builder und erzeugte Instanz keine Werte teilen; mit `-general-pecs-parameters` akzeptieren die `#withXyz(T)`-Methoden von Collection-Feldern kovariante Collections (siehe [gemeinsame Parameter](#gemeinsame-parameter-von-construction-plugin-und-properties-plugin)).

Ohne diesen Parameter (`-informaticum-xjc-construction`):

```java
public class Person {

    [...]

    // (kein Builder)

}
```

Mit diesem Parameter (`-informaticum-xjc-construction -construction-builder`):

```java
public class Person {

    [...]

    public Person.Builder toBuilder() {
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

#### `-construction-instance-withers`

Erzeugt je Feld eine Methode `#withXyz(T)` an der Instanz, die eine neue Instanz mit dem übergebenen Wert liefert (und aktiviert `-construction-builder`, den diese Methoden verwenden). Ist der Builder nicht ebenfalls verlangt (durch `-construction-builder`, `-construction-additional-builder-withers` oder `-construction-binary-builder-withers`), sind die Klasse `Builder`, `#builder()` und `#toBuilder()` `protected`, und der Konstruktor mit allen Werten ist `public`.
Mit `-general-pecs-parameters` akzeptieren die Methoden von Collection-Feldern kovariante Collections (siehe [gemeinsame Parameter](#gemeinsame-parameter-von-construction-plugin-und-properties-plugin)).

Ohne diesen Parameter (`-informaticum-xjc-construction`):

```java
public class Person {

    [...]

    // (keine Instanz-Wither)

}
```

Mit diesem Parameter (`-informaticum-xjc-construction -construction-instance-withers`):

```java
public class Person {

    [...]

    public Person withName(final String name)
        throws IllegalArgumentException
    {
        return this.toBuilder().withName(name).build();
    }

    public Person withEmail(final String email)
        throws IllegalArgumentException
    {
        return this.toBuilder().withEmail(email).build();
    }

    public Person withNicknames(final List<String> nicknames)
        throws IllegalArgumentException
    {
        return this.toBuilder().withNicknames(nicknames).build();
    }

    [...]

}
```

#### `-construction-additional-builder-withers`

Erzeugt zusätzliche Methoden des Builders, um einzelne Elemente von Collection-Feldern hinzuzufügen und zu entfernen (und aktiviert `-construction-builder`). Zu entsprechenden Methoden an der Instanz siehe `-construction-additional-instance-withers`.

Ohne diesen Parameter (`-informaticum-xjc-construction -construction-builder`):

```java
public class Person {

    [...]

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

Mit diesem Parameter (`-informaticum-xjc-construction -construction-builder -construction-additional-builder-withers`):

```java
public class Person {

    [...]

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

#### `-construction-binary-builder-withers`

Erzeugt im Builder zu jedem `byte[]`-Feld zwei zusätzliche Methoden (hier gezeigt an `#withPhoto(byte[])`), die die Bytes der übergebenen Quelle in ein neues Array lesen und dieses Array ohne weitere Kopie speichern -- während `#withPhoto(byte[])` des Builders das übergebene Array immer kopiert: `#withPhotoFrom(ByteBuffer)` liest die verbleibenden Bytes des Buffers, `#withPhotoFrom(InputStream)` liest den Stream bis zu seinem Ende (und wirft dessen `IOException`).
Wie bei NIO üblich (z. B. `ByteBuffer#put(ByteBuffer)`), rückt die Position des Buffers bis zu seinem Limit vor; der Stream wird nicht geschlossen. Wie die übrigen Methoden des Builders lehnen sie `null` für ein Pflichtfeld ab.
Die Option aktiviert `-construction-builder`. Zu entsprechenden Methoden an der Instanz siehe `-construction-binary-instance-withers`.
Felder anderer Typen mit Binärdaten (z. B. `List<byte[]>` oder `JAXBElement<byte[]>` eines optionalen `nillable`-Elements) werden nicht berücksichtigt.
Mit `-general-defensive-copies` ändern sich diese Methoden nicht; nur der Konstruktor, den `#build()` aufruft, kopiert das Array dann noch einmal (siehe [gemeinsame Parameter](#gemeinsame-parameter-von-construction-plugin-und-properties-plugin)).

Ohne diesen Parameter (`-informaticum-xjc-construction -construction-builder`):

```java
public class Person {

    [...]

    public static class Builder {

        [...]

        public Person.Builder withPhoto(final byte[] photo) {
            this.photo = ((photo == null)?null:((byte[]) photo.clone()));
            return this;
        }

    }

}
```

Mit diesem Parameter (`-informaticum-xjc-construction -construction-builder -construction-binary-builder-withers`):

```java
public class Person {

    [...]

    private static byte[] remainingBytesOf(final ByteBuffer buffer) {
        final byte[] bytes = new byte[buffer.remaining()] ;
        buffer.get(bytes);
        return bytes;
    }

    public static class Builder {

        [...]

        public Person.Builder withPhotoFrom(final ByteBuffer photo) {
            this.photo = ((photo == null)?null:remainingBytesOf(photo));
            return this;
        }

        public Person.Builder withPhotoFrom(final InputStream photo)
            throws IOException
        {
            this.photo = ((photo == null)?null:photo.readAllBytes());
            return this;
        }

    }

}
```

#### `-construction-additional-instance-withers`

Erzeugt Methoden an der Instanz, die einzelne Elemente von Collection-Feldern hinzufügen und entfernen und eine neue Instanz liefern (und aktiviert `-construction-additional-builder-withers`, dessen Methoden des Builders sie verwenden). Die Option ist unabhängig von `-construction-instance-withers`, es gilt aber dieselbe Regel: Der Builder ist `protected`, sofern er nicht ebenfalls verlangt ist.

Ohne diesen Parameter (`-informaticum-xjc-construction -construction-additional-builder-withers`):

```java
public class Person {

    [...]

    public static class Builder {
        [...]
    }

}
```

Mit diesem Parameter (`-informaticum-xjc-construction -construction-additional-builder-withers -construction-additional-instance-withers`):

```java
public class Person {

    [...]

    public Person withAdditionalNicknames(final String nicknames)
        throws IllegalArgumentException
    {
        return this.toBuilder().addNicknames(nicknames).build();
    }

    public Person withoutSpecificNicknames(final String nicknames)
        throws IllegalArgumentException
    {
        return this.toBuilder().removeNicknames(nicknames).build();
    }

    public static class Builder {
        [...]
    }

}
```

#### `-construction-binary-instance-withers`

Erzeugt Methoden an der Instanz, die die Bytes eines `byte[]`-Felds aus der übergebenen Quelle lesen und eine neue Instanz liefern (und aktiviert `-construction-binary-builder-withers`, dessen Methoden des Builders sie verwenden). Die Option ist unabhängig von `-construction-instance-withers`, es gilt aber dieselbe Regel: Der Builder ist `protected`, sofern er nicht ebenfalls verlangt ist.

Ohne diesen Parameter (`-informaticum-xjc-construction -construction-binary-builder-withers`):

```java
public class Person {

    [...]

    public static class Builder {
        [...]
    }

}
```

Mit diesem Parameter (`-informaticum-xjc-construction -construction-binary-builder-withers -construction-binary-instance-withers`):

```java
public class Person {

    [...]

    public Person withPhotoFrom(final ByteBuffer photo)
        throws IllegalArgumentException
    {
        return this.toBuilder().withPhotoFrom(photo).build();
    }

    public Person withPhotoFrom(final InputStream photo)
        throws IOException, IllegalArgumentException
    {
        return this.toBuilder().withPhotoFrom(photo).build();
    }

    public static class Builder {
        [...]
    }

}
```

#### `-construction-choice-checks`

Prüft die Alternativen jeder `xs:choice` im Konstruktor mit allen Werten (und aktiviert `-construction-values-constructor`), im Copy-Konstruktor und damit auch in `#build()` des Builders: Widerspricht die Anzahl gesetzter Alternativen dem Schema, wird eine `IllegalArgumentException` geworfen. Der Default-Konstruktor und der Konstruktor für die Pflichtfelder nehmen keine Alternative entgegen und prüfen sie daher nicht.
Mit `-construction-instance-withers` (das die Beispiele zusätzlich verwenden) ersetzen die Wither einer Alternative dann die bisherige, d. h. sie setzen alle übrigen Alternativen zurück, sofern der übergebene Wert nicht `null` ist. Der Builder ersetzt dagegen nichts: Mehrere Alternativen in einer Aufrufkette sind meist ein Versehen.
Eine Choice mit einer Alternative aus mehreren Feldern (d. h. einer Sequenz von Elementen) wird nicht berücksichtigt, was eine Log-Meldung anzeigt; direkt verschachtelte Choices gelten als eine einzige.
Eine leere Collection gilt nicht als gesetzt, der Parameter wirkt daher unabhängig von `-general-initialise-collections` (siehe [gemeinsame Parameter](#gemeinsame-parameter-von-construction-plugin-und-properties-plugin)).
Die Beispiele beruhen auf dem Schema im [Hinweis zu Choices](#hinweis-choices-xschoice), der auch die Verwendung des generierten Codes zeigt.

Ohne diesen Parameter (`-informaticum-xjc-construction -construction-instance-withers`):

```java
public class Payment {

    [...]

    public Payment(final BigDecimal amount, final String iban, final String cardNumber, final String voucher)
        throws IllegalArgumentException
    {
        [...]
        this.iban = iban;
        this.cardNumber = cardNumber;
        this.voucher = voucher;
    }

    public Payment withCardNumber(final String cardNumber)
        throws IllegalArgumentException
    {
        return this.toBuilder().withCardNumber(cardNumber).build();
    }

    [...]

}
```

Mit diesem Parameter (`-informaticum-xjc-construction -construction-instance-withers -construction-choice-checks`):

```java
public class Payment {

    [...]

    public Payment(final BigDecimal amount, final String iban, final String cardNumber, final String voucher)
        throws IllegalArgumentException
    {
        [...]
        this.iban = iban;
        this.cardNumber = cardNumber;
        this.voucher = voucher;
        this.checkChoice();
    }

    private final void checkChoice()
        throws IllegalArgumentException
    {
        final List<String> chosen = new ArrayList<>();
        if (this.iban!= null) {
            chosen.add("iban");
        }
        [...]
        if (chosen.size()!= 1) {
            throw new IllegalArgumentException(((("Exactly one of [iban, cardNumber, voucher] must be set, but found "+ chosen.size())+": ")+ chosen));
        }
    }

    public Payment withCardNumber(final String cardNumber)
        throws IllegalArgumentException
    {
        if (cardNumber == null) {
            return this.toBuilder().withCardNumber(cardNumber).build();
        }
        return this.toBuilder().withIban(null).withVoucher(null).withCardNumber(cardNumber).build();
    }

    [...]

}
```

#### `-construction-choice-factories`

Erzeugt zu jeder Alternative einer Klasse, deren Inhalt aus einer einzigen `xs:choice` besteht, eine statische Factory-Methode `#ofXyz(T)` (und aktiviert `-construction-values-constructor`, den diese Methoden verwenden; ist dieser Parameter nicht ebenfalls angegeben, ist der Konstruktor einer solchen Klasse `protected`). Eine ungültige Anzahl von Alternativen ist damit gar nicht erst möglich. Optionale Attribute neben der Choice bleiben ungesetzt.
Für ein Element ohne Typ (hier `anonymous`) gibt es zusätzlich eine Methode ohne Parameter, die ein leeres Element setzt.
Abstrakte Klassen und Klassen mit weiterem Inhalt neben der Choice werden nicht berücksichtigt.
Wie der Konstruktor speichern die Methoden mit `-general-defensive-copies` Kopien der übergebenen Werte und akzeptieren mit `-general-pecs-parameters` kovariante Collections (siehe [gemeinsame Parameter](#gemeinsame-parameter-von-construction-plugin-und-properties-plugin)).
Die Beispiele beruhen auf der Klasse `Contact` im [Hinweis zu Choices](#hinweis-choices-xschoice), der auch die Verwendung des generierten Codes zeigt.

Ohne diesen Parameter (`-informaticum-xjc-construction`):

```java
public class Contact {

    protected String email;
    protected String phone;
    protected Object anonymous;

    [...]

}
```

Mit diesem Parameter (`-informaticum-xjc-construction -construction-choice-factories`):

```java
public class Contact {

    [...]

    protected Contact(final String email, final String phone, final Object anonymous) {
        [...]
    }

    public static Contact ofEmail(final String email)
        throws IllegalArgumentException
    {
        if (email == null) {
            throw new IllegalArgumentException("Alternative 'email' must not be null!");
        }
        return new Contact(email, null, null);
    }

    public static Contact ofAnonymous() {
        return ofAnonymous(emptyElement("urn:example", "anonymous"));
    }

    [...]

}
```

#### `-construction-hide-default-factories`

Die Default-Factory-Methoden der Object-Factories werden `private`.
JAXB findet sie weiterhin, `JAXBContext.newInstance("…")` mit dem Namen des Pakets funktioniert also unverändert.

Ohne diesen Parameter (`-informaticum-xjc-construction`):

```java
public class ObjectFactory {

    [...]

    public Person createPerson() {
        return new Person();
    }

    [...]

}
```

Mit diesem Parameter (`-informaticum-xjc-construction -construction-hide-default-factories`):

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

Entfernt die Default-Factory-Methoden der Object-Factories (und deaktiviert `-construction-hide-default-factories`).
JAXB findet die Klassen eines Pakets über die Methoden seiner Object-Factory. `JAXBContext.newInstance("…")` mit dem Namen des Pakets kennt eine Klasse daher nur noch, wenn eine andere Factory-Methode (z. B. `createPerson(Person)` eines globalen Elements) oder eine andere bekannte Klasse auf sie verweist; übergeben Sie stattdessen die Klassen selbst (z. B. `JAXBContext.newInstance(Person.class)`) oder nutzen Sie `-construction-hide-default-factories`.

Ohne diesen Parameter (`-informaticum-xjc-construction`):

```java
public class ObjectFactory {

    [...]

    public Person createPerson() {
        return new Person();
    }

    [...]

}
```

Mit diesem Parameter (`-informaticum-xjc-construction -construction-remove-default-factories`):

```java
public class ObjectFactory {

    [...]

    // (kein #createPerson())

}
```

## Properties-Plugin

Die generierten Felder und ihre zugehörigen Getter/Setter-Methoden folgen den JAXB-Konventionen; z. B. gibt es keine Setter-Methoden für Collection-Felder, dafür liefern die Getter-Methoden Live-Listen.

Dieses Plugin fügt den Code von Feldern und ihren zugehörigen Getter/Setter-Methoden hinzu, baut ihn um oder entfernt ihn.
Legen Sie das Plugin einfach in den Classpath von [`wsdl2java`](https://cxf.apache.org/docs/wsdl-to-java.html) und aktivieren Sie es über das `xjc`-Argument `-informaticum-xjc-properties`.
Die Parameter des Plugins sind:

* `-properties-private-fields`: Ändert die Sichtbarkeit der generierten Felder auf `private`; nicht angewendet auf eine Klasse, die eine eigene Implementierungsklasse (JAXB-Klassen-Anpassung `implClass`) erweitert, was eine Warnung meldet. Standard: false
* `-properties-final-fields`: Macht die generierten Felder `final` (aktiviert automatisch die Option `-properties-adopt-getters`); dringend empfohlen zusammen mit `-properties-remove-setters` und einem Konstruktor des Construction-Plugins (z. B. `-construction-default-constructor`), da der generierte Code sonst nicht kompiliert; aus demselben Grund nicht mit `-properties-collection-setters`, `-properties-adopt-setters`, `-properties-binary-assignments` oder `-construction-clone` kombinieren; nicht angewendet auf eine Klasse, die eine eigene Implementierungsklasse (JAXB-Klassen-Anpassung `implClass`) erweitert, was eine Warnung meldet. Standard: false
* `-properties-adopt-getters`: Baut die Getter-Methoden von Collection-Feldern so um, dass sie den Wert unmittelbar zurückgeben, d. h. ohne vorherige implizite Zuweisung an das Feld, falls dessen Wert `null` ist. Standard: false
* `-properties-optional-getters`: Ersetzt den Rückgabetyp `T` der Getter-Methoden optionaler Felder ohne Default-Wert durch `OptionalDouble`/`OptionalInt`/`OptionalLong`/`Optional<T>` (aktiviert automatisch die Option `-properties-adopt-getters`); Hinweis: Mit `-general-initialise-collections` sind Collection-Felder nicht ohne Default-Wert, ihre Getter liefern daher weiterhin den Collection-Typ (nie `null`) statt `Optional`. Standard: false
* `-properties-optional-ordefault`: Erzeugt `#getXxxOrDefault(T)`-Methoden für alle optionalen Getter und außerdem `#getXxxOrEmpty()`-Methoden für alle optionalen Collection-Getter (ohne Wirkung, wenn `-properties-optional-getters` deaktiviert ist). Standard: false
* `-properties-final-getters`: Macht die Getter-Methoden `final`, einschließlich der `isSetXyz()`-Methoden, die XJC wegen der globalen Binding-Anpassung `generateIsSetMethod` erzeugt; nicht angewendet auf eine Klasse, die eine eigene Implementierungsklasse (JAXB-Klassen-Anpassung `implClass`) erweitert, was eine Warnung meldet. Standard: false
* `-properties-binary-views`: Erzeugt `#viewXxxAsByteBuffer()`- und `#viewXxxAsInputStream()`-Methoden für alle `byte[]`-Felder mit Getter-Methode, die den Wert des Felds herausgeben, ohne ihn zu kopieren; wie beim Array, das der Getter liefert, ändert eine Änderung am `ByteBuffer` die Instanz, sofern nicht die Option `-general-defensive-copies` aktiviert ist, mit der der `ByteBuffer` schreibgeschützt ist und der `InputStream` das interne Array nicht herausgibt; ihre Rückgabetypen folgen dem Getter (z. B. `Optional<ByteBuffer>` für `Optional<byte[]>`), und sie sind `final`, wenn der Getter es ist. Standard: false
* `-properties-schema-documentation`: Übernimmt die Dokumentation des Schemas (`xs:documentation`) an der Deklaration eines Elements oder Attributs als Beschreibung der Getter-Methode der Property, während XJC selbst nur diejenige an einem Verweis berücksichtigt (z. B. `<xs:element ref="...">`), die Vorrang hat; besteht eine Property aus mehreren Elementen (z. B. wegen eines wiederholten `<xs:choice>`), listet sie die Dokumentation jedes einzelnen auf; Sonderzeichen werden maskiert, sodass der Text wie im Schema geschrieben erscheint. Standard: false
* `-properties-choice-enums`: Erzeugt zu jeder `xs:choice` ein Enum `Choice` mit einer Konstante je Alternative und eine Methode `#which()`, die die gesetzte Alternative nennt (als `Optional`, wenn das Schema auch keine erlaubt) und bei einem ungültigen Zustand eine `IllegalStateException` wirft; eine Klasse mit mehreren Choices erhält für jede ein Enum und eine Methode, die nach den Alternativen heißen (z. B. `EmailOrPostChoice` und `#whichEmailOrPost()`); eine Choice mit einer Alternative aus mehreren Feldern (d. h. einer Sequenz von Elementen) wird nicht berücksichtigt, was eine Log-Meldung anzeigt. Standard: false
* `-properties-collection-setters`: Erzeugt Setter-Methoden für Collection-Felder (zusammen mit Option `-general-defensive-copies` wird Option `-properties-adopt-getters` dringend empfohlen, da die Getter sonst weiterhin die internen Collections und Arrays herausgeben). Standard: false
* `-properties-adopt-setters`: Baut die Setter-Methoden von Einzelwert-Feldern so um, dass sie eine defensive Kopie des übergebenen Werts speichern (ohne Wirkung, wenn `-general-defensive-copies` deaktiviert ist). Standard: false
* `-properties-final-setters`: Macht die Setter-Methoden `final`, einschließlich der Unset-Methoden, die XJC wegen der globalen Binding-Anpassung `generateIsSetMethod` erzeugt; nicht angewendet auf eine Klasse, die eine eigene Implementierungsklasse (JAXB-Klassen-Anpassung `implClass`) erweitert, was eine Warnung meldet. Standard: false
* `-properties-remove-setters`: Entfernt alle Setter der Properties, einschließlich der Unset-Methoden, die XJC wegen der globalen Binding-Anpassung `generateIsSetMethod` erzeugt (deaktiviert automatisch die Optionen `-properties-final-setters`, `-properties-collection-setters`, `-properties-adopt-setters` und `-properties-binary-assignments`); nicht angewendet auf eine Klasse, die eine eigene Implementierungsklasse (JAXB-Klassen-Anpassung `implClass`) erweitert, was eine Warnung meldet. Standard: false
* `-properties-binary-assignments`: Erzeugt neben den Setter-Methoden aller `byte[]`-Felder `#assignXxxFrom(ByteBuffer)`- und `#assignXxxFrom(InputStream)`-Methoden, die die gelesenen Bytes ohne weitere Kopie speichern; wie bei NIO üblich, rückt die Position des Buffers bis zu seinem Limit vor, und der Stream wird bis zu seinem Ende gelesen, aber nicht geschlossen; sie sind `final`, wenn der Setter es ist (ohne Wirkung für Felder ohne Setter-Methode). Standard: false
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
      <artifactId>xjc-plugins-jakarta${current-jakarta-version}</artifactId>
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
public class Person {

    @XmlElement(required = true)
    protected String name;
    protected String email;
    protected List<String> nicknames;
    protected byte[] photo;

    public String getName() {
        return this.name;
    }

    public void setName(String value) {
        this.name = value;
    }

    public Optional<String> getEmail() {
        return ((this.email == null)?Optional.empty():Optional.of(this.email));
    }

    public void setEmail(String value) {
        this.email = value;
    }

    public Optional<List<String>> getNicknames() {
        return ((this.nicknames == null)?Optional.empty():Optional.of(this.nicknames));
    }

    public Optional<byte[]> getPhoto() {
        return ((this.photo == null)?Optional.empty():Optional.of(this.photo));
    }

    public void setPhoto(byte[] value) {
        this.photo = value;
    }

    public void setNicknames(final List<String> nicknames) {
        this.nicknames = nicknames;
    }

}
```

### Parameter im Einzelnen

Alle Beispiele beruhen auf dem [Beispielschema](#beispielschema). (Javadoc ist weggelassen, und `[...]` steht für unveränderten Code.)

#### `-properties-private-fields`

Die Felder werden `private`.

Ohne diesen Parameter (`-informaticum-xjc-properties`):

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

Mit diesem Parameter (`-informaticum-xjc-properties -properties-private-fields`):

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

Die Felder werden `final` (und `-properties-adopt-getters` wird aktiviert). Hinweis: Finale Felder müssen in jedem Konstruktor genau einmal zugewiesen werden; der generierte Code kompiliert daher nur, wenn die Setter entfernt werden (`-properties-remove-setters`) und Konstruktoren die Felder zuweisen (z. B. die des Construction-Plugins).
Legt XJC ein Collection-Feld schon bei der Deklaration an (globale Binding-Anpassung `collectionType` mit einer anderen Klasse als `java.util.ArrayList`, z. B. `protected List<String> values = new Vector<String>();`), entfällt diese Initialisierung, sobald die Klasse Konstruktoren hat; diese initialisieren das Feld dann (z. B. `this.values = new Vector<>();`).
Hinweis: JAXB belegt die finalen Felder beim Unmarshallen per Reflection. Neuere JDKs schränken das schrittweise ein (JEP 500, „Prepare to Make Final Mean Final“). Wird das zum Problem, verzichte auf diese Option: Mit `-properties-private-fields` und `-properties-remove-setters` bleiben die Instanzen von außen unveränderlich, nur erzwingt der Compiler das innerhalb der Klasse nicht mehr.

Ohne diesen Parameter (`-informaticum-xjc-properties`):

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

Mit diesem Parameter (`-informaticum-xjc-properties -properties-final-fields`):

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

#### `-properties-adopt-getters`

Die Collection-Getter liefern den Wert des Feldes unmittelbar, d. h. ohne dem Feld bei `null` zuvor eine neue Liste zuzuweisen.
Mit `-general-initialise-collections` liefern die Collection-Getter eine leere Collection statt `null`; mit `-general-defensive-copies` liefern die Getter Kopien (z. B. von Collections und Arrays); mit `-general-unmodifiable-collections` liefern die Collection-Getter stattdessen unveränderbare Sichten (siehe [gemeinsame Parameter](#gemeinsame-parameter-von-construction-plugin-und-properties-plugin)).

Ohne diesen Parameter (`-informaticum-xjc-properties`):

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

Mit diesem Parameter (`-informaticum-xjc-properties -properties-adopt-getters`):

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

Die Getter optionaler Felder (ohne Default-Wert) liefern ein `Optional` (und `-properties-adopt-getters` wird aktiviert).
Mit `-general-initialise-collections` behalten die Collection-Getter stattdessen den Collection-Typ, siehe den Hinweis zu Optional-Gettern mit initialisierten Collections am Ende.
Mit `-general-defensive-copies` enthält das `Optional` eine Kopie (z. B. einer Collection oder eines Arrays), mit `-general-unmodifiable-collections` bei Collections stattdessen eine unveränderbare Sicht (siehe [gemeinsame Parameter](#gemeinsame-parameter-von-construction-plugin-und-properties-plugin)).

Ohne diesen Parameter (`-informaticum-xjc-properties`):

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

Mit diesem Parameter (`-informaticum-xjc-properties -properties-optional-getters`):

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

Erzeugt zu jedem optionalen Getter eine zusätzliche Methode `#getXxxOrDefault(T)` und zu jedem optionalen Collection-Getter eine zusätzliche Methode `#getXxxOrEmpty()` (nur zusammen mit `-properties-optional-getters`, das die Beispiele zusätzlich verwenden).
Mit `-general-initialise-collections` entfallen diese Methoden für Collection-Felder, da deren Getter dann kein `Optional` liefern; mit `-general-defensive-copies` liefert `#getXxxOrDefault(T)` eine Kopie des übergebenen Default-Werts, mit `-general-unmodifiable-collections` eine unveränderbare Sicht auf eine übergebene Collection; mit `-general-pecs-parameters` akzeptiert `#getXxxOrDefault(T)` bei Collection-Feldern kovariante Collections (siehe [gemeinsame Parameter](#gemeinsame-parameter-von-construction-plugin-und-properties-plugin)).

Ohne diesen Parameter (`-informaticum-xjc-properties -properties-optional-getters`):

```java
public class Person {

    [...]

    // (nur die optionalen Getter, siehe -properties-optional-getters)

}
```

Mit diesem Parameter (`-informaticum-xjc-properties -properties-optional-getters -properties-optional-ordefault`):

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

Die Getter werden `final` (hier gezeigt an `#getName()`).
Mit der globalen Binding-Anpassung `generateIsSetMethod="true"` werden auch die von XJC erzeugten `isSetXyz()`-Methoden (z. B. `isSetQuantity()`) `final`.

Ohne diesen Parameter (`-informaticum-xjc-properties`):

```java
public class Person {

    [...]

    public String getName() {
        return name;
    }

    [...]

}
```

Mit diesem Parameter (`-informaticum-xjc-properties -properties-final-getters`):

```java
public class Person {

    [...]

    public final String getName() {
        return name;
    }

    [...]

}
```

#### `-properties-binary-views`

Erzeugt zu jedem `byte[]`-Feld mit Getter zwei Sicht-Methoden (hier gezeigt an `#getPhoto()`), die den Wert des Felds herausgeben, ohne ihn zu kopieren: `#viewPhotoAsByteBuffer()` liefert einen neuen `ByteBuffer`, `#viewPhotoAsInputStream()` einen neuen `InputStream`.
Wie beim Array, das der Getter liefert, ändert eine Änderung am `ByteBuffer` die Instanz.
Mit `-general-defensive-copies` kann niemand außerhalb der Instanz den Wert ändern, weiterhin ohne Kopie (während der Getter dann, sofern übernommen, eine Kopie herausgibt): Der `ByteBuffer` ist schreibgeschützt, und der `InputStream` gibt das interne Array nie heraus.
Ihre Rückgabetypen folgen dem Getter (z. B. `Optional<ByteBuffer>` mit `-properties-optional-getters`), ein Feld mit dem Wert `null` wird als sein Default-Wert gesehen (falls vorhanden), und die Methoden sind `final`, wenn der Getter es ist.
Mit `-general-defensive-copies` überschreibt der Stream `#transferTo(OutputStream)`, weil bis Java 25 die Methode von `ByteArrayInputStream` ihr internes Array (also den Wert des Felds) an den übergebenen Stream weitergibt.
Felder anderer Typen mit Binärdaten (z. B. `List<byte[]>` oder `JAXBElement<byte[]>` eines optionalen `nillable`-Elements) werden nicht berücksichtigt.

Ohne diesen Parameter (`-informaticum-xjc-properties`):

```java
public class Person {

    [...]

    public byte[] getPhoto() {
        return photo;
    }

    [...]

}
```

Mit diesem Parameter (`-informaticum-xjc-properties -properties-binary-views`):

```java
public class Person {

    [...]

    public ByteBuffer viewPhotoAsByteBuffer() {
        return ((this.photo == null)?null:ByteBuffer.wrap(this.photo));
    }

    public InputStream viewPhotoAsInputStream() {
        return ((this.photo == null)?null:new ByteArrayInputStream(this.photo));
    }

}
```

Mit diesem Parameter und defensiven Kopien (`-informaticum-xjc-properties -properties-binary-views -general-defensive-copies`):

```java
public class Person {

    [...]

    public ByteBuffer viewPhotoAsByteBuffer() {
        return ((this.photo == null)?null:ByteBuffer.wrap(this.photo).asReadOnlyBuffer());
    }

    public InputStream viewPhotoAsInputStream() {
        return ((this.photo == null)?null:copyFreeInputStreamOf(this.photo));
    }

    private static InputStream copyFreeInputStreamOf(final byte[] bytes) {
        return new ByteArrayInputStream(bytes) {

            @Override
            public synchronized long transferTo(final OutputStream out)
                throws IOException
            {
                // keep until the baseline is Java 25: ByteArrayInputStream#transferTo of earlier JDKs hands its internal array to the given stream
                [...]
            }

        }
        ;
    }

}
```

#### `-properties-schema-documentation`

Der Getter (gleich ob von `xjc` erzeugt oder durch die Option `-properties-adopt-getters` übernommen) wird mit der Dokumentation des Schemas beschrieben; im Beispielschema ist das die Dokumentation des Elements `email`. Ohne Dokumentation bleibt es beim Satz von `xjc` selbst.
Stehen an derselben Deklaration mehrere Dokumentationen (z. B. eine je Sprache), kennt `xjc` nur die letzte.
Besteht eine Property aus mehreren Elementen, stehen deren Dokumentationen als Liste im Javadoc, eingeleitet von der Dokumentation ihrer Gruppe, sofern vorhanden (z. B. `The contacts.` am wiederholten `xs:choice`):

```java
/**
 * The contacts.
 *
 * <ul>
 * <li>{@code fax}: The fax number.</li>
 * <li>{@code mail}: The mail address.</li>
 * </ul>
 [...]
 */
public List<JAXBElement<String>> getFaxOrMail() {
```

Zeichen mit besonderer Bedeutung im Javadoc (`&`, `<`, `>`, `@`) werden maskiert. Das gilt nicht für die Dokumentation an einem Verweis, die `xjc` selbst übernimmt.
`xjc` 4 übernimmt dagegen auch die Dokumentation der Deklarationen und maskiert jede Dokumentation selbst. Dort ergänzt dieser Parameter daher nur die Dokumentationen mehrerer Elemente, je eine pro Zeile statt als HTML-Liste.

Ohne diesen Parameter (`-informaticum-xjc-properties`):

```java
public class Person {

    [...]

    /**
     [...] (der Satz von xjc selbst)
     */
    public String getEmail() {
        return email;
    }

    [...]

}
```

Mit diesem Parameter (`-informaticum-xjc-properties -properties-schema-documentation`):

```java
public class Person {

    [...]

    /**
     * The preferred address of the person.
     *
     [...]
     */
    public String getEmail() {
        return email;
    }

    [...]

}
```

#### `-properties-choice-enums`

Erzeugt zu jeder `xs:choice` ein Enum `Choice` mit einer Konstante je Alternative und eine Methode `#which()`, die die gesetzte Alternative nennt. Die Werte bleiben in den Feldern und werden wie bisher über die Getter gelesen.
Erlaubt das Schema auch, dass keine Alternative gesetzt ist (z. B. durch `minOccurs="0"`), liefert `#which()` ein `Optional<Choice>`. Ein ungültiger Zustand (z. B. nach dem Lesen eines ungültigen Dokuments) führt zu einer `IllegalStateException`.
Hat eine Klasse (einschließlich ihrer Oberklassen) mehrere Choices, erhält jede ein Enum und eine Methode, die nach ihren ersten drei Alternativen heißen (z. B. `EmailOrPostChoice` und `#whichEmailOrPost()`) oder nach ihrer `xs:group`. Dasselbe gilt, wenn der Name `Choice` schon vergeben ist.
Eine Choice mit einer Alternative aus mehreren Feldern (d. h. einer Sequenz von Elementen) wird nicht berücksichtigt, was eine Log-Meldung anzeigt; direkt verschachtelte Choices gelten als eine einzige.
Eine leere Collection gilt nicht als gesetzt, der Parameter wirkt daher unabhängig von `-general-initialise-collections` (siehe [gemeinsame Parameter](#gemeinsame-parameter-von-construction-plugin-und-properties-plugin)).
Die Beispiele beruhen auf dem Schema im [Hinweis zu Choices](#hinweis-choices-xschoice), der auch die Verwendung des generierten Codes zeigt.

Ohne diesen Parameter (`-informaticum-xjc-properties`):

```java
public class Payment {

    protected BigDecimal amount;
    protected String iban;
    protected String cardNumber;
    protected String voucher;

    [...]

}
```

Mit diesem Parameter (`-informaticum-xjc-properties -properties-choice-enums`):

```java
public class Payment {

    [...]

    public Payment.Choice which()
        throws IllegalStateException
    {
        final EnumSet<Payment.Choice> chosen = EnumSet.noneOf(Payment.Choice.class);
        if (this.iban!= null) {
            chosen.add(Payment.Choice.IBAN);
        }
        [...]
        if (chosen.size()!= 1) {
            throw new IllegalStateException(((("Exactly one of [iban, cardNumber, voucher] must be set, but found "+ chosen.size())+": ")+ chosen));
        }
        return chosen.iterator().next();
    }

    public enum Choice {

        IBAN,
        CARD_NUMBER,
        VOUCHER;

    }

}
```

#### `-properties-collection-setters`

Erzeugt einen Setter für jedes Collection-Feld.
Mit `-general-initialise-collections` wird aus einem übergebenen `null` eine leere Collection; mit `-general-defensive-copies` speichert der Setter eine Kopie; mit `-general-pecs-parameters` akzeptiert er kovariante Collections (siehe [gemeinsame Parameter](#gemeinsame-parameter-von-construction-plugin-und-properties-plugin)).

Ohne diesen Parameter (`-informaticum-xjc-properties`):

```java
public class Person {

    [...]

    // (kein Setter für das Collection-Feld, d. h. nur der Getter, der die Live-Liste liefert)

}
```

Mit diesem Parameter (`-informaticum-xjc-properties -properties-collection-setters`):

```java
public class Person {

    [...]

    public void setNicknames(final List<String> nicknames) {
        this.nicknames = nicknames;
    }

    [...]

}
```

#### `-properties-adopt-setters`

Baut die Setter von Einzelwert-Feldern um (hier gezeigt für `#setPhoto(byte[])`), sodass sie eine defensive Kopie des übergebenen Werts speichern, wenn `-general-defensive-copies` aktiviert ist (direkt oder über `-general-unmodifiable-collections`); `null` bleibt erlaubt.
Setter von Feldern ohne Kopie (z. B. vom Typ `String`) bleiben unverändert, und ohne `-general-defensive-copies` bleibt dieser Parameter wirkungslos.

Ohne diesen Parameter (`-informaticum-xjc-properties -general-defensive-copies`):

```java
public class Person {

    [...]

    public void setPhoto(byte[] value) {
        this.photo = value;
    }

    [...]

}
```

Mit diesem Parameter (`-informaticum-xjc-properties -general-defensive-copies -properties-adopt-setters`):

```java
public class Person {

    [...]

    public void setPhoto(byte[] value) {
        this.photo = ((value == null)?null:((byte[]) value.clone()));
    }

    [...]

}
```

#### `-properties-final-setters`

Die Setter werden `final` (hier gezeigt an `#setName(String)`).
Mit der globalen Binding-Anpassung `generateIsSetMethod="true"` werden auch die von XJC erzeugten Unset-Methoden (z. B. `unsetQuantity()`) `final`; dasselbe gilt für Setter mit primitivem Parametertyp zu einem Feld des passenden Wrapper-Typs (z. B. `setQuantity(long)` zu `Long quantity`).

Ohne diesen Parameter (`-informaticum-xjc-properties`):

```java
public class Person {

    [...]

    public void setName(String value) {
        this.name = value;
    }

    [...]

}
```

Mit diesem Parameter (`-informaticum-xjc-properties -properties-final-setters`):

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

Entfernt alle Setter (und deaktiviert `-properties-final-setters`, `-properties-collection-setters`, `-properties-adopt-setters` und `-properties-binary-assignments`).
Mit der globalen Binding-Anpassung `generateIsSetMethod="true"` werden auch die von XJC erzeugten Unset-Methoden (z. B. `unsetQuantity()`) entfernt; dasselbe gilt für Setter mit primitivem Parametertyp zu einem Feld des passenden Wrapper-Typs (z. B. `setQuantity(long)` zu `Long quantity`).

Ohne diesen Parameter (`-informaticum-xjc-properties`):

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

Mit diesem Parameter (`-informaticum-xjc-properties -properties-remove-setters`):

```java
public class Person {

    [...]

    // (keine Setter)

}
```

#### `-properties-binary-assignments`

Erzeugt neben dem Setter jedes `byte[]`-Felds zwei Zuweisungs-Methoden (hier gezeigt an `#setPhoto(byte[])`), die die Bytes der übergebenen Quelle in ein neues Array lesen und dieses Array ohne weitere Kopie speichern -- auch wenn der Setter eine defensive Kopie speichert (`-properties-adopt-setters` und `-general-defensive-copies`): `#assignPhotoFrom(ByteBuffer)` liest die verbleibenden Bytes des Buffers, `#assignPhotoFrom(InputStream)` liest den Stream bis zu seinem Ende (und wirft dessen `IOException`).
Wie bei NIO üblich (z. B. `ByteBuffer#put(ByteBuffer)`), rückt die Position des Buffers bis zu seinem Limit vor; der Stream wird nicht geschlossen. Eine Quelle `null` weist `null` zu, wie der Setter, und die Methoden sind `final`, wenn der Setter es ist.
Felder ohne Setter (z. B. `List<byte[]>` oder alle Felder mit `-properties-remove-setters`, das diese Option deaktiviert) und Felder anderer Typen mit Binärdaten (z. B. `JAXBElement<byte[]>` eines optionalen `nillable`-Elements) werden nicht berücksichtigt.

Ohne diesen Parameter (`-informaticum-xjc-properties`):

```java
public class Person {

    [...]

    public void setPhoto(byte[] value) {
        this.photo = value;
    }

    [...]

}
```

Mit diesem Parameter (`-informaticum-xjc-properties -properties-binary-assignments`):

```java
public class Person {

    [...]

    public void assignPhotoFrom(final ByteBuffer photo) {
        this.photo = ((photo == null)?null:remainingBytesOf(photo));
    }

    private static byte[] remainingBytesOf(final ByteBuffer buffer) {
        final byte[] bytes = new byte[buffer.remaining()] ;
        buffer.get(bytes);
        return bytes;
    }

    public void assignPhotoFrom(final InputStream photo)
        throws IOException
    {
        this.photo = ((photo == null)?null:photo.readAllBytes());
    }

}
```

## Gemeinsame Parameter von Construction-Plugin und Properties-Plugin

Sowohl das Construction-Plugin als auch das Properties-Plugin erzeugen (Feld-)Zuweisungen.
Daher teilen sie sich einige gemeinsame Parameter, die sich auf den Code auswirken, den jedes von ihnen erzeugt.
(Diese Parameter haben keine Wirkung, solange nicht mindestens eines der beiden Plugins aktiviert ist.)
Die gemeinsamen Parameter sind:

* `-general-initialise-collections`: Jedes Mal, wenn eine Collection initialisiert wird, soll der generierte Code eine leere Collection-Instanz anlegen (statt sie `null` zu lassen); jedes Mal, wenn einem Collection-Feld ein übergebener Wert/Parameter zugewiesen wird, soll der generierte Code auf `null` prüfen und stattdessen eine leere Collection-Instanz verwenden; die Felder selbst initialisiert nur der Default-Konstruktor des Construction-Plugins (`-construction-default-constructor`), der zusammen mit `-properties-adopt-getters` dringend empfohlen wird, da diese Getter sonst eine neue Collection-Instanz liefern, die nicht gespeichert wird; zusammen mit `-properties-optional-getters` liefern die Collection-Getter daher den Collection-Typ (nie `null`) statt `Optional`. Standard: false
* `-general-unmodifiable-collections`: Wo immer möglich, soll der generierte Code Collections als unveränderbar behandeln (aktiviert automatisch die Option `-general-defensive-copies`); zusammen ist die gespeicherte Collection eine defensive Kopie, und die Getter geben eine schreibgeschützte Sicht auf sie heraus (keinen Schnappschuss), sodass niemand außerhalb der Instanz ihren Zustand verändern kann. Standard: false
* `-general-defensive-copies`: Wo immer möglich, soll der generierte Code defensive Kopien anlegen; das betrifft die von außen übernommenen Werte (die Werte von Konstruktoren, Settern und Gettern); Duplikate, d. h. Copy-Konstruktor, `#clone()` und Builder, kopieren immer; die Sichten von `-properties-binary-views` werden nicht kopiert, sondern schreibgeschützt; aufgrund der Art, wie Java Instanzen kopiert/klont, liefert der aktuelle generische Code für manche Felder (z. B. mehrdimensionale Arrays) allerdings womöglich keine perfekten tiefen Kopien; die Getter und Setter, die XJC selbst erzeugt, bauen nur die Optionen `-properties-adopt-getters` und `-properties-adopt-setters` des Properties-Plugins um, die dringend empfohlen werden (auch zusammen mit dem Construction-Plugin). Standard: false
* `-general-pecs-parameters`: Wo sinnvoll, werden generische Parameter auf ihre PECS-Variante erweitert (aktiviert automatisch die Option `-general-defensive-copies`). Standard: false

### Parameter im Einzelnen

Alle Beispiele beruhen auf dem [Beispielschema](#beispielschema), erzeugt vom Properties-Plugin mit `-properties-adopt-getters` und `-properties-collection-setters`. (Javadoc ist weggelassen, und `[...]` steht für unveränderten Code.)

#### `-general-initialise-collections`

Collection-Feldern wird nie `null` zugewiesen, sondern stattdessen eine leere Collection. (So weist z. B. auch der Default-Konstruktor des Construction-Plugins dann eine leere Liste zu.)
Legt XJC ein Collection-Feld schon bei der Deklaration an (globale Binding-Anpassung `collectionType` mit einer anderen Klasse als `java.util.ArrayList`), initialisieren die Konstruktoren und Builder dieses Feld immer ebenso, d. h. mit einer leeren Instanz der konfigurierten Collection-Klasse (z. B. `new Vector<>()`), auch ohne diesen Parameter. Auch Kopien behalten die konfigurierte Collection-Klasse (z. B. `values.stream().collect(Collectors.toCollection(java.util.Vector::new))`, da XJC von dieser Klasse nur einen Default-Konstruktor verlangt).

Ohne diesen Parameter (`-informaticum-xjc-properties -properties-adopt-getters -properties-collection-setters`):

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

Mit diesem Parameter (`-informaticum-xjc-properties -properties-adopt-getters -properties-collection-setters -general-initialise-collections`):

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

Die (vom Properties-Plugin umgebauten) Getter liefern unveränderbare Sichten auf Collections. Da eine solche Sicht jede Änderung der zugrunde liegenden Collection widerspiegelt, wird auch `-general-defensive-copies` aktiviert: Die Setter (und Konstruktoren) speichern Kopien, sodass die gespeicherte Collection nie die des Aufrufers ist.
Zusammen kann niemand außerhalb der Instanz ihren Zustand verändern: weder über die übergebene Collection (sie wird kopiert) noch über die herausgegebene (sie ist schreibgeschützt).
Auch der von `#getXxxOrDefault(T)` und `#getXxxOrEmpty()` herausgegebene Default-Wert (siehe `-properties-optional-ordefault`) ist eine unveränderbare Sicht, sodass sich alle Getter einer Property gleich verhalten.
Hinweis: Der Getter gibt eine Sicht heraus, keinen Schnappschuss: Er kopiert die gespeicherte Collection nicht bei jedem Aufruf und würde daher eine Änderung innerhalb der gespeicherten Collection widerspiegeln. Die Plugins verändern eine gespeicherte Collection aber nie, sondern ersetzen sie (z. B. speichert ein Setter eine neue Kopie, und eine zuvor herausgegebene Sicht zeigt weiter den früheren Inhalt); nur `jaxb` selbst fügt beim Unmarshalling die Elemente in die gespeicherte Collection ein.

Ohne diesen Parameter (`-informaticum-xjc-properties -properties-adopt-getters -properties-collection-setters`):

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

Mit diesem Parameter (`-informaticum-xjc-properties -properties-adopt-getters -properties-collection-setters -general-unmodifiable-collections`):

```java
public class Person {

    [...]

    public List<String> getNicknames() {
        return ((this.nicknames == null)?null:Collections.unmodifiableList(this.nicknames));
    }

    public void setNicknames(final List<String> nicknames) {
        this.nicknames = ((nicknames == null)?null:new ArrayList<>(nicknames));
    }

    [...]

}
```

#### `-general-defensive-copies`

Der von den Plugins erzeugte oder umgebaute Code speichert und liefert defensive Kopien veränderlicher Werte, z. B. von Collections und Arrays. Das betrifft die von außen übernommenen Werte (durch Konstruktoren, Setter und Getter); Duplikate (Copy-Konstruktor, `#clone()` und Builder) kopieren immer, siehe die jeweiligen Optionen. Code, den kein Plugin erzeugt oder umbaut, bleibt unverändert, z. B. die von `xjc` selbst erzeugten Setter (hier `#setPhoto(byte[])`), sofern `-properties-adopt-setters` nicht aktiviert ist. (So kopieren z. B. auch die Konstruktoren des Construction-Plugins dann die übergebenen Werte.)
Eine Ausnahme sind die Sichten von `-properties-binary-views`: Sie werden mit diesem Parameter nicht kopiert, sondern schreibgeschützt, siehe die Beispiele dort.

Ohne diesen Parameter (`-informaticum-xjc-properties -properties-adopt-getters -properties-collection-setters`):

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

Mit diesem Parameter (`-informaticum-xjc-properties -properties-adopt-getters -properties-collection-setters -general-defensive-copies`):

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

Collection-Parameter akzeptieren kovariante Collections (nach dem PECS-Prinzip). Da sich eine solche Collection nicht direkt einem Feld zuweisen lässt, wird auch `-general-defensive-copies` aktiviert.

Ohne diesen Parameter (`-informaticum-xjc-properties -properties-adopt-getters -properties-collection-setters`):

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

Mit diesem Parameter (`-informaticum-xjc-properties -properties-adopt-getters -properties-collection-setters -general-pecs-parameters`):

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

## Globale Binding-Anpassungen von JAXB

Einige globale Binding-Anpassungen von JAXB (`<jaxb:globalBindings …/>`, sie gelten für alle Schemas eines `xjc`-Laufs) verändern den von `xjc` erzeugten Code so, dass die Plugins damit umgehen müssen.
Die folgende Tabelle nennt diese Anpassungen und wie sich die Plugins und ihre Optionen abhängig vom Wert der Anpassung verhalten.

| Anpassung | Wert | Wirkung auf die Plugins |
|---|---|---|
| `collectionType` (auch je Property: `<jaxb:property collectionType="…"/>`) | nicht angegeben oder `java.util.ArrayList` | `xjc` legt die Collection erst im Getter an (lazy). Leere Collections und Kopien der Plugins sind Instanzen von `java.util.ArrayList`. |
| | eine andere Collection-Klasse, z. B. `java.util.Vector` oder `java.util.LinkedList` | `xjc` legt die Collection schon bei der Deklaration des Feldes an (z. B. `protected List<String> values = new Vector<String>();`). Die Plugins behalten diese Klasse bei: Leere Collections (z. B. der Konstruktoren, der Adder der Builder und von `-general-initialise-collections`) und Kopien (z. B. von `-general-defensive-copies`, `clone()` und der Builder) sind Instanzen der konfigurierten Klasse; Kopien entstehen per Sammeln in eine neue Instanz (z. B. `values.stream().collect(Collectors.toCollection(java.util.Vector::new))`), da `xjc` von dieser Klasse nur einen Default-Konstruktor verlangt. Die Konstruktoren und Builder initialisieren ein solches Feld wie `xjc`, also nie mit `null`, auch ohne `-general-initialise-collections`. `-properties-final-fields` entfernt die Initialisierung bei der Deklaration, sobald die Klasse Konstruktoren hat (die das Feld dann zuweisen). |
| | `indexed` | Collections werden zu Arrays mit indizierten Zugriffsmethoden von `xjc`. Alle Collection-spezifischen Umbauten überspringen diese Properties, siehe [Indizierte Properties](#indizierte-properties). |
| `generateIsSetMethod` | `true` | `xjc` erzeugt `isSetXyz()` für jede Property und `unsetXyz()` für Collections und für optionale Attribute eines Typs mit primitivem Java-Gegenstück; ein solches Attribut erhält ein Feld vom Wrapper-Typ (z. B. `Long`), aber Getter und Setter vom primitiven Typ (z. B. `setQuantity(long)`). `-properties-final-setters` und `-properties-remove-setters` erfassen auch diese primitiven Setter und die `unsetXyz()`-Methoden; `-properties-final-getters` erfasst auch die `isSetXyz()`-Methoden. |
| `optionalProperty` | `wrapper` (Standard) | Keine besondere Wirkung. |
| | `isSet` | Wie `generateIsSetMethod="true"`. |
| | `primitive` | Kaum verwendbar: Bis Version 3 bricht `xjc` selbst ab, sobald eine optionale Eigenschaft einen Typ ohne primitives Gegenstück hat, z. B. `xs:string` (auch ohne jedes Plugin). |
| `generateValueClass` | `true` (Standard) | Keine besondere Wirkung. |
| | `false` | `xjc` erzeugt je Typ ein Interface (z. B. `Order`) und eine Implementierungsklasse (z. B. `OrderImpl`); das Interface ist die API (die Object-Factory gibt es heraus). Die Plugins bauen die Implementierungsklassen um und passen die Interfaces entsprechend an: Entfernte Setter (`-properties-remove-setters`) werden aus dem Interface entfernt, geänderte Rückgabetypen (`-properties-optional-getters`) deklariert das Interface mit, und neue Methoden (z. B. Collection-Setter, `getXyzOrDefault(…)`, Wither, `clone()`) deklariert das Interface ebenfalls (z. B. `Order withCount(Integer count);`). Parameter eines generierten Typs erhalten den Interface-Typ, und der Wert wird beim Speichern auf den Implementierungstyp gecastet, wie es der Setter von `xjc` tut (z. B. `Order withParent(Base parent);`); eine fremde Implementierung eines solchen Interfaces scheitert daher zur Laufzeit (`ClassCastException`), wie beim Setter von `xjc`. Allein der Builder (`OrderImpl.Builder`, `builder()`, `toBuilder()`) bleibt an der Implementierungsklasse, da er auf die Implementierungsklasse verweist. Mit `-construction-hide-default-constructor` delegiert die Object-Factory neben den Interfaces an diejenige neben den Implementierungsklassen (z. B. `return new catalogue.impl.ObjectFactory().createOrder();`), da nur diese auf die `protected`-Konstruktoren zugreifen kann. `-construction-hide-default-factories` und `-construction-remove-default-factories` entfernen die Factory-Methoden neben den Interfaces; diejenigen neben den Implementierungsklassen, die JAXB als einzige nutzt, werden `private` bzw. entfernt. |
| `fixedAttributeAsConstantProperty` | `true` | Feste Attribute werden zu Konstanten (z. B. `public final static String VERSION = "1.0";`). Die Plugins lassen sie unverändert (keine Konstruktor-Parameter, keine Felder im Builder, nicht Teil von `equals(Object)`/`hashCode()`/`toString()`). |
| `generateElementProperty` | `true` | Properties werden zu `JAXBElement<T>` (wie es `xjc` auch für optionale `nillable` Elemente tut). Die Plugins behandeln sie wie andere Einzelwerte; da `JAXBElement` weder ein Array noch `Cloneable` noch eine Collection ist, kopiert `-general-defensive-copies` es nicht. `-boilerplate-equals`, `-boilerplate-hashCode` und `-boilerplate-toString` verarbeiten sie nach ihrem Inhalt (Elementname, deklarierter Typ, `nil`-Zustand und Wert), wie jedes `JAXBElement`. |
| `javaType` (auch `xjc:javaType`) | ein eigener Java-Typ mit Adapter | Felder erhalten den eigenen Typ. Die Plugins kopieren nur Arrays, `Cloneable`-Typen und Collections; Werte jedes anderen eigenen Typs kopiert `-general-defensive-copies` nicht. |
| `generateElementClass` | `true` | `xjc` erzeugt für jedes globale Element eine zusätzliche Element-Klasse (z. B. `Origin extends JAXBElement<Point>`, auch `Label extends JAXBElement<String>` für ein Element mit einfachem Typ). Die Plugins lassen diese Element-Klassen unberührt, da sie keine Properties haben (nur ihre `QName`-Konstante `NAME` und zwei Konstruktoren), mit Ausnahme von `-reuse-qnames`; die Klassen der Typen (z. B. `Point`) bauen und erweitern die Plugins wie gewohnt. Der `QName` jedes globalen Elements wandert aus der ObjectFactory in seine Element-Klasse (`protected final static QName NAME`); `-reuse-qnames` macht auch diese Konstanten `public`. |

Neben diesen globalen Binding-Anpassungen benennt die Klassen-Anpassung `<jaxb:class implClass="…"/>` eine selbst geschriebene Implementierungsklasse eines generierten Typs (z. B. `MyCustomerImpl extends Customer`), die `xjc` als einzige zu instanziierende Klasse verwendet (z. B. `return new MyCustomerImpl();` in der Object-Factory):
Der Builder des Construction-Plugins (und damit die Instanz-Wither) erzeugt eine Instanz dieser Klasse über deren Werte-Konstruktor, den diese Klasse mit genau denselben Parametern bereitstellen muss (z. B. `public MyCustomerImpl(final String name) { super(name); }`; andernfalls kompiliert der generierte Code nicht).
`-construction-hide-default-factories` und `-construction-remove-default-factories` lassen die Factory-Methode eines solchen Typs bestehen, da sie als einzige eine Instanz dieser Klasse erzeugt.
Da eine solche Klasse die generierte Klasse (und deren generierte Oberklassen) erweitert und oft Getter und Setter überschreibt oder auf Felder zugreift, lassen `-properties-private-fields`, `-properties-final-fields`, `-properties-final-getters`, `-properties-final-setters` und `-properties-remove-setters` jede Klasse aus, die sie erweitert, und eine Warnung nennt die übersprungenen Optionen; alle anderen Klassen bleiben wie gewohnt betroffen.
Hinweis: Die automatischen Aktivierungen und Deaktivierungen dieser Optionen gelten für alle Klassen, auch für eine übersprungene: Mit `-properties-remove-setters` bleiben die erhaltenen Setter einer solchen Klasse so, wie `xjc` sie erzeugt (da die Option `-properties-adopt-setters`, `-properties-collection-setters`, `-properties-final-setters` und `-properties-binary-assignments` deaktiviert), und mit `-properties-final-fields` werden ihre Getter dennoch übernommen (da die Option `-properties-adopt-getters` aktiviert, was die selbst geschriebene Klasse nicht behindert); auch das sagt die Warnung.
Außerdem ändert `-properties-optional-getters` die Rückgabetypen der Getter einer solchen Klasse wie bei jeder anderen Klasse; eine selbst geschriebene Klasse, die einen solchen Getter überschreibt, muss den neuen Rückgabetyp deklarieren (z. B. `Optional<String>`).
`xjc` deklariert ein Feld eines solchen Typs mit der selbst geschriebenen Klasse (z. B. `protected MyCustomerImpl customer;`), Getter und Setter aber mit der generierten Klasse (z. B. `setCustomer(Customer value)`, mit Cast des übergebenen Werts); die Optionen des Properties-Plugins finden diese Getter und Setter über beide Typen.

Die übrigen globalen Binding-Anpassungen brauchen keine besondere Behandlung: Die Namens-Anpassungen (`underscoreBinding`, `enableJavaNamingConventions`, `xjc:simple`) werden automatisch befolgt, da die Plugins die Namen ihrer Methoden (z. B. `withXyz(…)`, `getXyzOrDefault(…)`) aus den Property-Namen von `xjc` ableiten (nur die Methoden für ein einzelnes Element heißen nach diesem Element, wenn `xjc:simple` den Namen der Collection-Property in den Plural setzt, z. B. `addItem(Item item)`, `removeItem(Item item)`, `withAdditionalItem(Item item)` und `withoutSpecificItem(Item item)` zu `items`; ebenso bei einem Attribut mit Listentyp; eine Property aus mehreren Elementen, z. B. `couponsAndVouchers`, behält ihren Namen); Enums bauen die Plugins nicht um (`typesafeEnumClass`, `typesafeEnumBase`, `typesafeEnumMemberName`, `typesafeEnumMaxMembers`); und alle anderen Anpassungen (z. B. `choiceContentProperty`, `mapSimpleTypeDef`, `localScoping`, `serializable`, `xjc:superClass`, `xjc:superInterface`) ändern nur die Typen oder die Struktur, die die Plugins von `xjc` übernehmen.

## Indizierte Properties

Bildet XJC wiederholte Elemente auf Arrays statt auf Listen ab (globale Binding-Anpassung `collectionType="indexed"`), erzeugt es für diese Properties eigene indizierte Getter- und Setter-Methoden (z. B. `getNames()`, `getNames(int)`, `getNamesLength()`, `setNames(String[])`, `setNames(int, String)`).
Diese Methoden kopieren das Array bereits, und der Array-Getter liefert nie `null`.
Deshalb überspringen alle Collection-spezifischen Umbauten indizierte Properties und lassen diese Methoden unverändert: `-properties-adopt-getters` und `-properties-optional-getters` bauen die Getter nicht um, `-properties-collection-setters` fügt keinen Setter hinzu, `-construction-additional-builder-withers` fügt keine Adder-Methoden hinzu, und `-general-initialise-collections` initialisiert die Arrays nicht.
Alle übrigen Optionen (z. B. `-general-defensive-copies` für die Konstruktoren, den Builder und `clone()`) behandeln diese Arrays wie jedes andere Array.

## Generiertes Javadoc

Alle Plugins gemeinsam beschreiben ihre Änderungen in einem einzigen Absatz im Javadoc jeder Klasse, gruppiert nach der Art der Änderung (statt eines Hinweises an jedem Feld und jeder Methode).
Zum Beispiel (`-informaticum-xjc-properties -properties-private-fields -properties-optional-getters -properties-remove-setters`):

```java
/**
 * [...]
 *
 * <p><strong>Implementation Note:</strong> This type has been refactored by <a href="https://github.com/informaticum/xjc">the informaticum's XJC plug-ins</a> during the JAXB/XJC code generating process:<ul>
 * <li>Fields: they are {@code private} now</li>
 * <li>Getters: they have been refactored; the ones of optional fields without a default value return an {@link java.util.Optional} now</li>
 * <li>Setters: they have been removed</li>
 * </ul>
 */
public class Person {
```

Eingebettete Klassen (z. B. der Builder) und die Object-Factories haben einen eigenen Hinweis.
Das Javadoc der Member beschreibt nur, was für ihre Aufrufer wichtig ist, z. B. die Parameter, den Rückgabewert und die Ausnahmen.
Das Javadoc eines umgebauten Getters beginnt mit der ursprünglichen Beschreibung, d. h. mit der Dokumentation des Schemas, soweit `xjc` sie übernimmt (d. h. nur die an einem Verweis, z. B. `<xs:element ref="…">`, nicht die eines direkt deklarierten Elements oder Attributs), sonst mit dem ersten Satz von `xjc` selbst.

## Generierte Annotationen

Alle Plugins (außer dem Trace-Plugin) berücksichtigen zusätzlich die Absicht der `xjc`-Argumente `-mark-generated`, `-noDate` und `-Xann <annotation>`.
Das heißt, wenn `-mark-generated` vor den Argumenten angegeben ist, die diese Plugins aktivieren, wird auch der von diesen Plugins erzeugte oder veränderte Code mit einer `@Generated`-Annotation markiert.
Die Annotation des von diesen Plugins erzeugten (oder umgebauten) Codes verweist auf das jeweilige Plugin; die Annotation des von diesen Plugins veränderten Codes (z. B. auf `private` gesetzte Felder) verweist weiterhin auf `xjc`, nennt aber in ihrem Kommentar das jeweilige Plugin.
Standardmäßig verwenden diese Plugins dieselbe Annotation wie `xjc` selbst, d. h. `javax.annotation.Generated`; eine andere Annotation lässt sich über `-Xann <annotation>` wählen.

Wird `-mark-generated` nach den Argumenten angegeben, die diese Plugins aktivieren, läuft das `-mark-generated`-Plugin von `xjc` nach diesen Plugins.
In diesem Fall annotieren diese Plugins ihren Code gar nicht (sonst würde `xjc` ihn ein zweites Mal annotieren), und `xjc` allein annotiert wie gewohnt, d. h. die Klassen mit ihren Methoden und Feldern, die Enums und die Object-Factories (aber weder Konstruktoren noch verschachtelte Klassen noch die Member von Enums und Object-Factories).
Somit sind die von diesen Plugins erzeugten Methoden als von `xjc` generiert markiert, während die von diesen Plugins erzeugten Konstruktoren und verschachtelten Klassen (z. B. Builder) sowie die von diesen Plugins veränderten Member der Object-Factories gar nicht markiert sind.

Falls Sie Maven und das CXF-Plugin verwenden, können Sie stattdessen die CXF-Option `markGenerated` nutzen (die zusätzlich den Code markiert, den CXF aus der WSDL erzeugt).
Da CXF das `-mark-generated`-Plugin von `xjc` erst nach allen `xjc`-Argumenten aktiviert, gilt dann der zweite Fall.
(Hinweis: Die CXF-Option `suppressGeneratedDate` wirkt sich nicht auf den von `xjc` und von diesen Plugins erzeugten Code aus; verwenden Sie stattdessen das `xjc`-Argument `-noDate`.)
Die Konfiguration lautet:

```xml
<plugin>
  <groupId>org.apache.cxf</groupId>
  <artifactId>cxf-codegen-plugin</artifactId>
  [...]
  <executions>
    <execution>
      [...]
      <configuration>
        <defaultOptions>
          <markGenerated>true</markGenerated>
          <xjcargs>
            <xjcarg>-noDate</xjcarg>
            <xjcarg>-informaticum-xjc-boilerplate</xjcarg>
            <xjcarg>-boilerplate-toString</xjcarg>
          </xjcargs>
        </defaultOptions>
        [...]
      </configuration>
    </execution>
  </executions>
</plugin>
```

Verwenden Sie nicht beides zugleich, die CXF-Option `markGenerated` und das `xjc`-Argument `-mark-generated`; andernfalls annotiert `xjc` jedes Element doppelt (und es wird eine Warnung ausgegeben).

## Empfehlung: Defensive Kopien in den Collection-Settern zusammen mit übernommenen Gettern

Wer Collection-Setter und defensive Kopien erzeugt, also die `xjc`-Argumente `-informaticum-xjc-properties -properties-collection-setters -general-defensive-copies` nutzt, sollte **dringend** zusätzlich `-properties-adopt-getters` angeben.
Ohne diese Option speichern die Setter zwar Kopien, die Getter sind aber weiterhin die von `xjc`: Sie geben die interne Collection (und das interne Array) heraus, sodass jeder Aufrufer den Zustand der Instanz verändern kann.
Um auch Einzelwerte (hier das Array `photo`) als Kopie zu speichern, ist zusätzlich `-properties-adopt-setters` anzugeben; andernfalls speichert `setPhoto(…)` das Array des Aufrufers.

Dieselbe Empfehlung gilt für `-general-unmodifiable-collections`, also für die `xjc`-Argumente `-informaticum-xjc-properties -properties-collection-setters -general-unmodifiable-collections`, da diese Option `-general-defensive-copies` aktiviert.

Generierter Code (`-informaticum-xjc-properties -properties-collection-setters -general-defensive-copies` bzw. `-informaticum-xjc-properties -properties-collection-setters -general-unmodifiable-collections`):

```java
public class Person {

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

    public void setNicknames(final List<String> nicknames) {
        this.nicknames = ((nicknames == null)?null:new ArrayList<>(nicknames));
    }

    [...]

}
```

### `-general-defensive-copies` und `-properties-adopt-getters`

Generierter Code mit der dringend empfohlenen Option (`-informaticum-xjc-properties -properties-collection-setters -general-defensive-copies -properties-adopt-getters`):

```java
public class Person {

    [...]

    public List<String> getNicknames() {
        return ((this.nicknames == null)?null:new ArrayList<>(this.nicknames));
    }

    public byte[] getPhoto() {
        return ((this.photo == null)?null:((byte[]) this.photo.clone()));
    }

    [...]

    public void setNicknames(final List<String> nicknames) {
        this.nicknames = ((nicknames == null)?null:new ArrayList<>(nicknames));
    }

    [...]

}
```

Hinweis: Die übernommenen Getter ändern die Semantik der Collection-Getter: Sie können `null` liefern, und Elemente, die der zurückgegebenen Collection hinzugefügt werden, ändern die Instanz nicht mehr; stattdessen ist der Collection-Setter zu verwenden.

### `-general-unmodifiable-collections` und `-properties-adopt-getters`

Generierter Code mit der dringend empfohlenen Option (`-informaticum-xjc-properties -properties-collection-setters -general-unmodifiable-collections -properties-adopt-getters`):

```java
public class Person {

    [...]

    public List<String> getNicknames() {
        return ((this.nicknames == null)?null:Collections.unmodifiableList(this.nicknames));
    }

    public byte[] getPhoto() {
        return ((this.photo == null)?null:((byte[]) this.photo.clone()));
    }

    [...]

    public void setNicknames(final List<String> nicknames) {
        this.nicknames = ((nicknames == null)?null:new ArrayList<>(nicknames));
    }

    [...]

}
```

Hinweis: Hier gibt der Collection-Getter statt einer Kopie eine unveränderbare Sicht heraus; auch das ist sicher, da der Setter eine eigene Kopie speichert (der Array-Getter gibt weiterhin eine Kopie heraus, da es für Arrays keine unveränderbare Sicht gibt).
Auch dieser Collection-Getter kann `null` liefern, und Elemente der zurückgegebenen Collection hinzuzufügen, wirft eine `UnsupportedOperationException`; stattdessen ist der Collection-Setter zu verwenden.

## Empfehlung: Defensive Kopien mit dem Construction-Plugin

Wer Konstruktoren (oder Builder) mit defensiven Kopien allein mit dem Construction-Plugin erzeugt, also die `xjc`-Argumente `-informaticum-xjc-construction -construction-values-constructor -general-defensive-copies` nutzt, sollte **dringend** zusätzlich das Properties-Plugin mit `-properties-adopt-getters` und `-properties-adopt-setters` angeben.
Ohne diese Optionen speichert der Konstruktor zwar Kopien, Getter und Setter sind aber weiterhin die von `xjc`: Die Getter geben die interne Collection und das interne Array heraus, und der Setter speichert das Array des Aufrufers, sodass jeder Aufrufer den Zustand der Instanz verändern kann.
Dasselbe gilt für `-general-unmodifiable-collections`, da diese Option `-general-defensive-copies` aktiviert (der übernommene Collection-Getter gibt dann statt einer Kopie eine unveränderbare Sicht heraus).

Generierter Code (`-informaticum-xjc-construction -construction-values-constructor -general-defensive-copies`):

```java
public class Person {

    [...]

    public Person(final String name, final String email, final List<String> nicknames, final byte[] photo)
        throws IllegalArgumentException
    {
        [...]
        this.nicknames = ((nicknames == null)?null:new ArrayList<>(nicknames));
        this.photo = ((photo == null)?null:((byte[]) photo.clone()));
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

    public void setPhoto(byte[] value) {
        this.photo = value;
    }

    [...]

}
```

Generierter Code mit den dringend empfohlenen Optionen (`-informaticum-xjc-construction -construction-values-constructor -general-defensive-copies -informaticum-xjc-properties -properties-adopt-getters -properties-adopt-setters`):

```java
public class Person {

    [...]

    public Person(final String name, final String email, final List<String> nicknames, final byte[] photo)
        throws IllegalArgumentException
    {
        [...]
        this.nicknames = ((nicknames == null)?null:new ArrayList<>(nicknames));
        this.photo = ((photo == null)?null:((byte[]) photo.clone()));
    }

    [...]

    public List<String> getNicknames() {
        return ((this.nicknames == null)?null:new ArrayList<>(this.nicknames));
    }

    public byte[] getPhoto() {
        return ((this.photo == null)?null:((byte[]) this.photo.clone()));
    }

    public void setPhoto(byte[] value) {
        this.photo = ((value == null)?null:((byte[]) value.clone()));
    }

    [...]

}
```

Hinweis: Die übernommenen Getter ändern die Semantik der Collection-Getter: Sie können `null` liefern, und Elemente, die der zurückgegebenen Collection hinzugefügt werden, ändern die Instanz nicht mehr.

## Empfehlung: Initialisierte Collections mit Default-Konstruktor

Wer Collections mit den übernommenen Gettern des Properties-Plugins initialisiert, also die `xjc`-Argumente `-informaticum-xjc-properties -properties-adopt-getters -general-initialise-collections` nutzt, sollte **dringend** zusätzlich das Construction-Plugin mit `-construction-default-constructor` angeben.
Ohne diese Option initialisiert kein generierter Code die Collection-Felder, da `-general-initialise-collections` nur Code betrifft, den die Plugins erzeugen oder umbauen: Das Feld bleibt `null`, und der übernommene Getter liefert stattdessen jedes Mal eine neue Collection, die nicht gespeichert wird.
Elemente, die der zurückgegebenen Collection hinzugefügt werden, gehen deshalb verloren:

```java
final Person person = new Person();
person.getNicknames().add("Bob");       // ohne Default-Konstruktor: landet in einer neuen, nicht gespeicherten Liste
person.getNicknames();                  // ohne Default-Konstruktor: [], mit ihm: [Bob]
```

Mit dem Default-Konstruktor wird das Feld mit einer leeren Collection initialisiert (auch wenn `jaxb` eine Instanz unmarshallt), und der übernommene Getter gibt die gespeicherte Collection heraus.
Dasselbe gilt für alle Optionen, die `-construction-default-constructor` aktivieren, z. B. `-construction-values-constructor` oder `-construction-builder`.

Generierter Code (`-informaticum-xjc-properties -properties-adopt-getters -general-initialise-collections`):

```java
public class Person {

    [...]

    protected List<String> nicknames;

    [...]

    public List<String> getNicknames() {
        return ((this.nicknames == null)?new ArrayList<>():this.nicknames);
    }

    [...]

}
```

Generierter Code mit der dringend empfohlenen Option (`-informaticum-xjc-properties -properties-adopt-getters -general-initialise-collections -informaticum-xjc-construction -construction-default-constructor`):

```java
public class Person {

    [...]

    protected List<String> nicknames;

    [...]

    public Person() {
        // below fields are assigned with their according initial value
        this.name = null;
        this.email = null;
        this.nicknames = new ArrayList<>();
        this.photo = null;
    }

    [...]

    public List<String> getNicknames() {
        return ((this.nicknames == null)?new ArrayList<>():this.nicknames);
    }

    [...]

}
```

## Empfehlung: Finale Felder mit entfernten Settern und einem Konstruktor

Wer die generierten Felder `final` macht, also die `xjc`-Argumente `-informaticum-xjc-properties -properties-final-fields` nutzt, sollte **dringend** zusätzlich `-properties-remove-setters` und einen Konstruktor des Construction-Plugins angeben, z. B. `-construction-default-constructor` (oder eine Option, die ihn aktiviert, z. B. `-construction-values-constructor`).
Andernfalls kompiliert der generierte Code nicht: Die von `xjc` erzeugten Setter weisen den finalen Feldern zu, und ohne Konstruktor werden die finalen Felder gar nicht initialisiert.
Aus demselben Grund ist `-properties-final-fields` nicht mit `-properties-collection-setters`, `-properties-adopt-setters`, `-properties-binary-assignments` oder `-construction-clone` zu kombinieren, da auch diese den finalen Feldern zuweisen.

`#clone()` und finale Felder sind grundsätzlich unvereinbar: `Object#clone()` erzeugt die Kopie ohne Konstruktor, deshalb lassen sich die finalen Felder der Kopie danach nicht mehr belegen; ein Klon muss aber seine veränderlichen Werte (z. B. Collections und Arrays) kopieren, um von seinem Original unabhängig zu sein.
Wie Effective Java, 3. Auflage, Item 13 (Override clone judiciously) ausführt, ist die `Cloneable`-Architektur unvereinbar mit finalen Feldern, die auf veränderliche Objekte verweisen.
Die Plugins unterstützen diese Kombination daher nicht; nutzen Sie bei finalen Feldern stattdessen den Copy-Konstruktor (`-construction-copy-constructor`), der die finalen Felder belegt und die Werte ebenfalls kopiert.

Ohne Konstruktor meldet `javac` für jedes finale Feld „variable … not initialized in the default constructor“.

Generierter Code, der nicht kompiliert (`-informaticum-xjc-properties -properties-final-fields -properties-remove-setters`):

```java
public class Person {

    [...]

    protected final String name;

    [...]

    protected final List<String> nicknames;

    [...]

    // (kein Konstruktor, d. h. nur der implizite Default-Konstruktor, der die final-Felder nicht initialisiert)

}
```

Generierter Code mit der dringend empfohlenen Option (`-informaticum-xjc-properties -properties-final-fields -properties-remove-setters -informaticum-xjc-construction -construction-default-constructor`):

```java
public class Person {

    [...]

    protected final String name;

    [...]

    protected final List<String> nicknames;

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

(Mit `-general-initialise-collections` initialisiert der Default-Konstruktor das Collection-Feld mit einer leeren Collection statt mit `null`.)

## Hinweis: Optional-Getter mit initialisierten Collections

Kombiniert man die Optional-Getter des Properties-Plugins mit initialisierten Collections, d. h. die `xjc`-Argumente `-informaticum-xjc-properties -properties-optional-getters -general-initialise-collections`, liefern die Getter der Collection-Felder den Collection-Typ statt eines `Optional`.
Das ist so gewollt: `-properties-optional-getters` baut nur die Getter optionaler Felder **ohne Default-Wert** um, und `-general-initialise-collections` gibt jedem Collection-Feld einen Default-Wert (eine leere Collection).
Eine solche Collection fehlt also nie, sondern ist höchstens leer, und ein `Optional` wäre überflüssig; der Getter liefert stattdessen die Collection (nie `null`).
Die Getter aller übrigen optionalen Felder (z. B. `email`) liefern weiterhin ein `Optional`.
Hinweis: Das Hinzufügen oder Entfernen von `-general-initialise-collections` ändert daher den Rückgabetyp der Collection-Getter, und Code, der sie aufruft, muss angepasst werden (z. B. `person.getNicknames().ifPresent(...)` bzw. `person.getNicknames().forEach(...)`).
(Damit die Collection gespeichert wird, zusätzlich den Default-Konstruktor des Construction-Plugins verwenden, siehe die Empfehlung zu initialisierten Collections oben.)

Generierter Code (`-informaticum-xjc-properties -properties-optional-getters`):

```java
public class Person {

    [...]

    protected String email;
    protected List<String> nicknames;

    [...]

    public Optional<String> getEmail() {
        return ((this.email == null)?Optional.empty():Optional.of(this.email));
    }

    [...]

    public Optional<List<String>> getNicknames() {
        return ((this.nicknames == null)?Optional.empty():Optional.of(this.nicknames));
    }

    [...]

}
```

Generierter Code mit initialisierten Collections (`-informaticum-xjc-properties -properties-optional-getters -general-initialise-collections`):

```java
public class Person {

    [...]

    protected String email;
    protected List<String> nicknames;

    [...]

    public Optional<String> getEmail() {
        return ((this.email == null)?Optional.empty():Optional.of(this.email));
    }

    [...]

    public List<String> getNicknames() {
        return ((this.nicknames == null)?new ArrayList<>():this.nicknames);
    }

    [...]

}
```

## Hinweis: Choices (`xs:choice`)

`xjc` erzeugt für jede Alternative einer `xs:choice` ein eigenes Feld, ohne Zusammenhang zwischen ihnen. Eine Zahlung besteht zum Beispiel aus einem Betrag und **genau einer** von drei Zahlungsarten:

```xml
<xs:complexType name="Payment">
  <xs:sequence>
    <xs:element name="amount" type="xs:decimal"/>
    <xs:choice>
      <xs:element name="iban" type="xs:string"/>
      <xs:element name="cardNumber" type="xs:string"/>
      <xs:element name="voucher" type="xs:string"/>
    </xs:choice>
  </xs:sequence>
</xs:complexType>
```

### Lesen

Ohne `-properties-choice-enums` muss der Benutzer selbst wissen, dass die drei Felder zusammengehören:

```java
if (payment.getIban() != null) {
    transfer(payment.getIban());
} else if (payment.getCardNumber() != null) {
    charge(payment.getCardNumber());
} else {
    redeem(payment.getVoucher());               // null, wenn gar nichts gesetzt ist
}
```

Mit `-properties-choice-enums`, als `switch`-Ausdruck (ab Java 14):

```java
final var receipt = switch (payment.which()) {
    case IBAN        -> transfer(payment.getIban());
    case CARD_NUMBER -> charge(payment.getCardNumber());
    case VOUCHER     -> redeem(payment.getVoucher());
};
```

Mit `-properties-choice-enums`, als klassische `switch`-Anweisung (Java 11):

```java
final Receipt receipt;
switch (payment.which()) {
    case IBAN:
        receipt = transfer(payment.getIban());
        break;
    case CARD_NUMBER:
        receipt = charge(payment.getCardNumber());
        break;
    case VOUCHER:
        receipt = redeem(payment.getVoucher());
        break;
    default:
        throw new IllegalStateException("Unbekannte Zahlungsart: " + payment.which());
}
```

Kommt im Schema eine vierte Zahlungsart hinzu, kompiliert der `switch`-Ausdruck nicht mehr (solange er keinen `default`-Zweig hat, der diese Prüfung abschalten würde). Die `switch`-Anweisung kompiliert weiterhin, und ihr `default`-Zweig wirft erst zur Laufzeit. Die `if`-Kette läuft dagegen still in den falschen Zweig.

Erlaubt das Schema auch, dass keine Alternative gesetzt ist, liefert `#which()` ein `Optional`:

```java
payment.which().ifPresent(choice -> log.info("Zahlungsart: {}", choice));
```

### Erzeugen

```java
final var payment = Payment.builder()
        .withAmount(TEN)
        .withIban("DE02…")
        .withCardNumber("4111…")                // Versehen: zweite Alternative
        .build();
```

Ohne `-construction-choice-checks` bleibt dieses Versehen unentdeckt, bis eine Schema-Validierung oder der Empfänger des Dokuments es bemerkt. Mit `-construction-choice-checks` wirft `#build()` sofort eine `IllegalArgumentException`: „Exactly one of [iban, cardNumber, voucher] must be set, but found 2: [iban, cardNumber]“.

Um die Alternative einer vorhandenen Instanz zu wechseln, dienen die Methoden von `-construction-instance-withers`. Mit `-construction-choice-checks` ersetzen sie die bisherige Alternative:

```java
final var paymentByCard = paymentByIban.withCardNumber("4111…");    // dieselbe Zahlung, aber per Karte statt IBAN
```

Besteht eine Klasse nur aus einer Choice, schließt `-construction-choice-factories` dieses Versehen von vornherein aus:

```xml
<xs:complexType name="Contact">
  <xs:choice>
    <xs:element name="email" type="xs:string"/>
    <xs:element name="phone" type="xs:string"/>
    <xs:element name="anonymous"/>
  </xs:choice>
</xs:complexType>
```

```java
final var byEmail = Contact.ofEmail("jane@example.org");
final var anonymous = Contact.ofAnonymous();                        // ein leeres Element, d. h. <anonymous/>
```

### Grenzen

* Die Setter und JAXB selbst prüfen die Choice nicht: Nach `setIban(...)` und `setCardNumber(...)` oder nach dem Lesen eines ungültigen Dokuments fällt der Fehler erst bei `#which()` auf.
* Eine wiederholte Choice (`maxOccurs="unbounded"`) bildet `xjc` auf eine einzige Liste ab, es gibt also keine Alternativen zu unterscheiden.
* Kommt dasselbe Element in mehreren Choices einer Klasse vor, verzichtet `xjc` auf getrennte Felder: Der gesamte Inhalt landet in einer einzigen Liste `content` (in einer Unterklasse `rest`), und es gibt gar kein `#which()`. Abhilfe: die zweite Choice in ein eigenes Element legen (z. B. `refund`). Umbenannte Properties (`<jaxb:property name="refundIban"/>`) ergeben zwar ebenfalls getrennte Felder, JAXB kann die gleichnamigen Elemente beim Lesen eines Dokuments aber nicht unterscheiden, sodass Werte verloren gehen.
