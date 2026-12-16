package entity;

import javax.persistence.*;
import javax.persistence.Entity;

import java.security.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

//sets up the mystery, manages story beats and branching choices

@Entity
@Table(name = "story")
public class Story {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String title;
    private String description;
    private String setting;
    @Column(name = "weather_location")
    private String weatherLocation;

    @ManyToOne
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @OneToMany(mappedBy = "story", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Character> characters = new ArrayList<>();

    @OneToMany(mappedBy = "story", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Clue> clues = new ArrayList<>();

    @OneToMany(mappedBy = "story", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Scene> scenes = new ArrayList<>();

    public Story() {}

    public Story(String title, String description, String setting, User creator) {
        this.title = title;
        this.description = description;
        this.setting = setting;
        this.creator = creator;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSetting() { return setting; }
    public void setSetting(String setting) { this.setting = setting; }
    public String getWeatherLocation() { return weatherLocation; }
    public void setWeatherLocation(String weatherLocation) { this.weatherLocation = weatherLocation; }
    public User getCreator() { return creator; }
    public void setCreator(User creator) { this.creator = creator; }
    public List<Character> getCharacters() { return characters; }
    public void setCharacters(List<Character> characters) { this.characters = characters; }
    public List<Clue> getClues() { return clues; }
    public void setClues(List<Clue> clues) { this.clues = clues; }
    public List<Scene> getScenes() { return scenes; }
    public void setScenes(List<Scene> scenes) { this.scenes = scenes; }
}
