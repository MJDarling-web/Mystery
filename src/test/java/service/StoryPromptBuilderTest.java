package service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StoryPromptBuilderTest {

    private final StoryPromptBuilder builder = new StoryPromptBuilder();

    @Test
    void buildsAnOriginalMysteryPromptUsingTheHostsIdeas() {
        String prompt = builder.build("cozy mystery", "1930s seaside hotel", "playful but eerie",
                "The victim received a letter from someone presumed dead.");

        assertTrue(prompt.contains("cozy mystery"));
        assertTrue(prompt.contains("1930s seaside hotel"));
        assertTrue(prompt.contains("playful but eerie"));
        assertTrue(prompt.contains("someone presumed dead"));
        assertTrue(prompt.contains("three scenes"));
        assertTrue(prompt.contains("six clues"));
        assertTrue(prompt.contains("original"));
    }

    @Test
    void suppliesUsefulDefaultsWhenOptionalIdeasAreBlank() {
        String prompt = builder.build("", null, " ", "");

        assertTrue(prompt.contains("murder mystery"));
        assertTrue(prompt.contains("a memorable location"));
        assertTrue(prompt.contains("suspenseful and intriguing"));
    }

    @Test
    void rejectsInputsThatExceedTheSupportedLength() {
        assertThrows(IllegalArgumentException.class,
                () -> builder.build("x".repeat(StoryPromptBuilder.MAX_FIELD_LENGTH + 1), "", "", ""));
    }
}
