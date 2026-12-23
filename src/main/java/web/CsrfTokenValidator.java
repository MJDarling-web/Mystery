package web;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

final class CsrfTokenValidator {
    private CsrfTokenValidator() {
    }

    static boolean isValid(HttpServletRequest request) throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        String expected = session == null ? null : (String) session.getAttribute("csrfToken");
        String submitted;
        String contentType = request.getContentType();
        if (contentType != null && contentType.toLowerCase(Locale.ROOT).startsWith("multipart/form-data")) {
            Part csrfPart = request.getPart("csrfToken");
            if (csrfPart == null || csrfPart.getSize() > 1024) {
                return false;
            }
            try (InputStream input = csrfPart.getInputStream()) {
                submitted = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            }
        } else {
            submitted = request.getParameter("csrfToken");
        }
        return expected != null && submitted != null
                && MessageDigest.isEqual(
                        expected.getBytes(StandardCharsets.UTF_8),
                        submitted.getBytes(StandardCharsets.UTF_8));
    }
}
