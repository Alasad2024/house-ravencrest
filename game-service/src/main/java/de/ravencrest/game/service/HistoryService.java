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
 
@Service
public class HistoryService{
private final RoundRepository repo;
private final Bank bank;
public HistoryService(RoundRepository repo,Bank bank){this.repo=repo;this.bank=bank;}
public Round get(Long id){return repo.findByIdAndSettledTrueAndHiddenFalse(id).orElseThrow();}
public List<Round> games(Long user){return user==null?repo.findBySettledTrueAndHiddenFalseOrderById():repo.findByUserIdAndSettledTrueAndHiddenFalseOrderById(user);}
public Statistics stats(Long user){if(user!=null)bank.balance(user);return Statistics.from(user,games(user));}
@Transactional public Round delete(Long id){var round=get(id);round.hide();return round;}
}
