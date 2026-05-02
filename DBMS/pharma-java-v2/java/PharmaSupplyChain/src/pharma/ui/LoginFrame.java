package pharma.ui;

import pharma.db.DBConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;

public class LoginFrame extends JFrame {

    private JTextField     txtUser;
    private JPasswordField txtPass;
    private JLabel         lblError;
    private JButton        btnLogin;

    public LoginFrame() {
        UIHelper.setGlobalDefaults();
        buildUI();
    }

    private void buildUI() {
        setTitle("Pharma Supply Chain – Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(440, 520);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(UIHelper.BG_PAGE);
        setLayout(new BorderLayout());

        // ── Top banner ──────────────────────────────────────────
        JPanel banner = new JPanel(new GridLayout(3,1,0,4));
        banner.setBackground(UIHelper.BG_HEADER);
        banner.setBorder(new EmptyBorder(32,40,28,40));

        JLabel ico = new JLabel("💊", SwingConstants.CENTER);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));

        JLabel title = new JLabel("PHARMA CHAIN", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Supply Chain & Counterfeit Detection", SwingConstants.CENTER);
        sub.setFont(UIHelper.FONT_SMALL);
        sub.setForeground(new Color(186, 212, 255));

        banner.add(ico); banner.add(title); banner.add(sub);

        // ── Form card ───────────────────────────────────────────
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(UIHelper.BG_WHITE);
        form.setBorder(new EmptyBorder(32,40,24,40));

        txtUser = new JTextField(); UIHelper.styleField(txtUser);
        txtPass = new JPasswordField(); UIHelper.styleField(txtPass);

        lblError = new JLabel(" ");
        lblError.setFont(UIHelper.FONT_SMALL);
        lblError.setForeground(UIHelper.DANGER);
        lblError.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnLogin = UIHelper.primaryBtn("Sign In →");
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnLogin.addActionListener(e -> doLogin());
        txtPass.addActionListener(e -> doLogin());

        addField(form, "USERNAME", txtUser);
        form.add(Box.createVerticalStrut(12));
        addField(form, "PASSWORD", txtPass);
        form.add(Box.createVerticalStrut(8));
        form.add(lblError);
        form.add(Box.createVerticalStrut(8));
        form.add(btnLogin);

        // ── Demo hints ──────────────────────────────────────────
        JPanel hints = new JPanel(new GridLayout(3,1,0,2));
        hints.setBackground(new Color(248,250,252));
        hints.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1,0,0,0, UIHelper.BORDER),
            new EmptyBorder(12,40,12,40)
        ));

        JLabel hTitle = new JLabel("Demo accounts");
        hTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        hTitle.setForeground(UIHelper.TEXT_MUTED);

        JLabel h1 = new JLabel("cdsco_admin / admin123   •   sunpharma / mfr123   •   cipla / mfr123");
        h1.setFont(new Font("Consolas", Font.PLAIN, 10));
        h1.setForeground(UIHelper.TEXT_MUTED);

        JLabel h2 = new JLabel("apollodist / dist123   •   medplus / pharm123   •   ravi / cust123");
        h2.setFont(new Font("Consolas", Font.PLAIN, 10));
        h2.setForeground(UIHelper.TEXT_MUTED);

        hints.add(hTitle); hints.add(h1); hints.add(h2);

        add(banner, BorderLayout.NORTH);
        add(form,   BorderLayout.CENTER);
        add(hints,  BorderLayout.SOUTH);

        setVisible(true);
        txtUser.requestFocus();
    }

    private void addField(JPanel p, String label, JComponent field) {
        JLabel lbl = UIHelper.formLabel(label);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createVerticalStrut(4));
        p.add(field);
    }

    private void doLogin() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword()).trim();
        if (user.isEmpty() || pass.isEmpty()) { lblError.setText("Please fill in both fields."); return; }

        btnLogin.setEnabled(false);
        btnLogin.setText("Signing in…");
        lblError.setText(" ");

        SwingWorker<Object[], Void> worker = new SwingWorker<>() {
            protected Object[] doInBackground() throws Exception {
                Connection con = DBConnection.getConnection();
                if (con == null) return new Object[]{ "NO_DB" };
                PreparedStatement ps = con.prepareStatement(
                    "SELECT user_id, full_name, role, organization FROM users WHERE username=? AND password=? AND is_active=TRUE");
                ps.setString(1, user); ps.setString(2, pass);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return new Object[]{ "OK", rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4) };
                return new Object[]{ "BAD_CREDS" };
            }
            protected void done() {
                btnLogin.setEnabled(true); btnLogin.setText("Sign In →");
                try {
                    Object[] row = get();
                    if (row == null || row.length == 0) {
                        lblError.setText("Unexpected error. Try again.");
                        return;
                    }
                    String kind = (String) row[0];
                    if ("NO_DB".equals(kind)) {
                        lblError.setText("<html><body style='width:340px'>Cannot connect to MySQL. "
                            + "If a popup appeared, read it first. Otherwise set your root password "
                            + "(environment variable PHARMA_DB_PASSWORD, JVM -Dpharma.db.password=…, or PASSWORD_FALLBACK in DBConnection.java) "
                            + "and create the database pharma_supply_chain using the SQL scripts in pharma-sql-v2/sql.</body></html>");
                        return;
                    }
                    if ("BAD_CREDS".equals(kind)) {
                        lblError.setText("Invalid username or password.");
                        txtPass.setText("");
                        return;
                    }
                    if (!"OK".equals(kind)) {
                        lblError.setText("Error: " + kind);
                        return;
                    }
                    int id = (int) row[1]; String name = (String) row[2];
                    String role = (String) row[3]; String org = (String) row[4];
                    dispose();
                    switch (role) {
                        case "manufacturer" -> new ManufacturerFrame(id, name, org);
                        case "distributor"  -> new DistributorFrame(id, name, org);
                        case "pharmacist"   -> new PharmacistFrame(id, name, org);
                        case "regulator"    -> new RegulatorFrame(id, name, org);
                        case "customer"     -> new CustomerFrame(id, name);
                        default -> JOptionPane.showMessageDialog(null, "Unknown role: " + role);
                    }
                } catch (Exception ex) { lblError.setText("Error: " + ex.getMessage()); }
            }
        };
        worker.execute();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
