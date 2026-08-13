-- ============================================================
-- DGMS Digital Mine Inspection System — MySQL Schema
-- ============================================================
-- Reference schema matching the JPA entities. If spring.jpa.hibernate.ddl-auto=update
-- is left on (see application.properties), Hibernate will create/maintain these
-- tables automatically and you do NOT need to run this file by hand.
-- Use this file if you prefer to manage the schema explicitly instead
-- (set spring.jpa.hibernate.ddl-auto=none first).

CREATE DATABASE IF NOT EXISTS dgms_mine_inspection;
USE dgms_mine_inspection;

CREATE TABLE IF NOT EXISTS mine (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS inspection (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    mine_id BIGINT NOT NULL,
    inspector VARCHAR(150) NOT NULL,
    gps_lat DOUBLE NULL,
    gps_lng DOUBLE NULL,
    timestamp DATETIME NOT NULL,
    risk_score INT NOT NULL DEFAULT 0,
    criticality ENUM('Low','Medium','High','Critical') NOT NULL DEFAULT 'Low',
    priority VARCHAR(40),
    worst_category VARCHAR(100),
    estimated_resolution_time VARCHAR(60),
    stage ENUM('Submitted','Under_Review','Assigned','Action_Taken','Verified','Closed') NOT NULL DEFAULT 'Submitted',
    signature_data LONGTEXT NULL, -- Phase 3: digital signature, base64 PNG data URL
    mine_type ENUM('UNDERGROUND','OPENCAST') NOT NULL DEFAULT 'UNDERGROUND', -- Underground/Opencast support
    inspection_type ENUM('DAILY','WEEKLY','MONTHLY') NOT NULL DEFAULT 'MONTHLY', -- Phase 6: inspection frequency
    inspection_id VARCHAR(40) UNIQUE NULL, -- Phase 6: backend-generated ID e.g. "UG-D-20260811-001"; NULL for pre-Phase-6 rows
    CONSTRAINT fk_inspection_mine FOREIGN KEY (mine_id) REFERENCES mine(id)
);

CREATE TABLE IF NOT EXISTS inspection_item_result (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inspection_id BIGINT NOT NULL,
    module_id VARCHAR(60) NOT NULL,
    item_id VARCHAR(60) NOT NULL,
    status ENUM('Pass','Fail','NA') NOT NULL,
    severity ENUM('Low','Medium','High','Critical') NULL,
    remarks VARCHAR(1000),
    is_critical_item BOOLEAN NOT NULL DEFAULT FALSE,
    has_photo BOOLEAN NOT NULL DEFAULT FALSE,
    photo_data LONGTEXT NULL, -- Phase 3: actual photo storage, base64 data URL
    CONSTRAINT fk_item_inspection FOREIGN KEY (inspection_id) REFERENCES inspection(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS gas_reading (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inspection_id BIGINT NOT NULL,
    gas_type VARCHAR(20) NOT NULL,
    value DOUBLE NULL,
    status VARCHAR(20),
    CONSTRAINT fk_gas_inspection FOREIGN KEY (inspection_id) REFERENCES inspection(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS hazard_report (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inspection_id BIGINT NOT NULL,
    module_id VARCHAR(60) NOT NULL,
    item_id VARCHAR(60),
    severity VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL,
    officials_notified BOOLEAN NOT NULL DEFAULT FALSE,
    notification_status VARCHAR(30) DEFAULT 'not attempted',
    CONSTRAINT fk_hazard_inspection FOREIGN KEY (inspection_id) REFERENCES inspection(id) ON DELETE CASCADE
);

CREATE INDEX idx_inspection_mine ON inspection(mine_id);
CREATE INDEX idx_inspection_stage ON inspection(stage);
CREATE INDEX idx_item_inspection ON inspection_item_result(inspection_id);
CREATE INDEX idx_item_module ON inspection_item_result(module_id);
CREATE INDEX idx_gas_inspection ON gas_reading(inspection_id);
CREATE INDEX idx_hazard_inspection ON hazard_report(inspection_id);

-- ============================================================
-- Phase 5: Authentication — app_user table
-- ============================================================
-- Table named app_user (not "user") since USER is a reserved word in MySQL.
CREATE TABLE IF NOT EXISTS app_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id VARCHAR(40) NOT NULL UNIQUE,
    full_name VARCHAR(150) NOT NULL,
    password_hash VARCHAR(100) NOT NULL, -- BCrypt hash, 60 chars — 100 leaves headroom
    role ENUM('MINE_INSPECTION_OFFICER','SAFETY_OFFICER','MINE_MANAGER','DGMS_INSPECTOR','GENERAL_MANAGER','ADMIN') NOT NULL,
    department VARCHAR(100),
    mine VARCHAR(100),
    email VARCHAR(150),
    phone VARCHAR(20),
    status ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL,
    updated_at DATETIME NULL,
    last_login DATETIME NULL
);
CREATE INDEX idx_user_employee_id ON app_user(employee_id);
