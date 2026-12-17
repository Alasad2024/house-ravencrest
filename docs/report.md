# Projektbericht – House Ravencrest

Stand: 17.12.2026

## 1. Projektübersicht

House Ravencrest ist ein virtuelles Casino mit zwei
Spring-Boot-Microservices und getrennten PostgreSQL-Datenbanken.

Der Banking-Service verwendet die Vertical Slice Architecture.
Der Game-Service verwendet die Layered Architecture.

Die Kommunikation erfolgt über REST-Schnittstellen.

Das Projekt verwendet ausschließlich virtuelles Spielgeld.

## 2. Aktueller Projektstand

|Bereich|Ergebnis|
|---|---|
|Microservices|2|
|PostgreSQL-Datenbanken|2|
|Funktionsfähige Anwendungscontainer|4 von 4|
|Banking-Endpunkte|13|
|Game-Endpunkte|9|
|Manuell geprüfte Endpunkte|22 von 22|
|Automatisierte Tests|190 von 190 bestanden|
|Banking-Tests|74|
|Game-Tests|116|
|Fehlgeschlagene Tests|0|
|Zweigabdeckung Banking|100 %|
|Zweigabdeckung Game|100 %|
|Gewinnwahrscheinlichkeit|50 %|
|Hausvorteil|0,5 %|
|Auszahlungsquote|99,5 %|
|Simulierte Spielrunden|1.000.000|

## 3. Technische Verbesserungen

- Erfolgreicher Docker-Build beider Microservices
- Erfolgreicher Start aller vier Anwendungscontainer
- Korrektur der internen REST-Basisadressen
- Erweiterung der automatisierten Tests von 65 auf 190
- Ergänzung von Grenzwert- und Fehlerfalltests
- Separate Docker-Testumgebung
- Vollständige gemessene Zweigabdeckung
- Zentralisierung numerischer Spielregeln in SlotRules
- Aktualisierung der technischen Dokumentation

## 4. Bewertung anhand der Belegkriterien

|Kriterium|Maximale Punkte|Vorhandener Nachweis|Offene Prüfung|
|---|---:|---|---|
|SOLID|30|Getrennte Verantwortlichkeiten, Schnittstellen, Dependency Injection und zentrale Spielregeln|Abschließendes fachliches Review|
|Funktionen|30|22 Endpunkte, Spielabrechnung, Statistik und mathematischer Nachweis|Einzelne fachliche Auslegungen abstimmen|
|Architektur|15|Vertical Slice Architecture, Layered Architecture, getrennte Datenbanken und REST|Abschließende Bewertung der Architektur|
|Unit-Testing|15|190 bestandene Tests und 100 % Zweigabdeckung|Durchgängiges TDD und vollständige Pfadabdeckung nicht nachgewiesen|
|Lauffähigkeit|10|Erfolgreicher Docker-Build und vier gesunde Container|Wiederholung aus frischem Repository-Klon|
|Präsentation|10|Präsentationskonzept und Live-Demo vorbereitet|Gemeinsame Probe und tatsächliche Präsentation|
|Gesamt|110|Technische Nachweise vorhanden|Keine verbindliche Notenprognose|

## 5. Bekannte technische Einschränkungen

- Keine vollständige Pfadabdeckung nachgewiesen.
- Durchgängiges TDD nicht vollständig nachgewiesen.
- Keine automatische Wiederherstellung aller offenen Spielrunden.
- Keine umfassenden Lasttests.
- Keine gemeinsame atomare Transaktion über beide Datenbanken.
- Keine Authentifizierung oder Rechteverwaltung.
- Vollständiger HTTP-Systemtest nach den letzten Änderungen
  noch nicht erneut ausgeführt.

## 6. Fachliche Rückfragen

Folgende Entscheidungen sind abschließend abzustimmen:

1. Beschränkung auf ganze Spieleinsätze zwischen 1 und 1.000.000.
2. Einheitliche Verwendung des Feldnamens firstName.
3. Schutz automatisch erzeugter Spielbuchungen.
4. Logisches Löschen von Benutzern und Spielrunden.
5. Statistische Auswertung ausschließlich sichtbarer Spielrunden.
6. Testklassenzuordnung für Interfaces und eingebettete Typen.

## 7. Dokumentation

- [Projektbeschreibung und Startanleitung](../README.md)
- [Anforderungsmatrix](requirements.md)
- [Architektur](architecture.md)
- [Designprinzipien](solid.md)
- [API-Handbuch](api.md)
- [Testdokumentation](testing.md)
- [Mathematischer Nachweis](mathematics.md)
- [Präsentationskonzept](presentation.md)
- [Lernpfad](lernen.md)
- [Zusammenarbeit](../CONTRIBUTING.md)

## 8. Freigabestatus

Der aktuelle Projektstand wurde lokal gebaut,
ausgeführt und getestet.

Die Veröffentlichung im privaten GitHub-Repository,
die Abstimmung mit der Gruppe, die Dokumentation
der tatsächlichen Beiträge und die endgültige
Abgabefreigabe stehen noch aus.

Die Herkunft übernommener Bestandteile und erforderliche
Nachweise sind entsprechend den Hochschulvorgaben
wahrheitsgemäß zu dokumentieren.

Eine endgültige Gruppenabgabe wird erst nach
gemeinsamer Prüfung und Freigabe erstellt.
