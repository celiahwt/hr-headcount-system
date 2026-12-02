-- =====================================================================
-- seed.sql  -  demo data (run AFTER schema.sql)
-- All demo accounts use password: Password123
-- =====================================================================
USE hr_db;

-- Enterprises and organizations -----------------------------------------
INSERT INTO enterprise (id, name, type) VALUES
 (1, 'HR Enterprise', 'HR'),
 (2, 'Business Operations Enterprise', 'BUSINESS_OPS');

INSERT INTO organization (id, name, type, enterprise_id) VALUES
 (1, 'HR Records Org',        'HR_RECORDS',          1),
 (2, 'Workforce Reporting Org','WORKFORCE_REPORTING', 1),
 (3, 'Engineering Dept',      'DEPARTMENT',          2),
 (4, 'Sales Dept',            'DEPARTMENT',          2),
 (5, 'Finance Dept',          'DEPARTMENT',          2);

INSERT INTO department (id, name, organization_id) VALUES
 (1, 'Human Resources',    1),
 (2, 'Workforce Reporting',2),
 (3, 'Engineering',        3),
 (4, 'Sales',              4),
 (5, 'Finance',            5);

-- Establishment: approved positions ---------------------------------------
INSERT INTO job_position (id, title, department_id, grade, approved, status) VALUES
 (1,  'HR Manager',               1, 'G7', 1, 'FILLED'),
 (2,  'HR Specialist',            1, 'G5', 1, 'FILLED'),
 (3,  'HR Assistant',             1, 'G3', 1, 'FILLED'),
 (4,  'HR Generalist',            1, 'G4', 1, 'VACANT'),
 (5,  'HR Reporting Coordinator', 2, 'G5', 1, 'FILLED'),
 (6,  'Reporting Lead',           2, 'G6', 1, 'FILLED'),
 (7,  'Data Analyst',             2, 'G4', 1, 'VACANT'),
 (8,  'Engineering Director',     3, 'G8', 1, 'FILLED'),
 (9,  'Senior Engineer',          3, 'G6', 1, 'FILLED'),
 (10, 'Senior Engineer',          3, 'G6', 1, 'FILLED'),
 (11, 'Software Engineer',        3, 'G5', 1, 'FILLED'),
 (12, 'Software Engineer',        3, 'G5', 1, 'FILLED'),
 (13, 'QA Engineer',              3, 'G4', 1, 'FILLED'),
 (14, 'DevOps Engineer',          3, 'G5', 1, 'VACANT'),
 (15, 'ML Engineer',              3, 'G6', 1, 'FROZEN'),
 (16, 'Sales Manager',            4, 'G6', 1, 'FILLED'),
 (17, 'Account Executive',        4, 'G4', 1, 'FILLED'),
 (18, 'Account Executive',        4, 'G4', 1, 'FILLED'),
 (19, 'Sales Representative',     4, 'G3', 1, 'FILLED'),
 (20, 'Sales Representative',     4, 'G3', 1, 'VACANT'),
 (21, 'Finance Manager',          5, 'G7', 1, 'FILLED'),
 (22, 'Accountant',               5, 'G4', 1, 'FILLED'),
 (23, 'Financial Analyst',        5, 'G4', 1, 'FILLED'),
 (24, 'Temp Analyst',             5, 'G4', 0, 'FILLED');   -- NOT approved -> over-establishment demo

