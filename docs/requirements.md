
# Anforderungsdokumentation – House Ravencrest

## 1. Ziel und Grundlage

Diese Dokumentation stellt die Anforderungen der offiziellen
Belegbeschreibung des Moduls Softwareengineering und
Softwarearchitekturen unserer technischen Umsetzung gegenüber.

Unser Ziel ist die Entwicklung eines modularen, wartbaren und
testbaren virtuellen Casinos unter Berücksichtigung der
vorgegebenen Softwarearchitekturen und Designprinzipien.

Das Projekt besteht aus zwei eigenständigen Microservices:

- Banking-Service
- Game-Service (Slots)

Die Anforderungsmatrix dient der systematischen Überprüfung
der funktionalen und nicht-funktionalen Anforderungen.

## 2. Bedeutung der Statusangaben

|Status|Bedeutung|
|---|---|
|Verified|Umgesetzt und im angegebenen Umfang erfolgreich überprüft|
|Implemented|Umgesetzt, abschließende Bewertung noch offen|
|Partially Fulfilled|Teilweise erfüllt oder nicht vollständig nachgewiesen|
|Documented Deviation|Dokumentierte Abweichung von der Vorgabe|
|Open|Noch zu erledigen oder abzustimmen|
|Optional|Freiwillige Anforderung|

## 3. Funktionale Anforderungen

### 3.1 Banking-Service

Basisadresse:

http://localhost:8080/casino/bank/api

|ID|Seite|Anforderung|Umsetzung|Nachweis|Status|
|---|---|---|---|---|---|
|A01|3|`GET /user/{id}`|UserController|Swagger, Unit-Tests|Documented Deviation|
|A02|3–4|`GET /user/{id}/balance`|UserController, BalanceHandler|Swagger, Unit-Tests|Verified|
|A03|4|`GET /users`|UserController|Swagger, Unit-Tests|Verified|
|A04|4|`POST /user`|UserController, UserHandler|Swagger, Unit-Tests|Verified|
|A05|4–5|`PUT /user/{user_id}`|UserController, UserHandler|Swagger, Unit-Tests|Verified|
|A06|5|`DELETE /user/{user_id}`|UserController, UserHandler|Swagger, Unit-Tests|Verified|
|A07|5|`GET /transaction/{transaction_id}`|TransactionController, HistoryHandler|Swagger, Unit-Tests|Verified|
|A08|5–6|`GET /transactions`|TransactionController, HistoryHandler|Swagger, Unit-Tests|Verified|
|A09|6|`GET /transactions/party/{invoicing_party}`|TransactionController, HistoryHandler|Swagger, Unit-Tests|Verified|
|A10|6–7|`GET /transactions/user/{id}`|TransactionController, HistoryHandler|Swagger, Unit-Tests|Verified|
|A11|7|`POST /transaction/user/{user_id}`|TransactionController, BookingHandler|Swagger, Unit-Tests|Verified|
|A12|7|`PUT /transaction/{transaction_id}`|TransactionController, BookingHandler|Swagger, Unit-Tests|Verified|
|A13|7–8|`DELETE /transaction/{transaction_id}`|TransactionController, BookingHandler|Swagger, Unit-Tests|Verified|

Alle 13 vorgesehenen Banking-Endpunkte sind implementiert
und wurden manuell überprüft.

Die Abweichung bei A01 betrifft die Verwendung von firstName
anstelle von firstNamee aus der Belegbeschreibung.

### 3.2 Game-Service

Basisadresse:

http://localhost:8081/casino/slots/api

|ID|Seite|Anforderung|Umsetzung|Nachweis|Status|
|---|---|---|---|---|---|
|A14|8|`POST /play`|GameController, PlayService|Swagger, Unit-Tests|Verified|
|A15|8|`GET /game/{game_id}`|GameController, HistoryService|Swagger, Unit-Tests|Verified|
|A16|8|`GET /games`|GameController, HistoryService|Swagger, Unit-Tests|Verified|
|A17|8|`GET /games/user/{user_id}`|GameController, HistoryService|Swagger, Unit-Tests|Verified|
|A18|8|`DELETE /game/{game_id}`|GameController, HistoryService|Swagger, Unit-Tests|Verified|
|A19|8|`GET /info/rules`|GameController, SlotRules|Swagger, Unit-Tests|Verified|
|A20|8|`GET /info/chances`|GameController, SlotRules|Swagger, Unit-Tests|Verified|
|A21|8|`GET /stats`|GameController, Statistics|Swagger, Unit-Tests|Verified|
|A22|8|`GET /stats/user/{user_id}`|GameController, Statistics|Swagger, Unit-Tests|Verified|

