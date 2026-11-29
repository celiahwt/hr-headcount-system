# HR Headcount & Establishment Reporting System

Internal HR system (Java Swing + MySQL + Docker) for coordinating headcount and establishment reports.

## Setup
1. Start MySQL in Docker:
   docker run --name hr-mysql -e MYSQL_ROOT_PASSWORD=yourpassword -p 3307:3306 -v hr-mysql-data:/var/lib/mysql -d mysql:8
2. Run db/schema.sql then db/seed.sql in MySQL Workbench (connect to 127.0.0.1, port 3307).
3. Open the project in NetBeans and run com.hr.app.HrApp.

## Demo logins (password for all: Password123)
sysadmin, hrmanager, hrcoord, engcoord, salescoord, fincoord
