package dao;

import util.DBUtil;
import util.SecurityUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminDAO {
    public boolean authenticate(String username, String plainPassword) {
        String sql = "SELECT password_hash FROM admins WHERE username=?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                String stored = rs.getString("password_hash");
                String input = SecurityUtil.sha256Hex(plainPassword);
                return stored != null && stored.equalsIgnoreCase(input);
            }
        } catch (Exception e) {
            return false;
        }
    }
}
