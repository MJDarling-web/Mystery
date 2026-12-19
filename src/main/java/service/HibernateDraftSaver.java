package service;

import dto.DraftSaver;
import dto.CharacterDraft;
import dto.ClueDraft;
import dto.ScenesDraft;
import dto.StoryDraft;
import entity.Character;
import entity.Clue;
import entity.Scene;
import entity.Story;
import entity.User;
import persistence.GenericDao;

public class HibernateDraftSaver implements DraftSaver {
    private final GenericDao<Story> storyDao;
    public HibernateDraftSaver(GenericDao<Story> storyDao) {this.storyDao = storyDao;}

    public HibernateDraftSaver() {
        this(new GenericDao<>(Story.class));
    }

    @Override
    public int save(StoryDraft storyDraft, User creator) {
        Story s = new Story();
        s.setTitle(storyDraft.getTitle());
        s.setDescription(storyDraft.getDescription());
        s.setSetting(storyDraft.getSetting());
        s.setWeatherLocation(storyDraft.getWeatherLocation());
        s.setCreator(creator);

        for (CharacterDraft draft : storyDraft.getCharacters()) {
            Character character = new Character(
                    draft.getName(),
                    draft.getRole(),
                    draft.getBio(),
                    draft.getGuilty(),
                    draft.getImageUrl(),
                    s);
            s.getCharacters().add(character);
        }

        for (ScenesDraft draft : storyDraft.getScenes()) {
            Scene scene = new Scene(
                    draft.getTitle(),
                    draft.getDescription(),
                    null,
                    draft.getDisplayOrder(),
                    false,
                    s);
            s.getScenes().add(scene);
        }

        for (ClueDraft draft : storyDraft.getClues()) {
            Clue clue = new Clue(
                    draft.getTitle(),
                    draft.getDescription(),
                    draft.getImageUrl(),
                    null,
                    false,
                    s);
            s.getClues().add(clue);
        }

        return storyDao.insert(s);
    }
}
