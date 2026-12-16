# Abschlussbericht · House Ravencrest · 16.12.2026

**Ergebnis.** Eine eigenständige Referenz mit zwei ausführbaren Spring-Boot-Projekten, PostgreSQL-Schemata, 13 Bank- und neun Spieloperationen, REST-Kommunikation, OpenAPI, Tests, Containerkonfiguration, Git-Verlauf und Lernunterlagen. Kein Zugriff auf das Gruppenrepository. Kein Upload zu GitHub, keine Einladung und keine Abgabe. Beide Dienste liefen lokal außerhalb von Docker. Die 22 Operationen, die HTML-Seiten und die API-Beschreibungen wurden per HTTP geprüft. Die Swagger-Bedienung im Browser bleibt manuell zu erproben.

[Prüfergebnisse](testing.md) · [Anforderungsmatrix](requirements.md) · [Windows-Start](../README.md) · [Aufgaben und Übergabe](../CONTRIBUTING.md)

## Einschätzung anhand der PDF

|Kriterium|Max.|Nachweis|Schwäche und nächste Prüfung|Einschätzung|
|---|---:|---|---|---|
|SOLID|30|Bank-Vertrag, getrennte Handler, austauschbare Zufallsquelle, solid.md|Wiederholte Quote und Regeltexte können auseinanderlaufen. Gemeinsamen Vertragscheck ergänzen.|Gut begründet, Review offen|
|Funktionen|30|22 Operationen, Salden, Paralleltest, Statistik und Acht-Fälle-Beweis|Abweichungen bei geschützten Buchungen und Feldname klären. Fehler zwischen Commits real nachstellen.|Im geprüften Umfang stark|
|Architektur|15|Zwei Stile, HTTP-Selbstaufrufe, getrennte Daten, Diagramme|Globale Schreibsperre, lange Listen und synchronisierte Spielaufrufe begrenzen Skalierung.|Für lokale Demo plausibel|
|Unit-Testing|15|62 isolierte Fälle, drei zusätzliche Datenbankfälle, Abdeckungsberichte|TDD nur teilweise belegt. Eingebettete Records ohne separate Testdateien. Keine vollständige Pfadabdeckung.|Hohe gemessene Abdeckung mit offenen Pfaden|
|Lauffähigkeit|10|Zwei erfolgreiche Maven-Builds und PostgreSQL-Systemlauf, Compose 2.39.4 erkennt vier Dienste|Docker-Engine fehlte. Frischen Containerlauf vor Abgabe zwingend nachholen.|Teilnachweis|
|Präsentation|10|Drehbuch, Fragen, Live-Demo|Keine echte Teamprobe oder Präsentation erfolgt.|Vorbereitet|
|Summe der aufgeführten Maxima|110|S. 10–11|Umrechnung nicht angegeben.|Keine Notenprognose|

## Vorläufige Entscheidungen und Rückfragen

1. Die vorliegende Datei heißt Belegbeschreibung(2).pdf. Alle elf Seiten waren lesbar. Keine frühere Spielwahl im zugänglichen Material gefunden. Die Referenz verwendet binäre Slots. Ist die Beschränkung auf ganze Einsätze 1 bis 1.000.000 zulässig?
2. Soll das einzelne Feld firstNamee aus S. 3 exakt übernommen werden? Durchgehend firstName ist hier die Annahme. Basisadressen verwenden normale Schrägstriche.
3. Startsaldo 0, Partner bank und slots, keine Überziehung. Dürfen Spielbuchungen geschützt sein und manuelle Änderungen ohne Deckung 400 liefern? Sind optionale Abrechnungsfelder am Buchungsendpunkt erwünscht?
4. Ist logisches Löschen mit erhaltener Buchungshistorie richtig? Sollen globale Statistiken wie hier nur sichtbare Runden und daran beteiligte Spieler zählen?
5. Reichen gemeinsame Tests der eingebetteten Views und indirekte Tests des Bank-Interfaces? Sind weitere Nachweise für TDD, Zweige, Rollen und KI-Nutzung erforderlich?
6. Frist einschließlich Uhrzeit, Betreuerkennung, Präsentationsdauer, drei Zwischenstände und Bewertung der 110 Punkte bestätigen lassen.

## Freigabe

Noch offen sind der reine Docker-Lauf, die echte Zusammenarbeit, Abgleich mit vorhandenem Teamcode, Autoren, Reviews, externe CI, Betreuerzugang und Abgabestand. Das Zeitfenster bis 13.02.2027 ist vorläufig. Der Plan setzt eine interne Prüfung am 10.02. an. Vor Verwendung als Gruppenleistung muss jedes Mitglied seine eigene Arbeit und die Regeln für KI-Unterstützung klären.
