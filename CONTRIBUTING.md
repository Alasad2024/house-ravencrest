# Zusammenarbeit und Übergabe

Dieses Referenzprojekt wurde lokal mit Git durch Codex erstellt. Die Historie zeigt aufeinanderfolgende Arbeitszweige. Es gab keine fünf parallelen Entwickler, externen Reviews oder Einladungen. Die vorgeschlagenen Termine sind Planungswerte.

## Einmalige Übernahme

Im entpackten Ordner liegen direkt verwendbare Dateien. Zusätzlich liegt **neben** diesem Ordner house-ravencrest.bundle mit der Git-Historie. In PowerShell im übergeordneten Ordner mit installiertem Git ausführen.

```powershell
git clone -b main .\house-ravencrest.bundle ravencrest-mit-historie
cd ravencrest-mit-historie
git log --oneline --graph --all
git remote -v
git remote rename origin referenz
```

**Bei vorhandenem Gruppenrepository** dieses separat klonen. Zuerst README, Branches, Issues und offene Pull Requests prüfen. Einen Arbeitszweig im Gruppenprojekt anlegen. Nur abgestimmte Dateien aus der Referenz übernehmen, integrieren, testen, KI-Anteil kenntlich machen und als Pull Request vorlegen. Keinen vorhandenen main überschreiben.

**Nur bei beschlossener Neuanlage** auf GitHub ein leeres privates Repository ohne README, Lizenz oder .gitignore erstellen. Die HTTPS-Adresse aus dem Repository kopieren. Nach Freigabe für den Upload im Klon mit Historie ausführen.

```powershell
$adresse = Read-Host "HTTPS-Adresse des leeren privaten Repositories"
git remote add origin $adresse
git remote -v
git ls-remote origin
git push -u origin main
```

Sobald git ls-remote bereits fremde Branches zeigt, stattdessen den Ablauf für ein vorhandenes Projekt verwenden. Anmeldung über den Git-Anmeldedialog. Keine Tokens in URLs oder Dateien eintragen. Das Archiv selbst und das Bundle gehören nicht ins Repository.

## Tagesablauf

main ist der stabile Abgabestand. Kurze Zweige direkt von main vermeiden einen zweiten dauerhaften Integrationsstand develop. Für Funktionen feature/…, für Fehler fix/…, Dokumentation docs/…, Prüfungen test/…. Für jede Aufgabe ein Issue (Aufgabenkarte) mit Ziel und Beispiel anlegen und eine verantwortliche Person auswählen.

```powershell
git switch main
git pull --ff-only origin main
git switch -c test/balance-limits
git status
git add banking-service/src/test
git diff --cached
git commit -m "test: cover balance limits"
git push -u origin test/balance-limits
```

Nur tatsächlich bearbeitete Dateien aufnehmen. Auf GitHub einen Pull Request (Änderungsvorschlag) gegen main öffnen und die Vorlage ausfüllen. Eine zweite Person prüft Code, Fehlerpfade und Testbelege. Bei Konflikten auf dem eigenen Zweig `git fetch origin`, dann `git merge origin/main`. Konfliktstellen gemeinsam auflösen, erneut testen, geänderte Dateien einzeln aufnehmen und den Merge abschließen. Nach Freigabe über GitHub zusammenführen. main gegen erzwungene Pushes und Löschung schützen. Wenn der Tarif es zulässt, Pull Request, eine Zustimmung und den erfolgreichen Job verify verlangen. GitHub Actions führt auf Push und Pull Request Builds, Standardtests, Docker und Systemtest aus. Die separaten Datenbanktests stehen im Testhandbuch.

## Vorschlag für fünf Personen

|Rolle|Eigene Arbeit samt Tests und Dokumentation|Abstimmung|
|---|---|---|
|1|Benutzer, Saldo, Namensgrenzen|Mit 2 die HTTP-Views festlegen|
|2|Buchungen, Datenbanksperren, Übertragungen|Mit 4 die Abrechnung prüfen|
|3|Spielmodell, Beweis, Simulation|Mit 4 Ergebnisfelder einfrieren|
|4|Spiel-API, Bankclient, Statistiken|Bis zur Integration mit simulierten Antworten arbeiten|
|5|Compose, automatisierte Prüfungen und Demo|Mit allen die echten Dienste verbinden|

