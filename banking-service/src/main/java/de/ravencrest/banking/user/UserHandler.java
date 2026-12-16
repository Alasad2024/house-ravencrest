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
public class UserHandler{
private final PlayerRepository repo;
public UserHandler(PlayerRepository repo){this.repo=repo;}
public Player get(Long id){return repo.findByIdAndClosedFalse(id).orElseThrow();}
public List<Player> all(){return repo.findByClosedFalseOrderById();}
public Player create(String first,String last){return repo.save(new Player(first,last));}
@Transactional public Player update(Long id,String first,String last){
repo.lockWrites();var player=get(id);player.rename(first,last);return player;
}
@Transactional public Player delete(Long id){repo.lockWrites();var player=get(id);player.close();return player;}
}
