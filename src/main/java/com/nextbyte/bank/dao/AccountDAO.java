package com.nextbyte.bank.dao;

import com.nextbyte.bank.DBConnection;
import com.nextbyte.bank.model.BankAccount;
import com.nextbyte.bank.model.HdfcBankAccount;
import com.nextbyte.bank.model.SbiBankAccount;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public void addAccount(Connection con, int customerId,
                           BankAccount account) throws SQLException {

        String sql = "INSERT INTO Accounts " +
                "(customer_id, account_number, account_type, balance, status) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setString(2, account.getAccountNumber());
            ps.setString(3, account.getAccountType());
            ps.setDouble(4, account.getBalanceAmount());
            ps.setString(5, "ACTIVE");

            if (ps.executeUpdate() != 1) {
                throw new SQLException("Account insertion failed.");
            }
        }
    }

    public List<BankAccount> getAllAccounts() throws SQLException {

        List<BankAccount> accounts = new ArrayList<>();

        String sql = "SELECT a.account_number, a.account_type, a.balance, " +
                "c.full_name, c.email, c.contact_number, c.date_of_birth " +
                "FROM Accounts a " +
                "INNER JOIN Customers c ON a.customer_id = c.customer_id " +
                "WHERE a.status = 'ACTIVE' " +
                "ORDER BY a.account_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                BankAccount account = new HdfcBankAccount();

                account.setAccountNumber(rs.getString("account_number"));
                account.setAccountType(rs.getString("account_type"));
                account.setBalanceAmount(rs.getDouble("balance"));
                account.setFullName(rs.getString("full_name"));
                account.setEmail(rs.getString("email"));
                account.setContactNumber(rs.getString("contact_number"));

                if (rs.getDate("date_of_birth") != null) {
                    account.setDob(rs.getDate("date_of_birth").toLocalDate());
                }

                accounts.add(account);
            }
        }

        return accounts;
    }
}
