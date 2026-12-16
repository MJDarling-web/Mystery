package service;

import java.io.IOException;
import java.util.Objects;

public class WeatherDialogueService {
    public static final String NO_LOCATION_MESSAGE =
            "Weather introduction unavailable: add a city or region to this story to enable local weather.";
    public static final String WEATHER_UNAVAILABLE_MESSAGE =
            "Weather introduction unavailable right now. The game can still be played as usual.";

    private final WeatherProvider weatherProvider;

    public WeatherDialogueService(WeatherProvider weatherProvider) {
        this.weatherProvider = Objects.requireNonNull(weatherProvider);
    }

    public String createDialogue(String location) throws IOException {
        if (location == null || location.trim().isEmpty()) {
            return NO_LOCATION_MESSAGE;
        }

        CurrentWeather weather = weatherProvider.currentWeather(location.trim());
        return "In " + location.trim() + ", " + weather.getCondition()
                + " settles over the gathering at " + weather.getTemperatureFahrenheit()
                + "°F. As the night unfolds, even the weather seems to be keeping a secret.";
    }

    @FunctionalInterface
    public interface WeatherProvider {
        CurrentWeather currentWeather(String location) throws IOException;
    }

    public static final class CurrentWeather {
        private final int temperatureFahrenheit;
        private final String condition;

        public CurrentWeather(int temperatureFahrenheit, String condition) {
            this.temperatureFahrenheit = temperatureFahrenheit;
            this.condition = Objects.requireNonNull(condition);
        }

        public int getTemperatureFahrenheit() {
            return temperatureFahrenheit;
        }

        public String getCondition() {
            return condition;
        }
    }
}
