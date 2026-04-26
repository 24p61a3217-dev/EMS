# Event Management System

Simple role-based event management web application built with Java, Spring Boot, JDBC, MySQL, and JWT.

## What it includes

- Admin login and student login on a clean landing page
- Admin event creation, update, delete, and status management
- Student event browsing and one-click registration
- Unique registration code for every student registration
- Admin registration counts and attendance check-in
- CSV participant report generation
- Seeded demo accounts and sample events

## Requirements derived from the PDF/PPT

The PDF/PPT both pointed to the same core system goals:

- Centralized event management instead of manual sheets/forms
- Separate admin and student roles
- Event registration and attendance tracking
- Registration counts and report generation
- Simple Java + MySQL + JDBC based implementation

This web app turns that desktop-oriented concept into a browser-based version.

## Demo accounts

- Admin: `admin@campus.local` / `admin123`
- Student: `student@campus.local` / `student123`

Students can also create their own account from the login page.

## MySQL configuration

The app reads these environment variables:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `APP_JWT_SECRET`

If you do not set `DB_URL`, the default is:

```text
jdbc:mysql://localhost:3306/event_management_system?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
```

## Run

Build:

```powershell
mvn package
```

Run:

```powershell
$env:DB_USERNAME="your_mysql_username"
$env:DB_PASSWORD="your_mysql_password"
java -jar target\event-management-system-1.0.0.jar
```

Then open:

```text
http://localhost:8080
```

## Main pages

- `/` login and student signup
- `/admin.html` admin dashboard
- `/student.html` student dashboard

## Project structure

- `src/main/java/com/eventmanagement/app/api` REST controllers and API exception handling
- `src/main/java/com/eventmanagement/app/config` JWT filter and demo seed data
- `src/main/java/com/eventmanagement/app/repository` JDBC repositories
- `src/main/java/com/eventmanagement/app/service` auth, admin, and student business logic
- `src/main/resources/static` frontend HTML, CSS, and JavaScript

