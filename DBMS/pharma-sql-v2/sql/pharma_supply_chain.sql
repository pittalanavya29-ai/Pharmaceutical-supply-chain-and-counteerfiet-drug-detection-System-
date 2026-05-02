-- ============================================================
-- PHARMACEUTICAL SUPPLY CHAIN & COUNTERFEIT DETECTION SYSTEM
-- Database: pharma_supply_chain
-- Author: DBMS Project
-- ============================================================

DROP DATABASE IF EXISTS pharma_supply_chain;
CREATE DATABASE pharma_supply_chain;
USE pharma_supply_chain;

-- ============================================================
-- DDL: CREATE TABLES
-- ============================================================

-- 1. USERS TABLE (role-based access)
CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50) NOT NULL UNIQUE,
    password      VARCHAR(100) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    role          ENUM('manufacturer','distributor','pharmacist','regulator','customer') NOT NULL,
    organization  VARCHAR(100),
    license_no    VARCHAR(50),
    email         VARCHAR(100) UNIQUE,
    is_active     BOOLEAN DEFAULT TRUE,
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 2. DRUG MASTER TABLE
CREATE TABLE drugs (
    drug_id          INT AUTO_INCREMENT PRIMARY KEY,
    drug_code        VARCHAR(20) NOT NULL UNIQUE,
    drug_name        VARCHAR(100) NOT NULL,
    generic_name     VARCHAR(100),
    category         ENUM('antibiotic','analgesic','antiviral','antifungal','vitamin','other') DEFAULT 'other',
    composition      VARCHAR(255),
    manufacturer_id  INT NOT NULL,
    min_temp         DECIMAL(5,2) DEFAULT 15.00,
    max_temp         DECIMAL(5,2) DEFAULT 25.00,
    max_humidity     DECIMAL(5,2) DEFAULT 60.00,
    description      TEXT,
    is_active        BOOLEAN DEFAULT TRUE,
    created_at       DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_drug_manufacturer FOREIGN KEY (manufacturer_id) REFERENCES users(user_id)
);

-- 3. BATCH MANAGEMENT TABLE
CREATE TABLE batches (
    batch_id           INT AUTO_INCREMENT PRIMARY KEY,
    batch_code         VARCHAR(30) NOT NULL UNIQUE,
    drug_id            INT NOT NULL,
    manufacturer_id    INT NOT NULL,
    manufacturing_date DATE NOT NULL,
    expiry_date        DATE NOT NULL,
    quantity           INT NOT NULL CHECK (quantity > 0),
    unit_price         DECIMAL(10,2) CHECK (unit_price >= 0),
    current_status     ENUM('manufactured','in_transit','at_distributor','at_pharmacy','sold','recalled') DEFAULT 'manufactured',
    current_location   VARCHAR(100) DEFAULT 'Manufacturing Plant',
    current_handler_id INT,
    temperature        DECIMAL(5,2),
    humidity           DECIMAL(5,2),
    authenticity_score DECIMAL(4,2) DEFAULT 1.00,
    is_flagged         BOOLEAN DEFAULT FALSE,
    flag_reason        VARCHAR(255),
    created_at         DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_batch_drug        FOREIGN KEY (drug_id)         REFERENCES drugs(drug_id),
    CONSTRAINT fk_batch_mfr        FOREIGN KEY (manufacturer_id)  REFERENCES users(user_id),
    CONSTRAINT fk_batch_handler    FOREIGN KEY (current_handler_id) REFERENCES users(user_id),
    CONSTRAINT chk_dates           CHECK (expiry_date > manufacturing_date)
);

-- 4. SUPPLY CHAIN TRANSACTIONS TABLE
CREATE TABLE transactions (
    txn_id           INT AUTO_INCREMENT PRIMARY KEY,
    txn_code         VARCHAR(30) NOT NULL UNIQUE,
    batch_id         INT NOT NULL,
    from_handler_id  INT,
    to_handler_id    INT,
    from_location    VARCHAR(100),
    to_location      VARCHAR(100),
    txn_type         ENUM('manufactured','shipped_to_distributor','received_by_distributor',
                         'shipped_to_pharmacy','received_by_pharmacy','sold_to_customer',
                         'flagged','recalled') NOT NULL,
    quantity         INT,
    temperature      DECIMAL(5,2),
    humidity         DECIMAL(5,2),
    notes            TEXT,
    blockchain_hash  VARCHAR(128),
    previous_hash    VARCHAR(128) DEFAULT '0000000000000000',
    txn_timestamp    DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_txn_batch    FOREIGN KEY (batch_id)        REFERENCES batches(batch_id),
    CONSTRAINT fk_txn_from    FOREIGN KEY (from_handler_id)  REFERENCES users(user_id),
    CONSTRAINT fk_txn_to      FOREIGN KEY (to_handler_id)    REFERENCES users(user_id)
);

