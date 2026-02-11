package ui;

import dao.CompetitorDAO;
import dao.QuestionDAO;
import dao.PlayerDAO;
import model.*;

import util.DBUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.List;

public class PlayerQuizFrame extends JFrame {
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final CompetitorDAO competitorDAO = new CompetitorDAO();
    private final int playerID;
    /**
     * Convenience constructor used by older menus: asks for a Player ID.
     * If you haven't implemented player accounts yet, enter any integer (e.g., 1).
     */
    public PlayerQuizFrame() {
        this(promptForPlayerId());
    }

    private static int promptForPlayerId() {
        String s = JOptionPane.showInputDialog(null, "Enter Player ID:", "Player Login Required",
                JOptionPane.QUESTION_MESSAGE);
        if (s == null) return 0;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public PlayerQuizFrame(int playerID) {
        super("Player Quiz");
        this.playerID = playerID;

        setSize(760, 420);
        setLocationRelativeTo(null);

        JLabel playerLabel = new JLabel("Player ID: " + playerID);
        JComboBox<Level> difficultyBox = new JComboBox<>(Level.values());
        JTextArea output = new JTextArea();
        output.setEditable(false);

        JButton start = new JButton("Start (5 Questions)");
        start.addActionListener(e -> runQuiz((Level) difficultyBox.getSelectedItem(), output));

        JPanel top = new JPanel(new GridLayout(0, 2, 8, 8));
        top.add(playerLabel); top.add(new JLabel(""));
        top.add(new JLabel("Difficulty")); top.add(difficultyBox);
        top.add(start); top.add(new JLabel(""));

        setLayout(new BorderLayout(10, 10));
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(output), BorderLayout.CENTER);
    }

    private void runQuiz(Level difficulty, JTextArea output) {
        try {
            int competitorId = this.playerID; // use playerId as competitorId
            Competitor competitor = competitorDAO.findById(competitorId);

            if (competitor == null) {
                // Auto-create competitor from player info
                String fullName = new dao.PlayerDAO().getFullName(playerID); // read from players table

                // Simple name split: First + Last (middle optional)
                String[] parts = fullName.trim().split("\\s+");
                String first = parts.length > 0 ? parts[0] : "Player";
                String last = parts.length > 1 ? parts[parts.length - 1] : "User";
                String middle = (parts.length > 2) ? String.join(" ", java.util.Arrays.copyOfRange(parts, 1, parts.length - 1)) : null;

                model.Name n = new model.Name(first, middle, last);

                // Default scores (valid range 1..5)
                int[] defaultScores = new int[]{1, 1, 1, 1, 1};

                competitor = new model.Competitor(
                        competitorId,
                        n,
                        difficulty,
                        "N/A",
                        defaultScores
                );

                competitorDAO.upsert(competitor);
            }


            List<Question> qs = questionDAO.getRandomByDifficulty(difficulty, 5);
            if (qs.size() < 5) {
                output.setText("Not enough questions in DB for " + difficulty + ". Add at least 5.");
                return;
            }

            int correctCount = 0;
            int[] earnedScores = new int[5];

            for (int i = 0; i < 5; i++) {
                Question q = qs.get(i);
                String answer = (String) JOptionPane.showInputDialog(
                        this,
                        q.getText() + "\n\nA) " + q.getA() + "\nB) " + q.getB() + "\nC) " + q.getC() + "\nD) " + q.getD(),
                        "Question " + (i+1) + " (Points " + q.getPoints() + ")",
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        new String[]{"A","B","C","D"},
                        "A"
                );

                char chosen = answer == null ? 'X' : answer.charAt(0);
                boolean correct = Character.toUpperCase(chosen) == q.getCorrect();
                if (correct) correctCount++;

                // Keep scores in 1..5 as per PDF examples: correct = points, wrong = 1
                earnedScores[i] = correct ? q.getPoints() : 1;
            }

            competitor.setLevel(difficulty);     // quiz difficulty becomes competitor level for this attempt
            competitor.setScores(earnedScores);  // store 5 scores
            competitorDAO.upsert(competitor);

            double overall = competitor.getOverallScore();
            saveAttempt(competitorId, difficulty, correctCount, overall);

            output.setText("Saved scores: " + java.util.Arrays.toString(earnedScores) + "\n"
                    + "Correct answers: " + correctCount + "/5\n"
                    + "Overall score: " + String.format("%.2f", overall) + "\n\n"
                    + competitor.getFullDetails());

        } catch (SQLException ex) {
            output.setText("Database error: " + ex.getMessage());
        } catch (Exception ex) {
            output.setText("Error: " + ex.getMessage());
        }
    }

    private void saveAttempt(int competitorId, Level difficulty, int correctCount, double totalScore) throws SQLException {
        String sql = "INSERT INTO attempts(competitor_id, difficulty, correct_count, total_score) VALUES (?,?,?,?)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, competitorId);
            ps.setString(2, difficulty.name());
            ps.setInt(3, correctCount);
            ps.setDouble(4, totalScore);
            ps.executeUpdate();
        }
    }
}
