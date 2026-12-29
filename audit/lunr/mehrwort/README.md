# Mehrwortsuche mit einem zusätzlichen Teiltreffer

**Bei 35 von 36 Themen findet sich jetzt eine direkte Antwort unter den ersten drei Treffern. Vorher waren es 32.** Beim Nachschlagen stehen weiterhin 34 von 36 Zielen auf Rang 1, die beiden übrigen auf Rang 2. Kein erster Treffer hat sich verändert.

## Regel

Der [Suchkern](../../../thoth-core/src/main/resources/site-assets/search-core.js) nutzt die vorhandene Lunr-Abfrage. Bei mindestens zwei unterschiedlichen Suchwörtern und vorhandenen vollständigen Treffern prüft er den höchstbewerteten Treffer, dem genau ein Wort fehlt. Dieser darf auf Platz 2, wenn sein Lunr-Wert höher ist als bei jedem vollständigen Treffer und sein Titel genügend verschiedene Suchwörter enthält. Bei einem vollständigen Indexeintrag genügt eines, bei mehreren braucht es mindestens zwei. Greift bereits die bisherige Bevorzugung der ganzen Phrase im Titel oder Inline-Code, bleibt die Liste unverändert.

Rang 1 und die relative Reihenfolge aller bisherigen Ergebnisse bleiben erhalten. Biblios zeigt identische, zugängliche Ausgaben des zusätzlichen Kapitels in einem Treffer. Einwortsuchen und der Rückgriff auf Teiltreffer bei fehlenden vollständigen Treffern bleiben unverändert.

## Messung mit vollständiger Berechtigung

| Modul und Suchabsicht | Bisherige Aufgaben, Top 3 | Neue Aufgaben, Top 3 | Zusammen, Rang 1 |
|---|---:|---:|---:|
| Biblios · Nachschlagen | 12 → 12 von 12 | 6 → 6 von 6 | 16 → 16 von 18 |
| Biblios · Themen | 11 → 12 von 12 | 5 → 5 von 6 | 14 → 14 von 18 |
| Blog · Nachschlagen | 12 → 12 von 12 | 6 → 6 von 6 | 18 → 18 von 18 |
| Blog · Themen | 11 → 12 von 12 | 5 → 6 von 6 | 15 → 15 von 18 |

Die [72 Aufgaben](aufgaben.tsv) umfassen den [bisherigen Fachtest](../fachtest/README.md) und je sechs neue Nachschlage- und Themenaufgaben pro Modul (Nummern 13 bis 18). Die 24 neuen Mehrwortanfragen und Suchabsichten wurden vor dem Vergleich festgelegt und waren keine Anfragen der vorherigen Mehrwortsimulation. Sie stammen aus den gleichen echten Inhalten. Es handelt sich um konstruierte Aufgaben ohne produktive Suchprotokolle oder unabhängige Zweitbeurteilung.

Beim Nachschlagen zählt der Link zur gewünschten Ausgabe. Bei Themen genügt eine unmittelbare Antwort unter den ersten drei. Die [Bewertung pro Platz](bewertung.tsv) verwendet 2 für eine direkte Antwort, 1 für ergänzende Information, 0 für keinen verwertbaren Beitrag und «–» für einen unbelegten Platz. Die [Browserdaten](messung.tsv) lassen sich mit dem [früheren Fachtest](../fachtest/messung.tsv) und den [neuen Aufgaben vor der Änderung](neue-vorher.tsv) vergleichen.

### Die vier Änderungen mit Vollzugriff

| Anfrage | Neu auf Rang 2 | Fachliche Beurteilung |
|---|---|---|
| Kreisbogen definieren | 3.8.12.2. Linienzug mit Strecken und Kreisbogen als vordefinierte Kurvenstücke | Die gesuchte Syntax mit ARCS ist jetzt erreichbar. |
| Wie kann ich INTERLIS in QGIS validieren? | INTERLIS leicht gemacht #24 | Zeigt die Prüfung eines QGIS-Layers. Ein fachfremder Beitrag fällt auf Rang 4. |
| Wie prüfe ich eine Modellablage? | INTERLIS leicht gemacht #19 | Ergänzt den passenden ersten Treffer um einen konkreten Prüfablauf. |
| PostGIS Koordinaten transformieren | Bezugsrahmenwechsel · PostGIS to the rescue | Neue Aufgabe. Der Artikel zeigt ST_Fineltra im SQL-Beispiel. Vorher erschien nur ein GeoKettle-Beitrag. |

Bei den 24 neuen Aufgaben verbessert sich damit ein Fall. Die übrigen 23 Listen bleiben unverändert. Die Tabelle mit [allen Änderungen](aenderungen.tsv) umfasst auch den eingeschränkten Zugriff.

**Offene Aufgabe.** «Wie kann ich eine GeoPackage Datei lesen?» liefert 393 Treffer. Die drei GeoPackage-Kapitel des Transformers stehen erst auf den Rängen 245 bis 247. Es gibt keinen Treffer mit allen Wörtern, daher greift die neue Regel hier nicht. Die zusätzliche Kontrollanfrage «GeoPackage Eingabe» bringt das Kapitel «GeoPackage (nur Eingabe)» auf Rang 1. Diese Umformulierung zählt nicht als Erfolg der ursprünglichen Aufgabe.

