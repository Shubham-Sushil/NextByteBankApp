package com.nextbyte.bank.service;

import com.nextbyte.bank.config.ConnectionFactory;
import com.nextbyte.bank.exception.InvalidAgeException;
import com.nextbyte.bank.model.BankAccount;
import com.nextbyte.bank.model.BankCode;
import com.nextbyte.bank.repository.AccountRepository;
import com.nextbyte.bank.repository.BankRepository;
import com.nextbyte.bank.repository.CustomerRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public abstract class AbstractBankService implements BankService {
    protected static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    protected static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");

    private static final String SQL_NEXT_ACCOUNT_SEQ = "SELECT NEXT VALUE FOR Finance.accountSeq AS seqVal";

    private final BankRepository bankRepository = new BankRepository();
    private final CustomerRepository customerRepository = new CustomerRepository();
    private final AccountRepository accountRepository = new AccountRepository();

    @Override
    public void processAccount(BankAccount account) throws InvalidAgeException {
        System.out.println("[DEBUG] AbstractBankService: Starting account processing for -> " + account.getFullName());

        validateAge(account);
        prepareAccountMetadata(account);
        persistAccountInTransaction(account);
    }

    private void validateAge(BankAccount account) throws InvalidAgeException {
        if (account.getDob() == null) {
            throw new InvalidAgeException("Account creation failed: Date of Birth is required.");
        }

        int age = Period.between(account.getDob(), LocalDate.now()).getYears();
        if (age < 18) {
            throw new InvalidAgeException(
                    "Account creation failed: User must be at least 18 years old. Current calculated age is " + age + " years."
            );
        }
    }

    private void prepareAccountMetadata(BankAccount account) {
        BankCode bankCode = getBankCode();
        String bankName = bankCode.getDisplayName();
        String timestamp = ZonedDateTime.now(IST_ZONE).format(FORMATTER);

        account.setBankCode(bankCode);
        account.setBankName(bankName);
        account.setOpeningTimeIST(timestamp);
        applyBankSpecificLogic(account);
    }

    private void persistAccountInTransaction(BankAccount account) {
        Connection conn = null;
        try {
            conn = ConnectionFactory.getConnection();
            conn.setAutoCommit(false);

            saveAccountRecords(conn, account);

            conn.commit();
            System.out.println("[DEBUG] Committed account " + account.getAccountNumber());
        } catch (SQLException e) {
            rollbackQuietly(conn, e);
            throw new IllegalStateException("Database connection or transaction error while opening account", e);
        } catch (Exception ex) {
            rollbackQuietly(conn, ex);
            throw new IllegalStateException("Failed to open account in database", ex);
        } finally {
            resetAutoCommitQuietly(conn);
            closeConnectionQuietly(conn);
        }
    }

    private void saveAccountRecords(Connection conn, BankAccount account) throws SQLException {
        BankCode bankCode = account.getBankCode();
        long bankId = bankRepository.findActiveBankIdByCode(conn, bankCode)
                .orElseThrow(() -> new SQLException("Active bank not found for code: " + bankCode.getCode()));

        String generatedAccNo = generateAccountNumber(conn, bankCode);
        account.setAccountNumber(generatedAccNo);

        long customerId = customerRepository.upsertCustomer(conn, account);
        accountRepository.addAccount(conn, account, customerId, bankId);

        System.out.println("[DEBUG] Prepared account " + generatedAccNo + " for customerId=" + customerId);
    }

    private void rollbackQuietly(Connection conn, Exception cause) {
        if (conn == null) {
            return;
        }
        try {
            conn.rollback();
        } catch (SQLException rollbackEx) {
            cause.addSuppressed(rollbackEx);
        }
    }

    private void resetAutoCommitQuietly(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.setAutoCommit(true);
        } catch (SQLException ignored) {
        }
    }

    private void closeConnectionQuietly(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.close();
        } catch (SQLException ignored) {
        }
    }

    protected String generateAccountNumber(Connection conn, String bankCode) throws SQLException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        Long seqVal = null;
        try {
            ps = conn.prepareStatement(SQL_NEXT_ACCOUNT_SEQ);
            rs = ps.executeQuery();
            if (rs.next()) {
                seqVal = rs.getLong("seqVal");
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
        }

        if (seqVal == null) {
            System.out.println("Unable to generate next account sequence value for bankCode: " + bankCode);
            throw new SQLException("Unable to generate next account sequence value");
        }
        return bankCode + "-" + seqVal;
    }

    protected String generateAccountNumber(Connection conn, BankCode bankCode) throws SQLException {
        return generateAccountNumber(conn, bankCode.getCode());
    }

    public abstract BankCode getBankCode();

    public abstract String getBankSpecificName();
    public abstract void applyBankSpecificLogic(BankAccount account);
}