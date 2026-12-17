package de.ravencrest.game.service;

import java.math.BigDecimal;

public interface BankReader {

    BigDecimal balance(Long user);
}