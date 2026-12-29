# Fachtest der Suche in Biblios und Blog

**Stand 29. Dezember 2026.** Beide Suchen finden bekannte Ziele zuverlässig. Bei der Themensuche liefern beide in 11 von 12 Aufgaben eine direkte Antwort unter den ersten drei. Zwei Aufgaben scheitern, obwohl der richtige Inhalt existiert. Die Wortwahl entscheidet in beiden Fällen darüber, ob das Ziel überhaupt in die Trefferliste gelangt.

## Gleich gewichtete Aufgaben

| Modul | Suchabsicht | Auf Rang 1 | Unter den ersten drei |
|---|---|---:|---:|
| Biblios | Nachschlagen | 10/12 | 12/12 |
| Biblios | Themensuche | 9/12 | 11/12 |
| Blog | Nachschlagen | 12/12 | 12/12 |
| Blog | Themensuche | 11/12 | 11/12 |

Die [48 Aufgaben](aufgaben.tsv) wurden vor der Messung festgelegt. Jede Aufgabe zählt einmal. Pro Modul stehen zwölf konkreten Nachschlageaufgaben zwölf Themen gegenüber, davon vier offene Begriffe, vier Begriffskombinationen und vier handlungsorientierte Eingaben inklusive zwei ganzer Fragen. Die Suchsprache ist überwiegend Deutsch. Gemessen wurden die globale Biblios-Suche und die deutsche Blog-Suchseite.

- **Nachschlagen.** Eine vorab bestimmte Adresse muss erreichbar sein. Bei gruppierten Kapiteln zählt der sichtbare Rang mit dem Link zur gesuchten Ausgabe. Die Aufgaben mischen Sprachregeln, Optionen, Tabellen, Beispiele, Seriennummern und erinnerte Titelteile. Nur `MANDATORY` und `BAG` stehen mit ihrer jeweiligen Sprachdefinition auf Rang 2.
- **Themensuche.** Die Aufgabe beschreibt den Informationsbedarf, ohne einen bestimmten Artikel vorzuschreiben. Jeder der ersten drei sichtbaren Treffer erhält 2 Punkte für eine unmittelbare Antwort oder ein anwendbares Beispiel, 1 für ergänzende Information und 0 für keinen verwertbaren Beitrag. Eine Aufgabe ist gelöst, sobald ein Treffer 2 erreicht. Eine einzelne vollständige Antwort genügt. Fehlende Plätze sind mit «–» markiert. Die Beurteilung berücksichtigt den Inhalt am Sprungziel einschliesslich direkt anschliessender Unterabschnitte.
- **Aussagekraft.** Die [Messwerte samt Links](messung.tsv) sind automatisiert erhoben. Die [fachlichen Urteile](bewertung.tsv) sind eine manuelle Einschätzung anhand der Inhalte. Die Aufgaben enthalten bekannte Fälle und neue Formulierungen. Es handelt sich um eine gezielte Stichprobe ohne produktive Suchprotokolle, unabhängige Zweitbewertung oder Nutzertest. Ein einzelner Fall entspricht pro Zeile gut acht Prozentpunkten. Die alte Kennzahl 21/40 zählte vorbestimmte Zielkapitel bei zehn Anfragen. Sie ist mit der neuen Erfolgsquote pro Aufgabe nicht vergleichbar.

## Wie hilfreich sind die ersten Treffer?

| Modul | Unmittelbare Antwort | Ergänzend | Ohne Nutzen | Beurteilte Treffer |
|---|---:|---:|---:|---:|
| Biblios | 20 | 8 | 4 | 32 |
| Blog | 24 | 2 | 5 | 31 |

Diese zweite Tabelle beschreibt die tatsächlich belegten Plätze. Sie geht nicht als zusätzliches Gewicht in die Erfolgsquote ein.

**Biblios.** «Zeichen» liefert Zeichenvorrat, XML-Zeichencodierung und anschliessend Stringliterale. Die ersten beiden beantworten die Frage direkt. «Linien» deckt Richtung, Struktur und Geometrie ab. Bei «Klasse Struktur» stehen hingegen Datenbankmetadaten vor der Sprachdefinition. Für «Wie prüfe ich ein Mapping?» zeigt erst der dritte Treffer den Befehl `validate-mapping`. Die 407 Treffer erschweren die Orientierung.

**Blog.** Bei «ÖREB» bieten Proxy, Datenbank und Lasttest drei fachlich unterschiedliche Einstiege. Bei «Bezugsrahmenwechsel» behandeln zwei der drei Beiträge ST_Fineltra. Beide sind relevant, die Vielfalt ist geringer. Bei «Höhenkurven glätten» beantwortet schon der einzige Treffer die Aufgabe.

### Zwei verfehlte Aufgaben mit Vollzugriff

| Anfrage | Befund | Kontrollanfrage |
|---|---|---|
| Kreisbogen definieren | Nur «Sichten» enthält beide Wörter, in verschiedenen Zusammenhängen. Im Kapitel 3.8.12.2 über Linienzüge mit Kreisbogen fehlt «definieren». | «Kreisbogen» bringt die Erklärung mit `ARCS` auf Rang 1. |
| Wie kann ich INTERLIS in QGIS validieren? | Drei Beiträge erwähnen alle Wörter, erklären aber keine Validierung in QGIS. Im passenden Beitrag #24 fehlt die Wortform «validieren». | «QGIS ilivalidator» bringt #24 auf Rang 1. |

