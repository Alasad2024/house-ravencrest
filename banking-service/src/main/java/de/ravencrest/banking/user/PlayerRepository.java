package de.ravencrest.banking.user;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerRepository extends JpaRepository<Player, Long> {
  // Serialize ledger writes and account closure until commit, including transfers.
  @org.springframework.data.jpa.repository.Query(
      value = "select 1 from pg_advisory_xact_lock(42017)",
      nativeQuery = true)
  int lockWrites();

  Optional<Player> findByIdAndClosedFalse(Long id);

  List<Player> findByClosedFalseOrderById();
}
