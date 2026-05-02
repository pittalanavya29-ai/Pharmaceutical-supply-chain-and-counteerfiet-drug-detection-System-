# Pharmaceutical Supply Chain & Counterfeit Detection System
## NetBeans + JDBC + MySQL  |  Light Theme  |  Real-World Data

### Setup (3 steps)

**Step 1 — MySQL**
1. Open MySQL Workbench
2. Run `pharma_supply_chain.sql` (creates tables, procedures, triggers)
3. Run `real_world_dataset.sql` (loads real Indian pharma data)

**Step 2 — NetBeans**
1. File → New Project → Java Application → name: PharmaSupplyChain
2. Right-click Source Packages → New Package: `pharma.db` and `pharma.ui`
3. Copy DBConnection.java → pharma.db
4. Copy all other .java files → pharma.ui
5. Right-click project → Properties → Libraries → Add JAR → add mysql-connector-j.jar
6. Properties → Run → Main Class: pharma.ui.LoginFrame

**Step 3 — Set password**
Open DBConnection.java, line: `private static final String PASSWORD = "";`
If you have a MySQL root password, put it there. Otherwise leave empty.

### Demo Logins
| Role | Username | Password |
|------|----------|---------|
| Regulator/Admin | cdsco_admin | admin123 |
| Manufacturer | sunpharma | mfr123 |
| Distributor | apollodist | dist123 |
| Pharmacist | medplus_hyd | pharm123 |
| Customer | patient_01 | cust123 |

### What Each Role Can Do
- **Manufacturer** — Register drugs, create batches (auto-generates blockchain hash), view inventory
- **Distributor** — View batches, record transfers (calls TransferBatch stored procedure), verify drugs
- **Pharmacist** — Inventory management, verify drugs, flag counterfeits, resolve alerts
- **Regulator** — Full analytics, detect anomalies, generate compliance report, expiry check, audit logs
- **Customer** — Verify drug authenticity, view supply chain journey

### Database Components (for evaluation)
| Component | What's implemented |
|-----------|-------------------|
| DDL | 7 tables, PK/FK/CHECK/UNIQUE/NOT NULL constraints |
| DML | INSERT/UPDATE in all forms |
| TCL | COMMIT/ROLLBACK/SAVEPOINT in TransferBatch procedure |
| Joins | Multi-table JOINs in all queries |
| Aggregates | COUNT/AVG/SUM/ROUND in analytics |
| Nested queries | Subqueries in analytics SQL |
| Stored Procedures | 8 procedures (AuthenticateDrug, FlagCounterfeit, TransferBatch, etc.) |
| Triggers | 5 triggers (audit log, temp check, auto-flag, anomaly alert) |
| Cursors | CheckAllBatchExpiry() uses CURSOR |
| Exception handling | EXIT HANDLER in TransferBatch |
