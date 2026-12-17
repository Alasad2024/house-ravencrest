
# House Ravencrest – Virtual Casino

**HTW Berlin**

- Modul: B42 – Softwareengineering und Softwarearchitekturen
- Semester: Wintersemester 2026/27
- Dozent: Herr Korobov
- Projekt: House Ravencrest

## 1. Projektbeschreibung

House Ravencrest ist ein virtuelles Casino, das auf einer
Microservice-Architektur basiert.

Unser Projekt demonstriert, wie ein Glücksspiel trotz einer
Gewinnwahrscheinlichkeit von 50 % langfristig einen finanziellen
Vorteil für das Casino erzeugt.

Die Anwendung verwendet ausschließlich virtuelles Spielgeld.
Es werden keine echten Zahlungen durchgeführt.

Unser Ziel ist die Entwicklung einer modularen, wartbaren,
testbaren und nachvollziehbaren Software unter Berücksichtigung
der vorgegebenen Softwarearchitekturen und Designprinzipien.

## 2. Aktueller Projektstand

Stand: 17.12.2026

|Bereich|Ergebnis|
|---|---|
|Microservices|2|
|PostgreSQL-Datenbanken|2|
|Funktionsfähige Docker-Container|4 von 4|
|Banking-Endpunkte|13 von 13 implementiert|
|Game-Endpunkte|9 von 9 implementiert|
|REST-Endpunkte insgesamt|22|
|Automatisierte Tests|190 von 190 bestanden|
|Banking-Tests|74 bestanden|
|Game-Tests|116 bestanden|
|Fehlgeschlagene Tests|0|
|Zweigabdeckung Banking-Service|100 %|
|Zweigabdeckung Game-Service|100 %|
|Gewinnwahrscheinlichkeit|50 %|
|Hausvorteil|0,5 %|
|Simulierte Spielrunden|1.000.000|

Alle 22 REST-Endpunkte wurden manuell überprüft.

Nach den letzten Qualitätsverbesserungen wurden alle
190 automatisierten Tests erfolgreich ausgeführt.

Beide Microservices wurden anschließend erneut mit Docker
gebaut und gestartet. Alle vier Container erreichten
den Status healthy.

Die Endpunkte für Spielregeln und Gewinnwahrscheinlichkeiten
wurden nach dem letzten Neubau erneut erfolgreich überprüft.

## 3. Softwarearchitektur

Unser Projekt besteht aus zwei eigenständigen Microservices,
die über REST-Schnittstellen miteinander kommunizieren.

```mermaid
flowchart TD
    U[Benutzer / Swagger]

    U --> B
    U --> G

    subgraph Banking
        B[Banking-Service]
        BD[(Banking-Datenbank)]
        B --> BD
    end

    subgraph Game
        G[Game-Service]
        GD[(Game-Datenbank)]
        G --> GD
    end

    G -->|REST / HTTP| B
```

### 3.1 Banking-Service

Architektur: Vertical Slice Architecture

Der Banking-Service übernimmt folgende Aufgaben:

- Benutzerverwaltung
- Kontoverwaltung
- Berechnung von Kontoständen
- Einzahlungen und Abbuchungen
- Verwaltung von Transaktionen
- Überprüfung des verfügbaren Guthabens
- Verarbeitung von Spielabrechnungen

Die fachlichen Verantwortlichkeiten sind in zwei
vertikale Bereiche unterteilt:

- user
- transaction

Der Banking-Service besitzt eine eigene PostgreSQL-Datenbank.

### 3.2 Game-Service

Architektur: Layered Architecture

Der Game-Service übernimmt folgende Aufgaben:

- Durchführung von Spielrunden
- Zufällige Ermittlung der Walzenergebnisse
- Gewinn- und Verlustberechnung
- Kommunikation mit dem Banking-Service
- Speicherung von Spielrunden
- Verwaltung der Spielhistorie
- Berechnung persönlicher und globaler Statistiken
- Darstellung der Spielregeln und Gewinnwahrscheinlichkeiten

Die Anwendung ist in folgende Schichten und Bereiche unterteilt:

- controller
- service
- model
- repository
- client

Die numerischen Spielregeln werden zentral in
SlotRules.java verwaltet.

Der Game-Service besitzt eine eigene PostgreSQL-Datenbank.

### 3.3 Projektstruktur

