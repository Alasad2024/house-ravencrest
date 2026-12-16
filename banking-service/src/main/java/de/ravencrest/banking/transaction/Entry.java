package de.ravencrest.banking.transaction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "entries")
public class Entry {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long userId;
  private String party;

  @Column(precision = 20, scale = 2)
  private BigDecimal amount;

  private UUID roundKey;

  protected Entry() {}

  public Entry(Long user, String party, BigDecimal amount) {
    change(user, party, amount);
  }

  public static Entry forRound(Long user, BigDecimal amount, UUID key) {
    var entry = new Entry(user, "slots", amount);
    entry.roundKey = Objects.requireNonNull(key);
    return entry;
  }

  public void change(Long user, String party, BigDecimal amount) {
    if (roundKey != null
        || user == null
        || user <= 0
        || !("slots".equals(party) || "bank".equals(party))
        || amount == null
        || amount.signum() == 0
        || amount.abs().compareTo(BigDecimal.valueOf(1000000000)) > 0
        || amount.stripTrailingZeros().scale() > 2)
      throw new IllegalArgumentException("Ungültige Buchung oder geschützte Spielbuchung");
    this.userId = user;
    this.party = party;
    this.amount = amount.setScale(2);
  }

  public boolean protectedEntry() {
    return roundKey != null;
  }

  public Long id() {
    return id;
  }

  public Long userId() {
    return userId;
  }

  public String party() {
    return party;
  }

  public BigDecimal amount() {
    return amount;
  }
}
