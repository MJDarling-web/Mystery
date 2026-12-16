package persistence;

import entity.Character;
import entity.Game;
import entity.GamePlayer;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class GamePlayerDao {

    public List<Character> getCharactersForGame(int gameId) {
        try (Session session = SessionFactoryProvider.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select c from Character c where c.story.id = "
                                    + "(select g.story.id from Game g where g.id = :gameId) order by c.name",
                            Character.class)
                    .setParameter("gameId", gameId)
                    .getResultList();
        }
    }

    public GamePlayer getOrCreate(int gameId, int characterId) {
        try (Session session = SessionFactoryProvider.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                Long matchingCharacters = session.createQuery(
                                "select count(c.id) from Character c, Game g "
                                        + "where g.id = :gameId and c.id = :characterId "
                                        + "and c.story.id = g.story.id",
                                Long.class)
                        .setParameter("gameId", gameId)
                        .setParameter("characterId", characterId)
                        .getSingleResult();
                if (matchingCharacters == 0) {
                    throw new IllegalArgumentException("Character does not belong to this game");
                }

                session.createNativeQuery(
                                "insert into game_player (game_id, character_id, notes) "
                                        + "values (:gameId, :characterId, '') "
                                        + "on conflict (game_id, character_id) do nothing")
                        .setParameter("gameId", gameId)
                        .setParameter("characterId", characterId)
                        .executeUpdate();

                GamePlayer player = session.createQuery(
                                "select gp from GamePlayer gp join fetch gp.character "
                                        + "where gp.game.id = :gameId and gp.character.id = :characterId",
                                GamePlayer.class)
                        .setParameter("gameId", gameId)
                        .setParameter("characterId", characterId)
                        .uniqueResult();
                transaction.commit();
                return player;
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    public GamePlayer findById(int gameId, int playerId) {
        try (Session session = SessionFactoryProvider.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select gp from GamePlayer gp join fetch gp.character "
                                    + "where gp.id = :playerId and gp.game.id = :gameId",
                            GamePlayer.class)
                    .setParameter("playerId", playerId)
                    .setParameter("gameId", gameId)
                    .uniqueResult();
        }
    }

    public void saveNotes(int gameId, int playerId, String notes) {
        GamePlayer.validateNotes(notes);

        try (Session session = SessionFactoryProvider.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                int updated = session.createQuery(
                                "update GamePlayer gp set gp.notes = :notes "
                                        + "where gp.id = :playerId and gp.game.id = :gameId")
                        .setParameter("notes", notes)
                        .setParameter("playerId", playerId)
                        .setParameter("gameId", gameId)
                        .executeUpdate();
                if (updated != 1) {
                    throw new IllegalArgumentException("Player profile not found for this game");
                }
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }
}
