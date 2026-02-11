package dao;

import model.Level;
import model.Question;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuestionDAO {

    public void add(Level difficulty, String text, String a, String b, String c, String d, char correct, int points)
            throws SQLException {
        String sql = """
            INSERT INTO questions(difficulty, question_text, option_a, option_b, option_c, option_d, correct_option, points)
            VALUES(?,?,?,?,?,?,?,?)
        """;
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, difficulty.name());
            ps.setString(2, text);
            ps.setString(3, a); ps.setString(4, b); ps.setString(5, c); ps.setString(6, d);
            ps.setString(7, String.valueOf(Character.toUpperCase(correct)));
            ps.setInt(8, points);
            ps.executeUpdate();
        }
    }

    public void delete(int questionId) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM questions WHERE question_id=?")) {
            ps.setInt(1, questionId);
            ps.executeUpdate();
        }
    }

    public List<Question> getRandomByDifficulty(Level difficulty, int limit) throws SQLException {
        String sql = """
            SELECT * FROM questions
            WHERE difficulty=?
            ORDER BY RAND()
            LIMIT ?
        """;
        List<Question> out = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, difficulty.name());
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new Question(
                            rs.getInt("question_id"),
                            Level.valueOf(rs.getString("difficulty")),
                            rs.getString("question_text"),
                            rs.getString("option_a"),
                            rs.getString("option_b"),
                            rs.getString("option_c"),
                            rs.getString("option_d"),
                            rs.getString("correct_option").charAt(0),
                            rs.getInt("points")
                    ));
                }
            }
        }
        return out;
    }

    public List<Question> findAll() throws SQLException {
        String sql = "SELECT * FROM questions ORDER BY difficulty, question_id";
        List<Question> out = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                out.add(new Question(
                        rs.getInt("question_id"),
                        Level.valueOf(rs.getString("difficulty")),
                        rs.getString("question_text"),
                        rs.getString("option_a"),
                        rs.getString("option_b"),
                        rs.getString("option_c"),
                        rs.getString("option_d"),
                        rs.getString("correct_option").charAt(0),
                        rs.getInt("points")
                ));
            }
        }
        return out;
    }

    public void update(int questionId, Level difficulty, String text,
                       String a, String b, String c, String d, char correct, int points) throws SQLException {
        String sql = """
            UPDATE questions
            SET difficulty=?, question_text=?, option_a=?, option_b=?, option_c=?, option_d=?, correct_option=?, points=?
            WHERE question_id=?
        """;
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, difficulty.name());
            ps.setString(2, text);
            ps.setString(3, a);
            ps.setString(4, b);
            ps.setString(5, c);
            ps.setString(6, d);
            ps.setString(7, String.valueOf(Character.toUpperCase(correct)));
            ps.setInt(8, points);
            ps.setInt(9, questionId);
            ps.executeUpdate();
        }
    }

}
