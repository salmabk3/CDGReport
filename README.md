# CDGReport

## Overview

**CDGReport** is a secure reporting web application developed with **Java and Spring Boot** as part of an engineering internship project.

The platform allows employees to request reports and the IT department (**DSI**) to process, generate, organize, and deliver them.

Authentication is handled through **Microsoft Active Directory using LDAP**, while application data is stored in a central **SQL Server** database.

The application can also execute read-only SQL queries on external databases:

* Microsoft SQL Server
* Oracle Database
* MySQL

---

## Main Features

### Authentication and Security

* Active Directory authentication using LDAP
* Spring Security integration
* Custom login page
* Role-based access control
* Secure logout
* Employee and administrator route protection

### Employee Features

* Access the employee dashboard
* View personal profile
* Submit report requests
* Track request status
* View report results
* Organize reports using menus and sub-menus
* Export reports in CSV, Excel, and PDF formats

### DSI Features

* Access the administrator dashboard
* View and process report requests
* Select and test external data sources
* Write and execute read-only SQL queries
* Limit execution time and returned rows
* Store report results in JSON format
* Display results as HTML tables
* Organize reports using menus and sub-menus
* Export reports in CSV, Excel, and PDF formats

---

## Report Workflow

```text
Employee submits a request
        │
        ▼
SOUMIS
        │
        ▼
DSI takes the request in charge
        │
        ▼
EN_COURS
        │
        ▼
DSI selects a data source
        │
        ▼
DSI executes a SELECT query
        │
        ▼
The result is stored in JSON format
        │
        ▼
DISPONIBLE
        │
        ▼
The report can be viewed and exported
```

A request can also be rejected:

```text
SOUMIS → REJETE
```

---

## Technologies

### Backend

* Java 17
* Spring Boot
* Spring MVC
* Spring Security
* Spring Data JPA
* Spring JDBC
* Spring LDAP
* Maven

### Databases

* Microsoft SQL Server
* Oracle Database
* MySQL

### Frontend

* HTML5
* CSS3
* JavaScript
* Thymeleaf

### Export

* Apache POI for Excel
* OpenPDF for PDF
* Java CSV generation

### Tools

* IntelliJ IDEA
* SQL Server Management Studio
* Oracle SQL Developer
* MySQL Workbench
* Git and GitHub
* VirtualBox
* Windows Server

---

## Application Architecture

```text
Browser
   │
   ▼
Controller
   │
   ▼
Service
   │
   ├── JPA Repository ──► SQL Server pfaDB
   │
   ├── JDBC ────────────► SQL Server / Oracle / MySQL
   │
   └── LDAP ────────────► Active Directory
```

---

## Project Structure

```text
src
└── main
    ├── java
    │   └── com.example.cdgreport
    │       ├── config
    │       ├── controller
    │       ├── entity
    │       ├── repository
    │       ├── service
    │       └── CdgReportApplication.java
    │
    └── resources
        ├── static
        ├── templates
        ├── application-example.properties
        └── application.properties
```

---

## Main Database Entities

* `DIRECTION`
* `SERVICE`
* `UTILISATEUR`
* `SOURCES_DONNEES`
* `RAPPORT`
* `MENU`
* `SOUS_MENU`
* `UTILISATEUR_MENU`

---

## Report Statuses

* `SOUMIS`
* `EN_COURS`
* `DISPONIBLE`
* `REJETE`

---

## SQL Query Security

Only read-only SQL queries are accepted.

Allowed example:

```sql
SELECT *
FROM RH.ABSENCE;
```

Rejected operations include:

* `INSERT`
* `UPDATE`
* `DELETE`
* `DROP`
* `ALTER`
* `TRUNCATE`
* `CREATE`
* `MERGE`
* `EXEC`

The application also applies:

* Query timeout
* Maximum returned rows
* One SQL statement per execution
* Read-only technical database users

---

## Authorization Rules

| URL          | Access                      |
| ------------ | --------------------------- |
| `/login`     | Public                      |
| `/public/**` | Public                      |
| `/user/**`   | `APP_USERS` or `APP_ADMINS` |
| `/admin/**`  | `APP_ADMINS`                |
| Other routes | Authenticated users         |

---

## Configuration

Real passwords and secrets must not be committed to GitHub.

The repository contains:

```text
src/main/resources/application-example.properties
```

with placeholder values such as:

```properties
CDGREPORT_RH_PASSWORD=CHANGE_ME
CDGREPORT_ORACLE_ACHAT_PASSWORD=CHANGE_ME
CDGREPORT_MYSQL_RETRAITES_PASSWORD=CHANGE_ME
```

The local file:

```text
src/main/resources/application.properties
```

must be ignored by Git.

Recommended `.gitignore`:

```gitignore
target/
.idea/
*.iml
src/main/resources/application.properties
```

---

## Getting Started

### Clone the Repository

```bash
git clone https://github.com/yourusername/CDGReport.git
cd CDGReport
```

### Configure the Application

Create:

```text
src/main/resources/application.properties
```

using:

```text
src/main/resources/application-example.properties
```

Then configure the central database, Active Directory, and external database connections.

### Build the Project

```bash
mvnw.cmd clean compile
```

### Run the Application

```bash
mvnw.cmd spring-boot:run
```

The application is available at:

```text
http://localhost:8080
```

---

## Development Status

### Completed

* LDAP authentication
* Role-based authorization
* Employee and DSI dashboards
* Report request management
* External database connection tests
* Read-only SQL execution
* JSON result storage
* HTML result display
* Dynamic menus and sub-menus
* CSV, Excel, and PDF export
* Secure report authorization

### In Progress

* Internal messaging
* Private conversations
* Report sharing

### Planned

* WebSocket messaging
* Notifications
* Audit logs
* Automated tests
* Docker deployment
* CI/CD pipeline
* Kubernetes deployment

---

## Author

**Student:** Salma Bouka
**School:** ENSA Kénitra
**Company:** CDG – Branche Épargne et Prévoyance

---

## License

This project is intended for educational and internship purposes.
