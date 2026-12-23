package com.nextbyte.bank.repository;

import com.nextbyte.bank.config.ConnectionFactory;
import com.nextbyte.bank.model.BankCode;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class BankRepository {

    private static final String SQL_FIND_ACTIVE_BANK_ID = """
            SELECT bankId
            FROM Finance.Banks
            WHERE bankCode = ? AND isActive = 1
            """;

    public Optional<Long> findActiveBankIdByCode(BankCode bankCode) throws SQLException {
        Connection conn = null;
        try {
            conn = ConnectionFactory.getConnection();
            return findActiveBankIdByCode(conn, bankCode);
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public Optional<Long> findActiveBankIdByCode(Connection conn, BankCode bankCode) throws SQLException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(SQL_FIND_ACTIVE_BANK_ID);
            ps.setString(1, bankCode.getCode());
            rs = ps.executeQuery();
            return rs.next() ? Optional.of(rs.getLong("bankId")) : Optional.empty();
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException ignored) {
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
}