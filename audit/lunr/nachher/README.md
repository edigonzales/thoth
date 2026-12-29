# Lunr-Suche nach der Überarbeitung

**Alle 572 eindeutig betitelten Einträge stehen bei Eingabe ihres Titels auf Rang 1.** Im [ersten Audit](../README.md) waren es 356. Der grösste Gewinn entfällt auf den Blog. Bei Biblios bleibt die Reihenfolge der Treffer für breitere Themen die wichtigste offene Frage.

## Direkter Vergleich

Die Tabellen vergleichen dieselben Eingaben und Zieladressen auf denselben Daten. Bei den Themenaufgaben zählt jeweils der erste Treffer eines Referenzziels, unabhängig von der Ausgabe. Bei den Browseraufgaben zum Nachschlagen zählt jeweils das vorab festgelegte Ziel, beim Serienpräfix „HTTP-Statuscode 206“ jeder Teil der Serie.

| Prüfung | Biblios vorher | Biblios nachher | Blog vorher | Blog nachher |
|---|---:|---:|---:|---:|
| Eindeutiger Titel auf Rang 1 | 326/424 | **424/424** | 30/148 | **148/148** |
| Ziel bei Eingabe des Titels vollständig verfehlt | 22 | **0** | 92 | **0** |
| Nachschlagen im Browser, Rang 1 | 10/12 | **12/12** | 4/12 | **12/12** |
| Themenziele gefunden | 18/18 | 18/18 | 18/22 | **22/22** |
| Themenziele unter den ersten drei | 7/18 | 7/18 | 9/22 | **12/22** |

| Eingabe | Vorher | Nachher |
|---|---|---|
| `INTERLIS leicht gemacht #20` | Rang 70 | Rang 1 |
| `INTERLIS leicht gemacht #61` | Rang 4 | Rang 1 |
| `ÖREB` im Blog | 0 Treffer | 27 Treffer, darunter alle vier Referenzziele |
| `C++` im Blog | 0 Treffer | 8 Treffer |
| `--disableValidation` in ili2db 5.5.1 | 0 Treffer | „Fehlerhafte Daten“ auf Rang 1 |
| `Überblick` in ili2db 5.5.1 | 0 Treffer | „1. Überblick“ auf Rang 1 |
| `Geometrie von Flächen` global | 372 Treffer | 6 Treffer, richtiges Kapitel auf Rang 1 |
| `chapter` in Biblios | 821 Treffer durch internes Feld | 0 Treffer |

**Grenzen.** Bei `MANDATORY` bleibt die Erklärung in Abschnitt 3.6.1 auf Rang 33. Beispielcode mit vielen Vorkommen steht weiterhin vorne. Die globalen Suchergebnisse zeigen nach wie vor mehrere Ausgaben. Bei vier der fünf Biblios-Themen belegen zwei Ausgaben desselben Kapitels zwei der ersten drei Plätze. Die vier vorab benannten ÖREB-Beiträge stehen auf den Rängen 9, 5, 4 und 17. Die ersten drei behandeln andere Teile derselben Serie. Die Messung umfasst weder eine repräsentative Verteilung der Nutzungsabsichten noch die vollständige Menge aller möglicherweise relevanten Treffer.

## Verhalten und Betrieb

