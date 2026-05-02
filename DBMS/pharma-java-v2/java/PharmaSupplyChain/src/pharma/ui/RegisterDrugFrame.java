package pharma.ui;

import pharma.db.DBConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;

public class RegisterDrugFrame extends JFrame {

    private final int userId;
    private final ManufacturerFrame parent;
    private JTextField txtName, txtGeneric, txtComposition, txtMinTemp, txtMaxTemp, txtHumidity;
    private JComboBox<String> cmbCat;
    private JTextArea txtDesc;
    private JLabel statusBar;

    public RegisterDrugFrame(int userId, ManufacturerFrame parent) {
        this.userId = userId; this.parent = parent;
        buildUI();
    }

    private void buildUI() {
        setTitle("Register New Drug");
        setSize(500, 580);
        setLocationRelativeTo(parent);
        setResizable(false);
        getContentPane().setBackground(UIHelper.BG_PAGE);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIHelper.PRIMARY);
        header.setBorder(new EmptyBorder(16,24,16,24));
        JLabel t = new JLabel("💊  Register New Drug");
        t.setFont(UIHelper.FONT_H2); t.setForeground(Color.WHITE);
        header.add(t);

        JPanel form = new JPanel(new GridLayout(0,1,0,10));
        form.setBackground(UIHelper.BG_WHITE);
        form.setBorder(new EmptyBorder(20,28,20,28));

        txtName        = new JTextField(); UIHelper.styleField(txtName);
        txtGeneric     = new JTextField(); UIHelper.styleField(txtGeneric);
        txtComposition = new JTextField(); UIHelper.styleField(txtComposition);
        txtMinTemp     = new JTextField("15"); UIHelper.styleField(txtMinTemp);
        txtMaxTemp     = new JTextField("25"); UIHelper.styleField(txtMaxTemp);
        txtHumidity    = new JTextField("60"); UIHelper.styleField(txtHumidity);

        cmbCat = new JComboBox<>(new String[]{"antibiotic","analgesic","antiviral","antifungal","vitamin","other"});
        UIHelper.styleCombo(cmbCat);

        txtDesc = new JTextArea(3,0); UIHelper.styleTextArea(txtDesc);
        JScrollPane spDesc = new JScrollPane(txtDesc);
        spDesc.setBorder(BorderFactory.createLineBorder(UIHelper.BORDER));
        spDesc.setPreferredSize(new Dimension(0,72));

        form.add(UIHelper.formRow("Drug Name *", txtName));
        form.add(UIHelper.formRow("Generic Name", txtGeneric));
        form.add(UIHelper.formRow("Composition", txtComposition));
        form.add(UIHelper.formRow("Category", cmbCat));
        form.add(UIHelper.formRow("Min Temp (°C)", txtMinTemp));
        form.add(UIHelper.formRow("Max Temp (°C)", txtMaxTemp));
        form.add(UIHelper.formRow("Max Humidity (%)", txtHumidity));
        form.add(UIHelper.formRow("Description", spDesc));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER,12,14));
        btnRow.setBackground(UIHelper.BG_WHITE);
        JButton bSave   = UIHelper.successBtn("✓  Save Drug");
        JButton bCancel = UIHelper.outlineBtn("Cancel");
        bSave.addActionListener(e   -> save());
        bCancel.addActionListener(e -> dispose());
        btnRow.add(bSave); btnRow.add(bCancel);

        statusBar = UIHelper.statusBar();

        add(header,  BorderLayout.NORTH);
        add(new JScrollPane(form), BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout());
        south.setBackground(UIHelper.BG_WHITE);
        south.add(btnRow,    BorderLayout.NORTH);
        south.add(statusBar, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void save() {
        String name = txtName.getText().trim();
        if (name.isEmpty()) { UIHelper.err(statusBar,"Drug name is required"); return; }
        try {
            Connection con = DBConnection.getConnection(); if (con==null) return;
            String code = "DRG-" + System.currentTimeMillis() % 100000;
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO drugs(drug_code,drug_name,generic_name,category,composition,manufacturer_id,min_temp,max_temp,max_humidity,description) VALUES(?,?,?,?,?,?,?,?,?,?)");
            ps.setString(1,code); ps.setString(2,name);
            ps.setString(3,txtGeneric.getText().trim());
            ps.setString(4,(String)cmbCat.getSelectedItem());
            ps.setString(5,txtComposition.getText().trim());
            ps.setInt(6,userId);
            ps.setDouble(7,Double.parseDouble(txtMinTemp.getText().trim()));
            ps.setDouble(8,Double.parseDouble(txtMaxTemp.getText().trim()));
            ps.setDouble(9,Double.parseDouble(txtHumidity.getText().trim()));
            ps.setString(10,txtDesc.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this,"Drug registered!\nCode: "+code,"Success",JOptionPane.INFORMATION_MESSAGE);
            parent.loadDrugs();
            dispose();
        } catch (NumberFormatException e) { UIHelper.err(statusBar,"Temp/Humidity must be numbers");
        } catch (SQLException e)          { UIHelper.err(statusBar,e.getMessage()); }
    }
}
