package web;

import persistence.GameDao;
import entity.Game;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import service.OpenMeteoWeatherProvider;
import service.WeatherDialogueService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@WebServlet("/Host/game")
public class HostGameServlet extends HttpServlet {
    private final GameDao gameDao = new GameDao();
    private final WeatherDialogueService weatherDialogueService =
            new WeatherDialogueService(new OpenMeteoWeatherProvider());
    private static final Logger logger = LogManager.getLogger(HostGameServlet.class);

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!validCsrfToken(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String action = req.getParameter("action");
        try {
            if ("start".equals(action)) {
                int storyId = Integer.parseInt(req.getParameter("storyId"));
                Game game = gameDao.createGame(storyId);
                String weatherDialogue;
                try {
                    weatherDialogue = weatherDialogueService.createDialogue(game.getStory().getWeatherLocation());
                } catch (IOException | RuntimeException e) {
                    logger.error("Unable to generate weather introduction for game {}", game.getId(), e);
                    weatherDialogue = WeatherDialogueService.WEATHER_UNAVAILABLE_MESSAGE;
                }
                gameDao.saveWeatherDialogue(game.getId(), weatherDialogue);
                resp.sendRedirect(req.getContextPath() + "/Host/adminDashboard?createdGameCode="
                        + game.getJoinCode());
                return;
            }
            if ("selectScene".equals(action)) {
                int gameId = Integer.parseInt(req.getParameter("gameId"));
                String sceneValue = req.getParameter("sceneId");
                Integer sceneId = sceneValue == null || sceneValue.isBlank()
                        ? null
                        : Integer.valueOf(sceneValue);
                gameDao.setActiveScene(gameId, sceneId);
                resp.sendRedirect(req.getContextPath() + "/Host/adminDashboard");
                return;
            }
            if ("reset".equals(action)) {
                gameDao.resetGame(Integer.parseInt(req.getParameter("gameId")));
                resp.sendRedirect(req.getContextPath() + "/Host/adminDashboard");
                return;
            }
            if ("delete".equals(action)) {
                gameDao.deleteGame(Integer.parseInt(req.getParameter("gameId")));
                resp.sendRedirect(req.getContextPath() + "/Host/adminDashboard");
                return;
            }
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid game or scene selection.");
            return;
        }

        resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unsupported game action.");
    }

    private static boolean validCsrfToken(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        String expected = session == null ? null : (String) session.getAttribute("csrfToken");
        String submitted = req.getParameter("csrfToken");
        return expected != null && submitted != null
                && MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                submitted.getBytes(StandardCharsets.UTF_8));
    }
}
