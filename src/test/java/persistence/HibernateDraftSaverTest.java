package persistence;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import persistence.GenericDao;
import service.HibernateDraftSaver;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class HibernateDraftSaverTest {
    private GenericDao<Story> storyDao;
    private GenericDao<User> userDao;
    private DraftSaver saver;

    @BeforeEach void setUp() {
        storyDao = new GenericDao<>(Story.class);
        saver = new HibernateDraftSaver(storyDao);
        userDao = new GenericDao<>(User.class);
    }

    @Test
    void save_insertsStoryFromDraft_withCreator_andReturnsId() {
        String uname = "adminUser_" + UUID.randomUUID();
        User user = new User(uname, "password123", uname + "@example.com", true);
        int userId = userDao.insert(user);
        User persistentUser = userDao.getById(userId);

        StoryDraft storyDraft = new StoryDraft("The final hour", "Cinema moments", "202 Sassy st" );

        int newId = saver.save(storyDraft, persistentUser);
        assertTrue(newId > 0);

        Story saved = storyDao.getById(newId);
        assertNotNull(saved);
        assertEquals(userId, saved.getCreator().getId());

        //clean
        storyDao.deleteEntity(saved);
        userDao.deleteEntity(persistentUser);
    }

    @Test
    void save_includesCharactersScenesAndClues() {
        RecordingStoryDao recordingDao = new RecordingStoryDao();
        DraftSaver draftSaver = new HibernateDraftSaver(recordingDao);
        User creator = new User("host", "unused", "host@example.com", true);
        StoryDraft draft = new StoryDraft("The final hour", "Description", "Setting");
        draft.addCharacter(new CharacterDraft("Morgan", "Detective", "A careful observer",
                true, false, "https://example.com/morgan.jpg"));
        draft.addScene(new ScenesDraft("The library", "A locked room", 1));
        draft.addClue(new ClueDraft("Torn note", "Found by the fireplace",
                "https://example.com/note.jpg"));

        int id = draftSaver.save(draft, creator);

        assertEquals(42, id);
        Story saved = recordingDao.savedStory;
        assertSame(creator, saved.getCreator());
        assertEquals(1, saved.getCharacters().size());
        Character character = saved.getCharacters().get(0);
        assertEquals("Morgan", character.getName());
        assertTrue(character.isGuilty());
        assertSame(saved, character.getStory());
        assertEquals(1, saved.getScenes().size());
        Scene scene = saved.getScenes().get(0);
        assertEquals("The library", scene.getTitle());
        assertSame(saved, scene.getStory());
        assertEquals(1, saved.getClues().size());
        Clue clue = saved.getClues().get(0);
        assertEquals("Torn note", clue.getTitle());
        assertSame(saved, clue.getStory());
    }

    private static class RecordingStoryDao extends GenericDao<Story> {
        private Story savedStory;

        private RecordingStoryDao() {
            super(Story.class);
        }

        @Override
        public int insert(Story story) {
            savedStory = story;
            return 42;
        }
    }
}
