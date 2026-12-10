# HR Headcount & Establishment Reporting System

A Java Swing + MySQL desktop application for reporting headcount, establishment and vacancies across two enterprises. This system is for internal use purpose only. All information within the system is sensitive, and it is accessible only to authorized personnel.

## Problem statement

Organizations often disagree about how many people they have and how many positions are approved. HR keeps the official records, but the departments know the real situation. This system gives both sides one shared platform where HR and the departments work together through work requests, so reports are based on data both sides have confirmed.

**Definitions**
- **Headcount** = employees with status ACTIVE or ON_LEAVE
- **Establishment** = approved, non-frozen positions
- **Vacancy** = Establishment - Headcount (negative = over-establishment)

## Enterprises and why both are needed

| Enterprise | Organizations | Role in the solution |
|---|---|---|
| HR Enterprise | HR Records Org, Workforce Reporting Org | Owns official records, approved positions and reports |
| Business Operations Enterprise | Engineering, Sales, Finance | Knows the real situation, verifies headcount, requests changes, reports data errors |

Neither can produce a trustworthy report alone. Work requests are how they cooperate.

## Roles

| Role | Type | Username | What they do |
|---|---|---|---|
| System Admin | Admin | `sysadmin` | Manages enterprises, organizations, user accounts, and sees all data and work requests |
| HR Manager | Admin | `hrmanager` | Manages positions, approves and publishes reports, handles establishment changes |
| HR Coordinator | Normal | `hrcoord` | Maintains employees, generates reports, verifies headcount, handles data corrections |
| Department Coordinator | Normal | `engcoord`, `salescoord`, `fincoord` | Views own department, requests establishment changes and data corrections |

All demo passwords: `Password123`

## Work requests

Status flow: `CREATED -> ASSIGNED -> IN_PROGRESS -> COMPLETED / REJECTED`

| Type | From | To | Between enterprises |
|---|---|---|---|
| Headcount Verification | HR Coordinator | Department Coordinator | Yes |
| Establishment Change | Department Coordinator | HR Manager | Yes |
| Data Correction | Department Coordinator | HR Coordinator | Yes |
| Report Approval | HR Coordinator | HR Manager | No (inside HR) |

Report Approval changes the report: sending it makes it PENDING_APPROVAL, completing it makes it PUBLISHED, rejecting it returns it to DRAFT.

## Object-oriented design

- Abstract class `Role` with four subclasses. Each overrides `createWorkArea()` (polymorphism). `RoleFactory` creates the right one.
- Interface `Routable` and abstract class `WorkRequest` with four subclasses. Each request type says who sends it, who receives it, and whether it crosses enterprises. `WorkRequestFactory` creates them.
- DAO classes isolate all JDBC code from the screens.

![Class diagram](docs/class-diagram.png)
![Use case diagram](docs/use-case-diagram.png.png)

## Tech stack

Java, Swing, Maven, JDBC, MySQL 8 (Docker), mysql-connector-j 8.4.0, NetBeans.

## Setup

1. **Start MySQL in Docker** (port 3307 because 3306 may be taken):
   ```bash
   docker run --name hr-mysql -e MYSQL_ROOT_PASSWORD=yourpassword -e MYSQL_DATABASE=hr_db -p 3307:3306 -d mysql:8
   ```
   If the container already exists: `docker start hr-mysql`
2. **Create the tables and load the sample data** (wait about 20 seconds after the first start):
   ```bash
   docker exec -i hr-mysql mysql -uroot -pyourpassword hr_db < db/schema.sql
   docker exec -i hr-mysql mysql -uroot -pyourpassword hr_db < db/seed.sql
   ```
3. **Check the connection settings** in `src/main/java/com/hr/app/db/DBConnection.java`: the URL uses port `3307`, and `USER` and `PASS` must match the container's root password.
4. **Run:** open the project in NetBeans, choose Run > Clean and Build, then run `HrApp`.
5. Log in with any account from the Roles table.

Expected sample figures (Reports screen, headcount / establishment / vacancy): Human Resources 3/4/1, Workforce Reporting 2/3/1, Engineering 6/7/1, Sales 4/5/1, Finance 4/3/-1.

## Database

10 tables: `enterprise`, `organization`, `department`, `job_position`, `employee`, `user_account`, `report`, `report_line`, `work_request`, `audit_log`. Passwords are stored as SHA-256 hashes.

CRUD evidence from MySQL Workbench is in [`doc:db-curd`](./doc:db-curd).

## Screenshots

All application screens are in [`docs:screeenshots`](./docs:screeenshots), named `role-screen.png`.

## Validation highlights

- Required fields, length limits, email and date formats
- Unique names, emails and usernames
- Role and organization must match (for example, a Department Coordinator must belong to a DEPARTMENT organization)
- Cannot delete records that other records depend on
- Users cannot delete or deactivate their own account
- Work requests can only move along the allowed status flow, and only the receiver can change them
