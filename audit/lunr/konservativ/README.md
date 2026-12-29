# Konservative Rangfolge für Titelpräfixe

**«Strukturattribute» und «Numerische Datentypen» erreichen die ersten drei Plätze.** Unter den 24 bisherigen Präfixzielen steigt die Zahl der Top-3-Treffer um zwei, unter 24 neuen Zielen sinkt sie um eins. Alle 48 Ziele bleiben auffindbar. Beim Nachschlagen und bei den bisherigen Themenzielen bleibt jeder gemessene Zielrang gleich.

## Was sich ändert

Der [gemeinsame Suchkern](../../../thoth-core/src/main/resources/site-assets/search-core.js) verwendet weiterhin Lunr. Die Regel greift nur bei einem einzelnen Wort ab fünf Buchstaben, wenn die normale Suche Treffer hat und die Titelpräfixsuche weitere hinzufügt.

1. Der erste Treffer und alle Positionen bis zum letzten Treffer mit dem ganzen Wort im Titel oder Inline-Code bleiben erhalten.
2. Danach folgen alle passenden Titel, auch wenn der Volltext sie bereits gefunden hat. Einworttitel kommen zuerst. Kapitelnummern zählen dabei nicht als Wort. Innerhalb beider Gruppen gilt die Reihenfolge von Lunr.
3. Die übrigen Treffer folgen in bisheriger Reihenfolge. Jedes Ziel erscheint nur an seiner ersten Position. Biblios gruppiert danach weiterhin identische Kapitel verschiedener Versionen.

## Vergleich mit der [bisherigen Präfixsuche](../praefix/README.md)

Die beiden lokalen Builds hatten bytegleiche Suchindizes für Biblios und beide Blog-Sprachen. Die Zielränge wurden in Chromium gemessen. Bei gruppierten Kapiteln zählt die sichtbare Position mit dem Link zur gesuchten Version. Die Tabellenzeilen beschreiben unterschiedliche Prüfungen und können sich überschneiden.

| Prüfung | Vorher | Neu |
|---|---:|---:|
| Eindeutige Titel auf Rang 1 | 572/572 | 572/572 |
| [Nachschlagen](browser.csv) auf Rang 1 | 24/24 | 24/24 |
| [Fachbegriffe](fachbegriffe.csv) in den Top 3 | 74/77 | 74/77 |
| [Ursprüngliche Themenziele](browser.csv) in den Top 3 | 21/40 | 21/40 |
| [Weitere Biblios-Themenziele](themen.csv) in den Top 3 | 18/24 | 18/24 |
| [Bisherige Präfixziele](praefixe.csv) in den Top 3 | 16/24 | 18/24 |
| [Neue unabhängige Ziele](neue-anfragen.csv) in den Top 3 | 15/24 | 14/24 |
| Blog-Tags mit passendem Beitrag in den Top 3 | 228/234 | 228/234 |

Die neuen Suchanfragen und Zieladressen wurden vor dem Vergleich anhand der Titel festgelegt, je zwölf für Biblios und den deutschen Blog. Keines dieser Suchwörter kam in den bisherigen fachlichen Testreihen desselben Moduls vor. Die Stichprobe prüft gezielt Wortanfänge. Sie erlaubt keine Hochrechnung auf das Suchverhalten der Nutzer.

### Alle Rangänderungen in den 48 Präfixfällen

| Reihe | Anfrage | Ziel in Biblios | Vorher | Neu |
|---|---|---|---:|---:|
| Bisher | Struktur | Strukturattribute | 11 | 3 |
| Bisher | Datentyp | Numerische Datentypen | 9 | 2 |
| Bisher | Attribut | Codierung von Attributpfadtypen | 2 | 3 |
| Neu | Werte | Wertebereiche und Konstanten | 48 | 7 |
| Neu | Koordinaten | Parameter für Referenz- und Koordinatensysteme | 26 | 17 |
| Neu | Zeichen | Codierung von Zeichenketten | 2 | 6 |

