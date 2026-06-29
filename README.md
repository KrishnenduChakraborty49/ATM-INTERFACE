# ATM Interface (Core Java + JDBC + MySQL)

A complete console-based ATM application featuring permanent storage using **MySQL**, layered architecture, business validation, and JDBC transaction management.

---

## Technical Stack
- **Language**: Java 21+
- **Database**: MySQL 8.0+
- **Connectivity**: JDBC (Java Database Connectivity)
- **Build Tool**: Maven

---

## Key Features
1. **Security & Authentication**: Maximum of 3 failed login attempts lockout.
2. **Layered Clean Architecture**: Modular separation of concerns into Model, DAO, Service, and UI layers.
3. **Robust Input Handling**: Scanners wrapped with parse validations to prevent crashes on non-numeric or empty fields.
4. **JDBC Transaction Management**: Automatic rollback of updates and logs on error during balance transfers.
5. **Database Initialization**: Auto-creates `atm_db` and tables, and populates sample users at launch.
6. **Premium Aesthetics**: Colorized console output (using ANSI escape codes) and formatted transaction history grid.

---

## Database Configuration
Configure database connection properties in `src/main/resources/db.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/
db.name=atm_db
db.username=root
db.password=chakraborty@123
```

The application automatically reads `src/main/resources/schema.sql` at startup to build tables and sample accounts.

### Sample Users Data
| User ID | PIN | Name | Account Number | Initial Balance |
| :--- | :--- | :--- | :--- | :--- |
| **user101** | `1234` | John Doe | `100101` | ₹10,000.00 |
| **user102** | `5678` | Jane Smith | `100102` | ₹25,000.00 |
| **user103** | `9012` | Bob Johnson | `100103` | ₹5,000.00 |

---

## How to Build and Run

### Prerequisites
1. Make sure a MySQL database server is running on `localhost:3306` (or edit `db.properties` configuration).
2. Install Java 21+ and Maven.

### Step 1: Compilation
Compile the project using Maven:
```bash
mvn clean compile
```

### Step 2: Run the Application
Start the application console using the Maven Exec plugin:
```bash
mvn exec:java
```

---

## Project Structure
```text
ATM-Interface/
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── atm/
        │           ├── dao/
        │           │   ├── TransactionDAO.java
        │           │   ├── TransactionDAOImpl.java
        │           │   ├── UserDAO.java
        │           │   └── UserDAOImpl.java
        │           ├── model/
        │           │   ├── Transaction.java
        │           │   └── User.java
        │           ├── service/
        │           │   └── ATMService.java
        │           ├── ui/
        │           │   └── ATMConsole.java
        │           ├── Main.java
        │           └── util/
        │               └── DBConnection.java
        └── resources/
            ├── db.properties
            └── schema.sql
```
