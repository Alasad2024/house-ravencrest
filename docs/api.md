# API-Handbuch – House Ravencrest

Bank (1–13) unter `http://localhost:8080/casino/bank/api`, Spiel (14–22) unter `http://localhost:8081/casino/slots/api`. Die Beispiele sind unabhängige Beispielzustände. Beim Ausprobieren erzeugte IDs einsetzen. Zahlen im JSON verwenden den Dezimalpunkt. GET und DELETE brauchen keinen Body. Für POST und PUT gilt Content-Type application/json.

|Nr.|Methode und Pfad|Funktion|Status|
|---|---|---|---|
|1|`GET /user/{id}`|Aktiven Nutzer lesen|200 404|
|2|`GET /user/{id}/balance`|Summe aller Buchungen|200 404 503|
|3|`GET /users`|Aktive Nutzer|200|
|4|`POST /user`|Konto mit Saldo null anlegen|201 400|
|5|`PUT /user/{user_id}`|Namen ersetzen|200 400 404|
|6|`DELETE /user/{user_id}`|Konto schließen|200 404|
|7|`GET /transaction/{transaction_id}`|Buchung lesen|200 404|
|8|`GET /transactions`|Alle Buchungen, optional nach Konto|200|
|9|`GET /transactions/party/{invoicing_party}`|Nach Buchungspartner filtern|200|
|10|`GET /transactions/user/{id}`|Buchungen eines aktiven Kontos|200 404 503|
|11|`POST /transaction/user/{user_id}`|Einzahlung, Abbuchung oder Spielabrechnung|201 400 404 503|
|12|`PUT /transaction/{transaction_id}`|Manuelle Buchung ersetzen|200 400 404 503|
|13|`DELETE /transaction/{transaction_id}`|Manuelle Buchung entfernen|200 400 404 503|
|14|`POST /play`|Eine Runde spielen, bei Wiederholung dieselbe UUID im Header verwenden|200 400 404 503|
|15|`GET /game/{game_id}`|Runde lesen|200 404|
|16|`GET /games`|Alle sichtbaren Runden|200|
|17|`GET /games/user/{user_id}`|Sichtbare Runden einer ID|200|
|18|`DELETE /game/{game_id}`|Runde aus Historie und Statistik entfernen, Saldo bleibt|200 404|
|19|`GET /info/rules`|Spielregeln und Risiko|200|
|20|`GET /info/chances`|Wahrscheinlichkeiten und Quoten als Dezimalzahlen|200|
|21|`GET /stats`|Alle sichtbaren Runden aus Spielersicht|200|
|22|`GET /stats/user/{user_id}`|Statistik eines aktiven Spielers|200 404 503|

## Eingaben und Sonderfälle

* Namen enthalten 1–80 Zeichen ohne Steuerzeichen und dürfen nicht nur aus Leerraum bestehen. Äußerer Leerraum wird entfernt. Startsaldo 0. Die erste Gutschrift erfolgt über Nr. 11.
* Pfadparameter sind erzeugte ganzzahlige IDs, außer beim Partner. Unbekannte Einzelobjekte liefern 404. Nutzerhistorie im Spiel liefert bei unbekannter ID eine leere Liste. Persönliche Statistik prüft ein aktives Konto. Die Bank prüft bei Buchungen positive Nutzer-IDs.
* Partner sind exakt bank und slots. Unbekannter Filter ergibt eine leere Liste. Buchungsbeträge dürfen positiv oder negativ sein, höchstens zwei werttragende Nachkommastellen, Betrag größer 0 und höchstens eine Milliarde im Absolutwert. Beim Verschieben wird die alte Wirkung entfernt und die neue angewendet. Keine Seite darf negativ werden.
* Nr. 8 akzeptiert optional ?owner=1. Nr. 11 kann intern zum Beispiel `{"invoicingParty":"slots","amount":-10,"roundKey":"8df040a1-88eb-4029-a44f-eef096bc84f3","payout":19.90}` empfangen. Die Antwort bezeichnet die Belastung. Beide Zeilen stehen in der Liste. Für manuelle Buchungen beide Zusatzfelder weglassen.
* Nr. 14 akzeptiert optional den Kopf `Idempotency-Key: 8df040a1-88eb-4029-a44f-eef096bc84f3`. Für jede neue Runde einen neuen Schlüssel erzeugen. Gleiche ID und gleicher Einsatz mit demselben Schlüssel wiederholen das Ergebnis. Andere Daten zum Schlüssel ergeben 400, ausgeblendete Runde 404. Ohne Schlüssel ist jeder Aufruf neu. Auch wiederholte manuelle POSTs erzeugen eigene Einträge.
* Statistik aus Spielersicht. players zählt unterschiedliche IDs mit mindestens einer sichtbaren abgeschlossenen Runde. winSum enthält ausschließlich positive Nettogewinne. lossSum ist die positive Summe verlorener Einsätze. netProfit = winSum − lossSum. Ohne Runden sind alle Summen und Zähler null im mathematischen Sinn (0). Global ist userId leer (JSON null).
* 400 bedeutet beispielsweise ungültiger Betrag, unzulässige Änderung oder fehlende Deckung. 404 bedeutet fehlender Datensatz. 503 bedeutet fehlende oder unplausible Bankantwort. Beispiel `{"error":"Guthaben reicht nicht aus"}`. Unerwartete Datenbankfehler können 500 auslösen. Bei unklarer Abrechnung keinen neuen Schlüssel verwenden.
* Auf S. 3 steht einmal firstNamee. Hier gilt durchgehend firstName. Die Schrägstriche sind als normale HTTP-Pfade umgesetzt. S. 8 bezeichnet die zweite Basis einmal als Banking-Service. Port 8081 und der Abschnittstitel sprechen für den Spielservice. Die unterschiedlichen Platzhalternamen id und user_id bezeichnen denselben Zahlentyp.

