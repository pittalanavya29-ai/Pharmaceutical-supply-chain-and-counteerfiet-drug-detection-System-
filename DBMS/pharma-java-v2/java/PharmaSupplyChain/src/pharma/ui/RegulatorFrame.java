package pharma.ui;

import pharma.db.DBConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class RegulatorFrame extends JFrame {

    private final int userId; private final String fullName, org;
    private DefaultTableModel batchModel, auditModel, alertModel, userModel, anomalyModel;
    private JLabel statusBar;

    public RegulatorFrame(int userId, String fullName, String org) {
        this.userId=userId; this.fullName=fullName; this.org=org; buildUI();
    }

    private void buildUI() {
        setTitle("Regulator / Admin – " + fullName);
        setSize(1100,680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(UIHelper.BG_PAGE);
        setLayout(new BorderLayout());

        JPanel top=new JPanel(new BorderLayout());
        top.add(UIHelper.createHeader("REGULATOR / ADMIN DASHBOARD", org!=null?org:"Drug Regulatory Authority", fullName,"Regulator"),BorderLayout.NORTH);

        JPanel lp=new JPanel(new FlowLayout(FlowLayout.LEFT,8,10)); lp.setOpaque(false);
        JPanel rp=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,10)); rp.setOpaque(false);
        JPanel tb=UIHelper.toolbar(); tb.setLayout(new BorderLayout());

        JButton bAnom   = UIHelper.warningBtn("⚠  Detect Anomalies");
        JButton bVerify = UIHelper.successBtn("🔍  Verify Drug");
        JButton bReport = UIHelper.primaryBtn("📋  Generate Report");
        JButton bExpiry = UIHelper.outlineBtn("📅  Check Expiry");
        JButton bRefresh= UIHelper.outlineBtn("↻  Refresh");
        JButton bLogout = UIHelper.dangerBtn("Logout");

        bAnom.addActionListener(e   -> detectAnomalies());
        bVerify.addActionListener(e -> new VerifyBatchFrame(userId, this));
        bReport.addActionListener(e -> generateReport());
        bExpiry.addActionListener(e -> checkExpiry());
        bRefresh.addActionListener(e-> loadAll());
        bLogout.addActionListener(e -> { dispose(); new LoginFrame(); });

        lp.add(bAnom); lp.add(bVerify); lp.add(bReport); lp.add(bExpiry); lp.add(bRefresh); rp.add(bLogout);
        tb.add(lp,BorderLayout.WEST); tb.add(rp,BorderLayout.EAST);
        top.add(tb,BorderLayout.SOUTH);

        JPanel stats=new JPanel(new GridLayout(1,6,10,0));
        stats.setOpaque(false); stats.setBorder(new EmptyBorder(14,20,8,20));
        stats.add(UIHelper.statCard("💊","Drugs",        cq("SELECT COUNT(*) FROM drugs"),           UIHelper.PRIMARY));
        stats.add(UIHelper.statCard("📦","Batches",      cq("SELECT COUNT(*) FROM batches"),          UIHelper.INFO));
        stats.add(UIHelper.statCard("👥","Users",         cq("SELECT COUNT(*) FROM users"),            UIHelper.SUCCESS));
        stats.add(UIHelper.statCard("🚨","Alerts",        cq("SELECT COUNT(*) FROM alerts WHERE is_resolved=FALSE"), UIHelper.DANGER));
        stats.add(UIHelper.statCard("⚠","Flagged",       cq("SELECT COUNT(*) FROM batches WHERE is_flagged=TRUE"),   UIHelper.WARNING));
        stats.add(UIHelper.statCard("🔗","Transactions",  cq("SELECT COUNT(*) FROM transactions"),    new Color(100,116,139)));

        JTabbedPane tabs=new JTabbedPane(); tabs.setFont(UIHelper.FONT_H3);
        tabs.addTab("📦  All Batches",  buildBatchTab());
        tabs.addTab("🚨  Alerts",       buildAlertTab());
        tabs.addTab("⚠  Anomalies",    buildAnomalyTab());
        tabs.addTab("👥  Users",         buildUserTab());
        tabs.addTab("📋  Audit Logs",   buildAuditTab());

        statusBar=UIHelper.statusBar();
        JPanel body=new JPanel(new BorderLayout()); body.setOpaque(false);
        body.add(stats,BorderLayout.NORTH);
        JPanel tw=new JPanel(new BorderLayout()); tw.setOpaque(false); tw.setBorder(new EmptyBorder(0,12,12,12)); tw.add(tabs);
        body.add(tw,BorderLayout.CENTER);

        add(top,BorderLayout.NORTH); add(body,BorderLayout.CENTER); add(statusBar,BorderLayout.SOUTH);
        loadAll(); setVisible(true);
    }

    // ── Tab builders ─────────────────────────────────────────────
    private JPanel buildBatchTab() {
        JPanel p=new JPanel(new BorderLayout()); p.setBackground(UIHelper.BG_WHITE); p.setBorder(new EmptyBorder(14,14,14,14));
        String[] c={"Batch Code","Drug","Manufacturer","Qty","Status","Location","Score","Flagged","Expiry"};
        batchModel=new DefaultTableModel(c,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable t=new JTable(batchModel); UIHelper.styleTable(t);
        t.setDefaultRenderer(Object.class,flagRenderer(7));
        p.add(UIHelper.scrollPane(t)); return p;
    }

    private JPanel buildAlertTab() {
        JPanel p=new JPanel(new BorderLayout()); p.setBackground(UIHelper.BG_WHITE); p.setBorder(new EmptyBorder(14,14,14,14));
        String[] c={"Alert Code","Type","Severity","Batch","Message","Resolved","Date"};
        alertModel=new DefaultTableModel(c,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable t=new JTable(alertModel); UIHelper.styleTable(t);
        JButton bRes=UIHelper.successBtn("✓  Resolve Selected");
        bRes.addActionListener(e->{ int row=t.getSelectedRow(); if(row<0){UIHelper.warn(statusBar,"Select an alert"); return;} resolveAlert((String)alertModel.getValueAt(row,0)); });
        JPanel south=new JPanel(new FlowLayout(FlowLayout.LEFT,10,8)); south.setBackground(UIHelper.BG_WHITE); south.add(bRes);
        p.add(UIHelper.scrollPane(t),BorderLayout.CENTER); p.add(south,BorderLayout.SOUTH); return p;
    }

    private JPanel buildAnomalyTab() {
        JPanel p=new JPanel(new BorderLayout()); p.setBackground(UIHelper.BG_WHITE); p.setBorder(new EmptyBorder(14,14,14,14));
        String[] c={"Batch Code","Drug","Curr Temp","Max Temp","Curr Humidity","Max Humidity","Location","Handler","Anomaly Type"};
        anomalyModel=new DefaultTableModel(c,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable t=new JTable(anomalyModel); UIHelper.styleTable(t);
        JLabel hint=new JLabel("  Click 'Detect Anomalies' in the toolbar to run the detection procedure.");
        hint.setFont(UIHelper.FONT_SMALL); hint.setForeground(UIHelper.TEXT_MUTED);
        p.add(UIHelper.scrollPane(t),BorderLayout.CENTER); p.add(hint,BorderLayout.SOUTH); return p;
    }

    private JPanel buildUserTab() {
        JPanel p=new JPanel(new BorderLayout()); p.setBackground(UIHelper.BG_WHITE); p.setBorder(new EmptyBorder(14,14,14,14));
        String[] c={"ID","Username","Full Name","Role","Organization","License No","Active","Joined"};
        userModel=new DefaultTableModel(c,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable t=new JTable(userModel); UIHelper.styleTable(t);
        p.add(UIHelper.scrollPane(t)); return p;
    }

    private JPanel buildAuditTab() {
        JPanel p=new JPanel(new BorderLayout()); p.setBackground(UIHelper.BG_WHITE); p.setBorder(new EmptyBorder(14,14,14,14));
        String[] c={"Action","Performed By","Role","Target Table","Target ID","Old Value","New Value","Time"};
        auditModel=new DefaultTableModel(c,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable t=new JTable(auditModel); UIHelper.styleTable(t);
        p.add(UIHelper.scrollPane(t)); return p;
    }

    // ── Data loaders ─────────────────────────────────────────────
    void loadAll() { loadBatches(); loadAlerts(); loadUsers(); loadAudit(); UIHelper.ok(statusBar,"Refreshed"); }

    private void loadBatches() {
        batchModel.setRowCount(0);
        try {
            Connection con=DBConnection.getConnection(); if(con==null) return;
            ResultSet rs=con.createStatement().executeQuery(
                "SELECT b.batch_code,d.drug_name,u.full_name,b.quantity,b.current_status,b.current_location,b.authenticity_score,b.is_flagged,b.expiry_date" +
                " FROM batches b JOIN drugs d ON b.drug_id=d.drug_id JOIN users u ON b.manufacturer_id=u.user_id ORDER BY b.is_flagged DESC,b.created_at DESC");
            while(rs.next()) batchModel.addRow(new Object[]{rs.getString(1),rs.getString(2),rs.getString(3),rs.getInt(4),rs.getString(5),rs.getString(6),String.format("%.0f%%",rs.getDouble(7)*100),rs.getBoolean(8)?"⚠ YES":"✓ NO",rs.getDate(9)});
        } catch(SQLException e){UIHelper.err(statusBar,e.getMessage());}
    }

    private void loadAlerts() {
        alertModel.setRowCount(0);
        try {
            Connection con=DBConnection.getConnection(); if(con==null) return;
            ResultSet rs=con.createStatement().executeQuery("SELECT a.alert_code,a.alert_type,a.severity,COALESCE(b.batch_code,'—'),a.message,a.is_resolved,a.created_at FROM alerts a LEFT JOIN batches b ON a.batch_id=b.batch_id ORDER BY a.is_resolved,a.created_at DESC");
            while(rs.next()) alertModel.addRow(new Object[]{rs.getString(1),rs.getString(2).replace("_"," "),rs.getString(3),rs.getString(4),rs.getString(5),rs.getBoolean(6)?"✓ Yes":"✗ No",rs.getTimestamp(7)});
        } catch(SQLException e){UIHelper.err(statusBar,e.getMessage());}
    }

    private void loadUsers() {
        userModel.setRowCount(0);
        try {
            Connection con=DBConnection.getConnection(); if(con==null) return;
            ResultSet rs=con.createStatement().executeQuery("SELECT user_id,username,full_name,role,organization,license_no,is_active,created_at FROM users ORDER BY role,full_name");
            while(rs.next()) userModel.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getString(5)!=null?rs.getString(5):"—",rs.getString(6)!=null?rs.getString(6):"—",rs.getBoolean(7)?"✓ Active":"✗ Inactive",rs.getTimestamp(8)});
        } catch(SQLException e){UIHelper.err(statusBar,e.getMessage());}
    }

    private void loadAudit() {
        auditModel.setRowCount(0);
        try {
            Connection con=DBConnection.getConnection(); if(con==null) return;
            ResultSet rs=con.createStatement().executeQuery("SELECT a.action,COALESCE(u.full_name,'System'),a.performed_role,a.target_table,a.target_id,COALESCE(a.old_value,'—'),COALESCE(a.new_value,'—'),a.log_timestamp FROM audit_logs a LEFT JOIN users u ON a.performed_by=u.user_id ORDER BY a.log_timestamp DESC LIMIT 300");
            while(rs.next()) auditModel.addRow(new Object[]{rs.getString(1),rs.getString(2),rs.getString(3)!=null?rs.getString(3):"—",rs.getString(4),rs.getInt(5),rs.getString(6),rs.getString(7),rs.getTimestamp(8)});
        } catch(SQLException e){UIHelper.err(statusBar,e.getMessage());}
    }

    // ── Stored procedure callers ──────────────────────────────────
    private void detectAnomalies() {
        anomalyModel.setRowCount(0);
        try {
            Connection con=DBConnection.getConnection(); if(con==null) return;
            ResultSet rs=con.prepareCall("{CALL DetectAnomalies()}").executeQuery();
            int n=0;
            while(rs.next()){ anomalyModel.addRow(new Object[]{rs.getString(1),rs.getString(2),rs.getObject(3),rs.getObject(4),rs.getObject(5),rs.getObject(6),rs.getString(7),rs.getString(8),rs.getString(9)}); n++; }
            UIHelper.ok(statusBar, n==0 ? "No anomalies detected" : "⚠ Detected "+n+" anomaly records");
        } catch(SQLException e){UIHelper.err(statusBar,e.getMessage());}
    }

    private void generateReport() {
        try {
            Connection con=DBConnection.getConnection(); if(con==null) return;
            CallableStatement cs=con.prepareCall("{CALL GenerateComplianceReport(?)}"); cs.setInt(1,userId);
            ResultSet rs=cs.executeQuery();
            if(rs.next()){
                String msg=String.format(
                    "COMPLIANCE REPORT GENERATED\n\n" +
                    "Report Code    : %s\n" +
                    "Total Batches  : %d\n" +
                    "Genuine Batches: %d\n" +
                    "Flagged Batches: %d\n" +
                    "Counterfeit %%  : %.2f%%\n\n" +
                    "Report saved to compliance_reports table.",
                    rs.getString("report_code"),rs.getInt("total_batches"),rs.getInt("genuine"),rs.getInt("flagged"),rs.getDouble("counterfeit_rate_pct"));
                JTextArea ta=new JTextArea(msg); ta.setEditable(false); ta.setFont(UIHelper.FONT_MONO); ta.setBackground(UIHelper.BG_FIELD); ta.setBorder(new EmptyBorder(10,14,10,14));
                JOptionPane.showMessageDialog(this,ta,"📋 Compliance Report",JOptionPane.INFORMATION_MESSAGE);
                UIHelper.ok(statusBar,"Report: "+rs.getString("report_code"));
            }
        } catch(SQLException e){UIHelper.err(statusBar,e.getMessage());}
    }

    private void checkExpiry() {
        try {
            Connection con=DBConnection.getConnection(); if(con==null) return;
            ResultSet rs=con.prepareCall("{CALL CheckAllBatchExpiry()}").executeQuery();
            StringBuilder sb=new StringBuilder(String.format("%-22s %-22s %-12s %8s  %s%n","BATCH CODE","DRUG NAME","EXPIRY","DAYS LEFT","STATUS"));
            sb.append("─".repeat(80)).append("\n");
            int n=0;
            while(rs.next()){ sb.append(String.format("%-22s %-22s %-12s %8d  %s%n",rs.getString(1),rs.getString(2),rs.getDate(3),rs.getInt(4),rs.getString(5))); n++; }
            if(n==0) sb.append("\nAll batches within safe expiry range. ✓");
            JTextArea ta=new JTextArea(sb.toString()); ta.setEditable(false); ta.setFont(UIHelper.FONT_MONO); ta.setRows(18); ta.setColumns(72);
            JOptionPane.showMessageDialog(this,new JScrollPane(ta),"📅 Expiry Check ("+n+" items)",JOptionPane.INFORMATION_MESSAGE);
        } catch(SQLException e){UIHelper.err(statusBar,e.getMessage());}
    }

    private void resolveAlert(String code) {
        try {
            Connection con=DBConnection.getConnection(); if(con==null) return;
            PreparedStatement ps=con.prepareStatement("SELECT alert_id FROM alerts WHERE alert_code=?"); ps.setString(1,code);
            ResultSet rs=ps.executeQuery();
            if(rs.next()){ CallableStatement cs=con.prepareCall("{CALL ResolveAlert(?,?)}"); cs.setInt(1,rs.getInt(1)); cs.setInt(2,userId); cs.executeQuery(); UIHelper.ok(statusBar,"Alert resolved"); loadAll(); }
        } catch(SQLException e){UIHelper.err(statusBar,e.getMessage());}
    }

    private DefaultTableCellRenderer flagRenderer(int flagCol) {
        return new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable tbl,Object v,boolean sel,boolean foc,int row,int col){
                Component c=super.getTableCellRendererComponent(tbl,v,sel,foc,row,col);
                if(!sel){ String f=(String)tbl.getModel().getValueAt(row,flagCol);
                    c.setBackground("⚠ YES".equals(f)?UIHelper.DANGER_LT:UIHelper.BG_WHITE); c.setForeground(UIHelper.TEXT_BODY); }
                setBorder(new EmptyBorder(0,10,0,10)); return c;
            }
        };
    }

    private String cq(String sql){ try{ Connection c=DBConnection.getConnection(); if(c==null) return "0"; ResultSet r=c.createStatement().executeQuery(sql); return r.next()?String.valueOf(r.getInt(1)):"0"; }catch(Exception e){ return "0"; }}
}