-- 5. COUNTERFEIT ALERTS TABLE
CREATE TABLE alerts (
    alert_id       INT AUTO_INCREMENT PRIMARY KEY,
    alert_code     VARCHAR(30) NOT NULL UNIQUE,
    alert_type     ENUM('counterfeit_detected','temperature_anomaly','expiry_warning',
                        'tampering_detected','suspicious_activity') NOT NULL,
    severity       ENUM('low','medium','high','critical') DEFAULT 'medium',
    batch_id       INT,
    message        TEXT NOT NULL,
    reported_by    INT,
    is_resolved    BOOLEAN DEFAULT FALSE,
    resolved_at    DATETIME,
    resolved_by    INT,
    created_at     DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_alert_batch      FOREIGN KEY (batch_id)    REFERENCES batches(batch_id),
    CONSTRAINT fk_alert_reporter   FOREIGN KEY (reported_by) REFERENCES users(user_id),
    CONSTRAINT fk_alert_resolver   FOREIGN KEY (resolved_by) REFERENCES users(user_id)
);

-- 6. AUDIT LOGS TABLE (immutable)
CREATE TABLE audit_logs (
    log_id         INT AUTO_INCREMENT PRIMARY KEY,
    action         VARCHAR(100) NOT NULL,
    performed_by   INT,
    performed_role VARCHAR(50),
    target_table   VARCHAR(50),
    target_id      INT,
    old_value      TEXT,
    new_value      TEXT,
    log_timestamp  DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_log_user FOREIGN KEY (performed_by) REFERENCES users(user_id)
);

-- 7. COMPLIANCE REPORTS TABLE
CREATE TABLE compliance_reports (
    report_id       INT AUTO_INCREMENT PRIMARY KEY,
    report_code     VARCHAR(30) NOT NULL UNIQUE,
    report_type     VARCHAR(50) NOT NULL,
    generated_by    INT NOT NULL,
    report_content  TEXT,
    total_batches   INT DEFAULT 0,
    flagged_count   INT DEFAULT 0,
    genuine_count   INT DEFAULT 0,
    report_date     DATE DEFAULT (CURDATE()),
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_report_user FOREIGN KEY (generated_by) REFERENCES users(user_id)
);

-- ============================================================
-- INDEXES FOR PERFORMANCE OPTIMIZATION
-- ============================================================
CREATE INDEX idx_batches_drug      ON batches(drug_id);
CREATE INDEX idx_batches_mfr       ON batches(manufacturer_id);
CREATE INDEX idx_batches_status    ON batches(current_status);
CREATE INDEX idx_batches_flagged   ON batches(is_flagged);
CREATE INDEX idx_txn_batch         ON transactions(batch_id);
CREATE INDEX idx_txn_type          ON transactions(txn_type);
CREATE INDEX idx_alerts_batch      ON alerts(batch_id);
CREATE INDEX idx_alerts_resolved   ON alerts(is_resolved);
CREATE INDEX idx_audit_action      ON audit_logs(action);

-- ============================================================
-- DCL: USER ROLES & PRIVILEGES
-- ============================================================
-- (Run as root if needed)
-- CREATE USER 'pharma_app'@'localhost' IDENTIFIED BY 'pharma123';
-- GRANT SELECT, INSERT, UPDATE ON pharma_supply_chain.* TO 'pharma_app'@'localhost';
-- GRANT ALL ON pharma_supply_chain.* TO 'pharma_admin'@'localhost';
-- FLUSH PRIVILEGES;

-- ============================================================
-- DML: INSERT DEMO DATA
-- ============================================================

-- Users (password = plain text for demo; hash in production)
INSERT INTO users (username, password, full_name, role, organization, license_no, email) VALUES
('admin',    'admin123',  'System Administrator',  'regulator',    'Drug Control Authority',     'REG-001', 'admin@pharma.com'),
('sunpharma','mfr123',    'Sun Pharmaceuticals',   'manufacturer', 'Sun Pharma Ltd',             'MFR-001', 'mfr@pharma.com'),
('apollodist','dist123',  'Apollo Logistics',      'distributor',  'Apollo Distribution Co',     'DIST-001', 'dist@pharma.com'),
('medplus',  'pharm123',  'MedPlus Pharmacy',      'pharmacist',   'MedPlus Hyderabad',          'PHARM-001','pharm@pharma.com'),
('ravi',     'cust123',   'Ravi Kumar',            'customer',     NULL,                         NULL,       'cust@pharma.com'),
('cipla',    'mfr456',    'Cipla Limited',         'manufacturer', 'Cipla Ltd',                  'MFR-002', 'cipla@pharma.com'),
('wellness', 'dist456',   'Wellness Distributors', 'distributor',  'Wellness Dist Pvt Ltd',      'DIST-002', 'wellness@pharma.com');

