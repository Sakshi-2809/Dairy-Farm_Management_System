# 🐄 Dairy Farm Management System

A robust desktop application designed to streamline the operations of a dairy farm. This project automates the tracking of cattle health, daily milk production, sales, and inventory management.

---

## 🛠 Tech Stack

- **Language:** Java
- **GUI Framework:** Java Swing, AWT
- **Database:** MySQL
- **Architecture:** CRUD-based management system using JDBC (MySQL Connector/J)

---

## 🚀 Key Features

- **Cattle Management:** Add, update, and monitor cattle details, including age, breed, and health status.
- **Milk Production Tracking:** Log daily milk collection data with timestamps.
- **Sales & Billing:** Generate invoices for customers and track daily revenue.
- **Inventory Control:** Monitor feed stock and medical supplies.
- **Database Integration:** Secure data storage and retrieval using MySQL.

---

## 📂 Project Structure

├── src/               # Java source files (.java)
├── lib/               # JDBC drivers (mysql-connector-java.jar)
├── sql/               # MySQL database schema and table scripts
└── README.md          # Project documentation

---

## ⚙️ Setup and Installation

### Prerequisites
* **JDK 8 or higher**
* **MySQL Server** (XAMPP, WAMP, or MySQL Community Server)
* **IDE:** NetBeans, Eclipse, or VS Code

### Steps to Run
1. **Database Setup:** - Open **phpMyAdmin** or **MySQL Workbench**.
   - Create a new database named `dairy_farm_db`.
   - Import the SQL scripts provided in the `/sql` folder of this repository.
2. **JDBC Configuration:** - Download the **MySQL Connector/J** (`.jar` file).
   - Add the JAR file to your project's library path in your IDE (NetBeans/Eclipse).
3. **Run the Application:** - Open the project folder in your IDE.
   - Update your database connection string in the source code: 
     `jdbc:mysql://localhost:3306/dairy_farm_db`
   - Run the `Main.java` or the Login frame to start the application.
  
     
