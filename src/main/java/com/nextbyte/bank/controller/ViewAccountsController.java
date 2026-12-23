package com.nextbyte.bank.controller;

import com.nextbyte.bank.model.BankAccount;
import com.nextbyte.bank.repository.AccountRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

@WebServlet("/viewAccounts")
public class ViewAccountsController extends HttpServlet {

    private final AccountRepository accountRepository = new AccountRepository();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<BankAccount> accounts = accountRepository.getAllAccounts();
            System.out.println("[DEBUG] ViewAccountsServlet: Loaded " + accounts.size() + " accounts from SQL Server.");
            request.setAttribute("accountsList", accounts);
        } catch (SQLException e) {
            System.err.println("[ERROR] ViewAccountsServlet: Failed to load accounts -> " + e.getMessage());
            request.setAttribute("accountsList", Collections.emptyList());
            request.setAttribute("errorMessage", "Unable to load accounts right now. Please try again.");
        }
        request.getRequestDispatcher("accountsList.jsp").forward(request, response);
    }
}