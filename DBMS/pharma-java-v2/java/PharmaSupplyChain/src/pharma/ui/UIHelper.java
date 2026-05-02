package pharma.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class UIHelper {

    // ── Light Theme Color Palette ──────────────────────────────────
    public static final Color BG_PAGE     = new Color(245, 247, 250);  // page background
    public static final Color BG_WHITE    = Color.WHITE;               // cards / panels
    public static final Color BG_FIELD    = new Color(249, 250, 252);  // input fields
    public static final Color BG_SIDEBAR  = new Color(26, 54, 93);     // dark navy sidebar
    public static final Color BG_HEADER   = new Color(26, 54, 93);     // page header

    public static final Color PRIMARY     = new Color(37, 99, 195);    // blue
    public static final Color PRIMARY_LT  = new Color(219, 234, 254);  // blue light bg
    public static final Color SUCCESS     = new Color(5, 150, 105);    // green
    public static final Color SUCCESS_LT  = new Color(209, 250, 229);  // green light bg
    public static final Color DANGER      = new Color(220, 38, 38);    // red
    public static final Color DANGER_LT   = new Color(254, 226, 226);  // red light bg
    public static final Color WARNING     = new Color(217, 119, 6);    // amber
    public static final Color WARNING_LT  = new Color(254, 243, 199);  // amber light bg
    public static final Color INFO        = new Color(2, 132, 199);    // sky blue

    public static final Color TEXT_DARK   = new Color(15, 23, 42);     // headings
    public static final Color TEXT_BODY   = new Color(51, 65, 85);     // body text
    public static final Color TEXT_MUTED  = new Color(100, 116, 139);  // muted/labels
    public static final Color BORDER      = new Color(226, 232, 240);  // borders
    public static final Color BORDER_FOCUS= new Color(147, 197, 253);  // focus ring

    // ── Fonts ─────────────────────────────────────────────────────
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  20);
    public static final Font FONT_H2      = new Font("Segoe UI", Font.BOLD,  15);
    public static final Font FONT_H3      = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO    = new Font("Consolas",  Font.PLAIN, 11);
    public static final Font FONT_LABEL   = new Font("Segoe UI", Font.BOLD,  11);

    // ── Global UI defaults ─────────────────────────────────────────
    public static void setGlobalDefaults() {
        UIManager.put("Panel.background",        BG_PAGE);
        UIManager.put("OptionPane.background",   BG_WHITE);
        UIManager.put("OptionPane.messageForeground", TEXT_BODY);
        UIManager.put("Button.focus",            new Color(0,0,0,0));
        UIManager.put("TabbedPane.selected",     BG_WHITE);
        UIManager.put("TabbedPane.background",   BG_PAGE);
        UIManager.put("TabbedPane.foreground",   TEXT_BODY);
        UIManager.put("ScrollBar.thumb",         new Color(203,213,225));
        UIManager.put("ScrollBar.track",         BG_PAGE);
    }

    // ── Header panel (top of each dashboard) ─────────────────────
    public static JPanel createHeader(String title, String sub, String user, String role) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_HEADER);
        p.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel lTitle = new JLabel("💊  " + title);
        lTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lTitle.setForeground(Color.WHITE);

        JLabel lSub = new JLabel(sub);
        lSub.setFont(FONT_SMALL);
        lSub.setForeground(new Color(186, 212, 255));

        JPanel left = new JPanel(new GridLayout(2,1,0,2));
        left.setOpaque(false);
        left.add(lTitle); left.add(lSub);

        JLabel lUser = new JLabel("👤  " + user + "   [" + role.toUpperCase() + "]");
        lUser.setFont(FONT_SMALL);
        lUser.setForeground(new Color(186, 212, 255));
        lUser.setHorizontalAlignment(SwingConstants.RIGHT);

        p.add(left,  BorderLayout.WEST);
        p.add(lUser, BorderLayout.EAST);
        return p;
    }

    // ── Section title inside a page ──────────────────────────────
    public static JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_H2);
        l.setForeground(TEXT_DARK);
        l.setBorder(new EmptyBorder(0,0,8,0));
        return l;
    }

    // ── Stat card ────────────────────────────────────────────────
    public static JPanel statCard(String icon, String label, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0,6));
        card.setBackground(BG_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            new EmptyBorder(18,20,18,20)
        ));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel ico = new JLabel(icon);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        JPanel dot = new JPanel();
        dot.setBackground(accent);
        dot.setPreferredSize(new Dimension(6, 6));
        dot.setBorder(new EmptyBorder(0,0,0,0));
        top.add(ico, BorderLayout.WEST);

        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 28));
        val.setForeground(TEXT_DARK);

        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_SMALL);
        lbl.setForeground(TEXT_MUTED);

        card.add(top, BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);
        card.add(lbl, BorderLayout.SOUTH);

        // accent left border
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(14,16,14,16)
            )
        ));
        return card;
    }

    // ── Form label ───────────────────────────────────────────────
    public static JLabel formLabel(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(TEXT_MUTED);
        return l;
    }

    // ── Style text field ─────────────────────────────────────────
    public static void styleField(JTextField f) {
        f.setBackground(BG_FIELD);
        f.setForeground(TEXT_BODY);
        f.setFont(FONT_BODY);
        f.setCaretColor(PRIMARY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            new EmptyBorder(6, 10, 6, 10)
        ));
        f.setPreferredSize(new Dimension(0, 36));
    }

    // ── Style text area ──────────────────────────────────────────
    public static void styleTextArea(JTextArea a) {
        a.setBackground(BG_FIELD);
        a.setForeground(TEXT_BODY);
        a.setFont(FONT_BODY);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBorder(new EmptyBorder(8,10,8,10));
    }

    // ── Style combo box ──────────────────────────────────────────
    public static void styleCombo(JComboBox<?> c) {
        c.setBackground(BG_FIELD);
        c.setForeground(TEXT_BODY);
        c.setFont(FONT_BODY);
        c.setPreferredSize(new Dimension(0, 36));
        c.setBorder(BorderFactory.createLineBorder(BORDER));
    }

    // ── Buttons ──────────────────────────────────────────────────
    public static JButton primaryBtn(String text) {
        return makeBtn(text, PRIMARY, Color.WHITE);
    }
    public static JButton successBtn(String text) {
        return makeBtn(text, SUCCESS, Color.WHITE);
    }
    public static JButton dangerBtn(String text) {
        return makeBtn(text, DANGER, Color.WHITE);
    }
    public static JButton warningBtn(String text) {
        return makeBtn(text, WARNING, Color.WHITE);
    }
    public static JButton outlineBtn(String text) {
        JButton b = makeBtn(text, BG_WHITE, TEXT_BODY);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            new EmptyBorder(6,16,6,16)
        ));
        return b;
    }

    private static JButton makeBtn(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(FONT_H3);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(7,18,7,18));
        return b;
    }

    // ── Table ────────────────────────────────────────────────────
    public static void styleTable(JTable t) {
        t.setBackground(BG_WHITE);
        t.setForeground(TEXT_BODY);
        t.setFont(FONT_BODY);
        t.setRowHeight(34);
        t.setShowGrid(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(new Color(241, 245, 249));
        t.setIntercellSpacing(new Dimension(0,1));
        t.setSelectionBackground(PRIMARY_LT);
        t.setSelectionForeground(PRIMARY);
        t.setFillsViewportHeight(true);

        JTableHeader h = t.getTableHeader();
        h.setBackground(new Color(248, 250, 252));
        h.setForeground(TEXT_MUTED);
        h.setFont(new Font("Segoe UI", Font.BOLD, 11));
        h.setPreferredSize(new Dimension(0, 36));
        h.setBorder(BorderFactory.createMatteBorder(0,0,1,0,BORDER));
        h.setReorderingAllowed(false);
    }

    public static JScrollPane scrollPane(JComponent c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.getViewport().setBackground(BG_WHITE);
        sp.setBackground(BG_WHITE);
        return sp;
    }

    // ── Form row helper ──────────────────────────────────────────
    public static JPanel formRow(String label, JComponent field) {
        JPanel row = new JPanel(new GridLayout(2,1,0,4));
        row.setOpaque(false);
        row.add(formLabel(label));
        row.add(field);
        return row;
    }

    // ── Card panel ───────────────────────────────────────────────
    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(BG_WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            new EmptyBorder(20,20,20,20)
        ));
        return p;
    }

    // ── Toolbar panel ────────────────────────────────────────────
    public static JPanel toolbar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        p.setBackground(BG_WHITE);
        p.setBorder(BorderFactory.createMatteBorder(0,0,1,0,BORDER));
        return p;
    }

    // ── Status label ─────────────────────────────────────────────
    public static JLabel statusBar() {
        JLabel l = new JLabel("  Ready");
        l.setFont(FONT_SMALL);
        l.setForeground(TEXT_MUTED);
        l.setBackground(new Color(248,250,252));
        l.setOpaque(true);
        l.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1,0,0,0,BORDER),
            new EmptyBorder(5,12,5,12)
        ));
        return l;
    }

    public static void ok(JLabel l, String msg)   { l.setForeground(SUCCESS); l.setText("  ✓  " + msg); }
    public static void err(JLabel l, String msg)  { l.setForeground(DANGER);  l.setText("  ✗  " + msg); }
    public static void warn(JLabel l, String msg) { l.setForeground(WARNING); l.setText("  ⚠  " + msg); }

    // ── Badge labels ─────────────────────────────────────────────
    public static JLabel badge(String text, Color bg, Color fg) {
        JLabel l = new JLabel("  " + text + "  ");
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(fg);
        l.setBackground(bg);
        l.setOpaque(true);
        l.setBorder(new EmptyBorder(2,6,2,6));
        return l;
    }

    // ── Window setup helpers ─────────────────────────────────────
    public static void prepareFrame(JFrame f) {
        f.getContentPane().setBackground(BG_PAGE);
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
    }
}
