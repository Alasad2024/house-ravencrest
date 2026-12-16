package de.ravencrest.banking.user;




import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.*;
import org.springframework.transaction.annotation.Transactional;

@org.springframework.boot.test.context.SpringBootTest
@Transactional
@org.junit.jupiter.api.Tag("postgres")
class PlayerRepositoryTest {
  @org.springframework.beans.factory.annotation.Autowired PlayerRepository repo;

  @Test
  void databaseContract() {
    var p = repo.saveAndFlush(new Player("Ada", "Test"));
    assertTrue(repo.findByIdAndClosedFalse(p.id()).isPresent());
    repo.lockWrites();
    p.close();
    repo.flush();
    assertTrue(repo.findByIdAndClosedFalse(p.id()).isEmpty());
  }
}
