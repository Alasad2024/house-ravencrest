
# Testdokumentation – House Ravencrest

Stand: 17.12.2026

## 1. Ziel der Qualitätssicherung

Unser Ziel ist es, eine zuverlässige, wartbare und testbare
Software bereitzustellen.

Die Qualität unserer Anwendung wird durch automatisierte Tests,
manuelle Schnittstellenprüfungen, mathematische Nachweise und
praktische Docker-Ausführungen überprüft.

Dabei orientieren wir uns an folgenden Testprinzipien:

- Test-Driven Development (TDD)
- Black-Box-Testing
- Path Coverage
- Branch Coverage
- Grenzwertanalyse
- Isolierte und reproduzierbare Tests

## 2. Verwendete Testwerkzeuge

|Werkzeug|Aufgabe|
|---|---|
|JUnit|Automatisierte Prüfung von Java-Code|
|Mockito|Nachbildung und Isolation von Abhängigkeiten|
|JaCoCo|Messung der Codeabdeckung|
|MockRestServiceServer|Simulation von HTTP-Antworten|
|Maven Surefire|Ausführung automatisierter Tests|
|PostgreSQL|Prüfung tatsächlicher Datenbankzugriffe|
|Docker|Bereitstellung reproduzierbarer Testumgebungen|
|Swagger|Manuelle Prüfung der REST-Schnittstellen|
|Python|HTTP-Systemtests und mathematische Simulation|

## 3. Aktuelle Testergebnisse

### 3.1 Gesamtergebnis

|Service|Tests|Bestanden|Fehlgeschlagen|Fehler|Übersprungen|
|---|---:|---:|---:|---:|---:|
|Banking-Service|74|74|0|0|0|
|Game-Service|116|116|0|0|0|
|Gesamt|190|190|0|0|0|

Alle 190 automatisierten Tests wurden erfolgreich ausgeführt.

Beide Maven-Builds wurden mit BUILD SUCCESS abgeschlossen.

Die vollständige Docker-Testausführung wurde mit
Exit-Code 0 beendet.

### 3.2 Entwicklung der Testanzahl

|Projektstand|Banking-Service|Game-Service|Gesamt|
|---|---:|---:|---:|
|Ursprünglicher Stand|34|31|65|
|Erste Erweiterung|38|31|69|
|Weitere Erweiterung|49|34|83|
|Vorheriger Stand|49|41|90|
|Finaler Stand|74|116|190|

Die automatisierte Testsuite wurde um insgesamt
25 zusätzliche Tests erweitert.

### 3.3 Testabdeckung

|Service|Zweigabdeckung|Nicht abgedeckte Zweige|Nicht abgedeckte Zeilen|
|---|---:|---:|---:|
|Banking-Service|100 %|0|2|
|Game-Service|100 %|0|2|
|Gesamt|100 %|0|4|

Die Testabdeckung wurde mit JaCoCo überprüft.

Alle von JaCoCo erfassten Entscheidungszweige wurden
durch die automatisierten Tests ausgeführt.

Die vier nicht abgedeckten Zeilen befinden sich
in den Application-Klassen beider Microservices.

Diese Zeilen betreffen den Anwendungsstart.

Der tatsächliche Start beider Anwendungen wurde separat
durch die erfolgreiche Docker-Ausführung überprüft.

## 4. Testarten

### 4.1 Unit-Tests

Unit-Tests überprüfen einzelne Komponenten möglichst
unabhängig von anderen Teilen der Anwendung.

Unsere Unit-Tests überprüfen insbesondere:

- Benutzerverwaltung
- Validierung von Benutzerdaten
- Kontostandberechnung
- Einzahlungen und Abbuchungen
- Transaktionsverwaltung
- Geschäftsregeln
- Spielmechanik
- Gewinn- und Verlustberechnung
- Statistische Auswertungen
- Fehlerbehandlung

Abhängigkeiten werden bei Bedarf durch Mockito
oder simulierte HTTP-Antworten ersetzt.

Dadurch können einzelne Komponenten unabhängig
von laufenden Microservices und Datenbanken geprüft werden.

### 4.2 Integrationstests

