package service;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class OpenMeteoWeatherProvider implements WeatherDialogueService.WeatherProvider {
    private static final int TIMEOUT_MILLIS = 4000;

    @Override
    public WeatherDialogueService.CurrentWeather currentWeather(String location) throws IOException {
        JSONObject geocoding = getJson("https://geocoding-api.open-meteo.com/v1/search?name="
                + URLEncoder.encode(location, StandardCharsets.UTF_8)
                + "&count=1&language=en&format=json");
        JSONArray results = geocoding.optJSONArray("results");
        if (results == null || results.length() == 0) {
            throw new IOException("No weather location matched: " + location);
        }

        JSONObject place = results.getJSONObject(0);
        String forecastUrl = "https://api.open-meteo.com/v1/forecast?latitude="
                + place.getDouble("latitude")
                + "&longitude=" + place.getDouble("longitude")
                + "&current=temperature_2m,weather_code"
                + "&temperature_unit=fahrenheit&timezone=auto";
        JSONObject current = getJson(forecastUrl).getJSONObject("current");
        int temperatureFahrenheit = (int) Math.round(current.getDouble("temperature_2m"));
        String condition = describeWeatherCode(current.getInt("weather_code"));
        return new WeatherDialogueService.CurrentWeather(temperatureFahrenheit, condition);
    }

    private static JSONObject getJson(String address) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(TIMEOUT_MILLIS);
        connection.setReadTimeout(TIMEOUT_MILLIS);
        connection.setRequestProperty("Accept", "application/json");
        try {
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                throw new IOException("Weather service returned HTTP " + status);
            }
            try (InputStream input = connection.getInputStream()) {
                return new JSONObject(new String(input.readAllBytes(), StandardCharsets.UTF_8));
            }
        } finally {
            connection.disconnect();
        }
    }

    private static String describeWeatherCode(int code) throws IOException {
        if (code == 0) return "clear skies";
        if (code <= 3) return "cloudy skies";
        if (code == 45 || code == 48) return "fog";
        if (code >= 51 && code <= 57) return "drizzle";
        if (code >= 61 && code <= 67 || code >= 80 && code <= 82) return "rain";
        if (code >= 71 && code <= 77 || code == 85 || code == 86) return "snow";
        if (code == 95 || code == 96 || code == 99) return "thunderstorms";
        throw new IOException("Weather service returned an unknown weather code: " + code);
    }
}