-- Drugs
INSERT INTO drugs (drug_code, drug_name, generic_name, category, composition, manufacturer_id, min_temp, max_temp, max_humidity, description) VALUES
('DRG-001', 'Amoxicillin 500mg', 'Amoxicillin Trihydrate', 'antibiotic',  'Amoxicillin 500mg per capsule',      2, 15, 25, 60, 'Broad-spectrum penicillin antibiotic'),
('DRG-002', 'Paracetamol 500mg', 'Acetaminophen',          'analgesic',   'Paracetamol 500mg per tablet',       2, 10, 30, 65, 'Pain reliever and fever reducer'),
('DRG-003', 'Azithromycin 250mg','Azithromycin Dihydrate', 'antibiotic',  'Azithromycin 250mg per tablet',      2, 15, 25, 55, 'Macrolide antibiotic for infections'),
('DRG-004', 'Oseltamivir 75mg',  'Oseltamivir Phosphate',  'antiviral',   'Oseltamivir 75mg per capsule',       6, 10, 25, 60, 'Antiviral used for influenza treatment'),
('DRG-005', 'Vitamin C 500mg',   'Ascorbic Acid',          'vitamin',     'Ascorbic Acid 500mg per tablet',     6, 15, 30, 70, 'Immune system support supplement');

-- Batches
INSERT INTO batches (batch_code, drug_id, manufacturer_id, manufacturing_date, expiry_date, quantity, unit_price, current_status, current_location, current_handler_id, temperature, humidity) VALUES
('BATCH-2024-001', 1, 2, '2024-01-10', '2026-01-10', 5000, 12.50, 'at_pharmacy',    'MedPlus Hyderabad',      4, 22.5, 58.0),
('BATCH-2024-002', 2, 2, '2024-02-15', '2026-02-15', 8000, 5.00,  'at_distributor', 'Apollo Warehouse',       3, 23.0, 60.0),
('BATCH-2024-003', 3, 2, '2024-03-20', '2025-12-20', 3000, 18.00, 'at_pharmacy',    'MedPlus Hyderabad',      4, 21.0, 55.0),
('BATCH-2024-004', 4, 6, '2024-04-05', '2026-04-05', 2000, 45.00, 'in_transit',     'In Transit - Hyderabad', 7, 24.0, 57.0),
('BATCH-2024-005', 5, 6, '2024-05-01', '2026-05-01', 10000, 3.50, 'manufactured',   'Cipla Plant Mumbai',     6, 20.0, 62.0),
('BATCH-2024-006', 1, 2, '2024-01-20', '2025-06-20', 1000, 12.50, 'at_pharmacy',    'MedPlus Hyderabad',      4, 35.0, 80.0); -- flagged: temp anomaly

-- Transactions (supply chain journey)
INSERT INTO transactions (txn_code, batch_id, from_handler_id, to_handler_id, from_location, to_location, txn_type, quantity, temperature, humidity, blockchain_hash, previous_hash) VALUES
('TXN-001-01', 1, NULL, 2, 'Origin',             'Sun Pharma Plant',        'manufactured',             5000, 22.0, 58.0, 'a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2', '0000000000000000'),
('TXN-001-02', 1, 2,    3, 'Sun Pharma Plant',   'Apollo Warehouse',        'shipped_to_distributor',   5000, 22.5, 59.0, 'b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3', 'a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2'),
('TXN-001-03', 1, 3,    3, 'Apollo Warehouse',   'Apollo Warehouse (Rcvd)', 'received_by_distributor',  5000, 22.0, 58.0, 'c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4', 'b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3'),
('TXN-001-04', 1, 3,    4, 'Apollo Warehouse',   'MedPlus Hyderabad',       'shipped_to_pharmacy',      5000, 23.0, 60.0, 'd4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5', 'c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4'),
('TXN-001-05', 1, 4,    4, 'MedPlus Hyderabad',  'MedPlus Hyderabad (Rcvd)','received_by_pharmacy',     5000, 22.5, 58.0, 'e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6', 'd4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5'),
('TXN-002-01', 2, NULL, 2, 'Origin',             'Sun Pharma Plant',        'manufactured',             8000, 23.0, 60.0, 'f1a2b3c4d5e6f1a2b3c4d5e6f1a2b3c4d5e6f1a2b3c4d5e6f1a2b3c4d5e6f1a2', '0000000000000000'),
('TXN-002-02', 2, 2,    3, 'Sun Pharma Plant',   'Apollo Warehouse',        'shipped_to_distributor',   8000, 22.0, 60.0, 'a2b3c4d5e6f1a2b3c4d5e6f1a2b3c4d5e6f1a2b3c4d5e6f1a2b3c4d5e6f1a2b3', 'f1a2b3c4d5e6f1a2b3c4d5e6f1a2b3c4d5e6f1a2b3c4d5e6f1a2b3c4d5e6f1a2'),
('TXN-006-01', 6, NULL, 2, 'Origin',             'Sun Pharma Plant',        'manufactured',             1000, 22.0, 58.0, '111aaa222bbb333ccc444ddd555eee666fff777000111aaa222bbb333ccc444ddd5', '0000000000000000'),
('TXN-006-02', 6, 2,    4, 'Sun Pharma Plant',   'MedPlus Hyderabad',       'shipped_to_pharmacy',      1000, 35.0, 80.0, '222bbb333ccc444ddd555eee666fff777000111aaa222bbb333ccc444ddd555eee6', '111aaa222bbb333ccc444ddd555eee666fff777000111aaa222bbb333ccc444ddd5');

