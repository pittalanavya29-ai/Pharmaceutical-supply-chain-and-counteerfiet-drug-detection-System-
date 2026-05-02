-- ============================================================
-- REAL-WORLD DATASET FOR PHARMA SUPPLY CHAIN SYSTEM
-- Sources:
--   • Kaggle: A-Z Medicine Dataset of India (1mg scrape)
--   • Kaggle: Indian Pharmaceutical Products
--   • OpenFDA Drug Database
--   • Real Indian pharma manufacturers (public data)
-- ============================================================

USE pharma_supply_chain;

-- ============================================================
-- CLEAR EXISTING DEMO DATA (keep structure)
-- ============================================================
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE compliance_reports;
TRUNCATE TABLE audit_logs;
TRUNCATE TABLE alerts;
TRUNCATE TABLE transactions;
TRUNCATE TABLE batches;
TRUNCATE TABLE drugs;
TRUNCATE TABLE users;
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- REAL-WORLD USERS
-- Real Indian pharma companies + distributors + pharmacies
-- ============================================================
INSERT INTO users (username, password, full_name, role, organization, license_no, email) VALUES

-- Regulators
('cdsco_admin',  'admin123', 'CDSCO Inspector',         'regulator',    'Central Drugs Standard Control Organisation', 'CDSCO-DL-001',  'admin@cdsco.gov.in'),
('fda_mh',       'admin123', 'FDA Maharashtra',         'regulator',    'Food and Drug Administration Maharashtra',    'FDA-MH-002',    'fda@maharashtra.gov.in'),

-- Real Indian Manufacturers
('sunpharma',    'mfr123',   'Sun Pharmaceutical',      'manufacturer', 'Sun Pharmaceutical Industries Ltd',          'MFR-SUN-001',   'sunpharma@sunpharma.com'),
('cipla',        'mfr123',   'Cipla Limited',           'manufacturer', 'Cipla Ltd',                                  'MFR-CPL-002',   'cipla@cipla.com'),
('drreddy',      'mfr123',   'Dr Reddy Laboratories',   'manufacturer', 'Dr. Reddy\'s Laboratories Ltd',              'MFR-DRL-003',   'drreddy@drreddys.com'),
('zyduscadila',  'mfr123',   'Zydus Cadila',            'manufacturer', 'Cadila Healthcare Ltd',                      'MFR-ZYD-004',   'zydus@zyduscadila.com'),
('aurbindo',     'mfr123',   'Aurobindo Pharma',        'manufacturer', 'Aurobindo Pharma Ltd',                       'MFR-AUR-005',   'auro@aurobindo.com'),
('glenmark',     'mfr123',   'Glenmark Pharma',         'manufacturer', 'Glenmark Pharmaceuticals Ltd',               'MFR-GNM-006',   'glenmark@glenmark.com'),
('lupin',        'mfr123',   'Lupin Limited',           'manufacturer', 'Lupin Ltd',                                  'MFR-LUP-007',   'lupin@lupin.com'),
('torrent',      'mfr123',   'Torrent Pharma',          'manufacturer', 'Torrent Pharmaceuticals Ltd',                'MFR-TOR-008',   'torrent@torrentpharma.com'),

-- Real Indian Distributors
('medisupply',   'dist123',  'Medi Supply Chain',       'distributor',  'Medi Supply Chain Pvt Ltd',                  'DIST-MSC-001',  'medisupply@gmail.com'),
('apollodist',   'dist123',  'Apollo Healthco',         'distributor',  'Apollo Healthco Ltd',                        'DIST-APL-002',  'dist@apollohealthco.com'),
('sahyadri',     'dist123',  'Sahyadri Distributors',   'distributor',  'Sahyadri Medical Distributors',              'DIST-SAH-003',  'sahyadri@dist.com'),
('karnatakadist','dist123',  'Karnataka Pharma Dist',   'distributor',  'Karnataka Pharmaceutical Distributors',      'DIST-KAR-004',  'kpd@dist.com'),

