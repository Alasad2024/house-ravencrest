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
import de.ravencrest.game.model.Round;
 import de.ravencrest.game.repository.RoundRepository;
 import de.ravencrest.game.service.*;
 
public record Statistics(Long userId,long players,long rounds,long wins,long losses,BigDecimal winSum,BigDecimal lossSum,BigDecimal netProfit,String perspective){
public static Statistics from(Long id,List<Round> rounds){
Set<Long> players=new HashSet<>();
long wins=0;
BigDecimal gains=BigDecimal.ZERO,losses=BigDecimal.ZERO;
for(var round:rounds){
players.add(round.userId());
if(round.won()){wins++;gains=gains.add(round.profit());}
else losses=losses.add(round.stake());
}
return new Statistics(id,players.size(),rounds.size(),wins,rounds.size()-wins,gains,losses,gains.subtract(losses),"PLAYER");
}
}
