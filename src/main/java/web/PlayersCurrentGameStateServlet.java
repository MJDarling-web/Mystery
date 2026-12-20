package web;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import entity.Clue;
import entity.Game;
import org.hibernate.Session;
import persistence.SessionFactoryProvider;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/Players/currentGameState")
public class PlayersCurrentGameStateServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession playerSession = req.getSession(false);
        Integer gameId = playerSession == null ? null : (Integer) playerSession.getAttribute("currentGameId");
        if (gameId == null) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        JsonObject result = new JsonObject();
        try (Session session = SessionFactoryProvider.getSessionFactory().openSession()) {
            Game game = session.createQuery(
                            "select g from Game g join fetch g.story left join fetch g.activeScene where g.id = :gameId",
                            Game.class)
                    .setParameter("gameId", gameId)
                    .uniqueResult();
            if (game == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            if (game.getActiveScene() == null) {
                result.add("activeScene", null);
            } else {
                JsonObject activeScene = new JsonObject();
                activeScene.addProperty("id", game.getActiveScene().getId());
                activeScene.addProperty("title", game.getActiveScene().getTitle());
                activeScene.addProperty("description",
                        game.getActiveScene().getDescription() == null ? "" : game.getActiveScene().getDescription());
                result.add("activeScene", activeScene);
            }

            java.util.List<Clue> clues = session.createQuery(
                            "select c from GameClue gc join gc.clue c "
                                    + "where gc.game.id = :gameId order by c.id asc", Clue.class)
                    .setParameter("gameId", gameId)
                    .getResultList();
            JsonArray foundClues = new JsonArray();
            for (Clue clue : clues) {
                JsonObject clueJson = new JsonObject();
                clueJson.addProperty("id", clue.getId());
                clueJson.addProperty("title", clue.getTitle());
                clueJson.addProperty("locationFound",
                        clue.getLocationFound() == null ? "" : clue.getLocationFound());
                clueJson.addProperty("description",
                        clue.getDescription() == null ? "" : clue.getDescription());
                if (clue.getImageUrl() == null) {
                    clueJson.add("imageUrl", null);
                } else {
                    clueJson.addProperty("imageUrl", clue.getImageUrl());
                }
                foundClues.add(clueJson);
            }
            result.add("foundClues", foundClues);

            Long totalClues = session.createQuery(
                            "select count(c.id) from Clue c where c.story.id = :storyId", Long.class)
                    .setParameter("storyId", game.getStory().getId())
                    .getSingleResult();
            result.addProperty("remainingClues", Math.max(0L, totalClues - clues.size()));
        } catch (RuntimeException e) {
            throw new ServletException("Unable to load the current game scene", e);
        }

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.getWriter().write(result.toString());
    }
}
