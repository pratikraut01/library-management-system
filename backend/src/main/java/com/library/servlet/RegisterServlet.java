package com.library.servlet;

import com.google.gson.Gson;
import com.library.dao.UserDAO;
import com.library.model.User;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.*;

@WebServlet("/api/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        res.setHeader("Access-Control-Allow-Origin", "*");
        PrintWriter out = res.getWriter();
        try {
            User user = gson.fromJson(req.getReader(), User.class);
            Map<String, Object> response = new HashMap<>();

            if (userDAO.emailExists(user.getEmail())) {
                res.setStatus(409);
                response.put("success", false);
                response.put("message", "Email already registered");
            } else {
                boolean success = userDAO.registerUser(user);
                response.put("success", success);
                response.put("message", success ? "Registration successful" : "Registration failed");
            }
            out.print(gson.toJson(response));
        } catch (Exception e) {
            res.setStatus(500);
            out.print("{\"success\":false,\"message\":\"Server error\"}");
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse res) {
        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type");
        res.setStatus(200);
    }
}
