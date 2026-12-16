package de.ravencrest.banking.transaction;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.*;
import org.springframework.transaction.annotation.Transactional;

@org.springframework.boot.test.context.SpringBootTest
@Transactional
@org.junit.jupiter.api.Tag("postgres")
class EntryRepositoryTest {
  @org.springframework.beans.factory.annotation.Autowired EntryRepository repo;

  @org.springframework.beans.factory.annotation.Autowired
  org.springframework.jdbc.core.JdbcTemplate jdbc;

  @Test
  void databaseContract() {
    Long id =
        jdbc.queryForObject(
            "insert into players(first_name,last_name,closed) values ('Ada','Test',false) returning"
                + " id",
            Long.class);
    repo.lockWrites();
    repo.saveAndFlush(new Entry(id, "bank", BigDecimal.TEN));
    assertEquals(0, BigDecimal.TEN.compareTo(repo.total(id)));
    assertEquals(1, repo.findByUserIdOrderById(id).size());
  }
}
