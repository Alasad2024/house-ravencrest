package de.ravencrest.game.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "rounds")
public class Round {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(precision = 20, scale = 2)
    private BigDecimal stake;

    private int stop;
    private UUID requestKey;
    private boolean settled;
    private boolean hidden;

    protected Round() {
    }

    public Round(Long userId, BigDecimal stake, int stop, UUID key) {
        validate(userId, stake);

        if (stop < 0 || stop > 7 || key == null)
            throw new IllegalArgumentException(
                    "Ungültiger Stopp oder Schlüssel");

        this.userId = userId;
        this.stake = stake.setScale(2);
        this.stop = stop;
        this.requestKey = key;
    }

    public Long id() {
        return id;
    }

    public Long userId() {
        return userId;
    }

    public UUID key() {
        return requestKey;
    }

    public BigDecimal stake() {
        return stake;
    }

    public boolean won() {
        return Integer.bitCount(stop) >= 2;
    }

    public String reels() {
        return Integer.toBinaryString(8 + stop).substring(1);
    }

    public BigDecimal multiplier() {
        return won()
                ? SlotRules.WIN_MULTIPLIER
                : BigDecimal.ZERO;
    }

    public BigDecimal payout() {
        return stake.multiply(multiplier()).setScale(2);
    }

    public BigDecimal profit() {
        return payout().subtract(stake);
    }

    public boolean settled() {
        return settled;
    }

    public void settle() {
        settled = true;
    }

    public boolean hidden() {
        return hidden;
    }

    public void hide() {
        if (!settled)
            throw new IllegalStateException();

        hidden = true;
    }

    public static void validate(Long userId, BigDecimal stake) {
        if (userId == null
                || userId <= 0
                || stake == null
                || stake.signum() <= 0
                || stake.compareTo(SlotRules.MAX_STAKE) > 0
                || stake.stripTrailingZeros().scale() > 0)
            throw new IllegalArgumentException(
                    "Positive ID, ganzer Einsatz von 1 bis 1000000 und gültiger Stopp erforderlich");
    }
}