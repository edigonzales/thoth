# Wie gut finden Biblios und Blog die richtigen Inhalte?

**Audit vom 29. Dezember 2026 · Thoth `e14abb0` · Lunr.js 2.3.9 · statische Browser-Suche**

**Lunr behalten und zuerst die Verarbeitung der Eingabe korrigieren.** Die Inhalte sind weitgehend vorhanden. Die Suche interpretiert aber Teile gewöhnlicher Titel als Befehle. Besonders im Blog führt ausgerechnet das Kopieren des vollständigen Titels häufig dazu, dass der gesuchte Beitrag aus der Liste verschwindet. Ein kleiner Versuch am selben Index hat die Zahl fehlender eindeutiger Blogtitel von 92 auf 0 gesenkt.

## Vier fachliche Urteile

Nachschlagen und Themensuche zählen gleich viel. Die Stichproben sind unterschiedlich zusammengesetzt. Ein gemeinsamer Punktwert würde die Schwächen verdecken.

| Modul und Aufgabe | Urteil | Beleg aus dem Browser |
|---|---|---|
| Biblios · Nachschlagen | Gut bei bekannten Überschriften in der richtigen Ausgabe, unzuverlässig bei technischen Schreibweisen | 10 von 12 Zielen auf Rang 1. `--disableValidation` und `Überblick` fehlen. |
| Biblios · Themen | Gute Abdeckung, eingeschränkte Vielfalt | Alle 18 vorab benannten Ziele gefunden. Nur 7 davon unter den ersten drei ihrer Anfrage. Bei 4 von 5 Themen stehen zwei Ausgaben desselben Kapitels unter den ersten drei. |
| Blog · Nachschlagen | Schwach, besonders bei Serien und kopierten Titeln | 4 von 12 auf Rang 1, 5 unter den ersten drei, 3 weiter hinten, 4 fehlen. |
| Blog · Themen | Bei vier Themen nützlich, bei einem zentralen Kürzel Totalausfall | 18 von 22 benannten Zielen gefunden, 9 davon unter den ersten drei. Alle vier fehlenden Ziele entfallen auf `ÖREB`. |

### Was sieht jemand, der ein Thema sucht?

Die vorab ausgewählten Ziele messen Abdeckung. Die ersten drei Treffer wurden zusätzlich inhaltlich beurteilt. Ein anderer Beitrag zum gleichen Thema kann ebenfalls passen. Bei mehreren Ausgaben zählt für die Abdeckung die erste passende Ausgabe. Die letzte Spalte nennt die Ränge in der Reihenfolge der Referenzziele in [browser.csv](browser.csv).

| Modul | Eingabe | Treffer | Fachlich passend unter den ersten drei | Ränge der Referenzziele |
|---|---|---:|---|---|
| Biblios | Vererbung | 29 | 3, davon zweimal die Abbildung in ili2db | 1, 8, 4, 6 |
| Biblios | Koordinatensysteme | 22 | 3 | 1, 9, 3 |
| Biblios | Beziehungen | 81 | 3, davon zweimal die Umsetzung in ili2db | 1, 16, 8, 12 |
| Biblios | Schemaimport | 26 | 3, davon zweimal dieselbe Funktionsübersicht | 3, 1, 9 |
| Biblios | Flächen | 20 | 3, davon zweimal das Kapitel des Benutzerhandbuchs | 1, 5, 6, 4 |
| Blog | Bezugsrahmenwechsel | 9 | 3, inklusive der Anwendungen mit PostGIS und GeoKettle | 1, 6, 4, 5 |
| Blog | DuckDB | 14 | 3 | 3, 1, 4, 2 |
| Blog | QGIS Server | 83 | 3 | 3, 1, 4, 2 |
| Blog | ilivalidator | 63 | 3, inklusive des Hop-Plugins | 7, 1, 13, 2, 16, 4 |
| Blog | ÖREB | 0 | Keine Ergebnisse trotz 18 Beiträgen mit ÖREB in den Tags | alle vier fehlen |