-- Alerts
INSERT INTO alerts (alert_code, alert_type, severity, batch_id, message, reported_by) VALUES
('ALT-001', 'temperature_anomaly', 'high',     6, 'Batch BATCH-2024-006: Temperature 35°C exceeds safe limit of 25°C. Possible drug degradation.', 4),
('ALT-002', 'expiry_warning',      'medium',   3, 'Batch BATCH-2024-003 (Azithromycin): Expires on 2025-12-20. Within 6 months.', 4),
('ALT-003', 'suspicious_activity', 'critical', 6, 'Batch BATCH-2024-006: Humidity 80% far exceeds safe limit 60%. Counterfeit suspected.', 4);

-- Update batch 6 as flagged
UPDATE batches SET is_flagged = TRUE, authenticity_score = 0.55, flag_reason = 'Temperature anomaly: 35C, Humidity anomaly: 80%' WHERE batch_id = 6;


-- ============================================================
-- TCL: TRANSACTION EXAMPLE
-- ============================================================
-- Example of COMMIT/ROLLBACK/SAVEPOINT used in Java JDBC
-- Shown here as reference:
-- START TRANSACTION;
-- SAVEPOINT before_transfer;
-- UPDATE batches SET current_status='in_transit' WHERE batch_id=2;
-- INSERT INTO transactions (...) VALUES (...);
-- INSERT INTO audit_logs (...) VALUES (...);
-- COMMIT;
-- (On error: ROLLBACK TO before_transfer;)


-- ============================================================
-- STORED PROCEDURES
-- ============================================================

DELIMITER $$

-- 1. Authenticate Drug (verify batch authenticity)
CREATE PROCEDURE AuthenticateDrug(IN p_batch_code VARCHAR(30))
BEGIN
    DECLARE v_batch_id INT;
    DECLARE v_drug_name VARCHAR(100);
    DECLARE v_expiry DATE;
    DECLARE v_temp DECIMAL(5,2);
    DECLARE v_humidity DECIMAL(5,2);
    DECLARE v_max_temp DECIMAL(5,2);
    DECLARE v_max_humidity DECIMAL(5,2);
    DECLARE v_score DECIMAL(4,2);
    DECLARE v_status VARCHAR(20);
    DECLARE v_issues TEXT DEFAULT '';

    -- Get batch details
    SELECT b.batch_id, d.drug_name, b.expiry_date, b.temperature, b.humidity,
           b.authenticity_score, d.max_temp, d.max_humidity
    INTO v_batch_id, v_drug_name, v_expiry, v_temp, v_humidity,
         v_score, v_max_temp, v_max_humidity
    FROM batches b
    JOIN drugs d ON b.drug_id = d.drug_id
    WHERE b.batch_code = p_batch_code;

    IF v_batch_id IS NULL THEN
        SELECT 'ERROR' AS result, 'Batch not found - possible counterfeit!' AS message;
    ELSE
        -- Recalculate score
        SET v_score = 1.00;

        IF v_expiry < CURDATE() THEN
            SET v_score = v_score - 0.30;
            SET v_issues = CONCAT(v_issues, 'EXPIRED; ');
        ELSEIF DATEDIFF(v_expiry, CURDATE()) < 30 THEN
            SET v_score = v_score - 0.10;
            SET v_issues = CONCAT(v_issues, 'Expiring soon; ');
        END IF;

        IF v_temp > v_max_temp + 5 OR v_temp < 10 THEN
            SET v_score = v_score - 0.15;
            SET v_issues = CONCAT(v_issues, 'Temperature anomaly; ');
        END IF;

        IF v_humidity > v_max_humidity + 10 THEN
            SET v_score = v_score - 0.15;
            SET v_issues = CONCAT(v_issues, 'Humidity anomaly; ');
        END IF;

        IF v_score >= 0.95 THEN SET v_status = 'GENUINE';
        ELSEIF v_score >= 0.75 THEN SET v_status = 'SUSPICIOUS';
        ELSE SET v_status = 'COUNTERFEIT';
        END IF;

        -- Update score
        UPDATE batches SET authenticity_score = v_score WHERE batch_id = v_batch_id;

        SELECT v_status AS result, v_drug_name AS drug_name,
               v_score AS score, v_expiry AS expiry_date,
               IF(v_issues = '', 'None', v_issues) AS issues;
    END IF;
END$$


