# House Ravencrest

HTW Berlin · Informatik in Kultur und Gesundheit · B42 Softwareengineering und Softwarearchitekturen · Wintersemester 2026/27 · Herr Korobov

Wie kann ein Spieler mehr als die Hälfte seiner Runden gewinnen und trotzdem Geld verlieren? Dieses lokale Lehrprojekt beantwortet die Frage mit einem virtuellen Konto, drei Walzen und einer Simulation. Es gibt ausschließlich Spielgeld. Bei Einsatz 10 bringt ein Sieg 9,90 netto, eine Niederlage kostet 10. Der statistische Verlust beträgt 0,05 je Runde.

**Stand vom 16.12.2026** · Eigenständige KI-generierte Referenz. Beide Programme wurden mit PostgreSQL ausgeführt. 65 Tests im erweiterten Lauf und alle 22 HTTP-Operationen bestanden. Die Compose-Datei wurde geprüft. Build und Start in Docker stehen aus. Keine öffentliche Nutzung, keine echten Daten, keine Benutzeranmeldung.

[Einfacher Lernpfad](docs/lernen.md) · [Abschlussbericht](docs/report.md) · [Testbelege](docs/testing.md) · [Abgabe und Git](CONTRIBUTING.md)

## Windows und VS Code

1. ZIP vollständig entpacken. In Visual Studio Code über Datei → Ordner öffnen den Ordner house-ravencrest mit compose.yaml wählen. Die danebenliegende Bundle-Datei ist nur für die Git-Historie nötig.
2. Für den vorgesehenen Start Docker Desktop mit Linux-Containern und Compose v2 starten. Internet für den ersten Download und freie Ports 8080 sowie 8081 sind erforderlich. Java, Maven und PostgreSQL kommen aus den Images. Die Beispielpasswörter sind lokale Demowerte. Vor dem ersten Start bei Bedarf .env.example als .env kopieren und beide Werte ändern.
3. Im Menü Terminal → Neues Terminal folgenden Befehl ausführen.

```powershell
docker compose up --build
```

Der erste Build lädt Bibliotheken und führt die isolierten Tests aus. Das Terminal offen lassen. Im zweiten Terminal mit `docker compose ps` prüfen, ob alle vier Dienste healthy melden.

## Erste Runde im Browser

Öffne [Swagger Bank](http://localhost:8080/swagger-ui/index.html) und [Swagger Slots](http://localhost:8081/swagger-ui/index.html). Eintrag aufklappen, **Try it out** wählen, Felder ausfüllen und **Execute** drücken.

|Schritt|Aktion|Eingabe oder Kontrolle|
|---|---|---|
|1|Bank POST /user|`{"firstName":"Ada","lastName":"Lovelace"}` → userId merken|
|2|Bank POST /transaction/user/{user_id}|Erzeugte ID und `{"invoicingParty":"bank","amount":100}`|
|3|Bank GET /user/{id}/balance|100 erwartet|
|4|Spiel POST /play|`{"userId":1,"stake":10}` mit tatsächlicher ID. Optional vorher in PowerShell `[guid]::NewGuid()` als Idempotency-Key erzeugen.|
|5|Bank GET /transactions/user/{id}|Bei Sieg −10 und +19,90, sonst nur −10 zusätzlich zur Einzahlung|
|6|Spiel GET /stats/user/{user_id} und GET /stats|Mit persönlichem Ergebnis vergleichen|
|7|Bank GET /user/{id}/balance|109,90 oder 90 bei genau einer Runde|

Die Bank hat sechs Nutzer- und sieben Buchungsoperationen unter http://localhost:8080/casino/bank/api. Das Spiel hat fünf Spiel-, zwei Informations- und zwei Statistikoperationen unter http://localhost:8081/casino/slots/api. [Alle Pfade mit JSON-Beispielen](docs/api.md). Maschinenlesbare Verträge unter /v3/api-docs pro Dienst.

## Betrieb und Tests

|Befehl|Wirkung|
|---|---|
|`docker compose config --quiet`|Konfiguration prüfen|
|`docker compose build --no-cache`|Beide Images einschließlich isolierter Tests neu bauen|
|`docker compose up -d --build --wait`|Im Hintergrund starten und Bereitschaft abwarten|
|`docker compose logs --tail 80 banking-service`|Letzte Meldungen der Bank|
|`docker compose restart`|Bestehende Container neu starten|
|`docker compose down`|Stoppen und Container entfernen, Daten behalten|
|`docker compose down -v`|**Löscht dauerhaft beide lokalen Datenvolumes. Nur für entbehrliche Testdaten.**|

Die [Testanleitung](docs/testing.md) erklärt Einzeltests, PostgreSQL-Tests und den HTTP-Systemtest. Für die Entwicklung optional Java Development Kit 21 und Maven 3.9.9 installieren. Dann beide Projekte einzeln mit `mvn -f banking-service verify` und `mvn -f game-service verify` bauen. Die JAR-Dateien liegen jeweils unter target/app.jar. Direkter Start benötigt je eine eigene Datenbank sowie DB_URL, DB_USER und DB_PASSWORD. BANK_URL ist die Basisadresse der Bank ohne API-Pfad, standardmäßig http://127.0.0.1:8080.

## Technik und Lesereihenfolge

Java 21 und Spring Boot 3.5.7 bilden die gemeinsame Basis. Maven 3.9.9 verwendet die Versionsverwaltung von Spring Boot. Spring Web, Validation und Data JPA übernehmen HTTP, Eingabeprüfung und Speicherung. PostgreSQL 17 passt zur verwendeten Sperre und den partiellen Indizes. Getestet mit PostgreSQL 17.12 und JDBC-Treiber 42.7.8. Springdoc 2.8.14 stellt Swagger bereit. JUnit Jupiter 5.12.2, Mockito 5.17.0 und JaCoCo 0.8.13 wurden im Build gemeinsam geprüft. Die Image-Tags für Java und PostgreSQL können neue Patchstände erhalten.

* [Spielregeln, Beweis und Simulation](docs/mathematics.md)
* [Architektur, Datenbanken, Sequenzen und Entscheidungen](docs/architecture.md)
* [SOLID und Entwurfsgrenzen](docs/solid.md)
* [Anforderungsmatrix zu allen elf Seiten](docs/requirements.md)
* [Präsentation und Rückfragen](docs/presentation.md)

## Autoren und Grenzen

Referenzcode, Tests und Dokumentation wurden durch OpenAI Codex im Auftrag von Hussam Naji erstellt. Die tatsächlichen Gruppenbeiträge müssen vor Abgabe ergänzt und nach den Modulregeln ausgewiesen werden.

1. [Name und eigener Beitrag offen]
2. [Name und eigener Beitrag offen]
3. [Name und eigener Beitrag offen]
4. [Name und eigener Beitrag offen]
5. [Name und eigener Beitrag offen]

Keine Lizenz im Namen der Gruppe festgelegt. Die Bank kann von jedem lokalen Aufrufer geändert werden. Nur eine Spielinstanz ist vorgesehen. Zwischen den Datenbanken gibt es keinen gemeinsamen Commit. Details zur Wiederholung und möglichen offenen Runden stehen im Architekturkapitel.
