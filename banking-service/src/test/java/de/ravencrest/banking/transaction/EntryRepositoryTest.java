package de.ravencrest.banking.transaction;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.IntSupplier;
import java.time.Duration;
import java.util.concurrent.*;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.client.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@org.springframework.boot.test.context.SpringBootTest
@Transactional
@org.junit.jupiter.api.Tag("postgres")
class EntryRepositoryTest { @org.springframework.beans.factory.annotation.Autowired EntryRepository repo;@org.springframework.beans.factory.annotation.Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;@Test void databaseContract(){
Long id=jdbc.queryForObject("insert into players(first_name,last_name,closed) values ('Ada','Test',false) returning id",Long.class);
repo.lockWrites();repo.saveAndFlush(new Entry(id,"bank",BigDecimal.TEN));
assertEquals(0,BigDecimal.TEN.compareTo(repo.total(id)));assertEquals(1,repo.findByUserIdOrderById(id).size());
}}
