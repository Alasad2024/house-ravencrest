package de.ravencrest.game.controller;

import de.ravencrest.game.model.Round;
import de.ravencrest.game.model.SlotRules;
import de.ravencrest.game.service.HistoryService;
import de.ravencrest.game.service.PlayService;
import de.ravencrest.game.service.Statistics;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/casino/slots/api")
public class GameController {
  private final PlayService play;
  private final HistoryService history;

  public GameController(PlayService play, HistoryService history) {
    this.play = play;
    this.history = history;
  }

  public record Bet(
      @NotNull @Positive @Schema(example = "1") Long userId,
      @NotNull @Positive @Schema(example = "10") BigDecimal stake) {}

  public record Result(
      Long gameId,
      Long userId,
      BigDecimal stake,
      BigDecimal multiplier,
      BigDecimal payout,
      String reels,
      String result,
      BigDecimal netProfit,
      UUID requestKey) {
    static Result of(Round r) {
      return new Result(
          r.id(),
          r.userId(),
          r.stake(),
          r.multiplier(),
          r.payout(),
          r.reels(),
          r.won() ? "WIN" : "LOSS",
          r.profit(),
          r.key());
    }
  }

  public record Rules(String symbols, String win, String stake, String payout, String risk) {}

  public record Chances(
      BigDecimal winProbability,
      BigDecimal lossProbability,
      BigDecimal winMultiplier,
      BigDecimal lossMultiplier,
      BigDecimal returnToPlayer,
      BigDecimal houseEdge,
      BigDecimal expectedNetPerUnit) {}

  @Operation(summary = "Eine Runde spielen, bei Wiederholung dieselbe UUID im Header verwenden")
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
  @PostMapping("/play")
  public Result play(
      @Valid @RequestBody Bet bet,
      @RequestHeader(name = "Idempotency-Key", required = false) UUID key) {
    return Result.of(play.play(bet.userId(), bet.stake(), key));
  }

  @Operation(summary = "Runde lesen")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "404",
      description = "Datensatz fehlt",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @GetMapping("/game/{game_id}")
  public Result get(@PathVariable("game_id") Long id) {
    return Result.of(history.get(id));
  }

  @Operation(summary = "Alle sichtbaren Runden")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @GetMapping("/games")
  public List<Result> all() {
    return history.games(null).stream().map(Result::of).toList();
  }

  @Operation(summary = "Sichtbare Runden einer ID")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @GetMapping("/games/user/{user_id}")
  public List<Result> user(@PathVariable("user_id") Long id) {
    return history.games(id).stream().map(Result::of).toList();
  }

  @Operation(summary = "Runde aus Historie und Statistik entfernen, Saldo bleibt")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "404",
      description = "Datensatz fehlt",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @DeleteMapping("/game/{game_id}")
  public Result delete(@PathVariable("game_id") Long id) {
    return Result.of(history.delete(id));
  }

  @Operation(summary = "Spielregeln und Risiko")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @GetMapping("/info/rules")
  public Rules rules() {
    return new Rules(
        "Drei unabhängige Walzen mit je 0 oder 1, gleich wahrscheinlich",
        "Mindestens zwei Einsen",
        "1 bis " + SlotRules.MAX_STAKE.toPlainString()
            + " ganze Spielgeldeinheiten, höchstens das Guthaben",
        "Gewinn " + SlotRules.WIN_MULTIPLIER.toPlainString().replace('.', ',')
            + " × Einsatz inklusive Einsatz, sonst 0",
        "Im Mittel gehen "
            + SlotRules.HOUSE_EDGE.movePointRight(2).stripTrailingZeros()
                .toPlainString().replace('.', ',')
            + " % des Einsatzes verloren.");
  }

  @Operation(summary = "Wahrscheinlichkeiten und Quoten als Dezimalzahlen")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @GetMapping("/info/chances")
  public Chances chances() {
    return new Chances(
        SlotRules.WIN_PROBABILITY.stripTrailingZeros(),
        BigDecimal.ONE.subtract(SlotRules.WIN_PROBABILITY).stripTrailingZeros(),
        SlotRules.WIN_MULTIPLIER,
        BigDecimal.ZERO,
        SlotRules.WIN_PROBABILITY.multiply(SlotRules.WIN_MULTIPLIER)
            .stripTrailingZeros(),
        SlotRules.HOUSE_EDGE,
        SlotRules.HOUSE_EDGE.negate());
  }

  @Operation(summary = "Alle sichtbaren Runden aus Spielersicht")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @GetMapping("/stats")
  public Statistics stats() {
    return history.stats(null);
  }

  @Operation(summary = "Statistik eines aktiven Spielers")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "404",
      description = "Datensatz fehlt",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @ApiResponse(
      responseCode = "503",
      description = "Bank nicht erreichbar",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @GetMapping("/stats/user/{user_id}")
  public Statistics statsFor(@PathVariable("user_id") Long id) {
    return history.stats(id);
  }
}