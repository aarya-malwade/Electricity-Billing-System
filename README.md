# Electricity Billing System

## Quick Start

### ✅ Easiest Way to Run (Recommended)

Double-click `run.bat` from this folder:
```
C:\Users\HP\Desktop\Electricitybillingsystem1\run.bat
```

This will:
1. Check for the MySQL Connector JAR
2. Compile all Java files
3. Start the application with the correct classpath

### 🔧 Manual Run (if needed)

From command prompt in this folder:
```batch
javac -cp lib\mysql-connector-j-9.7.0.jar src\*.java
java -cp lib\mysql-connector-j-9.7.0.jar;src LoginPage
```

## ⚠️ Important Notes

- **MySQL Database Required**: Make sure MySQL is running and the database `electricity_db` exists
- **Database Credentials**: Username: `root`, Password: `13072004` (configured in `DBConnection.java`)
- **JDBC Driver**: The MySQL Connector JAR (`lib/mysql-connector-j-9.7.0.jar`) must be present

## 🔑 Login Credentials

Username: `admin`  
Password: `admin`

## ✨ Features

1. **Login Page** - Secure admin login
2. **New Customer** - Add new customers to the system
3. **Generate Bill** - Create electricity bills for customers
4. **Invoice** - View and print bill invoices

## ❌ If You Get "JDBC Driver Not Found" Error

This means the MySQL Connector JAR is not on the classpath. **Always use `run.bat`** to start the application—it automatically includes the driver.

**Do NOT** use VS Code's direct Run button or Java Code Runner extension, as they don't include the MySQL JAR on the classpath.
