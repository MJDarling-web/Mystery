package web;

import persistence.GameDao;
import service.ClueQrService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@WebServlet("/Host/clueQr")
public class HostClueQrServlet extends HttpServlet {
    private final GameDao gameDao = new GameDao();
    private final ClueQrService clueQrService = new ClueQrService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String gameCode = req.getParameter("game");
        int clueId;
        try {
            clueId = Integer.parseInt(req.getParameter("clue"));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if (gameCode == null || !gameCode.matches("[A-Za-z0-9]{8}")
                || gameDao.findGameForClueScan(gameCode, clueId) == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String origin = req.getScheme() + "://" + req.getServerName();
        int port = req.getServerPort();
        if (!(("http".equalsIgnoreCase(req.getScheme()) && port == 80)
                || ("https".equalsIgnoreCase(req.getScheme()) && port == 443))) {
            origin += ":" + port;
        }
        String target = origin + req.getContextPath() + "/Players/scanClue?game="
                + gameCode.toUpperCase() + "&clue=" + clueId;
        try {
            byte[] png = clueQrService.createPng(target, 320, 320);
            resp.setContentType("image/png");
            resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
            resp.setHeader("Cache-Control", "private, max-age=300");
            resp.setHeader("X-Content-Type-Options", "nosniff");
            resp.setContentLength(png.length);
            resp.getOutputStream().write(png);
        } catch (IllegalArgumentException e) {
            throw new ServletException("Unable to create clue QR code.", e);
        }
    }
}
