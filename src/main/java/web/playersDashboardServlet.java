package web;

import entity.Clue;
import entity.Character;
import entity.Game;
import entity.GamePlayer;
import entity.Story;
import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.Transaction;
import persistence.SessionFactoryProvider;
import persistence.GamePlayerDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {"/Players/playersDashboard"})
public class playersDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Integer gameId = (Integer) req.getSession().getAttribute("currentGameId");
        if (gameId == null) {
            resp.sendRedirect(req.getContextPath() + "/Players/storyLookup");
            return;
        }
        Integer playerId = (Integer) req.getSession().getAttribute("currentGamePlayerId");
        if (playerId == null) {
            resp.sendRedirect(req.getContextPath() + "/Players/selectCharacter");
            return;
        }

        GamePlayer player = new GamePlayerDao().findById(gameId, playerId);
        if (player == null) {
            req.getSession().removeAttribute("currentGamePlayerId");
            resp.sendRedirect(req.getContextPath() + "/Players/selectCharacter");
            return;
        }

        Session session = SessionFactoryProvider.getSessionFactory().openSession();
        Transaction tx = null;
        try (session) {
            tx = session.beginTransaction();
            Game game = session.createQuery(
                            "select g from Game g join fetch g.story left join fetch g.activeScene where g.id = :gameId",
                            Game.class)
                    .setParameter("gameId", gameId)
                    .uniqueResult();
            if (game == null) {
                tx.commit();
                req.getSession().removeAttribute("currentGameId");
                req.getSession().removeAttribute("currentStoryId");
                req.getSession().removeAttribute("currentGamePlayerId");
                resp.sendRedirect(req.getContextPath() + "/Players/storyLookup");
                return;
            }
            Story story = game.getStory();
            int storyId = story.getId();

            // Ensure collections are usable after session closes
            Hibernate.initialize(story.getScenes());
            Hibernate.initialize(story.getCharacters());

            //query clues found
            List<Clue> foundClues = session.createQuery(
                    "select c from GameClue gc join gc.clue c "
                            + "where gc.game.id = :gameId order by c.id asc", Clue.class)
                    .setParameter("gameId", gameId)
                    .getResultList();

            Long totalClueCount = session.createQuery(
                            "select count(c) from Clue c where c.story.id = :storyId", Long.class)
                    .setParameter("storyId", storyId)
                    .getSingleResult();
            Long revealedClueCount = session.createQuery(
                            "select count(gc.id) from GameClue gc where gc.game.id = :gameId", Long.class)
                    .setParameter("gameId", gameId)
                    .getSingleResult();
            Long remainingCount = totalClueCount - revealedClueCount;

            req.setAttribute("story", story);
            req.setAttribute("gameCode", game.getJoinCode());
            req.setAttribute("playerCharacter", player.getCharacter());
            req.setAttribute("activeScene", game.getActiveScene());
            req.setAttribute("weatherDialogue", game.getWeatherDialogue());
            req.setAttribute("unlockedScenes", story.getScenes());
            req.setAttribute("foundClues", foundClues);
            req.setAttribute("characters", story.getCharacters());
            req.setAttribute("remainingClues", remainingCount);

            tx.commit();
        } catch (Exception e) {
            assert tx != null;
            tx.rollback();
            throw new ServletException(e);
        }

        req.getRequestDispatcher("/jsp/Players/playersDashboard.jsp").forward(req, resp);
    }
}
