package com.example.finalbaytjabraproject1111.dao;

import com.example.finalbaytjabraproject1111.database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PrintingPricingDAO {

    public static double getPricePerPage(int paperTypeId, int colorOptionId) {
        String sql = """
                SELECT PricePerPage
                FROM PrintingRate
                WHERE PaperTypeID = ? AND ColorOptionID = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, paperTypeId);
            ps.setInt(2, colorOptionId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("PricePerPage");
            }

            throw new RuntimeException("No printing rate found for the selected PaperType/ColorOption.");

        } catch (Exception e) {
            throw new RuntimeException("Failed to load printing rate: " + e.getMessage(), e);
        }
    }

    public static double getFee(String feeCode) {
        String sql = """
                SELECT Amount
                FROM PrintingFee
                WHERE FeeCode = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, feeCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("Amount");
            }
            return 0.0;

        } catch (Exception e) {
            throw new RuntimeException("Failed to load printing fee: " + e.getMessage(), e);
        }
    }
}
