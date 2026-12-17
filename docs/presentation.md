# Präsentationskonzept – House Ravencrest

|Zeit|Wer|Inhalt und sichtbarer Nachweis|
|---|---|---|
|0–1|1|Mit der Frage beginnen, ob 500.780 Siege bei einer Million Spielen für einen Gewinn reichen. Ziel und reines Spielgeld erklären.|
|1–2|1|Systemdiagramm zeigen. Zwei Spring-Boot-Dienste, getrennte PostgreSQL-Datenbanken und vier Container.|
|2–3|2|Bankdiagramm zeigen. Namen ändern und über BalanceHandler den indirekten Abruf erklären.|
|3–4|4|Spielschichten zeigen. Vom Controller über PlayService und HttpBank bis zum RoundRepository gehen. Die beiden Organisationsformen vergleichen.|
|4–5|3|Alle acht Walzenstellungen und die Rechnung für Einsatz 10 zeigen. Auflösung der Eingangsfrage mit der Grafik.|
|5–7|2 und 4|Live-Demo unten. Ergebnis, Nettowert und Saldo am Bildschirm gegeneinander prüfen.|
|7–8|3|RoundTest und PlayServiceTest öffnen. Zufall ersetzen, alle Stopps prüfen und den Timeout erklären.|
|8–9|5|190 bestandene Tests, 100 % Zweigabdeckung, SOLID-Beispiele, SlotRules und tatsächliche Git-Beiträge zeigen. Nur tatsächlich ausgeführte Teamarbeit nennen.|
|9–10|5|Risiko zweier Datenbanken und offene Abweichungen erklären. Schluss mit dem erwarteten Verlust von 0,05 je 10 Einsatz.|

## Live-Demo

Vorher auf einem Testsystem beide Swagger-Seiten öffnen. Der lokale Docker-Lauf wurde erfolgreich geprüft. Vor dem Vortrag den Start aus dem vorgesehenen Präsentationsstand wiederholen. Als Ausweichmaterial API-Beispiele und Testprotokoll bereithalten und als gespeicherte Ergebnisse kennzeichnen.

1. Per POST user Ada anlegen, erzeugte ID aufschreiben.
2. 100 buchen, Saldo zeigen. Bei vorher bestehenden Konten unbedingt die neue ID wählen.
3. Regeln und Quoten zeigen. Eine Runde mit Einsatz 10 und frischem UUID-Schlüssel spielen.
4. Bei Sieg 109,90 und zwei Spielbuchungen zeigen, bei Verlust 90 und eine. Mit identischem Schlüssel wiederholen. Die Spiel-ID bleibt gleich.
5. Einzelrunde, Nutzerstatistik und globale Statistik zeigen. Bei vorhandenen anderen Spielern die Differenz erklären.
6. 1.000 Einsatz versuchen und 400 zeigen. Zum Schluss die Runde ausblenden. Der Saldo bleibt bestehen.

## Mögliche Rückfragen

|Frage|Antwort in eigenen Worten|
|---|---|
|Wozu zwei Dienste?|Die Aufgabe verlangt den Vergleich zweier Architekturen. Konten und Spiel haben jeweils eigene Regeln.|
|Warum getrennte Datenbanken?|Jeder Dienst entscheidet selbst über seine Daten. Zugriff auf fremde Tabellen würde die Dienste eng koppeln.|
|Warum vertikal in der Bank?|User und Transaction sind fachliche Bereiche. Zusammengehörige Änderungen bleiben im jeweiligen Paket.|
|Warum Schichten beim Spiel?|Eingabe, Ablauf und Speicherung sind getrennt. Round lässt sich ohne Webserver testen.|
|Wie vermeiden Sie direkte Aufrufe?|UserCheck und BalanceHandler gehen über HTTP. Die Zielmethoden rufen den Ausgangspfad nicht zurück.|
|Wo liegt Dependency Inversion?|PlayService erhält Bank und IntSupplier. Im Test ersetzen wir beide.|
|Wie wurde testgetrieben gearbeitet?|Drei frühe Test-Commits vor den Implementierungen zeigen es für ausgewählte Kernfälle. Die Adapter wurden teilweise später getestet.|
|Warum BigDecimal?|Exakte Dezimalarithmetik. Ganze Einsätze vermeiden Cent-Rundung beim Faktor 1,99.|
|Wie kommunizieren die Dienste?|HttpBank liest den Saldo und schickt Einsatz und Auszahlung mit einem Schlüssel an die Bank.|
|Was passiert bei Ausfall?|Vor der Ziehung kann 503 entstehen. Nach einer unklaren Buchung denselben Schlüssel wiederholen. Ohne Schlüssel ist eine manuelle Prüfung nötig.|
|Wie entsteht der Hausvorteil?|Vier von acht Stopps zahlen 1,99 aus. 0,5 × 1,99 = 0,995. Es fehlen 0,005 pro Einheit.|
|Wie testen Sie Zufall?|Alle acht Zahlen direkt an Round übergeben. Im Service liefert ein Mock gezielt 0 oder 7.|
|Wie lief die Teamarbeit?|Die tatsächlichen Aufgaben, Commits, Pull Requests und Reviews der Gruppenmitglieder erläutern. Noch nicht erfolgte Zusammenarbeit nicht als abgeschlossen darstellen.|
|Was schützt das Konto?|Eine Sperre und die erneute Deckungsprüfung in derselben Banktransaktion. Ein eindeutiger Schlüssel verhindert doppelte Spielbuchungen.|
|Was würden Sie verbessern?|Offene Runden automatisch abgleichen, Abrechnungspartner absichern und Last bei langen Buchungslisten reduzieren.|

## Aktuelle Qualitätsnachweise

|Nachweis|Ergebnis|
|---|---|
|Automatisierte Tests|190 von 190 bestanden|
|Zweigabdeckung|100 % in beiden Microservices|
|Docker-Container|4 von 4 healthy|
|REST-Endpunkte|22 manuell geprüft|
|Gewinnwahrscheinlichkeit|50 %|
|Hausvorteil|0,5 %|
|Simulation|1.000.000 Spielrunden|

Die Rollenverteilung und der Zeitplan sind Vorschläge.
Eine gemeinsame Präsentationsprobe steht noch aus.

100 % Zweigabdeckung bedeutet nicht automatisch
vollständige Pfadabdeckung oder Fehlerfreiheit.
