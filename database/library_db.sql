-- Library Management System Database
-- Created by: Pratik Raut

CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

-- Users Table (Admin + Members)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'USER') DEFAULT 'USER',
    phone VARCHAR(15),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Books Table
CREATE TABLE IF NOT EXISTS books (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(100) NOT NULL,
    isbn VARCHAR(20) UNIQUE NOT NULL,
    category VARCHAR(50),
    total_copies INT DEFAULT 1,
    available_copies INT DEFAULT 1,
    publisher VARCHAR(100),
    year INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Borrow Records Table
CREATE TABLE IF NOT EXISTS borrow_records (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    book_id INT NOT NULL,
    borrow_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE,
    fine DECIMAL(10,2) DEFAULT 0.00,
    status ENUM('BORROWED', 'RETURNED', 'OVERDUE') DEFAULT 'BORROWED',
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (book_id) REFERENCES books(id)
);

-- Sample Admin User (password: admin123)
INSERT INTO users (name, email, password, role) VALUES
('Admin', 'admin@library.com', 'admin123', 'ADMIN');

-- Sample Books
INSERT INTO books (title, author, isbn, category, total_copies, available_copies, publisher, year) VALUES
('The Great Gatsby', 'F. Scott Fitzgerald', 'ISBN001', 'Fiction', 3, 3, 'Scribner', 1925),
('Clean Code', 'Robert C. Martin', 'ISBN002', 'Technology', 2, 2, 'Prentice Hall', 2008),
('Java Programming', 'James Gosling', 'ISBN003', 'Technology', 5, 5, 'Oracle Press', 2020),
('Data Structures', 'Thomas Cormen', 'ISBN004', 'Education', 4, 4, 'MIT Press', 2009),
('To Kill a Mockingbird', 'Harper Lee', 'ISBN005', 'Fiction', 2, 2, 'Lippincott', 1960);

-- Sample Member
INSERT INTO users (name, email, password, role, phone) VALUES
('Pratik Raut', 'pratik@gmail.com', 'pratik123', 'USER', '9970979051');
