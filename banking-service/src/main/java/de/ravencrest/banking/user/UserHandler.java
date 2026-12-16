package de.ravencrest.banking.user;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserHandler {
  private final PlayerRepository repo;

  public UserHandler(PlayerRepository repo) {
    this.repo = repo;
  }

  public Player get(Long id) {
    return repo.findByIdAndClosedFalse(id).orElseThrow();
  }

  public List<Player> all() {
    return repo.findByClosedFalseOrderById();
  }

  public Player create(String first, String last) {
    return repo.save(new Player(first, last));
  }

  @Transactional
  public Player update(Long id, String first, String last) {
    repo.lockWrites();
    var player = get(id);
    player.rename(first, last);
    return player;
  }

  @Transactional
  public Player delete(Long id) {
    repo.lockWrites();
    var player = get(id);
    player.close();
    return player;
  }
}