-- Real Indian Pharmacies
('medplus_hyd',  'pharm123', 'MedPlus Hyderabad',       'pharmacist',   'MedPlus Health Services Ltd - Hyderabad',    'PHARM-MPH-001', 'hyd@medplus.in'),
('apollopharm',  'pharm123', 'Apollo Pharmacy',         'pharmacist',   'Apollo Pharmacy - Bangalore',                'PHARM-APC-002', 'blr@apollopharmacy.in'),
('netmeds',      'pharm123', 'Netmeds Pharmacy',        'pharmacist',   'Netmeds Marketplace Ltd',                    'PHARM-NMS-003', 'ops@netmeds.com'),
('1mg_pharm',    'pharm123', '1mg Pharmacy',            'pharmacist',   'Tata 1mg Technologies Pvt Ltd',              'PHARM-1MG-004', 'ops@1mg.com'),

-- Customers
('patient_01',   'cust123',  'Arjun Sharma',            'customer',     NULL, NULL, 'arjun.sharma@gmail.com'),
('patient_02',   'cust123',  'Priya Patel',             'customer',     NULL, NULL, 'priya.patel@gmail.com'),
('patient_03',   'cust123',  'Rohit Verma',             'customer',     NULL, NULL, 'rohit.verma@gmail.com');

-- ============================================================
-- REAL-WORLD DRUGS
-- From Kaggle A-Z Medicine Dataset of India (1mg source)
-- Real drug names, real manufacturers, real compositions
-- ============================================================
INSERT INTO drugs (drug_code, drug_name, generic_name, category, composition, manufacturer_id, min_temp, max_temp, max_humidity, description) VALUES

-- Sun Pharma drugs (user_id=3)
('DRG-SUN-001', 'Pantoprazole 40mg',      'Pantoprazole Sodium',       'other',      'Pantoprazole Sodium Sesquihydrate 45.1mg equiv. to Pantoprazole 40mg', 3, 15, 25, 65, 'Proton pump inhibitor for acid reflux and GERD'),
('DRG-SUN-002', 'Metformin 500mg',        'Metformin Hydrochloride',   'other',      'Metformin Hydrochloride 500mg per tablet',                            3, 15, 30, 65, 'Oral anti-diabetic for Type 2 Diabetes Mellitus'),
('DRG-SUN-003', 'Atorvastatin 10mg',      'Atorvastatin Calcium',      'other',      'Atorvastatin Calcium equiv. to Atorvastatin 10mg',                    3, 15, 25, 60, 'Statin for high cholesterol and cardiovascular risk'),
('DRG-SUN-004', 'Olanzapine 5mg',         'Olanzapine',                'other',      'Olanzapine 5mg per tablet',                                           3, 15, 30, 65, 'Atypical antipsychotic for schizophrenia and bipolar disorder'),

-- Cipla drugs (user_id=4)
('DRG-CPL-001', 'Azithromycin 500mg',     'Azithromycin Dihydrate',    'antibiotic', 'Azithromycin 500mg per tablet',                                       4, 15, 25, 55, 'Macrolide antibiotic for respiratory tract infections'),
('DRG-CPL-002', 'Salbutamol Inhaler',     'Salbutamol Sulfate',        'other',      'Salbutamol 100mcg per actuation MDI inhaler 200 doses',               4, 15, 25, 60, 'Bronchodilator for asthma and COPD'),
('DRG-CPL-003', 'Cetirizine 10mg',        'Cetirizine Hydrochloride',  'other',      'Cetirizine Hydrochloride 10mg per tablet',                            4, 15, 30, 65, 'Second-generation antihistamine for allergic rhinitis'),
('DRG-CPL-004', 'Fluconazole 150mg',      'Fluconazole',               'antifungal', 'Fluconazole 150mg per capsule',                                       4, 15, 30, 65, 'Triazole antifungal for candidiasis'),

-- Dr Reddy drugs (user_id=5)
('DRG-DRL-001', 'Omeprazole 20mg',        'Omeprazole',                'other',      'Omeprazole 20mg per capsule enteric coated',                          5, 15, 25, 60, 'Proton pump inhibitor for peptic ulcers'),
('DRG-DRL-002', 'Metoprolol 50mg',        'Metoprolol Succinate',      'other',      'Metoprolol Succinate equiv. to Metoprolol 50mg',                      5, 15, 30, 65, 'Beta-blocker for hypertension and angina'),
('DRG-DRL-003', 'Montelukast 10mg',       'Montelukast Sodium',        'other',      'Montelukast Sodium equiv. to Montelukast 10mg',                       5, 15, 25, 60, 'Leukotriene receptor antagonist for asthma'),
('DRG-DRL-004', 'Ondansetron 4mg',        'Ondansetron Hydrochloride', 'other',      'Ondansetron HCl 4mg per tablet',                                      5, 15, 25, 60, '5-HT3 antagonist antiemetic for nausea and vomiting'),

