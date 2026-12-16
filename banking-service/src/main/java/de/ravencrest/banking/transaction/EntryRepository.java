package de.ravencrest.banking.transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntryRepository extends JpaRepository<Entry, Long> {
  // Serialize ledger writes and account closure until commit, including transfers.
  @org.springframework.data.jpa.repository.Query(
      value = "select 1 from pg_advisory_xact_lock(42017)",
      nativeQuery = true)
  int lockWrites();

  List<Entry> findByUserIdOrderById(Long id);

  List<Entry> findByPartyOrderById(String party);

  List<Entry> findByRoundKeyOrderByAmount(UUID key);

  @org.springframework.data.jpa.repository.Query(
      "select coalesce(sum(e.amount),0) from Entry e where e.userId = ?1")
  BigDecimal total(Long userId);
}
