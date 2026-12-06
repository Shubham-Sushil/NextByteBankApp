
package com.nextbyte.bank.controller;

import com.nextbyte.bank.model.BankAccount;
import com.nextbyte.bank.model.HdfcBankAccount;
import com.nextbyte.bank.model.SbiBankAccount;
import com.nextbyte.bank.service.AccountOpeningService;
import com.nextbyte.bank.exception.InvalidAgeException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;

@WebServlet("/openAccount")
public class AccountController extends HttpServlet {

    private final AccountOpeningService openingService =
            new AccountOpeningService();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String bankType = request.getParameter("bankType");
        String customerMode = request.getParameter("customerMode");
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String contactNumber = request.getParameter("contactNumber");
        String accountType = request.getParameter("accountType");

        try {
            double balanceAmount = Double.parseDouble(
                    request.getParameter("balanceAmount")
            );

            if (!Double.isFinite(balanceAmount) || balanceAmount < 0) {
                throw new IllegalArgumentException(
                        "Initial deposit must be a valid non-negative amount."
                );
            }

            if (password == null || password.length() < 8) {
                throw new IllegalArgumentException(
                        "Password must contain at least 8 characters."
                );
            }

            BankAccount account;

            if ("hdfc".equalsIgnoreCase(bankType)) {
                account = new HdfcBankAccount();
            } else if ("sbi".equalsIgnoreCase(bankType)) {
                account = new SbiBankAccount();
            } else {
                throw new IllegalArgumentException("Invalid bank selection.");
            }

            if ("NEW".equalsIgnoreCase(customerMode)) {

                String dobValue = request.getParameter("dob");

                if (fullName == null || fullName.isBlank()
                        || email == null || email.isBlank()
                        || contactNumber == null || contactNumber.isBlank()
                        || dobValue == null || dobValue.isBlank()) {

                    throw new IllegalArgumentException(
                            "Please complete all customer details."
                    );
                }

                account.setFullName(fullName.trim());
                account.setDob(LocalDate.parse(dobValue));
                account.setContactNumber(contactNumber.trim());

            } else if (!"EXISTING".equalsIgnoreCase(customerMode)) {
                throw new IllegalArgumentException("Invalid customer type.");
            }

            account.setEmail(email.trim());
            account.setAccountType(accountType);
            account.setBalanceAmount(balanceAmount);

            openingService.openAccount(
                    account, customerMode, password
            );

            request.setAttribute("account", account);
            request.getRequestDispatcher("success.jsp")
                    .forward(request, response);

        } catch (InvalidAgeException | SecurityException
                 | IllegalArgumentException e) {

            request.setAttribute("errorMessage", e.getMessage());
            request.getRequestDispatcher(
                    "form.jsp?bank=" + bankType
            ).forward(request, response);

        } catch (Exception e) {

            getServletContext().log(
                    "Account opening failed", e
            );

            request.setAttribute(
                    "errorMessage",
                    "Unable to open account. Please check your details and try again."
            );

            request.getRequestDispatcher(
                    "form.jsp?bank=" + bankType
            ).forward(request, response);
        }
    }
}