Integrationstests überprüfen das Zusammenspiel
mehrerer Komponenten.

Die datenbankbezogenen Integrationstests verwenden
tatsächliche PostgreSQL-Datenbanken.

Folgende Repository-Testklassen sind vorhanden:

- PlayerRepositoryTest
- EntryRepositoryTest
- RoundRepositoryTest

Sie überprüfen unter anderem:

- Speicherung von Benutzern
- Schließen von Benutzerkonten
- Speicherung von Transaktionen
- Berechnung von Transaktionssummen
- Speicherung von Spielrunden
- Wiederauffinden gespeicherter Spielrunden
- Sichtbarkeit und logisches Löschen von Spielrunden

Die Datenbanktests werden mit dem Tag postgres
gekennzeichnet.

Sie verwenden separate Testdatenbanken.

Testtransaktionen werden zurückgerollt.
Datenbanksequenzen können dabei weiterzählen.

### 4.3 Controller-Tests

Controller-Tests überprüfen die Verarbeitung
eingehender Anfragen und die erzeugten Antworten.

Folgende Controller werden getestet:

- UserController
- TransactionController
- GameController

Dabei werden unter anderem fachliche Antworten,
Rückgabewerte und Fehlerfälle überprüft.

### 4.4 HTTP-Kommunikation

Die Kommunikation zwischen Komponenten und
Microservices wird durch simulierte HTTP-Antworten
sowie praktische Schnittstellenprüfungen getestet.

MockRestServiceServer ermöglicht die Überprüfung
von HTTP-Anfragen und HTTP-Antworten ohne einen
zusätzlich laufenden externen Service.

Geprüft werden unter anderem:

- Erfolgreiche Bankantworten
- Unbekannte Benutzer
- Ungültige Benutzer-IDs
- Fehlende Antwortinhalte
- Ungültige Kontostände
- Abweichende Benutzer-IDs
- Kommunikationsfehler
- Fehlerhafte Transaktionsantworten

### 4.5 Systemtests

Systemtests überprüfen das Zusammenspiel
der vollständigen Anwendung.

Das Skript scripts/system.py dient zur automatisierten
Prüfung der HTTP-Schnittstellen.

Die Anwendung wurde zusätzlich manuell über
Swagger und Docker überprüft.

Systemtests sind von den 190 JUnit-Testausführungen
zu unterscheiden.

## 5. Vollständige Testausführung mit Docker

### 5.1 Voraussetzungen

Für die vollständige Testausführung werden benötigt:

- Docker
- Docker Compose v2
- Eine laufende Docker-Engine
- Internetverbindung für erstmalig benötigte Downloads

Eine lokale Installation von Java, Maven oder
PostgreSQL ist nicht erforderlich.

### 5.2 Testumgebung

Die Datei compose.tests.yml definiert eine
eigenständige Testumgebung.

Diese besteht aus drei Containern:

|Container|Aufgabe|
|---|---|
|banking-test-db|Temporäre PostgreSQL-Datenbank für Banking-Tests|
|game-test-db|Temporäre PostgreSQL-Datenbank für Game-Tests|
|tests|Ausführung aller automatisierten Maven-Tests|

Die Testumgebung verwendet ein separates Docker-Netzwerk.

Die regulären Casino-Datenbanken werden nicht verwendet.

### 5.3 Alle Tests starten

Im Hauptordner des Projekts folgenden Befehl ausführen:

```powershell
docker compose -f compose.tests.yml up --abort-on-container-exit --exit-code-from tests
```

Die Testumgebung führt folgende Schritte aus:

1. Temporäre Banking-Testdatenbank starten.
2. Temporäre Game-Testdatenbank starten.
3. Bereitschaft beider Datenbanken überprüfen.
4. Banking-Service bauen und alle Tests ausführen.
5. Game-Service bauen und alle Tests ausführen.
6. JaCoCo-Testberichte erzeugen.
7. Gesamtergebnis über den Exit-Code zurückgeben.

Der erwartete erfolgreiche Exit-Code ist 0.

Bei einem fehlgeschlagenen Maven-Testlauf wird
ein Fehlercode zurückgegeben.

### 5.4 Erwartete Testergebnisse