```text
house-ravencrest/
├── banking-service/
│   ├── src/
│   │   ├── main/
│   │   └── test/
│   ├── Dockerfile
│   └── pom.xml
├── game-service/
│   ├── src/
│   │   ├── main/
│   │   └── test/
│   ├── Dockerfile
│   └── pom.xml
├── docs/
├── scripts/
├── compose.yaml
├── compose.tests.yml
├── CONTRIBUTING.md
└── README.md
```

## 4. Verwendete Technologien

|Technologie|Verwendungszweck|
|---|---|
|Java 21|Programmiersprache|
|Spring Boot|Entwicklung der Microservices|
|Maven|Build und Testausführung|
|PostgreSQL 17|Datenhaltung|
|Spring Data JPA|Datenbankzugriffe|
|Docker|Containerisierung|
|Docker Compose|Gemeinsamer Start der Container|
|Swagger / OpenAPI|Dokumentation und Prüfung der REST-Schnittstellen|
|JUnit|Automatisierte Tests|
|Mockito|Isolation von Testabhängigkeiten|
|JaCoCo|Messung der Testabdeckung|
|Python|Mathematische Simulation|
|Git|Versionsverwaltung|

Die Implementierung orientiert sich an den Prinzipien
SOLID, KISS, DRY und YAGNI.

## 5. Installation und Start

### 5.1 Voraussetzungen

Für den regulären Start werden benötigt:

- Docker Desktop mit Linux-Containern
- Docker Compose v2
- Internetverbindung für den ersten Build
- Freie Ports 8080 und 8081

Optional für die Entwicklung:

- Visual Studio Code oder eine andere Entwicklungsumgebung
- Git

Eine lokale Installation von Java, Maven oder PostgreSQL
ist für den Docker-Build nicht erforderlich.

Alle benötigten Komponenten werden über Docker bereitgestellt.

### 5.2 Projekt öffnen

Das Projekt herunterladen oder das Git-Repository klonen.

Anschließend den Projektordner house-ravencrest in
Visual Studio Code oder einer anderen Entwicklungsumgebung
öffnen.

Das Terminal muss sich im Hauptordner des Projekts befinden,
in dem die Datei compose.yaml liegt.

Docker Desktop starten und warten, bis die Docker-Engine
betriebsbereit ist.

Die voreingestellten Datenbankpasswörter sind lokale Demowerte.
Bei Bedarf kann .env.example als .env kopiert und entsprechend
angepasst werden.

### 5.3 Anwendung bauen und starten

```powershell
docker compose up --build -d
```

Dieser Befehl:

1. Erstellt die Images der beiden Microservices.
2. Führt die standardmäßig vorgesehenen automatisierten Tests aus.
3. Startet die beiden PostgreSQL-Datenbanken.
4. Startet den Banking-Service.
5. Startet den Game-Service.

Beim ersten Build werden die benötigten Images und
Bibliotheken heruntergeladen.

### 5.4 Containerstatus überprüfen

```powershell
docker compose ps
```

Erwartetes Ergebnis nach vollständigem Anwendungsstart:

|Container|Port|Status|
|---|---|---|
|banking-service|8080|healthy|
|banking-db|Intern|healthy|
|game-service|8081|healthy|
|game-db|Intern|healthy|

## 6. Nutzung der Anwendung

### 6.1 Swagger öffnen

Die REST-Schnittstellen können direkt im Browser
über Swagger verwendet werden.

