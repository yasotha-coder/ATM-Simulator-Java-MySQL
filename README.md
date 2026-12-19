# ATM Simulator using Java and MySQL

A console-based ATM Simulator developed using Core Java, JDBC, and MySQL. This project demonstrates database connectivity, secure PIN authentication, transaction management, and basic banking operations.

## Project Overview

The ATM Simulator allows users to securely access their bank accounts and perform basic banking operations through a menu-driven console application.

It uses MySQL to store account information, balances, and transaction records.

## Features

- Secure account login with PIN authentication.
- PIN hashing using PBKDF2 with SHA-256.
- Check account balance.
- Deposit money.
- Withdraw money.
- View mini statement.
- Store transaction history in MySQL.
- Database transaction management using commit and rollback.
- JDBC database connectivity.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java | Application development |
| JDBC | Database connectivity |
| MySQL | Database management |
| Eclipse IDE | Development environment |
| MySQL Connector/J | JDBC driver |

## Project Structure

```text
ATM-Simulator-Java-MySQL/
│
├── src/
│   └── com/
│       └── atm/
│           ├── ATMOperations.java
│           ├── DBConnection.java
│           ├── PasswordUtil.java
│           └── PinMigration.java
│
├── screenshots/
│   └── ATM_Output_Screenshots.png
│
├── README.md
└── .gitignore
```

## Database Design

The project uses a MySQL database named `atm_simulator`.

### 1. Accounts Table

Stores account information:

- Account number
- Account holder name
- Hashed PIN
- Account balance
- Account creation date

### 2. Transactions Table

Stores transaction information:

- Transaction ID
- Account number
- Transaction type
- Transaction amount
- Transaction date
- Description

## Application Menu

```text
================================
          ATM SIMULATOR
================================

1. Check Balance
2. Deposit Money
3. Withdraw Money
4. Mini Statement
5. Exit

Enter Your Choice:
```

## Application Output

The following screenshots illustrate the main application workflows.

![ATM Simulator Output](ATM%20Simulator%20Console%20Workflow.png)

## Installation and Setup

### Prerequisites

- Java Development Kit (JDK)
- Eclipse IDE
- MySQL Server 8.0 or later
- MySQL Connector/J

### Step 1: Clone the Repository

```bash
git clone https://github.com/yasotha-coder/ATM-Simulator-Java-MySQL.git
```

### Step 2: Create the Database

Open MySQL and execute:

```sql
CREATE DATABASE atm_simulator;
```

Create the `accounts` table:

```sql
USE atm_simulator;

CREATE TABLE accounts (
    account_number BIGINT PRIMARY KEY,
    account_holder VARCHAR(100) NOT NULL,
    pin VARCHAR(255) NOT NULL,
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

Create the `transactions` table:

```sql
CREATE TABLE transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    account_number BIGINT NOT NULL,
    transaction_type VARCHAR(30) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    description VARCHAR(255),
    FOREIGN KEY (account_number)
    REFERENCES accounts(account_number)
);
```

Add your own test accounts with PINs securely hashed using the application's `PasswordUtil` class.

### Step 3: Configure Database Connection

Update the database connection settings in `DBConnection.java`.

Configure the following Windows environment variable:

```text
ATM_DB_PASSWORD=your_mysql_password
```

The application uses this environment variable to access the database password.

### Step 4: Add JDBC Driver

Download MySQL Connector/J and add the JAR file to the Eclipse project's Build Path.

### Step 5: Run the Application

1. Open the project in Eclipse.
2. Configure the MySQL connection.
3. Run `ATMOperations.java`.
4. Enter your account number and PIN.
5. Select an operation from the ATM menu.

## Security Features

- PINs are stored using PBKDF2-HMAC-SHA256 hashing.
- Random salt is generated for PIN hashing.
- PreparedStatement is used for SQL queries.
- Database transactions use commit and rollback.
- Database password is configured through an environment variable.

## Learning Outcomes

Through this project, I gained practical experience in:

- Java programming and OOP concepts.
- JDBC database connectivity.
- MySQL database design.
- SQL queries and PreparedStatement.
- Secure password and PIN handling.
- Transaction management.
- Exception handling.
- Building menu-driven Java applications.

## Author

**Yasotha A**

B.Tech Information Technology  
Panimalar Engineering College

GitHub: [yasotha-coder](https://github.com/yasotha-coder)

---

**Project:** ATM Simulator using Java and MySQL  
**Category:** Java Development  
**Status:** Completed