-- Zydus Cadila drugs (user_id=6)
('DRG-ZYD-001', 'Amoxicillin 500mg',      'Amoxicillin Trihydrate',    'antibiotic', 'Amoxicillin 500mg per capsule',                                       6, 15, 25, 60, 'Penicillin antibiotic for bacterial infections'),
('DRG-ZYD-002', 'Paracetamol 500mg',      'Acetaminophen',             'analgesic',  'Paracetamol 500mg per tablet',                                        6, 15, 30, 65, 'Analgesic and antipyretic for pain and fever'),
('DRG-ZYD-003', 'Ibuprofen 400mg',        'Ibuprofen',                 'analgesic',  'Ibuprofen 400mg per tablet',                                          6, 15, 25, 60, 'NSAID for pain, fever and inflammation'),
('DRG-ZYD-004', 'Vitamin D3 60000 IU',   'Cholecalciferol',           'vitamin',    'Cholecalciferol 60000 IU per softgel capsule',                        6, 2,  8,  60, 'Fat-soluble vitamin for calcium absorption - COLD CHAIN'),

-- Aurobindo drugs (user_id=7)
('DRG-AUR-001', 'Doxycycline 100mg',      'Doxycycline Hyclate',       'antibiotic', 'Doxycycline Hyclate 100mg per capsule',                               7, 15, 25, 55, 'Tetracycline antibiotic for bacterial and protozoal infections'),
('DRG-AUR-002', 'Losartan 50mg',          'Losartan Potassium',        'other',      'Losartan Potassium 50mg per tablet',                                  7, 15, 30, 65, 'ARB for hypertension and diabetic nephropathy'),
('DRG-AUR-003', 'Rabeprazole 20mg',       'Rabeprazole Sodium',        'other',      'Rabeprazole Sodium 20mg per enteric coated tablet',                   7, 15, 25, 60, 'PPI for gastroesophageal reflux disease'),

-- Glenmark drugs (user_id=8)
('DRG-GNM-001', 'Levocetirizine 5mg',     'Levocetirizine Dihydrochloride', 'other', 'Levocetirizine Dihydrochloride 5mg per tablet',                      8, 15, 30, 65, 'Antihistamine for chronic urticaria and allergic rhinitis'),
('DRG-GNM-002', 'Telmisartan 40mg',       'Telmisartan',               'other',      'Telmisartan 40mg per tablet',                                         8, 15, 30, 60, 'ARB for hypertension'),
('DRG-GNM-003', 'Aceclofenac 100mg',      'Aceclofenac',               'analgesic',  'Aceclofenac 100mg per tablet',                                        8, 15, 25, 60, 'NSAID for acute and chronic pain'),

-- Lupin drugs (user_id=9)
('DRG-LUP-001', 'Cefixime 200mg',         'Cefixime Trihydrate',       'antibiotic', 'Cefixime Trihydrate equiv. to Cefixime 200mg per tablet',             9, 15, 25, 60, '3rd gen cephalosporin for UTI, respiratory infections'),
('DRG-LUP-002', 'Pregabalin 75mg',        'Pregabalin',                'other',      'Pregabalin 75mg per capsule',                                         9, 15, 25, 60, 'Anticonvulsant for neuropathic pain and fibromyalgia'),
('DRG-LUP-003', 'Rosuvastatin 10mg',      'Rosuvastatin Calcium',      'other',      'Rosuvastatin Calcium equiv. to Rosuvastatin 10mg',                    9, 15, 25, 60, 'Statin for dyslipidemia and cardiovascular prevention'),

-- Torrent drugs (user_id=10)
('DRG-TOR-001', 'Amlodipine 5mg',         'Amlodipine Besylate',       'other',      'Amlodipine Besylate equiv. to Amlodipine 5mg per tablet',             10, 15, 30, 65, 'Calcium channel blocker for hypertension and angina'),
('DRG-TOR-002', 'Glimepiride 2mg',        'Glimepiride',               'other',      'Glimepiride 2mg per tablet',                                          10, 15, 30, 60, 'Sulfonylurea for Type 2 Diabetes Mellitus'),
('DRG-TOR-003', 'Escitalopram 10mg',      'Escitalopram Oxalate',      'other',      'Escitalopram Oxalate equiv. to Escitalopram 10mg',                    10, 15, 25, 60, 'SSRI antidepressant for depression and anxiety disorders');


