package de.ravencrest.banking.transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BookingHandler {

    private final EntryRepository repo;
    private final UserVerifier users;

    public BookingHandler(EntryRepository repo, UserVerifier users) {
        this.repo = repo;
        this.users = users;
    }

    private void checkFunds(Long id, BigDecimal delta) {
        if (repo.total(id).add(delta).signum() < 0)
            throw new IllegalArgumentException("Guthaben reicht nicht aus");
    }

    public Entry book(Long user, String party, BigDecimal amount, UUID key, BigDecimal payout) {
        var entry = new Entry(user, party, amount);
        repo.lockWrites();

        if (key == null && payout == null) {
            users.require(user);
            checkFunds(user, amount);
            return repo.save(entry);
        }

        validateSettlement(entry, key, payout);
        var existing = repo.findByRoundKeyOrderByAmount(key);

        if (!existing.isEmpty()) return replay(existing, entry, payout);

        users.require(user);
        checkFunds(user, amount);

        var debit = repo.save(Entry.forRound(user, amount, key));

        if (payout.signum() > 0)
            repo.save(Entry.forRound(user, payout, key));

        return debit;
    }

    private static void validateSettlement(Entry entry, UUID key, BigDecimal payout) {
        var stake = entry.amount().negate();

        if (key == null
                || payout == null
                || !entry.party().equals("slots")
                || stake.signum() <= 0
                || stake.stripTrailingZeros().scale() > 0
                || stake.compareTo(BigDecimal.valueOf(1000000)) > 0
                || (payout.signum() != 0
                && payout.compareTo(stake.multiply(new BigDecimal("1.99"))) != 0))
            throw new IllegalArgumentException("Ungültige Spielabrechnung");
    }

    private static Entry replay(List<Entry> rows, Entry expected, BigDecimal payout) {
        var debit = rows.getFirst();
        var credit = rows.size() == 2 ? rows.getLast().amount() : BigDecimal.ZERO;

        if (!debit.userId().equals(expected.userId())
                || debit.amount().compareTo(expected.amount()) != 0
                || credit.compareTo(payout) != 0)
            throw new IllegalArgumentException("Schlüssel bereits anders verwendet");

        return debit;
    }

    private Entry editable(Long id) {
        var old = repo.findById(id).orElseThrow();

        if (old.protectedEntry())
            throw new IllegalArgumentException("Spielbuchungen bleiben unverändert");

        return old;
    }

    public Entry update(Long id, Long user, String party, BigDecimal amount) {
        repo.lockWrites();

        var old = editable(id);
        users.require(user);
        var replacement = new Entry(user, party, amount);

        if (old.userId().equals(user))
            checkFunds(user, replacement.amount().subtract(old.amount()));
        else {
            users.require(old.userId());
            checkFunds(old.userId(), old.amount().negate());
            checkFunds(user, replacement.amount());
        }

        old.change(user, party, amount);
        return old;
    }

    public Entry delete(Long id) {
        repo.lockWrites();

        var old = editable(id);
        users.require(old.userId());
        checkFunds(old.userId(), old.amount().negate());
        repo.delete(old);

        return old;
    }
}