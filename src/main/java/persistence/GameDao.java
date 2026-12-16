package persistence;

import entity.Game;
import entity.Scene;
import entity.Story;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.security.SecureRandom;

public class GameDao {
    private static final String CODE_CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 8;
    private static final SecureRandom RANDOM = new SecureRandom();

    public Game createGame(int storyId) {
        try (Session session = SessionFactoryProvider.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                Story story = session.get(Story.class, storyId);
                if (story == null) {
                    throw new IllegalArgumentException("Story not found");
                }

                String joinCode;
                do {
                    joinCode = newJoinCode();
                } while (session.createQuery(
                                "select count(g.id) from Game g where g.joinCode = :joinCode", Long.class)
                        .setParameter("joinCode", joinCode)
                        .getSingleResult() > 0);

                Game game = new Game(joinCode, story);
                session.persist(game);
                transaction.commit();
                return game;
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    public Game findByJoinCode(String joinCode) {
        try (Session session = SessionFactoryProvider.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select g from Game g join fetch g.story left join fetch g.activeScene "
                                    + "where g.joinCode = :joinCode", Game.class)
                    .setParameter("joinCode", joinCode.trim().toUpperCase())
                    .uniqueResult();
        }
    }

    public Game findGameForClueScan(String joinCode, int clueId) {
        try (Session session = SessionFactoryProvider.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select g from Game g join fetch g.story "
                                    + "where g.joinCode = :joinCode and exists "
                                    + "(select c.id from Clue c where c.id = :clueId and c.story.id = g.story.id)",
                            Game.class)
                    .setParameter("joinCode", joinCode.trim().toUpperCase())
                    .setParameter("clueId", clueId)
                    .uniqueResult();
        }
    }

    public void saveWeatherDialogue(int gameId, String dialogue) {
        try (Session session = SessionFactoryProvider.getSessionFactory().openSession()) {
            org.hibernate.Transaction transaction = session.beginTransaction();
            try {
                Game game = session.get(Game.class, gameId);
                if (game == null) {
                    throw new IllegalArgumentException("Game not found");
                }
                game.setWeatherDialogue(dialogue);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    public void setActiveScene(int gameId, Integer sceneId) {
        try (Session session = SessionFactoryProvider.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                Game game = session.get(Game.class, gameId);
                if (game == null) {
                    throw new IllegalArgumentException("Game not found");
                }

                Scene scene = sceneId == null ? null : session.get(Scene.class, sceneId);
                if (sceneId != null && (scene == null || scene.getStory().getId() != game.getStory().getId())) {
                    throw new IllegalArgumentException("Scene does not belong to this game's story");
                }

                game.setActiveScene(scene);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    public boolean revealClue(int gameId, int clueId) {
        try (Session session = SessionFactoryProvider.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                Long matchingClues = session.createQuery(
                                "select count(c.id) from Clue c, Game g "
                                        + "where g.id = :gameId and c.id = :clueId and c.story.id = g.story.id",
                                Long.class)
                        .setParameter("gameId", gameId)
                        .setParameter("clueId", clueId)
                        .getSingleResult();
                if (matchingClues == 0) {
                    transaction.commit();
                    return false;
                }

                session.createNativeQuery(
                                "insert into game_clue (game_id, clue_id) "
                                        + "values (:gameId, :clueId) "
                                        + "on conflict (game_id, clue_id) do nothing")
                        .setParameter("gameId", gameId)
                        .setParameter("clueId", clueId)
                        .executeUpdate();
                transaction.commit();
                return true;
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    public void resetGame(int gameId) {
        try (Session session = SessionFactoryProvider.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                Game game = session.get(Game.class, gameId);
                if (game == null) {
                    throw new IllegalArgumentException("Game not found");
                }
                session.createQuery("delete from GameClue gc where gc.game.id = :gameId")
                        .setParameter("gameId", gameId)
                        .executeUpdate();
                game.setActiveScene(null);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    public void deleteGame(int gameId) {
        try (Session session = SessionFactoryProvider.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                Game game = session.get(Game.class, gameId);
                if (game == null) {
                    throw new IllegalArgumentException("Game not found");
                }
                session.createQuery("delete from GameClue gc where gc.game.id = :gameId")
                        .setParameter("gameId", gameId)
                        .executeUpdate();
                session.remove(game);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    private static String newJoinCode() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CODE_CHARACTERS.charAt(RANDOM.nextInt(CODE_CHARACTERS.length())));
        }
        return code.toString();
    }
}
