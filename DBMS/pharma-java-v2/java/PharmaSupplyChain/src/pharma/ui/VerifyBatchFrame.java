package pharma.ui;

import pharma.db.DBConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class VerifyBatchFrame extends JFrame {

    private final int userId;
    private JTextField txtCode;
    private JLabel lblScore, lblVerdict, lblDrug, lblExpiry, lblLocation;
    private JTextArea txtIssues;
    private DefaultTableModel chainModel;
    private JLabel statusBar;

    public VerifyBatchFrame(int userId, JFrame parent) {
        this.userId = userId;
        buildUI();
        setLocationRelativeTo(parent);
    }

    private void buildUI() {
        setTitle("Drug Authenticity Verification");
        setSize(820, 620);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(UIHelper.BG_PAGE);
        setLayout(new BorderLayout());

        // ── Header ───────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(5, 150, 105));
        header.setBorder(new EmptyBorder(14,24,14,24));
        JLabel t = new JLabel("🔍  Drug Authenticity Verification");
        t.setFont(UIHelper.FONT_H2); t.setForeground(Color.WHITE);
        header.add(t);

        // ── Search bar ───────────────────────────────────────────
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT,10,10));
        searchBar.setBackground(UIHelper.BG_WHITE);
        searchBar.setBorder(BorderFactory.createMatteBorder(0,0,1,0,UIHelper.BORDER));

        JLabel lbl = new JLabel("Batch Code:");
        lbl.setFont(UIHelper.FONT_H3); lbl.setForeground(UIHelper.TEXT_BODY);

        txtCode = new JTextField(22); UIHelper.styleField(txtCode);
        JButton bVerify = UIHelper.successBtn("🔐  Verify");
        JButton bChain  = UIHelper.primaryBtn("🗺  Show Supply Chain");

        bVerify.addActionListener(e -> doVerify());
        bChain.addActionListener(e  -> loadChain());
        txtCode.addActionListener(e -> doVerify());

        searchBar.add(lbl); searchBar.add(txtCode);
        searchBar.add(bVerify); searchBar.add(bChain);

        // ── Result panel (left = score, right = details) ─────────
        JPanel resultRow = new JPanel(new BorderLayout(12,0));
        resultRow.setOpaque(false);
        resultRow.setBorder(new EmptyBorder(12,14,6,14));

        // Score card
        JPanel scoreCard = new JPanel(new GridLayout(4,1,0,6));
        scoreCard.setBackground(UIHelper.BG_WHITE);
        scoreCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIHelper.BORDER),
            new EmptyBorder(20,20,20,20)
        ));
        scoreCard.setPreferredSize(new Dimension(200,0));

        lblScore = new JLabel("—", SwingConstants.CENTER);
        lblScore.setFont(new Font("Segoe UI",Font.BOLD,44));
        lblScore.setForeground(UIHelper.TEXT_MUTED);

        lblVerdict = new JLabel("PENDING", SwingConstants.CENTER);
        lblVerdict.setFont(new Font("Segoe UI",Font.BOLD,15));
        lblVerdict.setForeground(UIHelper.TEXT_MUTED);

        JLabel scoreTitle = new JLabel("SCORE", SwingConstants.CENTER);
        scoreTitle.setFont(new Font("Segoe UI",Font.BOLD,10));
        scoreTitle.setForeground(UIHelper.TEXT_MUTED);

        JLabel guide = new JLabel("<html><center><font size='1' color='gray'>≥95% Genuine<br>75-95% Suspicious<br>&lt;75% Counterfeit</font></center></html>", SwingConstants.CENTER);

        scoreCard.add(scoreTitle); scoreCard.add(lblScore);
        scoreCard.add(lblVerdict); scoreCard.add(guide);

        // Details card
        JPanel details = new JPanel(new GridLayout(0,1,0,8));
        details.setBackground(UIHelper.BG_WHITE);
        details.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIHelper.BORDER),
            new EmptyBorder(16,18,16,18)
        ));

        lblDrug     = infoRow("Drug Name",    details, "—");
        lblExpiry   = infoRow("Expiry Date",  details, "—");
        lblLocation = infoRow("Location",     details, "—");

        JLabel issTitle = UIHelper.formLabel("ISSUES DETECTED");
        txtIssues = new JTextArea(3,0); UIHelper.styleTextArea(txtIssues);
        txtIssues.setEditable(false); txtIssues.setText("Run verification to see results.");
        txtIssues.setFont(UIHelper.FONT_SMALL);
        JScrollPane spIssues = new JScrollPane(txtIssues);
        spIssues.setBorder(BorderFactory.createLineBorder(UIHelper.BORDER));

        details.add(issTitle); details.add(spIssues);

        resultRow.add(scoreCard, BorderLayout.WEST);
        resultRow.add(details,   BorderLayout.CENTER);

        // ── Supply chain table ───────────────────────────────────
        JPanel chainPanel = new JPanel(new BorderLayout(0,6));
        chainPanel.setOpaque(false);
        chainPanel.setBorder(new EmptyBorder(0,14,12,14));

        JLabel chainTitle = UIHelper.sectionTitle("Supply Chain Journey");

        String[] cols = {"Step","Type","From Handler","To Location","Temp","Humidity","Hash (first 24 chars)","Timestamp"};
        chainModel = new DefaultTableModel(cols,0) { public boolean isCellEditable(int r,int c){return false;} };
        JTable chainTbl = new JTable(chainModel);
        UIHelper.styleTable(chainTbl);
        JScrollPane sp = UIHelper.scrollPane(chainTbl);
        sp.setPreferredSize(new Dimension(0,180));

        chainPanel.add(chainTitle, BorderLayout.NORTH);
        chainPanel.add(sp,         BorderLayout.CENTER);

        statusBar = UIHelper.statusBar();

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(resultRow,  BorderLayout.NORTH);
        body.add(chainPanel, BorderLayout.CENTER);

        add(header,    BorderLayout.NORTH);
        add(searchBar, BorderLayout.CENTER);

        // Fix layout
        getContentPane().removeAll();
        setLayout(new BorderLayout());
        add(header,    BorderLayout.NORTH);
        JPanel mid = new JPanel(new BorderLayout());
        mid.setOpaque(false);
        mid.add(searchBar, BorderLayout.NORTH);
        mid.add(body,      BorderLayout.CENTER);
        add(mid,       BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JLabel infoRow(String labelText, JPanel parent, String initial) {
        JPanel row = new JPanel(new BorderLayout(10,0));
        row.setOpaque(false);
        JLabel lbl = UIHelper.formLabel(labelText);
        lbl.setPreferredSize(new Dimension(90,0));
        JLabel val = new JLabel(initial);
        val.setFont(UIHelper.FONT_BODY); val.setForeground(UIHelper.TEXT_BODY);
        row.add(lbl, BorderLayout.WEST); row.add(val, BorderLayout.CENTER);
        parent.add(row);
        return val;
    }

    private void doVerify() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) { UIHelper.warn(statusBar,"Enter a batch code"); return; }
        try {
            Connection con = DBConnection.getConnection(); if (con==null) return;
            CallableStatement cs = con.prepareCall("{CALL AuthenticateDrug(?)}");
            cs.setString(1, code);
            ResultSet rs = cs.executeQuery();

            if (rs.next()) {
                String verdict = rs.getString("result");
                double score   = rs.getDouble("score");
                lblScore.setText(String.format("%.0f%%", score*100));
                lblVerdict.setText(verdict);
                lblDrug.setText(rs.getString("drug_name") != null ? rs.getString("drug_name") : "—");
                lblExpiry.setText(rs.getDate("expiry_date") != null ? rs.getDate("expiry_date").toString() : "—");
                txtIssues.setText(rs.getString("issues") != null ? rs.getString("issues") : "None");

                Color c = score>=0.95 ? UIHelper.SUCCESS : score>=0.75 ? UIHelper.WARNING : UIHelper.DANGER;
                lblScore.setForeground(c); lblVerdict.setForeground(c);
                UIHelper.ok(statusBar,"Verification complete — " + verdict);

                // also load location
                PreparedStatement ps = con.prepareStatement("SELECT current_location FROM batches WHERE batch_code=?");
                ps.setString(1,code);
                ResultSet rs2 = ps.executeQuery();
                if (rs2.next()) lblLocation.setText(rs2.getString(1));

                loadChain();
            } else {
                lblScore.setText("N/F"); lblVerdict.setText("NOT FOUND");
                lblScore.setForeground(UIHelper.DANGER); lblVerdict.setForeground(UIHelper.DANGER);
                txtIssues.setText("Batch not found in database.\nThis may indicate a COUNTERFEIT product.");
                UIHelper.err(statusBar,"Batch not found");
            }
        } catch (SQLException e) { UIHelper.err(statusBar,e.getMessage()); }
    }

    private void loadChain() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) return;
        chainModel.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection(); if (con==null) return;
            CallableStatement cs = con.prepareCall("{CALL TrackSupplyChain(?)}");
            cs.setString(1,code);
            ResultSet rs = cs.executeQuery();
            int step = 1;
            while (rs.next()) {
                String hash = rs.getString("blockchain_hash");
                chainModel.addRow(new Object[]{
                    step++,
                    rs.getString("txn_type").replace("_"," "),
                    rs.getString("from_handler"),
                    rs.getString("to_location"),
                    rs.getDouble("temperature"),
                    rs.getDouble("humidity"),
                    hash!=null ? hash.substring(0,Math.min(24,hash.length()))+"…" : "—",
                    rs.getTimestamp("txn_timestamp")
                });
            }
            System.out.println("Loaded " + chainModel.getRowCount() + " chain records for batch " + code);
            if (chainModel.getRowCount()==0)
                UIHelper.warn(statusBar,"No supply chain records found for this batch");
        } catch (SQLException e) { UIHelper.err(statusBar,e.getMessage()); }
    }
}
