package service;

import javax.servlet.http.Part;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public final class SupabaseImageStorage {
    public static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;
    private static final String BUCKET = "story-images";
    private static final int TIMEOUT_MILLIS = 15000;

    public String upload(Part part) throws IOException {
        if (part == null || part.getSize() == 0) {
            return null;
        }
        if (part.getSize() > MAX_IMAGE_SIZE) {
            throw new IllegalArgumentException("Images must be 5 MB or smaller.");
        }

        byte[] image;
        try (java.io.InputStream input = part.getInputStream()) {
            image = input.readAllBytes();
        }
        if (image.length == 0) {
            return null;
        }
        if (image.length > MAX_IMAGE_SIZE) {
            throw new IllegalArgumentException("Images must be 5 MB or smaller.");
        }

        ImageType imageType = ImageType.detect(image);
        if (imageType == null) {
            throw new IllegalArgumentException("Choose a JPEG, PNG, GIF, or WebP image.");
        }

        String projectUrl = requiredEnvironmentVariable("SUPABASE_URL");
        String secretKey = requiredEnvironmentVariable("SUPABASE_STORAGE_SECRET_KEY");
        if (!projectUrl.matches("https://[^/]+")) {
            throw new IllegalStateException("SUPABASE_URL must be an HTTPS project URL.");
        }

        String objectName = UUID.randomUUID() + "." + imageType.extension;
        HttpURLConnection connection = (HttpURLConnection) new URL(
                projectUrl + "/storage/v1/object/" + BUCKET + "/" + objectName).openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setRequestMethod("POST");
        connection.setConnectTimeout(TIMEOUT_MILLIS);
        connection.setReadTimeout(TIMEOUT_MILLIS);
        connection.setDoOutput(true);
        connection.setFixedLengthStreamingMode(image.length);
        connection.setRequestProperty("apikey", secretKey);
        if (!secretKey.startsWith("sb_secret_")) {
            connection.setRequestProperty("Authorization", "Bearer " + secretKey);
        }
        connection.setRequestProperty("Content-Type", imageType.contentType);
        connection.setRequestProperty("Cache-Control", "public, max-age=31536000, immutable");
        try {
            try (OutputStream output = connection.getOutputStream()) {
                output.write(image);
            }
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                throw new IOException("Supabase Storage returned HTTP " + status);
            }
            return projectUrl + "/storage/v1/object/public/" + BUCKET + "/" + objectName;
        } finally {
            connection.disconnect();
        }
    }

    private static String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(name + " must be configured on the server.");
        }
        return value.trim();
    }

    private enum ImageType {
        JPEG("jpg", "image/jpeg"),
        PNG("png", "image/png"),
        GIF("gif", "image/gif"),
        WEBP("webp", "image/webp");

        private final String extension;
        private final String contentType;

        ImageType(String extension, String contentType) {
            this.extension = extension;
            this.contentType = contentType;
        }

        private static ImageType detect(byte[] data) {
            if (data.length >= 3 && (data[0] & 0xff) == 0xff
                    && (data[1] & 0xff) == 0xd8 && (data[2] & 0xff) == 0xff) {
                return JPEG;
            }
            if (data.length >= 8 && (data[0] & 0xff) == 0x89
                    && matches(data, 1, "PNG\r\n\u001a\n")) {
                return PNG;
            }
            if (data.length >= 6 && (matches(data, 0, "GIF87a") || matches(data, 0, "GIF89a"))) {
                return GIF;
            }
            if (data.length >= 12 && matches(data, 0, "RIFF") && matches(data, 8, "WEBP")) {
                return WEBP;
            }
            return null;
        }

        private static boolean matches(byte[] data, int offset, String value) {
            byte[] expected = value.getBytes(StandardCharsets.US_ASCII);
            if (offset + expected.length > data.length) {
                return false;
            }
            for (int i = 0; i < expected.length; i++) {
                if (data[offset + i] != expected[i]) {
                    return false;
                }
            }
            return true;
        }
    }
}
