package web;

import dto.ClueDraft;
import dto.StoryDraft;
import javax.servlet.annotation.WebServlet;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.*;
import javax.servlet.ServletException;
import java.io.IOException;

@WebServlet("/Host/hostCreateClues")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class HostCreateCluesServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        StoryDraft draft = (StoryDraft) req.getSession().getAttribute("draft");
        if (draft == null) { resp.sendRedirect(req.getContextPath()+"/Host/hostCreateNewStory"); return; }
        req.setAttribute("draft", draft);
        req.getRequestDispatcher("/jsp/Host/hostCreateClues.jsp").forward(req, resp);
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
            String title = t(req.getParameter("title"));
            String desc  = t(req.getParameter("description"));
            if (title == null || title.isEmpty()) {
                req.setAttribute("uploadError", "Enter a clue title before adding the clue.");
                req.setAttribute("draft", draft);
                req.getRequestDispatcher("/jsp/Host/hostCreateClues.jsp").forward(req, resp);
                return;
            }
            String url;
            try {
                url = ImageUploadSupport.resolveImageUrl(req, "imageUrl");
            } catch (IllegalArgumentException e) {
                req.setAttribute("uploadError", e.getMessage());
                req.setAttribute("draft", draft);
                req.getRequestDispatcher("/jsp/Host/hostCreateClues.jsp").forward(req, resp);
                return;
            } catch (IOException | IllegalStateException e) {
                getServletContext().log("Clue image upload failed", e);
                req.setAttribute("uploadError", "The image could not be uploaded. Check the storage configuration and try again.");
                req.setAttribute("draft", draft);
                req.getRequestDispatcher("/jsp/Host/hostCreateClues.jsp").forward(req, resp);
                return;
            }
            draft.addClue(new ClueDraft(title, desc, url));
            resp.sendRedirect(req.getContextPath()+"/Host/hostCreateClues");
        } else if ("remove".equals(action)) {
            try { draft.removeClue(Integer.parseInt(req.getParameter("index"))); } catch (Exception ignored) {}
            resp.sendRedirect(req.getContextPath()+"/Host/hostCreateClues");
        } else if ("next".equals(action)) {
            resp.sendRedirect(req.getContextPath()+"/Host/hostCreateCharacters");
        } else {
            resp.sendRedirect(req.getContextPath()+"/Host/hostCreateClues");
        }
    }

    private String t(String v){ return v==null? null : v.trim(); }
}