-- Employees (headcount) ------------------------------------------------------
INSERT INTO employee (id, name, email, department_id, position_id, employment_type, status, hire_date) VALUES
 (1,  'Alice Morgan',  'alice.morgan@company.com',  1, 1,    'FULL_TIME', 'ACTIVE',     '2018-03-12'),
 (2,  'Brian Chen',    'brian.chen@company.com',    1, 2,    'FULL_TIME', 'ACTIVE',     '2020-06-01'),
 (3,  'Carla Diaz',    'carla.diaz@company.com',    1, 3,    'FULL_TIME', 'ACTIVE',     '2022-09-15'),
 (4,  'Dev Patel',     'dev.patel@company.com',     2, 5,    'FULL_TIME', 'ACTIVE',     '2019-01-21'),
 (5,  'Elena Rossi',   'elena.rossi@company.com',   2, 6,    'FULL_TIME', 'ACTIVE',     '2017-11-05'),
 (6,  'Frank Okafor',  'frank.okafor@company.com',  3, 8,    'FULL_TIME', 'ACTIVE',     '2016-04-18'),
 (7,  'Grace Kim',     'grace.kim@company.com',     3, 9,    'FULL_TIME', 'ACTIVE',     '2019-08-12'),
 (8,  'Hiro Tanaka',   'hiro.tanaka@company.com',   3, 10,   'FULL_TIME', 'ACTIVE',     '2020-02-03'),
 (9,  'Isabel Silva',  'isabel.silva@company.com',  3, 11,   'FULL_TIME', 'ACTIVE',     '2021-05-17'),
 (10, 'Jamal Brown',   'jamal.brown@company.com',   3, 12,   'FULL_TIME', 'ON_LEAVE',   '2021-10-04'),
 (11, 'Kara Novak',    'kara.novak@company.com',    3, 13,   'CONTRACT',  'ACTIVE',     '2023-01-09'),
 (12, 'Liam Obrien',   'liam.obrien@company.com',   4, 16,   'FULL_TIME', 'ACTIVE',     '2017-07-24'),
 (13, 'Maya Singh',    'maya.singh@company.com',    4, 17,   'FULL_TIME', 'ACTIVE',     '2020-03-30'),
 (14, 'Noah Wilson',   'noah.wilson@company.com',   4, 18,   'FULL_TIME', 'ACTIVE',     '2021-12-06'),
 (15, 'Olivia Martin', 'olivia.martin@company.com', 4, 19,   'PART_TIME', 'ACTIVE',     '2024-02-19'),
 (16, 'Peter Lopez',   'peter.lopez@company.com',   5, 21,   'FULL_TIME', 'ACTIVE',     '2015-09-14'),
 (17, 'Quinn Davis',   'quinn.davis@company.com',   5, 22,   'FULL_TIME', 'ACTIVE',     '2019-04-08'),
 (18, 'Rita Gomez',    'rita.gomez@company.com',    5, 23,   'FULL_TIME', 'ACTIVE',     '2022-01-31'),
 (19, 'Sam Turner',    'sam.turner@company.com',    5, 24,   'CONTRACT',  'ACTIVE',     '2025-06-02'),
 (20, 'Tina Walker',   'tina.walker@company.com',   3, NULL, 'FULL_TIME', 'TERMINATED', '2018-10-22');

-- User accounts: password for all = Password123 (SHA-256 hex) ------------------
INSERT INTO user_account (id, username, password_hash, role, employee_id, organization_id) VALUES
 (1, 'sysadmin',   SHA2('Password123', 256), 'SYSTEM_ADMIN',     NULL, NULL),
 (2, 'hrmanager',  SHA2('Password123', 256), 'HR_MANAGER',       1,    1),
 (3, 'hrcoord',    SHA2('Password123', 256), 'HR_COORDINATOR',   4,    2),
 (4, 'engcoord',   SHA2('Password123', 256), 'DEPT_COORDINATOR', 7,    3),
 (5, 'salescoord', SHA2('Password123', 256), 'DEPT_COORDINATOR', 13,   4),
 (6, 'fincoord',   SHA2('Password123', 256), 'DEPT_COORDINATOR', 17,   5);

-- Sample report (a past published headcount snapshot) -------------------------
INSERT INTO report (id, type, period, status, generated_by, published_date) VALUES
 (1, 'HEADCOUNT', '2026-10', 'PUBLISHED', 3, '2026-10-31');

INSERT INTO report_line (report_id, department_id, headcount, establishment, vacancy) VALUES
 (1, 1, 3, 4,  1),
 (1, 2, 2, 3,  1),
 (1, 3, 6, 7,  1),
 (1, 4, 4, 5,  1),
 (1, 5, 4, 3, -1);

-- Sample work requests (one of each type, varied status) ----------------------
INSERT INTO work_request (type, message, status, sender_id, receiver_id, request_date, resolve_date, resolution_note, report_id, department_id, position_id, employee_id) VALUES
 ('HEADCOUNT_VERIFICATION', 'Please confirm Engineering headcount for 2026-11.',
   'CREATED',     3, 4, NOW(), NULL, NULL, NULL, 3, NULL, NULL),
 ('ESTABLISHMENT_CHANGE',   'Request to unfreeze ML Engineer position.',
   'ASSIGNED',    4, 2, NOW(), NULL, NULL, NULL, 3, 15,   NULL),
 ('DATA_CORRECTION',        'Kara Novak is listed under Engineering but should be Sales.',
   'IN_PROGRESS', 5, 3, NOW(), NULL, NULL, NULL, 4, NULL, 11),
 ('REPORT_APPROVAL',        'Please approve the 2026-10 headcount report.',
   'COMPLETED',   3, 2, NOW() - INTERVAL 30 DAY, NOW() - INTERVAL 29 DAY, 'Approved and published.', 1, NULL, NULL, NULL);

-- Quick sanity check: the core report query ----------------------------------
SELECT d.id, d.name,
  COUNT(DISTINCT e.id) AS headcount,
  COUNT(DISTINCT p.id) AS establishment,
  COUNT(DISTINCT p.id) - COUNT(DISTINCT e.id) AS vacancy
FROM department d
LEFT JOIN employee e     ON e.department_id = d.id AND e.status IN ('ACTIVE','ON_LEAVE')
LEFT JOIN job_position p ON p.department_id = d.id AND p.approved = 1 AND p.status <> 'FROZEN'
GROUP BY d.id, d.name;