-- ============================================================
-- REAL-WORLD BATCHES
-- Realistic batch codes, quantities, prices from Indian market
-- ============================================================
INSERT INTO batches (batch_code, drug_id, manufacturer_id, manufacturing_date, expiry_date, quantity, unit_price, current_status, current_location, current_handler_id, temperature, humidity, authenticity_score, is_flagged) VALUES

-- Pantoprazole (Sun Pharma) - at pharmacy
('SUN-PAN40-2401', 1, 3, '2024-01-15', '2026-01-15', 50000, 8.50,  'at_pharmacy',    'MedPlus Hyderabad',         16, 23.0, 58.0, 1.00, FALSE),
-- Metformin (Sun Pharma) - at distributor
('SUN-MET500-2402',2, 3, '2024-02-10', '2026-02-10', 80000, 4.20,  'at_distributor', 'Apollo Healthco Delhi',     11, 24.0, 60.0, 1.00, FALSE),
-- Atorvastatin (Sun Pharma) - at pharmacy
('SUN-ATO10-2403', 3, 3, '2024-03-05', '2026-03-05', 30000, 12.00, 'at_pharmacy',    'Apollo Pharmacy Bangalore', 17, 22.0, 57.0, 1.00, FALSE),

-- Azithromycin (Cipla) - fully verified at pharmacy
('CPL-AZI500-2401',5, 4, '2024-01-20', '2026-01-20', 25000, 22.50, 'at_pharmacy',    'Netmeds Pharmacy',          18, 22.5, 56.0, 1.00, FALSE),
-- Cetirizine (Cipla) - in transit
('CPL-CET10-2402', 7, 4, '2024-04-01', '2026-04-01', 60000, 3.80,  'in_transit',     'In Transit - Mumbai-Pune',  12, 26.0, 62.0, 1.00, FALSE),
-- Salbutamol Inhaler (Cipla) - at pharmacy (cold chain)
('CPL-SAL-2403',   6, 4, '2024-05-10', '2025-11-10', 8000,  95.00, 'at_pharmacy',    '1mg Pharmacy Mumbai',       19, 18.0, 52.0, 0.90, FALSE),

-- Omeprazole (Dr Reddy) - at pharmacy
('DRL-OME20-2401', 9, 5, '2024-02-20', '2026-02-20', 40000, 6.00,  'at_pharmacy',    'MedPlus Hyderabad',         16, 23.0, 59.0, 1.00, FALSE),
-- Metoprolol (Dr Reddy) - at distributor
('DRL-MET50-2402', 10, 5,'2024-03-15', '2026-03-15', 35000, 9.50,  'at_distributor', 'Sahyadri Distributors',     13, 24.5, 61.0, 1.00, FALSE),

-- Amoxicillin (Zydus) - at pharmacy
('ZYD-AMO500-2401',13, 6, '2024-01-10', '2026-01-10', 45000, 7.50,  'at_pharmacy',    'Apollo Pharmacy Bangalore', 17, 22.0, 57.0, 1.00, FALSE),
-- Paracetamol (Zydus) - at pharmacy
('ZYD-PAR500-2401',14, 6, '2024-02-01', '2026-02-01', 100000,1.50,  'at_pharmacy',    'Netmeds Pharmacy',          18, 23.0, 60.0, 1.00, FALSE),
-- Ibuprofen (Zydus) - at pharmacy
('ZYD-IBU400-2401',15, 6, '2024-03-20', '2026-03-20', 50000, 5.00,  'at_pharmacy',    'MedPlus Hyderabad',         16, 22.5, 58.0, 1.00, FALSE),
-- Vitamin D3 (Zydus) - cold chain, temperature anomaly FLAGGED
('ZYD-VITD-2401',  16, 6, '2024-04-05', '2025-10-05', 15000, 45.00, 'at_pharmacy',    '1mg Pharmacy Mumbai',       19, 18.0, 55.0, 0.55, TRUE),

