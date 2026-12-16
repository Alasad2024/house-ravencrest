# Architektur und Entscheidungen

## System

```mermaid
flowchart TD
  C["Browser oder Testskript"] -->|"HTTP 8080"| B["Bank · Konten und Buchungen"]
  C -->|"HTTP 8081"| G["Slots · Spiel und Statistik"]
  G -->|"HTTP 8080 · Guthaben und Abrechnung"| B
  B -->|"JPA 5432"| D[("PostgreSQL banking")]
  G -->|"JPA 5432"| E[("PostgreSQL game")]
```

Jede Box außer dem Aufrufer entspricht einem Container. Nur die beiden HTTP-Ports sind an die lokale Maschine gebunden. Die Netze banking und game trennen die Datenbanken, api verbindet die Anwendungen. JPA (Jakarta Persistence API) ordnet Java-Objekte Tabellen zu. Beide Dienste nutzen Model–View–Controller (MVC). Die Modelle schützen Fachregeln, die Views sind JSON-Daten und die Controller übersetzen HTTP-Aufrufe.

## Bank nach Fachgebiet

```mermaid
flowchart TD
 subgraph User
 U[UserController] --> H[UserHandler] --> R[PlayerRepository]
 U --> L[BalanceHandler]
 H --> P[Player]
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

Beide Pakete bündeln Controller, eingebettete Views, Handler, Modell und Repository. Die Reihenfolge der Ordner gegenüber dem Beispiel auf S. 2–3 ist umgekehrt. Der fachliche Schnitt bleibt sichtbar. Einfache Anwendungsfälle sind eigene Methoden. Saldo, Historie und Buchungen sind getrennt. Es gibt keine gegenseitigen Java-Importe. Der Saldo verwendet den optionalen Filter owner. Dieser Pfad endet beim Repository, ebenso die Identitätsabfrage. Damit endet jeder interne Aufruf nach einem Schritt. Gegenüber direkten Aufrufen kostet das zusätzliche Verbindungen und Zeit. Die Bank prüft nur kleine Demo-Datenmengen. Der Saldo überträgt sämtliche passenden Zeilen, was bei langen Historien teuer wird.

## Spiel nach Schichten

```mermaid
flowchart TD
 C["GameController und Views"] --> S[PlayService]
 C --> H[HistoryService]
 S --> R[Round]
 H --> T[Statistics]
 S --> D[RoundRepository]
 H --> D
 S --> B["Bank · Schnittstelle"]
 H --> B
 B -. "implementiert durch" .-> A[HttpBank]
 A --> X["Banking API"]
```

PlayService erhält die Bank und die Zufallsquelle über den Konstruktor. HistoryService liest sichtbare Runden. Jede Anfrage enthält alle nötigen Informationen. Es gibt keine Spielsitzung im Arbeitsspeicher. Eine normale Runde endet mit genau einer externen POST-Anfrage.

## Datenbanken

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

Primärschlüssel sind generierte Long-Werte. Die UUID ist ein zusätzlicher Anfrageschlüssel. Nur entries.user_id hat einen lokalen Fremdschlüssel. Die Spielbank kennt eine Nutzer-ID ausschließlich als Zahl. Beträge liegen in numeric(20,2). Auszahlung und Profit werden aus dem Stopp berechnet. Vor späteren Regeländerungen muss eine Version oder eine feste Auszahlungsquote pro Runde ergänzt werden, sonst ändern sich historische Ergebnisse.

Beide schema.sql laufen bei jedem Start mit IF NOT EXISTS. Hibernate prüft das Schema mit validate. Dies reicht für den ersten Stand. Spätere Änderungen an vorhandenen Tabellen brauchen geplante Migrationen, beispielsweise mit Flyway. Der Index auf (round_key, Vorzeichen) erlaubt pro Schlüssel höchstens eine Belastung und eine Gutschrift. Weitere Indizes unterstützen Konten, Partner und Rundenlisten.

## Vier Abläufe

```mermaid
sequenceDiagram
 participant C as Aufrufer
 participant G as Spiel
 participant D as Spiel DB
 participant B as Bank
 C->>G: POST play mit Einsatz 10
 G->>B: GET balance
 B-->>G: 100
 G->>D: 111 mit Schlüssel speichern
 G->>B: POST Buchung mit Auszahlung
 B->>B: Sperre und Prüfung, −10 und +19,90
 B-->>G: 201
 G->>D: settled setzen
 G-->>C: 200 WIN, netto +9,90
```

```mermaid
sequenceDiagram
 participant C as Aufrufer
 participant G as Spiel
 participant B as Bank
 C->>G: POST play mit Einsatz 10
 G->>B: Guthaben prüfen
 B-->>G: 100
 G->>G: 001 mit Schlüssel speichern
 G->>B: −10 mit Auszahlung 0
 B-->>G: 201 nach erneuter Deckungsprüfung
 G->>G: settled setzen
 G-->>C: 200 LOSS, netto −10
```

```mermaid
sequenceDiagram
 participant C as Aufrufer
 participant G as Spiel
 participant B as Bank
 C->>G: Einsatz 10
 G->>B: Guthaben lesen
 B-->>G: 9
 G-->>C: 400 vor Ziehung
