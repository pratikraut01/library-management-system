# 📚 Library Management System

A full-stack web application to manage books, members, and issue/return operations with role-based access for Admin and Users.

**Built by: Pratik Raut**

---

## 🚀 Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | React.js, Axios, React Router |
| Backend | Java Servlets, JDBC |
| Database | MySQL |
| Architecture | MVC, REST API |
| Tools | Git, GitHub, VS Code, Eclipse |

---

## ✨ Features

### Admin
- ✅ Secure login with role-based access
- ✅ Dashboard with stats (total books, members, borrowed, overdue)
- ✅ Add, view, and delete books
- ✅ Search books by title, author, category
- ✅ View all members
- ✅ View all borrow records
- ✅ Mark books as returned
- ✅ View overdue books with alert count

### Member
- ✅ Register and login
- ✅ Browse all available books
- ✅ Search books in real-time
- ✅ Borrow available books (14-day due date)
- ✅ View my borrow history with fine details

### System
- ✅ Fine calculation (₹5/day for overdue)
- ✅ Real-time availability update on borrow/return
- ✅ CRUD operations on books and members

---

## 🛠️ Setup Instructions

### Prerequisites
- Java 11+
- Apache Tomcat 10+
- MySQL 8+
- Node.js 16+ (for frontend)
- Maven

---

### Step 1: Database Setup

```sql
-- Open MySQL and run:
source database/library_db.sql
```

Or manually run the SQL file in MySQL Workbench.

---

### Step 2: Backend Setup

1. Open the `backend` folder in Eclipse or IntelliJ IDEA
2. Update database credentials in `DBConnection.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/library_db";
private static final String USER = "root";
private static final String PASSWORD = "your_mysql_password"; // Change this
```

3. Build the project:
```bash
cd backend
mvn clean package
```

4. Deploy the generated `.war` file to Apache Tomcat's `webapps` folder
5. Start Tomcat — backend runs at `http://localhost:8080/library-management-system`

---

### Step 3: Frontend Setup

```bash
cd frontend
npm install
npm start
```

Frontend runs at `http://localhost:3000`

---

## 🔐 Default Login Credentials

| Role | Email | Password |
|------|-------|----------|
| Admin | admin@library.com | admin123 |
| Member | pratik@gmail.com | pratik123 |

---

## 📁 Project Structure

```
library-management-system/
│
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/library/
│       ├── model/          → User, Book, BorrowRecord
│       ├── dao/            → BookDAO, UserDAO, BorrowDAO (JDBC)
│       ├── servlet/        → REST API endpoints
│       └── util/           → DBConnection
│
├── frontend/
│   └── src/
│       ├── pages/          → Login, Register, AdminDashboard, UserDashboard
│       ├── services/       → api.js (Axios calls)
│       └── App.js          → Routing
│
└── database/
    └── library_db.sql      → Database schema + sample data
```

---

## 🔗 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/login | User login |
| POST | /api/register | User registration |
| GET | /api/books | Get all books |
| GET | /api/books?search= | Search books |
| POST | /api/books | Add book (Admin) |
| DELETE | /api/books/{id} | Delete book (Admin) |
| GET | /api/members | Get all members |
| GET | /api/borrow | Get all borrow records |
| GET | /api/borrow?userId= | Get user's records |
| GET | /api/borrow/overdue | Get overdue records |
| POST | /api/borrow | Borrow a book |
| PUT | /api/borrow | Return a book |

---

## 👨‍💻 Developer

**Pratik Raut**
- GitHub: [github.com/pratikraut01](https://github.com/pratikraut01)
- LinkedIn: [linkedin.com/in/pratik-raut123](https://linkedin.com/in/pratik-raut123)
- Email: rautpratik079@gmail.com

---

## 📄 License

This project is created for learning and portfolio purposes.
