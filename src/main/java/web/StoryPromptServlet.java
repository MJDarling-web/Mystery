package web;

import org.json.JSONObject;
import service.StoryPromptBuilder;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@WebServlet("/Host/storyPrompt")
public class StoryPromptServlet extends HttpServlet {
    private final StoryPromptBuilder promptBuilder = new StoryPromptBuilder();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!validCsrfToken(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            String prompt = promptBuilder.build(
                    req.getParameter("genre"),
                    req.getParameter("setting"),
                    req.getParameter("tone"),
                    req.getParameter("centralSecret"));
            resp.setContentType("application/json");
            resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
            resp.getWriter().write(new JSONObject().put("prompt", prompt).toString());
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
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