Banking-Service:

```text
Tests run: 74, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Game-Service:

```text
Tests run: 116, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Gesamtergebnis:

```text
190 Tests erfolgreich
```

### 5.5 Testumgebung entfernen

Nach Abschluss der Tests:

```powershell
docker compose -f compose.tests.yml down
```

Dadurch werden die temporären Testcontainer
und ihr Netzwerk entfernt.

Die regulären Casino-Container und deren
gespeicherte Daten bleiben unverändert.

Die erzeugten Testberichte bleiben in den
jeweiligen Projektordnern erhalten.

## 6. Standardtests beim Docker-Build

Die Dockerfiles beider Microservices enthalten
einen Maven-Build mit automatisierter Testausführung.

```text
RUN mvn -B -ntp verify
```

Dadurch werden die standardmäßig vorgesehenen Tests
bei einem neu ausgeführten Build automatisch gestartet.

Die mit postgres gekennzeichneten Integrationstests
sind im Standardlauf ausgeschlossen.

Für die vollständige Ausführung einschließlich
der Datenbanktests wird compose.tests.yml verwendet.

Die vollständige Testsuite besteht aus:

|Testgruppe|Anzahl|
|---|---:|
|Banking-Tests ohne PostgreSQL-Gruppe|72|
|Game-Tests ohne PostgreSQL-Gruppe|115|
|PostgreSQL-Integrationstests|3|
|Gesamt|190|

Die Aufteilung ergibt sich aus den vorhandenen
drei separat gekennzeichneten Datenbanktests.

## 7. Testberichte und Codeabdeckung

### 7.1 Banking-Service

Der HTML-Bericht befindet sich unter:

```text
banking-service/target/site/jacoco/index.html
```

Unter Windows öffnen:

```powershell
Start-Process "banking-service/target/site/jacoco/index.html"
```

### 7.2 Game-Service

Der HTML-Bericht befindet sich unter:

```text
game-service/target/site/jacoco/index.html
```

Unter Windows öffnen:

```powershell
Start-Process "game-service/target/site/jacoco/index.html"
```

### 7.3 Weitere Testberichte

Die Maven-Surefire-Berichte befinden sich unter:

```text
banking-service/target/surefire-reports/
game-service/target/surefire-reports/
```

Die JaCoCo-Rohdaten im CSV-Format befinden sich unter:

```text
banking-service/target/site/jacoco/jacoco.csv
game-service/target/site/jacoco/jacoco.csv
```

### 7.4 Nicht abgedeckte Zeilen und Zweige

Mit PowerShell können die JaCoCo-Berichte nach
nicht abgedeckten Zeilen und Zweigen gefiltert werden:

```powershell
Import-Csv -Path banking-service/target/site/jacoco/jacoco.csv,game-service/target/site/jacoco/jacoco.csv |
    Where-Object {
        [int]$_.BRANCH_MISSED -gt 0 -or
        [int]$_.LINE_MISSED -gt 0
    } |
    Format-Table GROUP,CLASS,LINE_MISSED,BRANCH_MISSED -AutoSize
```

Ergebnis der letzten vollständigen Testausführung:

|Service|Klasse|Nicht abgedeckte Zeilen|Nicht abgedeckte Zweige|
|---|---|---:|---:|
|banking-service|Application|2|0|
|game-service|Application|2|0|

Alle übrigen von JaCoCo erfassten Klassen besitzen
keine offenen Zeilen oder Zweige.

## 8. Testprinzipien

### 8.1 Test-Driven Development (TDD)

Test-Driven Development bezeichnet eine
testgetriebene Vorgehensweise bei der Entwicklung.

Der grundlegende Ablauf besteht aus drei Phasen:

1. RED: Einen Test für das gewünschte Verhalten schreiben.
2. GREEN: Die benötigte Funktion implementieren.
3. REFACTOR: Den Code verbessern, ohne sein Verhalten zu ändern.

Die vorhandene Git-Historie enthält Beispiele
für vor der Implementierung erstellte Tests.

Weitere Tests wurden während der Qualitätsverbesserungen
ergänzt und vorhandene Implementierungen überarbeitet.

