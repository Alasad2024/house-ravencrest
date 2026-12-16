package de.ravencrest.game.repository;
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
class RoundRepositoryTest { @org.springframework.beans.factory.annotation.Autowired RoundRepository repo;@Test void databaseContract(){
UUID key=UUID.randomUUID();
var r=repo.saveAndFlush(new de.ravencrest.game.model.Round(1L,BigDecimal.ONE,7,key));
assertTrue(repo.findByRequestKey(key).isPresent());assertTrue(repo.findByIdAndSettledTrueAndHiddenFalse(r.id()).isEmpty());
r.settle();repo.flush();assertTrue(repo.findByIdAndSettledTrueAndHiddenFalse(r.id()).isPresent());
r.hide();repo.flush();assertTrue(repo.findByIdAndSettledTrueAndHiddenFalse(r.id()).isEmpty());
}}
