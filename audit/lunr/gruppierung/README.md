# Identische Kapitel in der globalen Biblios-Suche

Beim globalen Suchen zeigt Biblios dieselben Kapitel aus mehreren Ausgaben gemeinsam an. Der Titel öffnet den bestplatzierten Treffer. Jede Ausgabe hat ihren eigenen Link zum Kapitel. Die [Anzeige](../../../thoth-biblios/src/main/resources/site-assets/search.js) gruppiert erst nach der Suche und ausschliesslich innerhalb der gelieferten Treffer. Die Lunr-Bewertung, der Blog und die Suche innerhalb einer Ausgabe bleiben unverändert.

Ein Kapitel muss zur selben Dokumentation gehören und denselben Pfad relativ zur Version sowie denselben Anker haben. Titel, Seitentitel, Kapitelpfad, indexierter Text und Inline-Code müssen übereinstimmen. Die Versionskennung darf Schrägstriche enthalten. Rein visuelle Unterschiede oder Bilder sind im Suchindex nicht abgebildet. Alle Ausgaben bleiben daher direkt erreichbar.

## Bisherige Fälle

Verglichen wurde mit dem [Stand nach Einführung der Gross- und Kleinschreibung](../schreibweise/README.md). Der Rang bezeichnet den sichtbaren Platz des ersten passenden Treffers. Bei einer konkreten Zieladresse zählt der Treffer, der einen Link zu genau dieser Adresse enthält.

| Ziele | Top 3 vorher → jetzt | Top 5 vorher → jetzt | Top 10 vorher → jetzt |
|---|---:|---:|---:|
| 18 Themenziele in Biblios | 7 → 9 | 10 → 14 | 16 → 17 |
| 22 Themenziele im Blog | 12 → 12 | 19 → 19 | 21 → 21 |
| Alle 40 bisherigen Themenziele | 19 → 21 | 29 → 33 | 37 → 38 |
| 24 neue Themenziele in Biblios | 13 → 17 | 19 → 23 | 23 → 23 |

- In der [alten](../schreibweise/browser.csv) und [neuen](browser.csv) Messung bleiben alle 40 bisherigen Themenziele auffindbar. „Vererbung im Grossen“ und „Multi-Flächen“ erreichen jetzt jeweils Platz 3 statt 4. Beim Schemaimport reichen 14 sichtbare Treffer für bisher 26 Zieladressen.
- In allen 82 Browserfällen blieben die erste Zieladresse und die Menge erreichbarer Ziele identisch. Die 37 Biblios-Abfragen ergeben über alle Anfragen summiert 625 sichtbare Treffer mit 800 Zieladressen. Die 45 Blogfälle zeigen die gleiche Reihenfolge wie zuvor. Alle 24 Nachschlageaufgaben bleiben auf Platz 1.
- Alle 572 eindeutigen Titel blieben im [Titeltest](../titeltest.cjs) auf Platz 1. Die 424 Biblios-Titel wurden zusätzlich im fertigen Browserergebnis geprüft. Bei den [77 Fachbegriffen](fachbegriffe.csv) rücken vier Ziele auf. `SURFACE` und `AREA` steigen von 3 auf 2, `--metaConfig` von 5 auf 3 und `Null` von 4 auf 3. Alle anderen Ränge bleiben unverändert. Die 234 Blog-Tags ergeben unverändert 212 erste Plätze und 228 Top-3-Platzierungen.

## Unabhängige Fälle

Für [acht weitere Themen](neue-themen.csv) wurden vor dem Vergleich je drei Kapitel anhand von Dokumentation und versionsunabhängigem Pfad festgelegt. 14 der 24 Ziele rücken vor, neun bleiben auf demselben Rang und eines fehlt in beiden Läufen. Für `Linien` liefert die Suche das Kapitel „Linienzüge“ nicht. Die Gruppierung verändert die Worterkennung nicht.

Als [zusätzliche Kontrolle](kontrolle.csv) dienten die 121 unterschiedlichen kleingeschriebenen Titelwörter mit mindestens vier Buchstaben, die in mindestens drei verschiedenen Kapiteln vorkommen. Die fünf ursprünglichen Biblios-Themen wurden ausgelassen. Bei 29 dieser Anfragen ändert sich die Zusammensetzung der ersten drei Treffer. Dies misst Vielfalt, keine fachliche Vollständigkeit.

## Technik und Zugriff

- Beide lokalen Builds verwendeten bytegleiche Suchindizes. Die 40 Warnungen über fehlende Bilder im Benutzerhandbuch hatten keinen Einfluss auf den Vergleich. Chromium öffnete für „Schemaimport-Funktionen“ beide Ausgaben von ili2db mit Suchbegriff und korrektem Anker. Der Wechsel zwischen der globalen Suche und einer einzelnen Ausgabe sowie die Navigation im Verlauf wurden geprüft.
- Ein temporäres Spring-Testpaket enthielt zwei Ausgaben eines geschützten Kapitels. Chromium verwendete die mit simulierten OIDC-Identitäten erzeugten MockMvc-Antworten. Das berechtigte Gruppenmitglied sah einen Treffer mit zwei Links und konnte beide Ausgaben öffnen. Anonym, ohne Gruppe und nach Sitzungsablauf erschienen weder interner Treffer noch Versionslinks. Beide direkten Seitenaufrufe lieferten dann HTTP 404. Auch beim Zurückgehen nach Abmeldung oder Ablauf der Sitzung blieben die Links verborgen. Ein produktiver Login wurde nicht durchgeführt.
- 116 reguläre Servertests, der zusätzliche Pakettest, 19 ausgewählte Biblios-Tests und die 16 [JavaScript-Tests](../../../thoth-core/src/test/js/search.test.cjs) bestanden. Gradle übernahm die unveränderten Blog-Tests aus dem vorherigen Lauf.
