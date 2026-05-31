package com.library.servlet;

import com.google.gson.Gson;
import com.library.dao.BorrowDAO;
import com.library.model.BorrowRecord;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.*;

@WebServlet("/api/borrow/*")
public class BorrowServlet extends HttpServlet {

    private final BorrowDAO borrowDAO = new BorrowDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        setCORSHeaders(res);
        PrintWriter out = res.getWriter();
        try {
            String pathInfo = req.getPathInfo();
            List<BorrowRecord> records;

            if (pathInfo != null && pathInfo.equals("/overdue")) {
                records = borrowDAO.getOverdueRecords();
            } else {
                String userId = req.getParameter("userId");
                records = (userId != null)
                        ? borrowDAO.getRecordsByUser(Integer.parseInt(userId))
                        : borrowDAO.getAllRecords();
            }
            out.print(gson.toJson(records));
        } catch (Exception e) {
            res.setStatus(500);
            out.print("{\"error\":\"Failed to fetch records\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        setCORSHeaders(res);
        PrintWriter out = res.getWriter();
        try {
            Map<?, ?> body = gson.fromJson(req.getReader(), Map.class);
            int userId = ((Double) body.get("userId")).intValue();
            int bookId = ((Double) body.get("bookId")).intValue();

            boolean success = borrowDAO.borrowBook(userId, bookId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "Book borrowed successfully! Due in 14 days." : "Book not available");
            out.print(gson.toJson(response));
        } catch (Exception e) {
            res.setStatus(500);
            out.print("{\"success\":false,\"message\":\"Server error\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        setCORSHeaders(res);
        PrintWriter out = res.getWriter();
        try {
            Map<?, ?> body = gson.fromJson(req.getReader(), Map.class);
            int recordId = ((Double) body.get("recordId")).intValue();

            boolean success = borrowDAO.returnBook(recordId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "Book returned successfully" : "Failed to return book");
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
        res.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type");
    }
}
