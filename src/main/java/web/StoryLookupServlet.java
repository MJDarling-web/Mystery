package web;

import entity.Game;
import persistence.GameDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/Players/storyLookup")
public class StoryLookupServlet extends HttpServlet {

    private GameDao gameDao;

    @Override
    public void init() throws ServletException {
        gameDao = new GameDao();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/jsp/Players/storyLookup.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String joinCode = req.getParameter("gameCode");
        if (joinCode == null || joinCode.isBlank()) {
            req.setAttribute("error", "Please enter a game code.");
            req.getRequestDispatcher("/jsp/Players/storyLookup.jsp").forward(req, resp);
            return;
        }

        Game game = gameDao.findByJoinCode(joinCode);
        if (game == null) {
            req.setAttribute("error", "No game found for that code.");
            req.getRequestDispatcher("/jsp/Players/storyLookup.jsp").forward(req, resp);
            return;
        }

        HttpSession session = req.getSession(true);
        session.setAttribute("currentGameId", game.getId());
        session.setAttribute("currentStoryId", game.getStory().getId());
        session.removeAttribute("currentGamePlayerId");

        resp.sendRedirect(req.getContextPath() + "/Players/selectCharacter");
    }
}
