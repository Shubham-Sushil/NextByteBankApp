package com.nextbyte.bank.repository;

import com.nextbyte.bank.model.BankAccount;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Optional;

public class CustomerRepository {

    private static final String SQL_FIND_ID_BY_EMAIL = """
            SELECT customerId
            FROM Finance.Customers
            WHERE email = ?
            """;

    private static final String SQL_UPDATE_CUSTOMER = """
            UPDATE Finance.Customers
            SET fullName = ?, contactNumber = ?, dob = ?
            WHERE customerId = ?
            """;

    private static final String SQL_INSERT_CUSTOMER = """
            INSERT INTO Finance.Customers (fullName, email, contactNumber, dob)
            OUTPUT INSERTED.customerId
            VALUES (?, ?, ?, ?)
            """;

    public Optional<Long> findIdByEmail(Connection conn, String email) throws SQLException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(SQL_FIND_ID_BY_EMAIL);
            ps.setString(1, email);
            rs = ps.executeQuery();
            return rs.next() ? Optional.of(rs.getLong("customerId")) : Optional.empty();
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

    public long upsertCustomer(Connection conn, BankAccount account) throws SQLException {
        Optional<Long> existingId = findIdByEmail(conn, account.getEmail());
        if (existingId.isPresent()) {
            updateCustomer(conn, account, existingId.get());
            return existingId.get();
        }

        Long generatedId = insertCustomerAndGetId(conn, account);
        validateGeneratedCustomerId(generatedId, account.getEmail());
        return generatedId;
    }

    private void updateCustomer(Connection conn, BankAccount account, long customerId) throws SQLException {
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(SQL_UPDATE_CUSTOMER);
            ps.setString(1, account.getFullName());
            ps.setString(2, account.getContactNumber());
            if (account.getDob() != null) {
                ps.setDate(3, Date.valueOf(account.getDob()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            ps.setLong(4, customerId);
            ps.executeUpdate();
        } finally {
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    private Long insertCustomerAndGetId(Connection conn, BankAccount account) throws SQLException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(SQL_INSERT_CUSTOMER);
            ps.setString(1, account.getFullName());
            ps.setString(2, account.getEmail());
            ps.setString(3, account.getContactNumber());
            if (account.getDob() != null) {
                ps.setDate(4, Date.valueOf(account.getDob()));
            } else {
                ps.setNull(4, Types.DATE);
            }
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong("customerId");
            }
            return null;
        } catch (SQLException ex) {
            System.out.println("Error while inserting customer for email: " + account.getEmail());
            throw ex;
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

    private void validateGeneratedCustomerId(Long generatedId, String email) throws SQLException {
        if (generatedId == null) {
            try {
                throw new SQLException("Failed to retrieve generated customerId");
            } catch (SQLException ex) {
                System.out.println("No customerId returned for email: " + email);
                throw ex;
            }
        }
    }
}