package de.ravencrest.game.repository;

import de.ravencrest.game.model.Round;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoundRepository extends JpaRepository<Round, Long> {
  Optional<Round> findByRequestKey(UUID key);

  Optional<Round> findByIdAndSettledTrueAndHiddenFalse(Long id);

  List<Round> findBySettledTrueAndHiddenFalseOrderById();

  List<Round> findByUserIdAndSettledTrueAndHiddenFalseOrderById(Long user);
}
