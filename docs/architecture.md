
# Architektur und technische Entscheidungen – House Ravencrest

Stand: 17.12.2026

## 1. Systemarchitektur

Unser virtuelles Casino besteht aus zwei unabhängigen
Microservices mit jeweils einer eigenen PostgreSQL-Datenbank.

```mermaid
flowchart TD
    C["Browser oder Swagger"] -->|"HTTP 8080"| B["Banking-Service"]
    C -->|"HTTP 8081"| G["Game-Service"]
    G -->|"REST: Guthaben und Spielabrechnung"| B
    B -->|"JPA 5432"| D[("PostgreSQL Banking")]
    G -->|"JPA 5432"| E[("PostgreSQL Game")]
```

Jeder Microservice und jede Datenbank werden in einem
eigenständigen Docker-Container ausgeführt.

|Container|Verantwortlichkeit|Port|
|---|---|---|
|banking-service|Benutzer, Konten und Transaktionen|8080|
|banking-db|Banking-Datenbank|5432 intern|
|game-service|Spielrunden und Statistiken|8081|
|game-db|Game-Datenbank|5432 intern|

Nur die HTTP-Ports der Microservices sind an die lokale
Maschine gebunden.

Die Docker-Netzwerke banking und game trennen die
Datenbanken. Das Netzwerk api verbindet die Anwendungen.

Beide Microservices verwenden Model-View-Controller (MVC).

- Model: Fachliche Daten und Geschäftsregeln
- View: JSON-Antwortobjekte
- Controller: Verarbeitung eingehender HTTP-Anfragen

JPA (Jakarta Persistence API) ermöglicht die Zuordnung
von Java-Objekten zu Datenbanktabellen.

## 2. Banking-Service – Vertical Slice Architecture

Der Banking-Service ist nach fachlichen Verantwortlichkeiten
strukturiert.

```mermaid
flowchart TD
    subgraph User
        U[UserController] --> H[UserHandler]
        H --> R[PlayerRepository]
        H --> P[Player]
        U --> L[BalanceHandler]
    end

    subgraph Transaction
        T[TransactionController] --> W[BookingHandler]
        T --> Q[HistoryHandler]
        Q --> E[EntryRepository]
        W --> E
        W --> A[Entry]
        W --> V[UserCheck]
        Q --> V
    end

    L -. "HTTP GET transactions?owner" .-> T
    V -. "HTTP GET user/id" .-> U
```

### 2.1 Fachlicher Bereich user

|Komponente|Verantwortlichkeit|
|---|---|
|UserController|REST-Schnittstellen für Benutzer|
|UserHandler|Fachliche Benutzerverwaltung|
|BalanceHandler|Berechnung des Kontostands|
|Player|Benutzerdaten und fachliche Validierung|
|PlayerRepository|Datenbankzugriffe für Benutzer|

### 2.2 Fachlicher Bereich transaction

|Komponente|Verantwortlichkeit|
|---|---|
|TransactionController|REST-Schnittstellen für Transaktionen|
|BookingHandler|Einzahlungen, Abbuchungen und Spielabrechnungen|
|HistoryHandler|Abruf und Filterung von Transaktionen|
|Entry|Transaktionsdaten und fachliche Validierung|
|EntryRepository|Datenbankzugriffe für Transaktionen|
|UserCheck|Überprüfung vorhandener und aktiver Benutzer|

### 2.3 Kommunikation zwischen den Slices

Die beiden fachlichen Bereiche besitzen keine direkten
gegenseitigen Java-Abhängigkeiten.

Bereichsübergreifende Funktionen werden über HTTP-Aufrufe
realisiert.

BalanceHandler ruft die Transaktionsschnittstelle auf,
um den Kontostand aus den vorhandenen Buchungen zu berechnen.

UserCheck verwendet die Benutzerschnittstelle, um die
Existenz und den Status eines Benutzers zu überprüfen.

Die beiden internen Aufrufpfade enden beim jeweils
zuständigen Repository.

Dadurch bleiben die fachlichen Verantwortlichkeiten getrennt.

Die zusätzlichen HTTP-Aufrufe verursachen jedoch einen
höheren Kommunikationsaufwand.

Die Übertragung sämtlicher relevanter Transaktionen zur
Kontostandberechnung kann bei großen Datenmengen aufwendig sein.

## 3. Game-Service – Layered Architecture

