# Finance Data Processing and Access Control Backend

This project is a backend system for a finance dashboard that supports role-based access control, financial record management, and aggregated analytics.

It is built to demonstrate backend architecture, clean code practices, and real-world API design using Java 21, Spring Boot, MySQL, and JWT authentication.

## Tech Stack

- Java 21
- Spring Boot
- Spring Security with JWT
- MySQL
- Maven

## Project Structure

```text
com.finance/
├── model/          → User, FinancialRecord
├── dto/            → LoginDTO, RegisterDTO, AdminCreateUserDTO, FinancialRecordDTO, UpdateUserDTO
├── repository/     → UserRepository, FinancialRecordRepository
├── service/        → AuthService, UserService, FinancialRecordService, DashboardService
├── controller/     → AuthController, UserController, FinancialRecordController, DashboardController
├── security/       → JwtUtil, JwtFilter
├── config/         → SecurityConfig
└── enums/          → Role, TransactionType, Category
```

## Setup

1. Create the MySQL database:

```sql
CREATE DATABASE finance_db;
```

2. Update `src/main/resources/application.properties`:

```properties
spring.datasource.username=root
spring.datasource.password=your_password
```

3. Run the application:

```bash
mvn spring-boot:run
```

## Roles & Access Control

| Action                        | VIEWER | ANALYST | ADMIN |
|------------------------------|:------:|:-------:|:-----:|
| View records                 |   ✅    |    ✅    |   ✅   |
| View dashboard               |   ✅    |    ✅    |   ✅   |
| Create/Update/Delete records  |   ❌    |    ❌    |   ✅   |
| Manage users                 |   ❌    |    ❌    |   ✅   |

## API Endpoints

### Auth (Public)

| Method | URL                | Description             |
|--------|--------------------|-------------------------|
| POST   | `/api/auth/register` | Register user        |
| POST   | `/api/auth/login`    | Login and get JWT token |

### Financial Records

| Method | URL               | Description                              |
|--------|-------------------|------------------------------------------|
| GET    | `/api/records`      | List records with filters + pagination |
| GET    | `/api/records/{id}` | Get record by ID                        |
| POST   | `/api/records`      | Create record (ADMIN only)              |
| PUT    | `/api/records/{id}` | Update record (ADMIN only)              |
| DELETE | `/api/records/{id}` | Delete record (ADMIN only)              |

Supported filters:
- `type` (`INCOME` / `EXPENSE`)
- `category`
- `startDate`
- `endDate`
- `page`
- `size`

Example:

```text
GET /api/records?type=INCOME&category=FOOD&page=0&size=10
```

### Dashboard

| Method | URL                    | Description           |
|--------|------------------------|-----------------------|
| GET    | `/api/dashboard/summary` | Get financial summary |

### Users (Admin Only)

| Method | URL             | Description |
|--------|-----------------|-------------|
| POST   | `/api/users`    | Create user |
| GET    | `/api/users`    | List users  |
| GET    | `/api/users/{id}` | Get user  |
| PUT    | `/api/users/{id}` | Update user |
| DELETE | `/api/users/{id}` | Delete user |

## Postman Usage

### Step 1 - Register a Viewer

```json
POST /api/auth/register
{
  "name": "Viewer User",
  "email": "viewer@gmail.com",
  "password": "Viewer@123"
}
```

Public registration creates a `VIEWER` user.

### Step 2 - Create an Admin User

Use an existing admin token and call:

```json
POST /api/users
{
  "name": "Admin User",
  "email": "admin@gmail.com",
  "password": "Admin@123",
  "role": "ADMIN"
}
```

### Step 3 - Login

```json
POST /api/auth/login
{
  "email": "viewer@gmail.com",
  "password": "Viewer@123"
}
```

Copy the JWT token from the response.

### Step 4 - Add Authorization Header

```text
Authorization: Bearer <your_token>
```

### Step 5 - Create a Record as Admin

```json
POST /api/records
{
  "amount": 50000.00,
  "type": "INCOME",
  "category": "SALARY",
  "date": "2024-03-01",
  "notes": "March salary"
}
```

## User Status Handling

Each user has an `active` status:
- Active users can log in and access APIs
- Inactive users cannot log in

This is enforced during authentication.

## Validation

The application validates input data to protect against invalid requests.

Examples:
- Amount must be greater than zero
- Email must be valid
- Required fields must not be empty
- User updates must include at least one field

Validation annotations used include:
- `@NotNull`
- `@NotBlank`
- `@Size`
- `@Email`
- `@DecimalMin`

## Error Handling

Centralized exception handling is implemented using `@RestControllerAdvice`.

Validation error response example:

```json
{
  "success": false,
  "message": "Validation failed",
  "errors": {
    "email": "Email format is invalid"
  }
}
```

Common status codes:
- `400` Bad Request
- `401` Unauthorized
- `403` Forbidden
- `404` Not Found
- `500` Internal Server Error

## Dashboard Logic

The dashboard provides aggregated insights:
- Total income
- Total expenses
- Net balance
- Category-wise totals
- Recent activity
- Monthly trends

## Access Control Implementation

Role-based access is enforced using Spring Security and JWT:
- ADMIN: Full access
- ANALYST: Read records + dashboard
- VIEWER: Read dashboard and records

Security includes:
- JWT filter
- Role-based authorization rules

## Pagination & Filtering

Supported in record listing:
- `page` for page number
- `size` for records per page
- `type` for income/expense filter
- `category` for category filter
- `startDate` and `endDate` for date filtering

## Enums

Role:
- `ADMIN`
- `ANALYST`
- `VIEWER`

TransactionType:
- `INCOME`
- `EXPENSE`

Category:
- `SALARY`
- `INVESTMENT`
- `FREELANCE`
- `FOOD`
- `TRANSPORT`
- `UTILITIES`
- `HEALTHCARE`
- `ENTERTAINMENT`
- `EDUCATION`
- `SHOPPING`
- `RENT`
- `OTHER`

## Assumptions

- Financial records are globally accessible based on role.
- There is no per-user ownership of financial records.
- Dates use ISO format (`YYYY-MM-DD`).
- Categories are predefined enums.
- JWT is used for authentication.

## Future Improvements

- User-specific record ownership
- Swagger/OpenAPI documentation
- Unit and integration tests
- Rate limiting
- Caching for dashboard APIs

## Conclusion

This project demonstrates a clean and scalable backend design with separation of concerns, role-based access control, and practical API structure.

It focuses on clarity, maintainability, and correct backend logic rather than unnecessary complexity.
