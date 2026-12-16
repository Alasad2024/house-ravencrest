package de.ravencrest.banking.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/casino/bank/api")
public class UserController {
  private final UserHandler users;
  private final BalanceHandler balances;

  public UserController(UserHandler users, BalanceHandler balances) {
    this.users = users;
    this.balances = balances;
  }

  public record Name(
      @Schema(example = "Ada") String firstName, @Schema(example = "Lovelace") String lastName) {}

  public record User(Long userId, String firstName, String lastName) {
    static User of(Player player) {
      return new User(player.id(), player.firstName(), player.lastName());
    }
  }

  public record Balance(
      Long userId, String firstName, String lastName, BigDecimal currentBalance) {}

  @Operation(summary = "Aktiven Nutzer lesen")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "404",
      description = "Datensatz fehlt",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @GetMapping("/user/{id}")
  public User get(@PathVariable Long id) {
    return User.of(users.get(id));
  }

  @Operation(summary = "Summe aller Buchungen")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "404",
      description = "Datensatz fehlt",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @ApiResponse(
      responseCode = "503",
      description = "Bank nicht erreichbar",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @GetMapping("/user/{id}/balance")
  public Balance balance(@PathVariable Long id) {
    var p = users.get(id);
    return new Balance(id, p.firstName(), p.lastName(), balances.total(id));
  }

  @Operation(summary = "Aktive Nutzer")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @GetMapping("/users")
  public List<User> all() {
    return users.all().stream().map(User::of).toList();
  }

  @Operation(summary = "Konto mit Saldo null anlegen")
  @ApiResponse(responseCode = "201", description = "Angelegt", useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "400",
      description = "Eingabe oder Guthaben ungültig",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @ResponseStatus(HttpStatus.CREATED)
  @PostMapping("/user")
  public User create(@RequestBody Name body) {
    return User.of(users.create(body.firstName(), body.lastName()));
  }

  @Operation(summary = "Namen ersetzen")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "400",
      description = "Eingabe oder Guthaben ungültig",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @ApiResponse(
      responseCode = "404",
      description = "Datensatz fehlt",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @PutMapping("/user/{user_id}")
  public User update(@PathVariable("user_id") Long id, @RequestBody Name body) {
    return User.of(users.update(id, body.firstName(), body.lastName()));
  }

  @Operation(summary = "Konto schließen")
  @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "404",
      description = "Datensatz fehlt",
      content = @io.swagger.v3.oas.annotations.media.Content)
  @DeleteMapping("/user/{user_id}")
  public Name delete(@PathVariable("user_id") Long id) {
    var p = users.delete(id);
    return new Name(p.firstName(), p.lastName());
  }
}
