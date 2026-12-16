package entity;

import javax.persistence.*;

@Entity
@Table(name = "game_player", uniqueConstraints = {
        @UniqueConstraint(name = "uq_game_player_game_character", columnNames = {"game_id", "character_id"})
})
public class GamePlayer {
    public static final int MAX_NOTES_LENGTH = 5000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    private Character character;

    @Column(name = "notes", nullable = false, columnDefinition = "text")
    private String notes = "";

    public GamePlayer() {}

    public GamePlayer(Game game, Character character) {
        this.game = game;
        this.character = character;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Game getGame() { return game; }
    public void setGame(Game game) { this.game = game; }
    public Character getCharacter() { return character; }
    public void setCharacter(Character character) { this.character = character; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) {
        validateNotes(notes);
        this.notes = notes;
    }

    public static void validateNotes(String notes) {
        if (notes == null || notes.length() > MAX_NOTES_LENGTH) {
            throw new IllegalArgumentException("Notes must contain between 0 and "
                    + MAX_NOTES_LENGTH + " characters");
        }
    }
}