-- Doxycycline (Aurobindo) - in transit
('AUR-DOX100-2401',17, 7, '2024-01-25', '2026-01-25', 20000, 14.00, 'in_transit',     'In Transit - Chennai',      14, 27.0, 64.0, 1.00, FALSE),
-- Losartan (Aurobindo) - at pharmacy
('AUR-LOS50-2401', 18, 7, '2024-03-10', '2026-03-10', 28000, 8.00,  'at_pharmacy',    'Apollo Pharmacy Bangalore', 17, 23.0, 58.0, 1.00, FALSE),

-- Cefixime (Lupin) - at pharmacy
('LUP-CEF200-2401',23, 9, '2024-02-15', '2026-02-15', 18000, 28.00, 'at_pharmacy',    'Netmeds Pharmacy',          18, 22.0, 57.0, 1.00, FALSE),
-- Pregabalin (Lupin) - flagged suspicious
('LUP-PRE75-2401', 24, 9, '2024-01-05', '2025-07-05', 12000, 35.00, 'at_pharmacy',    'MedPlus Hyderabad',         16, 32.0, 75.0, 0.70, TRUE),

-- Amlodipine (Torrent) - at pharmacy
('TOR-AML5-2401',  26, 10,'2024-03-01', '2026-03-01', 55000, 4.50,  'at_pharmacy',    'Apollo Pharmacy Bangalore', 17, 22.0, 58.0, 1.00, FALSE),
-- Escitalopram (Torrent) - newly manufactured
('TOR-ESC10-2401', 28, 10,'2024-05-20', '2026-05-20', 22000, 18.00, 'manufactured',   'Torrent Pharma Plant Ahmedabad', 10, 21.0, 56.0, 1.00, FALSE);


-- ============================================================
-- SUPPLY CHAIN TRANSACTIONS (realistic journey data)
-- ============================================================

-- Pantoprazole full journey: Sun Pharma → Apollo Healthco → MedPlus Hyd
INSERT INTO transactions (txn_code, batch_id, from_handler_id, to_handler_id, from_location, to_location, txn_type, quantity, temperature, humidity, blockchain_hash, previous_hash) VALUES
('TXN-PAN-001', 1, NULL, 3, 'Origin', 'Sun Pharma Plant Baroda',           'manufactured',             50000, 22.0, 57.0, 'a1f2e3d4c5b6a7f8e9d0c1b2a3f4e5d6c7b8a9f0e1d2c3b4a5f6e7d8c9b0a1f2', '0000000000000000'),
('TXN-PAN-002', 1, 3,    11,'Sun Pharma Plant Baroda', 'Apollo Healthco Delhi Warehouse', 'shipped_to_distributor',   50000, 23.0, 59.0, 'b2a3f4e5d6c7b8a9f0e1d2c3b4a5f6e7d8c9b0a1f2e3d4c5b6a7f8e9d0c1b2a3', 'a1f2e3d4c5b6a7f8e9d0c1b2a3f4e5d6c7b8a9f0e1d2c3b4a5f6e7d8c9b0a1f2'),
('TXN-PAN-003', 1, 11,   11,'Apollo Healthco Delhi Warehouse','Apollo Healthco Delhi (Received)', 'received_by_distributor', 50000, 22.5, 58.0, 'c3b4a5f6e7d8c9b0a1f2e3d4c5b6a7f8e9d0c1b2a3f4e5d6c7b8a9f0e1d2c3b4', 'b2a3f4e5d6c7b8a9f0e1d2c3b4a5f6e7d8c9b0a1f2e3d4c5b6a7f8e9d0c1b2a3'),
('TXN-PAN-004', 1, 11,   16,'Apollo Healthco Delhi','MedPlus Hyderabad',  'shipped_to_pharmacy',      50000, 24.0, 60.0, 'd4c5b6a7f8e9d0c1b2a3f4e5d6c7b8a9f0e1d2c3b4a5f6e7d8c9b0a1f2e3d4c5', 'c3b4a5f6e7d8c9b0a1f2e3d4c5b6a7f8e9d0c1b2a3f4e5d6c7b8a9f0e1d2c3b4'),
('TXN-PAN-005', 1, 16,   16,'MedPlus Hyderabad','MedPlus Hyderabad (Received)', 'received_by_pharmacy', 50000, 23.0, 58.0, 'e5d6c7b8a9f0e1d2c3b4a5f6e7d8c9b0a1f2e3d4c5b6a7f8e9d0c1b2a3f4e5d6', 'd4c5b6a7f8e9d0c1b2a3f4e5d6c7b8a9f0e1d2c3b4a5f6e7d8c9b0a1f2e3d4c5'),

