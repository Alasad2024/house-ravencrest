# Zuordnung zum Beleg

Grundlage ist Belegbeschreibung(2).pdf, Seiten 1–11. Verified bezeichnet nur die angegebene Prüfung. Implemented steht für eine vorhandene Umsetzung ohne vollständigen Nachweis. Ergänzungen aus dem Projektauftrag sind separat ausgewiesen.

|ID|Seite|Anforderung|Kategorie|Umsetzung|Nachweis|Status|Bemerkung|
|---|---|---|---|---|---|---|---|
|A01|3|`GET /user/{id}`|API|UserController|system.py und OpenAPI|Documented Deviation|firstName statt firstNamee|
|A02|3–4|`GET /user/{id}/balance`|API|UserController|system.py und OpenAPI|Verified|Summe aller Buchungen|
|A03|4|`GET /users`|API|UserController|system.py und OpenAPI|Verified|Aktive Nutzer|
|A04|4|`POST /user`|API|UserController|system.py und OpenAPI|Verified|Konto mit Saldo null anlegen|
|A05|4–5|`PUT /user/{user_id}`|API|UserController|system.py und OpenAPI|Verified|Namen ersetzen|
|A06|5|`DELETE /user/{user_id}`|API|UserController|system.py und OpenAPI|Verified|Konto schließen|
|A07|5|`GET /transaction/{transaction_id}`|API|TransactionController|system.py und OpenAPI|Verified|Buchung lesen|
|A08|5–6|`GET /transactions`|API|TransactionController|system.py und OpenAPI|Verified|Alle Buchungen, optional nach Konto|
|A09|6|`GET /transactions/party/{invoicing_party}`|API|TransactionController|system.py und OpenAPI|Verified|Nach Buchungspartner filtern|
|A10|6–7|`GET /transactions/user/{id}`|API|TransactionController|system.py und OpenAPI|Verified|Buchungen eines aktiven Kontos|
|A11|7|`POST /transaction/user/{user_id}`|API|TransactionController|system.py und OpenAPI|Verified|Einzahlung, Abbuchung oder Spielabrechnung|
|A12|7|`PUT /transaction/{transaction_id}`|API|TransactionController|system.py und OpenAPI|Verified|Manuelle Buchung ersetzen|
|A13|7–8|`DELETE /transaction/{transaction_id}`|API|TransactionController|system.py und OpenAPI|Verified|Manuelle Buchung entfernen|
|A14|8|`POST /play`|API|GameController|system.py und OpenAPI|Verified|Eine Runde spielen, bei Wiederholung dieselbe UUID im Header verwenden|
|A15|8|`GET /game/{game_id}`|API|GameController|system.py und OpenAPI|Verified|Runde lesen|
|A16|8|`GET /games`|API|GameController|system.py und OpenAPI|Verified|Alle sichtbaren Runden|
|A17|8|`GET /games/user/{user_id}`|API|GameController|system.py und OpenAPI|Verified|Sichtbare Runden einer ID|
|A18|8|`DELETE /game/{game_id}`|API|GameController|system.py und OpenAPI|Verified|Runde aus Historie und Statistik entfernen, Saldo bleibt|
|A19|8|`GET /info/rules`|API|GameController|system.py und OpenAPI|Verified|Spielregeln und Risiko|
|A20|8|`GET /info/chances`|API|GameController|system.py und OpenAPI|Verified|Wahrscheinlichkeiten und Quoten als Dezimalzahlen|
|A21|8|`GET /stats`|API|GameController|system.py und OpenAPI|Verified|Alle sichtbaren Runden aus Spielersicht|
|A22|8|`GET /stats/user/{user_id}`|API|GameController|system.py und OpenAPI|Verified|Statistik eines aktiven Spielers|
|B01|1|Virtuelles Casino, Risikodarstellung|Ziel|Keine Zahlungsanbindung|mathematics.md, simulation.png|Verified|Simulation mit Spielgeld|
|B02|1, 9|SOLID, KISS, YAGNI, DRY|Design|Handler, Bank, Round|solid.md|Implemented|Entwurfsurteil offen|
|B03|1|DDD|Modell|Player, Entry, Round|Modelltests|Implemented|Fachliche Begriffe|
|B04|1–2, 9|Architekturen vergleichen|Design|Zwei Paketstrukturen|architecture.md|Implemented|Review im Team|
|B05|2, 9–10|Ein Spiel, Einzelspieler, zustandslos|REST|PlayService|POST im Systemtest|Verified|Eine externe Anfrage im Normalfall|
|B06|2, 8–9|Interne Kooperation und Konsistenz|HTTP|HttpBank, BookingHandler|Paralleltest, Timeout-Test|Partially Fulfilled|Kein verteilter Commit|
|B07|2–3, 9|MVC mit JSON-Views|Struktur|Drei Controller mit Records|API-Beispiele, Systemtest|Verified|Keine Entitäten in Antworten|
|B08|2–3, 9|Analoge vertikale Slices, Anwendungsfälle|Architektur|user und transaction|Paketprüfung|Implemented|Methoden für einfache Fälle|
|B09|2, 9|Schichten im Spiel|Architektur|controller, service, model, repository, client|Diagramm und Code|Implemented|Views beim Controller|
|B10|3, 9|Java, Spring Boot, Maven|Technik|Beide pom.xml|verify|Verified|Java 21|
|B11|3, 9|PostgreSQL je Dienst|Daten|schema.sql je Dienst|Zwei lokale Instanzen|Verified|Container offen|
|B12|3, 9|JUnit und Mockito|Test|src/test|Testprotokoll|Verified|Standardlauf isoliert|
|B13|3, 9|Swagger je Dienst|API|springdoc|HTML und OpenAPI abgerufen|Verified|Browserinteraktion offen|
|B14|3, 9|Nur Docker für Build und Start|Betrieb|Zwei Dockerfiles|compose config|Partially Fulfilled|Engine fehlt|
|B15|2, 9|Vier getrennte Container|Betrieb|compose.yaml|Vier Konfigurationen|Implemented|Lauf offen|
|B16|8–9|Keine direkte Slice-Kommunikation|Bank|UserCheck, BalanceHandler|Importprüfung und Systemtest|Verified|HTTP gegen Bank|
|B17|9|Modellintegrität|Fachlogik|Konstruktoren und SQL|Grenzwerttests|Implemented|JPA-Konstruktor geschützt|
|B18|9|Dependency Injection und JPA|Technik|Konstruktoren, JpaRepository|Spring-Kontext und RepositoryTests|Verified|Beide Dienste|
|B19|9|Benutzerprüfung und Guthaben|Spiel|HttpBank|Systemtest mit 404 und 400|Verified|Bank prüft erneut|
|B20|9|Long und BigDecimal|Daten|Drei Entitäten|Quellprüfung und Salden|Verified|UUID als Zusatzschlüssel|
|B21|1, 9|TDD|Prozess|Vorabtests im Git-Verlauf|testing.md|Partially Fulfilled|Kein durchgehender Nachweis|
|B22|9|Black Box und Pfade|Test|Systemtest, gezielte Unit-Tests|JaCoCo|Partially Fulfilled|Keine vollständige Pfadabdeckung|
|B23|9|Testklasse je produktiver Klasse|Test|Zuordnung in testing.md|Dateiabgleich|Partially Fulfilled|Innere Records gemeinsam geprüft|
|B24|9|Wertebereiche, Grenzen, Extreme|Test|Modell- und Handler-Tests|Testfälle|Partially Fulfilled|Keine erschöpfende Eingabeprüfung|
|B25|9|Abstraktionen mocken, isoliert testen|Test|Mockito, simulierte HTTP-Antworten|Unit-Lauf|Verified|PostgreSQL-Gruppe separat|
|B26|9|Parallele Teamarbeit mit Git|Organisation|Lokale Branches und Plan|CONTRIBUTING.md|Blocked|Echte Gruppenarbeit erforderlich|
|B27|9–10|Slots, 50 %, 0,5 %, positiver Hauswert|Mathematik|Round|Acht Stopps, Beweis|Verified|Ganze Einsätze|
|B28|1, 10|Transparente Regeln, Quoten und Beweise|Dokumentation|info-Endpunkte|mathematics.md, RoundTest|Verified|Simulationslauf getrennt|
|B29|10|Spiel-ID, User-ID, Einsatz, Faktor, Auszahlung, Spielstand|View|Result|GameControllerTest und OpenAPI|Verified|Zusätzlich Netto und Schlüssel|
|B30|10|Persönliche Zähler, Summen, Netto|View|Statistics|StatisticsTest und Systemtest|Verified|Aktiver Nutzer|
|B31|10|Globale Spielerzahl und Summen|View|Statistics|StatisticsTest und Systemtest|Verified|Sichtbare Spieler|
|B32|10|Einheitliche Perspektive|View|PLAYER|api.md|Verified|Verlustsumme positiv|
|B33|10|README mit Beschreibung, Nutzung, Installation, Build, Autoren|Abgabe|README.md|Sichtprüfung|Partially Fulfilled|Namen fehlen|
|B34|10|Creative Commons optional|Lizenz|Keine Lizenz gesetzt|Teamentscheidung|Documented Deviation|Optional|
|B35|10|Git-Repository, Betreuer als Collaborator|Abgabe|Lokale Historie|CONTRIBUTING.md|Blocked|Kein Remote und keine bestätigte Kennung|
|B36|10|Letzter gültiger main-Commit vor Frist|Abgabe|Lokaler main|Checkliste|Blocked|Frist und Remote prüfen|
|B37|10|Abweichungen begründen und Beratung nutzen|Prozess|architecture.md, api.md|Rückfragen im Bericht|Partially Fulfilled|Keine Beratung vorgetäuscht|
|B38|10–11|Bewertung einschließlich Funktion und Präsentation|Bewertung|Bericht und Vortrag|report.md|Implemented|Kein Notenversprechen|

Zusätze aus dem Auftrag sind die konkrete Auswahl von Spring Data, JaCoCo und GitHub Actions, der Vorschlag für fünf Rollen, die Schlüssel für Wiederholungen und die konkrete Test- und Simulationsgröße. Die PDF nennt keine konkrete Frist und kein GitHub-Konto.
