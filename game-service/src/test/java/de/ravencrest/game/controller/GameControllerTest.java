package de.ravencrest.game.controller;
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

import de.ravencrest.game.model.Round;
import de.ravencrest.game.service.*;
class GameControllerTest{
@Test void rulesAgreeWithEveryStop(){
var service=mock(PlayService.class);var history=mock(HistoryService.class);
var api=new GameController(service,history);
assertTrue(api.rules().win().contains("zwei"));
for(int i=0;i<8;i++){
var round=new Round(1L,BigDecimal.ONE,i,UUID.randomUUID());
when(service.play(1L,BigDecimal.ONE,null)).thenReturn(round);
when(history.get(3L)).thenReturn(round);when(history.games(null)).thenReturn(List.of(round));
when(history.games(1L)).thenReturn(List.of(round));when(history.delete(3L)).thenReturn(round);
var result=api.play(new GameController.Bet(1L,BigDecimal.ONE),null);
assertEquals(round.won()?api.chances().winMultiplier():api.chances().lossMultiplier(),result.multiplier());
assertEquals(api.get(3L),result);assertEquals(api.all(),api.user(1L));assertEquals(result,api.delete(3L));
}
api.stats();api.statsFor(1L);verify(history).stats(null);verify(history).stats(1L);
}
}
