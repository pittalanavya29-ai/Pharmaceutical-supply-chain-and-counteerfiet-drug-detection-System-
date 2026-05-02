package pharma.ui;

import pharma.db.DBConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class ManufacturerFrame extends JFrame {

    private final int    userId;
    private final String fullName, org;
    private DefaultTableModel batchModel, drugModel;
    private JLabel statusBar;

    public ManufacturerFrame(int userId, String fullName, String org) {
        this.userId = userId; this.fullName = fullName; this.org = org;
        buildUI();
    }

    private void buildUI() {
        setTitle("Manufacturer – " + fullName);
        setSize(1000, 660);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(UIHelper.BG_PAGE);
        setLayout(new BorderLayout());

        // ── Top ──────────────────────────────────────────────────
        JPanel top = new JPanel(new BorderLayout());
        top.add(UIHelper.createHeader("MANUFACTURER DASHBOARD",
            org != null ? org : "Pharmaceutical Manufacturer", fullName, "Manufacturer"), BorderLayout.NORTH);

        JPanel tb = UIHelper.toolbar();
        JButton bDrug   = UIHelper.primaryBtn("＋ Register Drug");
        JButton bBatch  = UIHelper.successBtn("＋ New Batch");
        JButton bRefresh= UIHelper.outlineBtn("↻  Refresh");
        JButton bLogout = UIHelper.dangerBtn("Logout");

        bDrug.addActionListener(e   -> new RegisterDrugFrame(userId, this));
        bBatch.addActionListener(e  -> new NewBatchFrame(userId, this));
        bRefresh.addActionListener(e-> loadAll());
        bLogout.addActionListener(e -> { dispose(); new LoginFrame(); });

        tb.add(bDrug); tb.add(bBatch); tb.add(bRefresh);
        tb.add(Box.createHorizontalStrut(20));
        JPanel rp = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,10));
        rp.setOpaque(false); rp.add(bLogout);
        tb.setLayout(new BorderLayout());
        JPanel lp = new JPanel(new FlowLayout(FlowLayout.LEFT,8,10)); lp.setOpaque(false);
        lp.add(bDrug); lp.add(bBatch); lp.add(bRefresh);
        tb.add(lp, BorderLayout.WEST); tb.add(rp, BorderLayout.EAST);

        top.add(tb, BorderLayout.SOUTH);

        // ── Stats row ────────────────────────────────────────────
        JPanel stats = new JPanel(new GridLayout(1,4,12,0));
        stats.setOpaque(false);
        stats.setBorder(new EmptyBorder(16,20,8,20));
        stats.add(UIHelper.statCard("📦","Total Batches",    getCount("SELECT COUNT(*) FROM batches WHERE manufacturer_id="+userId),              UIHelper.PRIMARY));
        stats.add(UIHelper.statCard("💊","Registered Drugs", getCount("SELECT COUNT(*) FROM drugs WHERE manufacturer_id="+userId),                UIHelper.INFO));
        stats.add(UIHelper.statCard("✅","Genuine Batches",  getCount("SELECT COUNT(*) FROM batches WHERE manufacturer_id="+userId+" AND is_flagged=FALSE"), UIHelper.SUCCESS));
        stats.add(UIHelper.statCard("🚨","Flagged Batches",  getCount("SELECT COUNT(*) FROM batches WHERE manufacturer_id="+userId+" AND is_flagged=TRUE"),  UIHelper.DANGER));

        // ── Tabs ─────────────────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UIHelper.FONT_H3);
        tabs.setBackground(UIHelper.BG_PAGE);
        tabs.addTab("📦  My Batches", buildBatchTab());
        tabs.addTab("💊  My Drugs",   buildDrugTab());

        statusBar = UIHelper.statusBar();

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(0,12,12,12));
        center.add(tabs, BorderLayout.CENTER);

        add(top,       BorderLayout.NORTH);
        add(stats,     BorderLayout.CENTER);

        // Combine stats + tabs into one panel
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(stats,  BorderLayout.NORTH);
        body.add(center, BorderLayout.CENTER);

        add(top,       BorderLayout.NORTH);
        add(body,      BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);

        loadAll();
        setVisible(true);
    }

    private JPanel buildBatchTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UIHelper.BG_WHITE);
        p.setBorder(new EmptyBorder(16,16,16,16));

        String[] cols = {"Batch Code","Drug Name","Mfg Date","Expiry Date","Qty","Status","Location","Flagged","Score"};
        batchModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r,int c){return false;} };
        JTable t = new JTable(batchModel);
        UIHelper.styleTable(t);

        // Color flagged rows
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                String flagged = (String) table.getModel().getValueAt(row, 7);
                if (!isSelected) {
                    c.setBackground("⚠ YES".equals(flagged) ? UIHelper.DANGER_LT : UIHelper.BG_WHITE);
                    c.setForeground(UIHelper.TEXT_BODY);
                }
                setBorder(new EmptyBorder(0,10,0,10));
                return c;
            }
        });

        p.add(UIHelper.scrollPane(t), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildDrugTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UIHelper.BG_WHITE);
        p.setBorder(new EmptyBorder(16,16,16,16));

        String[] cols = {"Drug Code","Name","Generic Name","Category","Min Temp °C","Max Temp °C","Status"};
        drugModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r,int c){return false;} };
        JTable t = new JTable(drugModel);
        UIHelper.styleTable(t);
        p.add(UIHelper.scrollPane(t), BorderLayout.CENTER);
        return p;
    }

    private void loadAll() {
        loadBatches(); loadDrugs();
        UIHelper.ok(statusBar, "Data loaded — " + new java.util.Date());
    }

    void loadBatches() {
        batchModel.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection(); if (con==null) return;
            PreparedStatement ps = con.prepareStatement(
                "SELECT b.batch_code, d.drug_name, b.manufacturing_date, b.expiry_date, b.quantity," +
                " b.current_status, b.current_location, b.is_flagged, b.authenticity_score" +
                " FROM batches b JOIN drugs d ON b.drug_id=d.drug_id WHERE b.manufacturer_id=? ORDER BY b.created_at DESC");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                batchModel.addRow(new Object[]{
                    rs.getString("batch_code"), rs.getString("drug_name"),
                    rs.getDate("manufacturing_date"), rs.getDate("expiry_date"),
                    rs.getInt("quantity"), rs.getString("current_status"),
                    rs.getString("current_location"),
                    rs.getBoolean("is_flagged") ? "⚠ YES" : "✓ NO",
                    String.format("%.0f%%", rs.getDouble("authenticity_score")*100)
                });
        } catch (SQLException e) { UIHelper.err(statusBar, e.getMessage()); }
    }

    void loadDrugs() {
        drugModel.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection(); if (con==null) return;
            PreparedStatement ps = con.prepareStatement(
                "SELECT drug_code,drug_name,generic_name,category,min_temp,max_temp,is_active FROM drugs WHERE manufacturer_id=? ORDER BY drug_name");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                drugModel.addRow(new Object[]{
                    rs.getString("drug_code"), rs.getString("drug_name"),
                    rs.getString("generic_name"), rs.getString("category"),
                    rs.getDouble("min_temp"), rs.getDouble("max_temp"),
                    rs.getBoolean("is_active") ? "Active" : "Inactive"
                });
        } catch (SQLException e) { UIHelper.err(statusBar, e.getMessage()); }
    }

    private String getCount(String sql) {
        try {
            Connection con = DBConnection.getConnection(); if (con==null) return "0";
            ResultSet rs = con.createStatement().executeQuery(sql);
            return rs.next() ? String.valueOf(rs.getInt(1)) : "0";
        } catch (Exception e) { return "0"; }
    }
}