-- 2. Flag Counterfeit
CREATE PROCEDURE FlagCounterfeit(IN p_batch_code VARCHAR(30), IN p_reason VARCHAR(255), IN p_reported_by INT)
BEGIN
    DECLARE v_batch_id INT;
    DECLARE v_drug_name VARCHAR(100);
    DECLARE v_alert_code VARCHAR(30);

    SELECT b.batch_id, d.drug_name INTO v_batch_id, v_drug_name
    FROM batches b JOIN drugs d ON b.drug_id = d.drug_id
    WHERE b.batch_code = p_batch_code;

    IF v_batch_id IS NULL THEN
        SELECT 'ERROR: Batch not found' AS message;
    ELSE
        START TRANSACTION;

        UPDATE batches
        SET is_flagged = TRUE, flag_reason = p_reason, authenticity_score = 0.50
        WHERE batch_id = v_batch_id;

        SET v_alert_code = CONCAT('ALT-', v_batch_id, '-', UNIX_TIMESTAMP());

        INSERT INTO alerts (alert_code, alert_type, severity, batch_id, message, reported_by)
        VALUES (v_alert_code, 'counterfeit_detected', 'critical', v_batch_id,
                CONCAT('COUNTERFEIT DETECTED: ', v_drug_name, ' (', p_batch_code, ') - ', p_reason),
                p_reported_by);

        INSERT INTO audit_logs (action, performed_by, target_table, target_id, new_value)
        VALUES ('FLAG_COUNTERFEIT', p_reported_by, 'batches', v_batch_id,
                CONCAT('Flagged as counterfeit: ', p_reason));

        COMMIT;
        SELECT 'SUCCESS: Batch flagged and alert created' AS message, v_alert_code AS alert_code;
    END IF;
END$$


-- 3. Track Supply Chain
CREATE PROCEDURE TrackSupplyChain(IN p_batch_code VARCHAR(30))
BEGIN
    SELECT
        t.txn_code,
        t.txn_type,
        COALESCE(u1.full_name, 'System') AS from_handler,
        COALESCE(u2.full_name, '-')       AS to_handler,
        t.from_location,
        t.to_location,
        t.temperature,
        t.humidity,
        t.blockchain_hash,
        t.previous_hash,
        t.txn_timestamp
    FROM transactions t
    JOIN batches b      ON t.batch_id = b.batch_id
    LEFT JOIN users u1  ON t.from_handler_id = u1.user_id
    LEFT JOIN users u2  ON t.to_handler_id   = u2.user_id
    WHERE b.batch_code = p_batch_code
    ORDER BY t.txn_timestamp ASC;
END$$


-- 4. Detect Anomalies
CREATE PROCEDURE DetectAnomalies()
BEGIN
    -- Temperature anomalies
    SELECT
        b.batch_code,
        d.drug_name,
        b.temperature AS current_temp,
        d.max_temp    AS allowed_max_temp,
        b.humidity    AS current_humidity,
        d.max_humidity AS allowed_max_humidity,
        b.current_location,
        u.full_name   AS handler,
        'TEMPERATURE_ANOMALY' AS anomaly_type
    FROM batches b
    JOIN drugs d ON b.drug_id = d.drug_id
    JOIN users u ON b.current_handler_id = u.user_id
    WHERE (b.temperature > d.max_temp + 5 OR b.humidity > d.max_humidity + 10)
      AND b.current_status NOT IN ('sold','recalled')

    UNION ALL

    -- Expiry warnings
    SELECT
        b.batch_code,
        d.drug_name,
        NULL, NULL, NULL, NULL,
        b.current_location,
        u.full_name,
        'EXPIRY_WARNING'
    FROM batches b
    JOIN drugs d ON b.drug_id = d.drug_id
    JOIN users u ON b.current_handler_id = u.user_id
    WHERE b.expiry_date <= DATE_ADD(CURDATE(), INTERVAL 90 DAY)
      AND b.current_status NOT IN ('sold','recalled');
END$$


