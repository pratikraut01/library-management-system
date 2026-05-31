package com.library.servlet;

import com.google.gson.Gson;
import com.library.dao.UserDAO;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.*;

@WebServlet("/api/members/*")
public class MemberServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        setCORSHeaders(res);
        PrintWriter out = res.getWriter();
        try {
            out.print(gson.toJson(userDAO.getAllMembers()));
        } catch (Exception e) {
            res.setStatus(500);
            out.print("{\"error\":\"Failed to fetch members\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        setCORSHeaders(res);
        PrintWriter out = res.getWriter();
        try {
            String pathInfo = req.getPathInfo();
            int id = Integer.parseInt(pathInfo.substring(1));
            boolean success = userDAO.deleteUser(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "Member deleted" : "Failed to delete member");
            out.print(gson.toJson(response));
        } catch (Exception e) {
            res.setStatus(500);
            out.print("{\"success\":false,\"message\":\"Server error\"}");
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse res) {
        setCORSHeaders(res);
        res.setStatus(200);
    }

    private void setCORSHeaders(HttpServletResponse res) {
        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setHeader("Access-Control-Allow-Methods", "GET, DELETE, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type");
    }
}
