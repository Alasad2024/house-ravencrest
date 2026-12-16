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
class TransactionControllerTest {

@Test void mapsRowsAndHidesIdAfterDeletion(){
var history=mock(HistoryHandler.class);var bookings=mock(BookingHandler.class);
var api=new TransactionController(history,bookings);
var row=new Entry(1L,"slots",BigDecimal.TEN);
when(history.get(2L)).thenReturn(row);when(history.all(null)).thenReturn(List.of(row));
when(history.byParty("slots")).thenReturn(List.of(row));when(history.byUser(1L)).thenReturn(List.of(row));
when(bookings.book(1L,"slots",row.amount(),null,null)).thenReturn(row);
when(bookings.update(2L,1L,"slots",row.amount())).thenReturn(row);when(bookings.delete(2L)).thenReturn(row);
var change=new TransactionController.Change("slots",1L,row.amount());
assertEquals(api.get(2L),api.create(1L,new TransactionController.Booking("slots",row.amount(),null,null)));
assertEquals(api.update(2L,change),api.get(2L));assertEquals(api.party("slots"),api.all(null));assertEquals(api.user(1L),List.of(api.get(2L)));
assertEquals(change,api.delete(2L));
}

}