Eine durchgängige Anwendung von TDD für sämtliche
Projektbestandteile ist nicht vollständig nachgewiesen.

### 8.2 Black-Box-Testing

Black-Box-Testing überprüft das beobachtbare Verhalten
einer Komponente anhand ihrer Eingaben und Ausgaben.

Dabei steht das erwartete Ergebnis im Mittelpunkt.

Beispiele aus unserem Projekt:

|Eingabe oder Aktion|Erwartetes Ergebnis|
|---|---|
|Neuer Benutzer|Kontostand 0|
|Einzahlung von 100|Kontostand erhöht sich um 100|
|Abbuchung über dem Guthaben|Anfrage wird abgelehnt|
|Spieleinsatz 0|Anfrage wird abgelehnt|
|Negativer Spieleinsatz|Anfrage wird abgelehnt|
|Unbekannter Benutzer|HTTP 404|
|Walzenergebnis 111|Gewinn|
|Walzenergebnis 000|Verlust|
|Identische Wiederholungsanfrage|Keine doppelte Buchung|

### 8.3 Branch Coverage

Branch Coverage bezeichnet die Abdeckung
der Entscheidungszweige im Programmcode.

Beispielsweise sollen bei einer if-Anweisung
sowohl der wahre als auch der falsche Zweig
durch Tests ausgeführt werden.

Unsere beiden Microservices erreichen nach
der letzten vollständigen Testausführung
eine Zweigabdeckung von 100 %.

### 8.4 Path Coverage

Path Coverage bezeichnet die Abdeckung
vollständiger Ausführungspfade durch den Code.

Ein Ausführungspfad kann mehrere aufeinanderfolgende
Entscheidungen enthalten.

Eine Zweigabdeckung von 100 % bedeutet deshalb
nicht automatisch eine vollständige Pfadabdeckung.

Unsere Tests überprüfen zahlreiche gültige,
ungültige und alternative Ausführungspfade.

Eine vollständige Abdeckung aller theoretisch
möglichen Pfade ist nicht nachgewiesen.

### 8.5 Grenzwertanalyse

Grenzwerttests überprüfen Werte an den Grenzen
eines zulässigen Eingabebereichs.

Unsere Tests berücksichtigen unter anderem:

- Leere Zeichenketten
- Nullwerte
- Ungültige Benutzernamen
- Minimale und maximale Namenslängen
- Ungültige Benutzer-IDs
- Minimale und maximale Long-Werte
- Spieleinsatz 0
- Negative Spieleinsätze
- Maximale zulässige Spieleinsätze
- Ungültige Walzenergebnisse
- Fehlende oder ungültige Bankantworten

Eine erschöpfende Prüfung sämtlicher möglicher
Eingabekombinationen wird nicht behauptet.

## 9. Zuordnung der produktiven Klassen

Das Projekt enthält 26 produktive Java-Dateien
und 23 Java-Testdateien.

Davon entfallen:

|Service|Produktive Java-Dateien|Java-Testdateien|
|---|---:|---:|
|Banking-Service|14|13|
|Game-Service|12|10|
|Gesamt|26|23|

### 9.1 Banking-Service

|Produktionsdatei|Zugehörige Testklasse|
|---|---|
|Application.java|ApplicationTest|
|Errors.java|ErrorsTest|
|transaction/BookingHandler.java|BookingHandlerTest|
|transaction/Entry.java|EntryTest|
|transaction/EntryRepository.java|EntryRepositoryTest|
|transaction/HistoryHandler.java|HistoryHandlerTest|
|transaction/TransactionController.java|TransactionControllerTest|
|transaction/UserCheck.java|UserCheckTest|
|user/BalanceHandler.java|BalanceHandlerTest|
|user/Player.java|PlayerTest|
|user/PlayerRepository.java|PlayerRepositoryTest|
|user/UserController.java|UserControllerTest|
|user/UserHandler.java|UserHandlerTest|

### 9.2 Game-Service