Der Game-Service ist nach technischen Verantwortlichkeiten
in verschiedene Schichten und Bereiche unterteilt.

```mermaid
flowchart TD
    C["GameController und Views"] --> S[PlayService]
    C --> H[HistoryService]
    C --> K[SlotRules]
    S --> R[Round]
    R --> K
    H --> T[Statistics]
    S --> D[RoundRepository]
    H --> D
    S --> B["Bank – Schnittstelle"]
    H --> B
    B -. "implementiert durch" .-> A[HttpBank]
    A --> X["Banking API"]
```

|Schicht oder Bereich|Verantwortlichkeit|
|---|---|
|controller|REST-Anfragen und JSON-Antworten|
|service|Fachliche Abläufe und Koordination|
|model|Spielzustände und mathematische Spielregeln|
|repository|Speicherung und Abruf von Spielrunden|
|client|Kommunikation mit dem Banking-Service|

### 3.1 Zentrale Komponenten

|Komponente|Verantwortlichkeit|
|---|---|
|GameController|Spiel-, Informations- und Statistikendpunkte|
|PlayService|Durchführung und Abrechnung einer Spielrunde|
|HistoryService|Spielhistorie und statistische Abfragen|
|Statistics|Berechnung statistischer Kennzahlen|
|Round|Spielzustand, Gewinnregel und Auszahlungsberechnung|
|SlotRules|Zentrale numerische Spielregeln|
|RoundRepository|Datenbankzugriffe für Spielrunden|
|Bank|Abstrakter Vertrag zur Bankkommunikation|
|HttpBank|Konkrete HTTP-Kommunikation mit der Bank|

### 3.2 Zentrale Spielregeln

Die Klasse SlotRules enthält folgende Konstanten:

|Konstante|Wert|
|---|---:|
|WIN_MULTIPLIER|1,99|
|WIN_PROBABILITY|0,50|
|HOUSE_EDGE|0,005|
|MAX_STAKE|1.000.000|

Round und GameController verwenden diese gemeinsamen Werte.

Dadurch werden unnötige Wiederholungen reduziert und
Änderungen an den numerischen Spielregeln vereinfacht.

Die mathematische Konsistenz der Konstanten wird durch
SlotRulesTest überprüft.

Die eigentliche Gewinnregel befindet sich weiterhin
in Round.

### 3.3 Dependency Injection und Zustandslosigkeit

PlayService erhält die Bank-Schnittstelle und die
Zufallsquelle über den Konstruktor.

Dadurch können diese Abhängigkeiten bei automatisierten
Tests durch kontrollierte Implementierungen ersetzt werden.

Jede Spielanfrage enthält die benötigten Informationen.

Es gibt keine Benutzerspielsitzung im Arbeitsspeicher.

Eine normale Spielrunde wird durch eine einzige externe
POST-Anfrage an den Game-Service ausgelöst.

Die dafür erforderlichen internen Aufrufe werden
durch die Microservices selbst durchgeführt.

## 4. Datenbankarchitektur

### 4.1 Banking-Datenbank

```mermaid
erDiagram
    PLAYERS ||--o{ ENTRIES : owns

    PLAYERS {
        bigint id PK
        varchar first_name
        varchar last_name
        boolean closed
    }

    ENTRIES {
        bigint id PK
        bigint user_id FK
        varchar party
        numeric amount
        uuid round_key
    }
```

Die Banking-Datenbank speichert Benutzer und Transaktionen.

Der Kontostand ergibt sich aus der Summe der Buchungen.

Dadurch muss kein zusätzlicher Kontostand gespeichert
und mit den Transaktionen synchronisiert werden.

### 4.2 Game-Datenbank

```mermaid
erDiagram
    ROUNDS {
        bigint id PK
        bigint user_id
        numeric stake
        int stop
        uuid request_key UK
        boolean settled
        boolean hidden
    }
```

Die Game-Datenbank speichert Spielrunden, Einsätze,
Walzenergebnisse und den Abrechnungsstatus.

### 4.3 Datenbankentscheidungen

- Primärschlüssel werden als Long-Werte modelliert.
- Geldbeträge werden als BigDecimal verarbeitet.
- Beträge werden in numeric(20,2) gespeichert.
- UUID-Werte dienen als zusätzliche Wiederholungsschlüssel.
- entries.user_id besitzt einen lokalen Fremdschlüssel.
- Zwischen den beiden Datenbanken existieren keine Fremdschlüssel.
- Beide Services verwalten ihre eigenen Daten unabhängig.

