# CDGReport

## Overview

CDGReport is a secure web application developed with **Spring Boot** as part of a final-year engineering internship project (PFA).

The objective of the project is to modernize an existing reporting system by providing a secure platform where employees can request reports and the IT department (DSI) can manage, generate, and deliver them.

The application uses **Microsoft Active Directory (LDAP)** for authentication and **SQL Server** for business data storage.

---

## Features

### Authentication

- Active Directory (LDAP) authentication
- Secure login with Spring Security
- Role-based access control
- Custom login page
- Logout management
- Session management

### User Management

- Employee profile
- Administrator profile
- Automatic synchronization between Active Directory and SQL Server

### Dashboards

#### Employee Dashboard

- View personal profile
- Submit report requests *(coming soon)*
- View submitted requests *(coming soon)*
- Access generated reports *(coming soon)*

#### Administrator Dashboard

- View pending requests *(coming soon)*
- Manage reports *(coming soon)*
- Execute SQL reports *(coming soon)*
- Manage reporting workflow *(coming soon)*

---

## Technologies

### Backend

- Java 21
- Spring Boot
- Spring MVC
- Spring Security
- Spring Data JPA
- Spring LDAP
- Maven

### Database

- Microsoft SQL Server

### Authentication

- Microsoft Active Directory
- LDAP

### Frontend

- HTML5
- CSS3
- JavaScript
- Thymeleaf

### Development Tools

- IntelliJ IDEA
- SQL Server Management Studio (SSMS)
- Git
- GitHub
- VirtualBox
- Windows Server

---

## Project Architecture

```
Browser
        │
        ▼
Spring MVC Controllers
        │
        ▼
Business Services
        │
        ├──────────────► SQL Server
        │
        └──────────────► Active Directory (LDAP)
```

---

## Current Project Structure

```
src
 └── main
      ├── java
      │     └── com.example.cdgreport
      │             ├── config
      │             ├── controller
      │             ├── entity
      │             ├── repository
      │             ├── service
      │             └── CDGReportApplication.java
      │
      └── resources
            ├── static
            │      ├── css
            │      ├── js
            │      └── images
            │
            ├── templates
            │      ├── admin
            │      ├── auth
            │      ├── fragments
            │      ├── user
            │      └── profile.html
            │
            └── application.properties
```

---

## Authentication Flow

```
User
   │
   ▼
Custom Login Page
   │
   ▼
Spring Security
   │
   ▼
Active Directory (LDAP)
   │
   ▼
Authentication Success
   │
   ▼
SQL Server
   │
   ▼
Load User Profile
   │
   ▼
Employee Dashboard
or
Administrator Dashboard
```

---

## Roles

### Employee

- Access employee dashboard
- View personal profile
- Submit report requests
- View personal reports

### Administrator (DSI)

- Access administrator dashboard
- Manage report requests
- Generate reports
- Execute SQL queries
- Deliver reports to employees

---

## Database

Business information is stored in **SQL Server**.

Examples of managed entities:

- Users
- Services
- Departments
- Report requests
- Reports
- Data sources

Passwords are **never stored** in SQL Server.

Authentication is handled exclusively by Active Directory.

---

## Security

The application uses Spring Security with Active Directory.

Current authorization rules:

| URL | Access |
|------|--------|
| /login | Public |
| /public/** | Public |
| /user/** | APP_USERS & APP_ADMINS |
| /admin/** | APP_ADMINS |
| Others | Authenticated users |

---

## Getting Started

### Clone the repository

```bash
git clone https://github.com/yourusername/CDGReport.git
```

### Open the project

Open the project using IntelliJ IDEA.

### Configure

Create your own:

```
application.properties
```

using:

```
application-example.properties
```

### Run

```bash
./mvnw spring-boot:run
```

or run

```
CDGReportApplication
```

from IntelliJ IDEA.

---

## Future Improvements

- Report request management
- SQL query builder
- Report generation
- PDF and Excel export
- Email notifications
- Audit logs
- Docker deployment
- CI/CD pipeline
- Kubernetes deployment

---

## Author

Developed as a Final Year Engineering Internship Project (PFA).

**Student:** Salma Bouka

**School:** ENSA Kénitra

**Company:** CDG – Branche Épargne et Prévoyance

---

## License

This project is intended for educational and internship purposes.
