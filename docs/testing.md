# Testbericht vom 16.12.2026

Lokale Ausführung mit Java 21.0.13.1, Maven 3.9.9, PostgreSQL 17.12. Zwei frische Builds je Dienst. Der zweite Lauf enthält den ersten. Daher sind es zusammen 65 verschiedene Testausführungen im erweiterten Lauf.

|Dienst und Lauf|Tests|Fehler / ausgelassen|Zeilen|Zweige|
|---|---:|---|---:|---:|
|Bank isoliert|32|0 / 0|191/197 (96,95 %)|93/98 (94,90 %)|
|Spiel isoliert|30|0 / 0|151/156 (96,79 %)|71/74 (95,95 %)|
|Bank mit PostgreSQL|34|0 / 0|193/197 (97,97 %)|93/98 (94,90 %)|
|Spiel mit PostgreSQL|31|0 / 0|154/156 (98,72 %)|71/74 (95,95 %)|

[evidence](evidence/) enthält pro Lauf aus den Surefire-XML-Berichten extrahierte Testnamen mit Ergebnis, die JaCoCo-Rohdaten, die zwei abgerufenen OpenAPI-Beschreibungen und die Kurzfassung des Systemlaufs. Keine Summierung über unterschiedliche Builds. Die Abdeckung bezieht sich auf JUnit, ohne externen HTTP-Lauf.

## Wiederholen

1. Im Root mit Java 21 und Maven 3.9.9 jeweils `mvn -f banking-service clean verify` und `mvn -f game-service clean verify`. Standardmäßig sind nur die mit postgres markierten Integrationstests ausgeschlossen. Einzeltest etwa `mvn -f game-service -Dtest=RoundTest test`. HTML-Bericht jeweils unter target/site/jacoco/index.html.
2. Für den erweiterten Lauf DB_URL (jdbc:postgresql://localhost:5432/banking bzw. game), DB_USER und DB_PASSWORD je Dienst für eine **eigene leere Testdatenbank** setzen. Den passenden Maven-Befehl mit `-DexcludedGroups=none` ergänzen. Spring richtet Tabellen ein. Testtransaktionen werden zurückgerollt, Sequenzen können weiterzählen.
3. Systemtest nur mit entbehrlichen Daten. Beide Dienste starten, dann `python scripts/system.py` mit Python 3 ohne Optimierungsflag.
4. Zum manuellen Ausfalltest nach dem Systemtest die Bank stoppen. POST play mit positivem Einsatz muss 503 liefern. GET games bleibt verfügbar. Bank erneut starten.

Der lokale Systemlauf verwendete zwei JAR-Dateien und zwei getrennte PostgreSQL-Prozesse auf 5478 und 5479. Beide Swagger-HTML-Seiten und alle 22 Methoden waren abrufbar. Die Statuslisten wurden mit den OpenAPI-Dokumenten abgeglichen. Der Test prüft erfolgreiche und negative Antworten, darunter alle in der PDF ausdrücklich angegebenen 400- und 404-Fälle je Operation. Vier gleiche parallele POSTs ergaben eine Runde. Bei sechs Abbuchungen zu 80 aus 100 blieb 20. 32 weitere Runden enthielten Gewinn und Verlust, alle Salden stimmten. Nach Stoppen der Bank lieferte play 503, die 32 sichtbaren Runden blieben lesbar. Ein echter Verbindungsabbruch genau zwischen den beiden Commits wurde nur im Testdouble angenähert.

## Entwicklung und Pfade

TDD bedeutet Test-Driven Development, also zuerst das gewünschte Verhalten prüfen. Rot war bei faa31a2 die fehlende Implementierung von Round, Entry und Player (Kompilierfehler). Nach a00704a liefen sieben Spiel- und acht Banktests erfolgreich. Bei 025f9ae fehlten die Handler, bei 32654f7 der Spielablauf. Nach Implementierung und Korrektur der mehrdeutigen Query-Annotation bestanden die Läufe. Der Standardmechanismus zum nachträglichen Laden von Mockito scheiterte zunächst. Die Tests verwenden nun den Subclass Mock Maker und einen beim Start geladenen Agenten. Im späteren Refactoring wurde die Eingabeprüfung in Round.validate gebündelt. Die Tests blieben grün. Einige Adapter- und Controller-Tests entstanden nach der Implementierung. Deshalb ist durchgehendes TDD nicht nachgewiesen.

Black Box bedeutet Prüfung von außen anhand der Ein- und Ausgaben. RoundTest deckt alle acht Stopps ab. BookingHandlerTest prüft Deckung, Verschieben, geschützte Buchung, ungültige Kombinationen, doppelte Nachricht und Speicherfehler. PlayServiceTest prüft beide Ergebnisse, mangelnde Deckung, Abbruch vor Buchung und Wiederaufnahme nach Zeitüberschreitung. Mockito ersetzt unter anderem Bank, Repository und IntSupplier. MockRestServiceServer simuliert HTTP-Antworten ohne externe Dienste.

Pfadabdeckung meint ganze Folgen von Entscheidungen. Selbst 100 % Zweigabdeckung würden nicht jede Kombination und Schleifenlänge beweisen. Offene Zweige betreffen unter anderem unvollständige Bankantworten, Nullzeilen, alternative ungültige Namen und einen abweichenden Einsatz bei identischem Schlüssel. Die main-Einstiege werden im Systemtest außerhalb von JaCoCo ausgeführt. Last über viele Nutzer, mehrere Spielinstanzen, dauerhafte Netzausfälle und echte Festplattenfehler bleiben offen.

## Zuordnung der Klassen

23 produktive Java-Dateien, davon 19 konkrete Klassen oder Records und vier Interfaces. 22 Testdateien, darunter drei Repository-Tests. Für Bank als reinen Vertrag stehen die Tests seiner Implementierung und seines Aufrufers. Innere Datenträger werden mit der jeweiligen äußeren Klasse geprüft. Diese Auslegung mit dem Dozenten abstimmen.

|Dienst|Produktionsdatei|Test|
|---|---|---|
|banking|Application.java|ApplicationTest|
|banking|Errors.java|ErrorsTest|
|banking|transaction/BookingHandler.java|BookingHandlerTest|
|banking|transaction/Entry.java|EntryTest|
|banking|transaction/EntryRepository.java|EntryRepositoryTest|
|banking|transaction/HistoryHandler.java|HistoryHandlerTest|
|banking|transaction/TransactionController.java|TransactionControllerTest|
|banking|transaction/UserCheck.java|UserCheckTest|
|banking|user/BalanceHandler.java|BalanceHandlerTest|
|banking|user/Player.java|PlayerTest|
|banking|user/PlayerRepository.java|PlayerRepositoryTest|
|banking|user/UserController.java|UserControllerTest|
|banking|user/UserHandler.java|UserHandlerTest|
|game|Application.java|ApplicationTest|
|game|Errors.java|ErrorsTest|
|game|client/HttpBank.java|HttpBankTest|
|game|controller/GameController.java|GameControllerTest|
|game|model/Round.java|RoundTest|
|game|repository/RoundRepository.java|RoundRepositoryTest|
|game|service/Bank.java|HttpBankTest und PlayServiceTest (Interface)|
|game|service/HistoryService.java|HistoryServiceTest|
|game|service/PlayService.java|PlayServiceTest|
|game|service/Statistics.java|StatisticsTest|
