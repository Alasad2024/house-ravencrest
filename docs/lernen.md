# Gemeinsamer Lernpfad – House Ravencrest

Arbeite pro Abschnitt nur die Aufgabe am Ende durch. Die Lösung steht direkt darunter. Öffne in Visual Studio Code (VS Code, dem Code-Editor) den entpackten Projektordner. Mit Strg+P findest du jede Datei über ihren Namen.

## 1 · Was wird gestartet?

Ein Microservice ist ein eigenständig startbares Programm mit einer klaren Aufgabe. Die Bank verwaltet Spielgeld. Das Spiel entscheidet über Gewinn oder Verlust. Java ist die Programmiersprache. Spring Boot startet die Programme, nimmt Webanfragen an und verbindet ihre Bausteine. Application.java ist jeweils der Einstieg.

Docker packt Programme mit der nötigen Laufzeit in ein Image, also eine Startvorlage. Ein laufendes Exemplar heißt Container. Docker Compose startet mehrere Container gemeinsam. PostgreSQL ist ein Programm, das Daten dauerhaft in Tabellen speichert. Ein Volume ist hier der von Docker verwaltete Speicher für eine Datenbank.

**Aufgabe.** Zähle in compose.yaml die Einträge unter services.

**Kontrolle.** Vier. Zwei Programme und zwei Datenbanken.

## 2 · Wie läuft eine Anfrage?

API steht für Application Programming Interface, auf Deutsch Programmierschnittstelle. Ein Endpunkt ist eine bestimmte Aktion an einer bestimmten Adresse. HTTP (Hypertext Transfer Protocol) regelt den Austausch. GET liest, POST legt an oder führt etwas aus, PUT ersetzt, DELETE entfernt. REST (Representational State Transfer) bedeutet hier unter anderem, dass jede Anfrage alle nötigen Angaben mitbringt.

JSON (JavaScript Object Notation) ist ein Textformat für Daten. In `{"userId":1,"stake":10}` ist die ID (Identifier, Kennnummer) 1 und der Einsatz 10. Swagger UI (User Interface, Bedienoberfläche) zeigt die Schnittstellenbeschreibung OpenAPI als anklickbare Seite.

**Aufgabe.** Lege über die Bankseite ein Konto an.

**Kontrolle.** 201 heißt angelegt. Merke dir die neue userId. 200 heißt erfolgreich, 400 ungültige Anfrage, 404 nicht gefunden und 503 Dienst vorübergehend nicht verfügbar.

## 3 · Wie liest man die Bank?

Ein Package ist eine Gruppe zusammengehöriger Java-Dateien. In banking-service/src/main/java/de/ravencrest/banking findest du user und transaction. Ein Controller nimmt Anfragen an. Ein Handler bearbeitet einen Anwendungsfall. Ein Repository bietet Zugriff auf die Daten. Eine View ist hier die Antwort für den Aufrufer. Ein DTO (Data Transfer Object) trägt Daten zwischen Komponenten. Ein Java-record beschreibt solche Werte kompakt.

UserController.create liest den Namen. UserHandler.create erzeugt einen Player, der die Namen prüft. PlayerRepository.save speichert ihn. JPA (Jakarta Persistence API, früher Java Persistence API) übersetzt zwischen Objekten und Datenbankzeilen. Spring Data erzeugt die konkrete Umsetzung des Repository-Vertrags. User.of erstellt die Antwort ohne das interne Feld closed.

**Aufgabe.** Suche in Player.rename die Zeile, die Leerraum außen entfernt.

**Kontrolle.** strip() entfernt ihn. Bei einem ungültigen Nachnamen wird auch der Vorname nicht geändert, weil beide Prüfungen vor dem Speichern der Felder laufen.

## 4 · Wo steckt das Geld?

TransactionController.create übergibt den Betrag an BookingHandler.book. UserCheck fragt über HTTP nach der Person. Entry ist eine Buchung. EntryRepository.total summiert alle Beträge eines Kontos. HistoryHandler filtert Buchungen. Bei der Saldoabfrage ruft BalanceHandler die Buchungsliste per HTTP ab. So ruft kein Fachbereich den Java-Code des anderen direkt auf.

BigDecimal stellt Dezimalbeträge exakt dar. Long ist eine große ganze Zahl für Kennnummern. Eine Datenbanktransaktion bündelt Schritte, die gemeinsam erfolgreich sein müssen. Die Markierung @Transactional lässt Spring dieses Bündel verwalten. Eine Sperre sorgt dafür, dass beim Schreiben niemand zwischen Prüfung und Buchung den Betrag verändert.

**Aufgabe.** Buche 100 und danach −15 für dieselbe Person.

**Kontrolle.** 85. Ändert man −15 auf −12, bleiben 88. Entfernt man −12, sind es wieder 100.

## 5 · Wie entscheidet das Spiel?