Die Datenbankschemata werden durch schema.sql eingerichtet.

Hibernate überprüft die vorhandenen Tabellenstrukturen
mit validate.

Spätere Änderungen an bestehenden Tabellen erfordern
geplante Datenbankmigrationen.

Ein Index auf round_key und dem Vorzeichen der Buchung
verhindert mehrere Belastungen oder Gutschriften
für denselben Spielschlüssel.

Auszahlung und Nettoprofit einer Runde werden aus
dem gespeicherten Walzenergebnis und den Spielregeln berechnet.

Bei zukünftigen Änderungen der Auszahlungsquote muss
eine Regelversion oder die ursprüngliche Auszahlungsquote
pro Spielrunde gespeichert werden, damit historische
Ergebnisse unverändert bleiben.

## 5. Sequenzdiagramme

### 5.1 Erfolgreiche Spielrunde mit Gewinn

```mermaid
sequenceDiagram
    participant C as Aufrufer
    participant G as Game-Service
    participant D as Game-Datenbank
    participant B as Banking-Service

    C->>G: POST play mit Einsatz 10
    G->>B: GET balance
    B-->>G: Guthaben 100
    G->>D: Ergebnis 111 und Schlüssel speichern
    G->>B: Spielabrechnung mit Auszahlung
    B->>B: Sperre und Deckungsprüfung
    B->>B: Einsatz -10 und Auszahlung +19,90
    B-->>G: HTTP 201
    G->>D: Runde als abgerechnet markieren
    G-->>C: HTTP 200 WIN, netto +9,90
```

### 5.2 Erfolgreiche Spielrunde mit Verlust

```mermaid
sequenceDiagram
    participant C as Aufrufer
    participant G as Game-Service
    participant D as Game-Datenbank
    participant B as Banking-Service

    C->>G: POST play mit Einsatz 10
    G->>B: Guthaben prüfen
    B-->>G: Guthaben 100
    G->>D: Ergebnis 001 und Schlüssel speichern
    G->>B: Spielabrechnung mit Auszahlung 0
    B->>B: Erneute Deckungsprüfung und Abbuchung
    B-->>G: HTTP 201
    G->>D: Runde als abgerechnet markieren
    G-->>C: HTTP 200 LOSS, netto -10
```

### 5.3 Unzureichendes Guthaben

```mermaid
sequenceDiagram
    participant C as Aufrufer
    participant G as Game-Service
    participant B as Banking-Service

    C->>G: POST play mit Einsatz 10
    G->>B: Guthaben prüfen
    B-->>G: Guthaben 9
    G-->>C: HTTP 400
```

Bei unzureichendem Guthaben wird die Spielanfrage
vor der Ziehung abgelehnt.

### 5.4 Wiederholung nach einem Kommunikationsfehler

```mermaid
sequenceDiagram
    participant C as Aufrufer
    participant G as Game-Service
    participant B as Banking-Service

    C->>G: POST play mit Schlüssel K
    G->>B: Gespeicherte Runde abrechnen
    B->>B: Buchungen für K festschreiben
    B--xG: Antwort geht verloren
    G-->>C: HTTP 503
    C->>G: Gleiche Daten und Schlüssel K
    G->>B: Abrechnung mit Schlüssel K wiederholen
    B-->>G: Vorhandene Buchung bestätigen
    G->>G: Runde abschließen
    G-->>C: HTTP 200
```

Dieses Diagramm beschreibt den vorgesehenen
Wiederherstellungsmechanismus bei einer verlorenen Antwort.

Der konkrete Verbindungsabbruch zwischen den beiden
Datenbank-Commits wurde durch simulierte Fehler angenähert,
aber nicht vollständig unter realen Bedingungen nachgestellt.

## 6. Technische Entscheidungen und Einschränkungen

