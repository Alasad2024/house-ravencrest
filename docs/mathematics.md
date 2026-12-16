# Wie man häufiger gewinnt und trotzdem verliert

In der Simulation gibt es **500.780 Gewinne bei einer Million Spielen**. Dennoch beträgt der Verlust 34.478 Spielgeldeinheiten. Der Grund liegt in den unterschiedlich großen Beträgen bei Sieg und Niederlage.

![Verlauf der beiden Nettosummen und theoretischer Erwartungswert](simulation.png)

## Drei Walzen und eine Entscheidung

Eine Runde kostet einen ganzen Betrag s von 1 bis 1.000.000. Das Guthaben muss den Einsatz vollständig decken. Jede Walze zeigt mit gleicher Wahrscheinlichkeit 0 oder 1. Mindestens zwei Einsen gewinnen. Kein Nachdrehen, keine weitere Entscheidung, kein Unentschieden. Die Bruttoauszahlung enthält den Einsatz.

|Stopp|Walzen|Auszahlung|Spieler netto bei s = 10|
|---:|:---:|---:|---:|
|0|000|0|−10,00|
|1|001|0|−10,00|
|2|010|0|−10,00|
|3|011|1,99 s|+9,90|
|4|100|0|−10,00|
|5|101|1,99 s|+9,90|
|6|110|1,99 s|+9,90|
|7|111|1,99 s|+9,90|

Application.stops liefert mit SecureRandom.nextInt(8) eine gleichverteilte Zahl aus 0 bis 7. Round.reels liest die drei Bits dieser Zahl. Jede der 2³ Kombinationen gehört zu genau einer Zahl. Jede hat Wahrscheinlichkeit 1/8. Auch jede feste Belegung von k Walzen kommt in genau 2^(3−k) Kombinationen vor. Damit sind die drei Walzen im Modell unabhängig. Round.won zählt die Einsen. Drei Kombinationen mit genau zwei Einsen und eine mit drei Einsen ergeben 4/8 = 50 %. Die übrigen 4/8 verlieren.

## Rechnung aus Spielersicht

* Erwartete Bruttoauszahlung = ½ × 1,99s + ½ × 0 = 0,995s.
* RTP (Return to Player, langfristiger Rückzahlungsanteil) = 0,995s / s = 99,5 %.
* Nettowert X je Runde = Auszahlung − Einsatz. E(X) = ½ × 0,99s + ½ × (−s) = −0,005s.
* Das Casino erhält das Gegenstück +0,005s. Der Hausvorteil beträgt 0,005s / s = 0,5 %.
* Schon ein Sieg und eine Niederlage zusammen ergeben bei je 10 Einsatz einen Verlust von 0,10. Zum Ausgleich wären 1 / 1,99 ≈ 50,2513 % Siege nötig.

Bei konstantem Einsatz 10 ist der erwartete Gesamtverlust nach n Runden 0,05n. Für unabhängige Runden ist die Standardabweichung des Gesamtgewinns 9,95√n, denn die beiden Einzelwerte liegen jeweils 9,95 vom Mittelwert entfernt. Bei einer Million Runden sind das 9.950. Das Gesetz der großen Zahlen betrifft den Durchschnitt. Für keine endliche Rundenzahl ist ein Casinogewinn garantiert.

Eine ganze Einheit mal 1,99 lässt sich mit zwei Nachkommastellen exakt speichern. Round setzt die Skala auf zwei, ohne zu runden. Ein Einsatz von 0,01 würde beim Runden von 0,0199 auf 0,02 den Vorteil beseitigen. Deshalb sind Centbeträge für manuelle Buchungen erlaubt, für Einsätze nur ganze Einheiten.

## Reproduzierbare Gegenprobe

|Runden|Siege|Siegquote|Spieler netto|Erwartet|Casino netto|
|---:|---:|---:|---:|---:|---:|
|1.000|490|49,000 %|−249,00|−50|249,00|
|10.000|4.909|49,090 %|−2.310,90|−500|2.310,90|
|100.000|50.025|50,025 %|−4.502,50|−5.000|4.502,50|
|1.000.000|500.780|50,078 %|−34.478,00|−50.000|34.478,00|

Die Zeilen sind Zwischenstände desselben Laufs. Python 3.12 mit Matplotlib, im Projektordner `python scripts/simulate.py`. Startwert 42017, ganze Cent, je 10 Einsatz, unbegrenzte rechnerische Deckung, Grafik alle 1.000 Runden. Das Skript rechnet unabhängig nach. Es erzeugt keine Bankbuchungen. RoundTest prüft alle acht Stopps direkt im Java-Code. Die Grafik zeigt eine mögliche Entwicklung und hat keine Vorhersagekraft für die nächste Runde.

## Spielwahl

Beide Varianten lassen sich in einer Anfrage abschließen. Für eine Würfelvariante mit fünf sechsseitigen Würfeln wären 7.776 geordnete Ergebnisse und eigene Wertungsregeln zu erklären. Die drei binären Walzen erlauben eine vollständige Tabelle, eine direkte Halbierung und acht erschöpfende Ergebnisprüfungen. Dasselbe Ziel wäre auch mit angepassten Würfelregeln erreichbar. Hier sprechen Aufwand, Testbarkeit und die kurze Erklärung für Slots.
