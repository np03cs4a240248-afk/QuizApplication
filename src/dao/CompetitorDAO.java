package dao;

import model.*;

import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CompetitorDAO {

    public void upsert(Competitor c) throws SQLException {
        String sql = """
            INSERT INTO competitors(competitor_id, first_name, middle_name, last_name, level, country, score1, score2, score3, score4, score5)
            VALUES(?,?,?,?,?,?,?,?,?,?,?)
            ON DUPLICATE KEY UPDATE
              first_name=VALUES(first_name),
              middle_name=VALUES(middle_name),
              last_name=VALUES(last_name),
              level=VALUES(level),
              country=VALUES(country),
              score1=VALUES(score1),
              score2=VALUES(score2),
              score3=VALUES(score3),
              score4=VALUES(score4),
              score5=VALUES(score5)
        """;

        int[] s = c.getScoreArray();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, c.getCompetitorId());
            ps.setString(2, c.getName().getFirst());
            ps.setString(3, c.getName().getMiddle());
            ps.setString(4, c.getName().getLast());
            ps.setString(5, c.getLevel().name());
            ps.setString(6, c.getCountry());
            ps.setInt(7, s[0]); ps.setInt(8, s[1]); ps.setInt(9, s[2]); ps.setInt(10, s[3]); ps.setInt(11, s[4]);

            ps.executeUpdate();
        }
    }

    public Competitor findById(int id) throws SQLException {
        String sql = "SELECT * FROM competitors WHERE competitor_id=?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                Name n = new Name(rs.getString("first_name"), rs.getString("middle_name"), rs.getString("last_name"));
                Level lvl = Level.valueOf(rs.getString("level"));
                String country = rs.getString("country");
                int[] scores = {
                        rs.getInt("score1"), rs.getInt("score2"), rs.getInt("score3"),
                        rs.getInt("score4"), rs.getInt("score5")
                };
                return new Competitor(id, n, lvl, country, scores);
            }
        }
    }

    public List<Competitor> findAll() throws SQLException {
        List<Competitor> list = new ArrayList<>();
        String sql = "SELECT * FROM competitors ORDER BY competitor_id";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("competitor_id");
                Name n = new Name(rs.getString("first_name"), rs.getString("middle_name"), rs.getString("last_name"));
                Level lvl = Level.valueOf(rs.getString("level"));
                String country = rs.getString("country");
                int[] scores = {
                        rs.getInt("score1"), rs.getInt("score2"), rs.getInt("score3"),
                        rs.getInt("score4"), rs.getInt("score5")
                };
                list.add(new Competitor(id, n, lvl, country, scores));
            }
        }
        return list;
    }
}
