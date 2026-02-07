package com.tap.fooddelivery.dao.impl;

import com.tap.fooddelivery.config.DBConnection;
import com.tap.fooddelivery.dao.OtpDao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class OtpDaoImpl implements OtpDao {

    private static final String INSERT_OTP = "INSERT INTO otp_verification (userid, otp) VALUES (?, ?)";
    private static final String VALIDATE_OTP = "SELECT * FROM otp_verification WHERE userid=? AND otp=? AND is_used=false"; // Assuming connection handles bool or 0/1
    private static final String MARK_USED = "UPDATE otp_verification SET is_used=true WHERE userid=? AND otp=?";

    @Override
    public void saveOtp(int userId, int otp) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT_OTP)) {

            ps.setInt(1, userId);
            ps.setInt(2, otp);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean validateOtp(int userId, int otp) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(VALIDATE_OTP)) {

            ps.setInt(1, userId);
            ps.setInt(2, otp);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public void markOtpUsed(int userId, int otp) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(MARK_USED)) {

            ps.setInt(1, userId);
            ps.setInt(2, otp);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
