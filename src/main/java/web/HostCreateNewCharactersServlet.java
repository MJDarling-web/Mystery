package web;

import dto.CharacterDraft;
import dto.StoryDraft;
import javax.servlet.annotation.WebServlet;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.*;
import javax.servlet.ServletException;
import java.io.IOException;

@WebServlet("/Host/hostCreateCharacters")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class HostCreateNewCharactersServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        StoryDraft draft = (StoryDraft) req.getSession().getAttribute("draft");
        if (draft == null) { resp.sendRedirect(req.getContextPath()+"/Host/hostCreateNewStory"); return; }
        req.setAttribute("draft", draft);
        req.getRequestDispatcher("/jsp/Host/hostCreateCharacters.jsp").forward(req, resp);
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!CsrfTokenValidator.isValid(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        StoryDraft draft = (StoryDraft) req.getSession().getAttribute("draft");
        if (draft == null) { resp.sendRedirect(req.getContextPath()+"/Host/hostCreateNewStory"); return; }

        String action = req.getParameter("action");
        if ("add".equals(action)) {
            String name = t(req.getParameter("name"));
            String role = t(req.getParameter("role"));
            String bio  = t(req.getParameter("bio"));
            boolean guilty   = "true".equalsIgnoreCase(req.getParameter("guilty"));
            boolean murdered = "true".equalsIgnoreCase(req.getParameter("murdered"));
            if (name == null || name.isEmpty()) {
                req.setAttribute("uploadError", "Enter a character name before adding the character.");
                req.setAttribute("draft", draft);
                req.getRequestDispatcher("/jsp/Host/hostCreateCharacters.jsp").forward(req, resp);
                return;
            }
            String imageUrl;
            try {
                imageUrl = ImageUploadSupport.resolveImageUrl(req, "imageUrl");
            } catch (IllegalArgumentException e) {
                req.setAttribute("uploadError", e.getMessage());
                req.setAttribute("draft", draft);
                req.getRequestDispatcher("/jsp/Host/hostCreateCharacters.jsp").forward(req, resp);
                return;
            } catch (IOException | IllegalStateException e) {
                getServletContext().log("Character image upload failed", e);
                req.setAttribute("uploadError", "The image could not be uploaded. Check the storage configuration and try again.");
                req.setAttribute("draft", draft);
                req.getRequestDispatcher("/jsp/Host/hostCreateCharacters.jsp").forward(req, resp);
                return;
            }
            draft.addCharacter(new CharacterDraft(name, role, bio, guilty, murdered, imageUrl));
            resp.sendRedirect(req.getContextPath()+"/Host/hostCreateCharacters");
        } else if ("remove".equals(action)) {
            try { draft.removeCharacter(Integer.parseInt(req.getParameter("index"))); } catch (Exception ignored) {}
            resp.sendRedirect(req.getContextPath()+"/Host/hostCreateCharacters");
        } else if ("next".equals(action)) {
            resp.sendRedirect(req.getContextPath()+"/Host/hostEditFinishedStory");
        } else {
            resp.sendRedirect(req.getContextPath()+"/Host/hostCreateCharacters");
        }
    }

    private String t(String v){ return v==null? null : v.trim(); }
}