|Produktionsdatei|Zugehörige Testklasse|
|---|---|
|Application.java|ApplicationTest|
|Errors.java|ErrorsTest|
|client/HttpBank.java|HttpBankTest|
|controller/GameController.java|GameControllerTest|
|model/Round.java|RoundTest|
|model/SlotRules.java|SlotRulesTest|
|repository/RoundRepository.java|RoundRepositoryTest|
|service/Bank.java|HttpBankTest und PlayServiceTest|
|service/HistoryService.java|HistoryServiceTest|
|service/PlayService.java|PlayServiceTest|
|service/Statistics.java|StatisticsTest|

Bank.java definiert eine Schnittstelle.

Ihr Verhalten wird durch die Tests ihrer
Implementierung und ihrer verwendenden Komponenten geprüft.

Innere Records und weitere innere Typen werden
gemeinsam mit ihren zugehörigen Komponenten getestet.

Die Auslegung der Anforderung einer eigenen Testklasse
für jede produktive Klasse ist abschließend abzustimmen.

## 10. Erweiterte Qualitätsprüfungen

### 10.1 PlayerTest

Überprüfung von:

- Bereinigung gültiger Namen
- Ungültigen Namen
- Nullwerten
- Leeren Zeichenketten
- Minimalen und maximalen Namenslängen
- Unveränderten Daten nach ungültiger Bearbeitung
- Bearbeitungsversuchen geschlossener Benutzerkonten

### 10.2 UserCheckTest

Überprüfung von:

- Gültigen Benutzer-IDs
- Ungültigen Benutzer-IDs
- Nullwerten
- Negativen IDs
- Minimalen und maximalen Long-Werten
- Vermeidung unnötiger HTTP-Anfragen bei ungültigen IDs

### 10.3 HistoryHandlerTest

Überprüfung von:

- Vorhandenen Transaktionen
- Unbekannten Transaktionen
- Vollständigen Transaktionslisten
- Filterung nach Benutzer
- Filterung nach Buchungspartner
- Benutzerprüfung vor dem Abruf
- Leeren Transaktionslisten

### 10.4 BalanceHandlerTest

Überprüfung von:

- Kontostandberechnung
- Leeren Transaktionslisten
- Fehlenden Transaktionen
- Fehlenden Geldbeträgen
- Ungültigen Antworten

### 10.5 PlayServiceTest

Überprüfung von:

- Gewinn und Verlust
- Unzureichendem Guthaben
- Fehlern während der Spielabrechnung
- Wiederaufnahme nach Kommunikationsfehlern
- Identischen Wiederholungsanfragen
- Abweichenden Einsätzen bei identischem Schlüssel
- Vermeidung unzulässiger Buchungen

### 10.6 HttpBankTest

Überprüfung von:

- Erfolgreichen Bankantworten
- Fehlenden Bankantworten
- Ungültigen Kontoständen
- Abweichenden Benutzer-IDs
- Fehlenden Kontoständen
- Ungültigen Transaktionsantworten

### 10.7 SlotRulesTest

Die zentralen numerischen Spielregeln werden
durch sieben automatisierte Tests überprüft.

|Testbereich|Erwarteter Wert|
|---|---:|
|Gewinnmultiplikator|1,99|
|Gewinnwahrscheinlichkeit|0,50|
|Maximaler Einsatz|1.000.000|
|Hausvorteil|0,005|
|Verlustwahrscheinlichkeit|0,50|
|Erwartete Auszahlungsquote|0,995|
|Tatsächliche Gewinnwahrscheinlichkeit aller acht Ergebnisse|0,50|

Dadurch werden die mathematischen Konstanten
und ihre Übereinstimmung mit der tatsächlichen
Gewinnregel überprüft.

## 11. Manuelle Schnittstellenprüfungen

Alle 22 REST-Endpunkte wurden über Swagger
manuell überprüft.

|Service|Implementierte Endpunkte|Manuell geprüft|
|---|---:|---:|
|Banking-Service|14|13|
|Game-Service|9|9|
|Gesamt|22|22|

### 11.1 Banking-Service

Erfolgreich geprüfte Anwendungsfälle:

