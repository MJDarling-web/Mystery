package web;

import entity.GamePlayer;
import persistence.GamePlayerDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/Players/myCharacter")
public class PlayerNotesServlet extends HttpServlet {
    private final GamePlayerDao gamePlayerDao = new GamePlayerDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession playerSession = req.getSession(false);
        Integer gameId = playerSession == null ? null : (Integer) playerSession.getAttribute("currentGameId");
        Integer playerId = playerSession == null ? null : (Integer) playerSession.getAttribute("currentGamePlayerId");
        if (gameId == null) {
            resp.sendRedirect(req.getContextPath() + "/Players/storyLookup");
            return;
        }
        if (playerId == null) {
            resp.sendRedirect(req.getContextPath() + "/Players/selectCharacter");
            return;
        }

        GamePlayer player = gamePlayerDao.findById(gameId, playerId);
        if (player == null) {
            playerSession.removeAttribute("currentGamePlayerId");
            resp.sendRedirect(req.getContextPath() + "/Players/selectCharacter");
            return;
        }

        req.setAttribute("player", player);
        req.setAttribute("saved", playerSession.getAttribute("playerNotesSaved"));
        playerSession.removeAttribute("playerNotesSaved");
        req.getRequestDispatcher("/jsp/Players/myCharacter.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession playerSession = req.getSession(false);
        Integer gameId = playerSession == null ? null : (Integer) playerSession.getAttribute("currentGameId");
        Integer playerId = playerSession == null ? null : (Integer) playerSession.getAttribute("currentGamePlayerId");
        if (gameId == null) {
            resp.sendRedirect(req.getContextPath() + "/Players/storyLookup");
            return;
        }
        if (playerId == null) {
            resp.sendRedirect(req.getContextPath() + "/Players/selectCharacter");
            return;
        }

        String notes = req.getParameter("notes");
        if (notes == null || notes.length() > GamePlayer.MAX_NOTES_LENGTH) {
            GamePlayer player = gamePlayerDao.findById(gameId, playerId);
            if (player == null) {
                playerSession.removeAttribute("currentGamePlayerId");
                resp.sendRedirect(req.getContextPath() + "/Players/selectCharacter");
                return;
            }
            req.setAttribute("player", player);
            req.setAttribute("error", "Notes must be 5,000 characters or fewer.");
            req.getRequestDispatcher("/jsp/Players/myCharacter.jsp").forward(req, resp);
            return;
        }

        try {
            gamePlayerDao.saveNotes(gameId, playerId, notes);
            GamePlayer player = gamePlayerDao.findById(gameId, playerId);
            if (player == null) {
                playerSession.removeAttribute("currentGamePlayerId");
                resp.sendRedirect(req.getContextPath() + "/Players/selectCharacter");
                return;
            }
            playerSession.setAttribute("playerNotesSaved", true);
            resp.sendRedirect(req.getContextPath() + "/Players/characters?id="
                    + player.getCharacter().getId());
        } catch (IllegalArgumentException e) {
            playerSession.removeAttribute("currentGamePlayerId");
            resp.sendRedirect(req.getContextPath() + "/Players/selectCharacter");
        } catch (RuntimeException e) {
            throw new ServletException("Unable to save player notes", e);
        }
    }
}