Die Kontrollanfragen wurden nach der Bewertung zur Diagnose eingesetzt und zählen nicht zum Ergebnis. Der [Suchkern](../../../thoth-core/src/main/resources/site-assets/search-core.js#L79) verwirft alle Teiltreffer, sobald mindestens ein Dokument jedes Suchwort enthält. Eine höhere Titelgewichtung allein kann ausgeschlossene Treffer nicht zurückholen.

## Geschützte Inhalte

Der Browser verglich für alle 48 Aufgaben die statische Suche, eine private Auslieferung mit vollem Zugriff und eine private Auslieferung mit eingeschränkten Rechten. Die erste und die zweite lieferten dieselben geordneten Ziel- und Versionslinks. Alle 173 unterschiedlichen Ziele der protokollierten ersten drei Plätze wurden auf vorhandene lokale Seiten und gegebenenfalls Kapitelanker geprüft.

Für die eingeschränkte Sicht wurden im simulierten Backend das Referenzhandbuch (221 Einträge) und die Blogserie «INTERLIS leicht gemacht» (70 Beiträge) ausgeblendet. Diese künstliche Grenze nutzt öffentliche Inhalte. Sie entspricht keiner Aussage über produktive Berechtigungen. Bei je 14 der 24 Anfragen pro Modul enthielt die vollständige Liste danach gesperrte Links. Kein gesperrter Link erschien in der eingeschränkten Ansicht.

| Eingeschränkte Sicht | Erlaubte Nachschlageziele auf Rang 1 | Gesperrte Nachschlageziele sichtbar | Themen direkt auf Rang 1 | Themen direkt in den Top 3 |
|---|---:|---:|---:|---:|
| Biblios | 8/8 | 0/4 | 6/12 | 8/12 |
| Blog | 7/7 | 0/5 | 8/12 | 8/12 |

Die Themen behalten dieselben Anforderungen. Die niedrigere Abdeckung hängt auch davon ab, welche Antworten überhaupt noch zugänglich sind. So fehlen bei «Zeichen» ohne Referenzhandbuch die beiden direkten Antworten. Bei «Klasse Struktur» hilft weiterhin das Benutzerhandbuch auf Rang 3.

Bei fünf Eingaben wächst die Liste nach dem Filtern. Für «Codierung von Zeichenketten» bleiben von vier vollständigen Treffern keine übrig. Die Suche liefert dann 144 erlaubte Teiltreffer. Das erklärt auch, weshalb die Zahl sichtbarer Treffer allein die Güte schlecht beschreibt.

Zusätzlich bestanden alle 22 Tests von `PortalAccessTest`. Browserkontrollen mit Antworten eines Spring-Testportals und simulierten OIDC-Identitäten prüften Gruppenzugehörigkeit, beide Versionslinks, Sitzungsablauf und Zurücknavigation nach Abmeldung. Beim Blog wurde ein Anmeldeproxy mit `Cache-Control: private, no-store` simuliert, einschliesslich erneuter Anfrage nach Rechteentzug. Der Proxy muss den Index und die Artikel selbst schützen. Es fand keine Anmeldung am Produktivsystem statt.

## Empfehlung

Die Tests als Vergleichsbasis behalten. Als nächsten kleinen Versuch bei Mehrwortanfragen die besten Teiltreffer hinter vollständigen Treffern zulassen und die beiden verfehlten Aufgaben erneut messen. Bei drei oder mehr vollständigen Treffern verbessert blosses Anhängen die ersten drei Plätze nicht. Deshalb die Kontrollanfragen und den vollständigen Test erneut prüfen, bevor eine Änderung übernommen wird. An der Suche wurde für diesen Fachtest nichts geändert.

## Wiederholung

Grundlage sind die lokalen Builds der [konservativen Variante](../konservativ/README.md) mit 821 Biblios-Einträgen und 150 Blog-URLs. Die drei Suchskripte der Builds wurden mit dem Arbeitsbaum verglichen. Verwendet wurden Playwright 1.64.1 und Chromium 156.0.8078.4. Die Messung lief zweimal mit identischen gemeinsamen Messwerten.

Im Verzeichnis dieses Berichts mit Node.js, auflösbarem Playwright und installiertem Chromium ausführen. Der [Messlauf](messen.cjs) lädt die lokalen Suchseiten und Suchskripte in Chromium. Die privaten Antworten werden für diesen Vergleich in Playwright simuliert. Der Prüflauf mit dem Spring-Portal ist separat.

```sh
node messen.cjs /pfad/zur/biblios-site /pfad/zur/blog-site > vergleich.tsv
diff -u messung.tsv vergleich.tsv
node auswerten.cjs
```

Die [Auswertung](auswerten.cjs) liest die gespeicherten Tabellen. Bei geänderten Treffern zuerst die Inhalte und Urteile je Position neu prüfen, dann die Tabellen gemeinsam aktualisieren. Aus dem Projektverzeichnis lassen sich die regulären Servertests mit `./gradlew :thoth-biblios-server:test --tests '*PortalAccessTest'` wiederholen.
