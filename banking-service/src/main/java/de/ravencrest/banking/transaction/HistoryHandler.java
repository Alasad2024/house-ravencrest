package de.ravencrest.banking.transaction;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Sort;

@Service
public class HistoryHandler {

    private final EntryRepository repo;
    private final UserVerifier users;

    public HistoryHandler(EntryRepository repo, UserVerifier users) {
        this.repo = repo;
        this.users = users;
    }

    public Entry get(Long id) {
        return repo.findById(id).orElseThrow();
    }

    public List<Entry> all(Long owner) {
        return owner == null
                ? repo.findAll(Sort.by("id"))
                : repo.findByUserIdOrderById(owner);
    }

    public List<Entry> byParty(String party) {
        return repo.findByPartyOrderById(party);
    }

    public List<Entry> byUser(Long id) {
        users.require(id);
        return all(id);
    }
}