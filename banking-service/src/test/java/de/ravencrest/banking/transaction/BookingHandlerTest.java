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
class BookingHandlerTest {

EntryRepository repo=mock(EntryRepository.class);
UserCheck check=mock(UserCheck.class);
BookingHandler handler=new BookingHandler(repo,check);
UUID key=UUID.randomUUID();
@Test void fundsMustCoverStakeEvenOnWin(){
when(repo.total(1L)).thenReturn(BigDecimal.ONE);
assertThrows(IllegalArgumentException.class,()->handler.book(1L,"slots",BigDecimal.TEN.negate(),key,new BigDecimal("19.90")));
verify(repo,never()).save(any());
}
@Test void retriesCannotPayTwice(){
var debit=Entry.forRound(1L,BigDecimal.TEN.negate(),key);
when(repo.findByRoundKeyOrderByAmount(key)).thenReturn(List.of(debit,Entry.forRound(1L,new BigDecimal("19.90"),key)));
assertSame(debit,handler.book(1L,"slots",BigDecimal.TEN.negate(),key,new BigDecimal("19.90")));
assertThrows(IllegalArgumentException.class,()->handler.book(1L,"slots",BigDecimal.TEN.negate(),key,BigDecimal.ZERO));
verify(repo,never()).save(any());
}
@Test void exactBalanceAndWin(){
when(repo.total(1L)).thenReturn(BigDecimal.TEN);
when(repo.save(any())).thenAnswer(i->i.getArgument(0));
assertTrue(handler.book(1L,"slots",BigDecimal.TEN.negate(),key,new BigDecimal("19.90")).protectedEntry());
verify(repo,times(2)).save(any());
}
@Test void invalidSettlement(){
for(String value:List.of("1","-1","20"))assertThrows(IllegalArgumentException.class,()->handler.book(1L,"slots",BigDecimal.TEN.negate(),key,new BigDecimal(value)));
assertThrows(IllegalArgumentException.class,()->handler.book(1L,"bank",BigDecimal.TEN,key,null));
}
@Test void movingCreditCannotOverdrawOldAccount(){
var old=new Entry(1L,"bank",BigDecimal.TEN);
when(repo.findById(3L)).thenReturn(Optional.of(old));
when(repo.total(1L)).thenReturn(BigDecimal.ONE);
assertThrows(IllegalArgumentException.class,()->handler.update(3L,2L,"slots",BigDecimal.ONE));
assertThrows(IllegalArgumentException.class,()->handler.delete(3L));
assertThrows(NoSuchElementException.class,()->handler.delete(9L));
}
@Test void storageFailurePropagates(){
when(repo.total(1L)).thenReturn(BigDecimal.ZERO);
when(repo.save(any())).thenThrow(new org.springframework.dao.DataAccessResourceFailureException("db"));
assertThrows(org.springframework.dao.DataAccessException.class,()->handler.book(1L,"bank",BigDecimal.TEN,null,null));
}

}