Alle neun vorgesehenen Game-Endpunkte sind implementiert
und wurden manuell überprüft.

### 3.3 Funktionale Prüfungen

Folgende Anwendungsfälle wurden erfolgreich überprüft:

- Benutzer erstellen, abrufen, bearbeiten und schließen
- Kontostand abrufen
- Geld einzahlen und abheben
- Abbuchungen bei unzureichendem Guthaben ablehnen
- Transaktionen abrufen und filtern
- Manuelle Transaktionen bearbeiten und löschen
- Spielrunden durchführen
- Gewinne und Verluste korrekt verbuchen
- Spielhistorie abrufen
- Spielstatistiken abrufen
- Spielrunden logisch löschen
- Spielregeln und Gewinnwahrscheinlichkeiten abrufen
- Ungültige Spieleinsätze ablehnen
- Unbekannte und geschlossene Benutzer ablehnen
- Doppelte Buchungen bei identischen Wiederholungsanfragen verhindern
- Fehler bei vorübergehend nicht erreichbarem Banking-Service behandeln

Nach den letzten Qualitätsverbesserungen wurden die Endpunkte
für Spielregeln und Gewinnwahrscheinlichkeiten erneut erfolgreich
über Swagger überprüft.

Die übrigen manuellen Endpunktprüfungen beziehen sich auf den
vorherigen Projektstand. Die aktualisierte Version wurde zusätzlich
durch den vollständigen automatisierten Testlauf geprüft.

## 4. Nicht-funktionale und weitere Anforderungen

