
package com.nextbyte.bank.dao;

import com.nextbyte.bank.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerDAO {

    public void getAllCustomers() {

        System.out.println("executin Database Conection");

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

    public void addCustomer(String name, String email,
                            String passwordHash, String phone,
                            String dateOfBirth) {

        String sql = "INSERT INTO Customers " +
                "(full_name, email, password_hash, contact_number, date_of_birth, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, passwordHash);
            ps.setString(4, phone);
            ps.setString(5, dateOfBirth);
            ps.setString(6, "ACTIVE");

            int rows = ps.executeUpdate();

            System.out.println(rows + " Customer Inserted Successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
