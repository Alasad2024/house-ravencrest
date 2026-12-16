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
public interface EntryRepository extends JpaRepository<Entry,Long>{
 // Serialize ledger writes and account closure until commit, including transfers.
 @org.springframework.data.jpa.repository.Query(value="select 1 from pg_advisory_xact_lock(42017)",nativeQuery=true) int lockWrites();
 
List<Entry> findByUserIdOrderById(Long id);
List<Entry> findByPartyOrderById(String party);
List<Entry> findByRoundKeyOrderByAmount(UUID key);
@org.springframework.data.jpa.repository.Query("select coalesce(sum(e.amount),0) from Entry e where e.userId = ?1")
BigDecimal total(Long userId);

 }