|ID|Seite|Anforderung|Umsetzung und Nachweis|Status|
|---|---|---|---|---|
|B01|1|Virtuelles Casino und Risikodarstellung|Virtuelles Spielgeld, mathematischer Nachweis und Simulation|Verified|
|B02|1, 9|SOLID, KISS, YAGNI, DRY|Getrennte Verantwortlichkeiten, Schnittstellen und zentrale Spielregeln|Implemented|
|B03|1|Domain-Driven Design|Fachliche Modelle Player, Entry und Round|Implemented|
|B04|1–2, 9|Unterschiedliche Softwarearchitekturen|Vertical Slice Architecture und Layered Architecture|Implemented|
|B05|2, 9–10|Einzelspielerspiel und zustandslose REST-Kommunikation|Spielrunde innerhalb einer externen API-Anfrage|Verified|
|B06|2, 8–9|Interne Kooperation und Datenkonsistenz|REST-Kommunikation, Wiederholungsschlüssel und Fehlerbehandlung|Partially Fulfilled|
|B07|2–3, 9|MVC mit JSON-Views|Controller, fachliche Modelle und JSON-Antwortobjekte|Verified|
|B08|2–3, 9|Analoge vertikale Slices|Fachliche Bereiche user und transaction|Implemented|
|B09|2, 9|Schichtenarchitektur im Game-Service|controller, service, model, repository und client|Implemented|
|B10|3, 9|Java, Spring Boot und Maven|Beide Services erfolgreich gebaut|Verified|
|B11|3, 9|Separate PostgreSQL-Datenbanken|Zwei Datenbankcontainer und Repository-Tests|Verified|
|B12|3, 9|JUnit und Mockito|190 erfolgreich ausgeführte automatisierte Tests|Verified|
|B13|3, 9|Swagger für beide Services|Erfolgreiche Browser- und Endpunktprüfungen|Verified|
|B14|3, 9|Build und Start ausschließlich mit Docker|Erfolgreicher Docker-Build und Anwendungsstart|Verified|
|B15|2, 9|Vier getrennte Docker-Container|Alle vier Container mit Status healthy|Verified|
|B16|8–9|Indirekte Kommunikation zwischen den Slices|UserCheck und BalanceHandler über HTTP|Verified|
|B17|9|Integrität der Domain-Modelle|Validierung, Konstruktoren, SQL und Grenzwerttests|Implemented|
|B18|9|Dependency Injection und JPA|Konstruktorinjektion und JpaRepository|Verified|
|B19|9|Benutzerprüfung und Guthabenverwaltung|HttpBank und Banking-Service|Verified|
|B20|9|Long für IDs und BigDecimal für Geldbeträge|Player, Entry und Round|Verified|
|B21|1, 9|Test-Driven Development|Testentwicklung und vorhandene Git-Historie|Partially Fulfilled|
|B22|9|Black-Box-Testing und Path Coverage|Unit-Tests, Systemtests und 100 % Zweigabdeckung|Partially Fulfilled|
|B23|9|Testklasse für jede produktive Klasse|Zugeordnete Testklassen und indirekte Prüfungen einzelner Typen|Partially Fulfilled|
|B24|9|Wertebereiche, Grenzwerte und Extremwerte|Erweiterte Modell-, Handler- und Service-Tests|Partially Fulfilled|
|B25|9|Mockito und isolierte Tests|Mocks, simulierte HTTP-Antworten und separate Testdatenbanken|Verified|
|B26|9|Parallele Teamarbeit mit Git|Branching-Konzept und CONTRIBUTING.md|Open|
|B27|9–10|Slots, 50 % Gewinnchance und 0,5 % Hausvorteil|Round, SlotRules und mathematischer Nachweis|Verified|
|B28|1, 10|Transparente Spielregeln und mathematische Beweise|Informationsendpunkte, mathematics.md und Simulation|Verified|
|B29|10|Vollständige Spiel-Views|Result und GameControllerTest|Verified|
|B30|10|Benutzerbezogene Statistiken|Statistics und StatisticsTest|Verified|
|B31|10|Globale Spielstatistiken|Statistics und StatisticsTest|Verified|
|B32|10|Einheitliche statistische Perspektive|Darstellung aus Spielersicht|Verified|
|B33|10|README mit Beschreibung, Nutzung, Installation, Build und Autoren|README.md|Partially Fulfilled|
|B34|10|Creative-Commons-Lizenz|Optionale Lizenzentscheidung|Optional|
|B35|10|Git-Repository und Betreuerzugang|Repository-Bereitstellung|Open|
|B36|10|Gültiger main-Commit vor Abgabefrist|Abgabevorbereitung|Open|
|B37|10|Dokumentation und Begründung von Abweichungen|architecture.md, api.md und requirements.md|Partially Fulfilled|
|B38|10–11|Bewertung und Präsentation|Technische Dokumentation und Präsentationsvorbereitung|Open|

## 5. Softwarearchitektur

### 5.1 Banking-Service

Unser Banking-Service folgt der Vertical Slice Architecture.

Die fachlichen Verantwortlichkeiten werden in zwei Bereiche
unterteilt:

- User: Benutzerverwaltung und Kontostände
- Transaction: Buchungen und Transaktionsverwaltung

Die beiden Bereiche besitzen eigene Controller, Handler,
Domain-Modelle und Repositories.

Bereichsübergreifende Funktionen werden über HTTP-Aufrufe
realisiert, um direkte Abhängigkeiten zwischen den fachlichen
Slices zu vermeiden.

### 5.2 Game-Service

Unser Game-Service folgt der Layered Architecture.

Die Verantwortlichkeiten werden in folgende Schichten
und Bereiche unterteilt:

- Controller: Verarbeitung eingehender REST-Anfragen
- Service: Fachliche Abläufe und Spiellogik
- Model: Spielzustände und fachliche Regeln
- Repository: Datenbankzugriffe
- Client: Kommunikation mit dem Banking-Service

Die numerischen Spielregeln werden zentral in SlotRules.java
definiert und innerhalb des Game-Service wiederverwendet.

### 5.3 Datenhaltung und Kommunikation

Beide Services besitzen jeweils eine eigene PostgreSQL-Datenbank.

Die Kommunikation zwischen den Services erfolgt über
REST-Schnittstellen.

