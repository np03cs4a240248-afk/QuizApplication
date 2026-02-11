package dao;

import util.DBUtil;
import util.SecurityUtil;

import java.sql.*;

public class PlayerDAO {

    public boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT 1 FROM players WHERE username=?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int signup(String username, String plainPassword, String fullName) throws SQLException {
        String sql = "INSERT INTO players(username, password_hash, full_name) VALUES (?,?,?)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, username);
            ps.setString(2, SecurityUtil.sha256Hex(plainPassword));
            ps.setString(3, fullName);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Failed to create player.");
    }

    public Integer login(String username, String plainPassword) throws SQLException {
        String sql = "SELECT player_id, password_hash FROM players WHERE username=?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                String stored = rs.getString("password_hash");
                String input = SecurityUtil.sha256Hex(plainPassword);
                if (stored != null && stored.equalsIgnoreCase(input)) {
                    return rs.getInt("player_id");
                }
                return null;
            }
        }
    }

    public String getFullName(int playerId) throws SQLException {
        String sql = "SELECT full_name FROM players WHERE player_id=?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, playerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("full_name") : "Player";
            }
        }
    }
}