Die Stichprobe bildet gezielt typische und schwierige Fälle ab. Sie erlaubt keine Hochrechnung auf die Häufigkeit realer Anfragen. Die 18 bzw. 22 Ziele sind Mindestmengen. Nur die ersten drei Treffer jeder Themenanfrage wurden auf Relevanz geprüft. Unter den zwölf Blogaufgaben ist `HTTP-Statuscode 206` ein Serienpräfix mit drei gültigen Zielen. Jeder dieser Beiträge zählt als Treffer. Bei Biblios waren elf der zwölf Aufgaben auf eine Ausgabe eingeschränkt, beim Blog galt die deutsche Suche.

## Belastungsprobe für die Treffergenauigkeit

Für jeden im jeweiligen Index genau einmal vorkommenden Titel wurde der vollständige Titel eingegeben, inklusive Kapitelnummer oder Satzzeichen. Ziel ist der eigene Eintrag. Gleiche Titel über mehrere Ausgaben sind hier ausgeschlossen. Dieser Test misst die Wiederauffindbarkeit bereits indexierter Inhalte. Er ist bewusst strenger als eine Suche mit wenigen Schlagwörtern.

| Alle eindeutigen Titel | Rang 1 | Rang 1–3 inkl. Rang 1 | Später | Ziel fehlt | Davon leere Liste |
|---|---:|---:|---:|---:|---:|
| Biblios global, 424 | 326 (77 %) | 364 | 38 | 22 | 22 |
| Blog DE, 148 | 30 (20 %) | 39 | 17 | 92 | 22 |

Bei **70 Blogtiteln** zeigt die Suche andere Beiträge und lässt den gesuchten weg. Das ist schwerer zu erkennen als eine leere Liste. Im Browser liefert `INTERLIS leicht gemacht #61 - INTERLIS goes AI` 30 Treffer. Keiner davon ist #61. Mit dem kürzeren `INTERLIS leicht gemacht #61` steht #61 auf Rang 4, ein Klick auf Rang 1 öffnet #57. Bei `INTERLIS leicht gemacht #20` steht #20 auf Rang 70.

### Wie viel hilft eine kleine Änderung?

Kontrollversuche mit identischem Dokumentbestand, denselben Feldern, Gewichten und derselben Lunr-Version. Die Varianten laufen nur im [Diagnoseskript](titeltest.cjs). Jede Zeile zeigt die Wirkung einer eigenen Variante gegenüber dem aktuellen Stand.

| Abfrage | Biblios Rang 1 / fehlend | Blog Rang 1 / fehlend |
|---|---:|---:|
| Heutige Suche | 326 / 22 | 30 / 92 |
| Nur freistehende Bindestriche vor dem Parsen entfernen | 326 / 22 | 87 / 20 |
| Eingabe mit Lunr zerlegen, Ränder wie im Index bereinigen, einzelne Begriffe mit `index.query` übergeben | 424 / 0 | 122 / 0 |

Der dritte Versuch bringt auch `--disableValidation` in ili2db 5.5.1 und den kopierten Lidardaten-Titel auf Rang 1. Er ist **keine fertige Lösung**. Der eingebaute Trimmer reduziert `ÖREB` und `REB` auf dasselbe Wort, `C++` auf `c`. Ausserdem bleibt #20 bei der verkürzten Serienanfrage auf Rang 8. Für die produktive Korrektur braucht es einen kleinen, einheitlichen Umgang mit Unicode und fachlich relevanten Zeichen. Eine Erfolgsmessung allein an kopierten Titeln würde diese Probleme übersehen.

## Befunde und kleinste sinnvolle Änderungen

### 1. Hohe Priorität · Die Suchbox interpretiert gewöhnliche Eingaben als Lunr-Syntax

