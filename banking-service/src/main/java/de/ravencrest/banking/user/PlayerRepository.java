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
public interface PlayerRepository extends JpaRepository<Player,Long>{
 // Serialize ledger writes and account closure until commit, including transfers.
 @org.springframework.data.jpa.repository.Query(value="select 1 from pg_advisory_xact_lock(42017)",nativeQuery=true) int lockWrites();
 Optional<Player> findByIdAndClosedFalse(Long id); List<Player> findByClosedFalseOrderById();
 }
