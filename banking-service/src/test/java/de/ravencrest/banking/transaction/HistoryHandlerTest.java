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
class HistoryHandlerTest {

@Test void verifiesOnlyUserScopedRequests(){
var repo=mock(EntryRepository.class);var check=mock(UserCheck.class);
var history=new HistoryHandler(repo,check);
assertThrows(NoSuchElementException.class,()->history.get(1L));
history.all(null);history.all(1L);history.byParty("bank");verifyNoInteractions(check);
history.byUser(1L);verify(check).require(1L);verify(repo,times(2)).findByUserIdOrderById(1L);verify(repo).findByPartyOrderById("bank");
}

}