Datenbankentitäten verwenden Long als ID-Typ.
Geldbeträge werden mit BigDecimal modelliert.

Weitere Informationen befinden sich in:

- docs/architecture.md
- docs/api.md
- docs/solid.md

## 6. Verpflichtender Tech-Stack

|Technologie|Verwendung|Status|
|---|---|---|
|Java Spring Boot|Entwicklung der Microservices|Verified|
|Maven|Build und Testausführung|Verified|
|PostgreSQL|Persistente Datenhaltung|Verified|
|Docker|Containerisierung und Ausführung|Verified|
|JUnit|Automatisierte Tests|Verified|
|Mockito|Isolation von Testabhängigkeiten|Verified|
|Swagger|API-Dokumentation und Schnittstellenprüfung|Verified|

Alle sieben vorgeschriebenen Technologien werden verwendet.

## 7. Softwarequalität

Unser Projekt orientiert sich an den folgenden
Software-Designprinzipien:

|Prinzip|Umsetzung|
|---|---|
|SRP – Single Responsibility Principle|Klare Verantwortlichkeiten der Klassen|
|OCP – Open/Closed Principle|Erweiterbarkeit durch Schnittstellen und getrennte Komponenten|
|LSP – Liskov Substitution Principle|Austauschbare Implementierungen unter Beachtung ihrer Verträge|
|ISP – Interface Segregation Principle|Kleine, aufgabenbezogene Schnittstellen|
|DIP – Dependency Inversion Principle|Abhängigkeiten von Abstraktionen, insbesondere im Game-Service|
|KISS – Keep It Simple|Übersichtliche und nachvollziehbare Implementierung|
|DRY – Don't Repeat Yourself|Wiederverwendung gemeinsamer Logik und zentraler Spielregeln|
|YAGNI – You Aren't Gonna Need It|Konzentration auf benötigte Funktionen|

Die zentralen numerischen Spielregeln werden innerhalb des
Game-Service in SlotRules.java verwaltet.

Dadurch werden unnötige Wiederholungen reduziert und
Änderungen an den Spielregeln vereinfacht.

Die vollständige Einhaltung sämtlicher Designprinzipien
erfordert zusätzlich eine fachliche Codebewertung.

## 8. Qualitätssicherung und automatisierte Tests

### 8.1 Testergebnisse

|Service|Tests|Fehler|Fehlgeschlagen|Übersprungen|Zweigabdeckung|
|---|---:|---:|---:|---:|---:|
|Banking-Service|74|0|0|0|100 %|
|Game-Service|116|0|0|0|100 %|
|Gesamt|190|0|0|0|100 %|

Alle 190 automatisierten Tests wurden erfolgreich ausgeführt.

Die Testabdeckung wurde mit JaCoCo überprüft.

In beiden Services beträgt die Zweigabdeckung 100 %.

Jeweils zwei Zeilen der Application-Klassen wurden durch
die automatisierten Tests nicht ausgeführt.

Diese Zeilen betreffen den Anwendungsstart, welcher separat
durch die erfolgreiche Docker-Ausführung überprüft wurde.

### 8.2 Testbereiche

Unsere Tests umfassen insbesondere:

- Fachliche Geschäftslogik
- Domain-Modelle
- Controller
- Handler und Services
- Datenbankzugriffe
- Kommunikation zwischen Services
- Gültige und ungültige Eingaben
- Grenzwerte und Extremwerte
- Fehlerbehandlung
- Wiederholungsanfragen
- Mathematische Spielregeln
- Gewinn- und Verlustberechnungen
- Statistische Auswertungen

JUnit und Mockito ermöglichen die isolierte Überprüfung
einzelner Komponenten.

Datenbankbezogene Tests werden zusätzlich mit separaten
PostgreSQL-Testdatenbanken ausgeführt.

### 8.3 Vollständige Testausführung

Alle Tests können über Docker ausgeführt werden:

```powershell
docker compose -f compose.tests.yml up --abort-on-container-exit --exit-code-from tests
```

Die Testumgebung verwendet separate temporäre Datenbanken.

Die regulären Casino-Daten bleiben unverändert.

Nach Abschluss können die Testcontainer entfernt werden:

```powershell
docker compose -f compose.tests.yml down
```