|Fragestellung|Entscheidung und Vorteil|Einschränkung oder Alternative|
|---|---|---|
|Kontostand|Berechnung aus der Summe der Buchungen|Gespeicherter Saldo wäre schneller, müsste aber synchronisiert werden|
|Parallelität|PostgreSQL-Advisory-Lock für schreibende Bankvorgänge|Globale Sperre begrenzt den Durchsatz; Sperren pro Konto wären komplexer|
|Spielabrechnung|Belastung und mögliche Gutschrift innerhalb einer Banktransaktion|Banking-Service muss die zulässige Slots-Auszahlung kennen|
|Netzausfall|Gespeicherte Spielrunde und Wiederholungsschlüssel|Keine gemeinsame atomare Transaktion über beide Services|
|Rundenstatus|Abgerechnete und sichtbare Runden werden unterschieden|Offene Runden können nach Fehlern bestehen bleiben|
|Logisches Löschen|Benutzer schließen und Spielrunden ausblenden|Gelöschte Spiele fehlen in der sichtbaren Statistik, Buchungen bleiben bestehen|
|Buchungsschutz|Automatische Spielbuchungen sind gegen manuelle Änderungen geschützt|Fachliche Einschränkung gegenüber uneingeschränkter Bearbeitung|
|Zentrale Spielregeln|Numerische Konstanten innerhalb des Game-Service zentralisiert|Banking-Service benötigt weiterhin eigene fachliche Gegenprüfungen|
|Datenbankmigration|Initialisierung mit schema.sql und Hibernate-Validierung|Spätere Schemaänderungen benötigen geplante Migrationen|
|Zugriff|Lokale Lehranwendung ohne Authentifizierung|Nicht für öffentliche Produktionsbereitstellung geeignet|

### 6.1 Konsistenz der Banktransaktionen

Schreibende Bankvorgänge werden durch
pg_advisory_xact_lock bis zum Transaktionsende geschützt.

Benutzerprüfung und Deckungsprüfung erfolgen innerhalb
der Sperre.

Auch das Schließen eines Benutzerkontos berücksichtigt
diese Koordination.

Bei einer Spielabrechnung werden der Einsatz und eine
mögliche Auszahlung gemeinsam innerhalb einer
Banktransaktion gespeichert.

Die Bank prüft den vollständigen Einsatz auch dann,
wenn die Spielrunde gewonnen wurde.

### 6.2 Serviceübergreifende Konsistenz

Beide Microservices besitzen unabhängige Datenbanken.

Es existiert keine gemeinsame atomare Transaktion
über beide Datenbanken hinweg.

Bei Kommunikationsfehlern können Geldbuchungen und
sichtbare Spielhistorie vorübergehend voneinander abweichen.

Der Game-Service speichert das Walzenergebnis vor
der eigentlichen Bankabrechnung.

Ein Wiederholungsschlüssel ermöglicht die erneute
Ausführung derselben Anfrage, ohne eine bereits
durchgeführte Buchung erneut anzulegen.

Dafür muss der Aufrufer denselben Schlüssel und
dieselben Anfragedaten verwenden.

Ohne einen vom Aufrufer wiederverwendbaren Schlüssel
kann eine erneute Anfrage eine neue Spielrunde auslösen.

Die HTTP-Kommunikation verwendet einen Verbindungsaufbau
von maximal zwei Sekunden und eine Lesezeit von
maximal sechs Sekunden pro Aufruf.

### 6.3 Offene Spielrunden

Die aktuelle Implementierung ist für eine einzelne
Game-Service-Instanz vorgesehen.

Fehler während der Bankabrechnung oder beim Speichern
können offene, nicht sichtbare Spielrunden hinterlassen.

Eine automatische Wiederherstellung sämtlicher offener
Runden ist nicht implementiert.

Für mehrere parallele Game-Service-Instanzen wäre
zusätzliche Koordination erforderlich.

### 6.4 Sicherheit

House Ravencrest ist eine lokale Lehranwendung.

Es werden ausschließlich fiktive Daten und
virtuelles Spielgeld verwendet.

Eine Benutzerauthentifizierung und Rechteverwaltung
sind nicht implementiert.

Lokale Aufrufer können daher auch fremde Konten bedienen
oder Abrechnungsanfragen erzeugen.

Eine öffentliche Bereitstellung ist nicht vorgesehen.

## 7. Architekturvergleich

