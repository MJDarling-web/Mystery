package entity;

import javax.persistence.*;

@Entity
@Table(name = "game_session")
public class Game {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "join_code", nullable = false, unique = true, length = 8)
    private String joinCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "story_id", nullable = false)
    private Story story;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "active_scene_id")
    private Scene activeScene;

    @Column(name = "weather_dialogue")
    private String weatherDialogue;

    public Game() {}

    public Game(String joinCode, Story story) {
        this.joinCode = joinCode;
        this.story = story;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getJoinCode() { return joinCode; }
    public void setJoinCode(String joinCode) { this.joinCode = joinCode; }
    public Story getStory() { return story; }
    public void setStory(Story story) { this.story = story; }
    public Scene getActiveScene() { return activeScene; }
    public void setActiveScene(Scene activeScene) { this.activeScene = activeScene; }
    public String getWeatherDialogue() { return weatherDialogue; }
    public void setWeatherDialogue(String weatherDialogue) { this.weatherDialogue = weatherDialogue; }
}
