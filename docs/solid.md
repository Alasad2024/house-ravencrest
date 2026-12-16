# Entwurfsprüfung

Die Dateinamen entsprechen den Klassennamen mit .java. Die Verzeichnisse stehen im Lernpfad.

|Prinzip|Konkrete Prüfung|Grenze|
|---|---|---|
|S · Single Responsibility, eine Verantwortung|Round.won und payout berechnen die Regeln. HttpBank.settle übernimmt den Transport. Statistics.from summiert. HistoryHandler liest, BookingHandler schreibt.|GameController liefert auch Regeltexte. Bei Übersetzungen in eine eigene Komponente auslagern.|
|O · Open/Closed, Verhalten durch Ergänzung erweitern|PlayService.prepare verwendet IntSupplier. Die echte Quelle und Testquellen sind austauschbar. Eine weitere Bankanbindung kann Bank implementieren.|Die feste Quote in Round, GameController und BookingHandler erschwert ein zweites Spiel. Beim ersten Regelwechsel Vertrag versionieren.|
|L · Liskov Substitution, Ersatz hält Zusagen ein|Bank.balance muss bei Erfolg einen nichtnegativen Betrag für die verlangte ID liefern. HttpBank prüft ID und Betrag. Ein Ersatz für die Quelle muss 0–7 liefern. Round weist 8 zurück.|Die Java-Typen allein erzwingen diese Zusagen nicht. Ein Mock mit negativem Guthaben wäre kein gültiger Ersatz.|
|I · Interface Segregation, kleine Schnittstellen|Bank bietet nur balance und settle. IntSupplier liefert nur eine Zahl. Die Handler kennen keine HTTP-Antwortklassen des anderen Slice.|HistoryService braucht nur balance. Bei mehr Bankmethoden eine eigene Leseschnittstelle prüfen. JpaRepository bietet mehr Methoden als jeder Handler nutzt.|
|D · Dependency Inversion, Fachcode hängt von Verträgen ab|PlayService und HistoryService erhalten Bank im Konstruktor. BookingHandler erhält EntryRepository. Die konkrete HTTP- und Datenbanktechnik bleibt austauschbar.|Die Bankhandler hängen teilweise von konkreten Klassen wie UserCheck ab. Ohne zweite Implementierung ist ein weiteres Interface derzeit wenig nützlich.|

DDD (Domain-Driven Design, nach Fachbegriffen entwerfen) trennt Player, Entry und Round. Player.rename validiert beide Namen vor jeder Änderung. Entry.change prüft Betrag, Partner und Schutz. Round.hide verlangt eine abgeschlossene Runde. Die geschützten leeren Konstruktoren dienen JPA. Datenbankbedingungen ergänzen die Modelle.

KISS (Keep It Simple, Stupid, einfach halten) führt zu acht Stopps. DRY (Don't Repeat Yourself, Wiederholungen vermeiden) bündelt Personen- und Gesamtstatistik in Statistics.from. Die wiederholte Quotenkontrolle im Bankdienst ist ein bewusster Zielkonflikt. YAGNI (You Aren't Gonna Need It, nur aktuell Benötigtes bauen) begrenzt das System auf zwei Dienste ohne Nachrichtenserver. Die beiden Errors-Klassen sind ähnlich. Eigene Kopien vermeiden eine zusätzliche gemeinsame Laufzeitbibliothek, verlangen bei Änderungen aber zwei Prüfungen.
