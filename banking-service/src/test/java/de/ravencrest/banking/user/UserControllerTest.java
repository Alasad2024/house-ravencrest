package de.ravencrest.banking.user;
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
class UserControllerTest {

@Test void mapsEveryOperation(){
var users=mock(UserHandler.class);var balances=mock(BalanceHandler.class);
var api=new UserController(users,balances);var player=new Player("Ada","L");
var name=new UserController.Name("Ada","L");
when(users.get(1L)).thenReturn(player);when(users.all()).thenReturn(List.of(player));
when(users.create("Ada","L")).thenReturn(player);when(users.update(1L,"Ada","L")).thenReturn(player);
when(users.delete(1L)).thenReturn(player);when(balances.total(1L)).thenReturn(BigDecimal.ONE);
assertEquals(api.get(1L),api.create(name));assertEquals(api.all().getFirst(),api.update(1L,name));
assertEquals(BigDecimal.ONE,api.balance(1L).currentBalance());assertEquals(name,api.delete(1L));
}

}
