# VolunTrack: Volunteer & Social Work Management Platform

## 1. Project Overview

**VolunTrack** is a console-based Java and MySQL On-the-Job Training (OJT) academic project designed to streamline volunteer coordination and social work event management. It provides a menu-driven command-line interface where volunteers, social organizations, and administrators can interact through role-based workflows backed by a relational MySQL database.

---

## 2. Problem Statement

Social organizations and volunteer groups often manage event registrations, volunteer applications, and organization verification manually using spreadsheets or disconnected messages. This leads to:
- Difficulty verifying legitimate organizations before they publish events.
- Duplicate or unorganized volunteer applications.
- Plain-text or insecure handling of user credentials in basic academic setups.
- Lack of a centralized system to track open events and application statuses.

---

## 3. Proposed Solution

VolunTrack provides a structured, layered Java console application connected to MySQL via JDBC:
- Separates responsibilities across `model`, `dao`, `database`, `service`, `notification`, and `Main` packages.
- Secures user accounts using salted `PBKDF2WithHmacSHA256` password hashing and protects database access with environment-variable credentials and parameterized `PreparedStatement` queries.
- Enforces role-based access for **Admin**, **Organization**, and **Volunteer** users.

---

## 4. Objectives

- Build a clean, beginner-friendly Java console application following layered architecture.
- Implement secure user registration and login with cryptographic password hashing.
- Enable Admin verification (`PENDING`, `APPROVED`, `REJECTED`) for registered organizations.
- Allow approved organizations to create, view, update, and delete social work events.
- Allow volunteers to browse `OPEN` events, submit applications (with duplicate prevention), and track application statuses.
- Provide basic in-memory notifications for session-level updates.

---

## 5. Technologies Used

- **Programming Language:** Java 25
- **Database:** MySQL 8.0.40
- **Database Connectivity:** JDBC with MySQL Connector/J (`lib/mysql-connector-j-26.10.0.jar`)
- **IDE:** Antigravity IDE

---

## 6. Main Features and Modules

1. **User Authentication (`UserModel`, `UserDAO`, `UserService`)**
   - Public registration for `VOLUNTEER` and `ORGANIZATION` accounts (public `ADMIN` registration is blocked).
   - Login authentication with `PBKDF2WithHmacSHA256` verification and role-based menu routing.

2. **Organization Management & Admin Verification (`OrganizationModel`, `OrganizationDAO`, `OrganizationService`)**
   - Organization registration creates a `users` record (`ORGANIZATION` role) and a linked `organizations` record with default `PENDING` status.
   - Admin can view pending organizations and approve or reject them.
   - Only `APPROVED` organizations can access event and application management menus.

3. **Event Management (`EventModel`, `EventDAO`, `EventService`)**
   - Approved organizations can create (`OPEN` by default), view, update, and delete their own events.
   - Events with existing volunteer applications are protected from deletion by MySQL foreign-key constraints.
   - Volunteers can view all currently `OPEN` events.

4. **Application Management (`ApplicationModel`, `ApplicationDAO`, `ApplicationService`)**
   - Volunteers can apply for `OPEN` events and view their submitted applications.
   - Duplicate applications for the same event by the same volunteer are prevented by a database unique constraint.
   - Approved organizations can view, approve, or reject applications belonging to their own events.

5. **In-Memory Notifications (`NotificationModel`, `NotificationService`)**
   - Temporarily stores and retrieves user notifications in an in-memory `ArrayList`.
   - Admin organization approval/rejection sends an in-memory notification to the organization's user ID during the active session.

---

## 7. User Roles

- **Admin (`ADMIN`)**
  - View `PENDING` organizations.
  - Approve or reject organizations (triggers an in-memory notification for the organization user).
- **Organization (`ORGANIZATION`)**
  - Must be `APPROVED` by an Admin to access management features (`PENDING` and `REJECTED` organizations see a status message).
  - Create, view, update, and delete their own events.
  - View, approve, and reject volunteer applications for their own events.
  - View in-memory notifications.