In game-service/src/main/java/de/ravencrest/game liegt controller für den Eingang, service für Abläufe, model für die Spielregeln, client für die Verbindung zur Bank und repository für die Speicherung. GameController.play übergibt an PlayService.play. Bank ist ein Interface, also eine Liste zugesicherter Methoden. HttpBank führt sie über HTTP aus. IntSupplier liefert eine ganze Zahl. Spring übergibt diese Bausteine von außen. Das nennt man DI (Dependency Injection).

SlotRules enthält die zentralen numerischen Spielregeln. Round verwendet diese Werte und speichert den Stopp. 5 schreibt sich im Zweiersystem als 101, denn 4 + 0 + 1 = 5. Integer.bitCount zählt die Einsen. Zwei reichen aus. RoundRepository speichert erst das Ergebnis, später die Bestätigung. settled bedeutet abgerechnet. hidden bedeutet ausgeblendet. HistoryService liest sichtbare Runden. Statistics.from summiert sie. Errors übersetzt bekannte Fehler in HTTP-Antworten.

**Aufgabe.** Berechne den Endsaldo für Stopp 5 bei Einsatz 10 aus 100.

**Kontrolle.** 100 − 10 + 19,90 = 109,90. Bei Stopp 4 wäre es 90. Eine UUID (Universally Unique Identifier) ist eine praktisch eindeutige Kennung. Mit demselben Idempotency-Key kann das Spiel eine wiederholte Nachricht erkennen.

## 6 · Wie ändere ich etwas sicher?

Maven lädt benötigte Bibliotheken, übersetzt Java und führt Tests aus. pom.xml ist der Bauplan (Project Object Model). JUnit führt Tests aus. Mockito baut Stellvertreter, sogenannte Mocks. Damit lässt sich eine Bank simulieren, die genau 10 meldet. Ein Test legt zuerst die Ausgangslage fest, ruft die Methode auf und vergleicht das Ergebnis mit der Erwartung. JaCoCo (Java Code Coverage) zählt dabei ausgeführte Codezeilen und Entscheidungszweige.

**Aufgabe.** Ändere nur in einer Lernkopie in Round.won die Grenze von 2 auf 3 und starte RoundTest.

**Kontrolle.** Der Test scheitert bei zwei Einsen. Stelle die Grenze auf 2 zurück. Beim eigenen Nachbau beginne mit dem Test, dann Round, danach Statistics, dann Player und Entry, zuletzt Webanfragen und Speicherung.

## 7 · Wie findet man Fehler?

Git speichert Änderungen lokal. Ein Commit ist ein gespeicherter Stand. Ein Branch ist ein Arbeitszweig. GitHub ist der gemeinsame Ort für den Austausch. CI (Continuous Integration) prüft Änderungen automatisch. Im Ordner .github liegt der Ablauf. Lies vor einer Übernahme CONTRIBUTING.md.

**Aufgabe.** Öffne in VS Code ein Terminal, also ein Fenster für Befehle, und tippe `docker compose ps`.

**Kontrolle.** Bei Startproblemen zuerst den betroffenen Dienst mit `docker compose logs --tail 80 game-service` prüfen. Bei 400 Eingaben und Guthaben prüfen. Bei 404 die erzeugte Kennnummer vergleichen. Bei 503 die Bank prüfen und nur mit demselben vorher gesetzten Schlüssel wiederholen. Findet Windows Docker nicht, Docker Desktop starten und das Terminal neu öffnen. Ist ein Port besetzt, den dort laufenden eigenen Dienst identifizieren und geordnet beenden. Bei geänderten Datenbankpasswörtern bleiben alte Volumes unverändert. Keine Daten zur Fehlersuche ungeprüft löschen.

## 8. Wie führen wir alle automatisierten Tests aus?

Die Datei compose.tests.yml erstellt eine separate
Testumgebung mit zwei temporären PostgreSQL-Datenbanken
und einem Maven-Testcontainer.

Im Hauptordner ausführen:

```powershell
docker compose -f compose.tests.yml up --abort-on-container-exit --exit-code-from tests
```

Erwartetes Ergebnis:

- Banking-Service: 74 erfolgreiche Tests
- Game-Service: 116 erfolgreiche Tests
- Insgesamt: 190 erfolgreiche Tests
- Exit-Code: 0

Exit-Code 0 bedeutet, dass die Testausführung
erfolgreich abgeschlossen wurde.

Anschließend die Testumgebung entfernen:

```powershell
docker compose -f compose.tests.yml down
```

Die regulären Casino-Datenbanken bleiben unverändert.

## 9. Wo befinden sich die mathematischen Spielregeln?

Die Datei SlotRules.java befindet sich unter:

game-service/src/main/java/de/ravencrest/game/model/

Sie enthält:

- WIN_MULTIPLIER: 1,99
- WIN_PROBABILITY: 0,50
- HOUSE_EDGE: 0,005
- MAX_STAKE: 1.000.000

Round verwendet die Konstanten für die Spielberechnung.
GameController verwendet sie für die Informationsendpunkte.

SlotRulesTest überprüft die Werte und ihre mathematische
Übereinstimmung mit der tatsächlichen Gewinnregel.

Weitere Informationen: [testing.md](testing.md).
