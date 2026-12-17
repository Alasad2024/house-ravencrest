package de.ravencrest.game.service;

import de.ravencrest.game.model.Round;
import de.ravencrest.game.repository.RoundRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HistoryService {

    private final RoundRepository repo;
    private final BankReader bank;

    public HistoryService(RoundRepository repo, BankReader bank) {
        this.repo = repo;
        this.bank = bank;
    }

    public Round get(Long id) {
        return repo.findByIdAndSettledTrueAndHiddenFalse(id).orElseThrow();
    }

    public List<Round> games(Long user) {
        return user == null
                ? repo.findBySettledTrueAndHiddenFalseOrderById()
                : repo.findByUserIdAndSettledTrueAndHiddenFalseOrderById(user);
    }

    public Statistics stats(Long user) {
        if (user != null) bank.balance(user);
        return Statistics.from(user, games(user));
    }

    @Transactional
    public Round delete(Long id) {
        var round = get(id);
        round.hide();
        return round;
    }
}