- **Volunteer (`VOLUNTEER`)**
  - View all `OPEN` events.
  - Apply for an event.
  - View submitted applications and their statuses (`PENDING`, `APPROVED`, `REJECTED`).
  - View in-memory notifications.

---

## 8. Project Architecture and Folder Structure

VolunTrack follows a layered architecture:
- `model`: Plain Java data classes with private attributes, constructors, getters, and setters.
- `dao`: JDBC and parameterized SQL operations (`PreparedStatement`, `try-with-resources`).
- `database`: MySQL connection helper (`DBConnection`).
- `service`: Business logic, input validation, and password hashing.
- `notification`: In-memory notification storage and retrieval.
- `Main.java`: Console-based `Scanner` and `switch-case` entry point.

```text
VolunTrack/
├── .gitignore
├── README.md
├── lib/
│   └── mysql-connector-j-26.10.0.jar
├── out/                                  # Compiled .class files (ignored by Git)
└── src/
    ├── Main.java
    ├── UserRegistrationTest.java
    ├── OrganizationRegistrationTest.java
    ├── AdminOrganizationVerificationTest.java
    ├── EventManagementTest.java
    ├── ApplicationManagementTest.java
    ├── NotificationManagementTest.java
    ├── database/
    │   └── DBConnection.java
    ├── model/
    │   ├── UserModel.java
    │   ├── OrganizationModel.java
    │   ├── EventModel.java
    │   ├── ApplicationModel.java
    │   └── NotificationModel.java
    ├── dao/
    │   ├── UserDAO.java
    │   ├── OrganizationDAO.java
    │   ├── EventDAO.java
    │   └── ApplicationDAO.java
    ├── service/
    │   ├── UserService.java
    │   ├── OrganizationService.java
    │   ├── EventService.java
    │   └── ApplicationService.java
    └── notification/
        └── NotificationService.java
```

---

## 9. Database Design

The application connects to the existing MySQL database named `voluntrack` (`jdbc:mysql://localhost:3306/voluntrack`), which contains five tables:

| Table | Purpose |
| :--- | :--- |
| `users` | Stores user accounts (`user_id`, `name`, `email`, `password` hash, `role`: `ADMIN` / `VOLUNTEER` / `ORGANIZATION`, `created_at`). |
| `organizations` | Stores organization profiles (`organization_id`, `user_id`, `organization_name`, `contact_number`, `address`, `verification_status`: `PENDING` / `APPROVED` / `REJECTED`). |
| `events` | Stores social work events (`event_id`, `organization_id`, `event_name`, `description`, `event_date`, `location`, `required_volunteers`, `status`: `OPEN` / `CLOSED`). |
| `applications` | Stores volunteer event applications (`application_id`, `event_id`, `volunteer_id`, `application_date`, `status`: `PENDING` / `APPROVED` / `REJECTED`) with a unique `(event_id, volunteer_id)` constraint. |
| `attendance` | Exists in the `voluntrack` schema (`attendance_id`, `application_id`, `attendance_status`, `marked_at`, `volunteer_hours`), **currently unused** because attendance and contribution tracking are excluded from the current scope. |

---

## 10. Security Features

- **Salted Password Hashing:** Passwords are never stored in plain text. `UserService` hashes passwords using `PBKDF2WithHmacSHA256` (65,536 iterations, 256-bit key) with a unique 16-byte `SecureRandom` salt per password, stored as `iterations:saltBase64:hashBase64`.
- **Constant-Time Verification:** Password checks use `MessageDigest.isEqual()` and clear character arrays in `PBEKeySpec`.
- **Environment Variable for DB Password:** `DBConnection.java` reads the MySQL password from `System.getenv("VOLUNTRACK_DB_PASSWORD")` and throws a clear `SQLException` if it is missing or empty.
- **Parameterized SQL Queries:** All DAO queries use JDBC `PreparedStatement` with `?` placeholders and `try-with-resources` to prevent SQL injection and resource leaks.

