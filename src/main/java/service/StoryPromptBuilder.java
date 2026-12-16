package service;

public class StoryPromptBuilder {
    public static final int MAX_FIELD_LENGTH = 200;

    public String build(String genre, String setting, String tone, String centralSecret) {
        return "Create an original murder-mystery story concept using the ideas below. "
                + "Do not imitate an existing book, film, game, or author's style.\n\n"
                + "Genre: " + valueOrDefault(genre, "murder mystery") + "\n"
                + "Setting: " + valueOrDefault(setting, "a memorable location") + "\n"
                + "Tone: " + valueOrDefault(tone, "suspenseful and intriguing") + "\n"
                + "Central secret or twist: " + valueOrDefault(centralSecret, "invent a surprising but fair-play secret") + "\n\n"
                + "Return a compact, party-ready outline with:\n"
                + "1. A title and a 2-3 sentence story description.\n"
                + "2. A clear, solvable central crime and its true solution, kept separate from the public description.\n"
                + "3. A cast of 4-6 suspects, each with a role, short bio, motive, and secret.\n"
                + "4. Include three scenes in a playable order, each with a brief description.\n"
                + "5. Include six clues that are discoverable and fairly support the solution; identify where each is found.\n"
                + "6. A short host-only explanation of how the clues lead to the culprit.\n\n"
                + "Keep the details internally consistent, avoid graphic violence, and label all host-only spoilers clearly.";
    }

    private static String valueOrDefault(String value, String defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        String normalized = value.trim();
        if (normalized.length() > MAX_FIELD_LENGTH) {
            throw new IllegalArgumentException("Prompt ideas must be 200 characters or fewer.");
        }
        return normalized.isEmpty() ? defaultValue : normalized;
    }
}
