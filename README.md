# Employee Management & Payroll System

A full-stack web application for managing employees, departments, salary structures and monthly payroll. The application provides secure role-based access for administrators and HR personnel.

## Features

- JWT-based authentication and authorization
- Role-based access control (ADMIN and HR)
- Employee management with search, pagination and soft deletion
- Department management with activation and deactivation
- Salary structure management
- Salary revisions with historical salary records
- Monthly payroll generation
- Payroll approval and payment status tracking
- Employee payslip view
- Dashboard with summary statistics
- Backend validation and centralized exception handling

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React.js, Vite, Axios, React Router, CSS |
| Backend | Java 22, Spring Boot |
| Security | Spring Security, JWT, BCrypt |
| ORM | Hibernate, Spring Data JPA |
| Database | PostgreSQL |
| Build Tools | Maven, npm |
| API | REST API |

## System Architecture

```text
React Frontend
      |
      | HTTP / JSON / JWT
      v
Spring Boot REST Controllers
      |
      v
Service Layer
      |
      v
Spring Data JPA Repositories
      |
      v
PostgreSQL Database
```

## Project Structure

```text
employee-payroll/
├── src/
│   ├── main/
│   │   ├── java/com/example/employee_payroll/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   └── service/
│   │   └── resources/
│   └── test/
├── frontend/
│   ├── src/
│   │   ├── api/
│   │   ├── components/
│   │   └── pages/
│   └── package.json
├── .gitignore
├── pom.xml
└── README.md
```

## Database Design

| Table | Purpose |
|---|---|
| users | Authentication and user roles |
| employees | Employee information |
| departments | Organizational departments |
| salary_structures | Current employee salaries |
| salary_history | Previous salary structures |
| payrolls | Monthly payroll records and salary snapshots |

## Role-Based Access

| Operation | ADMIN | HR |
|---|---|---|
| Manage employees | Yes | Yes |
| Manage departments | Yes | Yes |
| Manage salary structures | Yes | Yes |
| Generate payroll | Yes | Yes |
| Approve payroll | Yes | No |
| Mark payroll as paid | Yes | No |
| View payslips | Yes | Yes |
| Register HR users via API | Yes | No |

## Payroll Workflow

```text
GENERATED → APPROVED → PAID
```

Payroll records preserve salary snapshots to ensure historical payslips remain unchanged after salary revisions.

## Getting Started

### Prerequisites

- Java 22
- Maven
- Node.js and npm
- PostgreSQL
- Git

### Backend Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE employee_payroll;
```

Configure the following environment variables:

| Variable | Description |
|---|---|
| DB_URL | PostgreSQL connection URL (optional for default local setup) |
| DB_USERNAME | PostgreSQL username |
| DB_PASSWORD | PostgreSQL password |
| JWT_SECRET | Base64-encoded secure signing key |
| ADMIN_EMAIL | Initial administrator email |
| ADMIN_PASSWORD | Initial administrator password |

Generate a secure JWT secret using at least 32 random bytes.

Start the backend:

```bash
mvn spring-boot:run
```

Backend URL: http://localhost:8080

### Frontend Setup

```bash
cd frontend
npm install
```

Create a `.env` file inside the frontend directory using `.env.example` as a reference.

```env
VITE_API_URL=http://localhost:8080/api
```

Start the frontend:

```bash
npm run dev
```

Frontend URL: http://localhost:5173

Log in using the administrator credentials configured during backend setup.

## Main API Endpoints

| Endpoint | Description |
|---|---|
| /api/auth/login | User authentication |
| /api/auth/register | HR user registration |
| /api/employees | Employee management |
| /api/departments | Department management |
| /api/salary-structures | Salary management and revisions |
| /api/payrolls | Payroll generation and management |

## Project Limitations

This application is developed as a learning and portfolio project. Payroll deductions are manually configured, salary calculations do not include proration, and payment status tracking does not perform actual bank transfers.

## Future Enhancements

- PDF payslip export
- Attendance and leave management
- Automated statutory tax calculations
- Advanced payroll reports

## Author

Developed as a Java full-stack portfolio project to demonstrate REST API development, relational database design, authentication, authorization and frontend-backend integration.