## Rechte und Versionslinks

In Chromium wurden die 72 Aufgaben jeweils statisch, mit vollem Zugriff auf einen privaten Index und nach simulierter Einschränkung der Rechte geprüft. Die vollständigen Treffer- und Versionslisten waren bei statischer und privater Auslieferung mit identischem Inhalt gleich. Die Filterung im simulierten Backend blendete das Referenzhandbuch und die Serie «INTERLIS leicht gemacht» aus. Keiner der ausgeschlossenen Links erschien in den gefilterten Ergebnissen. Die 238 unterschiedlichen Zielseiten und Anker der protokollierten ersten drei Plätze existieren im lokalen Build.

| Eingeschränkte Sicht | Erlaubte Nachschlageziele auf Rang 1 | Gesperrte Ziele sichtbar | Themen direkt in den Top 3 |
|---|---:|---:|---:|
| Biblios | 12/12 | 0/6 | 10 → 10 von 18 |
| Blog | 12/12 | 0/6 | 12 → 13 von 18 |

Ein unerwünschter Zusatztreffer bleibt. Bei «REST-API ilivalidator» erscheint ohne Zugriff auf die Serie das öffentliche «GeoAdmin API Plugin für QGIS». Der Treffer ist zugelassen, beantwortet die Frage aber nicht.

Ein weiterer Browsertest nutzte Antworten eines Spring-Testportals mit simulierten OIDC-Identitäten und eigens gewählten Texten. Nur das berechtigte Mitglied erhielt «Kreisbogen» auf Rang 2 mit beiden Versionslinks. Nach Sitzungsablauf, ohne Gruppe und anonym war der Treffer weg. Nach erneuter Anmeldung war er wieder sichtbar. Auch Zurücknavigation nach Abmeldung und der private Blogindex hinter einem simulierten Anmeldeproxy wurden geprüft. Ein produktiver Login fand nicht statt. Im Betrieb muss der Proxy sowohl Artikel als auch Indizes schützen und private Indexantworten mit `Cache-Control: private, no-store` ausliefern.

## Gegenproben

- Alle 82 früheren Browserfälle, die 572 eindeutigen Titel auf Rang 1 und die Zielränge für 77 Fachbegriffe sowie 48 Präfixfälle bleiben stabil. Die 521 geprüften Titelanfänge behalten ihre Trefferlisten. Unter 234 Blog-Tags verschiebt sich bei «infrastructure as code» ein verschlagworteter Artikel von Rang 2 auf 3. «Documentation as Code» rückt dazwischen.
- Bei den [40 weiteren Anfragen der Simulation](kontrollen.tsv) ändern sich vier Listen mit Vollzugriff. «DuckDB Parquet lesen» und «INTERLIS Repository prüfen» erhalten hilfreiche Treffer. Die YAML-Referenz beantwortet «YAML prüfen» nur teilweise. «Beziehungen erweitern» ist bei «Aufzählung erweitern» unpassend. Diese Fälle gehören nicht zur unabhängigen Stichprobe.
- Unter Node.js wurden zusätzlich aus eindeutigen Titeln das erste und letzte unterschiedliche reine Buchstabenwort ab vier Buchstaben kombiniert. Mehrdeutige Paare und bereits verwendete Anfragen wurden ausgeschlossen. Alle 304 Listen blieben gleich. Bei 303 lag der Ursprungstitel in den Top 3. Dies ist eine technische Kontrolle für erinnerte Titelteile.

## Wiederholung

Alle 27 JavaScript-Tests und 161 Gradle-Tests bestanden. Der Gradle-Lauf umfasste 19 Biblios-Tests, 25 Blog-Tests, 116 reguläre Servertests und einen temporären Portaltest. Die drei neu gelösten Aufgaben wurden in einem separaten Browserlauf mit identischen Resultaten wiederholt.

Die lokalen Builds verwenden bytegleiche Inhaltsindizes für Biblios und beide Blogsprachen. Für die Messung wird Playwright mit Chromium benötigt. Aus dem Projektverzeichnis ausführen.

```sh
node --test thoth-core/src/test/js/search.test.cjs
node audit/lunr/fachtest/messen.cjs /pfad/zu/biblios /pfad/zum/blog audit/lunr/mehrwort > /tmp/thoth-vergleich.tsv
diff -u audit/lunr/mehrwort/messung.tsv /tmp/thoth-vergleich.tsv
node audit/lunr/fachtest/auswerten.cjs audit/lunr/mehrwort
```

Die Auswertung verwendet die gespeicherten Urteile. Bei Änderungen die neuen Ziele und Inhalte vor der Neubewertung prüfen. Der lokale Biblios-Build meldete die bekannten 40 fehlenden Bildreferenzen im Benutzerhandbuch. Zum Ausrollen beide Seiten und das private Biblios-Paket mit den aktualisierten Skripten neu erzeugen.
