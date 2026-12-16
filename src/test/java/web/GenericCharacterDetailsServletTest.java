package web;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class GenericCharacterDetailsServletTest {

    @Test
    void forwardsToAnExistingCharacterDetailsJsp() {
        Path jsp = Path.of("src/main/webapp").resolve(
                GenericCharacterDetailsServlet.CHARACTER_DETAILS_JSP.substring(1));

        assertTrue(Files.isRegularFile(jsp), "Character details JSP must exist at the servlet forward path");
    }
}
