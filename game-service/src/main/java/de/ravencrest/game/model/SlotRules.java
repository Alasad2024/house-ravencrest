package de.ravencrest.game.model;

import java.math.BigDecimal;

public final class SlotRules {

    public static final BigDecimal WIN_MULTIPLIER =
            new BigDecimal("1.99");

    public static final BigDecimal WIN_PROBABILITY =
            new BigDecimal("0.50");

    public static final BigDecimal HOUSE_EDGE =
            new BigDecimal("0.005");

    public static final BigDecimal MAX_STAKE =
            new BigDecimal("1000000");

    private SlotRules() {
    }
}