### 8.4 Testberichte

Banking-Service:

```text
banking-service/target/site/jacoco/index.html
```

Game-Service:

```text
game-service/target/site/jacoco/index.html
```

### 8.5 Grenzen der Testabdeckung

Eine Zweigabdeckung von 100 % bedeutet nicht automatisch
eine vollständige Pfadabdeckung.

Eine erschöpfende Prüfung sämtlicher möglicher Eingaben
sowie die durchgängige Anwendung von TDD sind nicht
vollständig nachgewiesen.

Innere Antwortobjekte und einzelne Schnittstellen werden
teilweise gemeinsam oder indirekt getestet.

## 9. Lauffähigkeit und Bereitstellung

Unsere Anwendung wird vollständig mit Docker gebaut
und ausgeführt.

```powershell
docker compose up --build -d
```

Der aktuelle Containerstatus kann mit folgendem Befehl
überprüft werden:

```powershell
docker compose ps
```

### Ergebnis der letzten Überprüfung

|Container|Aufgabe|Status|
|---|---|---|
|banking-service|Benutzer- und Kontoverwaltung|healthy|
|banking-db|Banking-Datenbank|healthy|
|game-service|Spiellogik und Statistiken|healthy|
|game-db|Game-Datenbank|healthy|

Alle vier Container wurden erfolgreich gestartet und
haben ihre automatische Funktionsprüfung bestanden.

Ein lokal installiertes Maven oder Java Development Kit
ist für den Docker-Build nicht erforderlich.

### Swagger

Banking-Service:

http://localhost:8080/swagger-ui/index.html

Game-Service:

http://localhost:8081/swagger-ui/index.html

## 10. Mathematische Anforderungen

### 10.1 Spielmechanik

Unser Spielautomat verwendet drei unabhängige Walzen.

Jede Walze besitzt zwei gleich wahrscheinliche Symbole:

- 0
- 1

Eine Spielrunde gilt als gewonnen, wenn mindestens
zwei Walzen das Symbol 1 anzeigen.

|Ergebnis|Bewertung|
|---|---|
|000|Verlust|
|001|Verlust|
|010|Verlust|
|011|Gewinn|
|100|Verlust|
|101|Gewinn|
|110|Gewinn|
|111|Gewinn|

Von acht gleich wahrscheinlichen Ergebnissen führen
vier zu einem Gewinn.

### 10.2 Mathematische Kennzahlen

|Eigenschaft|Wert|
|---|---:|
|Gewinnwahrscheinlichkeit|50 %|
|Verlustwahrscheinlichkeit|50 %|
|Gewinnmultiplikator|1,99|
|Verlustmultiplikator|0|
|Auszahlungsquote|99,5 %|
|Hausvorteil|0,5 %|
|Erwarteter Nettoprofit des Spielers pro Einsatzeinheit|-0,005|

Die erwartete Auszahlungsquote ergibt sich aus:

0,5 × 1,99 + 0,5 × 0 = 0,995

Der Hausvorteil beträgt somit:

1 - 0,995 = 0,005 = 0,5 %

Damit werden die mathematischen Zielwerte der
Belegbeschreibung exakt erreicht.

### 10.3 Simulation

Zur Veranschaulichung der langfristigen finanziellen
Risiken wurde eine reproduzierbare mathematische
Simulation mit einer Million Spielrunden ausgeführt.

|Eigenschaft|Ergebnis|
|---|---:|
|Simulierte Spielrunden|1.000.000|
|Gewonnene Runden|500.780|
|Verlorene Runden|499.220|
|Beobachtete Gewinnwahrscheinlichkeit|50,078 %|
|Einsatz pro Runde|10|
|Nettoprofit des Spielers|-34.478|
|Nettoprofit des Casinos|34.478|
|Mathematisch erwarteter Spielerverlust|-50.000|

Die Abweichung vom mathematischen Erwartungswert
entsteht durch zufällige Schwankungen.

Die Simulation ist unabhängig von den regulären
Casino-Datenbanken und erzeugt keine tatsächlichen
Transaktionen.

Weitere Informationen befinden sich in:

- docs/mathematics.md
- docs/simulation.csv
- docs/simulation.png
- scripts/simulate.py

