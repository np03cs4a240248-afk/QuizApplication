package model;

public class Question {
    private int questionId;
    private Level difficulty;
    private String text;
    private String a, b, c, d;
    private char correct; // A/B/C/D
    private int points;   // 1..5

    public Question(int questionId, Level difficulty, String text,
                    String a, String b, String c, String d, char correct, int points) {
        this.questionId = questionId;
        this.difficulty = difficulty;
        this.text = text;
        this.a = a; this.b = b; this.c = c; this.d = d;
        this.correct = Character.toUpperCase(correct);
        this.points = points;
    }

    public int getQuestionId() { return questionId; }
    public Level getDifficulty() { return difficulty; }
    public String getText() { return text; }
    public String getA() { return a; }
    public String getB() { return b; }
    public String getC() { return c; }
    public String getD() { return d; }
    public char getCorrect() { return correct; }
    public int getPoints() { return points; }
}
