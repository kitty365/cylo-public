package ch.zhaw.cylo.model;

// Sortierung von 1-10 sad bis happy
public enum MoodState {
    ANGRY("angry", "#FF6B6B", 1),      // Pastellrot
    STRESSED("stressed", "#FF9B85", 2), // Pastellorange
    SAD("sad", "#A0C4FF", 3),           // Pastellblau
    MOODY("moody", "#D4A5A5", 4),       // Pastellrosa
    IDK("idk", "#D9D9D9", 5),           // Grau
    TIRED("tired", "#B8B8B8", 6),       // Hellgrau
    LAZY("lazy", "#F4E1D2", 7),         // Pastellbeige
    RELAXED("relaxed", "#B7F0A7", 8),   // Pastellgrün
    HAPPY("happy", "#FFEB8A", 9),       // Pastellgelb
    EXCITED("excited", "#FFC3A0", 10);  // Pastellkoralle

    private final String mood;
    private final String color;
    private final int value;

    MoodState(String mood, String color, int value) {
        this.mood = mood;
        this.color = color;
        this.value = value;
        
    }

    public String getMood() {
        return mood;
    }

    public String getColor() {
        return color;
    }

    public int getValue() {
        return value;
    }
}

