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

@Component
public class UserCheck{
private final RestClient client;
public UserCheck(RestClient client){this.client=client;}
@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown=true)
record Identity(Long userId){}
public void require(Long id){
if(id==null||id<=0)throw new IllegalArgumentException("Positive Benutzer-ID erforderlich");
var result=client.get().uri("/user/{id}",id).retrieve().body(Identity.class);
if(result==null||!id.equals(result.userId()))throw new RestClientException("Invalid identity");
}
}