## 11. Technische Entscheidungen und Einschränkungen

### 11.1 Benennung von API-Feldern

Für den Vornamen wird firstName anstelle von firstNamee
aus der Belegbeschreibung verwendet.

Dadurch bleibt die Benennung innerhalb der Anwendung
einheitlich.

### 11.2 Spieleinsätze

Es werden ganzzahlige Spieleinsätze zwischen 1 und
1.000.000 Spielgeldeinheiten akzeptiert.

Diese Beschränkung ermöglicht eine exakte Berechnung
der vorgesehenen Auszahlungen ohne zusätzliche
Rundungsabweichungen.

### 11.3 Logisches Löschen

Benutzerkonten werden geschlossen und Spielrunden
logisch gelöscht.

Gelöschte Spielrunden erscheinen nicht mehr in der
sichtbaren Spielhistorie und Statistik.

Bereits durchgeführte Geldbuchungen bleiben erhalten.

### 11.4 Schutz von Spieltransaktionen

Automatisch erzeugte Spielbuchungen werden gegen
unzulässige manuelle Änderungen geschützt.

Dadurch wird die Konsistenz zwischen Spielergebnissen
und Geldbuchungen unterstützt.

### 11.5 Serviceübergreifende Konsistenz

Beide Microservices besitzen unabhängige Datenbanken.

Eine gemeinsame atomare Datenbanktransaktion über
beide Services hinweg existiert nicht.

Wiederholungsschlüssel werden verwendet, um doppelte
Buchungen bei identischen Wiederholungsanfragen
zu verhindern.

Nach einem Kommunikationsfehler muss derselbe
Schlüssel mit denselben Anfragedaten erneut verwendet
werden.

Eine Anfrage mit einem neuen Schlüssel kann eine
neue Spielrunde auslösen.

### 11.6 Unabhängigkeit der Microservices

Die numerischen Spielregeln des Game-Service werden
zentral in SlotRules.java verwaltet.

Der Banking-Service besitzt eigene Prüfungen für
zulässige Spielabrechnungen.

Dadurch bleibt die technische Unabhängigkeit der
Microservices erhalten.

Änderungen am gemeinsamen fachlichen Schnittstellenvertrag
müssen zwischen beiden Services abgestimmt werden.

Die dokumentierten Abweichungen und fachlichen
Auslegungen sind bei Bedarf mit dem Betreuer abzustimmen.

## 12. Organisation und Abgabe

Für die abschließende Projektbereitstellung sind
folgende Aufgaben vorgesehen:

- Aktualisierung der README und Projektdokumentation
- Ergänzung der tatsächlichen Autorenangaben
- Bereitstellung des Git-Repositories
- Gemeinsame Codeprüfung
- Dokumentation der tatsächlichen Git-Beiträge
- Abstimmung offener fachlicher Entscheidungen
- Vorbereitung und Durchführung der Präsentation
- Bereitstellung des Betreuerzugangs
- Sicherstellung des gültigen Abgabestands auf main

## 13. Zusammenfassung

Unser Projekt befindet sich in einem weit fortgeschrittenen
technischen Zustand.

|Bereich|Aktueller Stand|
|---|---|
|Microservices|2|
|PostgreSQL-Datenbanken|2|
|Docker-Container|4 von 4 healthy|
|Banking-Endpunkte|13 von 13 implementiert|
|Game-Endpunkte|9 von 9 implementiert|
|REST-Endpunkte insgesamt|22|
|Automatisierte Tests|190 von 190 bestanden|
|Fehlgeschlagene Tests|0|
|Zweigabdeckung Banking-Service|100 %|
|Zweigabdeckung Game-Service|100 %|
|Verpflichtende Technologien|7 von 7 vorhanden|
|Gewinnwahrscheinlichkeit|50 %|
|Hausvorteil|0,5 %|
|Simulierte Spielrunden|1.000.000|

Die funktionalen, architektonischen, mathematischen und
technischen Anforderungen sind weitgehend umgesetzt
und durch praktische Prüfungen belegt.

Offene Nachweise und organisatorische Aufgaben werden
bis zur abschließenden Projektabgabe berücksichtigt.