- Der [gemeinsame Suchcode](../../../thoth-core/src/main/resources/site-assets/search-core.js) verwendet Lunr 2.3.9. Index und Abfrage zerlegen Freitext nach denselben Regeln. Lunr-Operatoren im Suchfeld werden als gewöhnliche Eingabe behandelt. Begriffe wie `C++` und `C` bleiben verschieden.
- Bei Mehrwortanfragen werden Treffer mit allen Begriffen angezeigt, sofern solche Treffer existieren. Andernfalls sind Teiltreffer möglich. Ein passender vollständiger Titel hat Vorrang vor einer passenden Wortfolge im Titel. Innerhalb gleichwertiger Gruppen entscheidet Lunr. Für nicht bekannte Wörter wie in `Vererbung xyzqpr` bleibt eine breite Ergebnisliste möglich.
- Lunr lädt nur auf der Suchseite. Bei statischen Folgeanfragen im selben Suchbereich bleibt der Index im Arbeitsspeicher der Seite. Ein Bereichswechsel baut ihn neu auf. Ein Wechsel von „Diese Ausgabe“ zu „Alle Dokumente“ und zurück sowie die Vor- und Zurücknavigation funktionierten in Chromium.
- Beim lokalen Vergleich mit jeweils zwölf Folgeanfragen pro Modul sank der Median der Zeit von Enter bis zum Ergebnis im DOM bei Biblios von 202,5 auf 6 ms und beim Blog von 196,5 auf 3 ms. Diese Werte umfassen Browserautomatisierung und gelten nur für wiederholte Anfragen auf der statischen Suchseite. Der erste Aufbau kostet weiterhin Zeit.
- Im Biblios-Portal liefert jede Suche einen neu gefilterten Index über `/api/search-index` mit `Cache-Control: private, no-store`. Das Portal liest keinen statischen Gesamtindex. Beim Verlassen wird die Trefferliste geleert. Beim Wiederherstellen einer Seite aus dem Browser-Verlauf werden die Rechte erneut geprüft.
- Zum Ausrollen Biblios und Blog neu generieren. Für das Portal das private Publikationspaket zusammen mit dem passenden Server aktualisieren. Eigene Layouts müssen die neuen Skripte wie in den mitgelieferten Vorlagen einbinden. Ein Blog hinter einer Anmeldung braucht auch für die Indexdateien Zugriffsschutz durch den ausliefernden Server. Bei `private` oder `no-store` lädt die Suche den Index für jede Anfrage neu.

## Prüfgrundlage

- [82 Browserfälle vorher](../browser.csv) und [nachher](browser.csv) enthalten dieselben Eingaben, Bereiche, Sprachen und Zielvorgaben. 24 Aufgaben betreffen das Nachschlagen, 10 die Themensuche und 48 weitere Kontrollen. Die 82 Läufe verwendeten das ausgelieferte JavaScript in Chromium mit Lunr 2.3.9.
- [572 Titel vorher](../titel.csv) und [nachher](titel.csv) wurden mit der jeweiligen produktiven Suchfunktion unter Node.js gemessen. Massgeblich ist „Rang aktuell“. Die letzten beiden Spalten sind isolierte Vergleichsvarianten des Diagnoseskripts. Bei einem erneuten Lauf auf dem alten Build reproduzierte das angepasste Skript die frühere CSV bytegenau.
- Im Benutzerhandbuch hatten sich drei Kapiteltexte seit dem ersten Audit geändert. Für den Vergleich wurden die archivierten Originalindizes verwendet. Der zusätzliche Titeltest mit frisch erzeugten Daten ergab ebenfalls 572 von 572 auf Rang 1. Der Neuaufbau meldete 66 fehlende Bildreferenzen im Benutzerhandbuch. Die Suchdaten liessen sich erzeugen und prüfen.
- **Zugriffsprüfung.** Die Tests verwendeten simulierte OIDC-Identitäten und die Berechtigungslogik des Biblios-Servers. Im Browser wurden die von Spring MockMvc gelieferten Testseiten und API-Antworten wiedergegeben. Nur das berechtigte Gruppenmitglied fand den internen Inhalt und konnte den Link öffnen. Anonym, ohne Gruppe, nach Sitzungsablauf und beim Zurückgehen nach Abmeldung erschienen keine internen Treffer. Ein zusätzlicher Test mit privater Blogantwort prüfte, dass eine Folgeanfrage den alten Eintrag nicht wiederverwendet. Eine Anmeldung bei einem produktiven Identitätsanbieter wurde nicht durchgeführt.
- **Automatisierte Tests.** 116 Servertests, 18 ausgewählte Biblios-Tests und 21 ausgewählte Blog-Tests bestanden. Die neun [JavaScript-Tests](../../../thoth-core/src/test/js/search.test.cjs) lassen sich mit `node --test thoth-core/src/test/js/search.test.cjs` ausführen. Der [Titeltest](../titeltest.cjs) akzeptiert die beiden lokalen Ausgabeordner wie im ersten Audit beschrieben.
