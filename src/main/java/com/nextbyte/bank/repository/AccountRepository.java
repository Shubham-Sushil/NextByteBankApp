package com.nextbyte.bank.repository;

import com.nextbyte.bank.config.ConnectionFactory;
import com.nextbyte.bank.model.BankAccount;
import com.nextbyte.bank.model.BankCode;
import com.nextbyte.bank.model.HdfcBankAccount;
import com.nextbyte.bank.model.SbiBankAccount;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

public class AccountRepository {

    private static final String SQL_INSERT_ACCOUNT = """
            INSERT INTO Finance.BankAccounts
                (accountNumber, customerId, bankId, accountType, balanceAmount, openedAtIst, accountStatus)
            VALUES (?, ?, ?, ?, ?, ?, 'ACTIVE')
            """;

    private static final String SQL_SELECT_ALL_ACCOUNTS = """
            SELECT
                ba.accountNumber,
                ba.accountType,
                ba.balanceAmount,
                ba.openedAtIst,
                c.fullName,
                c.email,
                c.contactNumber,
                c.dob,
                b.bankCode,
                b.bankName
            FROM Finance.BankAccounts AS ba
            INNER JOIN Finance.Customers AS c ON ba.customerId = c.customerId
            INNER JOIN Finance.Banks AS b ON ba.bankId = b.bankId
            WHERE ba.accountStatus <> 'CLOSED'
            ORDER BY ba.accountId DESC
            """;

    public void addAccount(Connection conn, BankAccount account, long customerId, long bankId) throws SQLException {
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(SQL_INSERT_ACCOUNT);
            ps.setString(1, account.getAccountNumber());
            ps.setLong(2, customerId);
            ps.setLong(3, bankId);
            ps.setString(4, account.getAccountType());
            ps.setBigDecimal(5, BigDecimal.valueOf(account.getBalanceAmount()));
            ps.setObject(6, OffsetDateTime.now().withOffsetSameInstant(ZoneOffset.ofHoursMinutes(5, 30)));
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

    public List<BankAccount> getAllAccounts() throws SQLException {
        List<BankAccount> accounts = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = ConnectionFactory.getConnection();
            ps = conn.prepareStatement(SQL_SELECT_ALL_ACCOUNTS);
            rs = ps.executeQuery();

            while (rs.next()) {
                BankCode bankCode = BankCode.fromCode(rs.getString("bankCode"));
                BankAccount account = (bankCode == BankCode.HDFC)
                        ? new HdfcBankAccount()
                        : new SbiBankAccount();

                account.setBankCode(bankCode);
                account.setBankName(rs.getString("bankName"));

                account.setAccountNumber(rs.getString("accountNumber"));
                account.setAccountType(rs.getString("accountType"));
                account.setBalanceAmount(rs.getBigDecimal("balanceAmount").doubleValue());
                account.setOpeningTimeIST(rs.getString("openedAtIst"));
                account.setFullName(rs.getString("fullName"));
                account.setEmail(rs.getString("email"));
                account.setContactNumber(rs.getString("contactNumber"));
                Date dob = rs.getDate("dob");
                if (dob != null) {
                    account.setDob(dob.toLocalDate());
                }
                account.setBankName(rs.getString("bankName"));
                accounts.add(account);
            }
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
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
        return accounts;
    }
}