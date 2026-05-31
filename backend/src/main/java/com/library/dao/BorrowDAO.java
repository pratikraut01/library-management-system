package com.library.dao;

import com.library.model.BorrowRecord;
import com.library.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BorrowDAO {

    public boolean borrowBook(int userId, int bookId) throws SQLException {
        Connection conn = DBConnection.getConnection();
        try {
            conn.setAutoCommit(false);

            // Check available copies
            String checkSql = "SELECT available_copies FROM books WHERE id = ?";
            PreparedStatement checkPs = conn.prepareStatement(checkSql);
            checkPs.setInt(1, bookId);
            ResultSet rs = checkPs.executeQuery();
            if (!rs.next() || rs.getInt("available_copies") < 1) {
                conn.rollback();
                return false;
            }

            // Insert borrow record
            String borrowSql = "INSERT INTO borrow_records (user_id, book_id, borrow_date, due_date, status) VALUES (?,?,?,?,?)";
            PreparedStatement borrowPs = conn.prepareStatement(borrowSql);
            borrowPs.setInt(1, userId);
            borrowPs.setInt(2, bookId);
            borrowPs.setDate(3, Date.valueOf(LocalDate.now()));
            borrowPs.setDate(4, Date.valueOf(LocalDate.now().plusDays(14)));
            borrowPs.setString(5, "BORROWED");
            borrowPs.executeUpdate();

            // Decrease available copies
            String updateSql = "UPDATE books SET available_copies = available_copies - 1 WHERE id = ?";
            PreparedStatement updatePs = conn.prepareStatement(updateSql);
            updatePs.setInt(1, bookId);
            updatePs.executeUpdate();

            conn.commit();
            return true;
        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }

    public boolean returnBook(int recordId) throws SQLException {
        Connection conn = DBConnection.getConnection();
        try {
            conn.setAutoCommit(false);

            // Get record details
            String getSql = "SELECT * FROM borrow_records WHERE id = ?";
            PreparedStatement getPs = conn.prepareStatement(getSql);
            getPs.setInt(1, recordId);
            ResultSet rs = getPs.executeQuery();
            if (!rs.next()) return false;

            int bookId = rs.getInt("book_id");
            Date dueDate = rs.getDate("due_date");
            LocalDate today = LocalDate.now();

            // Calculate fine (Rs 5 per day overdue)
            double fine = 0;
            if (today.isAfter(dueDate.toLocalDate())) {
                long overdueDays = today.toEpochDay() - dueDate.toLocalDate().toEpochDay();
                fine = overdueDays * 5.0;
            }

            // Update borrow record
            String updateRecordSql = "UPDATE borrow_records SET return_date=?, fine=?, status='RETURNED' WHERE id=?";
            PreparedStatement updatePs = conn.prepareStatement(updateRecordSql);
            updatePs.setDate(1, Date.valueOf(today));
            updatePs.setDouble(2, fine);
            updatePs.setInt(3, recordId);
            updatePs.executeUpdate();

            // Increase available copies
            String updateBookSql = "UPDATE books SET available_copies = available_copies + 1 WHERE id = ?";
            PreparedStatement bookPs = conn.prepareStatement(updateBookSql);
            bookPs.setInt(1, bookId);
            bookPs.executeUpdate();

            conn.commit();
            return true;
        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }

    public List<BorrowRecord> getAllRecords() throws SQLException {
        List<BorrowRecord> records = new ArrayList<>();
        String sql = "SELECT br.*, u.name as user_name, b.title as book_title FROM borrow_records br " +
                     "JOIN users u ON br.user_id = u.id " +
                     "JOIN books b ON br.book_id = b.id ORDER BY br.borrow_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) records.add(mapRecord(rs));
        }
        return records;
    }

    public List<BorrowRecord> getRecordsByUser(int userId) throws SQLException {
        List<BorrowRecord> records = new ArrayList<>();
        String sql = "SELECT br.*, u.name as user_name, b.title as book_title FROM borrow_records br " +
                     "JOIN users u ON br.user_id = u.id " +
                     "JOIN books b ON br.book_id = b.id WHERE br.user_id = ? ORDER BY br.borrow_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) records.add(mapRecord(rs));
        }
        return records;
    }

    public List<BorrowRecord> getOverdueRecords() throws SQLException {
        List<BorrowRecord> records = new ArrayList<>();
        String sql = "SELECT br.*, u.name as user_name, b.title as book_title FROM borrow_records br " +
                     "JOIN users u ON br.user_id = u.id " +
                     "JOIN books b ON br.book_id = b.id " +
                     "WHERE br.status = 'BORROWED' AND br.due_date < CURDATE()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) records.add(mapRecord(rs));
        }
        return records;
    }

    private BorrowRecord mapRecord(ResultSet rs) throws SQLException {
        BorrowRecord r = new BorrowRecord();
        r.setId(rs.getInt("id"));
        r.setUserId(rs.getInt("user_id"));
        r.setBookId(rs.getInt("book_id"));
        r.setUserName(rs.getString("user_name"));
        r.setBookTitle(rs.getString("book_title"));
        r.setBorrowDate(rs.getDate("borrow_date"));
        r.setDueDate(rs.getDate("due_date"));
        r.setReturnDate(rs.getDate("return_date"));
        r.setFine(rs.getDouble("fine"));
        r.setStatus(rs.getString("status"));
        return r;
    }
}
