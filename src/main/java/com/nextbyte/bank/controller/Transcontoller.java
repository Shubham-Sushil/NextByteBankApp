package com.nextbyte.bank.controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
@WebServlet("/transaction")
public class Transcontoller extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        System.out.println("[DEBUG] AccountServlet: Received POST request for account creation.");


                request.getRequestDispatcher("history.html").forward(request, response); 
                request.getRequestDispatcher("receipt.html").forward(request, response); 


            }
        }