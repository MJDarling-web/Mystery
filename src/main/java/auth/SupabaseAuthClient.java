package auth;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

final class SupabaseAuthClient {

    private static final int TIMEOUT_MILLIS = 10000;
    private final String projectUrl;
    private final String publicApiKey;

    private SupabaseAuthClient(String projectUrl, String publicApiKey) {
        this.projectUrl = projectUrl;
        this.publicApiKey = publicApiKey;
    }

    static SupabaseAuthClient fromEnvironment() {
        String projectUrl = requiredEnvironmentVariable("SUPABASE_URL");
        String publicApiKey = requiredEnvironmentVariable("SUPABASE_ANON_KEY");
        if (!projectUrl.matches("https://[^/]+/?")
                && !projectUrl.matches("http://(localhost|127\\.0\\.0\\.1)(:[0-9]+)?/?")) {
            throw new IllegalArgumentException(
                    "SUPABASE_URL must be an HTTPS project URL or a localhost URL for local development");
        }
        return new SupabaseAuthClient(projectUrl.replaceAll("/$", ""), publicApiKey);
    }

    static Set<UUID> adminIdsFromEnvironment() {
        String configuredIds = requiredEnvironmentVariable("SUPABASE_ADMIN_USER_IDS");
        Set<UUID> ids = new HashSet<>();
        for (String id : configuredIds.split(",")) {
            try {
                ids.add(UUID.fromString(id.trim()));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "SUPABASE_ADMIN_USER_IDS must contain comma-separated Supabase user UUIDs", e);
            }
        }
        if (ids.isEmpty()) {
            throw new IllegalArgumentException("SUPABASE_ADMIN_USER_IDS must not be empty");
        }
        return ids;
    }

    AuthenticatedUser signIn(String email, String password)
            throws IOException, InvalidCredentialsException {
        JsonObject credentials = new JsonObject();
        credentials.addProperty("email", email);
        credentials.addProperty("password", password);
        JsonObject tokens = post("/auth/v1/token?grant_type=password", credentials, null);

        if (!tokens.has("access_token") || !tokens.get("access_token").isJsonPrimitive()) {
            throw new IOException("Supabase response did not contain an access token");
        }
        String accessToken = tokens.get("access_token").getAsString();
        JsonObject user = get("/auth/v1/user", accessToken);
        if (!user.has("id") || !user.get("id").isJsonPrimitive()) {
            throw new IOException("Supabase response did not contain a user ID");
        }

        UUID userId;
        try {
            userId = UUID.fromString(user.get("id").getAsString());
        } catch (IllegalArgumentException e) {
            throw new IOException("Supabase returned an invalid user ID", e);
        }
        String userEmail = user.has("email") && !user.get("email").isJsonNull()
                ? user.get("email").getAsString()
                : null;
        return new AuthenticatedUser(userId, userEmail);
    }

    private JsonObject post(String path, JsonObject body, String bearerToken)
            throws IOException, InvalidCredentialsException {
        HttpURLConnection connection = openConnection(path, "POST", bearerToken);
        connection.setDoOutput(true);
        connection.setRequestProperty("Content-Type", "application/json");
        try (OutputStream output = connection.getOutputStream()) {
            output.write(body.toString().getBytes(StandardCharsets.UTF_8));
        }
        return readJsonResponse(connection, true);
    }

    private JsonObject get(String path, String bearerToken)
            throws IOException, InvalidCredentialsException {
        return readJsonResponse(openConnection(path, "GET", bearerToken), false);
    }

    private HttpURLConnection openConnection(String path, String method, String bearerToken)
            throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(projectUrl + path).openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setRequestMethod(method);
        connection.setConnectTimeout(TIMEOUT_MILLIS);
        connection.setReadTimeout(TIMEOUT_MILLIS);
        connection.setRequestProperty("apikey", publicApiKey);
        connection.setRequestProperty("Accept", "application/json");
        if (bearerToken != null) {
            connection.setRequestProperty("Authorization", "Bearer " + bearerToken);
        }
        return connection;
    }

    private JsonObject readJsonResponse(HttpURLConnection connection, boolean credentialsRequest)
            throws IOException, InvalidCredentialsException {
        try {
            int status = connection.getResponseCode();
            if (status == HttpURLConnection.HTTP_UNAUTHORIZED
                    || (credentialsRequest && status == HttpURLConnection.HTTP_BAD_REQUEST)) {
                throw new InvalidCredentialsException();
            }
            if (status < 200 || status >= 300) {
                throw new IOException("Supabase Auth returned HTTP " + status);
            }
            try (InputStream input = connection.getInputStream();
                 BufferedReader reader = new BufferedReader(
                         new InputStreamReader(input, StandardCharsets.UTF_8))) {
                JsonObject result = JsonParser.parseReader(reader).getAsJsonObject();
                return result;
            } catch (RuntimeException e) {
                throw new IOException("Supabase Auth returned an invalid response", e);
            }
        } finally {
            connection.disconnect();
        }
    }

    private static String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " must be configured");
        }
        return value.trim();
    }

    static final class AuthenticatedUser {
        private final UUID id;
        private final String email;

        private AuthenticatedUser(UUID id, String email) {
            this.id = id;
            this.email = email;
        }

        UUID getId() {
            return id;
        }

        String getEmail() {
            return email;
        }
    }

    static final class InvalidCredentialsException extends Exception {
    }
}
