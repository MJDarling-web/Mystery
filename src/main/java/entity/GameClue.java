package entity;

import javax.persistence.*;

@Entity
@Table(name = "game_clue", uniqueConstraints = {
        @UniqueConstraint(name = "uq_game_clue_game_clue", columnNames = {"game_id", "clue_id"})
})
public class GameClue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clue_id", nullable = false)
    private Clue clue;

    public GameClue() {}

    public GameClue(Game game, Clue clue) {
        this.game = game;
        this.clue = clue;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Game getGame() { return game; }
    public void setGame(Game game) { this.game = game; }
    public Clue getClue() { return clue; }
    public void setClue(Clue clue) { this.clue = clue; }
}
