package de.ravencrest.game.service;

import de.ravencrest.game.model.Round;

public interface Bank extends BankReader {

    void settle(Round round);
}