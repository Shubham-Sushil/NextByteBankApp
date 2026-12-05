
package com.nextbyte.bank.service;

import com.nextbyte.bank.DBConnection;
import com.nextbyte.bank.dao.AccountDAO;
import com.nextbyte.bank.dao.CustomerDAO;
import com.nextbyte.bank.exception.InvalidAgeException;
import com.nextbyte.bank.model.BankAccount;
import com.nextbyte.bank.model.Customer;

import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;
import java.util.UUID;

public class AccountOpeningService {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountDAO accountDAO = new AccountDAO();

    public void openAccount(BankAccount account,
                            String customerMode,
                            String password) throws Exception {

        // Validate age for new customers
        if ("NEW".equalsIgnoreCase(customerMode)) {

            if (account.getDob() == null) {
                throw new InvalidAgeException("Date of birth is required.");
            }

            int age = Period.between(
                    account.getDob(), LocalDate.now()
            ).getYears();

            if (age < 18) {
                throw new InvalidAgeException(
                        "You must be at least 18 years old."
                );
            }
        }

        String accountNumber =
                "NBK" + UUID.randomUUID().toString()
                        .replace("-", "").substring(0, 12).toUpperCase();

        account.setAccountNumber(accountNumber);


account.setOpeningTimeIST(
    java.time.ZonedDateTime.now(
        java.time.ZoneId.of("Asia/Kolkata")
    ).format(
        java.time.format.DateTimeFormatter.ofPattern(
            "yyyy-MM-dd HH:mm:ss z"
        )
    )
);

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int customerId;

                if ("NEW".equalsIgnoreCase(customerMode)) {

                    String passwordHash = BCrypt.hashpw(
                            password, BCrypt.gensalt(12)
                    );

                    customerId = customerDAO.addCustomer(
                            con,
                            account.getFullName(),
                            account.getEmail(),
                            passwordHash,
                            account.getContactNumber(),
                            account.getDob().toString()
                    );

                } else if ("EXISTING".equalsIgnoreCase(customerMode)) {

                    Customer customer = customerDAO.findByEmail(
                            con, account.getEmail()
                    );

                    if (customer == null ||
                            !BCrypt.checkpw(
                                    password, customer.getPasswordHash()
                            )) {

                        throw new SecurityException(
                                "Invalid email or password."
                        );
                    }

                    customerId = customer.getCustomerId();
                    account.setFullName(customer.getFullName());

                } else {
                    throw new IllegalArgumentException(
                            "Invalid customer type."
                    );
                }

                accountDAO.addAccount(con, customerId, account);

                con.commit();

                System.out.println(
                        "Customer and account saved successfully!"
                );

            } catch (Exception e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new Exception(
                    "Database operation failed: " + e.getMessage(), e
            );
        }
    }
}