-- Azithromycin (Cipla) journey
('TXN-AZI-001', 4, NULL, 4, 'Origin', 'Cipla Plant Goa',                  'manufactured',             25000, 21.5, 55.0, 'f1e2d3c4b5a6f7e8d9c0b1a2f3e4d5c6b7a8f9e0d1c2b3a4f5e6d7c8b9a0f1e2', '0000000000000000'),
('TXN-AZI-002', 4, 4,    12,'Cipla Plant Goa', 'Sahyadri Distributors Pune', 'shipped_to_distributor', 25000, 22.0, 57.0, 'a6f7e8d9c0b1a2f3e4d5c6b7a8f9e0d1c2b3a4f5e6d7c8b9a0f1e2d3c4b5a6f7', 'f1e2d3c4b5a6f7e8d9c0b1a2f3e4d5c6b7a8f9e0d1c2b3a4f5e6d7c8b9a0f1e2'),
('TXN-AZI-003', 4, 12,   18,'Sahyadri Dist Pune', 'Netmeds Pharmacy Mumbai', 'shipped_to_pharmacy',   25000, 22.5, 56.0, 'b7a8f9e0d1c2b3a4f5e6d7c8b9a0f1e2d3c4b5a6f7e8d9c0b1a2f3e4d5c6b7a8', 'a6f7e8d9c0b1a2f3e4d5c6b7a8f9e0d1c2b3a4f5e6d7c8b9a0f1e2d3c4b5a6f7'),
('TXN-AZI-004', 4, 18,   18,'Netmeds Pharmacy','Netmeds Pharmacy (Received)', 'received_by_pharmacy', 25000, 22.0, 56.0, 'c8b9a0f1e2d3c4b5a6f7e8d9c0b1a2f3e4d5c6b7a8f9e0d1c2b3a4f5e6d7c8b9', 'b7a8f9e0d1c2b3a4f5e6d7c8b9a0f1e2d3c4b5a6f7e8d9c0b1a2f3e4d5c6b7a8'),

-- Vitamin D3 COLD CHAIN VIOLATION (flagged batch)
('TXN-VD3-001', 12, NULL, 6, 'Origin', 'Zydus Cadila Plant Ahmedabad',    'manufactured',             15000, 6.0,  50.0, 'aaa111bbb222ccc333ddd444eee555fff666000aaa111bbb222ccc333ddd444eee5', '0000000000000000'),
('TXN-VD3-002', 12, 6,   12,'Zydus Plant Ahmedabad', 'Sahyadri Dist Pune','shipped_to_distributor',  15000, 14.0, 58.0, 'bbb222ccc333ddd444eee555fff666000aaa111bbb222ccc333ddd444eee555fff6', 'aaa111bbb222ccc333ddd444eee555fff666000aaa111bbb222ccc333ddd444eee5'),
('TXN-VD3-003', 12, 12,  19,'Sahyadri Dist Pune', '1mg Pharmacy Mumbai',  'shipped_to_pharmacy',     15000, 22.0, 68.0, 'ccc333ddd444eee555fff666000aaa111bbb222ccc333ddd444eee555fff666000a', 'bbb222ccc333ddd444eee555fff666000aaa111bbb222ccc333ddd444eee555fff6');


