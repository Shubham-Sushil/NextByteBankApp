package com.nextbyte.bank.controller;

import com.nextbyte.bank.dao.AccountDAO;
import com.nextbyte.bank.model.BankAccount;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/viewAccounts")
public class ViewAccountsController extends HttpServlet {

    private final AccountDAO accountDAO = new AccountDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {
            List<BankAccount> accounts = accountDAO.getAllAccounts();

            request.setAttribute("accountsList", accounts);

            request.getRequestDispatcher("accountsList.jsp")
                   .forward(request, response);

        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException("Unable to fetch bank accounts.", e);
        }
    }
}
