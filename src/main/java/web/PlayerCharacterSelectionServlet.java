package web;

import entity.Character;
import entity.GamePlayer;
import persistence.GamePlayerDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/Players/selectCharacter")
public class PlayerCharacterSelectionServlet extends HttpServlet {

    private final GamePlayerDao gamePlayerDao = new GamePlayerDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession playerSession = req.getSession(false);
        Integer gameId = playerSession == null ? null : (Integer) playerSession.getAttribute("currentGameId");
        if (gameId == null) {
            resp.sendRedirect(req.getContextPath() + "/Players/storyLookup");
            return;
        }

        List<Character> characters = gamePlayerDao.getCharactersForGame(gameId);
        if (characters.isEmpty()) {
            req.setAttribute("error", "This game does not have any characters to select yet.");
        }
        req.setAttribute("characters", characters);
        req.getRequestDispatcher("/jsp/Players/selectCharacter.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession playerSession = req.getSession(false);
        Integer gameId = playerSession == null ? null : (Integer) playerSession.getAttribute("currentGameId");
        if (gameId == null) {
            resp.sendRedirect(req.getContextPath() + "/Players/storyLookup");
            return;
        }

        int characterId;
        try {
            characterId = Integer.parseInt(req.getParameter("characterId"));
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Please select a character from this game.");
            req.setAttribute("characters", gamePlayerDao.getCharactersForGame(gameId));
            req.getRequestDispatcher("/jsp/Players/selectCharacter.jsp").forward(req, resp);
            return;
        }

        try {
            GamePlayer player = gamePlayerDao.getOrCreate(gameId, characterId);
            playerSession.setAttribute("currentGamePlayerId", player.getId());
            resp.sendRedirect(req.getContextPath() + "/Players/playersDashboard");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", "Please select a character from this game.");
            req.setAttribute("characters", gamePlayerDao.getCharactersForGame(gameId));
            req.getRequestDispatcher("/jsp/Players/selectCharacter.jsp").forward(req, resp);
        } catch (RuntimeException e) {
            throw new ServletException("Unable to select your character", e);
        }
    }
}
