package com.library.servlet;

import com.google.gson.Gson;
import com.library.dao.BookDAO;
import com.library.model.Book;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.*;

@WebServlet("/api/books/*")
public class BookServlet extends HttpServlet {

    private final BookDAO bookDAO = new BookDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        setCORSHeaders(res);
        PrintWriter out = res.getWriter();
        try {
            String search = req.getParameter("search");
            List<Book> books = (search != null && !search.isEmpty())
                    ? bookDAO.searchBooks(search)
                    : bookDAO.getAllBooks();
            out.print(gson.toJson(books));
        } catch (Exception e) {
            res.setStatus(500);
            out.print("{\"error\":\"Failed to fetch books\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        setCORSHeaders(res);
        PrintWriter out = res.getWriter();
        try {
            Book book = gson.fromJson(req.getReader(), Book.class);
            boolean success = bookDAO.addBook(book);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "Book added successfully" : "Failed to add book");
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
            Book book = gson.fromJson(req.getReader(), Book.class);
            boolean success = bookDAO.updateBook(book);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "Book updated successfully" : "Failed to update book");
            out.print(gson.toJson(response));
        } catch (Exception e) {
            res.setStatus(500);
            out.print("{\"success\":false,\"message\":\"Server error\"}");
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
            boolean success = bookDAO.deleteBook(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "Book deleted successfully" : "Failed to delete book");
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
