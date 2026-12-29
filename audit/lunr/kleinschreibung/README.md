# Kleingeschriebene Fachbegriffe in Biblios und Blog

**Vier zusätzliche Fachbegriffe und zwei zusätzliche Themen erreichen in Biblios die ersten drei Plätze. Im Blog bleibt die Zahl gelöster Aufgaben gleich.** Bei mehrdeutigen Wörtern kann der dritte Treffer schwächer werden.

## Was die Suche ändert

Nach der bisherigen Sortierung prüft der [gemeinsame Suchkern](../../../thoth-core/src/main/resources/site-assets/search-core.js) eine Eingabe aus einem einzigen Wort in Kleinbuchstaben. Die Grossschreibung muss als ganzes Wort im Inline-Code von mindestens zwei sichtbaren Ergebnissen vorkommen. Steht der erste solche Treffer auf Rang 4 bis 10, rückt er auf Rang 3. Der zweite Beleg darf weiter hinten stehen. Die ersten beiden Plätze, die Ergebnismenge und die relative Reihenfolge aller anderen Treffer bleiben erhalten.

Es zählt ausschliesslich der für die Suche verfügbare Index im gewählten Suchbereich. Identische Biblios-Kapitel aus mehreren Ausgaben zählen einmal. Der Blog zählt verschiedene Artikel. Lunr, Feldgewichte und Indexformat bleiben gleich.

## Fachbegriffe

Die [77 bisherigen Nachschlageziele](fachbegriffe.tsv) wurden jeweils in der ursprünglichen Schreibweise und vollständig kleingeschrieben geprüft. Ein Rang von 0 kennzeichnet ein fehlendes Ziel. Der Vergleich verwendet die gleichen lokalen Inhaltsindizes wie vor der Änderung im Stand `637b682`.

| Vollzugriff | Top 3 in Originalschreibweise | Top 3 kleingeschrieben | Rang 1 kleingeschrieben |
|---|---:|---:|---:|
| Biblios | 50 → 50 von 51 | 46 → 50 von 51 | 31 → 31 von 51 |
| Blog | 24 → 24 von 26 | 24 → 24 von 26 | 19 → 19 von 26 |

Von diesen 77 Eingaben bestehen 49 nach dem Kleinschreiben nur aus Buchstaben. Davon erreichen 48 statt 44 ihr Ziel unter den ersten drei. Die übrigen 28 Eingaben prüfen unter anderem Optionen, Ziffern und Wortfolgen. Kein Ziel fällt zurück. In Biblios steigt `bag` von 7 auf 3. `text`, `coord` und `topic` steigen je von 4 auf 3. Das Ziel «Gefässe» bei `xml` bleibt auf Rang 62. Im Blog bleiben `ili2gpkg` auf Rang 7 und `uml/interlis editor` auf Rang 5.

## Gleich viele Nachschlage- und Themenaufgaben

Die [bisherigen 72 Aufgaben](../mehrwort/aufgaben.tsv) und [32 neue Einwortaufgaben](aufgaben.tsv) werden getrennt vom Fachbegrifftest ausgewertet. Beim Nachschlagen zählt die gesuchte Adresse einschliesslich Ausgabe und Anker. Bei Themen genügt eine unmittelbare Antwort unter den ersten drei. Die [Bewertungen](bewertung.tsv) verwenden 2 für direkt, 1 für ergänzend, 0 für unbrauchbar und «–» für einen freien Platz. Sie beziehen wie im [Fachtest](../fachtest/README.md) direkt anschliessende Unterabschnitte ein.

| Vollzugriff | Bisherige Aufgaben, Top 3 | Neue Aufgaben, Top 3 | Gesamt, Top 3 | Gesamt, Rang 1 unverändert |
|---|---:|---:|---:|---:|
| Biblios · Nachschlagen | 18 → 18 | 8 → 8 | 26 → 26 von 26 | 20/26 |
| Biblios · Themen | 17 → 17 | 5 → 7 | 22 → 24 von 26 | 18/26 |
| Blog · Nachschlagen | 18 → 18 | 8 → 8 | 26 → 26 von 26 | 25/26 |
| Blog · Themen | 18 → 18 | 7 → 7 | 25 → 25 von 26 | 21/26 |

Für alle 72 bisherigen Aufgaben stimmen die protokollierten Ergebnisse mit der [letzten Messung](../mehrwort/messung.tsv) überein. Die neuen Ziele und Suchabsichten wurden jeweils vor dem Browservergleich festgelegt. Die ersten 24 Aufgaben (19 bis 24) umfassen bewusst mehrdeutige Begriffe. Einige Wörter waren schon aus der technischen Simulation bekannt. Die weiteren acht Aufgaben (25 und 26 je Gruppe) verwenden Eingaben ausserhalb der früheren Stichproben, der Grosswortsimulation und der Tag- und Titelwortkontrollen. Alle acht waren vorher und nachher gelöst. Sie prüfen die Stabilität. Die zwei neu gelösten Themen stammen aus der ersten Gruppe. Die Aufgaben sind konstruiert. Eine unabhängige Zweitbewertung fehlt. Es liegen keine Nutzungszahlen vor.

### Wo Rang 3 wechselt

Verglichen wurden [vorher](vorher.tsv) und [nachher](messung.tsv) dieselben Artikel und Kapitel. Nur die folgenden sechs der 104 Aufgaben wechseln mit Vollzugriff einen der ersten drei Treffer.