---

## 11. Installation and Setup

### Prerequisites
- Java JDK 25
- MySQL 8.0.40
- MySQL Connector/J (`lib/mysql-connector-j-26.10.0.jar`, included in `lib/`)
- PowerShell (Windows)

### 1. Clone or Download the Project
```powershell
git clone <repository-url>
cd VolunTrack
```

### 2. MySQL Database Setup
Ensure MySQL 8.0.40 is running on `localhost:3306` and that the existing `voluntrack` database and its five tables (`users`, `organizations`, `events`, `applications`, `attendance`) are already created beforehand.

### 3. Configure `VOLUNTRACK_DB_PASSWORD` in PowerShell
Set the environment variable for the current PowerShell session before running the application:
```powershell
$env:VOLUNTRACK_DB_PASSWORD = "your_mysql_password"
```
*(Optional)* To save it persistently for your Windows user account:
```powershell
[System.Environment]::SetEnvironmentVariable("VOLUNTRACK_DB_PASSWORD", "your_mysql_password", "User")
```

### 4. Compile and Run
From the `VolunTrack` project root:

```powershell
javac -cp "lib/*" -d out src/database/DBConnection.java src/model/*.java src/dao/*.java src/service/*.java src/notification/NotificationService.java src/Main.java
java -cp "out;lib/*" Main
```

---

## 12. Available Test Classes

Standalone console test classes are included in `src/`:
- `UserRegistrationTest.java`: Tests `UserService.registerUser()` and `UserService.loginUser()` (valid login, wrong password, unregistered email, null/empty inputs).
- `OrganizationRegistrationTest.java`: Tests `OrganizationService.registerOrganization()`, verifies `ORGANIZATION` role and `PENDING` status in MySQL, and checks duplicate email and invalid/optional inputs.
- `AdminOrganizationVerificationTest.java`: Tests `getPendingOrganizations()`, `approveOrganization()`, `rejectOrganization()`, and invalid/unknown IDs.
- `EventManagementTest.java`: Tests `EventService.createEvent()`, `getEventsByOrganization()`, default `OPEN` status in MySQL, and invalid inputs.
- `ApplicationManagementTest.java`: Tests `ApplicationService.applyForEvent()`, `getApplicationsByVolunteer()`, `getApplicationsByEvent()`, `approveApplication()`, and `rejectApplication()`.
- `NotificationManagementTest.java`: Tests in-memory `NotificationService.sendNotification()`, `getNotifications()`, and invalid input rejection.

---

## 13. Project Limitations

- **In-Memory Notifications Only:** `NotificationService` stores notifications in an `ArrayList`, so they are not persisted to MySQL and are lost when the program exits.
- **Notification Scope in `Main.java`:** Volunteer application approval/rejection in `Main.java` does not trigger notifications, and `PENDING` or `REJECTED` organizations cannot access the `View Notifications` option in `Main.java`.
- **Excluded Modules:** Attendance marking and volunteer hour/contribution tracking (`attendance` table) are not implemented.
- **Initial Admin Account:** Public `ADMIN` registration is disabled in `Main.java`; an `ADMIN` user must already exist in the `users` table to use the Admin menu.

---

## 14. Future Scope

- Persist notifications in a dedicated MySQL table and trigger notifications on volunteer application approval/rejection.
- Implement attendance marking and volunteer contribution/hour tracking using the existing `attendance` table.
- Add pagination or filtering for open events and applications.
- Add a graphical or web-based user interface while reusing the existing service and DAO layers.

---

## 15. Author / Academic Project Information

- **Project:** VolunTrack: Volunteer & Social Work Management Platform (OJT Project)
- **Author:** `[ Snehil Singh ]`
- **College / Institute:** `[Vartak College]`
- **Department:** `[Computer Science]`
- **Guide / Mentor:** `[ Maseera Shaikh]`
- **Academic Year:** `[2026-2027]`