|Aspekt|Vertical Slice Architecture – Banking|Layered Architecture – Game|
|---|---|---|
|Organisation|Nach fachlichen Anwendungsbereichen|Nach technischen Verantwortlichkeiten|
|Kohäsion|Zusammengehörige Benutzer- und Buchungsfunktionen bleiben in ihren Bereichen|Zusammengehörige technische Aufgaben befinden sich in ihren Schichten|
|Kopplung|Indirekte Kommunikation über HTTP und gemeinsames Banking-Datenbankschema|Gemeinsame Modelle und gekapselte externe Bankkommunikation|
|Wartbarkeit|Fachliche Änderungen bleiben möglichst im zuständigen Slice|Technische Änderungen erfolgen in der zuständigen Schicht|
|Testbarkeit|Kleine Handler und separate HTTP-Tests|Austauschbare Bank-Schnittstelle und Zufallsquelle|
|Erweiterbarkeit|Neue Anwendungsfälle können im zuständigen Slice ergänzt werden|Neue Funktionen können über die vorhandenen Schichten ergänzt werden|
|Spielregeln|Eigene Prüfungen zulässiger Spielabrechnungen|Zentrale numerische Regeln in SlotRules|
|Komplexität|Zusätzlicher Aufwand durch interne HTTP-Kommunikation|Mehrere Schichten können zusätzliche Dateisprünge erfordern|

Beide Architekturen verfolgen das Ziel einer klaren
Trennung von Verantwortlichkeiten.

Die Vertical Slice Architecture konzentriert sich
auf fachliche Anwendungsbereiche.

Die Layered Architecture konzentriert sich auf
technische Zuständigkeiten.

Die Wahl der Architektur beeinflusst insbesondere
Wartbarkeit, Kopplung, Erweiterbarkeit und Testbarkeit.

## 8. Praktische Architekturprüfung

### 8.1 Docker-Ausführung

Die aktualisierte Anwendung wurde erfolgreich
mit Docker gebaut und gestartet.

```powershell
docker compose up --build -d
docker compose ps
```

|Container|Ergebnis|
|---|---|
|banking-service|healthy|
|banking-db|healthy|
|game-service|healthy|
|game-db|healthy|

Alle vier Container wurden erfolgreich ausgeführt.

### 8.2 Kommunikation und Fehlerbehandlung

Folgende ausgewählte Anwendungsfälle wurden praktisch
über Swagger überprüft:

|Anwendungsfall|Ergebnis|
|---|---|
|Guthabenabfrage|Erfolgreich|
|Spielabrechnung bei Gewinn|Erfolgreich|
|Spielabrechnung bei Verlust|Erfolgreich|
|Unzureichendes Guthaben|HTTP 400|
|Unbekannter Benutzer|HTTP 404|
|Geschlossener Benutzer|HTTP 404|
|Banking-Service nicht erreichbar|HTTP 503|
|Wiederholung mit identischem Schlüssel|Keine doppelte Buchung|
|Veränderter Einsatz bei identischem Schlüssel|HTTP 400|

Nach einem vorübergehenden Ausfall des Banking-Service
wurde die Wiederaufnahme einer Spielanfrage mit
demselben Wiederholungsschlüssel erfolgreich geprüft.

### 8.3 Automatisierte Architektur- und Komponentenprüfungen

|Service|Bestandene Tests|Zweigabdeckung|
|---|---:|---:|
|Banking-Service|74|100 %|
|Game-Service|116|100 %|
|Gesamt|190|100 %|

Die Tests überprüfen unter anderem die Geschäftslogik,
Datenbankzugriffe, HTTP-Kommunikation und Fehlerbehandlung.

Eine hohe Testabdeckung ersetzt keine vollständige
fachliche Bewertung der Architektur.

Weitere Informationen befinden sich in:

- [Testdokumentation](testing.md)
- [Designprinzipien](solid.md)
- [Anforderungsdokumentation](requirements.md)
- [API-Dokumentation](api.md)
- [Mathematischer Nachweis](mathematics.md)

## 9. Zusammenfassung

Unser Projekt kombiniert zwei unterschiedliche
Softwarearchitekturen innerhalb einer Microservice-Anwendung.

Der Banking-Service verwendet die Vertical Slice Architecture.

Der Game-Service verwendet die Layered Architecture.

Beide Services besitzen eigene PostgreSQL-Datenbanken
und kommunizieren über REST-Schnittstellen.

Die technische Lauffähigkeit wurde durch Docker,
automatisierte Tests und manuelle Schnittstellenprüfungen
nachgewiesen.

Die dokumentierten technischen Einschränkungen und
fachlichen Auslegungen bleiben Bestandteil der
abschließenden Architekturprüfung.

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
