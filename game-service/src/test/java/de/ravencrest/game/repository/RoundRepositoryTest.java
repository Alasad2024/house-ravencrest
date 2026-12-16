package de.ravencrest.game.repository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.*;
import org.springframework.transaction.annotation.Transactional;

@org.springframework.boot.test.context.SpringBootTest
@Transactional
@org.junit.jupiter.api.Tag("postgres")
class RoundRepositoryTest {
  @org.springframework.beans.factory.annotation.Autowired RoundRepository repo;

  @Test
  void databaseContract() {
    UUID key = UUID.randomUUID();
    var r = repo.saveAndFlush(new de.ravencrest.game.model.Round(1L, BigDecimal.ONE, 7, key));
    assertTrue(repo.findByRequestKey(key).isPresent());
    assertTrue(repo.findByIdAndSettledTrueAndHiddenFalse(r.id()).isEmpty());
    r.settle();
    repo.flush();
    assertTrue(repo.findByIdAndSettledTrueAndHiddenFalse(r.id()).isPresent());
    r.hide();
    repo.flush();
    assertTrue(repo.findByIdAndSettledTrueAndHiddenFalse(r.id()).isEmpty());
  }
}
