package pharma.ui;

import pharma.db.DBConnection;
import java.awt.*;
import java.sql.*;
import java.util.HashMap;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class DistributorFrame extends JFrame {

    final int userId; private final String fullName, org;
    private DefaultTableModel batchModel, txnModel;
    private JLabel statusBar;

    public DistributorFrame(int userId, String fullName, String org) {
        this.userId=userId; this.fullName=fullName; this.org=org;
        buildUI();
    }

    private void buildUI() {
        setTitle("Distributor – " + fullName);
        setSize(1000, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(UIHelper.BG_PAGE);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        top.add(UIHelper.createHeader("DISTRIBUTOR DASHBOARD", org!=null?org:"Distributor", fullName,"Distributor"), BorderLayout.NORTH);

        JPanel lp = new JPanel(new FlowLayout(FlowLayout.LEFT,8,10)); lp.setOpaque(false);
        JPanel rp = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,10)); rp.setOpaque(false);
        JPanel tb = UIHelper.toolbar(); tb.setLayout(new BorderLayout());

        JButton bTransfer = UIHelper.primaryBtn("🚚  Transfer Batch");
        JButton bVerify   = UIHelper.successBtn("🔍  Verify Drug");
        JButton bRefresh  = UIHelper.outlineBtn("↻  Refresh");
        JButton bLogout   = UIHelper.dangerBtn("Logout");

        bTransfer.addActionListener(e -> new TransferBatchFrame(userId, this));
        bVerify.addActionListener(e   -> new VerifyBatchFrame(userId, this));
        bRefresh.addActionListener(e  -> loadAll());
        bLogout.addActionListener(e   -> { dispose(); new LoginFrame(); });

        lp.add(bTransfer); lp.add(bVerify); lp.add(bRefresh);
        rp.add(bLogout);
        tb.add(lp,BorderLayout.WEST); tb.add(rp,BorderLayout.EAST);
        top.add(tb, BorderLayout.SOUTH);

        // Stats
        JPanel stats = new JPanel(new GridLayout(1,4,12,0));
        stats.setOpaque(false); stats.setBorder(new EmptyBorder(14,20,8,20));
        stats.add(UIHelper.statCard("📦","My Batches",    countQ("SELECT COUNT(*) FROM batches WHERE current_handler_id="+userId), UIHelper.PRIMARY));
        stats.add(UIHelper.statCard("🚚","In Transit",    countQ("SELECT COUNT(*) FROM batches WHERE current_handler_id="+userId+" AND current_status='in_transit'"), UIHelper.INFO));
        stats.add(UIHelper.statCard("✅","Delivered",     countQ("SELECT COUNT(*) FROM batches WHERE current_handler_id="+userId+" AND current_status='at_pharmacy'"), UIHelper.SUCCESS));
        stats.add(UIHelper.statCard("🚨","Flagged",       countQ("SELECT COUNT(*) FROM batches WHERE current_handler_id="+userId+" AND is_flagged=TRUE"), UIHelper.DANGER));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UIHelper.FONT_H3);
        tabs.addTab("📦  Batches",      buildBatchTab());
        tabs.addTab("🔗  Transactions", buildTxnTab());

        statusBar = UIHelper.statusBar();

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(stats, BorderLayout.NORTH);
        JPanel tabWrap = new JPanel(new BorderLayout());
        tabWrap.setOpaque(false); tabWrap.setBorder(new EmptyBorder(0,12,12,12));
        tabWrap.add(tabs);
        body.add(tabWrap, BorderLayout.CENTER);

        add(top,       BorderLayout.NORTH);
        add(body,      BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);

        loadAll(); setVisible(true);
    }

    private JPanel buildBatchTab() {
        JPanel p = new JPanel(new BorderLayout()); p.setBackground(UIHelper.BG_WHITE); p.setBorder(new EmptyBorder(14,14,14,14));
        String[] c = {"Batch Code","Drug","Manufacturer","Qty","Status","Location","Temp °C","Humidity %","Flagged","Score"};
        batchModel = new DefaultTableModel(c,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable t = new JTable(batchModel); UIHelper.styleTable(t);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable tbl,Object v,boolean sel,boolean foc,int row,int col){
                Component c=super.getTableCellRendererComponent(tbl,v,sel,foc,row,col);
                if(!sel){ String f=(String)tbl.getModel().getValueAt(row,8);
                    c.setBackground("⚠ YES".equals(f)?UIHelper.DANGER_LT:UIHelper.BG_WHITE); c.setForeground(UIHelper.TEXT_BODY); }
                setBorder(new EmptyBorder(0,10,0,10)); return c;
            }
        });
        p.add(UIHelper.scrollPane(t)); return p;
    }

    private JPanel buildTxnTab() {
        JPanel p = new JPanel(new BorderLayout()); p.setBackground(UIHelper.BG_WHITE); p.setBorder(new EmptyBorder(14,14,14,14));
        String[] c = {"Txn Code","Batch","Drug","Type","From","To Location","Temp","Time"};
        txnModel = new DefaultTableModel(c,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable t = new JTable(txnModel); UIHelper.styleTable(t);
        p.add(UIHelper.scrollPane(t)); return p;
    }

    void loadAll() { loadBatches(); loadTxns(); UIHelper.ok(statusBar,"Refreshed"); }

    void loadBatches() {
        batchModel.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection(); if(con==null) return;
            PreparedStatement ps = con.prepareStatement(
                "SELECT b.batch_code,d.drug_name,u.full_name,b.quantity,b.current_status,b.current_location,b.temperature,b.humidity,b.is_flagged,b.authenticity_score" +
                " FROM batches b JOIN drugs d ON b.drug_id=d.drug_id JOIN users u ON b.manufacturer_id=u.user_id" +
                " WHERE b.current_handler_id=? OR b.current_status IN('in_transit','at_distributor') ORDER BY b.created_at DESC");
            ps.setInt(1,userId);
            ResultSet rs=ps.executeQuery();
            while(rs.next()) batchModel.addRow(new Object[]{
                rs.getString(1),rs.getString(2),rs.getString(3),rs.getInt(4),
                rs.getString(5),rs.getString(6),rs.getDouble(7),rs.getDouble(8),
                rs.getBoolean(9)?"⚠ YES":"✓ NO", String.format("%.0f%%",rs.getDouble(10)*100)
            });
        } catch(SQLException e){ UIHelper.err(statusBar,e.getMessage()); }
    }

    private void loadTxns() {
        txnModel.setRowCount(0);
        try {
            Connection con=DBConnection.getConnection(); if(con==null) return;
            PreparedStatement ps=con.prepareStatement(
                "SELECT t.txn_code,b.batch_code,d.drug_name,t.txn_type,COALESCE(u.full_name,'System'),t.to_location,t.temperature,t.txn_timestamp" +
                " FROM transactions t JOIN batches b ON t.batch_id=b.batch_id JOIN drugs d ON b.drug_id=d.drug_id" +
                " LEFT JOIN users u ON t.from_handler_id=u.user_id WHERE t.from_handler_id=? OR t.to_handler_id=? ORDER BY t.txn_timestamp DESC");
            ps.setInt(1,userId); ps.setInt(2,userId);
            ResultSet rs=ps.executeQuery();
            while(rs.next()) txnModel.addRow(new Object[]{rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4).replace("_"," "),rs.getString(5),rs.getString(6),rs.getDouble(7),rs.getTimestamp(8)});
        } catch(SQLException e){ UIHelper.err(statusBar,e.getMessage()); }
    }

    private String countQ(String sql){ try{ Connection c=DBConnection.getConnection(); if(c==null) return "0"; ResultSet r=c.createStatement().executeQuery(sql); return r.next()?String.valueOf(r.getInt(1)):"0"; }catch(Exception e){ return "0"; }}
}
