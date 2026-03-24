package com.learninglogs.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * LoginServlet — displays the login page.
 *
 * URL: /login
 *
 * GET /login → forward to login.jsp (displays the form)
 * POST /login → TODO in workshop (authenticate user)
 *
 * Provided complete for the tutorial. The workshop adds doPost
 * to handle actual login (find user, verify password with BCrypt).
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/login.jsp")
               .forward(request, response);
    }
}