-- 5. Transfer Batch (supply chain transfer with transaction)
CREATE PROCEDURE TransferBatch(
    IN p_batch_code    VARCHAR(30),
    IN p_to_user_id    INT,
    IN p_to_location   VARCHAR(100),
    IN p_txn_type      VARCHAR(50),
    IN p_temperature   DECIMAL(5,2),
    IN p_humidity      DECIMAL(5,2),
    IN p_from_user_id  INT,
    IN p_notes         TEXT
)
BEGIN
    DECLARE v_batch_id INT;
    DECLARE v_prev_hash VARCHAR(64);
    DECLARE v_new_hash  VARCHAR(64);
    DECLARE v_txn_code  VARCHAR(30);
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SELECT 'ERROR: Transfer failed - transaction rolled back' AS message;
    END;

    SELECT batch_id INTO v_batch_id FROM batches WHERE batch_code = p_batch_code;

    IF v_batch_id IS NULL THEN
        SELECT 'ERROR: Batch not found' AS message;
    ELSE
        START TRANSACTION;
        SAVEPOINT before_transfer;

        -- Get last hash for chain
        SELECT COALESCE(blockchain_hash, '0000000000000000')
        INTO v_prev_hash
        FROM transactions
        WHERE batch_id = v_batch_id
        ORDER BY txn_timestamp DESC LIMIT 1;

        SET v_txn_code = CONCAT('TXN-', v_batch_id, '-', UNIX_TIMESTAMP());
        SET v_new_hash = MD5(CONCAT(p_batch_code, NOW(), p_to_location, v_prev_hash));

        INSERT INTO transactions (txn_code, batch_id, from_handler_id, to_handler_id,
            from_location, to_location, txn_type, quantity, temperature, humidity,
            notes, blockchain_hash, previous_hash)
        SELECT v_txn_code, v_batch_id, p_from_user_id, p_to_user_id,
               b.current_location, p_to_location, p_txn_type, b.quantity,
               p_temperature, p_humidity, p_notes, v_new_hash, v_prev_hash
        FROM batches b WHERE b.batch_id = v_batch_id;

        UPDATE batches
        SET current_handler_id = p_to_user_id,
            current_location   = p_to_location,
            temperature        = p_temperature,
            humidity           = p_humidity,
            current_status     = CASE
                WHEN p_txn_type LIKE '%distributor%' THEN 'at_distributor'
                WHEN p_txn_type LIKE '%pharmacy%'    THEN 'at_pharmacy'
                WHEN p_txn_type LIKE '%sold%'        THEN 'sold'
                ELSE 'in_transit'
            END
        WHERE batch_id = v_batch_id;

        INSERT INTO audit_logs (action, performed_by, target_table, target_id, new_value)
        VALUES ('BATCH_TRANSFER', p_from_user_id, 'batches', v_batch_id,
                CONCAT('Transferred to ', p_to_location, ' | Hash: ', v_new_hash));

        COMMIT;
        SELECT 'SUCCESS' AS message, v_txn_code AS txn_code, v_new_hash AS new_hash;
    END IF;
END$$