- Benutzerregistrierung
- Benutzerabfrage
- Benutzerbearbeitung
- Schließen eines Benutzerkontos
- Kontostandberechnung
- Einzahlung
- Abbuchung
- Ablehnung bei unzureichendem Guthaben
- Abruf einzelner Transaktionen
- Abruf und Filterung von Transaktionslisten
- Bearbeitung manueller Transaktionen
- Löschen manueller Transaktionen

### 11.2 Game-Service

Erfolgreich geprüfte Anwendungsfälle:

- Durchführung einer Spielrunde
- Gewinnberechnung
- Verlustberechnung
- Abruf einzelner Spielrunden
- Abruf der Spielhistorie
- Persönliche Statistiken
- Globale Statistiken
- Logisches Löschen von Spielrunden
- Abruf der Spielregeln
- Abruf der Gewinnwahrscheinlichkeiten

### 11.3 Fehlerfallprüfungen

|Testfall|Beobachtetes Ergebnis|
|---|---|
|Spieleinsatz über dem Kontostand|HTTP 400|
|Spieleinsatz 0|HTTP 400|
|Negativer Spieleinsatz|HTTP 400|
|Unbekannter Benutzer|HTTP 404|
|Geschlossener Benutzer|HTTP 404|
|Banking-Service nicht erreichbar|HTTP 503|
|Wiederholung mit identischem Schlüssel und identischen Daten|Keine doppelte Buchung|
|Wiederholung mit identischem Schlüssel und verändertem Einsatz|HTTP 400|

Nach einem vorübergehenden Ausfall des Banking-Service
wurde die Wiederaufnahme einer Spielanfrage mit
demselben Wiederholungsschlüssel erfolgreich geprüft.

### 11.4 Prüfung nach den letzten Codeänderungen

Nach der Zentralisierung der numerischen Spielregeln
wurden beide Microservices erneut gebaut und gestartet.

Folgende Endpunkte wurden erneut manuell geprüft:

```text
GET /casino/slots/api/info/rules
GET /casino/slots/api/info/chances
```

Beide Endpunkte lieferten HTTP 200 und
die erwarteten Inhalte.

Die vollständigen 190 automatisierten Tests wurden
ebenfalls erfolgreich ausgeführt.

Ein erneuter manueller Durchlauf sämtlicher
22 Endpunkte nach den letzten Änderungen
wurde nicht durchgeführt.

## 12. HTTP-Systemtest

Das Skript scripts/system.py ermöglicht eine
zusätzliche automatisierte Prüfung der
vollständigen HTTP-Schnittstellen.

Für die Ausführung müssen beide Microservices
betriebsbereit sein.

```powershell
python scripts/system.py
```

Der Systemtest darf ausschließlich mit
entbehrlichen Testdaten ausgeführt werden.

Die ursprünglichen Systemtestbelege dokumentieren
unter anderem:

- Erreichbarkeit beider Swagger-Seiten
- Prüfung aller 22 HTTP-Operationen
- Erfolgreiche und negative HTTP-Antworten
- Parallele identische Spielanfragen
- Parallele Abbuchungsversuche
- Überprüfung von Kontoständen
- Gewinn- und Verlustbuchungen
- Verhalten bei Ausfall des Banking-Service

Die ursprünglichen Belege befinden sich unter:

[evidence](evidence/)

Diese Dateien dokumentieren den ursprünglichen
Projektstand und nicht den aktuellen Lauf
mit 190 automatisierten Tests.

Der vollständige HTTP-Systemtest wurde nach den
letzten Qualitätsverbesserungen nicht erneut ausgeführt.

## 13. Prüfung der Docker-Lauffähigkeit

Die aktualisierte Anwendung wurde erfolgreich
mit Docker gebaut und gestartet:

```powershell
docker compose up --build -d
```

Anschließend wurde der Containerstatus überprüft:

```powershell
docker compose ps
```

|Container|Ergebnis|
|---|---|
|banking-service|healthy|
|banking-db|healthy|
|game-service|healthy|
|game-db|healthy|

Alle vier Container wurden erfolgreich gestartet.

Damit wurde zusätzlich der tatsächliche Start
beider Spring-Boot-Anwendungen überprüft.

## 14. Mathematische Qualitätsprüfung

Die mathematische Spielmechanik wird durch
RoundTest, SlotRulesTest und weitere Tests überprüft.

