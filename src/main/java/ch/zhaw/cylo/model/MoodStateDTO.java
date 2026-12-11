package ch.zhaw.cylo.model;

public class MoodStateDTO {
    private String mood;
    private String color;
    private int value;

    public MoodStateDTO(String mood, String color, int value) {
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