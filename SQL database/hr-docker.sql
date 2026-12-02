USE hr_db;

-- ===== ENTERPRISE =====
-- 1. INSERT
INSERT INTO enterprise (name, type) VALUES ('Demo Enterprise', 'BUSINESS_OPS');
SET @eid = LAST_INSERT_ID();
SELECT * FROM enterprise;

-- 2. UPDATE
UPDATE enterprise SET name = 'Demo Enterprise Renamed' WHERE id = @eid;
SELECT * FROM enterprise;

-- ===== ORGANIZATION =====
-- 3. INSERT
INSERT INTO organization (name, type, enterprise_id) VALUES ('Demo Dept', 'DEPARTMENT', @eid);
SET @oid = LAST_INSERT_ID();
SELECT * FROM organization;

-- 4. UPDATE
UPDATE organization SET name = 'Demo Dept Renamed' WHERE id = @oid;
SELECT * FROM organization;

-- ===== USER_ACCOUNT =====
-- 5. INSERT (SHA2 gives the same hash as your Java PasswordUtil)
INSERT INTO user_account (username, password_hash, role, organization_id, active)
VALUES ('demo_user', SHA2('Password123', 256), 'DEPT_COORDINATOR', @oid, 1);
SET @uid = LAST_INSERT_ID();
SELECT id, username, role, organization_id, active FROM user_account;

-- 6. UPDATE
UPDATE user_account SET active = 0 WHERE id = @uid;
SELECT id, username, role, organization_id, active FROM user_account;

-- ===== DELETE (children first, then parents) =====
DELETE FROM user_account WHERE id = @uid;
SELECT id, username, role FROM user_account;

DELETE FROM organization WHERE id = @oid;
SELECT * FROM organization;

DELETE FROM enterprise WHERE id = @eid;
SELECT * FROM enterprise;