package web;

import entity.Character;
import entity.GamePlayer;
import org.hibernate.Session;
import persistence.GamePlayerDao;
import persistence.SessionFactoryProvider;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet(urlPatterns = {"/Players/characters"})
public class GenericCharacterDetailsServlet extends HttpServlet {
    static final String CHARACTER_DETAILS_JSP = "/jsp/Players/GenericCharacterDetailsServlet.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Integer storyId = (Integer) req.getSession().getAttribute("currentStoryId");
        Integer gameId = (Integer) req.getSession().getAttribute("currentGameId");
        Integer playerId = (Integer) req.getSession().getAttribute("currentGamePlayerId");
        if (storyId == null) {
            resp.sendRedirect(req.getContextPath() + "/Players/storyLookup");
            return;
        }

        String idParam = req.getParameter("id");
        int characterId;
        try {
            characterId = Integer.parseInt(idParam);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try (Session session = SessionFactoryProvider.getSessionFactory().openSession()) {
            Character character = session.createQuery(
                            "select c from Character c join fetch c.story "
                                    + "where c.id = :characterId and c.story.id = :storyId",
                            Character.class)
                    .setParameter("characterId", characterId)
                    .setParameter("storyId", storyId)
                    .uniqueResult();
            if (character == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            req.setAttribute("character", character);
        }

        if (gameId != null && playerId != null) {
            GamePlayer player = new GamePlayerDao().findById(gameId, playerId);
            if (player != null && player.getCharacter().getId() == characterId) {
                req.setAttribute("playerNotes", player.getNotes());
                req.setAttribute("isSelectedCharacter", true);
                req.setAttribute("notesSaved", req.getSession().getAttribute("playerNotesSaved"));
                req.getSession().removeAttribute("playerNotesSaved");
            }
        }

        req.getRequestDispatcher(CHARACTER_DETAILS_JSP).forward(req, resp);
    }
}
