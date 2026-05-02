package pharma.ui;

import pharma.db.DBConnection;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.swing.*;
import javax.swing.border.*;

public class NewBatchFrame extends JFrame {

    private final int userId;
    private final ManufacturerFrame parent;
    private JComboBox<String> cmbDrug;
    private JTextField txtMfgDate, txtExpDate, txtQty, txtPrice, txtTemp, txtHumidity;
    private JLabel statusBar, lblResult;
    private final HashMap<String,Integer> drugMap = new HashMap<>();

    public NewBatchFrame(int userId, ManufacturerFrame parent) {
        this.userId = userId; this.parent = parent;
        buildUI();
    }

    private void buildUI() {
        setTitle("Create New Batch");
        setSize(520, 580);
        setLocationRelativeTo(parent);
        setResizable(false);
        getContentPane().setBackground(UIHelper.BG_PAGE);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIHelper.SUCCESS);
        header.setBorder(new EmptyBorder(16,24,16,24));
        JLabel t = new JLabel("📦  Create New Production Batch");
        t.setFont(UIHelper.FONT_H2); t.setForeground(Color.WHITE);
        header.add(t);

        JPanel form = new JPanel(new GridLayout(0,1,0,10));
        form.setBackground(UIHelper.BG_WHITE);
        form.setBorder(new EmptyBorder(20,28,20,28));

        cmbDrug = new JComboBox<>(); UIHelper.styleCombo(cmbDrug); loadDrugs();

        String today    = new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
        String nextYear = new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date(System.currentTimeMillis()+365L*86400000));

        txtMfgDate = new JTextField(today);    UIHelper.styleField(txtMfgDate);
        txtExpDate = new JTextField(nextYear); UIHelper.styleField(txtExpDate);
        txtQty     = new JTextField();         UIHelper.styleField(txtQty);
        txtPrice   = new JTextField();         UIHelper.styleField(txtPrice);
        txtTemp    = new JTextField("22");     UIHelper.styleField(txtTemp);
        txtHumidity= new JTextField("58");     UIHelper.styleField(txtHumidity);

        form.add(UIHelper.formRow("Select Drug *", cmbDrug));
        form.add(UIHelper.formRow("Manufacturing Date (yyyy-MM-dd) *", txtMfgDate));
        form.add(UIHelper.formRow("Expiry Date (yyyy-MM-dd) *", txtExpDate));
        form.add(UIHelper.formRow("Quantity (units) *", txtQty));
        form.add(UIHelper.formRow("Unit Price ₹", txtPrice));
        form.add(UIHelper.formRow("Storage Temperature (°C)", txtTemp));
        form.add(UIHelper.formRow("Humidity (%)", txtHumidity));

        // Result info box
        lblResult = new JLabel("Batch code and blockchain hash will appear here after creation.");
        lblResult.setFont(new Font("Consolas",Font.PLAIN,11));
        lblResult.setForeground(UIHelper.TEXT_MUTED);
        lblResult.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIHelper.BORDER),
            new EmptyBorder(10,12,10,12)
        ));
        lblResult.setBackground(new Color(248,250,252));
        lblResult.setOpaque(true);
        form.add(lblResult);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER,12,14));
        btnRow.setBackground(UIHelper.BG_WHITE);
        JButton bCreate = UIHelper.successBtn("🔐  Generate Batch + Hash");
        JButton bCancel = UIHelper.outlineBtn("Cancel");
        bCreate.addActionListener(e -> create());
        bCancel.addActionListener(e -> dispose());
        btnRow.add(bCreate); btnRow.add(bCancel);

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

    private void loadDrugs() {
        try {
            Connection con = DBConnection.getConnection(); if (con==null) return;
            PreparedStatement ps = con.prepareStatement("SELECT drug_id,drug_name FROM drugs WHERE manufacturer_id=? AND is_active=TRUE ORDER BY drug_name");
            ps.setInt(1,userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) { String n=rs.getString(2); cmbDrug.addItem(n); drugMap.put(n,rs.getInt(1)); }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void create() {
        String sel = (String) cmbDrug.getSelectedItem();
        if (sel==null||txtQty.getText().trim().isEmpty()) { UIHelper.err(statusBar,"Drug and Quantity are required"); return; }
        try {
            Connection con = DBConnection.getConnection(); if (con==null) return;
            int drugId = drugMap.get(sel);
            String bCode = "BATCH-" + (System.currentTimeMillis()%1000000) + "-" + (char)('A'+new Random().nextInt(26));
            String raw   = bCode + System.currentTimeMillis() + txtQty.getText() + sel;
            String hash  = String.format("%064x",(long)raw.hashCode()*Integer.MAX_VALUE).substring(0,64);

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO batches(batch_code,drug_id,manufacturer_id,manufacturing_date,expiry_date,quantity,unit_price,current_handler_id,temperature,humidity,blockchain_hash,previous_hash) VALUES(?,?,?,?,?,?,?,?,?,?,?,'0000000000000000')");
            ps.setString(1,bCode); ps.setInt(2,drugId); ps.setInt(3,userId);
            ps.setDate(4,java.sql.Date.valueOf(txtMfgDate.getText().trim()));
            ps.setDate(5,java.sql.Date.valueOf(txtExpDate.getText().trim()));
            ps.setInt(6,Integer.parseInt(txtQty.getText().trim()));
            ps.setDouble(7,txtPrice.getText().trim().isEmpty()?0:Double.parseDouble(txtPrice.getText().trim()));
            ps.setInt(8,userId);
            ps.setDouble(9,Double.parseDouble(txtTemp.getText().trim()));
            ps.setDouble(10,Double.parseDouble(txtHumidity.getText().trim()));
            ps.setString(11,hash);
            ps.executeUpdate();

            // First transaction record
            PreparedStatement ps2 = con.prepareStatement(
                "INSERT INTO transactions(txn_code,batch_id,to_handler_id,from_location,to_location,txn_type,quantity,temperature,blockchain_hash,previous_hash)" +
                " SELECT ?,batch_id,?,'Origin','Manufacturing Plant','manufactured',?,?,?,'0000000000000000' FROM batches WHERE batch_code=?");
            ps2.setString(1,"TXN-"+bCode); ps2.setInt(2,userId);
            ps2.setInt(3,Integer.parseInt(txtQty.getText().trim()));
            ps2.setDouble(4,Double.parseDouble(txtTemp.getText().trim()));
            ps2.setString(5,hash); ps2.setString(6,bCode);
            ps2.executeUpdate();

            lblResult.setText("<html><b>✓ Batch:</b> " + bCode + "<br><b>Hash:</b> " + hash.substring(0,32) + "...</html>");
            lblResult.setForeground(UIHelper.SUCCESS);
            UIHelper.ok(statusBar,"Batch created successfully!");
            parent.loadBatches();

        } catch (Exception e) { UIHelper.err(statusBar,e.getMessage()); }
    }
}
