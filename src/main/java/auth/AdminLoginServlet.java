package auth;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Set;
import java.util.UUID;

@WebServlet("/auth/login-admin")
public class AdminLoginServlet extends HttpServlet {

    private static final SecureRandom RANDOM = new SecureRandom();
    private SupabaseAuthClient authClient;
    private Set<UUID> adminUserIds;

    @Override
    public void init() throws ServletException {
        try {
            authClient = SupabaseAuthClient.fromEnvironment();
            adminUserIds = SupabaseAuthClient.adminIdsFromEnvironment();
        } catch (IllegalArgumentException e) {
            throw new ServletException("Invalid Supabase authentication configuration", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && Boolean.TRUE.equals(session.getAttribute("isAdmin"))) {
            resp.sendRedirect(req.getContextPath() + "/Host/adminDashboard");
            return;
        }

        session = req.getSession(true);
        session.setAttribute("csrfToken", newCsrfToken());
        resp.setHeader("Cache-Control", "no-store");
        req.getRequestDispatcher("/jsp/auth/adminLogin.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        String expectedToken = session == null ? null : (String) session.getAttribute("csrfToken");
        String submittedToken = req.getParameter("csrfToken");
        if (!sameToken(expectedToken, submittedToken)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String email = req.getParameter("email");
        String password = req.getParameter("password");
        if (email == null || password == null || email.length() > 320 || password.length() > 4096) {
            showError(req, resp, "Unable to sign in. Check your credentials or contact an administrator.");
            return;
        }

        try {
            SupabaseAuthClient.AuthenticatedUser user = authClient.signIn(email.trim(), password);
            if (!adminUserIds.contains(user.getId())) {
                showError(req, resp, "Unable to sign in. Check your credentials or contact an administrator.");
                return;
            }

            if (session != null) {
                session.invalidate();
            }
            HttpSession authenticatedSession = req.getSession(true);
            authenticatedSession.setMaxInactiveInterval(30 * 60);
            authenticatedSession.setAttribute("isAdmin", true);
            authenticatedSession.setAttribute("authenticatedUsername",
                    user.getEmail() == null || user.getEmail().isBlank() ? "Admin" : user.getEmail());
            authenticatedSession.setAttribute("csrfToken", newCsrfToken());
            resp.sendRedirect(req.getContextPath() + "/Host/adminDashboard");
        } catch (SupabaseAuthClient.InvalidCredentialsException e) {
            showError(req, resp, "Unable to sign in. Check your credentials or contact an administrator.");
        } catch (IOException e) {
            getServletContext().log("Supabase authentication request failed", e);
            resp.sendError(HttpServletResponse.SC_BAD_GATEWAY,
                    "Authentication is temporarily unavailable. Please try again.");
        }
    }

    private void showError(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        HttpSession session = req.getSession(true);
        session.setAttribute("csrfToken", newCsrfToken());
        req.setAttribute("loginError", message);
        resp.setHeader("Cache-Control", "no-store");
        req.getRequestDispatcher("/jsp/auth/adminLogin.jsp").forward(req, resp);
    }

    private static String newCsrfToken() {
        byte[] token = new byte[32];
        RANDOM.nextBytes(token);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(token);
    }

    private static boolean sameToken(String expected, String submitted) {
        if (expected == null || submitted == null) {
            return false;
        }
        return java.security.MessageDigest.isEqual(
                expected.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                submitted.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
