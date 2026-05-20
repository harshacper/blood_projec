# 🩸 AI Blood Bank & Student Management System

A full-stack, AI-powered Blood Bank Management System built with **Spring Boot**, **MySQL**, **Thymeleaf**, and **Bootstrap 5**.

---

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0+

### 1. Create Database
```sql
CREATE DATABASE bloodbank_db;
```

### 2. Configure Database
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bloodbank_db
spring.datasource.username=root
spring.datasource.password=root
```

### 3. Run Application
```bash
cd parvam_project
mvn spring-boot:run
```

### 4. Access the Application
| URL | Description |
|-----|-------------|
| `http://localhost:8080/` | Home Page |
| `http://localhost:8080/login` | Admin Login |
| `http://localhost:8080/dashboard` | Dashboard |
| `http://localhost:8080/swagger-ui.html` | API Documentation |

### 5. Default Credentials
| Field | Value |
|-------|-------|
| Username | `admin` |
| Password | `admin123` |

---

## 📦 Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Spring Boot 3, Spring MVC, Spring Data JPA |
| Security | Spring Security, BCrypt |
| Database | MySQL 8, Hibernate |
| Frontend | Thymeleaf, Bootstrap 5, Chart.js |
| API Docs | SpringDoc OpenAPI 3 (Swagger UI) |
| Build | Maven |

---

## 🌟 Features

### AI Features
- 🤖 **Blood Availability Prediction** — predicts days to shortage per blood group
- 🎯 **Smart Donor Matching** — recommends compatible eligible donors
- ⚠️ **Emergency Prioritization** — AI scores for pending requests (weighted by rarity + units)
- 🔍 **Duplicate Detection** — catches duplicate registrations by email/phone/name

### Core Features
- 👥 **Student Management** — full CRUD with search, pagination, eligibility tracking
- 🩸 **Blood Stock Management** — real-time 8-group inventory with status cards
- 📋 **Blood Requests** — submit, approve, reject with AI priority queue
- 💉 **Donation Recording** — auto-updates stock & eligibility post-donation
- 🔔 **Notifications** — scheduled daily alerts for low stock & eligible donors
- 📊 **Analytics Dashboard** — 4 real-time Chart.js graphs

### System Features
- 🔐 Form-based authentication (BCrypt)
- 📱 Fully responsive (mobile sidebar toggle)
- 🎨 Dark blood-red premium theme
- 📄 REST APIs with Swagger documentation
- 🌱 Auto data seeding on startup (DataInitializer)

---

## 📁 Project Structure

```
src/main/java/com/bloodbank/
├── controller/              # Web Controllers (Thymeleaf)
│   ├── api/                 # REST API Controllers
│   ├── HomeController.java
│   ├── DashboardController.java
│   ├── StudentController.java
│   ├── BloodStockController.java
│   ├── BloodRequestController.java
│   ├── DonationController.java
│   └── NotificationController.java
├── service/                 # Service Interfaces
│   └── impl/                # Service Implementations
├── entity/                  # JPA Entities
├── repository/              # Spring Data JPA Repositories
├── dto/                     # Data Transfer Objects
├── config/                  # Security, Swagger, DataInitializer
└── exception/               # Global Exception Handler

src/main/resources/
├── templates/               # Thymeleaf HTML Templates
│   ├── home.html
│   ├── admin/login.html
│   ├── dashboard/index.html
│   ├── students/ (list, add, edit, detail, delete)
│   ├── blood-stock/ (list, add, edit)
│   ├── blood-requests/ (list, add)
│   ├── donations/ (list, add)
│   ├── notifications/list.html
│   └── error/ (404.html, error.html)
├── static/
│   ├── css/style.css        # Main CSS (dark theme)
│   └── js/app.js            # Sidebar + utilities
└── application.properties
```

---

## 🛠️ Building for Production

```bash
mvn clean package -DskipTests
java -jar target/blood-bank-1.0.0.jar
```

---

## 📊 Database Tables

| Table | Description |
|-------|-------------|
| `admins` | Admin user credentials |
| `courses` | Available college courses |
| `students` | Student/donor registry |
| `blood_stock` | Current blood inventory (8 groups) |
| `blood_requests` | Patient blood requests |
| `donations` | Donation history |
| `notifications` | System alerts & reminders |

---

## 🔌 REST API Endpoints

Base URL: `http://localhost:8080/api`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/students` | Get all students (paginated) |
| POST | `/api/students` | Create student |
| PUT | `/api/students/{id}` | Update student |
| DELETE | `/api/students/{id}` | Delete student |
| GET | `/api/blood-requests` | Get all requests |
| POST | `/api/blood-requests/{id}/approve` | Approve request |
| GET | `/api/ai/predictions` | AI availability predictions |
| GET | `/api/ai/recommend-donors` | Donor recommendations |

Full docs at: `http://localhost:8080/swagger-ui.html`
