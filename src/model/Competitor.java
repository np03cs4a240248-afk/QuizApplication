package model;

import java.util.Arrays;

public class Competitor {
    private int competitorId;
    private Name name;
    private Level level;
    private String country;          // extra attribute (decision)
    private int[] scores;            // 5 scores

    // Constructor + getters/setters (required)
    public Competitor(int competitorId, Name name, Level level, String country, int[] scores) {
        this.competitorId = competitorId;
        this.name = name;
        this.level = level;
        this.country = country;
        setScores(scores);
    }

    public int getCompetitorId() { return competitorId; }
    public void setCompetitorId(int competitorId) { this.competitorId = competitorId; }

    public Name getName() { return name; }
    public void setName(Name name) { this.name = name; }

    public Level getLevel() { return level; }
    public void setLevel(Level level) { this.level = level; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public void setScores(int[] scores) {
        if (scores == null || scores.length != 5) {
            throw new IllegalArgumentException("Scores must be an array of exactly 5 integers.");
        }
        for (int s : scores) {
            if (s < 1 || s > 5) throw new IllegalArgumentException("Each score must be between 1 and 5.");
        }
        this.scores = Arrays.copyOf(scores, scores.length);
    }

    // Required by PDF
    public int[] getScoreArray() {
        return Arrays.copyOf(scores, scores.length);
    }

    /**
     * Overall score decision (valid per PDF suggestions):
     * Average of TOP-N scores where N depends on level:
     * Beginner top-1, Intermediate top-3, Advanced top-5
     */
    public double getOverallScore() {
        int[] copy = getScoreArray();
        Arrays.sort(copy); // ascending
        int n = level.topN();
        double sum = 0;
        for (int i = copy.length - 1; i >= copy.length - n; i--) {
            sum += copy[i];
        }
        return sum / n;
    }

    public String getFullDetails() {
        return "CompetitorID " + competitorId + ", name " + name +
                ", country " + country + ".\n" +
                name.getFirst() + " is a " + level +
                " and received these scores: " + Arrays.toString(scores) + ".\n" +
                "This gives an overall score of " + String.format("%.2f", getOverallScore()) + ".";
    }

    // MUST match required format style: "CN 100 (KJT) has overall score 5."
    public String getShortDetails() {
        return "CN " + competitorId + " (" + name.getInitials() + ") has overall score " +
                String.format("%.2f", getOverallScore()) + ".";
    }
}

