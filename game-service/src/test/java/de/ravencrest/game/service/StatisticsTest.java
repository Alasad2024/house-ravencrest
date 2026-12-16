package de.ravencrest.game.service;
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
import de.ravencrest.game.model.Round; import de.ravencrest.game.repository.RoundRepository; class StatisticsTest {
@Test void empty(){
var stats=Statistics.from(1L,List.of());
assertEquals(0,stats.rounds());assertEquals(0,stats.netProfit().signum());assertEquals(1L,stats.userId());
}
@Test void countsDistinctAndSumsNet(){
var stats=Statistics.from(null,List.of(new Round(1L,BigDecimal.TEN,7,UUID.randomUUID()),new Round(1L,BigDecimal.TEN,0,UUID.randomUUID()),new Round(2L,BigDecimal.ONE,2,UUID.randomUUID())));
assertEquals(2,stats.players());assertEquals(3,stats.rounds());assertEquals(1,stats.wins());assertEquals(2,stats.losses());
assertEquals(new BigDecimal("9.90"),stats.winSum());assertEquals(new BigDecimal("11.00"),stats.lossSum());assertEquals(new BigDecimal("-1.10"),stats.netProfit());}
}