| Suche | Bisheriger dritter Treffer | Neuer dritter Treffer | Urteil für die vorgegebene Absicht |
|---|---|---|---|
| aggregation | Stärke einer Beziehung | Sichten | 0 → 2. AGGREGATION OF erklärt das Gruppieren. |
| join | rule-Elemente | Sichten | 0 → 2. JOIN OF erklärt die Verbindung von Basisklassen. |
| attribute | Attribute mit Wertebereichen als Typ | Wertebereiche von Klassen und Attributpfaden | 2 → 1. Der Spezialfall verdrängt die allgemeine Typregel. |
| version | Gesamtstruktur | ILITRF-MAP | 2 → 1. Eine Fehlermeldung ersetzt die Erklärung der DSL-Version. |
| model | Optionen | Referenzsysteme | 0 → 1. REFSYSTEM MODEL ist ein Spezialfall. Der allgemeine Aufbau bleibt offen. |
| geometry | Let's Hop #7 | ÖREB-Kataster richtig gemacht #11 | 2 → 1. Fehler bei GEOMETRY=true helfen weniger als der Geometry Calculator. |

**Die Trefferqualität hat zwei Seiten.** Mehr Themen erhalten mindestens eine direkte Antwort (47 → 49 von 52). Über alle 144 belegten Plätze der Themensuche sinkt die Zahl direkter Antworten von 92 auf 91. Ergänzende Antworten steigen von 24 auf 28, unbrauchbare sinken von 28 auf 25. Bei `attribute`, `version` und `geometry` bleibt jeweils eine direkte Antwort auf Rang 1. Offen bleiben die frühere Frage zum Lesen einer GeoPackage-Datei, `model` und ein konkreter Aufruf für `ogr2ogr`.

## Geschützte Inhalte

Chromium prüfte die 104 Aufgaben und die 77 kleingeschriebenen Zielanfragen statisch, mit vollständigem privatem Index und mit eingeschränkten Rechten. Statische und berechtigte private Ergebnislisten einschliesslich Versionslinks waren gleich. Das simulierte Backend entfernte das Referenzhandbuch und die Serie «INTERLIS leicht gemacht». Kein ausgeschlossener Link erschien in der eingeschränkten Sicht. Alle 291 unterschiedlichen Links und Anker der ersten drei Plätze der 104 Aufgaben wurden lokal geprüft.

| Eingeschränkte Sicht | Erlaubte Nachschlageziele in Top 3 | Gesperrte Ziele sichtbar | Themen direkt in Top 3 |
|---|---:|---:|---:|
| Biblios | 14/14 | 0/12 | 16 → 16 von 26 |
| Blog | 14/14 | 0/12 | 21 → 21 von 26 |

Mit eingeschränkten Rechten wechselt nur bei `geometry` der dritte Treffer der 104 Aufgaben. Bei den 77 separaten Fachbegriffen stehen alle 25 noch zugänglichen Ziele unverändert in den Top 3.

Ein eigener Browserfall mit Testantworten des Spring-Portals und simulierten OIDC-Identitäten prüfte einen privaten BAG-Treffer und einen öffentlichen Beleg. Nur das berechtigte Mitglied sah den privaten Treffer auf Rang 3. Nach Sitzungsablauf, ohne Gruppe und anonym blieb die öffentliche Reihenfolge bestehen. Bei erneuter Anmeldung wurde der Treffer wieder angezeigt. Auch Zurücknavigation nach Abmeldung und erneuter Indexabruf über einen simulierten Blog-Proxy wurden geprüft. Es gab keinen produktiven Login. Der Blog setzt weiterhin voraus, dass der Proxy Artikel und Index schützt und private Indexantworten mit `Cache-Control: private, no-store` ausliefert.

## Gegenproben und Wiederholung

- Von 237 Biblios- und 96 Blog-Wörtern aus rein grossgeschriebenem Inline-Code ändern kleingeschrieben 17 bzw. 2 die Top 3. Die [Liste aller Wechsel](aenderungen.tsv) enthält zusätzlich die vier Wechsel bei eingeschränktem Zugriff. Diese technische Kontrolle misst keine fachliche Relevanz.
- Die 82 älteren Browserfälle, 572 eindeutigen Titel auf Rang 1, Zielränge der 48 Präfixfälle, 234 Blog-Tag-Auswertungen, 40 Mehrwortkontrollen und 304 Titelwortpaare bleiben stabil. Unter 521 Titelanfängen mit fünf Buchstaben ändert sich nur die Liste für `model`. Bei 121 verbreiteten Biblios-Titelwörtern wechselt nur bei `attribute` der dritte Treffer.
- 32 JavaScript-Tests und 161 ausgewählte Gradle-Tests bestanden. Der isolierte Gradle-Lauf umfasste 19 Biblios-, 25 Blog- und 116 reguläre Servertests sowie einen temporären Portaltest. Die Builds meldeten 40 bereits bekannte fehlende Bildreferenzen im Benutzerhandbuch. Die Indizes von Biblios und beiden Blogsprachen waren vor und nach der Änderung bytegleich.

Mit lokal erzeugten Seiten, Playwright und Chromium aus dem Projektverzeichnis ausführen.

```sh
node --test thoth-core/src/test/js/search.test.cjs
for suite in mehrwort kleinschreibung; do
  node audit/lunr/fachtest/messen.cjs /pfad/zu/biblios /pfad/zum/blog "audit/lunr/$suite" > "/tmp/thoth-$suite.tsv"
  diff -u "audit/lunr/$suite/messung.tsv" "/tmp/thoth-$suite.tsv"
  node audit/lunr/fachtest/auswerten.cjs "audit/lunr/$suite"
done
```

Bei Abweichungen die Bewertungen vor einer erneuten Auswertung überprüfen. Für die Auslieferung Biblios, das private Publikationspaket und den Blog mit dem neuen Suchskript neu bauen.
