package service;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class WeatherDialogueServiceTest {

    @Test
    void createsAnAtmosphericGameIntroductionFromCurrentWeather() throws IOException {
        WeatherDialogueService service = new WeatherDialogueService(
                location -> new WeatherDialogueService.CurrentWeather(68, "light rain"));

        String dialogue = service.createDialogue("Portland, Oregon");

        assertTrue(dialogue.contains("Portland, Oregon"));
        assertTrue(dialogue.contains("light rain"));
        assertTrue(dialogue.contains("68°F"));
    }

    @Test
    void reportsWhenAStoryHasNoWeatherLocation() throws IOException {
        AtomicBoolean providerCalled = new AtomicBoolean();
        WeatherDialogueService service = new WeatherDialogueService(location -> {
            providerCalled.set(true);
            return new WeatherDialogueService.CurrentWeather(68, "clear sky");
        });

        String dialogue = service.createDialogue("  ");

        assertFalse(providerCalled.get());
        assertEquals(WeatherDialogueService.NO_LOCATION_MESSAGE, dialogue);
    }

    @Test
    void doesNotHideWeatherProviderFailures() {
        WeatherDialogueService service = new WeatherDialogueService(location -> {
            throw new IOException("Weather service unavailable");
        });

        IOException error = assertThrows(IOException.class,
                () -> service.createDialogue("Portland, Oregon"));

        assertEquals("Weather service unavailable", error.getMessage());
    }
}
