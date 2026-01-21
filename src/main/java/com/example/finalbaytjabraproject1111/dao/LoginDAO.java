package com.example.finalbaytjabraproject1111.dao;

import com.example.finalbaytjabraproject1111.database.DBConnection;
import com.example.finalbaytjabraproject1111.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginDAO {

    public static String authenticate(String username, String plainPassword) {

        String sql = """
            SELECT r.RoleName
            FROM UserLogin u
            JOIN Employee e ON u.EmployeeID = e.EmployeeID
            JOIN Role r ON e.RoleID = r.RoleID
            WHERE u.Username = ? AND u.PasswordHash = ?
        """;

        String hashed = PasswordUtil.sha256(plainPassword);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, hashed);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("RoleName");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
