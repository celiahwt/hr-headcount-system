-- =====================================================================
-- HR Headcount & Establishment Reporting System - schema.sql
-- MySQL 8.x   (safe to re-run: drops and recreates all tables)
-- =====================================================================
CREATE DATABASE IF NOT EXISTS hr_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hr_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS audit_log;
DROP TABLE IF EXISTS work_request;
DROP TABLE IF EXISTS report_line;
DROP TABLE IF EXISTS report;
DROP TABLE IF EXISTS user_account;
DROP TABLE IF EXISTS employee;
DROP TABLE IF EXISTS job_position;
DROP TABLE IF EXISTS department;
DROP TABLE IF EXISTS organization;
DROP TABLE IF EXISTS enterprise;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- Ecosystem structure
-- ---------------------------------------------------------------------
CREATE TABLE enterprise (
    id   INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    type ENUM('HR','BUSINESS_OPS') NOT NULL
) ENGINE=InnoDB;

CREATE TABLE organization (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    type          ENUM('HR_RECORDS','WORKFORCE_REPORTING','DEPARTMENT') NOT NULL,
    enterprise_id INT NOT NULL,
    CONSTRAINT fk_org_enterprise FOREIGN KEY (enterprise_id)
        REFERENCES enterprise(id) ON DELETE CASCADE,
    UNIQUE KEY uq_org_name (enterprise_id, name)
) ENGINE=InnoDB;

CREATE TABLE department (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100) NOT NULL UNIQUE,
    organization_id INT NOT NULL,
    CONSTRAINT fk_dept_org FOREIGN KEY (organization_id)
        REFERENCES organization(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Establishment (approved positions)
-- ---------------------------------------------------------------------
CREATE TABLE job_position (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    title         VARCHAR(100) NOT NULL,
    department_id INT NOT NULL,
    grade         VARCHAR(10),
    approved      TINYINT(1) NOT NULL DEFAULT 1,
    status        ENUM('FILLED','VACANT','FROZEN') NOT NULL DEFAULT 'VACANT',
    CONSTRAINT fk_pos_dept FOREIGN KEY (department_id)
        REFERENCES department(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Employees (headcount)
-- ---------------------------------------------------------------------
CREATE TABLE employee (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    email           VARCHAR(100) NOT NULL UNIQUE,
    department_id   INT NOT NULL,
    position_id     INT NULL,
    employment_type ENUM('FULL_TIME','PART_TIME','CONTRACT') NOT NULL DEFAULT 'FULL_TIME',
    status          ENUM('ACTIVE','ON_LEAVE','TERMINATED') NOT NULL DEFAULT 'ACTIVE',
    hire_date       DATE NOT NULL,
    CONSTRAINT fk_emp_dept FOREIGN KEY (department_id) REFERENCES department(id),
    CONSTRAINT fk_emp_pos  FOREIGN KEY (position_id)   REFERENCES job_position(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Users and roles
-- ---------------------------------------------------------------------
CREATE TABLE user_account (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(50) NOT NULL UNIQUE,
    password_hash   CHAR(64) NOT NULL,                -- SHA-256 hex
    role            ENUM('SYSTEM_ADMIN','HR_MANAGER','HR_COORDINATOR','DEPT_COORDINATOR') NOT NULL,
    employee_id     INT NULL,
    organization_id INT NULL,
    active          TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT fk_user_emp FOREIGN KEY (employee_id)     REFERENCES employee(id)     ON DELETE SET NULL,
    CONSTRAINT fk_user_org FOREIGN KEY (organization_id) REFERENCES organization(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Reports (published ones are snapshots)
-- ---------------------------------------------------------------------
CREATE TABLE report (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    type           ENUM('HEADCOUNT','ESTABLISHMENT') NOT NULL,
    period         VARCHAR(7) NOT NULL,               -- e.g. 2026-11
    status         ENUM('DRAFT','PENDING_APPROVAL','PUBLISHED') NOT NULL DEFAULT 'DRAFT',
    generated_by   INT NOT NULL,
    published_date DATE NULL,
    created_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_report_user FOREIGN KEY (generated_by) REFERENCES user_account(id),
    UNIQUE KEY uq_report_type_period (type, period)
) ENGINE=InnoDB;

CREATE TABLE report_line (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    report_id     INT NOT NULL,
    department_id INT NOT NULL,
    headcount     INT NOT NULL DEFAULT 0,
    establishment INT NOT NULL DEFAULT 0,
    vacancy       INT NOT NULL DEFAULT 0,             -- establishment - headcount (negative = over)
    CONSTRAINT fk_line_report FOREIGN KEY (report_id)     REFERENCES report(id) ON DELETE CASCADE,
    CONSTRAINT fk_line_dept   FOREIGN KEY (department_id) REFERENCES department(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Work requests
-- ---------------------------------------------------------------------
CREATE TABLE work_request (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    type            ENUM('HEADCOUNT_VERIFICATION','ESTABLISHMENT_CHANGE',
                         'DATA_CORRECTION','REPORT_APPROVAL') NOT NULL,
    message         TEXT NOT NULL,
    status          ENUM('CREATED','ASSIGNED','IN_PROGRESS','COMPLETED','REJECTED')
                         NOT NULL DEFAULT 'CREATED',
    sender_id       INT NOT NULL,
    receiver_id     INT NULL,
    request_date    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolve_date    DATETIME NULL,
    resolution_note TEXT NULL,
    report_id       INT NULL,
    department_id   INT NULL,
    position_id     INT NULL,
    employee_id     INT NULL,
    CONSTRAINT fk_wr_sender   FOREIGN KEY (sender_id)     REFERENCES user_account(id),
    CONSTRAINT fk_wr_receiver FOREIGN KEY (receiver_id)   REFERENCES user_account(id),
    CONSTRAINT fk_wr_report   FOREIGN KEY (report_id)     REFERENCES report(id)       ON DELETE SET NULL,
    CONSTRAINT fk_wr_dept     FOREIGN KEY (department_id) REFERENCES department(id)   ON DELETE SET NULL,
    CONSTRAINT fk_wr_pos      FOREIGN KEY (position_id)   REFERENCES job_position(id) ON DELETE SET NULL,
    CONSTRAINT fk_wr_emp      FOREIGN KEY (employee_id)   REFERENCES employee(id)     ON DELETE SET NULL,
    INDEX idx_wr_receiver_status (receiver_id, status)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Audit trail
-- ---------------------------------------------------------------------
CREATE TABLE audit_log (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT NULL,
    action     VARCHAR(50)  NOT NULL,                 -- e.g. INSERT, UPDATE, DELETE, PUBLISH
    table_name VARCHAR(50)  NOT NULL,
    record_id  INT NULL,
    details    VARCHAR(255) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES user_account(id) ON DELETE SET NULL
) ENGINE=InnoDB;