|Service|Swagger|
|---|---|
|Banking-Service|[Swagger Banking](http://localhost:8080/swagger-ui/index.html)|
|Game-Service|[Swagger Slots](http://localhost:8081/swagger-ui/index.html)|

Zur Ausführung einer Anfrage:

1. Gewünschten Endpunkt auswählen.
2. Auf Try it out klicken.
3. Benötigte Werte eingeben.
4. Auf Execute klicken.
5. Antwort und HTTP-Statuscode überprüfen.

### 6.2 Erste Spielrunde durchführen

#### Schritt 1: Benutzer erstellen

Banking-Service:

POST /user

```json
{
  "firstName": "Ada",
  "lastName": "Lovelace"
}
```

Die zurückgegebene Benutzer-ID merken.

#### Schritt 2: Spielgeld einzahlen

Banking-Service:

POST /transaction/user/{user_id}

Die tatsächliche Benutzer-ID eingeben.

```json
{
  "invoicingParty": "bank",
  "amount": 100
}
```

#### Schritt 3: Kontostand überprüfen

Banking-Service:

GET /user/{id}/balance

Erwarteter Kontostand:

100 Spielgeldeinheiten

#### Schritt 4: Spielrunde starten

Game-Service:

POST /play

```json
{
  "userId": 1,
  "stake": 10
}
```

Die Benutzer-ID 1 durch die tatsächlich erzeugte
Benutzer-ID ersetzen.

Optional kann ein eindeutiger Idempotency-Key
als HTTP-Header angegeben werden.

Ein solcher Schlüssel kann unter PowerShell
folgendermaßen erzeugt werden:

```powershell
[guid]::NewGuid()
```

Bei einer Wiederholung derselben Spielanfrage muss
derselbe Schlüssel mit denselben Anfragedaten
verwendet werden.

#### Schritt 5: Spielergebnis überprüfen

Bei einem Einsatz von 10 Spielgeldeinheiten
sind folgende Ergebnisse möglich:

|Ergebnis|Auszahlung|Nettoprofit|Neuer Kontostand|
|---|---:|---:|---:|
|Gewinn|19,90|+9,90|109,90|
|Verlust|0|-10,00|90,00|

Die angegebenen Kontostände gelten bei einem
Ausgangsguthaben von 100 und genau einer Spielrunde.

#### Schritt 6: Transaktionen überprüfen

Banking-Service:

GET /transactions/user/{id}

Bei einem Gewinn werden der Einsatz und die
anschließende Auszahlung als Buchungen angezeigt.

Bei einem Verlust wird ausschließlich der
Spieleinsatz abgebucht.

#### Schritt 7: Statistiken überprüfen

Game-Service:

GET /stats/user/{user_id}

GET /stats

Damit können persönliche und globale Spielstatistiken
abgerufen werden.

## 7. REST-Schnittstellen

### 7.1 Banking-Service

Basisadresse:

http://localhost:8080/casino/bank/api

|Methode|Endpunkt|Funktion|
|---|---|---|
|GET|/user/{id}|Benutzer abrufen|
|GET|/user/{id}/balance|Kontostand abrufen|
|GET|/users|Benutzer auflisten|
|POST|/user|Benutzer erstellen|
|PUT|/user/{user_id}|Benutzer bearbeiten|
|DELETE|/user/{user_id}|Benutzerkonto schließen|
|GET|/transaction/{transaction_id}|Transaktion abrufen|
|GET|/transactions|Transaktionen auflisten|
|GET|/transactions/party/{invoicing_party}|Nach Buchungspartner filtern|
|GET|/transactions/user/{id}|Benutzertransaktionen abrufen|
|POST|/transaction/user/{user_id}|Transaktion erstellen|
|PUT|/transaction/{transaction_id}|Manuelle Transaktion bearbeiten|
|DELETE|/transaction/{transaction_id}|Manuelle Transaktion löschen|

### 7.2 Game-Service

Basisadresse:

http://localhost:8081/casino/slots/api

|Methode|Endpunkt|Funktion|
|---|---|---|
|POST|/play|Spielrunde durchführen|
|GET|/game/{game_id}|Spielrunde abrufen|
|GET|/games|Spielrunden auflisten|
|GET|/games/user/{user_id}|Spielrunden eines Benutzers abrufen|
|DELETE|/game/{game_id}|Spielrunde logisch löschen|
|GET|/info/rules|Spielregeln abrufen|
|GET|/info/chances|Gewinnwahrscheinlichkeiten abrufen|
|GET|/stats|Globale Statistiken abrufen|
|GET|/stats/user/{user_id}|Persönliche Statistiken abrufen|

Eine ausführliche Beschreibung der Schnittstellen
befindet sich in [docs/api.md](docs/api.md).

Die maschinenlesbare OpenAPI-Dokumentation ist
ebenfalls verfügbar:

- http://localhost:8080/v3/api-docs
- http://localhost:8081/v3/api-docs

## 8. Automatisierte Tests

### 8.1 Testergebnisse

|Service|Tests|Bestanden|Fehlgeschlagen|Zweigabdeckung|
|---|---:|---:|---:|---:|
|Banking-Service|74|74|0|100 %|
|Game-Service|116|116|0|100 %|
|Gesamt|190|190|0|100 %|

Alle 190 automatisierten Tests wurden erfolgreich
ausgeführt. Es wurden keine Tests übersprungen.

Die Tests überprüfen unter anderem:

- Geschäftslogik
- Domain-Modelle
- Controller
- Services und Handler
- Datenbankzugriffe
- Kommunikation zwischen Microservices
- Gültige und ungültige Eingaben
- Grenzwerte und Extremwerte
- Fehlerbehandlung
- Wiederholungsanfragen
- Mathematische Spielregeln
- Statistische Berechnungen

### 8.2 Alle Tests ausführen

Für die vollständige Testausführung wird eine
separate Docker-Testumgebung bereitgestellt.

```powershell
docker compose -f compose.tests.yml up --abort-on-container-exit --exit-code-from tests
```

Dieser Befehl startet zwei temporäre PostgreSQL-Datenbanken
und führt sämtliche automatisierten Tests aus.

Die regulären Casino-Daten bleiben unverändert.

Nach erfolgreicher Ausführung wird der Exit-Code 0
zurückgegeben.

### 8.3 Testumgebung entfernen

```powershell
docker compose -f compose.tests.yml down
```

Die temporären Testcontainer und ihr Netzwerk
werden entfernt.

### 8.4 Testabdeckung anzeigen

Die JaCoCo-Testberichte befinden sich nach der
vollständigen Testausführung unter:

Banking-Service:

```text
banking-service/target/site/jacoco/index.html
```

Game-Service:

```text
game-service/target/site/jacoco/index.html
```

Unter Windows können die Berichte direkt geöffnet werden:

```powershell
Start-Process "banking-service/target/site/jacoco/index.html"
```

```powershell
Start-Process "game-service/target/site/jacoco/index.html"
```

Beide Microservices erreichen eine Zweigabdeckung
von 100 %.

Jeweils zwei Zeilen der Application-Klassen werden
nicht durch die automatisierten Tests ausgeführt.

Der tatsächliche Anwendungsstart wurde separat
durch Docker überprüft.

Eine vollständige Zweigabdeckung bedeutet nicht
automatisch vollständige Pfadabdeckung oder
vollständige Fehlerfreiheit.

Weitere Informationen:

[docs/testing.md](docs/testing.md)

## 9. Mathematische Spielmechanik

### 9.1 Spielregeln

Der Spielautomat besitzt drei unabhängige Walzen.

Jede Walze kann eines von zwei gleich wahrscheinlichen
Symbolen anzeigen:

- 0
- 1

Eine Spielrunde gilt als gewonnen, wenn mindestens
zwei Walzen das Symbol 1 anzeigen.

|Walzenergebnis|Spielergebnis|
|---|---|
|000|Verlust|
|001|Verlust|
|010|Verlust|
|011|Gewinn|
|100|Verlust|
|101|Gewinn|
|110|Gewinn|
|111|Gewinn|

Vier der acht möglichen Ergebnisse führen zu einem
Gewinn.

### 9.2 Gewinnwahrscheinlichkeit und Hausvorteil

|Kennzahl|Wert|
|---|---:|
|Gewinnwahrscheinlichkeit|50 %|
|Verlustwahrscheinlichkeit|50 %|
|Gewinnmultiplikator|1,99|
|Verlustmultiplikator|0|
|Return to Player (RTP)|99,5 %|
|Hausvorteil|0,5 %|

Der erwartete Auszahlungswert beträgt:

0,5 × 1,99 + 0,5 × 0 = 0,995

Der Hausvorteil beträgt:

1 - 0,995 = 0,005 = 0,5 %

Bei einem Einsatz von 10 Spielgeldeinheiten beträgt
der mathematisch erwartete Verlust des Spielers
0,05 Spielgeldeinheiten pro Runde.

### 9.3 Simulation

Zur Veranschaulichung des langfristigen finanziellen
Risikos wurde eine reproduzierbare mathematische
Simulation mit einer Million Spielrunden durchgeführt.

|Kennzahl|Simulationsergebnis|
|---|---:|
|Spielrunden|1.000.000|
|Gewonnene Runden|500.780|
|Verlorene Runden|499.220|
|Beobachtete Gewinnwahrscheinlichkeit|50,078 %|
|Einsatz pro Runde|10|
|Nettoprofit des Spielers|-34.478|
|Nettoprofit des Casinos|34.478|
|Mathematisch erwarteter Spielerverlust|-50.000|

Die Simulation verdeutlicht, dass ein Spieler trotz
einer beobachteten Gewinnquote von mehr als 50 %
insgesamt Geld verlieren kann.

Die Abweichung vom mathematischen Erwartungswert
entsteht durch zufällige Schwankungen.

Die Simulation ist unabhängig von den regulären
Casino-Datenbanken.

![Simulation von einer Million Spielrunden](docs/simulation.png)

Der vollständige mathematische Nachweis befindet sich
in [docs/mathematics.md](docs/mathematics.md).

## 10. Wichtige Docker-Befehle

|Befehl|Beschreibung|
|---|---|
|`docker compose config --quiet`|Docker-Konfiguration überprüfen|
|`docker compose up --build -d`|Anwendung bauen und starten|
|`docker compose ps`|Containerstatus anzeigen|
|`docker compose logs`|Anwendungsmeldungen anzeigen|
|`docker compose logs --tail 80 banking-service`|Letzte Meldungen des Banking-Service|
|`docker compose logs --tail 80 game-service`|Letzte Meldungen des Game-Service|
|`docker compose restart`|Container neu starten|
|`docker compose stop`|Container stoppen|
|`docker compose start`|Gestoppte Container starten|
|`docker compose down`|Container entfernen und Daten behalten|
|`docker compose down -v`|Container und Datenvolumes löschen|

**Achtung:** Der Befehl docker compose down -v löscht
die gespeicherten lokalen Casino-Daten dauerhaft.

## 11. Projektdokumentation

Weitere Informationen befinden sich in den folgenden
Dokumentationsdateien:

|Dokument|Inhalt|
|---|---|
|[requirements.md](docs/requirements.md)|Anforderungen und technische Nachweise|
|[architecture.md](docs/architecture.md)|Softwarearchitektur und technische Entscheidungen|
|[api.md](docs/api.md)|REST-Schnittstellen und JSON-Beispiele|
|[testing.md](docs/testing.md)|Testkonzept und Testausführung|
|[mathematics.md](docs/mathematics.md)|Mathematischer Nachweis und Simulation|
|[solid.md](docs/solid.md)|Designprinzipien und Softwarequalität|
|[presentation.md](docs/presentation.md)|Präsentationsvorbereitung|
|[report.md](docs/report.md)|Projektbericht|
|[lernen.md](docs/lernen.md)|Lernpfad und technische Erläuterungen|
|[CONTRIBUTING.md](CONTRIBUTING.md)|Zusammenarbeit und Versionsverwaltung|

## 12. Technische Rahmenbedingungen

House Ravencrest ist eine lokale Lehranwendung.

Folgende Rahmenbedingungen gelten:

- Ausschließlich virtuelles Spielgeld
- Keine Anbindung an echte Zahlungssysteme
- Keine Benutzerauthentifizierung
- Keine öffentliche Produktionsbereitstellung
- Eine Game-Service-Instanz vorgesehen
- Ganzzahlige Spieleinsätze zwischen 1 und 1.000.000
- Logisches Löschen von Benutzerkonten und Spielrunden
- Schutz automatisch erzeugter Spielbuchungen
- Separate Datenbanken ohne gemeinsame atomare Transaktion

Wiederholungsschlüssel unterstützen die Vermeidung
doppelter Buchungen bei wiederholten Spielanfragen.

Weitere technische Entscheidungen, Einschränkungen
und offene Nachweise sind in der Anforderungs- und
Architekturdokumentation beschrieben.

## 13. Autoren

Projektgruppe: House Ravencrest

Hochschule für Technik und Wirtschaft Berlin

Studiengang: Informatik in Kultur und Gesundheit

Modul: Softwareengineering und Softwarearchitekturen

Wintersemester 2026/27

Die Namen und tatsächlichen Beiträge der Gruppenmitglieder
werden vor der endgültigen Projektabgabe ergänzt.

|Gruppenmitglied|Projektbeitrag|
|---|---|
|Noch zu ergänzen|Noch zu ergänzen|
|Noch zu ergänzen|Noch zu ergänzen|
|Noch zu ergänzen|Noch zu ergänzen|
|Noch zu ergänzen|Noch zu ergänzen|
|Noch zu ergänzen|Noch zu ergänzen|

## 14. Lizenz

Das Projekt wurde für Lehr- und Studienzwecke entwickelt.

Eine Lizenz wurde bisher nicht festgelegt.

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
