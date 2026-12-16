package web;

import persistence.GameDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet(urlPatterns = {"/Players/playersSubmitFoundClue"})
public class PlayersSubmitFoundClueServlet extends HttpServlet {
    private final GameDao gameDao = new GameDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer gameId = currentGameId(req);
        if (gameId == null) {
            resp.sendRedirect(req.getContextPath() + "/Players/storyLookup");
            return;
        }
        req.getRequestDispatcher("/jsp/Players/playersSubmitFoundClue.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer gameId = currentGameId(req);
        if (gameId == null) {
            resp.sendRedirect(req.getContextPath() + "/Players/storyLookup");
            return;
        }

        String clueCode = req.getParameter("clueCode");
        if (clueCode == null || clueCode.isBlank()) {
            showInvalidClue(req, resp);
            return;
        }

        int clueId;
        try {
            clueId = Integer.parseInt(clueCode.trim());
        } catch (NumberFormatException e) {
            showInvalidClue(req, resp);
            return;
        }

        if (!gameDao.revealClue(gameId, clueId)) {
            showInvalidClue(req, resp);
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/Players/playersDashboard");
    }

    private static Integer currentGameId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (Integer) session.getAttribute("currentGameId");
    }

    private void showInvalidClue(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("error", "Sorry, that clue can't be found for this game.");
        req.getRequestDispatcher("/jsp/Players/playersSubmitFoundClue.jsp").forward(req, resp);
    }
}
