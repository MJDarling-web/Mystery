/*
* Servlet to pull all Host stories for viewing details and
* forward to Final Story page with edit/delete options on Final Story page.
*
*/
package web;

import entity.Story;
import entity.Game;
import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.Transaction;
import persistence.SessionFactoryProvider;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/Host/adminDashboard")
public class HostAdminDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try (Session session = SessionFactoryProvider.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                List<Story> stories = session.createQuery(
                        "select distinct s from Story s left join fetch s.scenes order by s.id", Story.class)
                        .getResultList();
                List<Game> games = session.createQuery(
                        "select g from Game g join fetch g.story left join fetch g.activeScene order by g.id desc",
                        Game.class).getResultList();
                Map<Integer, List<Game>> gamesByStory = new HashMap<>();
                for (Story story : stories) {
                    story.getScenes().sort(Comparator.comparingInt(scene -> scene.getDisplayOrder()));
                    Hibernate.initialize(story.getClues());
                    gamesByStory.put(story.getId(), new ArrayList<>());
                }
                for (Game game : games) {
                    gamesByStory.computeIfAbsent(game.getStory().getId(), key -> new ArrayList<>()).add(game);
                }
                req.setAttribute("stories", stories);
                req.setAttribute("gamesByStory", gamesByStory);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        } catch (RuntimeException e) {
            throw new ServletException("Unable to load host dashboard", e);
        }
        req.setAttribute("createdGameCode", req.getParameter("createdGameCode"));
        req.getRequestDispatcher("/jsp/Host/adminDashboard.jsp").forward(req, resp);
    }
}