```

```mermaid
sequenceDiagram
 participant C as Aufrufer
 participant G as Spiel
 participant B as Bank
 C->>G: POST play mit Schlüssel K
 G->>B: Nach Prüfung und Speicherung buchen
 B->>B: Buchungen für K festschreiben
 B--xG: Antwort geht verloren
 G-->>C: 503
 C->>G: Gleiche Daten und K wiederholen
 G->>B: Dasselbe Ergebnis mit K senden
 B-->>G: Vorhandene Buchung bestätigen
 G->>G: Runde abschließen
 G-->>C: 200
```

## Entscheidungsprotokoll und Grenzen

|Fragestellung|Entscheidung und Vorteil|Alternative und Preis|
|---|---|---|
|Saldo bei Änderungen|Summe der Buchungen, kein zweiter Saldo, kein Synchronisieren|Gespeicherter Saldo beschleunigt Abfragen, erfordert zusätzliche Sperren|
|Parallelität|PostgreSQL sperrt schreibende Bankvorgänge über pg_advisory_xact_lock bis zum Transaktionsende. Identitätsprüfung und Deckung liegen innerhalb der Sperre. Auch ein Kontoschluss wartet.|Sperren pro Konto steigern Durchsatz, verlangen bei Übertragung eine feste Reihenfolge. Die globale Sperre und die Selbstaufrufe begrenzen die Last.|
|Zwei Buchungen|Optionales Feldpaar roundKey und payout am vorhandenen POST. Die Bank prüft den vollen Einsatz, auch bei Gewinn. Beide Zeilen werden gemeinsam festgeschrieben.|Zwei einzelne Aufrufe könnten nach der Belastung abbrechen. Die Bank kennt zur Gegenprüfung die Slots-Quote, daher bei Regeländerung beide Dienste testen.|
|Netzausfall|Verbindungsaufbau 2 s, Lesen 6 s pro Aufruf. Vor der Abrechnung speichert das Spiel den Stopp. Denselben Idempotency-Key mit gleichem Inhalt wiederholen. Die Bank erkennt identische Buchungen.|Kein verteilter Commit. Nach einem Ausfall können Buchung und sichtbare Historie vorübergehend abweichen. Ohne vom Client gesetzten Schlüssel fehlt bei verlorener Antwort die sichere Wiederholung.|
|Rundenstatus|Eine Instanz synchronisiert play. Abgewiesene zweite Deckungsprüfung oder Speicherfehler können eine unsichtbare offene Runde hinterlassen. Vor Neuversuch offene Schlüssel beider Datenbanken abgleichen.|Eine automatische Wiederherstellung und mehrere Instanzen benötigen zusätzliche Koordination. Ein erneuter Versuch nach Aufladung kann die alte offene Runde abschließen.|
|Löschen|Geschlossene Nutzer verschwinden aus aktiven Abfragen. Bestehende Buchungen und Runden bleiben nachvollziehbar. Gelöschte Spiele verschwinden aus Statistik und Historie, die Bank bleibt gleich.|Eine echte Rückbuchung würde spätere Salden verändern. Historische Statistiken nach Löschung sind keine vollständige Kontenabrechnung.|
|Buchungsschutz|Manuelle Zeilen dürfen geändert und gelöscht werden, sofern alle betroffenen Salden nichtnegativ bleiben. Abgerechnete Spielzeilen sind geschützt und liefern sonst 400.|Diese Einschränkung geht über die aufgeführten Statuscodes hinaus. Mit dem Dozenten klären, ob uneingeschränkte Änderungen erwartet werden.|
|Zugriff|Lokale Lehrumgebung mit fiktiven Daten. Keine Anmeldung. Die optionalen Abrechnungsfelder sind erreichbar.|Keine öffentliche Bereitstellung. Nutzer können ohne Rechteprüfung fremde Konten bedienen und Abrechnungen vortäuschen.|

## Architekturvergleich

|Aspekt|Bank|Spiel|
|---|---|---|
|Kohäsion und Pflege|Namensregeln bleiben in user. Buchungsregeln liegen in transaction.|Spielregeln in Round, Verteilung über mehrere Pakete bei Änderung einer Antwort.|
|Kopplung|Nur HTTP-Vertrag und gemeinsames Datenbankschema verbinden die Slices.|Schichten teilen das Modell, der entfernte Dienst ist durch Bank gekapselt.|
|Testbarkeit|Getrennte Handler sind klein. Selbstaufrufe brauchen zusätzlich HTTP-Tests.|IntSupplier und Bank ermöglichen gezielte Fehler und Ergebnisse.|
|Erweiterung|Neue Abfrage im zuständigen Slice, übergreifende Abläufe sind aufwendiger.|Neue Statistik ist lokal möglich. Neue Spiele erfordern Änderungen an Round und Bankprüfung.|
|Verantwortung und Komplexität|Fachliche Trennung kostet mehr Infrastruktur und Fehlerpfade.|Klare technische Zuständigkeit, dafür mehr Dateisprünge pro Anwendungsfall.|
