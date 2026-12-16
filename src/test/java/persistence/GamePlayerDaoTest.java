package persistence;

import entity.Character;
import entity.Game;
import entity.GamePlayer;
import entity.Story;
import entity.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GamePlayerDaoTest {

    private final GenericDao<User> userDao = new GenericDao<>(User.class);
    private final GenericDao<Story> storyDao = new GenericDao<>(Story.class);
    private final GenericDao<Character> characterDao = new GenericDao<>(Character.class);
    private final GenericDao<Game> gameEntityDao = new GenericDao<>(Game.class);
    private final GamePlayerDao gamePlayerDao = new GamePlayerDao();

    private Story story;
    private Character character;
    private Game firstGame;
    private Game secondGame;

    @BeforeEach
    void setUp() {
        String unique = UUID.randomUUID().toString();
        User user = new User("player_notes_" + unique, "password", "player_notes_" + unique + "@example.com", true);
        userDao.insert(user);

        story = new Story("Player notes test", "Test story", "Test setting", user);
        storyDao.insert(story);

        character = new Character("Detective", "detective", "A test character.", false, null, story);
        characterDao.insert(character);

        String code = unique.replace("-", "").toUpperCase();
        firstGame = new Game(code.substring(0, 8), story);
        secondGame = new Game(code.substring(8, 16), story);
        gameEntityDao.insert(firstGame);
        gameEntityDao.insert(secondGame);
    }

    @AfterEach
    void tearDown() {
        if (firstGame != null && firstGame.getId() != 0) {
            new GameDao().deleteGame(firstGame.getId());
        }
        if (secondGame != null && secondGame.getId() != 0) {
            new GameDao().deleteGame(secondGame.getId());
        }
        if (story != null && story.getId() != 0) {
            deleteStoryAndCreator(story.getId(), story.getCreator().getId());
        }
    }

    @Test
    void savesNotesForSelectedCharacterAndScopesIdentityToGame() {
        GamePlayer firstPlayer = gamePlayerDao.getOrCreate(firstGame.getId(), character.getId());
        gamePlayerDao.saveNotes(firstGame.getId(), firstPlayer.getId(), "The key was in the library.");

        GamePlayer resumedPlayer = gamePlayerDao.getOrCreate(firstGame.getId(), character.getId());
        GamePlayer otherGamePlayer = gamePlayerDao.getOrCreate(secondGame.getId(), character.getId());

        assertEquals(firstPlayer.getId(), resumedPlayer.getId());
        assertEquals("The key was in the library.",
                gamePlayerDao.findById(firstGame.getId(), resumedPlayer.getId()).getNotes());
        assertNotEquals(firstPlayer.getId(), otherGamePlayer.getId());
        assertEquals("", gamePlayerDao.findById(secondGame.getId(), otherGamePlayer.getId()).getNotes());
        assertThrows(IllegalArgumentException.class,
                () -> gamePlayerDao.saveNotes(secondGame.getId(), firstPlayer.getId(), "wrong game"));
        assertEquals("The key was in the library.",
                gamePlayerDao.findById(firstGame.getId(), firstPlayer.getId()).getNotes());
    }

    @Test
    void rejectsCharacterFromAnotherStory() {
        String unique = UUID.randomUUID().toString();
        User otherUser = new User("other_notes_" + unique, "password", "other_notes_" + unique + "@example.com", true);
        userDao.insert(otherUser);
        Story otherStory = new Story("Other story", "Other test", "Other setting", otherUser);
        storyDao.insert(otherStory);
        Character otherCharacter = new Character("Other", "suspect", "Not in this game.", false, null, otherStory);
        characterDao.insert(otherCharacter);

        try {
            assertThrows(IllegalArgumentException.class,
                    () -> gamePlayerDao.getOrCreate(firstGame.getId(), otherCharacter.getId()));
        } finally {
            deleteStoryAndCreator(otherStory.getId(), otherUser.getId());
        }
    }

    private void deleteStoryAndCreator(int storyId, int creatorId) {
        try (Session session = SessionFactoryProvider.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            session.createQuery("delete from Story where id = :storyId")
                    .setParameter("storyId", storyId)
                    .executeUpdate();
            session.createQuery("delete from User where id = :creatorId")
                    .setParameter("creatorId", creatorId)
                    .executeUpdate();
            transaction.commit();
        }
    }
}
