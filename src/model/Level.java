package model;

public enum Level {
    BEGINNER(1),
    INTERMEDIATE(3),
    ADVANCED(5);

    private final int topN;

    Level(int topN) {
        this.topN = topN;
    }

    public int topN() {
        return topN;
    }
}