-- 6. Generate Compliance Report
CREATE PROCEDURE GenerateComplianceReport(IN p_generated_by INT)
BEGIN
    DECLARE v_total INT;
    DECLARE v_flagged INT;
    DECLARE v_genuine INT;
    DECLARE v_report_code VARCHAR(30);

    SELECT COUNT(*), SUM(is_flagged), SUM(NOT is_flagged)
    INTO v_total, v_flagged, v_genuine
    FROM batches;

    SET v_report_code = CONCAT('RPT-', DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'));

    INSERT INTO compliance_reports (report_code, report_type, generated_by, total_batches, flagged_count, genuine_count, report_content)
    VALUES (v_report_code, 'COMPLIANCE_SUMMARY', p_generated_by, v_total, v_flagged, v_genuine,
            CONCAT('Total: ', v_total, ' | Genuine: ', v_genuine, ' | Flagged: ', v_flagged,
                   ' | Counterfeit Rate: ', ROUND((v_flagged/v_total)*100, 2), '%'));

    SELECT v_report_code AS report_code, v_total AS total_batches,
           v_genuine AS genuine, v_flagged AS flagged,
           ROUND((v_flagged/v_total)*100, 2) AS counterfeit_rate_pct;
END$$


-- 7. Get Batch Full Info
CREATE PROCEDURE GetBatchInfo(IN p_batch_code VARCHAR(30))
BEGIN
    SELECT
        b.batch_code, d.drug_name, d.generic_name, d.category,
        u.full_name AS manufacturer, u.organization AS mfr_org,
        b.manufacturing_date, b.expiry_date, b.quantity, b.unit_price,
        b.current_status, b.current_location, b.temperature, b.humidity,
        b.authenticity_score, b.is_flagged, b.flag_reason,
        CASE
            WHEN b.authenticity_score >= 0.95 THEN 'GENUINE'
            WHEN b.authenticity_score >= 0.75 THEN 'SUSPICIOUS'
            ELSE 'COUNTERFEIT'
        END AS authenticity_status
    FROM batches b
    JOIN drugs d ON b.drug_id = d.drug_id
    JOIN users u ON b.manufacturer_id = u.user_id
    WHERE b.batch_code = p_batch_code;
END$$


-- 8. Resolve Alert
CREATE PROCEDURE ResolveAlert(IN p_alert_id INT, IN p_resolved_by INT)
BEGIN
    UPDATE alerts
    SET is_resolved = TRUE, resolved_at = NOW(), resolved_by = p_resolved_by
    WHERE alert_id = p_alert_id;

    INSERT INTO audit_logs (action, performed_by, target_table, target_id, new_value)
    VALUES ('RESOLVE_ALERT', p_resolved_by, 'alerts', p_alert_id, 'Alert marked as resolved');

    SELECT 'SUCCESS: Alert resolved' AS message;
END$$


DELIMITER ;


-- ============================================================
-- TRIGGERS
-- ============================================================

DELIMITER $$

-- Trigger 1: Auto audit log on batch creation
CREATE TRIGGER trg_batch_insert_audit
AFTER INSERT ON batches
FOR EACH ROW
BEGIN
    INSERT INTO audit_logs (action, performed_by, target_table, target_id, new_value)
    VALUES ('BATCH_CREATED', NEW.manufacturer_id, 'batches', NEW.batch_id,
            CONCAT('New batch: ', NEW.batch_code, ' | Drug ID: ', NEW.drug_id, ' | Qty: ', NEW.quantity));
END$$


-- Trigger 2: Auto-flag batch if temperature too high on insert
CREATE TRIGGER trg_batch_temp_check_insert
BEFORE INSERT ON batches
FOR EACH ROW
BEGIN
    DECLARE v_max_temp DECIMAL(5,2);
    DECLARE v_max_hum  DECIMAL(5,2);

    SELECT max_temp, max_humidity INTO v_max_temp, v_max_hum
    FROM drugs WHERE drug_id = NEW.drug_id;

    IF NEW.temperature > v_max_temp + 5 OR NEW.humidity > v_max_hum + 10 THEN
        SET NEW.is_flagged   = TRUE;
        SET NEW.flag_reason  = CONCAT('Auto-flagged: Temp=', NEW.temperature, 'C / Humidity=', NEW.humidity, '%');
        SET NEW.authenticity_score = 0.55;
    END IF;
END$$


-- Trigger 3: Auto-flag on temperature update
CREATE TRIGGER trg_batch_temp_check_update
BEFORE UPDATE ON batches
FOR EACH ROW
BEGIN
    DECLARE v_max_temp DECIMAL(5,2);
    DECLARE v_max_hum  DECIMAL(5,2);

    SELECT max_temp, max_humidity INTO v_max_temp, v_max_hum
    FROM drugs WHERE drug_id = NEW.drug_id;

    IF NEW.temperature > v_max_temp + 5 OR NEW.humidity > v_max_hum + 10 THEN
        SET NEW.is_flagged  = TRUE;
        SET NEW.flag_reason = CONCAT('Auto-flagged on update: Temp=', NEW.temperature, 'C / Humidity=', NEW.humidity, '%');
    END IF;
END$$


-- Trigger 4: Audit log on batch update
CREATE TRIGGER trg_batch_update_audit
AFTER UPDATE ON batches
FOR EACH ROW
BEGIN
    IF OLD.current_status <> NEW.current_status OR OLD.is_flagged <> NEW.is_flagged THEN
        INSERT INTO audit_logs (action, target_table, target_id, old_value, new_value)
        VALUES ('BATCH_UPDATED', 'batches', NEW.batch_id,
                CONCAT('Status:', OLD.current_status, ' | Flagged:', OLD.is_flagged),
                CONCAT('Status:', NEW.current_status, ' | Flagged:', NEW.is_flagged));
    END IF;
END$$


-- Trigger 5: Auto create alert when transaction humidity is too high
CREATE TRIGGER trg_txn_anomaly_alert
AFTER INSERT ON transactions
FOR EACH ROW
BEGIN
    DECLARE v_max_hum  DECIMAL(5,2);
    DECLARE v_max_temp DECIMAL(5,2);
    DECLARE v_drug_name VARCHAR(100);
    DECLARE v_batch_code VARCHAR(30);

    SELECT d.max_temp, d.max_humidity, d.drug_name, b.batch_code
    INTO v_max_temp, v_max_hum, v_drug_name, v_batch_code
    FROM batches b JOIN drugs d ON b.drug_id = d.drug_id
    WHERE b.batch_id = NEW.batch_id;

    IF NEW.temperature > v_max_temp + 5 THEN
        INSERT INTO alerts (alert_code, alert_type, severity, batch_id, message, reported_by)
        VALUES (CONCAT('ALT-T-', NEW.txn_id), 'temperature_anomaly', 'high', NEW.batch_id,
                CONCAT('Temperature alert: ', v_drug_name, ' (', v_batch_code, ') at ', NEW.temperature, 'C'),
                NEW.from_handler_id);
    END IF;
END$$


DELIMITER ;


-- ============================================================
-- COMPLEX SQL QUERIES (for analytics / reporting)
-- ============================================================

-- Q1: Supply chain summary per drug
SELECT
    d.drug_name,
    COUNT(DISTINCT b.batch_id)                          AS total_batches,
    SUM(b.quantity)                                     AS total_units,
    SUM(b.is_flagged)                                   AS flagged_batches,
    ROUND(AVG(b.authenticity_score) * 100, 1)          AS avg_score_pct,
    ROUND(SUM(b.is_flagged) / COUNT(*) * 100, 1)       AS counterfeit_rate_pct
FROM drugs d
JOIN batches b ON d.drug_id = b.drug_id
GROUP BY d.drug_id, d.drug_name
ORDER BY flagged_batches DESC;

-- Q2: Full supply chain with handler names (multi-table JOIN)
SELECT
    b.batch_code,
    d.drug_name,
    t.txn_type,
    COALESCE(uf.full_name, 'System') AS from_handler,
    COALESCE(ut.full_name, '-')      AS to_handler,
    t.from_location,
    t.to_location,
    t.temperature,
    t.humidity,
    t.txn_timestamp
FROM transactions t
JOIN batches b     ON t.batch_id       = b.batch_id
JOIN drugs d       ON b.drug_id        = d.drug_id
LEFT JOIN users uf ON t.from_handler_id = uf.user_id
LEFT JOIN users ut ON t.to_handler_id   = ut.user_id
ORDER BY b.batch_code, t.txn_timestamp;

-- Q3: Batches grouped by status
SELECT current_status, COUNT(*) AS count, SUM(quantity) AS total_units
FROM batches
GROUP BY current_status
ORDER BY count DESC;

-- Q4: Nested query - drugs with any flagged batch
SELECT drug_name, drug_code FROM drugs
WHERE drug_id IN (
    SELECT DISTINCT drug_id FROM batches WHERE is_flagged = TRUE
);

-- Q5: Unresolved alerts with batch info
SELECT
    a.alert_code, a.alert_type, a.severity, a.message,
    b.batch_code, d.drug_name, u.full_name AS reported_by, a.created_at
FROM alerts a
JOIN batches b ON a.batch_id  = b.batch_id
JOIN drugs d   ON b.drug_id   = d.drug_id
JOIN users u   ON a.reported_by = u.user_id
WHERE a.is_resolved = FALSE
ORDER BY a.severity DESC, a.created_at DESC;

-- Q6: Monthly batch production trend
SELECT
    DATE_FORMAT(manufacturing_date, '%Y-%m') AS month,
    COUNT(*) AS batches_produced,
    SUM(quantity) AS total_units
FROM batches
GROUP BY month
ORDER BY month;

-- ============================================================
-- CURSOR EXAMPLE (stored procedure with cursor)
-- ============================================================

DELIMITER $$

CREATE PROCEDURE CheckAllBatchExpiry()
BEGIN
    DECLARE v_done       INT DEFAULT 0;
    DECLARE v_batch_id   INT;
    DECLARE v_batch_code VARCHAR(30);
    DECLARE v_drug_name  VARCHAR(100);
    DECLARE v_expiry     DATE;
    DECLARE v_count      INT DEFAULT 0;

    -- Cursor over non-sold, non-recalled batches
    DECLARE cur_batches CURSOR FOR
        SELECT b.batch_id, b.batch_code, d.drug_name, b.expiry_date
        FROM batches b
        JOIN drugs d ON b.drug_id = d.drug_id
        WHERE b.current_status NOT IN ('sold','recalled');

    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = 1;

    CREATE TEMPORARY TABLE IF NOT EXISTS expiry_report (
        batch_code   VARCHAR(30),
        drug_name    VARCHAR(100),
        expiry_date  DATE,
        days_left    INT,
        status_flag  VARCHAR(20)
    );
    DELETE FROM expiry_report;

    OPEN cur_batches;

    batch_loop: LOOP
        FETCH cur_batches INTO v_batch_id, v_batch_code, v_drug_name, v_expiry;
        IF v_done = 1 THEN LEAVE batch_loop; END IF;

        INSERT INTO expiry_report VALUES (
            v_batch_code,
            v_drug_name,
            v_expiry,
            DATEDIFF(v_expiry, CURDATE()),
            CASE
                WHEN v_expiry < CURDATE()                              THEN 'EXPIRED'
                WHEN DATEDIFF(v_expiry, CURDATE()) <= 30              THEN 'EXPIRING_SOON'
                WHEN DATEDIFF(v_expiry, CURDATE()) <= 90              THEN 'EXPIRING_IN_90_DAYS'
                ELSE 'OK'
            END
        );

        SET v_count = v_count + 1;
    END LOOP;

    CLOSE cur_batches;

    SELECT * FROM expiry_report ORDER BY days_left ASC;
    SELECT CONCAT('Checked ', v_count, ' batches') AS summary;
END$$

DELIMITER ;

-- ============================================================
-- VERIFY SETUP
-- ============================================================
SELECT 'Users'             AS tbl, COUNT(*) AS row_count FROM users
UNION ALL
SELECT 'Drugs',                    COUNT(*)          FROM drugs
UNION ALL
SELECT 'Batches',                  COUNT(*)          FROM batches
UNION ALL
SELECT 'Transactions',             COUNT(*)          FROM transactions
UNION ALL
SELECT 'Alerts',                   COUNT(*)          FROM alerts
UNION ALL
SELECT 'Audit Logs',               COUNT(*)          FROM audit_logs;

-- Test stored procedures
CALL AuthenticateDrug('BATCH-2024-001');
CALL GetBatchInfo('BATCH-2024-006');
CALL TrackSupplyChain('BATCH-2024-001');
CALL DetectAnomalies();
CALL CheckAllBatchExpiry();
CALL GenerateComplianceReport(1);
