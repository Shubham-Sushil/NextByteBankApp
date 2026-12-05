
package com.nextbyte.bank.dao;

import com.nextbyte.bank.DBConnection;
import com.nextbyte.bank.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerDAO {

    public Customer findByEmail(Connection con, String email)
            throws SQLException {

        String sql = "SELECT customer_id, full_name, email, password_hash, " +
                "contact_number FROM Customers " +
                "WHERE email = ? AND status = 'ACTIVE'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    Customer customer = new Customer();

                    customer.setCustomerId(rs.getInt("customer_id"));
                    customer.setFullName(rs.getString("full_name"));
                    customer.setEmail(rs.getString("email"));
                    customer.setPasswordHash(rs.getString("password_hash"));
                    customer.setContactNumber(rs.getString("contact_number"));

                    return customer;
                }
            }
        }

        return null;
    }

    public int addCustomer(Connection con, String name, String email,
                           String passwordHash, String phone,
                           String dateOfBirth) throws SQLException {

        String sql = "INSERT INTO Customers " +
                "(full_name, email, password_hash, contact_number, date_of_birth, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(
                sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, passwordHash);
            ps.setString(4, phone);
            ps.setString(5, dateOfBirth);
            ps.setString(6, "ACTIVE");

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("Customer ID was not generated.");
    }

    public void getAllCustomers() {

        String sql = "SELECT * FROM Customers";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("customer_id") + " | " +
                        rs.getString("full_name") + " | " +
                        rs.getString("email")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void getCustomerById(int customerId) {

        String sql = "SELECT * FROM Customers WHERE customer_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Customer Found!");
                    System.out.println("ID: " + rs.getInt("customer_id"));
                    System.out.println("Name: " + rs.getString("full_name"));
                    System.out.println("Email: " + rs.getString("email"));
                } else {
                    System.out.println("Customer Not Found!");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
