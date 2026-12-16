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

@Service
public class BalanceHandler{
private final RestClient client;
public BalanceHandler(RestClient client){this.client=client;}
@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown=true)
record Line(Long userId,BigDecimal amount){}
public BigDecimal total(Long id){
var lines=client.get().uri("/transactions?owner={id}",id).retrieve().body(Line[].class);
if(lines==null)throw new RestClientException("Missing ledger");
BigDecimal total=BigDecimal.ZERO;
for(var line:lines){
if(line==null||!id.equals(line.userId())||line.amount()==null)throw new RestClientException("Invalid entry");
total=total.add(line.amount());
}
return total;
}
}
