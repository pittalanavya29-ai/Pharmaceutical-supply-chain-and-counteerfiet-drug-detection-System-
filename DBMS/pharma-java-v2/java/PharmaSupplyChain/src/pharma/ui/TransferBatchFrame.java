package pharma.ui;

import pharma.db.DBConnection;
import java.awt.*;
import java.sql.*;
import java.util.HashMap;
import javax.swing.*;
import javax.swing.border.*;

public class TransferBatchFrame extends JFrame {

    private final int userId;
    private final DistributorFrame parent;
    private JComboBox<String> cmbBatch, cmbType, cmbToUser;
    private JTextField txtLocation, txtTemp, txtHumidity;
    private JTextArea txtNotes;
    private JLabel statusBar;
    private final HashMap<String,String> batchMap = new HashMap<>();
    private final HashMap<String,Integer> userMap  = new HashMap<>();

    public TransferBatchFrame(int userId, DistributorFrame parent) {
        this.userId=userId; this.parent=parent; buildUI();
    }

    private void buildUI() {
        setTitle("Transfer Batch");
        setSize(500,540);
        setLocationRelativeTo(parent);
        setResizable(false);
        getContentPane().setBackground(UIHelper.BG_PAGE);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIHelper.PRIMARY);
        header.setBorder(new EmptyBorder(14,22,14,22));
        JLabel t = new JLabel("🚚  Transfer Batch – Updates Blockchain");
        t.setFont(UIHelper.FONT_H2); t.setForeground(Color.WHITE);
        header.add(t);

        JPanel form = new JPanel(new GridLayout(0,1,0,10));
        form.setBackground(UIHelper.BG_WHITE);
        form.setBorder(new EmptyBorder(20,26,20,26));

        cmbBatch = new JComboBox<>(); UIHelper.styleCombo(cmbBatch); loadBatches();
        cmbType  = new JComboBox<>(new String[]{"shipped_to_distributor","received_by_distributor","shipped_to_pharmacy","received_by_pharmacy","sold_to_customer"});
        UIHelper.styleCombo(cmbType);
        cmbToUser = new JComboBox<>(); UIHelper.styleCombo(cmbToUser); loadUsers();

        txtLocation = new JTextField(); UIHelper.styleField(txtLocation);
        txtTemp     = new JTextField("22"); UIHelper.styleField(txtTemp);
        txtHumidity = new JTextField("58"); UIHelper.styleField(txtHumidity);
        txtNotes    = new JTextArea(2,0); UIHelper.styleTextArea(txtNotes);

        form.add(UIHelper.formRow("Select Batch *", cmbBatch));
        form.add(UIHelper.formRow("Transfer Type", cmbType));
        form.add(UIHelper.formRow("Send To (Receiver)", cmbToUser));
        form.add(UIHelper.formRow("Destination Location *", txtLocation));
        form.add(UIHelper.formRow("Temperature (°C)", txtTemp));
        form.add(UIHelper.formRow("Humidity (%)", txtHumidity));
        form.add(UIHelper.formRow("Notes", new JScrollPane(txtNotes) {{ setBorder(BorderFactory.createLineBorder(UIHelper.BORDER)); setPreferredSize(new Dimension(0,60)); }}));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER,12,12));
        btnRow.setBackground(UIHelper.BG_WHITE);
        JButton bSave   = UIHelper.primaryBtn("🔐  Record Transfer");
        JButton bCancel = UIHelper.outlineBtn("Cancel");
        bSave.addActionListener(e   -> doTransfer());
        bCancel.addActionListener(e -> dispose());
        btnRow.add(bSave); btnRow.add(bCancel);

        statusBar = UIHelper.statusBar();

        add(header, BorderLayout.NORTH);
        add(new JScrollPane(form), BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout());
        south.setBackground(UIHelper.BG_WHITE);
        south.add(btnRow,    BorderLayout.NORTH);
        south.add(statusBar, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);
        setVisible(true);
    }

    private void loadBatches() {
        try {
            Connection con=DBConnection.getConnection(); if(con==null) return;
            PreparedStatement ps=con.prepareStatement(
                "SELECT b.batch_code,d.drug_name FROM batches b JOIN drugs d ON b.drug_id=d.drug_id" +
                " WHERE b.current_handler_id=? OR b.current_status IN('in_transit','at_distributor') ORDER BY b.batch_code");
            ps.setInt(1,userId);
            ResultSet rs=ps.executeQuery();
            while(rs.next()){ String label=rs.getString(1)+" – "+rs.getString(2); cmbBatch.addItem(label); batchMap.put(label,rs.getString(1)); }
        } catch(SQLException e){ e.printStackTrace(); }
    }

    private void loadUsers() {
        try {
            Connection con=DBConnection.getConnection(); if(con==null) return;
            ResultSet rs=con.createStatement().executeQuery("SELECT user_id,full_name,role FROM users WHERE is_active=TRUE AND user_id<>"+userId+" ORDER BY role,full_name");
            while(rs.next()){ String lbl=rs.getString(2)+" ["+rs.getString(3)+"]"; cmbToUser.addItem(lbl); userMap.put(lbl,rs.getInt(1)); }
        } catch(SQLException e){ e.printStackTrace(); }
    }

    private void doTransfer() {
        String batchLabel = (String)cmbBatch.getSelectedItem();
        String loc        = txtLocation.getText().trim();
        if(batchLabel==null||loc.isEmpty()){ UIHelper.err(statusBar,"Batch and Location are required"); return; }
        try {
            Connection con=DBConnection.getConnection(); if(con==null) return;
            CallableStatement cs=con.prepareCall("{CALL TransferBatch(?,?,?,?,?,?,?,?)}");
            cs.setString(1, batchMap.get(batchLabel));
            String selUser=(String)cmbToUser.getSelectedItem();
            cs.setInt(2, selUser!=null ? userMap.get(selUser) : userId);
            cs.setString(3,loc);
            cs.setString(4,(String)cmbType.getSelectedItem());
            cs.setDouble(5,Double.parseDouble(txtTemp.getText().trim()));
            cs.setDouble(6,Double.parseDouble(txtHumidity.getText().trim()));
            cs.setInt(7,userId);
            cs.setString(8,txtNotes.getText().trim());
            ResultSet rs=cs.executeQuery();
            if(rs.next()){
                String res=rs.getString(1);
                if(res.startsWith("SUCCESS")){
                    JOptionPane.showMessageDialog(this,"Transfer recorded!\nTransaction: "+rs.getString(2),"Success",JOptionPane.INFORMATION_MESSAGE);
                    parent.loadAll(); dispose();
                } else { UIHelper.err(statusBar,res); }
            }
        } catch(Exception e){ UIHelper.err(statusBar,e.getMessage()); }
    }
}
