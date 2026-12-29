# Gross- und Kleinschreibung im Ranking

Die bisher geprüften 21 Biblios-Fachbegriffe erreichen jetzt alle ihr Ziel unter den ersten drei Treffern. Beim Blog zeigt sich der Vorteil vor allem bei `Content-Range` und `COG`. Von 28 neuen Zielen steigen drei, eines fällt und 24 bleiben gleich.

## Was sich ändert

Die [gemeinsame Suchfunktion](../../../thoth-core/src/main/resources/site-assets/search-core.js) fragt Lunr weiterhin unabhängig von der Schreibweise ab. Bei der Sortierung haben vollständige Titel Vorrang. Enthält die Eingabe Grossbuchstaben, folgen Treffer mit derselben Wortfolge in genau dieser Schreibweise im Titel oder im Inline-Code. Danach kommen weitere Titeltreffer und schliesslich die übrigen Ergebnisse. Die bisherige Bewertung der Wortabdeckung und die Reihenfolge von Lunr innerhalb derselben Gruppe bleiben erhalten.

Der Vergleichsstand ist die [Suche mit inlineCode](../inlineCode/README.md). Die Suchindizes aus beiden Builds sind für Biblios sowie Blog DE und EN bytegleich. Geändert wurde die Sortierung im Browser. Für das Portal gilt dieselbe Sortierung auf der vom Server freigegebenen Teilmenge.

## Fachbegriffe

| Testreihe | Ziele | Rang 1 vorher → nachher | Top 3 vorher → nachher |
|---|---:|---:|---:|
| Biblios, bisherige Stichprobe | 21 | 11 → 13 | 17 → 21 |
| Biblios, weitere Begriffe aus der Simulation | 16 | 9 → 13 | 16 → 16 |
| Biblios, neu | 14 | 11 → 10 | 12 → 11 |
| Blog, bisherige Stichprobe | 12 | 8 → 8 | 10 → 10 |
| Blog, neu | 14 | 11 → 13 | 14 → 14 |

Die [77 Einzelmessungen](fachbegriffe.csv) vergleichen die genaue Zieladresse einschliesslich Kapitelanker. Die 28 neuen Anfragen samt Zielen wurden vor der Messung anhand der Inhalte gewählt. Sie umfassen unter anderem ili2db-Optionen, Transformer-Funktionen und HTTP-Begriffe. Sechs der neuen Anfragen hatten nur einen Treffer. Die Auswahl erlaubt keine Hochrechnung auf sämtliche Suchanfragen.

- `BAG` steigt von 7 auf 2, `TEXT` von 5 auf 1, `COORD` von 4 auf 1 und `TOPIC` von 4 auf 1. Die Erklärung von `MANDATORY` in 3.6.1 bleibt auf Rang 2.
- `BOOLEAN` fällt von 1 auf 2. Die Liste der reservierten Wörter enthält genau `BOOLEAN`, die Überschrift des Zielkapitels lautet „3.8.4. Boolean“.
- Für `Null` fällt „5.1.1. null-Behandlung“ von 1 auf 4. „Boolesche und Null-Literale“ trifft die eingegebene Schreibweise und steht jetzt vorne. Bei `null` bleibt die bisherige Reihenfolge erhalten.
- Für `XML` steigt „3.8.10. Gefässe“ von 62 auf 8. Bei diesem breiten Begriff ist auch das erstplatzierte Kapitel „XML-Codierung“ plausibel.
- Im Blog steigen die festgelegten Zielbeiträge für `Content-Range` und `COG` jeweils von 2 auf 1.

## Gegenproben und Zugriffsrechte

- Chromium testete jeden der 77 Fälle auf beiden Builds auch in Kleinschreibung. Die Treffermengen waren in allen Varianten gleich. Bei kleingeschriebenen Anfragen blieb die vollständige Reihenfolge identisch.
- Die [82 bisherigen Browserfälle](../inlineCode/browser.csv) und der [neue Lauf](browser.csv) lieferten dieselben Zieladressen. Alle 24 Nachschlageziele stehen auf Rang 1. Die 40 Themenziele bleiben auffindbar, davon 7 von 18 in Biblios und 12 von 22 im Blog unter den ersten drei. Bei `QGIS Server` fällt „QGIS server vs. QGIS server“ von 1 auf 4. Die drei Titel mit `QGIS Server` rücken vor.
- Der [Titeltest](../titeltest.cjs) unter Node.js ergibt weiterhin 572 von 572 auf Rang 1. Bei den 234 kleingeschriebenen Blog-Tags bleiben 212 erste Plätze und 228 Top-3-Platzierungen erhalten.
- Das Portal wurde mit simulierten OIDC-Identitäten und in Chromium wiedergegebenen Spring-MockMvc-Antworten geprüft. Der interne Testbegriff war nur für das Gruppenmitglied sichtbar. Anonym, ohne Gruppe, nach Ablauf der Sitzung und beim Zurückgehen nach Abmeldung blieb er verborgen. Für den Blog wurde ein privater Index hinter einem Anmeldeproxy simuliert. Ein zusätzlicher Test ergänzte im freigegebenen internen Eintrag das Wort `PUBLIC`. Bei beiden Anwendungen rückte der interne Treffer für `PUBLIC` vor „Public Home“, bei `public` blieb „Public Home“ vorne. Nach Entzug des Zugriffs erschien ausschliesslich der öffentliche Treffer. Ein produktiver Login wurde nicht durchgeführt.
- 116 Servertests, 19 Biblios-Tests und 25 Blog-Tests bestanden. Ein zusätzlicher temporärer Servertest erzeugte die Portalantworten. Die 15 bestandenen [JavaScript-Tests](../../../thoth-core/src/test/js/search.test.cjs) laufen mit `node --test thoth-core/src/test/js/search.test.cjs`. Der lokale Aufbau meldete 40 fehlende Bildreferenzen im Benutzerhandbuch. Die Suchindizes stimmten mit dem vorherigen Stand überein.
