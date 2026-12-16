package de.ravencrest.game.service;

import de.ravencrest.game.model.Round;
import java.math.BigDecimal;

public interface Bank {
  BigDecimal balance(Long user);

  void settle(Round round);
}