## Einzelbeispiele

### 1 · Aktiven Nutzer lesen

`GET /user/1`

Antwort 200

```json
{
  "userId": 1,
  "firstName": "Ada",
  "lastName": "Lovelace"
}
```

### 2 · Summe aller Buchungen

`GET /user/1/balance`

Antwort 200

```json
{
  "userId": 1,
  "firstName": "Ada",
  "lastName": "Lovelace",
  "currentBalance": 100
}
```

### 3 · Aktive Nutzer

`GET /users`

Antwort 200

```json
[
  {
    "userId": 1,
    "firstName": "Ada",
    "lastName": "Lovelace"
  }
]
```

### 4 · Konto mit Saldo null anlegen

`POST /user`

Anfrage

```json
{"firstName": "Ada", "lastName": "Lovelace"}
```

Antwort 201

```json
{
  "userId": 1,
  "firstName": "Ada",
  "lastName": "Lovelace"
}
```

### 5 · Namen ersetzen

`PUT /user/1`

Anfrage

```json
{"firstName": "Ada", "lastName": "Lovelace"}
```

Antwort 200

```json
{
  "userId": 1,
  "firstName": "Ada",
  "lastName": "Lovelace"
}
```

### 6 · Konto schließen

`DELETE /user/1`

Antwort 200

```json
{
  "firstName": "Ada",
  "lastName": "Lovelace"
}
```

### 7 · Buchung lesen

`GET /transaction/1`

Antwort 200

```json
{
  "transactionId": 1,
  "userId": 1,
  "invoicingParty": "bank",
  "amount": 100
}
```

### 8 · Alle Buchungen, optional nach Konto

`GET /transactions`

Antwort 200

```json
[
  {
    "transactionId": 1,
    "userId": 1,
    "invoicingParty": "bank",
    "amount": 100
  }
]
```

### 9 · Nach Buchungspartner filtern

`GET /transactions/party/bank`

Antwort 200

```json
[
  {
    "transactionId": 1,
    "userId": 1,
    "invoicingParty": "bank",
    "amount": 100
  }
]
```

### 10 · Buchungen eines aktiven Kontos

`GET /transactions/user/1`

Antwort 200

```json
[
  {
    "transactionId": 1,
    "userId": 1,
    "invoicingParty": "bank",
    "amount": 100
  }
]
```

### 11 · Einzahlung, Abbuchung oder Spielabrechnung

`POST /transaction/user/1`

Anfrage

```json
{"invoicingParty": "bank", "amount": 100}
```

Antwort 201

```json
{
  "transactionId": 1,
  "userId": 1,
  "invoicingParty": "bank",
  "amount": 100
}
```

### 12 · Manuelle Buchung ersetzen

`PUT /transaction/1`

Anfrage

```json
{"userId": 1, "invoicingParty": "bank", "amount": 100}
```

Antwort 200

```json
{
  "transactionId": 1,
  "userId": 1,
  "invoicingParty": "bank",
  "amount": 100
}
```

### 13 · Manuelle Buchung entfernen

`DELETE /transaction/1`

Antwort 200

```json
{
  "userId": 1,
  "invoicingParty": "bank",
  "amount": 100
}
```

### 14 · Eine Runde spielen, bei Wiederholung dieselbe UUID im Header verwenden

`POST /play`

