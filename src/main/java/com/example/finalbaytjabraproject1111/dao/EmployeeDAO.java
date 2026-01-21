package com.example.finalbaytjabraproject1111.dao;

import com.example.finalbaytjabraproject1111.database.DBConnection;
import com.example.finalbaytjabraproject1111.model.Employee;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public static void add(Employee e) {
        String sql = """
                INSERT INTO Employee (Name, RoleID, Salary, HireDate, IsActive)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, e.getName());
            ps.setInt(2, e.getRoleId());

            if (e.getSalary() == null) ps.setNull(3, Types.DECIMAL);
            else ps.setDouble(3, e.getSalary());

            if (e.getHireDate() == null) ps.setNull(4, Types.DATE);
            else ps.setDate(4, Date.valueOf(e.getHireDate()));

            ps.setBoolean(5, e.isActive());

            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException("Failed to add employee: " + ex.getMessage(), ex);
        }
    }

    public static void update(Employee e) {
        String sql = """
                UPDATE Employee
                SET Name=?, RoleID=?, Salary=?, HireDate=?, IsActive=?
                WHERE EmployeeID=?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, e.getName());
            ps.setInt(2, e.getRoleId());

            if (e.getSalary() == null) ps.setNull(3, Types.DECIMAL);
            else ps.setDouble(3, e.getSalary());

            if (e.getHireDate() == null) ps.setNull(4, Types.DATE);
            else ps.setDate(4, Date.valueOf(e.getHireDate()));

            ps.setBoolean(5, e.isActive());
            ps.setInt(6, e.getId());

            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException("Failed to update employee: " + ex.getMessage(), ex);
        }
    }

    public static void delete(int employeeId) {
        String sql = "DELETE FROM Employee WHERE EmployeeID=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, employeeId);
            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException("Failed to delete employee: " + ex.getMessage(), ex);
        }
    }

    public static List<Employee> getAll() {
        List<Employee> list = new ArrayList<>();

        String sql = """
                SELECT e.EmployeeID, e.Name, e.RoleID, r.RoleName, e.Salary, e.HireDate, e.IsActive
                FROM Employee e
                JOIN Role r ON e.RoleID = r.RoleID
                ORDER BY e.EmployeeID DESC
                """;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Double salary = rs.getObject("Salary") == null ? null : rs.getDouble("Salary");
                Date hd = rs.getDate("HireDate");

                list.add(new Employee(
                        rs.getInt("EmployeeID"),
                        rs.getString("Name"),
                        rs.getInt("RoleID"),
                        rs.getString("RoleName"),
                        salary,
                        (hd == null ? null : hd.toLocalDate()),
                        rs.getBoolean("IsActive")
                ));
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Failed to load employees: " + ex.getMessage(), ex);
        }

        return list;
    }
}
