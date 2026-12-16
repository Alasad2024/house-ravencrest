package de.ravencrest.game.model;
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
class RoundTest {

@Test void allStops(){
int wins=0;
for(int stop=0;stop<8;stop++){
var round=new Round(1L,BigDecimal.TEN,stop,UUID.randomUUID());
boolean win=List.of(3,5,6,7).contains(stop);
assertEquals(win,round.won());
assertEquals(0,round.payout().compareTo(new BigDecimal(win?"19.90":"0")));
assertEquals(3,round.reels().length());
if(round.won()) wins++;
}
assertEquals(4,wins);
}
@ParameterizedTest @ValueSource(strings={"0","-1","1.01","1000001","1E+100"})
void rejectsInvalidStake(String amount){assertThrows(IllegalArgumentException.class,()->new Round(1L,new BigDecimal(amount),0,UUID.randomUUID()));}
@Test void validatesIdentityAndStop(){
for(int stop:List.of(-1,8,Integer.MAX_VALUE))assertThrows(IllegalArgumentException.class,()->new Round(1L,BigDecimal.ONE,stop,UUID.randomUUID()));
assertThrows(IllegalArgumentException.class,()->new Round(0L,BigDecimal.ONE,1,UUID.randomUUID()));
assertThrows(IllegalArgumentException.class,()->new Round(1L,null,1,null));
assertEquals(0,new Round(1L,new BigDecimal("1000000.00"),7,UUID.randomUUID()).profit().compareTo(new BigDecimal("990000")));
}

}
