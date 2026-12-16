package de.ravencrest.game.repository;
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
 
public interface RoundRepository extends JpaRepository<Round,Long>{
Optional<Round> findByRequestKey(UUID key);
Optional<Round> findByIdAndSettledTrueAndHiddenFalse(Long id);
List<Round> findBySettledTrueAndHiddenFalseOrderById();
List<Round> findByUserIdAndSettledTrueAndHiddenFalseOrderById(Long user);
}
