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

@Service
public class HistoryHandler{
private final EntryRepository repo;
private final UserCheck users;
public HistoryHandler(EntryRepository repo,UserCheck users){this.repo=repo;this.users=users;}
public Entry get(Long id){return repo.findById(id).orElseThrow();}
public List<Entry> all(Long owner){return owner==null?repo.findAll(org.springframework.data.domain.Sort.by("id")):repo.findByUserIdOrderById(owner);}
public List<Entry> byParty(String party){return repo.findByPartyOrderById(party);}
public List<Entry> byUser(Long id){users.require(id);return all(id);}
}