[Blog, Zeilen 102–118](../../thoth-blog/src/main/resources/site-assets/search.js#L102) und [Biblios, Zeilen 411–431](../../thoth-biblios/src/main/resources/site-assets/search.js#L411) rufen `index.search(query)` auf. Ein alleinstehendes Minus vor einem Wort schliesst es aus. Beim Titel `AI - Model Context Protocol (MCP)` wird so ausgerechnet `Model` ausgeschlossen. Der Quellbeitrag fehlt unter den sieben Ergebnissen. Bei `Bezugsrahmenwechsel: Transformation von Lidardaten` erwartet Lunr ein Feld namens `Bezugsrahmenwechsel`. Alle 19 eindeutigen Blogtitel mit Doppelpunkt verfehlen das eigene Ziel. Zwei führende Minuszeichen bei CLI-Optionen verursachen einen Parserfehler.

Beide Implementierungen hängen im Fehlerfall Sterne an dieselbe fehlerhafte Eingabe. Scheitert auch das, erscheint eine reguläre leere Liste. Bei einem gültigen Suchbegriff ohne Treffer wird der zweite Versuch gar nicht ausgeführt. `Fläch` und `Duck` finden deshalb auch keine Präfixe.

**Änderung.** Normale Benutzereingaben über `index.query` als Begriffe übergeben. Den doppelten Parserversuch streichen. Etwaige bewusst genutzte Lunr-Operatoren würden damit entfallen. Vor einer Umstellung dokumentierte oder gespeicherte Expertenabfragen prüfen. Für eine zusätzliche Expertensuche gibt es im Audit keinen belegten Bedarf.

**Abnahme.** Die beiden vollständig kopierten Titel mit Doppelpunkt und der MCP-Titel müssen oben erscheinen. `--schemaimport` und `--disableValidation` müssen zur passenden ili2db-Dokumentation führen. Fehler beim Laden und gültige Nulltreffer bleiben unterscheidbar.

### 2. Hohe Priorität · Wortgrenzen und Sprachfilter sind inkonsistent

Im [mitgelieferten Lunr](../../thoth-blog/src/main/resources/site-assets/lunr.min.js) entfernt `trimmer` am Wortanfang und -ende Zeichen ausserhalb der JavaScript-Klasse `\w`. Die Abfrage durchläuft diese Verarbeitung anders. Der Blog liefert für `ÖREB` 0, für `REB` 27 und für `Übersicht` 0, für `bersicht` 7 Treffer. Biblios liefert für `Überblick` 0 und für `berblick` 68. Im Blog kommt die Zeichenfolge `C++` in acht Indexeinträgen vor, die Suche liefert 0.

[Blog, Zeilen 89–93](../../thoth-blog/src/main/resources/site-assets/search.js#L89) übergibt zwei Funktionen an `pipeline.remove`. Lunr 2.3.9 entfernt nur die erste. Der kontrollierte Blick auf die Pipeline ergab `trimmer, stopWordFilter`. Damit verschwinden englische Stoppwörter auch im mehrsprachigen Betrieb. [Biblios](../../thoth-biblios/src/main/resources/site-assets/search.js#L400) entfernt die Filter einzeln.

**Änderung.** Index und Anfrage müssen dieselben Wortgrenzen und dieselbe Normalisierung verwenden. Unicode-Buchstaben und Zahlen erhalten, technische Schreibweisen wie `C++` vor einer Vereinfachung testen. Den Blog-Filter einzeln entfernen, wenn der mehrsprachige Modus wie in Biblios arbeiten soll. Den englischen Modus mit eigener Wortstammbildung gesondert testen.

**Abnahme.** `ÖREB`, `Übersicht`, `Überblick` und `#61` liefern die vorgesehenen Ziele. In einem kleinen Testbestand bleiben `ÖREB` und `REB` sowie `C++` und `C` unterscheidbar. Eine Eingabe nur aus Satzzeichen darf keine zufällige Gesamtliste liefern.

### 3. Mittlere Priorität · Gute Schlagworttreffer verdecken schlechte Mehrworttreffer

Lunr akzeptiert bei den gewöhnlichen Anfragen schon einen Teil der Suchwörter. Der Blog liefert bei `Datenflüsse mit Gradle #2` alle 150 Beiträge, das Ziel steht auf Rang 3. `QGIS Server xyzqpr` liefert wie `QGIS Server` 83 Treffer. Biblios findet für `Geometrie von Flächen` global 372 von 821 Kapiteln. `chapter` findet alle 821, weil das interne Feld `kind` mit Gewicht 2 in die Volltextsuche eingeht.

Auch eine syntaktisch korrekte Anfrage kann die falsche Art von Antwort liefern. Bei `MANDATORY` steht das Zeit-Modell mit zahlreichen Codebeispielen zuerst. Die Erklärung des obligatorischen Attributwerts im Referenzhandbuch 3.6.1 steht auf Rang 33 von 44. Für jemanden, der Beispiele sucht, kann der erste Treffer nützlich sein. Für die Bedeutung des Schlüsselworts ist er ein Umweg. [Biblios schliesst Code von der Markierung aus](../../thoth-biblios/src/main/resources/site-assets/search.js#L6), obwohl er die Reihenfolge beeinflusst.

**Änderung.** Erst nach der Eingabekorrektur neu messen. Bei verbleibenden Serienfehlern eine wörtliche Übereinstimmung im Titel vor reinen Texttreffern bevorzugen. Im Blog haben [Titel, Tags, Teaser und Text](../../thoth-blog/src/main/resources/site-assets/search.js#L94) bisher dasselbe Feldgewicht. Der automatisch erzeugte [Teaser](../../thoth-blog/src/main/java/guru/interlis/thoth/blog/PostParser.java#L77) kann bereits im Text vorkommen. In Biblios zunächst [interne Felder wie `kind` und `sectionLevel`](../../thoth-biblios/src/main/resources/site-assets/search.js#L452) probeweise aus der Freitextsuche nehmen. Den Versionsfilter separat erhalten. Ein striktes UND für jedes Wort könnte bei den Themenanfragen relevante Texte verlieren.

**Abnahme.** Die Serienanfragen #20 und #61 führen direkt zum richtigen Teil. Ein künstliches Metadatenwort allein liefert keine Volltrefferliste. Die bekannten Themenziele bleiben auffindbar. Für eine bessere Platzierung von Definitionen zuerst weitere fachliche Beispiele festlegen.

### 4. Mittlere Priorität · Der Ausgabefilter verliert seinen Bezug

Bei aktiver Ausgabe bleiben Komponente und Version beim Klick und der nächsten Suche korrekt gesetzt. Nach Wechsel auf „Alle Dokumente“ und erneutem Absenden enthält die URL jedoch `scope=global&component=&version=`. Auf der Ergebnisseite ist „Diese Ausgabe“ dann deaktiviert. Das ist reproduzierbar über Referenzhandbuch → „Diese Ausgabe“ → `Kardinalität` → erster Treffer → `Vererbung` → „Alle Dokumente“ → Enter.

Die [Formularlogik](../../thoth-biblios/src/main/resources/site-assets/search.js#L113) löscht beide Werte, obwohl [die Filterfunktion](../../thoth-biblios/src/main/resources/site-assets/search.js#L366) bereits allein über `scope` entscheidet, ob gefiltert wird. Ausserdem zeigt die deutsche Seite „Search“ und „No results for“. Das [Template](../../thoth-biblios-core/src/main/resources/templates/search.ftl#L8) und [JavaScript](../../thoth-biblios/src/main/resources/site-assets/search.js#L485) enthalten englische Texte.

**Änderung.** Den zuletzt bekannten Kontext beim Wechsel auf global im Formular erhalten und nur bei `active` anwenden. Bei einem direkten Einstieg ohne Kontext bleibt die Option deaktiviert. Suchmeldungen aus derselben Sprachwahl wie die Kopfzeile beziehen. Bei der globalen Suche vorerst alle Ausgaben sichtbar lassen. Eine Gruppierung identischer Kapitel lohnt sich erst, wenn Nutzer dafür die direkte Sicht auf ältere Ausgaben aufgeben möchten.

### 5. Mittlere Priorität · Der Indexaufbau kostet fast die gesamte Suchzeit

| Lokale Messung, Median aus sechs Navigationen | Biblios global | Blog DE |
|---|---:|---:|
| Datenmenge des geladenen Suchbestands, unkomprimiert | 1 368 822 Byte JS | 1 193 727 Byte JSON |
| Lunr-Index im Browser aufbauen | 379 ms | 397 ms |
| Einzelner erfolgreicher Aufruf von `index.search` | 0,5 ms | 0,6 ms |
| Navigationsbeginn bis Ergebnis im DOM | 453 ms | 491 ms |

Gemessen mit Chromium über localhost bei paralleler Systemlast. Ein fehlgeschlagener Parseraufruf in Biblios hat keinen Einzelzeitwert. Die sechs Messungen pro Modul zeigen, wo die Zeit anfällt. Sie sind keine Prognose für Mobilgeräte oder den produktiven Server. Ein früher separater Durchlauf der Fallliste hatte unter Last einen Timeout und wurde erfolgreich fortgesetzt.

[Java in Biblios](../../thoth-biblios/src/main/java/guru/interlis/thoth/biblios/BibliosSiteGenerator.java#L760) schreibt die Dokumente als JSON und als JS. Die statische Suchseite verwendet primär JS, JSON dient als Ersatz. Das sind zwei Dateien auf dem Datenträger, im normalen Suchlauf wird nur eine davon geladen. [Java im Blog](../../thoth-blog/src/main/java/guru/interlis/thoth/blog/SiteGenerator.java#L733) schreibt JSON je Sprache. Beide Anwendungen bauen bei jeder neuen Suchseite den Index synchron auf und rendern alle Treffer.

**Änderung.** Die erste Optimierung wäre, Folgeanfragen innerhalb derselben Suchseite mit demselben Index auszuführen. Dabei Sprache und Suchbereich berücksichtigen und Zurücknavigation erhalten. Erst umsetzen, wenn die Wiederholungsmessung auf Zielgeräten den Aufwand rechtfertigt. Ein Worker, persistenter Cache, vorab serialisierter Index oder Suchserver ist für die nachgewiesenen Treffermängel nicht erforderlich.

## Code und Architektur

**Die Trennung zwischen statischem Build und Browser ist für diese Grösse sinnvoll.** Der Build kennt Veröffentlichung, Übersetzungen, Versionsgrenzen und Zieladressen. Die JavaScript-Seite kann ohne laufenden Dienst filtern und sortieren. Alle 821 Kapitelanker sind vorhanden und eindeutig. Die jeweils 150 URLs der beiden Blogindizes führen zu erzeugten Seiten. Der Entwurf fehlt wie vorgesehen. Beim Sprachwechsel blieb `Höhenkurven` erhalten, mit Hinweis auf das deutsche Original und korrektem Klickziel. Die englische Übersetzung von „Let's Hop #10“ erschien über `english title` zuerst.

**Die grösste Wartungslücke liegt an der Grenze zwischen Daten und Suchverhalten.** Die beiden Module enthalten dieselbe Lunr-Datei und ähnliche Parserlogik. Der abweichende Stoppwortfilter zeigt, wie sie auseinanderlaufen. Gemeinsame Testfälle für Eingaben sind hier wertvoller als ein neues Framework. Die unterschiedlich strukturierten Indizes und Oberflächen können getrennt bleiben.

**Biblios hat zu viele Aufgaben in einer Datei.** Von 999 Zeilen [search.js](../../thoth-biblios/src/main/resources/site-assets/search.js#L648) betreffen rund 330 allein die Kapitelnavigation, das Aufklappen und die Anzeige des aktuellen Abschnitts. Bei der nächsten Änderung diese Navigation separat laden und die Suchfunktion isoliert testbar machen. Die Deduplizierung läuft sowohl in den beiden Suchpfaden als auch [nach deren Rückgabe](../../thoth-biblios/src/main/resources/site-assets/search.js#L536). Ein Durchlauf genügt. Die [Blogdatei](../../thoth-blog/src/main/resources/site-assets/search.js) ist mit 171 Zeilen übersichtlich. Sie unterscheidet in der letzten Fehlerbehandlung jedoch einen Indexaufbaufehler nicht von einem Ladefehler. Beide Seiten laden die Lunr-Bibliothek auch ausserhalb der Ergebnisseite.

**Die bisherige Absicherung ist für Ranking zu schwach.** 17 ausgewählte Integrations- und Ende-zu-Ende-Tests bestanden, davon 5 in Biblios und 12 im Blog. Sie prüfen unter anderem [Kapitel und Suchtiefe](../../thoth-biblios/src/integrationTest/java/guru/interlis/thoth/biblios/BibliosIntegrationTest.java#L1009), [Indexinhalte](../../thoth-biblios/src/e2eTest/java/guru/interlis/thoth/biblios/BibliosE2ETest.java#L704), [Sprachvarianten und Entwürfe](../../thoth-blog/src/integrationTest/java/guru/interlis/thoth/blog/MultilingualBlogIntegrationTest.java#L52) sowie HTTP-Antworten. Keine dieser Prüfungen belegt, dass Lunr den richtigen Treffer auf Rang 1 liefert.

## Empfohlene Reihenfolge

1. **Fehler mit wenigen stabilen Tests festhalten.** Je ein Fall mit Seriennummer, Doppelpunkt, freistehendem Minus, führendem Umlaut und CLI-Option. Dazu ein echter Nulltreffer, der Sprachwechsel und der Wechsel zwischen globaler und aktiver Suche.
2. **Freitext und Normalisierung korrigieren.** Danach dieselben Browserfälle und den Titeltest wiederholen. Ziel sind keine fehlenden eindeutigen Titel bei erhaltener Themenabdeckung. Die verbleibenden Fehlplatzierungen einzeln ansehen.
3. **Erst dann Ranking und Bedienung nachziehen.** Titelübereinstimmung, überflüssige Suchfelder und Filterwechsel einzeln ändern und nach jeder Änderung messen. Performance und Dateiaufteilung als separate Arbeiten behandeln.

## Daten und Nachvollziehbarkeit

- [82 Browserfälle mit Eingaben, Rängen, ersten drei Treffern und Linkzielen](browser.csv) umfassen 34 bewertete Aufgaben und 48 Kontrollen inklusive Sprach- und Versionsvarianten. Die inhaltlichen Erwartungen stammen aus AsciiDoc-Überschriften, Beispielen und Tags. Ein leerer Rang im [Titeltest mit 572 Einzelmessungen](titel.csv) bedeutet, dass das Ziel fehlt.
- Getestet wurden lokale Neuaufbauten mit den beiden Gradle-Aufgaben `fatJar`, Java 25 und Chromium 156.0.8078.4. Die beim Start vorhandenen Änderungen an der Kopfzeile wurden während des Audits als `e14abb0` erfasst. Die ausgelieferten Suchskripte stimmen bytegenau mit dem geprüften Arbeitsbaum überein. Der serverseitige Suchpfad, fremde Websites und produktive Nutzungsdaten waren nicht Teil der Messung.
- Grundlage für Biblios war `docs_interlis_guru` bei `5d9d484` mit einer temporären Kopie von `biblios.local.yml` und lokalen Git-Quellen. Referenzhandbuch `7716117`, Benutzerhandbuch 2.3 `704a37f` und 2.4 `724e900`, ili2db 5.5.1 `4c0e185` und 5.2.2 `e49edca`, Transformer `aad8c57`. Alle 821 Überschriften mit ID auf den Ebenen h2 bis h5 des Dokumentinhalts waren im Index. Der Build meldete 40 fehlende Bildreferenzen. Die Textsuche und alle untersuchten Sprungziele waren prüfbar. Eine Vollständigkeitsprüfung jedes Absatzes oder Bildinhalts war damit nicht verbunden.
- Grundlage für den Blog war `blog_interlis_guru` bei `6ea9ec2`. Lokal waren 151 veröffentlichte Quelldateien inklusive einer englischen Übersetzung und ein Entwurf vorhanden. Je Sprache entstanden 150 eindeutige URLs. Der Titeltest zählt nur den deutschen Index.
- Die Rangmessung aller Titel nutzt die interne Funktion des ausgelieferten Skripts mit einmaligem Indexaufbau je unverändertem Bestand unter Node.js. Bei den 24 globalen Biblios- und 41 deutschen Blogläufen der Browserliste stimmten sämtliche zurückgegebenen Titelfolgen mit diesem Verfahren überein. Die Gegenversuche ändern nur die Anfrage. Die Browserzeiten wurden separat gemessen.
- Zum Wiederholen mit vertrauenswürdigen, lokal erzeugten Seiten aus diesem Stand genügt Node.js. Das Skript ist eine Messhilfe für die aktuellen Dateien und greift auf deren interne Funktion `lunrSearch` zu. Bei einer Umstrukturierung ist dieser Zugriff anzupassen.

```sh
node audit/lunr/titeltest.cjs /pfad/zur/biblios-site /pfad/zum/blog-output > /tmp/thoth-titelvergleich.csv
```
