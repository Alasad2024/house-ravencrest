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
class UserHandlerTest {

PlayerRepository repo=mock(PlayerRepository.class);
UserHandler handler=new UserHandler(repo);
@Test void unknown(){assertThrows(NoSuchElementException.class,()->handler.get(8L));}
@Test void renameAndClose(){
var player=new Player("Ada","Naji");
when(repo.findByIdAndClosedFalse(1L)).thenReturn(Optional.of(player));
assertEquals("Eva",handler.update(1L,"Eva","Naji").firstName());
assertSame(player,handler.delete(1L));
assertThrows(IllegalArgumentException.class,()->player.rename("A","B"));
}

}
