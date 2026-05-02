package pharma.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class CustomerFrame extends JFrame {

    private final int userId; private final String fullName;

    public CustomerFrame(int userId, String fullName) {
        this.userId=userId; this.fullName=fullName; buildUI();
    }

    private void buildUI() {
        setTitle("Customer Portal – " + fullName);
        setSize(700, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(UIHelper.BG_PAGE);
        setLayout(new BorderLayout());

        JPanel top=new JPanel(new BorderLayout());
        top.add(UIHelper.createHeader("CUSTOMER PORTAL","Drug Authenticity Verification",fullName,"Customer"),BorderLayout.NORTH);

        JPanel lp=new JPanel(new FlowLayout(FlowLayout.LEFT,8,10)); lp.setOpaque(false);
        JPanel rp=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,10)); rp.setOpaque(false);
        JPanel tb=UIHelper.toolbar(); tb.setLayout(new BorderLayout());

        JButton bVerify=UIHelper.successBtn("🔍  Verify Drug");
        JButton bLogout=UIHelper.dangerBtn("Logout");
        bVerify.addActionListener(e  -> new VerifyBatchFrame(userId, this));
        bLogout.addActionListener(e  -> { dispose(); new LoginFrame(); });

        lp.add(bVerify); rp.add(bLogout);
        tb.add(lp,BorderLayout.WEST); tb.add(rp,BorderLayout.EAST);
        top.add(tb,BorderLayout.SOUTH);

        // Info cards
        JPanel cards=new JPanel(new GridLayout(1,2,16,0));
        cards.setOpaque(false); cards.setBorder(new EmptyBorder(20,20,12,20));

        cards.add(infoCard("🔍 Verify Authenticity", UIHelper.SUCCESS,
            "Enter the batch ID printed on your medicine box to instantly check if your medicine is Genuine, Suspicious, or Counterfeit.\n\nOur blockchain-based system gives you a score 0–100%.",
            "Click 'Verify Drug' button above"));

        cards.add(infoCard("🗺 Track Supply Chain", UIHelper.PRIMARY,
            "After verifying, see the complete journey of your medicine — from manufacturer to pharmacy — with every step recorded on blockchain.\n\nAny tampering is instantly detected.",
            "Available inside the Verify window"));

        // How-to panel
        JPanel howto=new JPanel(new BorderLayout(0,10));
        howto.setBackground(UIHelper.BG_WHITE);
        howto.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1,0,0,0,UIHelper.BORDER),
            new EmptyBorder(16,20,16,20)
        ));

        JLabel htTitle=new JLabel("How to verify your medicine");
        htTitle.setFont(UIHelper.FONT_H2); htTitle.setForeground(UIHelper.TEXT_DARK);

        String steps="Step 1  →  Find the Batch Code on your medicine box (e.g. SUN-PAN40-2401)\n" +
                     "Step 2  →  Click the  🔍 Verify Drug  button in the toolbar above\n" +
                     "Step 3  →  Type the batch code and press Enter or click Verify\n" +
                     "Step 4  →  Read your result:   ✅ Genuine (≥95%)   ⚠ Suspicious (75–95%)   🚨 Counterfeit (<75%)\n" +
                     "Step 5  →  Click 'Show Supply Chain' to see the complete blockchain trail";

        JTextArea ta=new JTextArea(steps); UIHelper.styleTextArea(ta);
        ta.setEditable(false); ta.setBackground(new Color(248,250,252));
        ta.setFont(new Font("Segoe UI",Font.PLAIN,12));
        ta.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UIHelper.BORDER),new EmptyBorder(10,12,10,12)));

        howto.add(htTitle,BorderLayout.NORTH); howto.add(ta,BorderLayout.CENTER);

        add(top,BorderLayout.NORTH); add(cards,BorderLayout.CENTER); add(howto,BorderLayout.SOUTH);
        setVisible(true);
    }

    private JPanel infoCard(String title, Color accent, String body, String hint) {
        JPanel card=new JPanel(new BorderLayout(0,10));
        card.setBackground(UIHelper.BG_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,4,0,0,accent),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIHelper.BORDER),
                new EmptyBorder(18,16,18,16)
            )
        ));

        JLabel t=new JLabel(title); t.setFont(UIHelper.FONT_H2); t.setForeground(accent);

        JTextArea ta=new JTextArea(body); UIHelper.styleTextArea(ta);
        ta.setEditable(false); ta.setBackground(UIHelper.BG_WHITE);
        ta.setFont(UIHelper.FONT_BODY);

        JLabel h=new JLabel(hint); h.setFont(UIHelper.FONT_SMALL); h.setForeground(UIHelper.TEXT_MUTED);

        card.add(t,BorderLayout.NORTH); card.add(ta,BorderLayout.CENTER); card.add(h,BorderLayout.SOUTH);
        return card;
    }
}
