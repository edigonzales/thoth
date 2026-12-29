# Präfixsuche in Titeln

**«Linien» findet Kapitel 3.8.12 «Linienzüge» auf Platz 3.** Die ersten beiden Treffer bleiben «Gerichtete Linien» und «Linien sind spezielle Strukturen». Die globale Liste wächst von 25 auf 28 Treffer. Im Referenzhandbuch allein steht das Ziel auf Platz 2.

Der [gemeinsame Suchkern](../../../thoth-core/src/main/resources/site-assets/search-core.js) fragt bei einem einzelnen Wort aus mindestens fünf Buchstaben zusätzlich den Anfang von Titelwörtern ab. Lunr verwendet dafür den vorhandenen Index. Die neuen Treffer erscheinen nach dem ersten bisherigen Treffer und nach allen bisherigen Treffern mit dem vollständigen Wort im Titel oder Inline-Code. Ohne bisherige Ergebnisse bilden sie die ganze Liste. Bereits gefundene Ziele bleiben in ihrer relativen Reihenfolge. Mehrwortanfragen, Zahlen und kurze Begriffe wie `DATE` lösen keine Erweiterung aus. Die einfache Ersatzsuche bei fehlendem Lunr bleibt unverändert.

## Vergleich mit der [Versionsgruppierung](../gruppierung/README.md)

Die lokalen Builds verwendeten bytegleiche Suchdaten für Biblios und die Blog-Sprachen DE und EN. Gemessen wurde die sichtbare Rangfolge nach der Gruppierung. Die Position einer konkreten Version ist der Platz des Treffers, der ihren Link enthält.

| Prüfung | Vorher | Mit Präfixsuche |
|---|---:|---:|
| Eindeutige Titel auf Platz 1 | 572/572 | 572/572 |
| Nachschlagen auf Platz 1 | 24/24 | 24/24 |
| Bisherige Fachbegriffe in den Top 3 | 74/77 | 74/77 |
| Ursprüngliche Themenziele in den Top 3 | 21/40 | 21/40 |
| Weitere Biblios-Themenziele gefunden | 23/24 | 24/24 |
| Davon in den Top 3 | 17/24 | 18/24 |
| Davon in den Top 5 | 23/24 | 24/24 |

- In den [82 Browserfällen](browser.csv) bleiben alle bisherigen ersten Treffer erhalten. «Fläch» liefert jetzt sechs Ergebnisse, «Koordinatensystem» 25 statt 23. Bei den [77 Fachbegriffen](fachbegriffe.csv) bleibt jeder Zielrang gleich. Bei den [24 weiteren Themenzielen](themen.csv) kommt «Linienzüge» hinzu.
- Bei den 121 Kontrollwörtern aus dem letzten Audit wachsen 29 Trefferlisten. Ihre ersten drei Plätze bleiben unverändert. Von 234 Blog-Tags haben weiterhin 212 mindestens einen passend verschlagworteten Beitrag auf Platz 1 und 228 in den Top 3. Bei `graal` fällt der zweite mit diesem Tag versehene Beitrag von 3 auf 4.

## Neue unabhängige Anfragen

Je zwölf Suchanfragen und Zieladressen aus Biblios und dem deutschen Blog wurden vor der Messung anhand der Titel festgelegt. Die [24 Einzelmessungen](neue-anfragen.csv) enthalten bewusst Wortanfänge und zusammengesetzte Wörter. Sie messen die neue Funktion und erlauben keine Hochrechnung auf alle Suchanfragen.

| Testreihe | Gefunden vorher → neu | Top 3 vorher → neu | Top 5 vorher → neu |
|---|---:|---:|---:|
| Biblios | 4 → 12 | 1 → 7 | 2 → 8 |
| Blog | 3 → 12 | 1 → 9 | 1 → 9 |
| Gesamt | 7 → 24 | 2 → 16 | 3 → 17 |

17 Ziele sind neu auffindbar, fünf behalten ihren Rang und zwei fallen zurück. Für «Struktur» fällt «Strukturattribute» von 5 auf 11, für «Datentyp» fällt «Numerische Datentypen» von 7 auf 9. Beide waren zuvor über andere Felder auffindbar. Die ergänzten Treffer schieben sich davor. Die Präfixsuche erkennt keine Wortbedeutungen. So findet «Kommen» auch «Kommentare».

Als technische Kontrolle wurden alle unterschiedlichen fünfstelligen Anfänge reiner Titelwörter mit mindestens sechs Buchstaben abgefragt. Für alle 374 Präfixe in Biblios und 147 im deutschen Blog entsprach die Zielmenge der Vereinigung der alten Treffer mit allen passenden Titelwortanfängen. Die Reihenfolge der alten Treffer und ein vorhandener erster Treffer blieben erhalten. Dieser Test unter Node.js vergleicht Zieladressen vor der Gruppierung.

## Zugriff und Betrieb

In Chromium öffnete «Linien» den richtigen Kapitelanker. Bei Einschränkung auf das Benutzerhandbuch erschien kein Link ins Referenzhandbuch. «Automatis» funktionierte auf der deutschen und englischen Blog-Suchseite.

Ein temporäres Spring-Testpaket und simulierte OIDC-Identitäten lieferten die Portalantworten für Chromium. «Inter» fand den internen Titel «Internal Home» mit zwei Versionslinks nur für das Gruppenmitglied. Anonym, ohne Gruppe, nach Ablauf der Sitzung und beim Zurückgehen nach Abmeldung waren Treffer und Versionslinks verborgen. Beide Versionen konnten mit Berechtigung geöffnet werden. Für den Blog wurde ein privater Index hinter einem Anmeldeproxy simuliert. Nach dem Entzug der Berechtigung verschwand der Treffer bei der erneuten Anfrage. Eine produktive Anmeldung wurde nicht durchgeführt.

116 reguläre Servertests, ein temporärer Portaltest, 19 Biblios-Tests, 25 Blog-Tests und 20 JavaScript-Tests bestanden. Die [JavaScript-Tests](../../../thoth-core/src/test/js/search.test.cjs) laufen mit `node --test thoth-core/src/test/js/search.test.cjs`. Beim lokalen Aufbau wurden 40 fehlende Bilder im Benutzerhandbuch gemeldet. Die Suchdaten stimmen mit dem Vergleichsstand überein. Zum Ausrollen ist die aktualisierte Datei `search-core.js` auch im privaten Biblios-Paket erforderlich.
