-- ============================================================
-- Sample data — illustrative only, for demo purposes.
-- Run this once against a fresh schema (spring.sql.init.mode=never by default
-- in application.properties, so this won't auto-run on every restart).
-- ============================================================

USE dgms_mine_inspection;

INSERT INTO mine (name) VALUES
    ('Kusunda Colliery'),
    ('Block II Mine'),
    ('Muraidih OCP'),
    ('Bastacolla Area'),
    ('Sudamdih Mine');

-- Sample inspection 1: routine, all-pass, Kusunda Colliery
INSERT INTO inspection (mine_id, inspector, gps_lat, gps_lng, timestamp, risk_score, criticality, priority, worst_category, estimated_resolution_time, stage)
VALUES ((SELECT id FROM mine WHERE name = 'Kusunda Colliery'), 'R. Kumar', 23.79570, 86.43040, '2026-06-02 09:15:00', 0, 'Low', 'P4 - Routine', NULL, 'Within 15 days', 'Closed');

SET @insp1 = LAST_INSERT_ID();
INSERT INTO inspection_item_result (inspection_id, module_id, item_id, status, severity, remarks, is_critical_item, has_photo) VALUES
    (@insp1, 'ppe', 'helmet', 'Pass', NULL, NULL, TRUE, FALSE),
    (@insp1, 'ppe', 'shoes', 'Pass', NULL, NULL, TRUE, FALSE),
    (@insp1, 'fire', 'extinguisher', 'Pass', NULL, NULL, TRUE, FALSE);
INSERT INTO gas_reading (inspection_id, gas_type, value, status) VALUES
    (@insp1, 'CH4', 0.4, 'Safe'), (@insp1, 'CO', 8, 'Safe'), (@insp1, 'O2', 20.9, 'Safe');

-- Sample inspection 2: critical, Block II Mine — roof support failure + methane warning
INSERT INTO inspection (mine_id, inspector, gps_lat, gps_lng, timestamp, risk_score, criticality, priority, worst_category, estimated_resolution_time, stage)
VALUES ((SELECT id FROM mine WHERE name = 'Block II Mine'), 'S. Devi', 23.76500, 86.41200, '2026-06-10 14:40:00', 62, 'Critical', 'P1 - Immediate', 'ground_roof', 'Immediate (< 2 hrs)', 'Assigned');

SET @insp2 = LAST_INSERT_ID();
INSERT INTO inspection_item_result (inspection_id, module_id, item_id, status, severity, remarks, is_critical_item, has_photo) VALUES
    (@insp2, 'ground_roof', 'roof_support', 'Fail', 'Critical', 'Roof bolts loosening near gallery 3', TRUE, FALSE),
    (@insp2, 'ground_roof', 'roof_cracks', 'Fail', 'High', 'Hairline crack observed', TRUE, FALSE),
    (@insp2, 'ppe', 'helmet', 'Pass', NULL, NULL, TRUE, FALSE);
INSERT INTO gas_reading (inspection_id, gas_type, value, status) VALUES
    (@insp2, 'CH4', 1.2, 'Warning'), (@insp2, 'CO', 12, 'Safe');
INSERT INTO hazard_report (inspection_id, module_id, item_id, severity, created_at, officials_notified, notification_status) VALUES
    (@insp2, 'ground_roof', 'roof_support', 'Critical', '2026-06-10 14:41:00', TRUE, 'sent (stub — no real SMS/email configured)');

-- Sample inspection 3: medium risk, Muraidih OCP — housekeeping issues only
INSERT INTO inspection (mine_id, inspector, gps_lat, gps_lng, timestamp, risk_score, criticality, priority, worst_category, estimated_resolution_time, stage)
VALUES ((SELECT id FROM mine WHERE name = 'Muraidih OCP'), 'A. Singh', 23.81200, 86.39800, '2026-06-18 11:05:00', 18, 'Medium', 'P3 - Within 3 Days', 'housekeeping', 'Within 3 days', 'Under_Review');

SET @insp3 = LAST_INSERT_ID();
INSERT INTO inspection_item_result (inspection_id, module_id, item_id, status, severity, remarks, is_critical_item, has_photo) VALUES
    (@insp3, 'housekeeping', 'waste_removal', 'Fail', 'Low', 'Overdue by 2 days', FALSE, FALSE),
    (@insp3, 'housekeeping', 'coal_spillage', 'Fail', 'Medium', 'Spillage near conveyor 2', FALSE, FALSE);

-- ============================================================
-- Phase 5: Demo users — one per role
-- ============================================================
-- DEMO CREDENTIALS FOR LOCAL TESTING ONLY. All six accounts share the password
-- "Demo@123" below (real BCrypt hashes, generated with bcrypt, cost factor 10 —
-- verified compatible with Spring Security's BCryptPasswordEncoder, which
-- natively supports $2a/$2b/$2y hash versions). Change or remove these before
-- any real deployment.
INSERT INTO app_user (employee_id, full_name, password_hash, role, department, mine, email, phone, status, created_at) VALUES
    ('EMP1001',   'Ravi Kumar',      '$2b$10$bvqXtvT6C7zSEMtZEPX0gOtebuLERsahtJRRJ6Hgm8PHrN3XrKfkK', 'MINE_INSPECTION_OFFICER', 'Safety',      'Kusunda Colliery',  'ravi.kumar@bccl.demo',   '9800000001', 'ACTIVE', NOW()),
    ('SO1001',    'Anjali Sharma',   '$2b$10$TWnG7US6w6Ip6sUeBx4fCOb7IYJEgsPXA9Cc04vl43Yx375gIoZ1e', 'SAFETY_OFFICER',          'Safety',      'Block II Mine',     'anjali.sharma@bccl.demo','9800000002', 'ACTIVE', NOW()),
    ('MM1001',    'Suresh Patil',    '$2b$10$9Sej0Ejx4h8fEKgcY1vGo.1jXNXtYpomOazi8X.h.nKOcIFn3XH46', 'MINE_MANAGER',            'Operations',  'Muraidih OCP',      'suresh.patil@bccl.demo', '9800000003', 'ACTIVE', NOW()),
    ('DGMS1001',  'Vikram Singh',    '$2b$10$oBZo4fPM8usaqw2xuIppCeDyKFi4rHOpuEzjGHvkoEMD8eI1elg3y', 'DGMS_INSPECTOR',          'Regulatory',  NULL,                'vikram.singh@dgms.demo', '9800000004', 'ACTIVE', NOW()),
    ('GM1001',    'Meena Rao',       '$2b$10$HX2YkULxKskJXq2mMfndWekFmWmxITtsD84EuSarYIY23MHaGqFPS', 'GENERAL_MANAGER',         'Executive',   NULL,                'meena.rao@bccl.demo',    '9800000005', 'ACTIVE', NOW()),
    ('ADMIN1001', 'System Admin',    '$2b$10$yFoGT9ik/PEE9lTlClGw2e50C5LGwJoNSHdougiok.YvzVKfs13Wa', 'ADMIN',                   'IT',          NULL,                'admin@bccl.demo',        '9800000006', 'ACTIVE', NOW());
-- All demo passwords: Demo@123
