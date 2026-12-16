package de.ravencrest.banking.transaction;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/casino/bank/api")
public class TransactionController {
  private final HistoryHandler history;
  private final BookingHandler bookings;

  public TransactionController(HistoryHandler history, BookingHandler bookings) {
    this.history = history;
    this.bookings = bookings;
  }

  @Schema(example = "{\"invoicingParty\":\"bank\",\"amount\":100.00}")
  public record Booking(
      String invoicingParty,
      BigDecimal amount,
      @Schema(description = "Nur für Spielabrechnung") UUID roundKey,
      @Schema(description = "Nur gemeinsam mit roundKey") BigDecimal payout) {}

  public record Change(
      @Schema(example = "bank") String invoicingParty,
      @Schema(example = "1") Long userId,
      @Schema(example = "120.00") BigDecimal amount) {}

  public record Transaction(
      Long transactionId, String invoicingParty, Long userId, BigDecimal amount) {
    static Transaction of(Entry entry) {
      return new Transaction(entry.id(), entry.party(), entry.userId(), entry.amount());
    }
  }

  @Operation(summary = "Buchung lesen")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "404",
      description = "Datensatz fehlt",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @GetMapping("/transaction/{transaction_id}")
  public Transaction get(@PathVariable("transaction_id") Long id) {
    return Transaction.of(history.get(id));
  }

  @Operation(summary = "Alle Buchungen, optional nach Konto")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @GetMapping("/transactions")
  public List<Transaction> all(@RequestParam(required = false) Long owner) {
    return history.all(owner).stream().map(Transaction::of).toList();
  }

  @Operation(summary = "Nach Buchungspartner filtern")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @GetMapping("/transactions/party/{invoicing_party}")
  public List<Transaction> party(@PathVariable("invoicing_party") String party) {
    return history.byParty(party).stream().map(Transaction::of).toList();
  }

  @Operation(summary = "Buchungen eines aktiven Kontos")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "404",
      description = "Datensatz fehlt",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @ApiResponse(
      responseCode = "503",
      description = "Bank nicht erreichbar",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @GetMapping("/transactions/user/{id}")
  public List<Transaction> user(@PathVariable Long id) {
    return history.byUser(id).stream().map(Transaction::of).toList();
  }

  @Operation(summary = "Einzahlung, Abbuchung oder Spielabrechnung")
  @ApiResponse(responseCode = "201", description = "Angelegt", useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "400",
      description = "Eingabe oder Guthaben ungültig",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @ApiResponse(
      responseCode = "404",
      description = "Datensatz fehlt",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @ApiResponse(
      responseCode = "503",
      description = "Bank nicht erreichbar",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @ResponseStatus(HttpStatus.CREATED)
  @PostMapping("/transaction/user/{user_id}")
  public Transaction create(@PathVariable("user_id") Long id, @RequestBody Booking body) {
    return Transaction.of(
        bookings.book(id, body.invoicingParty(), body.amount(), body.roundKey(), body.payout()));
  }

  @Operation(summary = "Manuelle Buchung ersetzen")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "400",
      description = "Eingabe oder Guthaben ungültig",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @ApiResponse(
      responseCode = "404",
      description = "Datensatz fehlt",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @ApiResponse(
      responseCode = "503",
      description = "Bank nicht erreichbar",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @PutMapping("/transaction/{transaction_id}")
  public Transaction update(@PathVariable("transaction_id") Long id, @RequestBody Change body) {
    return Transaction.of(bookings.update(id, body.userId(), body.invoicingParty(), body.amount()));
  }

  @Operation(summary = "Manuelle Buchung entfernen")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "400",
      description = "Eingabe oder Guthaben ungültig",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @ApiResponse(
      responseCode = "404",
      description = "Datensatz fehlt",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @ApiResponse(
      responseCode = "503",
      description = "Bank nicht erreichbar",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @DeleteMapping("/transaction/{transaction_id}")
  public Change delete(@PathVariable("transaction_id") Long id) {
    var row = bookings.delete(id);
    return new Change(row.party(), row.userId(), row.amount());
  }
}
