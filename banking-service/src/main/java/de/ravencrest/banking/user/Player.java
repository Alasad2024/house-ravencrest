package de.ravencrest.banking.user;



import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "players")
public class Player {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String firstName, lastName;
  private boolean closed;

  protected Player() {}

  public Player(String first, String last) {
    rename(first, last);
  }

  private static boolean invalid(String name) {
    return name == null
        || name.isBlank()
        || name.length() > 80
        || name.chars().anyMatch(Character::isISOControl);
  }

  public void rename(String first, String last) {
    if (closed || invalid(first) || invalid(last))
      throw new IllegalArgumentException("Vor- und Nachname mit je 1 bis 80 Zeichen erforderlich");
    firstName = first.strip();
    lastName = last.strip();
  }

  public void close() {
    closed = true;
  }

  public Long id() {
    return id;
  }

  public String firstName() {
    return firstName;
  }

  public String lastName() {
    return lastName;
  }
}