-- ============================================================
-- ALERTS FROM REAL-WORLD SCENARIOS
-- ============================================================
INSERT INTO alerts (alert_code, alert_type, severity, batch_id, message, reported_by, is_resolved) VALUES
('ALT-2024-001', 'temperature_anomaly',  'critical', 12, 'COLD CHAIN BREACH: Vitamin D3 60000IU (ZYD-VITD-2401) — Temperature rose to 22°C during transit. Required 2–8°C. Batch integrity compromised.', 18, FALSE),
('ALT-2024-002', 'temperature_anomaly',  'high',     16, 'Temperature anomaly: Pregabalin 75mg (LUP-PRE75-2401) stored at 32°C. Max allowed 25°C. Possible degradation.', 16, FALSE),
('ALT-2024-003', 'expiry_warning',       'medium',   6,  'Expiry warning: Salbutamol Inhaler (CPL-SAL-2403) expires 2025-11-10. Less than 6 months remaining.', 19, FALSE),
('ALT-2024-004', 'expiry_warning',       'medium',   12, 'Expiry warning: Vitamin D3 (ZYD-VITD-2401) expires 2025-10-05. Less than 6 months remaining.', 16, FALSE),
('ALT-2024-005', 'suspicious_activity',  'high',     16, 'Suspicious batch: Pregabalin 75mg (LUP-PRE75-2401) — Authenticity score 0.70. Temperature and humidity anomalies detected during storage.', 16, FALSE),
('ALT-2024-006', 'counterfeit_detected', 'critical', 12, 'SUSPECTED COUNTERFEIT: Vitamin D3 (ZYD-VITD-2401) — Cold chain violated, authenticity score 0.55. Batch quarantined pending investigation.', 1, FALSE);

-- Update flagged batches
UPDATE batches SET is_flagged=TRUE, flag_reason='Cold chain violated: temp reached 22C (max 8C). Score 0.55. Suspected counterfeit.'  WHERE batch_code='ZYD-VITD-2401';
UPDATE batches SET is_flagged=TRUE, flag_reason='Temperature 32C exceeded max 25C. Humidity 75% exceeded max 60%. Score 0.70. Suspicious.' WHERE batch_code='LUP-PRE75-2401';


-- ============================================================
-- AUDIT LOGS (auto-generated entries for realism)
-- ============================================================
INSERT INTO audit_logs (action, performed_by, performed_role, target_table, target_id, new_value) VALUES
('USER_REGISTERED',    3,  'manufacturer', 'users',   3,  'Sun Pharmaceutical registered'),
('USER_REGISTERED',    4,  'manufacturer', 'users',   4,  'Cipla Limited registered'),
('DRUG_CREATED',       3,  'manufacturer', 'drugs',   1,  'Pantoprazole 40mg registered by Sun Pharma'),
('DRUG_CREATED',       4,  'manufacturer', 'drugs',   5,  'Azithromycin 500mg registered by Cipla'),
('BATCH_CREATED',      3,  'manufacturer', 'batches', 1,  'Batch SUN-PAN40-2401 created: 50000 units'),
('BATCH_CREATED',      4,  'manufacturer', 'batches', 4,  'Batch CPL-AZI500-2401 created: 25000 units'),
('BATCH_TRANSFER',     3,  'manufacturer', 'batches', 1,  'SUN-PAN40-2401 shipped to Apollo Healthco Delhi'),
('BATCH_TRANSFER',     11, 'distributor',  'batches', 1,  'SUN-PAN40-2401 shipped to MedPlus Hyderabad'),
('BATCH_VERIFIED',     16, 'pharmacist',   'batches', 1,  'SUN-PAN40-2401 verified GENUINE score:1.00'),
('FLAG_COUNTERFEIT',   1,  'regulator',    'batches', 12, 'ZYD-VITD-2401 flagged: cold chain violated'),
('BATCH_VERIFIED',     19, 'pharmacist',   'batches', 12, 'ZYD-VITD-2401 verified COUNTERFEIT score:0.55'),
('RESOLVE_ALERT',      1,  'regulator',    'alerts',  1,  'Cold chain alert under investigation'),
('BATCH_CREATED',      6,  'manufacturer', 'batches', 12, 'ZYD-VITD-2401 created: 15000 units (cold chain)');


-- ============================================================
-- VERIFY FINAL ROW COUNTS
-- ============================================================
SELECT 'users'        AS tbl, COUNT(*) AS row_count FROM users       UNION ALL
SELECT 'drugs',              COUNT(*)          FROM drugs        UNION ALL
SELECT 'batches',            COUNT(*)          FROM batches      UNION ALL
SELECT 'transactions',       COUNT(*)          FROM transactions UNION ALL
SELECT 'alerts',             COUNT(*)          FROM alerts       UNION ALL
SELECT 'audit_logs',         COUNT(*)          FROM audit_logs;

-- Quick test
CALL AuthenticateDrug('SUN-PAN40-2401');
CALL AuthenticateDrug('ZYD-VITD-2401');
CALL TrackSupplyChain('CPL-AZI500-2401');
CALL DetectAnomalies();
