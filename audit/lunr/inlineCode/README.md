# Ranking mit `inlineCode`

**Die grösste Verbesserung zeigt sich bei Fachbegriffen im Referenzhandbuch.** Für `MANDATORY` steigt Abschnitt 3.6.1 von Rang 33 auf 2. Abschnitt 3.8 erklärt die Bedeutung und die Verwendung bei Erweiterungen und steht jetzt auf Rang 1. Die Zahl der Treffer bleibt bei 44. Im Blog ist der Nutzen kleiner und hängt von der Suchabsicht ab.

Verglichen wird mit dem [Stand direkt vor Einführung des Felds](../nachher/README.md). Beide Generatoren übernehmen den Text der `<code>`-Elemente ausserhalb von `<pre>` zusätzlich in ein eigenes Lunr-Feld. Das Feld hat wie der Volltext Gewicht 1. Biblios verwendet jeweils den eigenen Abschnitt ohne Unterkapitel. Codeblöcke bleiben im Volltext. Es gibt keine Liste bevorzugter Begriffe und keine neue Sortierregel.

## Fachbegriffe

| Auswahl | Ziel auf Rang 1 vorher → neu | Ziel unter den ersten drei vorher → neu | Besser / gleich / schlechter |
|---|---:|---:|---:|
| Biblios, 9 bisherige Begriffe | 1 → 4 | 2 → 6 | 8 / 1 / 0 |
| Biblios, 12 neue Anfragen | 4 → 7 | 8 → 11 | 7 / 5 / 0 |
| Blog DE, 12 neue Anfragen | 7 → 8 | 9 → 10 | 3 / 9 / 0 |

Die [33 Einzelmessungen](fachbegriffe.csv) vergleichen für jede Anfrage die exakte Zieladresse einschliesslich Kapitelanker. Die neun bisherigen Begriffe dienten bereits zur Entwicklung der Idee. Die 24 weiteren Ziele wurden vor dem Rankingvergleich aus den Inhalten ausgewählt. Die Auswahl umfasst Fachausdrücke, Optionen und Beschreibungen in normalem Text. Sie ist auf technische Fragen ausgerichtet. Bei fünf der zwölf Bloganfragen gab es nur einen Treffer, sodass das Ranking dort keinen Unterschied machen konnte.

- Im Referenzhandbuch steigt `EXTENDS` von 32 auf 1 und `BASED ON` von 7 auf 1. Bei `BAG` steigt das Ziel von 27 auf 7 und bei `TOPIC` von 15 auf 4. Beide liegen weiterhin ausserhalb der ersten drei.
- Im Blog steigt der Beitrag zum Modellwechsel bei `IomObject` von 6 auf 1. Bei `ili2gpkg` verbessert sich die Anleitung zur Hop-Integration von 11 auf 7. Andere Beiträge behandeln denselben Begriff ebenfalls.

## Bisherige Aufgaben

| Prüfung | Biblios vorher → neu | Blog vorher → neu |
|---|---:|---:|
| Eindeutiger Titel auf Rang 1 | 424 → 424 von 424 | 148 → 148 von 148 |
| Nachschlagen auf Rang 1 | 12 → 12 von 12 | 12 → 12 von 12 |
| Themenziele gefunden | 18 → 18 von 18 | 22 → 22 von 22 |
| Themenziele unter den ersten drei | 7 → 7 von 18 | 12 → 12 von 22 |

Alle [82 Browserfälle](browser.csv) lieferten dieselben Zieladressen wie [zuvor](../nachher/browser.csv), teilweise in anderer Reihenfolge. Die Kontrolle `MANDATORY` ist auch in der Fachbegriffstabelle enthalten. Bei `Schemaimport` steigt Fall 1.1 von Rang 9 auf 7. Bei `ilivalidator` fällt #29 von 3 auf 5, #43 steigt von 4 auf 3 und #27 von 5 auf 4. Bei der englischen Kontrollanfrage `english title` ändern sich die Plätze 2 und 3. Der [Titeltest](../titeltest.cjs) unter Node.js ergab für alle [572 bisherigen Titel](../nachher/titel.csv) denselben Zielrang und dieselbe Trefferzahl.

## Zusätzliche Kontrolle anhand aller Blog-Tags

Jeder der [234 unterschiedlichen Tags](blog-tags.csv) des deutschen Index wurde als Anfrage eingegeben. Gewertet wurden Beiträge, denen der Autor genau diesen Tag zugewiesen hat. Alle 866 Zuordnungen waren in beiden Läufen auffindbar. Das erste passende Ergebnis stand bei 214 → 212 Anfragen auf Rang 1 und bei 229 → 228 unter den ersten drei. Bei `repository` und `groovy` verschob es sich von 1 auf 2, bei `transformation` von 3 auf 4 und bei `oereb` von 5 auf 6. Tags sind selbst ein Suchfeld. Ein Beitrag ohne den Tag kann inhaltlich passen. Diese Kontrolle misst daher die Auffindbarkeit verschlagworteter Beiträge.

## Daten, Betrieb und Zugriff

- Chromium führte beide Varianten mit dem ausgelieferten JavaScript und Lunr 2.3.9 aus. Nach Entfernen von `inlineCode` waren die neu generierten JSON-Daten in Biblios sowie im deutschen und englischen Blog identisch mit dem Vergleichsstand. Für das Benutzerhandbuch wurde dazu die Version `724e900` von `ili24` aus dem [ersten Audit](../README.md) verwendet. Beim Neuaufbau gab es 40 Warnungen zu fehlenden Bildern.
- 247 von 821 Biblios-Einträgen und 139 von 150 Blogeinträgen pro Sprache enthalten Inline-Code. Unkomprimiert wächst die JSON-Datei in Biblios um 45 146 Bytes (+3,3 %) und pro Blogsprache um 22 574 Bytes (+1,9 %).
- Das Portal liefert das Feld im gefilterten Index mit `private, no-store`. In Chromium wurden Spring-MockMvc-Antworten mit simulierten OIDC-Identitäten wiedergegeben. Ein nur in `inlineCode` vorhandener Testbegriff lieferte für das Gruppenmitglied einen Treffer mit aufrufbarem Ziel. Anonym, ohne Gruppe, nach Sitzungsablauf und beim Zurückgehen nach der Abmeldung gab es keinen Treffer. Ein alter Eintrag ohne das Feld blieb lesbar. Für den Blog wurde eine private Indexantwort simuliert und die erneute Abfrage ohne Zugriff geprüft. Ein produktiver Login wurde nicht durchgeführt.
- 116 Servertests, 19 ausgewählte Biblios-Tests, 25 ausgewählte Blog-Tests und 11 [JavaScript-Tests](../../../thoth-core/src/test/js/search.test.cjs) bestanden. Ein zusätzlicher temporärer Test erzeugte die Portalantworten für Chromium.
- Zum Ausrollen beide Sites neu bauen und das private Biblios-Paket zusammen mit dem passenden Server aktualisieren. Beim statischen Blog muss ein vorgeschalteter Anmeldedienst auch die Suchindizes aller Sprachen schützen und private Antworten mit `Cache-Control: private, no-store` ausliefern.
