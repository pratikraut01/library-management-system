package com.library.servlet;

import com.google.gson.Gson;
import com.library.dao.UserDAO;
import com.library.model.User;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        res.setHeader("Access-Control-Allow-Origin", "*");
        PrintWriter out = res.getWriter();

        try {
            BufferedReader reader = req.getReader();
            Map<?, ?> body = gson.fromJson(reader, Map.class);
            String email = (String) body.get("email");
            String password = (String) body.get("password");

            User user = userDAO.login(email, password);
            Map<String, Object> response = new HashMap<>();

            if (user != null) {
                response.put("success", true);
                response.put("message", "Login successful");
                response.put("user", user);
            } else {
                res.setStatus(401);
                response.put("success", false);
                response.put("message", "Invalid email or password");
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
        res.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type");
        res.setStatus(200);
    }
}
