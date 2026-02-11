package dao;

import model.Level;
import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;

public class AttemptDAO {

    // Total attempts and average score by difficulty
    public Map<String, String> overallStats() {
        String sql = """
            SELECT difficulty,
                   COUNT(*) AS total_attempts,
                   AVG(total_score) AS avg_score,
                   AVG(correct_count) AS avg_correct
            FROM attempts
            GROUP BY difficulty
            ORDER BY difficulty
        """;

        Map<String, String> out = new LinkedHashMap<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String diff = rs.getString("difficulty");
                int total = rs.getInt("total_attempts");
                double avgScore = rs.getDouble("avg_score");
                double avgCorrect = rs.getDouble("avg_correct");

                out.put(diff, "Attempts=" + total +
                        ", AvgScore=" + String.format("%.2f", avgScore) +
                        ", AvgCorrect=" + String.format("%.2f", avgCorrect) + "/5");
            }
        } catch (Exception e) {
            out.put("ERROR", e.getMessage());
        }
        return out;
    }

    // Player report: all attempts for one competitor
    public String playerReport(int competitorId) {
        String sql = """
            SELECT attempt_id, difficulty, correct_count, total_score, created_at
            FROM attempts
            WHERE competitor_id=?
            ORDER BY created_at DESC
        """;

        StringBuilder sb = new StringBuilder();
        sb.append("Player Report for Competitor ID ").append(competitorId).append("\n\n");

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, competitorId);

            try (ResultSet rs = ps.executeQuery()) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    sb.append("Attempt #").append(rs.getInt("attempt_id"))
                      .append(" | ").append(rs.getString("difficulty"))
                      .append(" | Correct ").append(rs.getInt("correct_count")).append("/5")
                      .append(" | Score ").append(String.format("%.2f", rs.getDouble("total_score")))
                      .append(" | ").append(rs.getTimestamp("created_at"))
                      .append("\n");
                }
                if (!any) sb.append("No attempts found.\n");
            }

        } catch (Exception e) {
            sb.append("DB error: ").append(e.getMessage()).append("\n");
        }

        return sb.toString();
    }
}