Bei «Attribut» rückt «Attribute» auf Rang 2 vor. Bei «Zeichen» stehen nun «Zeichencodierung», zwei Kapitel namens «Zeichenketten» und die «Zeichentabelle» vor dem spezielleren Kapitel zur Codierung. Ein kurzer Titel kann einen guten Einstieg bieten, obwohl er die gesuchte Detailfrage schlechter beantwortet. «Linienzüge» bleibt für «Linien» auf Rang 3, im Referenzhandbuch allein auf Rang 2.

Im Blog behalten alle 24 ausgewählten Präfixziele ihren Rang. 9 von 12 bisherigen und 11 von 12 neuen Zielen stehen in den Top 3. Auch die Ränge der 866 Zuordnungen zwischen Beiträgen und Tags bleiben gleich.

## Weitere Kontrollen

- In den 82 Browserfällen bleiben die Trefferadressen und der erste Treffer erhalten. Nur bei «Koordinatensystem» ändert sich die sichtbare Reihenfolge. «Koordinatensysteme» ersetzt «Verschiedene Koordinatensysteme» auf Platz 3. Bei den 121 Kontrollwörtern bleiben die ersten drei Plätze unverändert.
- Alle 521 fünfstelligen Anfänge längerer Titelwörter wurden unter Node.js und in Chromium geprüft. In Biblios ändern sich vor der Versionsgruppierung 12 von 374 Listen, davon 7 in den Top 3. Nach Gruppierung ändern sich 11 sichtbare Listen, davon 8 in den Top 3. Im Blog ändern sich 2 von 147 Listen, davon eine in den Top 3. Bei «repos» tauschen die Blogbeiträge #30 und #35 die Plätze 2 und 3. Die Adressen und Rang 1 bleiben überall erhalten, ohne doppelte Treffer.
- Eine weitere Kontrolle suchte längere Wortanfänge ausserhalb der fachlichen Fälle, bei denen die Präfixsuche sowohl zusätzliche als auch bereits gefundene Titel liefert. Bei [51 solchen Anfragen in Biblios](ueberschneidungen.csv) änderten sich 18 der ersten drei Titelfolgen. Der erste Treffer und der Bereich bis zum letzten exakten Titel- oder Inline-Code-Treffer blieben erhalten. Diese Kontrolle misst Verschiebungen ohne vorgegebene Relevanzurteile.

## Geschützte Inhalte und Betrieb

In Chromium wurden Antworten aus einem Spring-Testportal mit simulierten OIDC-Identitäten verwendet. Nur das Gruppenmitglied sah bei «Inter» den internen Treffer und konnte beide Versionen öffnen. Anonym, ohne Gruppe, nach Sitzungsablauf und beim Zurückgehen nach Abmeldung waren die internen Links verborgen. Ein zusätzlicher Test mit kontrollierten Titeln prüfte dieselbe Rangregel in Biblios und im Blog. «Strukturattribute» erschien nur mit Berechtigung auf Platz 2 und war nach erneuter Anmeldung wieder sichtbar.

Für den Blog wurde ein Anmeldeproxy simuliert. Im Betrieb muss der Proxy auch die Suchindizes schützen und private Antworten mit `Cache-Control: private, no-store` kennzeichnen. Eine Anmeldung am Produktivsystem fand nicht statt. Beim Ausrollen muss die neue `search-core.js` auch im privaten Biblios-Paket enthalten sein.

116 reguläre Servertests, ein temporärer Portaltest, 19 Biblios-Tests, 25 Blog-Tests und 22 [JavaScript-Tests](../../../thoth-core/src/test/js/search.test.cjs) bestanden. Letztere laufen mit `node --test thoth-core/src/test/js/search.test.cjs`. Der lokale Biblios-Build meldete wie zuvor 40 fehlende Bilder im Benutzerhandbuch.
