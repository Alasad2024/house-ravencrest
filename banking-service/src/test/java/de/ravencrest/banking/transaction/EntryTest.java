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
class EntryTest {

@Test void acceptsBothSigns(){
for(String amount:List.of("0.01","-0.01","1000000000.00")) assertEquals(new BigDecimal(amount), new Entry(1L,"slots",new BigDecimal(amount)).amount());
}
@ParameterizedTest @ValueSource(strings={"0","0.001","-0.001","1000000000.01","-1000000001"})
void invalidAmounts(String a){ assertThrows(IllegalArgumentException.class,()->new Entry(1L,"slots",new BigDecimal(a))); }
@Test void invalidChangePreservesData(){
var entry=new Entry(1L,"slots",BigDecimal.TEN);
assertThrows(IllegalArgumentException.class,()->entry.change(2L,"other",BigDecimal.ONE));
assertEquals(1L,entry.userId());
assertThrows(IllegalArgumentException.class,()->new Entry(null,"slots",BigDecimal.ONE));
assertThrows(IllegalArgumentException.class,()->new Entry(1L,null,null));
}

}