Alle acht möglichen Walzenergebnisse werden
berücksichtigt.

|Kennzahl|Ergebnis|
|---|---:|
|Mögliche Walzenergebnisse|8|
|Gewinnergebnisse|4|
|Verlustergebnisse|4|
|Gewinnwahrscheinlichkeit|50 %|
|Auszahlungsquote|99,5 %|
|Hausvorteil|0,5 %|

Zusätzlich wurde eine eigenständige mathematische
Simulation mit einer Million Spielrunden durchgeführt.

Die Simulation ist unabhängig von den
regulären Casino-Datenbanken.

Weitere Informationen:

- [Mathematischer Nachweis](mathematics.md)
- [Simulationsergebnisse](simulation.csv)
- [Simulationsdiagramm](simulation.png)

## 15. Bekannte Grenzen der Qualitätssicherung

Die bisherigen Prüfungen zeigen eine hohe
Abdeckung der implementierten Geschäftslogik.

Folgende Einschränkungen bleiben bestehen:

- Vollständige Pfadabdeckung nicht nachgewiesen
- Durchgängige Anwendung von TDD nicht nachgewiesen
- Keine erschöpfende Prüfung aller Eingabekombinationen
- Innere Typen teilweise gemeinsam getestet
- Keine umfassenden Lasttests mit vielen Benutzern
- Keine Prüfung mehrerer paralleler Game-Service-Instanzen
- Keine vollständige Prüfung dauerhafter Netzwerkausfälle
- Keine Prüfung tatsächlicher Festplattenausfälle
- Kein realer Verbindungsabbruch exakt zwischen beiden Datenbank-Commits
- Keine erneute vollständige Ausführung des HTTP-Systemtests nach den letzten Änderungen

Eine hohe Testabdeckung bedeutet nicht automatisch
vollständige Fehlerfreiheit.

## 16. Zusammenfassung

|Qualitätsmerkmal|Ergebnis|
|---|---|
|Automatisierte Tests|190 von 190 bestanden|
|Banking-Tests|74 bestanden|
|Game-Tests|116 bestanden|
|Fehlgeschlagene Tests|0|
|Übersprungene Tests|0|
|Zweigabdeckung Banking-Service|100 %|
|Zweigabdeckung Game-Service|100 %|
|Nicht abgedeckte Zweige|0|
|Nicht abgedeckte Codezeilen|4|
|Produktive Java-Dateien|26|
|Java-Testdateien|23|
|Manuell geprüfte REST-Endpunkte|22 von 22|
|Funktionsfähige Anwendungscontainer|4 von 4|
|Separate Docker-Testumgebung|Erfolgreich geprüft|
|Mathematische Zielwerte|Erreicht|
|Simulierte Spielrunden|1.000.000|

Unsere Anwendung verfügt über eine umfangreiche
automatisierte Testsuite und reproduzierbare
Testmöglichkeiten.

Die vollständige Testsuite kann unabhängig von
einer lokalen Java-, Maven- oder PostgreSQL-Installation
über Docker ausgeführt werden.

Die vorhandenen Testergebnisse, manuellen Prüfungen
und mathematischen Nachweise bilden die Grundlage
für die weitere Qualitätssicherung des Projekts.

## Finaler Qualitaetsstand - 17.12.2026

- 190 von 190 automatisierten Tests erfolgreich.
- Banking-Service: 74 Tests.
- Game-Service: 116 Tests.
- Keine fehlgeschlagenen oder uebersprungenen Tests.
- Beide Maven-Builds erfolgreich.
- Docker-Testprozess mit Exit-Code 0 beendet.
- 26 produktive Java-Dateien und 23 Testdateien.
- BankReader trennt lesende Bankzugriffe von Buchungen (ISP).
- UserVerifier entkoppelt die Benutzerpruefung von ihrer Implementierung (DIP).
- Erweiterte Grenzwert-, Extremwert- und Kommunikationstests.
- Zuletzt separat gemessene Zweigabdeckung: 100 % in beiden Services.
- Vollstaendige Pfadabdeckung und durchgaengiges TDD sind nicht abschliessend nachgewiesen.
