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

@Entity @Table(name="players")
public class Player{
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
private String firstName,lastName;
private boolean closed;
protected Player(){}
public Player(String first,String last){rename(first,last);}
private static boolean invalid(String name){
return name==null||name.isBlank()||name.length()>80||name.chars().anyMatch(Character::isISOControl);
}
public void rename(String first,String last){
if(closed||invalid(first)||invalid(last))throw new IllegalArgumentException("Vor- und Nachname mit je 1 bis 80 Zeichen erforderlich");
firstName=first.strip();lastName=last.strip();
}
public void close(){closed=true;}
public Long id(){return id;}
public String firstName(){return firstName;}
public String lastName(){return lastName;}
}
