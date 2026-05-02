package pharma.ui;

import pharma.db.DBConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class PharmacistFrame extends JFrame {

    private final int userId; private final String fullName, org;
    private DefaultTableModel invModel, alertModel;
    private JLabel statusBar;

    public PharmacistFrame(int userId, String fullName, String org) {
        this.userId=userId; this.fullName=fullName; this.org=org; buildUI();
    }

    private void buildUI() {
        setTitle("Pharmacist – " + fullName);
        setSize(1000,640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(UIHelper.BG_PAGE);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        top.add(UIHelper.createHeader("PHARMACIST DASHBOARD", org!=null?org:"Pharmacy", fullName,"Pharmacist"),BorderLayout.NORTH);

        JPanel lp=new JPanel(new FlowLayout(FlowLayout.LEFT,8,10)); lp.setOpaque(false);
        JPanel rp=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,10)); rp.setOpaque(false);
        JPanel tb=UIHelper.toolbar(); tb.setLayout(new BorderLayout());

        JButton bVerify  = UIHelper.successBtn("🔍  Verify Drug");
        JButton bFlag    = UIHelper.dangerBtn("🚨  Flag Counterfeit");
        JButton bRefresh = UIHelper.outlineBtn("↻  Refresh");
        JButton bLogout  = UIHelper.dangerBtn("Logout");

        bVerify.addActionListener(e  -> new VerifyBatchFrame(userId, this));
        bFlag.addActionListener(e    -> flagCounterfeit());
        bRefresh.addActionListener(e -> loadAll());
        bLogout.addActionListener(e  -> { dispose(); new LoginFrame(); });

        lp.add(bVerify); lp.add(bFlag); lp.add(bRefresh); rp.add(bLogout);
        tb.add(lp,BorderLayout.WEST); tb.add(rp,BorderLayout.EAST);
        top.add(tb,BorderLayout.SOUTH);

        JPanel stats=new JPanel(new GridLayout(1,4,12,0));
        stats.setOpaque(false); stats.setBorder(new EmptyBorder(14,20,8,20));
        stats.add(UIHelper.statCard("📦","Inventory",     cq("SELECT COUNT(*) FROM batches WHERE current_handler_id="+userId), UIHelper.PRIMARY));
        stats.add(UIHelper.statCard("🚨","Active Alerts", cq("SELECT COUNT(*) FROM alerts WHERE is_resolved=FALSE"), UIHelper.DANGER));
        stats.add(UIHelper.statCard("⚠","Flagged Batches",cq("SELECT COUNT(*) FROM batches WHERE current_handler_id="+userId+" AND is_flagged=TRUE"), UIHelper.WARNING));
        stats.add(UIHelper.statCard("✅","Genuine",        cq("SELECT COUNT(*) FROM batches WHERE current_handler_id="+userId+" AND is_flagged=FALSE"), UIHelper.SUCCESS));

        JTabbedPane tabs=new JTabbedPane(); tabs.setFont(UIHelper.FONT_H3);
        tabs.addTab("📦  Inventory", buildInvTab());
        tabs.addTab("🚨  Alerts",    buildAlertTab());

        statusBar=UIHelper.statusBar();
        JPanel body=new JPanel(new BorderLayout()); body.setOpaque(false);
        body.add(stats,BorderLayout.NORTH);
        JPanel tw=new JPanel(new BorderLayout()); tw.setOpaque(false); tw.setBorder(new EmptyBorder(0,12,12,12)); tw.add(tabs);
        body.add(tw,BorderLayout.CENTER);

        add(top,BorderLayout.NORTH); add(body,BorderLayout.CENTER); add(statusBar,BorderLayout.SOUTH);
        loadAll(); setVisible(true);
    }

    private JPanel buildInvTab() {
        JPanel p=new JPanel(new BorderLayout()); p.setBackground(UIHelper.BG_WHITE); p.setBorder(new EmptyBorder(14,14,14,14));
        String[] c={"Batch Code","Drug","Qty","Status","Score","Expiry","Flagged","Flag Reason"};
        invModel=new DefaultTableModel(c,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable t=new JTable(invModel); UIHelper.styleTable(t);
        t.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable tbl,Object v,boolean sel,boolean foc,int row,int col){
                Component c=super.getTableCellRendererComponent(tbl,v,sel,foc,row,col);
                if(!sel){ String f=(String)tbl.getModel().getValueAt(row,6);
                    c.setBackground("⚠ YES".equals(f)?UIHelper.DANGER_LT:UIHelper.BG_WHITE); c.setForeground(UIHelper.TEXT_BODY); }
                setBorder(new EmptyBorder(0,10,0,10)); return c;
            }
        });
        p.add(UIHelper.scrollPane(t)); return p;
    }

    private JPanel buildAlertTab() {
        JPanel p=new JPanel(new BorderLayout()); p.setBackground(UIHelper.BG_WHITE); p.setBorder(new EmptyBorder(14,14,14,14));
        String[] c={"Alert Code","Type","Severity","Batch","Message","Resolved","Date"};
        alertModel=new DefaultTableModel(c,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable t=new JTable(alertModel); UIHelper.styleTable(t);
        t.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable tbl,Object v,boolean sel,boolean foc,int row,int col){
                Component c=super.getTableCellRendererComponent(tbl,v,sel,foc,row,col);
                if(!sel){ String sev=(String)tbl.getModel().getValueAt(row,2);
                    String res=(String)tbl.getModel().getValueAt(row,5);
                    if("✓ Yes".equals(res)) c.setBackground(UIHelper.SUCCESS_LT);
                    else c.setBackground("critical".equals(sev)?UIHelper.DANGER_LT:"high".equals(sev)?new Color(255,247,237):UIHelper.BG_WHITE);
                    c.setForeground(UIHelper.TEXT_BODY); }
                setBorder(new EmptyBorder(0,10,0,10)); return c;
            }
        });

        JButton bResolve=UIHelper.successBtn("✓  Resolve Selected");
        bResolve.addActionListener(e->{
            int row=t.getSelectedRow();
            if(row<0){UIHelper.warn(statusBar,"Select an alert first"); return;}
            resolveAlert((String)alertModel.getValueAt(row,0));
        });
        JPanel south=new JPanel(new FlowLayout(FlowLayout.LEFT,10,8)); south.setBackground(UIHelper.BG_WHITE); south.add(bResolve);

        p.add(UIHelper.scrollPane(t),BorderLayout.CENTER);
        p.add(south,BorderLayout.SOUTH);
        return p;
    }

    void loadAll() { loadInventory(); loadAlerts(); UIHelper.ok(statusBar,"Refreshed"); }

    private void loadInventory() {
        invModel.setRowCount(0);
        try {
            Connection con=DBConnection.getConnection(); if(con==null) return;
            PreparedStatement ps=con.prepareStatement(
                "SELECT b.batch_code,d.drug_name,b.quantity,b.current_status,b.authenticity_score,b.expiry_date,b.is_flagged,b.flag_reason" +
                " FROM batches b JOIN drugs d ON b.drug_id=d.drug_id WHERE b.current_handler_id=? ORDER BY b.created_at DESC");
            ps.setInt(1,userId);
            ResultSet rs=ps.executeQuery();
            while(rs.next()) invModel.addRow(new Object[]{rs.getString(1),rs.getString(2),rs.getInt(3),rs.getString(4),String.format("%.0f%%",rs.getDouble(5)*100),rs.getDate(6),rs.getBoolean(7)?"⚠ YES":"✓ NO",rs.getString(8)!=null?rs.getString(8):"—"});
        } catch(SQLException e){UIHelper.err(statusBar,e.getMessage());}
    }

    private void loadAlerts() {
        alertModel.setRowCount(0);
        try {
            Connection con=DBConnection.getConnection(); if(con==null) return;
            ResultSet rs=con.createStatement().executeQuery(
                "SELECT a.alert_code,a.alert_type,a.severity,COALESCE(b.batch_code,'—'),a.message,a.is_resolved,a.created_at" +
                " FROM alerts a LEFT JOIN batches b ON a.batch_id=b.batch_id ORDER BY a.is_resolved,a.created_at DESC");
            while(rs.next()) alertModel.addRow(new Object[]{rs.getString(1),rs.getString(2).replace("_"," "),rs.getString(3),rs.getString(4),rs.getString(5),rs.getBoolean(6)?"✓ Yes":"✗ No",rs.getTimestamp(7)});
        } catch(SQLException e){UIHelper.err(statusBar,e.getMessage());}
    }

    private void resolveAlert(String code) {
        try {
            Connection con=DBConnection.getConnection(); if(con==null) return;
            PreparedStatement ps=con.prepareStatement("SELECT alert_id FROM alerts WHERE alert_code=?");
            ps.setString(1,code); ResultSet rs=ps.executeQuery();
            if(rs.next()){ CallableStatement cs=con.prepareCall("{CALL ResolveAlert(?,?)}"); cs.setInt(1,rs.getInt(1)); cs.setInt(2,userId); cs.executeQuery(); UIHelper.ok(statusBar,"Alert resolved"); loadAll(); }
        } catch(SQLException e){UIHelper.err(statusBar,e.getMessage());}
    }

    private void flagCounterfeit() {
        JTextField bCode  = new JTextField(); UIHelper.styleField(bCode);
        JTextField reason = new JTextField(); UIHelper.styleField(reason);
        JPanel p=new JPanel(new GridLayout(4,1,0,6)); p.setBackground(UIHelper.BG_WHITE); p.setBorder(new EmptyBorder(10,10,10,10));
        p.add(UIHelper.formLabel("BATCH CODE")); p.add(bCode);
        p.add(UIHelper.formLabel("REASON")); p.add(reason);
        int r=JOptionPane.showConfirmDialog(this,p,"🚨 Flag Counterfeit Batch",JOptionPane.OK_CANCEL_OPTION,JOptionPane.WARNING_MESSAGE);
        if(r!=JOptionPane.OK_OPTION||bCode.getText().trim().isEmpty()) return;
        try {
            Connection con=DBConnection.getConnection(); if(con==null) return;
            CallableStatement cs=con.prepareCall("{CALL FlagCounterfeit(?,?,?)}");
            cs.setString(1,bCode.getText().trim()); cs.setString(2,reason.getText().trim()); cs.setInt(3,userId);
            ResultSet rs=cs.executeQuery();
            if(rs.next()) JOptionPane.showMessageDialog(this,rs.getString(1),"Result",JOptionPane.INFORMATION_MESSAGE);
            loadAll();
        } catch(SQLException e){UIHelper.err(statusBar,e.getMessage());}
    }

    private String cq(String sql){ try{ Connection c=DBConnection.getConnection(); if(c==null) return "0"; ResultSet r=c.createStatement().executeQuery(sql); return r.next()?String.valueOf(r.getInt(1)):"0"; }catch(Exception e){ return "0"; }}
}
