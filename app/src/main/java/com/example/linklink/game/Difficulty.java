package com.example.linklink.game;

public enum Difficulty {
    EASY("简单", 10, 300),
    MEDIUM("中等", 15, 240),
    HARD("困难", 25, 180);

    private final String label;
    private final int speciesCount;
    private final int timeLimitSeconds;

    Difficulty(String label, int speciesCount, int timeLimitSeconds) {
        this.label = label;
        this.speciesCount = speciesCount;
        this.timeLimitSeconds = timeLimitSeconds;
    }

    public String getLabel() {
        return label;
    }

    public int getSpeciesCount() {
        return speciesCount;
    }

    public int getTimeLimitSeconds() {
        return timeLimitSeconds;
    }

    public static Difficulty fromName(String name) {
        for (Difficulty difficulty : values()) {
            if (difficulty.name().equals(name)) {
                return difficulty;
            }
        }
        return MEDIUM;
    }
}