Prüfkreis 1 → 2 → 3 → 4 → 5 → 1. Zweimal pro Woche kurz Hindernisse besprechen, wöchentlich gemeinsam aus einem frischen Klon starten. Drei mögliche Zwischenstände in der Übung mit Herrn Korobov abstimmen und erhaltenes Feedback in Issues festhalten.

## Meilensteine und übernehmbare Issues

|Nr. und Zieltermin|Bereich und Titel|Rolle|Nach|Abnahmekriterium|
|---|---|---:|---|---|
|01 · 20.12.|Architektur und API abstimmen|alle|–|Spiel, Namen, Löschregeln, KI-Regeln und 22 Pfade bestätigt|
|02 · 03.01.|Banking User|1|01|Anlegen, Ändern, Schließen und 404 einschließlich leeren Saldo vorführen|
|03 · 03.01.|Banking Transaction|2|01|Partnerfilter, gültige und ungültige Umbuchung, Deckung und Löschung geprüft|
|04 · 03.01.|Mathematik und Slots|3|01|Alle acht Ergebnisse per Test und Erwartungswert von Hand reproduziert|
|05 · 03.01.|Spiel-API und Statistik|4|01|Leere Statistik und zwei Nutzer mit Mock-Bank vorgeführt|
|06 · 03.01.|Docker und CI|5|01|Frischer Klon startet mit nur Docker, vier gesunde Container, zwei UIs|
|07 · 10.01.|Datenbank und HTTP-Slices|1, 2|02, 03|Kontoschluss gegen Buchung getestet, keine direkten Importe|
|08 · 17.01.|Abrechnung integrieren|2, 4|03–05|Gleicher Schlüssel zahlt einmal, abweichender Einsatz scheitert|
|09 · 17.01.|Swagger-Verträge prüfen|1, 5|06–08|Alle 22 Operationen aus dem Browser aufrufbar|
|10 · 24.01.|Fehlerfall nach Bank-Commit|2, 4|08|Antwort gezielt unterbrechen und identischen Schlüssel erfolgreich wiederholen|
|11 · 24.01.|Testlücken schließen|alle|07–10|Offene Zweige prüfen, Testklassenzuordnung mit Dozent geklärt|
|12 · 31.01.|Dokumentation und Diagramme|3, 5|11|Beispielwerte reproduzierbar, README und Autoren korrekt|
|13 · 07.02.|Generalprobe und Qualität|alle|12|Jedes Mitglied erläutert einen Pfad, Demo aus frischem Klon|
|14 · 10.02.|Abgabestand sichern|alle|13|Betreuerzugang bestätigt, Remote-main geprüft, Frist verifiziert|

Ein Issue ist fertig, wenn Akzeptanzbeispiel und Fehlerfall geprüft sind, zuständige Tests grün sind, Schnittstellen und Dokumentation übereinstimmen, der KI-Anteil nachvollziehbar ist und die Änderung nach fremdem Review auf main liegt.

## Abgabe-Checkliste

- [ ] Offizielle Frist mit Uhrzeit und Zeitzone prüfen. 13.02.2027 ist vorläufig.
- [ ] Namen und tatsächliche Beiträge ergänzen. Hochschulregeln für KI und Quellen klären. Keine erfundenen Tätigkeiten.
- [ ] Die bestätigte GitHub-Kennung des Betreuers erfragen. Mit Repository-Administration unter Settings → Collaborators bzw. Manage access → Add people den richtigen Account einladen. Annahme und Zugriff vor Frist prüfen.
- [ ] Drei Zwischenstände und Feedback dokumentieren. Alle Pflicht-Issues und Konflikte lösen.
- [ ] Beide Maven-Läufe, Docker-Neubau, Systemtest, Swagger und Demo aus frischem Klon wiederholen.
- [ ] Keine echten Daten, Geheimnisse oder lokalen Buildprodukte im Repository. Lizenz gemeinsam entscheiden. Creative Commons ist laut PDF optional. Für Dokumentation kommt etwa CC BY 4.0 zur Prüfung infrage.
- [ ] Alle vorgesehenen Änderungen vor Frist in main. Mit `git fetch origin`, `git rev-parse origin/main` und GitHub die letzte gültige Revision kontrollieren.
- [ ] Optional nach Teamfreigabe `git tag -a beleg-ws26-27 origin/main -m "Geprüfter Belegstand"` und `git push origin beleg-ws26-27`. Maßgeblich bleibt der letzte gültige Commit auf main vor Frist.
