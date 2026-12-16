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
class HistoryServiceTest {

@Test void onlySettledRoundsCanBeHidden(){
var repo=mock(de.ravencrest.game.repository.RoundRepository.class);var bank=mock(Bank.class);
var history=new HistoryService(repo,bank);
assertThrows(NoSuchElementException.class,()->history.get(1L));
var round=new de.ravencrest.game.model.Round(2L,BigDecimal.ONE,0,UUID.randomUUID());
when(repo.findByIdAndSettledTrueAndHiddenFalse(1L)).thenReturn(Optional.of(round));
assertThrows(IllegalStateException.class,()->history.delete(1L));
round.settle();assertTrue(history.delete(1L).hidden());
history.stats(null);verifyNoInteractions(bank);history.stats(2L);verify(bank).balance(2L);
}

}
