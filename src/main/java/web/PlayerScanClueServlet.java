package web;

import entity.Game;
import persistence.GameDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

@WebServlet("/Players/scanClue")
public class PlayerScanClueServlet extends HttpServlet {
    private final GameDao gameDao = new GameDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Game game = findGame(req);
        Integer clueId = parseClueId(req.getParameter("clue"));
        if (game == null || clueId == null
                || gameDao.findGameForClueScan(game.getJoinCode(), clueId) == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "This clue is not available in that game.");
            return;
        }

        HttpSession session = req.getSession();
        Integer previousGameId = (Integer) session.getAttribute("currentGameId");
        if (previousGameId == null || previousGameId != game.getId()) {
            session.removeAttribute("currentGamePlayerId");
        }
        session.setAttribute("currentGameId", game.getId());
        session.setAttribute("currentStoryId", game.getStory().getId());
        session.setAttribute("pendingScannedClueId", clueId);
        String token = UUID.randomUUID().toString();
        session.setAttribute("scanClueCsrfToken", token);
        req.setAttribute("clueId", clueId);
        req.setAttribute("gameCode", game.getJoinCode());
        req.setAttribute("csrfToken", token);
        req.getRequestDispatcher("/jsp/Players/scanClue.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        String expectedToken = session == null ? null : (String) session.getAttribute("scanClueCsrfToken");
        String submittedToken = req.getParameter("csrfToken");
        Integer pendingClueId = session == null ? null : (Integer) session.getAttribute("pendingScannedClueId");
        Integer postedClueId = parseClueId(req.getParameter("clue"));
        Integer gameId = session == null ? null : (Integer) session.getAttribute("currentGameId");
        String gameCode = req.getParameter("game");
        Game scannedGame = gameCode == null || pendingClueId == null
                ? null : gameDao.findGameForClueScan(gameCode, pendingClueId);
        if (expectedToken == null || submittedToken == null
                || !MessageDigest.isEqual(expectedToken.getBytes(StandardCharsets.UTF_8),
                submittedToken.getBytes(StandardCharsets.UTF_8))
                || pendingClueId == null || !pendingClueId.equals(postedClueId)
                || gameId == null || scannedGame == null || scannedGame.getId() != gameId) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Please scan the clue QR code again.");
            return;
        }

        session.removeAttribute("scanClueCsrfToken");
        session.removeAttribute("pendingScannedClueId");
        if (!gameDao.revealClue(gameId, pendingClueId)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "This clue is not available in that game.");
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/Players/playersDashboard");
    }

    private Game findGame(HttpServletRequest req) {
        String gameCode = req.getParameter("game");
        if (gameCode == null || !gameCode.matches("[A-Za-z0-9]{8}")) {
            return null;
        }
        return gameDao.findByJoinCode(gameCode);
    }

    private static Integer parseClueId(String value) {
        try {
            int clueId = Integer.parseInt(value);
            return clueId > 0 ? clueId : null;
        } catch (NumberFormatException | NullPointerException e) {
            return null;
        }
    }
}
