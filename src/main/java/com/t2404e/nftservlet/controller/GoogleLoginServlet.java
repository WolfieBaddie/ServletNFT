package com.t2404e.nftservlet.controller;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.*;
import javax.servlet.http.*;
import java.io.*;
import java.sql.*;
import java.util.*;
@WebServlet()
public class GoogleLoginServlet extends HttpServlet {
    private static final String CLIENT_ID = "YOUR_GOOGLE_CLIENT_ID";

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        super.doPost(req, resp);
    }
}