Anfrage

```json
{"userId": 1, "stake": 10}
```

Antwort 200

```json
{
  "gameId": 1,
  "userId": 1,
  "stake": 10,
  "multiplier": 1.99,
  "payout": 19.9,
  "reels": "101",
  "result": "WIN",
  "netProfit": 9.9,
  "requestKey": "8df040a1-88eb-4029-a44f-eef096bc84f3"
}
```

### 15 · Runde lesen

`GET /game/1`

Antwort 200

```json
{
  "gameId": 1,
  "userId": 1,
  "stake": 10,
  "multiplier": 1.99,
  "payout": 19.9,
  "reels": "101",
  "result": "WIN",
  "netProfit": 9.9,
  "requestKey": "8df040a1-88eb-4029-a44f-eef096bc84f3"
}
```

### 16 · Alle sichtbaren Runden

`GET /games`

Antwort 200

```json
[
  {
    "gameId": 1,
    "userId": 1,
    "stake": 10,
    "multiplier": 1.99,
    "payout": 19.9,
    "reels": "101",
    "result": "WIN",
    "netProfit": 9.9,
    "requestKey": "8df040a1-88eb-4029-a44f-eef096bc84f3"
  }
]
```

### 17 · Sichtbare Runden einer ID

`GET /games/user/1`

Antwort 200

```json
[
  {
    "gameId": 1,
    "userId": 1,
    "stake": 10,
    "multiplier": 1.99,
    "payout": 19.9,
    "reels": "101",
    "result": "WIN",
    "netProfit": 9.9,
    "requestKey": "8df040a1-88eb-4029-a44f-eef096bc84f3"
  }
]
```

### 18 · Runde aus Historie und Statistik entfernen, Saldo bleibt

`DELETE /game/1`

Antwort 200

```json
{
  "gameId": 1,
  "userId": 1,
  "stake": 10,
  "multiplier": 1.99,
  "payout": 19.9,
  "reels": "101",
  "result": "WIN",
  "netProfit": 9.9,
  "requestKey": "8df040a1-88eb-4029-a44f-eef096bc84f3"
}
```

### 19 · Spielregeln und Risiko

`GET /info/rules`

Antwort 200

```json
{
  "symbols": "Drei unabhängige Walzen mit je 0 oder 1, gleich wahrscheinlich",
  "win": "Mindestens zwei Einsen",
  "stake": "1 bis 1000000 ganze Spielgeldeinheiten, höchstens das Guthaben",
  "payout": "Gewinn 1,99 × Einsatz inklusive Einsatz, sonst 0",
  "risk": "Im Mittel gehen 0,5 % des Einsatzes verloren."
}
```

### 20 · Wahrscheinlichkeiten und Quoten als Dezimalzahlen

`GET /info/chances`

Antwort 200

```json
{
  "winProbability": 0.5,
  "lossProbability": 0.5,
  "winMultiplier": 1.99,
  "lossMultiplier": 0,
  "returnToPlayer": 0.995,
  "houseEdge": 0.005,
  "expectedNetPerUnit": -0.005
}
```

### 21 · Alle sichtbaren Runden aus Spielersicht

`GET /stats`

Antwort 200

```json
{
  "userId": null,
  "players": 1,
  "rounds": 1,
  "wins": 1,
  "losses": 0,
  "winSum": 9.9,
  "lossSum": 0,
  "netProfit": 9.9,
  "perspective": "PLAYER"
}
```

### 22 · Statistik eines aktiven Spielers

`GET /stats/user/1`

Antwort 200

```json
{
  "userId": 1,
  "players": 1,
  "rounds": 1,
  "wins": 1,
  "losses": 0,
  "winSum": 9.9,
  "lossSum": 0,
  "netProfit": 9.9,
  "perspective": "PLAYER"
}
```

## Aktueller Prüfstand

Stand: 17.12.2026

Alle 22 REST-Endpunkte wurden manuell über Swagger geprüft.

- Banking-Service: 13 Endpunkte
- Game-Service: 9 Endpunkte
- Swagger Banking: http://localhost:8080/swagger-ui/index.html
- Swagger Game: http://localhost:8081/swagger-ui/index.html

Nach der Zentralisierung der numerischen Spielregeln
wurden die Endpunkte /info/rules und /info/chances
erneut erfolgreich mit HTTP 200 geprüft.

Die Schnittstellen und ihre Antwortformate blieben unverändert.

Ein vollständiger erneuter manueller Durchlauf aller
22 Endpunkte nach den letzten Änderungen steht noch aus.

Weitere Prüfergebnisse: [testing.md](testing.md).
