import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

// ================== DATABASE CONNECTION ==================
class DBConnection {
    static final String URL      = "jdbc:mysql://localhost:3306/online";
    static final String USER     = "root";
    static final String PASSWORD = "Dhana@2007";
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

// ================== SESSION MANAGER ==================
class SessionManager {
    static Set<Integer> loggedInCustomers = new HashSet<>();
    public static void loginCustomer(int id)  { loggedInCustomers.add(id); }
    public static void logoutCustomer(int id) { loggedInCustomers.remove(id); }
    public static int  getLoggedInCount()     { return loggedInCustomers.size(); }
}

// ================== DARK MODE MANAGER ==================
class DarkMode {
    static boolean isDark = false;

    static final Color L_BG_MAIN    = new Color(245, 255, 250);
    static final Color L_BG_CARD    = new Color(255, 255, 255);
    static final Color L_BG_INPUT   = new Color(240, 253, 244);
    static final Color L_ACCENT     = new Color(72, 187, 120);
    static final Color L_ACCENT_HOV = new Color(52, 160, 100);
    static final Color L_TEXT_MAIN  = new Color(30, 58, 46);
    static final Color L_TEXT_MUTED = new Color(107, 142, 122);
    static final Color L_BORDER     = new Color(134, 239, 172);
    static final Color L_SIDEBAR    = new Color(240, 253, 244);
    static final Color L_SEP        = new Color(134, 239, 172);
    static final Color L_ROW_ALT    = new Color(245, 253, 249);

    static final Color D_BG_MAIN    = new Color(18, 24, 20);
    static final Color D_BG_CARD    = new Color(28, 38, 32);
    static final Color D_BG_INPUT   = new Color(22, 34, 28);
    static final Color D_ACCENT     = new Color(52, 211, 153);
    static final Color D_ACCENT_HOV = new Color(16, 185, 129);
    static final Color D_TEXT_MAIN  = new Color(209, 250, 229);
    static final Color D_TEXT_MUTED = new Color(110, 180, 140);
    static final Color D_BORDER     = new Color(52, 100, 72);
    static final Color D_SIDEBAR    = new Color(14, 22, 18);
    static final Color D_SEP        = new Color(52, 100, 72);
    static final Color D_ROW_ALT    = new Color(24, 36, 28);

    static Color bgMain()   { return isDark ? D_BG_MAIN    : L_BG_MAIN;   }
    static Color bgCard()   { return isDark ? D_BG_CARD    : L_BG_CARD;   }
    static Color bgInput()  { return isDark ? D_BG_INPUT   : L_BG_INPUT;  }
    static Color accent()   { return isDark ? D_ACCENT     : L_ACCENT;    }
    static Color accentH()  { return isDark ? D_ACCENT_HOV : L_ACCENT_HOV;}
    static Color textMain() { return isDark ? D_TEXT_MAIN  : L_TEXT_MAIN; }
    static Color textMuted(){ return isDark ? D_TEXT_MUTED : L_TEXT_MUTED;}
    static Color border()   { return isDark ? D_BORDER     : L_BORDER;    }
    static Color sidebar()  { return isDark ? D_SIDEBAR    : L_SIDEBAR;   }
    static Color sep()      { return isDark ? D_SEP        : L_SEP;       }
    static Color rowAlt()   { return isDark ? D_ROW_ALT    : L_ROW_ALT;   }
}

// ================== THEME ==================
class Theme {
    static final Color BG_DARK      = new Color(235, 245, 240);
    static final Color BG_CARD      = new Color(255, 255, 255);
    static final Color BG_INPUT     = new Color(245, 250, 248);
    static final Color ACCENT       = new Color(72, 187, 120);
    static final Color ACCENT_HOVER = new Color(52, 160, 100);
    static final Color SUCCESS      = new Color(34, 197, 94);
    static final Color DANGER       = new Color(251, 113, 133);
    static final Color WARNING      = new Color(251, 146, 60);
    static final Color TEXT_MAIN    = new Color(30, 58, 46);
    static final Color TEXT_MUTED   = new Color(107, 142, 122);
    static final Color BORDER       = new Color(187, 225, 205);
    static final Color TABLE_ALT    = new Color(245, 253, 249);
    static final Color PINK_SOFT    = new Color(252, 231, 243);
    static final Color LAVENDER     = new Color(237, 233, 254);
    static final Color YELLOW_SOFT  = new Color(254, 249, 195);
    static final Color MINT_SOFT    = new Color(209, 250, 229);
    static final Color SIDEBAR_BG   = new Color(240, 253, 244);
    static final Color HEADER_GRAD1 = new Color(134, 239, 172);
    static final Color HEADER_GRAD2 = new Color(110, 231, 183);

    static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 22);
    static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 14);
    static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
}

// ================== STYLED BUTTON ==================
class SBtn extends JButton {
    private Color bg, hov;
    private boolean over = false;

    SBtn(String t, Color bg, Color hov) {
        super(t); this.bg = bg; this.hov = hov;
        setForeground(new Color(255,255,255)); setFont(Theme.FONT_HEADING);
        setFocusPainted(false); setBorderPainted(false);
        setContentAreaFilled(false); setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { over = true;  repaint(); }
            public void mouseExited (MouseEvent e) { over = false; repaint(); }
        });
    }
    SBtn(String t) { this(t, Theme.ACCENT, Theme.ACCENT_HOVER); }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(over ? hov : bg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        super.paintComponent(g2); g2.dispose();
    }
    public Insets getInsets() { return new Insets(8, 18, 8, 18); }
}

// ================== STYLED TEXTFIELD ==================
class SField extends JTextField {
    SField(int c) {
        super(c);
        setBackground(new Color(240, 253, 244)); setForeground(new Color(20, 83, 45));
        setCaretColor(new Color(34, 197, 94)); setFont(Theme.FONT_BODY);
        setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(134, 239, 172), 1, true), new EmptyBorder(6, 10, 6, 10)));
    }
}

// ================== STYLED PASSWORD FIELD ==================
class SPass extends JPasswordField {
    SPass(int c) {
        super(c);
        setBackground(new Color(240, 253, 244)); setForeground(new Color(20, 83, 45));
        setCaretColor(new Color(34, 197, 94)); setFont(Theme.FONT_BODY);
        setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(134, 239, 172), 1, true), new EmptyBorder(6, 10, 6, 10)));
    }
}

// ================== STYLED TABLE ==================
class STable extends JTable {
    STable(DefaultTableModel m) {
        super(m);
        setBackground(Color.WHITE); setForeground(new Color(30, 58, 46));
        setFont(Theme.FONT_BODY); setRowHeight(32);
        setGridColor(new Color(187, 225, 205)); setSelectionBackground(new Color(134, 239, 172));
        setSelectionForeground(new Color(20, 83, 45)); setShowVerticalLines(false);
        getTableHeader().setBackground(new Color(209, 250, 229));
        getTableHeader().setForeground(new Color(20, 83, 45));
        getTableHeader().setFont(Theme.FONT_HEADING);
        getTableHeader().setBorder(new MatteBorder(0, 0, 2, 0, new Color(134, 239, 172)));
        setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBackground(sel ? new Color(134, 239, 172) : (r % 2 == 0 ? Color.WHITE : new Color(245, 253, 249)));
                setForeground(sel ? new Color(20, 83, 45) : new Color(30, 58, 46));
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return this;
            }
        });
    }
}

// ================== MAIN GUI CLASS ==================
public class GUISwing extends JFrame {

    CardLayout cardLayout;
    JPanel     mainPanel;

    public GUISwing() {
        setTitle("ShopEasy — Online Shopping System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 740);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(245, 255, 250));

        cardLayout = new CardLayout();
        mainPanel  = new JPanel(cardLayout);
        mainPanel.setBackground(new Color(245, 255, 250));

        mainPanel.add(buildHomeScreen(),          "HOME");
        mainPanel.add(buildCustomerLoginScreen(), "CUST_LOGIN");
        mainPanel.add(buildRegisterScreen(),      "REGISTER");
        mainPanel.add(buildAdminLoginScreen(),    "ADMIN_LOGIN");

        add(mainPanel);
        cardLayout.show(mainPanel, "HOME");
        setVisible(true);
    }

    // ===================== HOME SCREEN =====================
    JPanel buildHomeScreen() {
        JPanel p = new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (DarkMode.isDark) {
                    g2.setPaint(new GradientPaint(0, 0, new Color(14, 24, 18), getWidth(), getHeight(), new Color(10, 20, 30)));
                } else {
                    g2.setPaint(new GradientPaint(0, 0, new Color(209, 250, 229), getWidth(), getHeight(), new Color(252, 231, 243)));
                }
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        p.setOpaque(true);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        topBar.setOpaque(false);
        SBtn toggleBtn = new SBtn(DarkMode.isDark ? "☀ Light Mode" : "🌙 Dark Mode",
                new Color(50, 60, 80), new Color(70, 85, 110));
        toggleBtn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        topBar.add(toggleBtn);

        JPanel titleCard = new JPanel() {
            protected void paintComponent(Graphics g2d) {
                super.paintComponent(g2d);
                Graphics2D g2 = (Graphics2D) g2d.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (DarkMode.isDark) {
                    g2.setPaint(new GradientPaint(0, 0, new Color(20, 60, 40), getWidth(), getHeight(), new Color(10, 40, 30)));
                } else {
                    g2.setPaint(new GradientPaint(0, 0, new Color(134, 239, 172), getWidth(), getHeight(), new Color(167, 243, 208)));
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.dispose();
            }
        };
        titleCard.setOpaque(false);
        titleCard.setLayout(new BoxLayout(titleCard, BoxLayout.Y_AXIS));
        titleCard.setBorder(new EmptyBorder(28, 48, 28, 48));
        titleCard.setPreferredSize(new Dimension(360, 160));

        JLabel icon  = new JLabel("\uD83D\uDECD\uFE0F"); icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52)); icon.setAlignmentX(CENTER_ALIGNMENT);
        JLabel title = new JLabel("ShopEasy"); title.setFont(new Font("Segoe UI", Font.BOLD, 46));
        title.setForeground(DarkMode.isDark ? new Color(52, 211, 153) : new Color(20, 83, 45)); title.setAlignmentX(CENTER_ALIGNMENT);
        JLabel sub = new JLabel("Your joyful shopping destination ✨"); sub.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        sub.setForeground(DarkMode.isDark ? new Color(110, 200, 150) : new Color(6, 95, 70)); sub.setAlignmentX(CENTER_ALIGNMENT);
        titleCard.add(icon); titleCard.add(Box.createVerticalStrut(4)); titleCard.add(title); titleCard.add(Box.createVerticalStrut(4)); titleCard.add(sub);

        JPanel cardsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        cardsRow.setOpaque(false);
        Color custBg   = DarkMode.isDark ? new Color(50, 20, 30)  : new Color(252, 231, 243);
        Color custTxt  = DarkMode.isDark ? new Color(255, 130, 170): new Color(190, 24, 93);
        Color regBg    = DarkMode.isDark ? new Color(40, 35, 10)   : new Color(254, 249, 195);
        Color regTxt   = DarkMode.isDark ? new Color(250, 200, 80) : new Color(133, 77, 14);
        Color adminBg  = DarkMode.isDark ? new Color(30, 20, 50)   : new Color(237, 233, 254);
        Color adminTxt = DarkMode.isDark ? new Color(180, 150, 255): new Color(91, 33, 182);

        JPanel custCard  = makeHomeCard("\uD83D\uDC69\u200D\uD83D\uDCBB", "Customer Login",  "Shop your favourites", custBg,  custTxt);
        JPanel regCard   = makeHomeCard("\u270D\uFE0F",                    "New Customer",    "Register for free!",   regBg,   regTxt);
        JPanel adminCard = makeHomeCard("\u2699\uFE0F",                    "Admin Panel",     "Manage your store",    adminBg, adminTxt);

        custCard.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        custCard.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { cardLayout.show(mainPanel, "CUST_LOGIN"); }
            public void mouseEntered(MouseEvent e) { custCard.setBorder(BorderFactory.createCompoundBorder(new LineBorder(custTxt,2,true),new EmptyBorder(20,20,20,20))); }
            public void mouseExited (MouseEvent e) { custCard.setBorder(BorderFactory.createCompoundBorder(new LineBorder(custBg.darker(),1,true),new EmptyBorder(20,20,20,20))); }
        });
        regCard.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        regCard.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { cardLayout.show(mainPanel, "REGISTER"); }
            public void mouseEntered(MouseEvent e) { regCard.setBorder(BorderFactory.createCompoundBorder(new LineBorder(regTxt,2,true),new EmptyBorder(20,20,20,20))); }
            public void mouseExited (MouseEvent e) { regCard.setBorder(BorderFactory.createCompoundBorder(new LineBorder(regBg.darker(),1,true),new EmptyBorder(20,20,20,20))); }
        });
        adminCard.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        adminCard.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { cardLayout.show(mainPanel, "ADMIN_LOGIN"); }
            public void mouseEntered(MouseEvent e) { adminCard.setBorder(BorderFactory.createCompoundBorder(new LineBorder(adminTxt,2,true),new EmptyBorder(20,20,20,20))); }
            public void mouseExited (MouseEvent e) { adminCard.setBorder(BorderFactory.createCompoundBorder(new LineBorder(adminBg.darker(),1,true),new EmptyBorder(20,20,20,20))); }
        });
        cardsRow.add(custCard); cardsRow.add(regCard); cardsRow.add(adminCard);

        JLabel footer = new JLabel("© 2025 ShopEasy • Fresh • Fun • Affordable");
        footer.setFont(Theme.FONT_SMALL);
        footer.setForeground(DarkMode.isDark ? new Color(80, 160, 120) : new Color(6, 95, 70));

        p.setLayout(new BorderLayout());
        JPanel center = new JPanel(new GridBagLayout()); center.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(10, 10, 10, 10); gc.gridx = 0; gc.gridy = 0;
        center.add(titleCard, gc); gc.gridy++;
        gc.insets = new Insets(20, 10, 10, 10); center.add(cardsRow, gc); gc.gridy++;
        gc.insets = new Insets(16, 10, 4, 10);  center.add(footer, gc);

        toggleBtn.addActionListener(e -> {
            DarkMode.isDark = !DarkMode.isDark;
            mainPanel.removeAll();
            mainPanel.add(buildHomeScreen(),          "HOME");
            mainPanel.add(buildCustomerLoginScreen(), "CUST_LOGIN");
            mainPanel.add(buildRegisterScreen(),      "REGISTER");
            mainPanel.add(buildAdminLoginScreen(),    "ADMIN_LOGIN");
            mainPanel.revalidate(); mainPanel.repaint();
            cardLayout.show(mainPanel, "HOME");
        });

        p.add(topBar, BorderLayout.NORTH);
        p.add(center, BorderLayout.CENTER);
        return p;
    }

    JPanel makeHomeCard(String emoji, String title, String subtitle, Color bg, Color textColor) {
        JPanel card = new JPanel(); card.setBackground(bg);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(bg.darker(), 1, true), new EmptyBorder(20, 20, 20, 20)));
        card.setPreferredSize(new Dimension(160, 160));
        JLabel ico = new JLabel(emoji, SwingConstants.CENTER); ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36)); ico.setAlignmentX(CENTER_ALIGNMENT);
        JLabel ttl = new JLabel(title, SwingConstants.CENTER); ttl.setFont(new Font("Segoe UI", Font.BOLD, 13)); ttl.setForeground(textColor); ttl.setAlignmentX(CENTER_ALIGNMENT);
        JLabel sub = new JLabel(subtitle, SwingConstants.CENTER); sub.setFont(Theme.FONT_SMALL); sub.setForeground(textColor); sub.setAlignmentX(CENTER_ALIGNMENT);
        card.add(ico); card.add(Box.createVerticalStrut(8)); card.add(ttl); card.add(Box.createVerticalStrut(4)); card.add(sub);
        return card;
    }

    // ===================== REGISTER SCREEN =====================
    JPanel buildRegisterScreen() {
        JPanel outer = new JPanel(new GridBagLayout()); outer.setBackground(DarkMode.bgMain());
        JPanel card  = new JPanel(); card.setBackground(DarkMode.bgCard());
        card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(DarkMode.border(), 2, true), new EmptyBorder(28, 44, 28, 44)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Create Account"); title.setFont(Theme.FONT_TITLE); title.setForeground(DarkMode.textMain()); title.setAlignmentX(CENTER_ALIGNMENT);
        JLabel sub   = new JLabel("Customer Registration Form"); sub.setFont(Theme.FONT_BODY); sub.setForeground(DarkMode.textMuted()); sub.setAlignmentX(CENTER_ALIGNMENT);
        JPanel row1 = rowPanel();
        SField nameF  = new SField(14); nameF.setPreferredSize(new Dimension(195, 34));
        SField emailF = new SField(14); emailF.setPreferredSize(new Dimension(195, 34));
        row1.add(vBox("Full Name", nameF)); row1.add(Box.createHorizontalStrut(12)); row1.add(vBox("Email", emailF));
        JPanel row2 = rowPanel();
        SField mobileF = new SField(12); mobileF.setPreferredSize(new Dimension(195, 34));
        SField pinF    = new SField(8);  pinF.setPreferredSize(new Dimension(195, 34));
        row2.add(vBox("Mobile", mobileF)); row2.add(Box.createHorizontalStrut(12)); row2.add(vBox("Pin Code", pinF));
        JTextArea addrArea = new JTextArea(3, 30);
        addrArea.setBackground(DarkMode.bgInput()); addrArea.setForeground(DarkMode.textMain());
        addrArea.setCaretColor(DarkMode.textMain()); addrArea.setFont(Theme.FONT_BODY);
        addrArea.setLineWrap(true); addrArea.setWrapStyleWord(true);
        JScrollPane addrS = new JScrollPane(addrArea);
        addrS.setBorder(new LineBorder(DarkMode.border(), 1, true));
        addrS.setMaximumSize(new Dimension(420, 70)); addrS.setAlignmentX(CENTER_ALIGNMENT);
        JPanel row3 = rowPanel();
        SField userF = new SField(28); userF.setPreferredSize(new Dimension(420, 34));
        row3.add(vBox("Username", userF));
        JPanel row4 = rowPanel();
        SPass passF    = new SPass(14); passF.setPreferredSize(new Dimension(195, 34));
        SPass confirmF = new SPass(14); confirmF.setPreferredSize(new Dimension(195, 34));
        row4.add(vBox("Password", passF)); row4.add(Box.createHorizontalStrut(12)); row4.add(vBox("Confirm Password", confirmF));
        JLabel errLbl = new JLabel(" "); errLbl.setFont(Theme.FONT_SMALL); errLbl.setAlignmentX(CENTER_ALIGNMENT);
        SBtn regBtn  = new SBtn("Register Now", new Color(34, 197, 94), new Color(22, 163, 74));
        regBtn.setAlignmentX(CENTER_ALIGNMENT); regBtn.setMaximumSize(new Dimension(420, 40));
        SBtn backBtn = new SBtn("← Back to Home", new Color(134, 239, 172), new Color(110, 231, 183));
        backBtn.setAlignmentX(CENTER_ALIGNMENT);
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "HOME"));
        regBtn.addActionListener(e -> {
            String name=nameF.getText().trim(), email=emailF.getText().trim(), mobile=mobileF.getText().trim();
            String pin=pinF.getText().trim(), address=addrArea.getText().trim(), user=userF.getText().trim();
            String pass=new String(passF.getPassword()).trim(), confirm=new String(confirmF.getPassword()).trim();
            if (name.isEmpty() || user.isEmpty() || pass.isEmpty()) { errLbl.setForeground(Theme.DANGER); errLbl.setText("✗ Please fill all required fields."); return; }
            if (!pass.equals(confirm)) { errLbl.setForeground(Theme.DANGER); errLbl.setText("✗ Passwords do not match!"); return; }
            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement chk = con.prepareStatement("SELECT customer_id FROM customers WHERE username=?");
                chk.setString(1, user); ResultSet cr = chk.executeQuery();
                if (cr.next()) { errLbl.setForeground(Theme.DANGER); errLbl.setText("✗ Username already taken."); return; }
                PreparedStatement ps = con.prepareStatement("INSERT INTO customers(name,email,mobile,address,pincode,username,password) VALUES(?,?,?,?,?,?,?)");
                ps.setString(1,name); ps.setString(2,email); ps.setString(3,mobile); ps.setString(4,address); ps.setString(5,pin); ps.setString(6,user); ps.setString(7,pass);
                ps.executeUpdate();
                errLbl.setForeground(Theme.SUCCESS); errLbl.setText("✓ Registration successful! You can now login.");
                nameF.setText(""); emailF.setText(""); mobileF.setText(""); pinF.setText(""); addrArea.setText(""); userF.setText(""); passF.setText(""); confirmF.setText("");
            } catch (Exception ex) { errLbl.setForeground(Theme.DANGER); errLbl.setText("✗ " + ex.getMessage()); }
        });
        card.add(title); card.add(Box.createVerticalStrut(4)); card.add(sub); card.add(Box.createVerticalStrut(18));
        card.add(row1); card.add(Box.createVerticalStrut(8)); card.add(row2); card.add(Box.createVerticalStrut(8));
        card.add(makeLbl("Address")); card.add(Box.createVerticalStrut(4)); card.add(addrS); card.add(Box.createVerticalStrut(8));
        card.add(row3); card.add(Box.createVerticalStrut(8)); card.add(row4); card.add(Box.createVerticalStrut(14));
        card.add(regBtn); card.add(Box.createVerticalStrut(8)); card.add(errLbl); card.add(Box.createVerticalStrut(10)); card.add(backBtn);
        outer.add(card);
        return outer;
    }

    JPanel rowPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setBackground(DarkMode.bgCard()); p.setAlignmentX(CENTER_ALIGNMENT);
        p.setMaximumSize(new Dimension(440, 65)); return p;
    }

    JPanel vBox(String lbl, JComponent field) {
        JPanel p = new JPanel(); p.setBackground(DarkMode.bgCard());
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = makeLbl(lbl); l.setAlignmentX(LEFT_ALIGNMENT);
        field.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(3)); p.add(field); return p;
    }

    // ===================== CUSTOMER LOGIN =====================
    JPanel buildCustomerLoginScreen() {
        JPanel outer = new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                if (DarkMode.isDark) g2.setPaint(new GradientPaint(0,0,new Color(14,24,18),getWidth(),getHeight(),new Color(20,14,28)));
                else g2.setPaint(new GradientPaint(0,0,new Color(209,250,229),getWidth(),getHeight(),new Color(252,231,243)));
                g2.fillRect(0,0,getWidth(),getHeight()); g2.dispose();
            }
        };
        outer.setOpaque(true);
        JPanel card = new JPanel(); card.setBackground(DarkMode.bgCard());
        card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(DarkMode.border(),2,true),new EmptyBorder(40,50,40,50)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("\uD83D\uDECD\uFE0F ShopEasy"); title.setFont(new Font("Segoe UI",Font.BOLD,28)); title.setForeground(DarkMode.textMain()); title.setAlignmentX(CENTER_ALIGNMENT);
        JLabel title2 = new JLabel("Customer Login"); title2.setFont(Theme.FONT_TITLE); title2.setForeground(DarkMode.accent()); title2.setAlignmentX(CENTER_ALIGNMENT);
        JLabel sub = new JLabel("Welcome back! Sign in to continue shopping"); sub.setFont(Theme.FONT_BODY); sub.setForeground(DarkMode.textMuted()); sub.setAlignmentX(CENTER_ALIGNMENT);
        SField userF = new SField(22); userF.setMaximumSize(new Dimension(320, 38));
        SPass  passF = new SPass(22);  passF.setMaximumSize(new Dimension(320, 38));
        SBtn loginBtn = new SBtn("Sign In →"); loginBtn.setAlignmentX(CENTER_ALIGNMENT); loginBtn.setMaximumSize(new Dimension(320, 40));
        JLabel errLbl = new JLabel(" "); errLbl.setForeground(Theme.DANGER); errLbl.setFont(Theme.FONT_SMALL); errLbl.setAlignmentX(CENTER_ALIGNMENT);
        JLabel regLink = new JLabel("<html><u>New customer? Register here 🌱</u></html>");
        regLink.setForeground(DarkMode.accent()); regLink.setFont(Theme.FONT_SMALL); regLink.setAlignmentX(CENTER_ALIGNMENT);
        regLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        regLink.addMouseListener(new MouseAdapter() { public void mouseClicked(MouseEvent e) { cardLayout.show(mainPanel, "REGISTER"); } });
        SBtn backBtn = new SBtn("← Back", new Color(134,239,172), new Color(110,231,183));
        backBtn.setAlignmentX(CENTER_ALIGNMENT);
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "HOME"));
        loginBtn.addActionListener(e -> {
            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement("SELECT customer_id,name FROM customers WHERE TRIM(username)=? AND TRIM(password)=?");
                ps.setString(1,userF.getText().trim()); ps.setString(2,new String(passF.getPassword()).trim());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    int cid = rs.getInt("customer_id"); String cname = rs.getString("name");
                    SessionManager.loginCustomer(cid);
                    JPanel dash = buildCustomerDashboard(cid, cname);
                    mainPanel.add(dash, "CUST_DASH_" + cid);
                    cardLayout.show(mainPanel, "CUST_DASH_" + cid);
                    userF.setText(""); passF.setText(""); errLbl.setText(" ");
                } else { errLbl.setForeground(Theme.DANGER); errLbl.setText("✗ Invalid username or password."); }
            } catch (Exception ex) { errLbl.setForeground(Theme.DANGER); errLbl.setText("✗ DB Error: " + ex.getMessage()); }
        });
        card.add(title); card.add(Box.createVerticalStrut(2)); card.add(title2); card.add(Box.createVerticalStrut(4)); card.add(sub); card.add(Box.createVerticalStrut(28));
        card.add(makeLbl("Username")); card.add(Box.createVerticalStrut(4)); card.add(userF); card.add(Box.createVerticalStrut(14));
        card.add(makeLbl("Password")); card.add(Box.createVerticalStrut(4)); card.add(passF); card.add(Box.createVerticalStrut(20));
        card.add(loginBtn); card.add(Box.createVerticalStrut(8)); card.add(errLbl); card.add(Box.createVerticalStrut(10));
        card.add(regLink); card.add(Box.createVerticalStrut(14)); card.add(backBtn);
        outer.add(card);
        return outer;
    }

    // ===================== ADMIN LOGIN =====================
    JPanel buildAdminLoginScreen() {
        JPanel outer = new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                if (DarkMode.isDark) g2.setPaint(new GradientPaint(0,0,new Color(18,14,30),getWidth(),getHeight(),new Color(28,24,10)));
                else g2.setPaint(new GradientPaint(0,0,new Color(237,233,254),getWidth(),getHeight(),new Color(254,249,195)));
                g2.fillRect(0,0,getWidth(),getHeight()); g2.dispose();
            }
        };
        outer.setOpaque(true);
        JPanel card = new JPanel(); card.setBackground(DarkMode.bgCard());
        card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(196,181,253),2,true),new EmptyBorder(40,50,40,50)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("⚙ Admin Login"); title.setFont(Theme.FONT_TITLE); title.setForeground(new Color(91,33,182)); title.setAlignmentX(CENTER_ALIGNMENT);
        JLabel sub   = new JLabel("Administrator access only"); sub.setFont(Theme.FONT_BODY); sub.setForeground(new Color(109,40,217)); sub.setAlignmentX(CENTER_ALIGNMENT);
        SField userF = new SField(22); userF.setMaximumSize(new Dimension(320, 38));
        SPass  passF = new SPass(22);  passF.setMaximumSize(new Dimension(320, 38));
        SBtn loginBtn = new SBtn("Access Dashboard →", new Color(124,58,237), new Color(109,40,217));
        loginBtn.setAlignmentX(CENTER_ALIGNMENT); loginBtn.setMaximumSize(new Dimension(320, 40));
        JLabel errLbl = new JLabel(" "); errLbl.setForeground(Theme.DANGER); errLbl.setFont(Theme.FONT_SMALL); errLbl.setAlignmentX(CENTER_ALIGNMENT);
        SBtn backBtn = new SBtn("← Back", new Color(196,181,253), new Color(167,139,250));
        backBtn.setAlignmentX(CENTER_ALIGNMENT);
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "HOME"));
        loginBtn.addActionListener(e -> {
            String eu=userF.getText().trim(), ep=new String(passF.getPassword()).trim();
            if (eu.isEmpty()||ep.isEmpty()) { errLbl.setForeground(Theme.DANGER); errLbl.setText("✗ Please enter username and password."); return; }
            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement("SELECT * FROM admin WHERE TRIM(username)=? AND TRIM(password)=?");
                ps.setString(1,eu); ps.setString(2,ep); ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    JPanel dash = buildAdminDashboard();
                    mainPanel.add(dash, "ADMIN_DASH"); cardLayout.show(mainPanel, "ADMIN_DASH");
                    userF.setText(""); passF.setText(""); errLbl.setText(" ");
                } else { errLbl.setForeground(Theme.DANGER); errLbl.setText("✗ Wrong credentials."); }
            } catch (Exception ex) { errLbl.setForeground(Theme.DANGER); errLbl.setText("✗ DB Error: " + ex.getMessage()); }
        });
        card.add(title); card.add(Box.createVerticalStrut(4)); card.add(sub); card.add(Box.createVerticalStrut(28));
        card.add(makeLbl("Admin Username")); card.add(Box.createVerticalStrut(4)); card.add(userF); card.add(Box.createVerticalStrut(14));
        card.add(makeLbl("Password")); card.add(Box.createVerticalStrut(4)); card.add(passF); card.add(Box.createVerticalStrut(20));
        card.add(loginBtn); card.add(Box.createVerticalStrut(8)); card.add(errLbl); card.add(Box.createVerticalStrut(14)); card.add(backBtn);
        outer.add(card);
        return outer;
    }

    // ===================== CUSTOMER DASHBOARD =====================
    JPanel buildCustomerDashboard(int cid, String cname) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(DarkMode.bgMain());

        JPanel sidebar = new JPanel();
        sidebar.setBackground(DarkMode.sidebar());
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(new MatteBorder(0, 0, 0, 2, DarkMode.sep()));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logoLbl = new JLabel("\uD83D\uDECD\uFE0F ShopEasy");
        logoLbl.setFont(new Font("Segoe UI", Font.BOLD, 18)); logoLbl.setForeground(DarkMode.textMain());
        logoLbl.setBorder(new EmptyBorder(24, 20, 4, 20)); logoLbl.setAlignmentX(LEFT_ALIGNMENT);
        JLabel userLbl = new JLabel("👤 " + cname);
        userLbl.setFont(Theme.FONT_SMALL); userLbl.setForeground(DarkMode.accent());
        userLbl.setBorder(new EmptyBorder(0, 20, 16, 20)); userLbl.setAlignmentX(LEFT_ALIGNMENT);

        CardLayout dc = new CardLayout();
        JPanel content = new JPanel(dc);
        content.setBackground(DarkMode.bgMain());

        content.add(buildCustProducts(cid),  "PRODUCTS");
        content.add(buildCustCart(cid),      "CART");
        content.add(buildCustOrders(cid),    "ORDERS");
        content.add(buildCouponsView(),      "COUPONS");
        content.add(buildWishlist(cid),      "WISHLIST");
        content.add(buildCustProfile(cid),   "PROFILE");
        content.add(buildAddressPanel(cid),  "ADDRESS");  // NEW: address panel
        content.add(buildFeedbackPanel(cid), "FEEDBACK");

        String[][] nav = {
            {"\uD83C\uDFEA", "Browse Products",  "PRODUCTS"},
            {"\uD83D\uDED2", "My Cart",          "CART"},
            {"\uD83D\uDC96", "My Wishlist",      "WISHLIST"},
            {"\uD83D\uDCE6", "My Orders",        "ORDERS"},
            {"\uD83C\uDFF7\uFE0F", "Coupons",    "COUPONS"},
            {"\uD83D\uDC64", "My Profile",       "PROFILE"},
            {"\uD83C\uDFE0", "My Address",       "ADDRESS"},  // NEW nav button
            {"\uD83D\uDCE9", "Feedback",         "FEEDBACK"},
        };

        SBtn dmToggle = new SBtn(DarkMode.isDark ? "☀ Light Mode" : "🌙 Dark Mode",
                new Color(50, 60, 80), new Color(70, 85, 110));
        dmToggle.setFont(new Font("Segoe UI Emoji", Font.BOLD, 11));
        dmToggle.setAlignmentX(LEFT_ALIGNMENT); dmToggle.setMaximumSize(new Dimension(195, 34));
        dmToggle.addActionListener(e -> {
            DarkMode.isDark = !DarkMode.isDark;
            mainPanel.removeAll();
            mainPanel.add(buildHomeScreen(),          "HOME");
            mainPanel.add(buildCustomerLoginScreen(), "CUST_LOGIN");
            mainPanel.add(buildRegisterScreen(),      "REGISTER");
            mainPanel.add(buildAdminLoginScreen(),    "ADMIN_LOGIN");
            JPanel newDash = buildCustomerDashboard(cid, cname);
            mainPanel.add(newDash, "CUST_DASH_" + cid);
            mainPanel.revalidate(); mainPanel.repaint();
            cardLayout.show(mainPanel, "CUST_DASH_" + cid);
        });

        sidebar.add(logoLbl); sidebar.add(userLbl);
        sidebar.add(makeSep()); sidebar.add(Box.createVerticalStrut(8));
        for (String[] n : nav) {
            JButton btn = makeSidebarBtn(n[0] + "  " + n[1]);
            btn.addActionListener(e -> {
                if (n[2].equals("CART"))     content.add(buildCustCart(cid),      "CART");
                if (n[2].equals("ORDERS"))   content.add(buildCustOrders(cid),    "ORDERS");
                if (n[2].equals("PROFILE"))  content.add(buildCustProfile(cid),   "PROFILE");
                if (n[2].equals("WISHLIST")) content.add(buildWishlist(cid),      "WISHLIST");
                if (n[2].equals("ADDRESS"))  content.add(buildAddressPanel(cid),  "ADDRESS");
                dc.show(content, n[2]);
            });
            sidebar.add(btn);
        }
        sidebar.add(Box.createVerticalStrut(10)); sidebar.add(makeSep()); sidebar.add(Box.createVerticalStrut(6));
        JPanel dmRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        dmRow.setBackground(DarkMode.sidebar()); dmRow.setOpaque(true);
        dmRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46)); dmRow.add(dmToggle);
        sidebar.add(dmRow); sidebar.add(Box.createVerticalGlue());
        SBtn logoutBtn = new SBtn("Logout 🚪", new Color(251,113,133), new Color(244,63,94));
        logoutBtn.setAlignmentX(CENTER_ALIGNMENT); logoutBtn.setMaximumSize(new Dimension(185, 36));
        logoutBtn.addActionListener(e -> { SessionManager.logoutCustomer(cid); cardLayout.show(mainPanel, "HOME"); });
        sidebar.add(logoutBtn); sidebar.add(Box.createVerticalStrut(20));
        root.add(sidebar, BorderLayout.WEST);
        root.add(content, BorderLayout.CENTER);
        return root;
    }

    // =====================================================================
    // ADDRESS PANEL — Full address management dashboard
    // ─ Top: gradient display card showing saved address with type badge
    // ─ Middle: address type selector (Home / Work / Other)
    // ─ Bottom: full edit form with Name, Mobile, Street, City, State, Pin
    // ─ Save updates DB; display card refreshes live
    // =====================================================================
    JPanel buildAddressPanel(int cid) {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(DarkMode.bgMain());
        outer.setBorder(new EmptyBorder(20, 28, 20, 28));

        // ── Page heading with subtitle ────────────────────────────────────
        JPanel headingRow = new JPanel(new BorderLayout());
        headingRow.setBackground(DarkMode.bgMain());
        JLabel heading = makeHeading("🏠  My Delivery Address");
        JLabel headSub = new JLabel("Manage the address used for all your orders");
        headSub.setFont(Theme.FONT_SMALL); headSub.setForeground(DarkMode.textMuted());
        headSub.setBorder(new EmptyBorder(0, 2, 12, 0));
        JPanel headTextCol = new JPanel(); headTextCol.setBackground(DarkMode.bgMain());
        headTextCol.setLayout(new BoxLayout(headTextCol, BoxLayout.Y_AXIS));
        headTextCol.add(heading); headTextCol.add(headSub);
        headingRow.add(headTextCol, BorderLayout.WEST);

        // ── Display card — shows saved address read-only with type badge ──
        JPanel displayCard = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c1 = DarkMode.isDark ? new Color(20,40,28) : new Color(225,255,240);
                Color c2 = DarkMode.isDark ? new Color(14,28,20) : new Color(205,245,225);
                g2.setPaint(new GradientPaint(0,0,c1,getWidth(),getHeight(),c2));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
                g2.dispose();
            }
        };
        displayCard.setOpaque(false);
        displayCard.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(DarkMode.accent(), 1, true),
            new EmptyBorder(16, 20, 16, 20)));
        displayCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));

        JPanel dispLeft  = new JPanel(); dispLeft.setOpaque(false); dispLeft.setLayout(new BoxLayout(dispLeft, BoxLayout.Y_AXIS));
        JPanel dispRight = new JPanel(); dispRight.setOpaque(false); dispRight.setLayout(new BoxLayout(dispRight, BoxLayout.Y_AXIS));

        // Badge label (Home/Work/Other) — top-right of card
        JLabel typeBadge = new JLabel("  🏠 HOME  ");
        typeBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        typeBadge.setForeground(Color.WHITE); typeBadge.setOpaque(true);
        typeBadge.setBackground(DarkMode.accent());
        typeBadge.setBorder(new EmptyBorder(3,6,3,6));
        typeBadge.setAlignmentX(RIGHT_ALIGNMENT);
        dispRight.add(typeBadge);

        JLabel dispHeader = new JLabel("📍  Saved Delivery Address");
        dispHeader.setFont(new Font("Segoe UI", Font.BOLD, 12));
        dispHeader.setForeground(DarkMode.accent()); dispHeader.setAlignmentX(LEFT_ALIGNMENT);
        JLabel dName   = new JLabel("—"); dName.setFont(new Font("Segoe UI",Font.BOLD,15)); dName.setForeground(DarkMode.textMain()); dName.setAlignmentX(LEFT_ALIGNMENT);
        JLabel dMobile = new JLabel("—"); dMobile.setFont(Theme.FONT_BODY); dMobile.setForeground(DarkMode.textMuted()); dMobile.setAlignmentX(LEFT_ALIGNMENT);
        JLabel dAddr   = new JLabel("—"); dAddr.setFont(Theme.FONT_BODY); dAddr.setForeground(DarkMode.textMain()); dAddr.setAlignmentX(LEFT_ALIGNMENT);
        JLabel dCity   = new JLabel(""); dCity.setFont(Theme.FONT_BODY); dCity.setForeground(DarkMode.textMain()); dCity.setAlignmentX(LEFT_ALIGNMENT);
        JLabel dPin    = new JLabel("—"); dPin.setFont(Theme.FONT_SMALL); dPin.setForeground(DarkMode.textMuted()); dPin.setAlignmentX(LEFT_ALIGNMENT);

        dispLeft.add(dispHeader); dispLeft.add(Box.createVerticalStrut(8));
        dispLeft.add(dName);   dispLeft.add(Box.createVerticalStrut(3));
        dispLeft.add(dMobile); dispLeft.add(Box.createVerticalStrut(6));
        dispLeft.add(dAddr);   dispLeft.add(Box.createVerticalStrut(2));
        dispLeft.add(dCity);   dispLeft.add(Box.createVerticalStrut(4));
        dispLeft.add(dPin);

        displayCard.add(dispLeft,  BorderLayout.CENTER);
        displayCard.add(dispRight, BorderLayout.EAST);

        // ── Address type selector row ─────────────────────────────────────
        JPanel typeSection = new JPanel(); typeSection.setBackground(DarkMode.bgMain());
        typeSection.setLayout(new BoxLayout(typeSection, BoxLayout.Y_AXIS));
        typeSection.setBorder(new EmptyBorder(14, 0, 6, 0));
        JLabel typeHeading = new JLabel("Address Type");
        typeHeading.setFont(Theme.FONT_HEADING); typeHeading.setForeground(DarkMode.textMain());
        typeHeading.setAlignmentX(LEFT_ALIGNMENT);
        JLabel typeSubLbl = new JLabel("Choose the type that best describes this address");
        typeSubLbl.setFont(Theme.FONT_SMALL); typeSubLbl.setForeground(DarkMode.textMuted());
        typeSubLbl.setAlignmentX(LEFT_ALIGNMENT);

        JPanel typeBtnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        typeBtnRow.setBackground(DarkMode.bgMain()); typeBtnRow.setAlignmentX(LEFT_ALIGNMENT);
        String[] typeLabels  = {"🏠  Home", "💼  Work", "📦  Other"};
        Color[]  typeColors  = {new Color(34,120,70), new Color(50,80,180), new Color(120,60,20)};
        Color[]  typeColors2 = {new Color(22,90,50),  new Color(35,60,150), new Color(95,45,15)};
        final String[] selectedType = {"HOME"};

        JButton[] typeBtns = new JButton[3];
        for (int i = 0; i < 3; i++) {
            final int fi = i;
            final String tval = new String[]{"HOME","WORK","OTHER"}[i];
            SBtn tb = new SBtn(typeLabels[i], typeColors[i], typeColors2[i]);
            tb.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
            tb.setPreferredSize(new Dimension(110, 36));
            if (i == 0) tb.setBackground(typeColors[i]); // default selected
            tb.addActionListener(ev -> {
                selectedType[0] = tval;
                for (int j = 0; j < 3; j++) typeBtns[j].setBackground(typeColors[j]);
                // darken selected
                typeBtns[fi].setBackground(typeColors2[fi]);
                typeBadge.setText("  " + typeLabels[fi].trim() + "  ");
            });
            typeBtns[i] = tb;
            typeBtnRow.add(tb);
        }
        typeSection.add(typeHeading); typeSection.add(Box.createVerticalStrut(2));
        typeSection.add(typeSubLbl); typeSection.add(Box.createVerticalStrut(6));
        typeSection.add(typeBtnRow);

        // ── Section divider ───────────────────────────────────────────────
        JSeparator divider = new JSeparator();
        divider.setForeground(DarkMode.border());
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        JLabel editHeading = new JLabel("✏️  Edit Address Details");
        editHeading.setFont(Theme.FONT_HEADING); editHeading.setForeground(DarkMode.textMain());
        editHeading.setBorder(new EmptyBorder(14, 0, 4, 0));
        editHeading.setAlignmentX(LEFT_ALIGNMENT);

        // ── Edit form card ────────────────────────────────────────────────
        JPanel editCard = new JPanel();
        editCard.setOpaque(true); editCard.setBackground(DarkMode.bgCard());
        editCard.setLayout(new BoxLayout(editCard, BoxLayout.Y_AXIS));
        editCard.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(DarkMode.border(), 1, true),
            new EmptyBorder(18, 22, 18, 22)));

        // Name + Mobile on same row
        JPanel nameMobRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        nameMobRow.setBackground(DarkMode.bgCard()); nameMobRow.setAlignmentX(LEFT_ALIGNMENT);
        nameMobRow.setMaximumSize(new Dimension(560, 64));
        SField nameF = new SField(18); nameF.setPreferredSize(new Dimension(240, 34));
        SField mobF  = new SField(12); mobF.setPreferredSize(new Dimension(190, 34));
        JPanel nameBox = new JPanel(); nameBox.setBackground(DarkMode.bgCard()); nameBox.setLayout(new BoxLayout(nameBox, BoxLayout.Y_AXIS));
        JPanel mobBox  = new JPanel(); mobBox.setBackground(DarkMode.bgCard());  mobBox.setLayout(new BoxLayout(mobBox,  BoxLayout.Y_AXIS));
        nameBox.add(makeLblLeft("Full Name  *")); nameBox.add(Box.createVerticalStrut(3)); nameBox.add(nameF);
        mobBox.add(makeLblLeft("Mobile Number  *")); mobBox.add(Box.createVerticalStrut(3)); mobBox.add(mobF);
        nameMobRow.add(nameBox); nameMobRow.add(mobBox);

        // Street textarea
        JTextArea streetArea = new JTextArea(3, 42);
        streetArea.setBackground(DarkMode.bgInput()); streetArea.setForeground(DarkMode.textMain());
        streetArea.setCaretColor(DarkMode.textMain()); streetArea.setFont(Theme.FONT_BODY);
        streetArea.setLineWrap(true); streetArea.setWrapStyleWord(true);
        JScrollPane streetScroll = new JScrollPane(streetArea);
        streetScroll.setBorder(new LineBorder(DarkMode.border(), 1, true));
        streetScroll.setMaximumSize(new Dimension(520, 74)); streetScroll.setAlignmentX(LEFT_ALIGNMENT);

        // City + State + Pin on same row
        JPanel cspRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        cspRow.setBackground(DarkMode.bgCard()); cspRow.setAlignmentX(LEFT_ALIGNMENT);
        cspRow.setMaximumSize(new Dimension(560, 64));
        SField cityF  = new SField(10); cityF.setPreferredSize(new Dimension(155, 34));
        SField stateF = new SField(10); stateF.setPreferredSize(new Dimension(155, 34));
        SField pinF   = new SField(7);  pinF.setPreferredSize(new Dimension(118, 34));
        JPanel cBox = new JPanel(); cBox.setBackground(DarkMode.bgCard()); cBox.setLayout(new BoxLayout(cBox, BoxLayout.Y_AXIS));
        JPanel sBox = new JPanel(); sBox.setBackground(DarkMode.bgCard()); sBox.setLayout(new BoxLayout(sBox, BoxLayout.Y_AXIS));
        JPanel pBox = new JPanel(); pBox.setBackground(DarkMode.bgCard()); pBox.setLayout(new BoxLayout(pBox, BoxLayout.Y_AXIS));
        cBox.add(makeLblLeft("City"));       cBox.add(Box.createVerticalStrut(3)); cBox.add(cityF);
        sBox.add(makeLblLeft("State"));      sBox.add(Box.createVerticalStrut(3)); sBox.add(stateF);
        pBox.add(makeLblLeft("Pin Code *")); pBox.add(Box.createVerticalStrut(3)); pBox.add(pinF);
        cspRow.add(cBox); cspRow.add(sBox); cspRow.add(pBox);

        JLabel editMsg = new JLabel(" "); editMsg.setFont(Theme.FONT_SMALL); editMsg.setAlignmentX(LEFT_ALIGNMENT);

        // Button row
        SBtn saveBtn  = new SBtn("💾  Save Address", new Color(34,197,94), new Color(22,163,74));
        SBtn clearBtn = new SBtn("✕  Clear Form",    new Color(80,60,60),  new Color(110,70,70));
        saveBtn.setAlignmentX(LEFT_ALIGNMENT);  saveBtn.setMaximumSize(new Dimension(200, 40));
        clearBtn.setAlignmentX(LEFT_ALIGNMENT); clearBtn.setMaximumSize(new Dimension(140, 40));
        JPanel btnRowEdit = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRowEdit.setBackground(DarkMode.bgCard()); btnRowEdit.setAlignmentX(LEFT_ALIGNMENT);
        btnRowEdit.setMaximumSize(new Dimension(520, 46));
        btnRowEdit.add(saveBtn); btnRowEdit.add(clearBtn);

        // Assemble edit card
        editCard.add(nameMobRow);                                             editCard.add(Box.createVerticalStrut(12));
        editCard.add(makeLblLeft("Street Address / Area  *")); editCard.add(Box.createVerticalStrut(4));
        editCard.add(streetScroll);                             editCard.add(Box.createVerticalStrut(12));
        editCard.add(cspRow);                                   editCard.add(Box.createVerticalStrut(16));
        editCard.add(btnRowEdit);                               editCard.add(Box.createVerticalStrut(6));
        editCard.add(editMsg);

        // ── Load / refresh helper ─────────────────────────────────────────
        Runnable loadAddress = () -> {
            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement("SELECT * FROM customers WHERE customer_id=?");
                ps.setInt(1, cid); ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    String n  = safeCol(rs,"name","—"),   m  = safeCol(rs,"mobile","—");
                    String ad = safeCol(rs,"address","—"), p  = safeCol(rs,"pincode","—");
                    String ct = "", st = "";
                    try { ct = safeCol(rs,"city",""); }  catch (Exception ig) {}
                    try { st = safeCol(rs,"state",""); } catch (Exception ig) {}
                    // Refresh display card
                    dName.setText("👤  " + n);
                    dMobile.setText("📱  " + m);
                    dAddr.setText("<html><div style='width:340px'>🏠  " + ad + "</div></html>");
                    String cs = (!ct.isEmpty() ? ct : "") + (!ct.isEmpty() && !st.isEmpty() ? ", " : "") + (!st.isEmpty() ? st : "");
                    dCity.setText(cs.isEmpty() ? "" : "🌆  " + cs);
                    dPin.setText("📮  PIN: " + p);
                    // Pre-fill form
                    nameF.setText(n.equals("—") ? "" : n);
                    mobF.setText(m.equals("—") ? "" : m);
                    streetArea.setText(ad.equals("—") ? "" : ad);
                    cityF.setText(ct); stateF.setText(st);
                    pinF.setText(p.equals("—") ? "" : p);
                }
            } catch (Exception ex) { dAddr.setText("Could not load: " + ex.getMessage()); }
        };
        loadAddress.run();

        // ── Save button ───────────────────────────────────────────────────
        saveBtn.addActionListener(e -> {
            String n2 = nameF.getText().trim(), m2 = mobF.getText().trim();
            String ad2 = streetArea.getText().trim();
            String ct2 = cityF.getText().trim(), st2 = stateF.getText().trim(), p2 = pinF.getText().trim();
            if (n2.isEmpty()) { editMsg.setForeground(Theme.DANGER); editMsg.setText("✗ Full Name is required."); return; }
            if (ad2.isEmpty()) { editMsg.setForeground(Theme.DANGER); editMsg.setText("✗ Street Address is required."); return; }
            if (p2.isEmpty()) { editMsg.setForeground(Theme.DANGER); editMsg.setText("✗ Pin Code is required."); return; }
            String fullAddr = ad2 + (!ct2.isEmpty() ? ", "+ct2 : "") + (!st2.isEmpty() ? ", "+st2 : "");
            try (Connection con = DBConnection.getConnection()) {
                try {
                    PreparedStatement ps = con.prepareStatement(
                        "UPDATE customers SET name=?,mobile=?,address=?,city=?,state=?,pincode=? WHERE customer_id=?");
                    ps.setString(1,n2); ps.setString(2,m2); ps.setString(3,ad2);
                    ps.setString(4,ct2); ps.setString(5,st2); ps.setString(6,p2); ps.setInt(7,cid);
                    ps.executeUpdate();
                } catch (SQLException sqlEx) {
                    PreparedStatement ps = con.prepareStatement(
                        "UPDATE customers SET name=?,mobile=?,address=?,pincode=? WHERE customer_id=?");
                    ps.setString(1,n2); ps.setString(2,m2); ps.setString(3,fullAddr); ps.setString(4,p2); ps.setInt(5,cid);
                    ps.executeUpdate();
                }
                editMsg.setForeground(Theme.SUCCESS); editMsg.setText("✓ Address saved successfully!");
                loadAddress.run(); displayCard.revalidate(); displayCard.repaint();
            } catch (Exception ex2) { editMsg.setForeground(Theme.DANGER); editMsg.setText("✗ " + ex2.getMessage()); }
        });

        clearBtn.addActionListener(e -> {
            nameF.setText(""); mobF.setText(""); streetArea.setText("");
            cityF.setText(""); stateF.setText(""); pinF.setText(""); editMsg.setText(" ");
        });

        // ── Assemble page body ────────────────────────────────────────────
        JPanel body = new JPanel(); body.setBackground(DarkMode.bgMain());
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(0, 0, 24, 0));
        body.add(displayCard);
        body.add(typeSection);
        body.add(Box.createVerticalStrut(6));
        body.add(divider);
        body.add(editHeading);
        body.add(editCard);

        JScrollPane scrollBody = new JScrollPane(body);
        scrollBody.setBackground(DarkMode.bgMain());
        scrollBody.getViewport().setBackground(DarkMode.bgMain());
        scrollBody.setBorder(BorderFactory.createEmptyBorder());
        scrollBody.getVerticalScrollBar().setUnitIncrement(18);

        outer.add(headingRow, BorderLayout.NORTH);
        outer.add(scrollBody, BorderLayout.CENTER);
        return outer;
    }

    /** Wider row panel used by address edit form */
    JPanel rowPanelFull() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setBackground(DarkMode.bgCard()); p.setAlignmentX(LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(520, 65)); return p;
    }

    JLabel makeLblLeft(String t) {
        JLabel l = new JLabel(t);
        l.setForeground(DarkMode.textMuted()); l.setFont(Theme.FONT_SMALL);
        l.setAlignmentX(LEFT_ALIGNMENT); return l;
    }

    // =====================================================================
    // --- Browse Products ---
    // =====================================================================
    JPanel buildCustProducts(int cid) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(DarkMode.bgMain()); panel.setBorder(new EmptyBorder(20,24,12,24));
        JLabel heading = makeHeading("\uD83C\uDFEA Browse Products");
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT,8,6)); searchBar.setBackground(DarkMode.bgMain());
        SField searchF = new SField(22); searchF.setPreferredSize(new Dimension(240,34));
        SBtn searchBtn  = new SBtn("Search",    new Color(40,55,80),  new Color(55,75,110));
        SBtn clearBtn2  = new SBtn("Clear",     new Color(40,44,68),  new Color(55,60,90));
        SBtn refreshBtn = new SBtn("↺ Refresh", new Color(40,55,70),  new Color(50,70,90));
        JLabel statusMsg = new JLabel(" "); statusMsg.setFont(Theme.FONT_SMALL);
        searchBar.add(makeLbl("Search:")); searchBar.add(searchF); searchBar.add(searchBtn); searchBar.add(clearBtn2); searchBar.add(refreshBtn); searchBar.add(statusMsg);
        String[] cats     = {"All","Men","Women","Electronics","Other"};
        String[] catEmoji = {"\uD83D\uDECD\uFE0F","\uD83D\uDC54","\uD83D\uDC57","\uD83D\uDCF1","\uD83C\uDF81"};
        final String[] activeCat = {"All"};
        JPanel catBar = new JPanel(new FlowLayout(FlowLayout.LEFT,6,4)); catBar.setBackground(DarkMode.bgMain()); catBar.setBorder(new EmptyBorder(2,0,4,0));
        JButton[] catBtns = new JButton[cats.length];
        JPanel gridPanel = new JPanel(new WrapLayout(FlowLayout.LEFT,18,18)); gridPanel.setBackground(DarkMode.bgMain());
        JScrollPane gridScroll = new JScrollPane(gridPanel); gridScroll.getViewport().setBackground(DarkMode.bgMain());
        gridScroll.setBorder(new LineBorder(DarkMode.border(),1,true)); gridScroll.getVerticalScrollBar().setUnitIncrement(20);
        Runnable[] loader = {null};
        loader[0] = () -> {
            gridPanel.removeAll(); String kw=searchF.getText().trim();
            boolean allCat=activeCat[0].equals("All"), hasKw=!kw.isEmpty();
            try (Connection con=DBConnection.getConnection()) {
                PreparedStatement ps;
                if      (allCat&&!hasKw) { ps=con.prepareStatement("SELECT * FROM products ORDER BY category,product_id"); }
                else if (!allCat&&!hasKw){ ps=con.prepareStatement("SELECT * FROM products WHERE category=? ORDER BY product_id"); ps.setString(1,activeCat[0]); }
                else if (allCat&&hasKw)  { ps=con.prepareStatement("SELECT * FROM products WHERE name LIKE ? ORDER BY product_id"); ps.setString(1,"%"+kw+"%"); }
                else                     { ps=con.prepareStatement("SELECT * FROM products WHERE category=? AND name LIKE ? ORDER BY product_id"); ps.setString(1,activeCat[0]); ps.setString(2,"%"+kw+"%"); }
                ResultSet rs=ps.executeQuery();
                while (rs.next()) {
                    String cat=""; try { cat=rs.getString("category"); if(cat==null)cat=""; } catch(Exception ig){}
                    gridPanel.add(buildProductCard(cid,rs.getInt("product_id"),rs.getString("name"),rs.getDouble("price"),rs.getInt("stock"),cat,statusMsg));
                }
            } catch(Exception ex){ statusMsg.setForeground(Theme.DANGER); statusMsg.setText("✗ "+ex.getMessage()); }
            gridPanel.revalidate(); gridPanel.repaint();
        };
        for (int i=0;i<cats.length;i++) {
            final String cat=cats[i]; final int fi=i;
            JButton cb=new JButton(catEmoji[i]+"  "+cat);
            cb.setFont(new Font("Segoe UI Emoji",Font.BOLD,12)); cb.setForeground(DarkMode.textMain());
            cb.setBackground(i==0?DarkMode.accent():DarkMode.bgCard());
            cb.setFocusPainted(false); cb.setBorderPainted(false); cb.setOpaque(true); cb.setPreferredSize(new Dimension(126,36));
            catBtns[i]=cb; catBar.add(cb);
            cb.addActionListener(e -> { activeCat[0]=cat; for(JButton b:catBtns) if(b!=null) b.setBackground(DarkMode.bgCard()); cb.setBackground(DarkMode.accent()); loader[0].run(); });
        }
        searchBtn.addActionListener(e -> loader[0].run());
        clearBtn2.addActionListener(e -> { searchF.setText(""); loader[0].run(); });
        refreshBtn.addActionListener(e -> loader[0].run());
        loader[0].run();
        JPanel topNorth = new JPanel(new BorderLayout()); topNorth.setBackground(DarkMode.bgMain());
        topNorth.add(heading,BorderLayout.NORTH); topNorth.add(searchBar,BorderLayout.CENTER); topNorth.add(catBar,BorderLayout.SOUTH);
        panel.add(topNorth,BorderLayout.NORTH); panel.add(gridScroll,BorderLayout.CENTER);
        return panel;
    }

    JPanel buildProductCard(int cid, int pid, String name, double price, int stock, String category, JLabel statusMsg) {
        JPanel card = new JPanel(new BorderLayout()); card.setBackground(DarkMode.bgCard());
        card.setPreferredSize(new Dimension(230,430)); card.setMaximumSize(new Dimension(230,430));
        card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(DarkMode.border(),1,true),new EmptyBorder(0,0,0,0)));
        JPanel imgPanel = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                if(DarkMode.isDark) g2.setPaint(new GradientPaint(0,0,new Color(20,40,30),0,getHeight(),new Color(15,30,22)));
                else g2.setPaint(new GradientPaint(0,0,new Color(209,250,229),0,getHeight(),new Color(167,243,208)));
                g2.fillRect(0,0,getWidth(),getHeight()); g2.dispose(); super.paintComponent(g);
            }
        };
        imgPanel.setOpaque(false); imgPanel.setPreferredSize(new Dimension(230,150));
        ImageIcon icon = null;
        for (String ext : new String[]{"jpg","jpeg","png","gif"}) {
            java.io.File f=new java.io.File("images/"+pid+"."+ext);
            if(f.exists()){Image sc=new ImageIcon(f.getAbsolutePath()).getImage().getScaledInstance(230,150,Image.SCALE_SMOOTH);icon=new ImageIcon(sc);break;}
        }
        if(icon!=null){ imgPanel.add(new JLabel(icon,SwingConstants.CENTER),BorderLayout.CENTER); }
        else { JPanel ph=new JPanel(new GridBagLayout()); ph.setOpaque(false); JLabel el=new JLabel(getProductEmoji(name)); el.setFont(new Font("Segoe UI Emoji",Font.PLAIN,60)); ph.add(el); imgPanel.add(ph,BorderLayout.CENTER); }
        JLabel stBadge=new JLabel(stock>0?"  ✔ In Stock ("+stock+")  ":"  ✘ Out of Stock  ",SwingConstants.CENTER);
        stBadge.setFont(new Font("Segoe UI",Font.BOLD,11)); stBadge.setForeground(Color.WHITE); stBadge.setOpaque(true);
        stBadge.setBackground(stock>0?new Color(30,110,65):new Color(140,40,40)); stBadge.setPreferredSize(new Dimension(230,26));
        imgPanel.add(stBadge,BorderLayout.SOUTH);
        JPanel info=new JPanel(); info.setBackground(DarkMode.bgCard()); info.setLayout(new BoxLayout(info,BoxLayout.Y_AXIS)); info.setBorder(new EmptyBorder(8,12,10,12));
        JLabel catLbl=new JLabel(" "+(category==null||category.isEmpty()?"General":category)+" ");
        catLbl.setFont(new Font("Segoe UI",Font.BOLD,10)); catLbl.setForeground(Color.WHITE); catLbl.setOpaque(true); catLbl.setBackground(getCategoryColor(category)); catLbl.setAlignmentX(LEFT_ALIGNMENT);
        JLabel idLbl=new JLabel("ID: "+pid); idLbl.setForeground(DarkMode.textMuted()); idLbl.setFont(Theme.FONT_SMALL); idLbl.setAlignmentX(LEFT_ALIGNMENT);
        JLabel nameLbl=new JLabel("<html><div style='width:190px'><b>"+name+"</b></div></html>"); nameLbl.setForeground(DarkMode.textMain()); nameLbl.setFont(new Font("Segoe UI",Font.BOLD,14)); nameLbl.setAlignmentX(LEFT_ALIGNMENT);
        JLabel priceLbl=new JLabel(String.format("₹ %.2f",price)); priceLbl.setForeground(Theme.WARNING); priceLbl.setFont(new Font("Segoe UI",Font.BOLD,18)); priceLbl.setAlignmentX(LEFT_ALIGNMENT);
        JPanel qtyRow=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0)); qtyRow.setBackground(DarkMode.bgCard()); qtyRow.setAlignmentX(LEFT_ALIGNMENT); qtyRow.setMaximumSize(new Dimension(220,36));
        SField qtyF=new SField(3); qtyF.setPreferredSize(new Dimension(48,30)); qtyF.setText("1"); qtyF.setHorizontalAlignment(SwingConstants.CENTER);
        qtyRow.add(makeLbl("Qty:")); qtyRow.add(qtyF);
        JPanel btnRow=new JPanel(new GridLayout(1,2,6,0)); btnRow.setBackground(DarkMode.bgCard()); btnRow.setAlignmentX(LEFT_ALIGNMENT); btnRow.setMaximumSize(new Dimension(220,40));
        SBtn addBtn=stock>0?new SBtn("🛒 Add to Cart",DarkMode.accent(),DarkMode.accentH()):new SBtn("Out of Stock",new Color(55,55,65),new Color(55,55,65));
        addBtn.setFont(new Font("Segoe UI",Font.BOLD,12)); addBtn.setEnabled(stock>0);
        final boolean[] wishlisted={false};
        try(Connection con=DBConnection.getConnection()){ PreparedStatement wp=con.prepareStatement("SELECT 1 FROM wishlist WHERE customer_id=? AND product_id=?"); wp.setInt(1,cid); wp.setInt(2,pid); wishlisted[0]=wp.executeQuery().next(); } catch(Exception ignored){}
        SBtn wishBtn=new SBtn(wishlisted[0]?"♥ Wishlisted":"♡ Wishlist",wishlisted[0]?new Color(160,30,60):new Color(50,50,70),wishlisted[0]?new Color(180,40,70):new Color(70,70,90));
        wishBtn.setFont(new Font("Segoe UI",Font.BOLD,12));
        wishBtn.addActionListener(e -> {
            try(Connection con=DBConnection.getConnection()){
                if(wishlisted[0]){ con.prepareStatement("DELETE FROM wishlist WHERE customer_id="+cid+" AND product_id="+pid).executeUpdate(); wishlisted[0]=false; wishBtn.setText("♡ Wishlist"); wishBtn.setBackground(new Color(50,50,70)); statusMsg.setForeground(DarkMode.textMuted()); statusMsg.setText("Removed from wishlist."); }
                else { con.prepareStatement("INSERT IGNORE INTO wishlist(customer_id,product_id) VALUES("+cid+","+pid+")").executeUpdate(); wishlisted[0]=true; wishBtn.setText("♥ Wishlisted"); wishBtn.setBackground(new Color(160,30,60)); statusMsg.setForeground(Theme.SUCCESS); statusMsg.setText("♥ Added to wishlist!"); }
            } catch(Exception ex){ statusMsg.setForeground(Theme.DANGER); statusMsg.setText("✗ "+ex.getMessage()); }
        });
        addBtn.addActionListener(e -> {
            try {
                int qty=Integer.parseInt(qtyF.getText().trim());
                if(qty<1){ statusMsg.setForeground(Theme.DANGER); statusMsg.setText("✗ Qty must be >= 1"); return; }
                int stk=getStock(pid);
                if(stk<qty){ statusMsg.setForeground(Theme.DANGER); statusMsg.setText("✗ Only "+stk+" in stock!"); return; }
                addToCart(cid,pid,qty);
                statusMsg.setForeground(Theme.SUCCESS); statusMsg.setText("✓ \""+name+"\" x"+qty+" added!"); qtyF.setText("1");
            } catch(Exception ex){ statusMsg.setForeground(Theme.DANGER); statusMsg.setText("✗ "+ex.getMessage()); }
        });
        btnRow.add(addBtn); btnRow.add(wishBtn);
        info.add(catLbl); info.add(Box.createVerticalStrut(4)); info.add(idLbl); info.add(Box.createVerticalStrut(3));
        info.add(nameLbl); info.add(Box.createVerticalStrut(5)); info.add(priceLbl); info.add(Box.createVerticalStrut(6));
        info.add(qtyRow); info.add(Box.createVerticalStrut(6)); info.add(btnRow);
        card.add(imgPanel,BorderLayout.NORTH); card.add(info,BorderLayout.CENTER);
        return card;
    }

    Color getCategoryColor(String cat) {
        if(cat==null||cat.isEmpty()) return new Color(60,60,80);
        switch(cat.toLowerCase()) {
            case "men": return new Color(30,80,160); case "women": return new Color(160,40,100);
            case "electronics": return new Color(20,110,80); case "other": return new Color(80,60,120);
            default: return new Color(60,60,80);
        }
    }

    String getProductEmoji(String name) {
        String n=name.toLowerCase();
        if(n.contains("phone")||n.contains("mobile")||n.contains("samsung")||n.contains("iphone")) return "\uD83D\uDCF1";
        if(n.contains("laptop")||n.contains("computer")||n.contains("mac")) return "\uD83D\uDCBB";
        if(n.contains("tv")||n.contains("television")||n.contains("led")) return "\uD83D\uDCFA";
        if(n.contains("headphone")||n.contains("earphone")||n.contains("audio")) return "\uD83C\uDFA7";
        if(n.contains("shirt")||n.contains("tshirt")||n.contains("cloth")) return "\uD83D\uDC55";
        if(n.contains("shoe")||n.contains("sneaker")||n.contains("footwear")) return "\uD83D\uDC9F";
        if(n.contains("watch")||n.contains("clock")) return "\u231A";
        if(n.contains("book")||n.contains("novel")) return "\uD83D\uDCDA";
        if(n.contains("bag")||n.contains("backpack")||n.contains("purse")) return "\uD83C\uDF92";
        if(n.contains("camera")||n.contains("photo")) return "\uD83D\uDCF7";
        if(n.contains("tablet")||n.contains("ipad")) return "\uD83D\uDCDF";
        if(n.contains("keyboard")||n.contains("mouse")) return "\u2328\uFE0F";
        if(n.contains("chair")||n.contains("table")||n.contains("furniture")) return "\uD83E\uDE91";
        if(n.contains("fan")||n.contains("ac")||n.contains("cooler")) return "\u2744\uFE0F";
        if(n.contains("toy")||n.contains("game")||n.contains("play")) return "\uD83C\uDFAE";
        return "\uD83D\uDED1";
    }

    class WrapLayout extends FlowLayout {
        WrapLayout(int align, int hgap, int vgap) { super(align, hgap, vgap); }
        public Dimension preferredLayoutSize(Container target) { return layoutSize(target, true); }
        public Dimension minimumLayoutSize(Container target) { Dimension m=layoutSize(target,false); m.width-=(getHgap()+1); return m; }
        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized(target.getTreeLock()) {
                int tw=target.getSize().width; if(tw==0)tw=Integer.MAX_VALUE;
                int hgap=getHgap(),vgap=getVgap(); Insets ins=target.getInsets();
                int maxW=tw-(ins.left+ins.right+hgap*2); Dimension dim=new Dimension(0,0);
                int rw=0,rh=0,n=target.getComponentCount();
                for(int i=0;i<n;i++){Component m=target.getComponent(i);if(m.isVisible()){Dimension d=preferred?m.getPreferredSize():m.getMinimumSize();if(rw+d.width>maxW){dim.height+=rh+vgap;rw=0;rh=0;}rw+=d.width+hgap;rh=Math.max(rh,d.height);}}
                dim.height+=rh+vgap*2+ins.top+ins.bottom; dim.width=tw; return dim;
            }
        }
    }

    // =====================================================================
    // --- Wishlist ---
    // =====================================================================
    JPanel buildWishlist(int cid) {
        JPanel panel=new JPanel(new BorderLayout()); panel.setBackground(DarkMode.bgMain()); panel.setBorder(new EmptyBorder(20,24,12,24));
        JLabel heading=makeHeading("\uD83D\uDC96 My Wishlist"); JLabel msg=new JLabel(" "); msg.setFont(Theme.FONT_SMALL);
        JPanel gridPanel=new JPanel(new WrapLayout(FlowLayout.LEFT,18,18)); gridPanel.setBackground(DarkMode.bgMain());
        JScrollPane scroll=new JScrollPane(gridPanel); scroll.getViewport().setBackground(DarkMode.bgMain());
        scroll.setBorder(new LineBorder(DarkMode.border(),1,true)); scroll.getVerticalScrollBar().setUnitIncrement(20);
        Runnable[] rl={null};
        rl[0]=()->{
            gridPanel.removeAll();
            try(Connection con=DBConnection.getConnection()){
                PreparedStatement ps=con.prepareStatement("SELECT p.product_id,p.name,p.price,p.stock,p.category FROM wishlist w JOIN products p ON w.product_id=p.product_id WHERE w.customer_id=? ORDER BY w.wishlist_id DESC");
                ps.setInt(1,cid); ResultSet rs=ps.executeQuery(); boolean any=false;
                while(rs.next()){
                    any=true; int pid=rs.getInt("product_id"); String name=rs.getString("name");
                    double price=rs.getDouble("price"); int stock=rs.getInt("stock"); String cat="";
                    try{cat=rs.getString("category");if(cat==null)cat="";}catch(Exception ig){}
                    JPanel card=new JPanel(new BorderLayout()); card.setBackground(DarkMode.bgCard());
                    card.setPreferredSize(new Dimension(230,370)); card.setMaximumSize(new Dimension(230,370));
                    card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(160,30,60),1,true),new EmptyBorder(0,0,0,0)));
                    JPanel imgP=new JPanel(new BorderLayout()){protected void paintComponent(Graphics g){Graphics2D g2=(Graphics2D)g.create();if(DarkMode.isDark)g2.setPaint(new GradientPaint(0,0,new Color(20,40,30),0,getHeight(),new Color(15,30,22)));else g2.setPaint(new GradientPaint(0,0,new Color(209,250,229),0,getHeight(),new Color(167,243,208)));g2.fillRect(0,0,getWidth(),getHeight());g2.dispose();super.paintComponent(g);}};
                    imgP.setOpaque(false); imgP.setPreferredSize(new Dimension(230,148));
                    ImageIcon ic=null;
                    for(String ext:new String[]{"jpg","jpeg","png","gif"}){java.io.File f=new java.io.File("images/"+pid+"."+ext);if(f.exists()){Image sc=new ImageIcon(f.getAbsolutePath()).getImage().getScaledInstance(230,148,Image.SCALE_SMOOTH);ic=new ImageIcon(sc);break;}}
                    if(ic!=null)imgP.add(new JLabel(ic,SwingConstants.CENTER),BorderLayout.CENTER);
                    else{JPanel ph=new JPanel(new GridBagLayout());ph.setOpaque(false);JLabel el=new JLabel(getProductEmoji(name));el.setFont(new Font("Segoe UI Emoji",Font.PLAIN,56));ph.add(el);imgP.add(ph,BorderLayout.CENTER);}
                    JLabel hb=new JLabel("  ♥  "+name);hb.setFont(new Font("Segoe UI",Font.BOLD,11));hb.setForeground(Color.WHITE);hb.setOpaque(true);hb.setBackground(new Color(140,25,55));hb.setPreferredSize(new Dimension(230,24));imgP.add(hb,BorderLayout.SOUTH);
                    JPanel inf=new JPanel();inf.setBackground(DarkMode.bgCard());inf.setLayout(new BoxLayout(inf,BoxLayout.Y_AXIS));inf.setBorder(new EmptyBorder(8,12,12,12));
                    JLabel cb2=new JLabel(" "+(cat.isEmpty()?"General":cat)+" ");cb2.setFont(new Font("Segoe UI",Font.BOLD,10));cb2.setForeground(Color.WHITE);cb2.setOpaque(true);cb2.setBackground(getCategoryColor(cat));cb2.setAlignmentX(LEFT_ALIGNMENT);
                    JLabel nL=new JLabel("<html><div style='width:190px'><b>"+name+"</b></div></html>");nL.setForeground(DarkMode.textMain());nL.setFont(new Font("Segoe UI",Font.BOLD,14));nL.setAlignmentX(LEFT_ALIGNMENT);
                    JLabel prL=new JLabel(String.format("₹ %.2f",price));prL.setForeground(Theme.WARNING);prL.setFont(new Font("Segoe UI",Font.BOLD,16));prL.setAlignmentX(LEFT_ALIGNMENT);
                    JLabel stL=new JLabel(stock>0?"In Stock ("+stock+")":"Out of Stock");stL.setForeground(stock>0?Theme.SUCCESS:Theme.DANGER);stL.setFont(Theme.FONT_SMALL);stL.setAlignmentX(LEFT_ALIGNMENT);
                    JPanel bR=new JPanel(new GridLayout(1,2,6,0));bR.setBackground(DarkMode.bgCard());bR.setAlignmentX(LEFT_ALIGNMENT);bR.setMaximumSize(new Dimension(210,38));
                    SBtn acBtn=new SBtn(stock>0?"🛒 Add to Cart":"No Stock",stock>0?DarkMode.accent():new Color(55,55,65),stock>0?DarkMode.accentH():new Color(55,55,65));
                    acBtn.setFont(new Font("Segoe UI",Font.BOLD,11));acBtn.setEnabled(stock>0);
                    final int fp=pid;final String fn=name;
                    acBtn.addActionListener(e->{try{addToCart(cid,fp,1);msg.setForeground(Theme.SUCCESS);msg.setText("✓ \""+fn+"\" added to cart!");}catch(Exception ex){msg.setForeground(Theme.DANGER);msg.setText("✗ "+ex.getMessage());}});
                    SBtn rwBtn=new SBtn("♡ Remove",new Color(100,30,30),new Color(130,40,40));rwBtn.setFont(new Font("Segoe UI",Font.BOLD,11));
                    rwBtn.addActionListener(e->{try(Connection c2=DBConnection.getConnection()){c2.prepareStatement("DELETE FROM wishlist WHERE customer_id="+cid+" AND product_id="+fp).executeUpdate();msg.setForeground(DarkMode.textMuted());msg.setText("Removed from wishlist.");rl[0].run();}catch(Exception ex){msg.setForeground(Theme.DANGER);msg.setText("✗ "+ex.getMessage());}});
                    bR.add(acBtn);bR.add(rwBtn);
                    inf.add(cb2);inf.add(Box.createVerticalStrut(4));inf.add(nL);inf.add(Box.createVerticalStrut(5));inf.add(prL);inf.add(Box.createVerticalStrut(4));inf.add(stL);inf.add(Box.createVerticalStrut(8));inf.add(bR);
                    card.add(imgP,BorderLayout.NORTH);card.add(inf,BorderLayout.CENTER);gridPanel.add(card);
                }
                if(!any){JLabel empty=new JLabel("  ♡  Wishlist is empty.");empty.setForeground(DarkMode.textMuted());empty.setFont(Theme.FONT_BODY);gridPanel.add(empty);}
            }catch(Exception ex){msg.setForeground(Theme.DANGER);msg.setText("✗ "+ex.getMessage());}
            gridPanel.revalidate();gridPanel.repaint();
        };
        rl[0].run();
        JPanel tb=new JPanel(new BorderLayout());tb.setBackground(DarkMode.bgMain());tb.add(heading,BorderLayout.NORTH);tb.add(msg,BorderLayout.SOUTH);
        panel.add(tb,BorderLayout.NORTH);panel.add(scroll,BorderLayout.CENTER);
        return panel;
    }

    // =====================================================================
    // --- My Cart ---
    // =====================================================================
    JPanel buildCustCart(int cid) {
        JPanel panel=new JPanel(new BorderLayout()); panel.setBackground(DarkMode.bgMain()); panel.setBorder(new EmptyBorder(20,24,12,24));
        JLabel heading=makeHeading("\uD83D\uDED2 My Cart");
        JLabel totalLbl=new JLabel("  Calculating total..."); totalLbl.setFont(new Font("Segoe UI",Font.BOLD,15)); totalLbl.setForeground(Theme.WARNING);
        JLabel msg=new JLabel(" "); msg.setFont(Theme.FONT_SMALL);
        SBtn clearAllBtn=new SBtn("🗑  Clear Entire Cart",new Color(90,30,30),new Color(120,40,40)); clearAllBtn.setFont(new Font("Segoe UI",Font.BOLD,12));
        JPanel headingRow=new JPanel(new BorderLayout()); headingRow.setBackground(DarkMode.bgMain()); headingRow.add(heading,BorderLayout.WEST); headingRow.add(clearAllBtn,BorderLayout.EAST);
        JPanel topBar=new JPanel(new BorderLayout()); topBar.setBackground(DarkMode.bgMain()); topBar.add(headingRow,BorderLayout.NORTH); topBar.add(totalLbl,BorderLayout.SOUTH);
        JPanel gridPanel=new JPanel(new WrapLayout(FlowLayout.LEFT,18,18)); gridPanel.setBackground(DarkMode.bgMain());
        JScrollPane gridScroll=new JScrollPane(gridPanel); gridScroll.getViewport().setBackground(DarkMode.bgMain());
        gridScroll.setBorder(new LineBorder(DarkMode.border(),1,true)); gridScroll.getVerticalScrollBar().setUnitIncrement(20);
        final String[] appliedCoupon={null};
        JPanel couponRow=new JPanel(new FlowLayout(FlowLayout.LEFT,10,6)); couponRow.setBackground(DarkMode.bgMain());
        SField couponF=new SField(14); couponF.setPreferredSize(new Dimension(160,34));
        SBtn applyCouponBtn=new SBtn("Apply Coupon",new Color(60,80,40),new Color(80,110,50));
        SBtn removeCouponBtn=new SBtn("Remove Coupon",new Color(60,40,40),new Color(90,55,55));
        JLabel couponMsg=new JLabel("  No coupon applied"); couponMsg.setFont(Theme.FONT_SMALL); couponMsg.setForeground(DarkMode.textMuted());
        couponRow.add(makeLbl("Coupon Code:")); couponRow.add(couponF); couponRow.add(applyCouponBtn); couponRow.add(removeCouponBtn); couponRow.add(couponMsg);
        applyCouponBtn.addActionListener(e -> {
            String code=couponF.getText().trim();
            if(code.isEmpty()){couponMsg.setForeground(Theme.DANGER);couponMsg.setText("  ✗ Enter a coupon code first.");return;}
            try(Connection con=DBConnection.getConnection()){
                PreparedStatement ps=con.prepareStatement("SELECT discount_percent,min_purchase_amount,is_active FROM coupons WHERE coupon_code=?");
                ps.setString(1,code);ResultSet rs=ps.executeQuery();
                if(!rs.next()){couponMsg.setForeground(Theme.DANGER);couponMsg.setText("  ✗ Invalid coupon code.");appliedCoupon[0]=null;return;}
                if(!rs.getBoolean("is_active")){couponMsg.setForeground(Theme.DANGER);couponMsg.setText("  ✗ Coupon not active.");appliedCoupon[0]=null;return;}
                double minP=rs.getDouble("min_purchase_amount"),disc=rs.getDouble("discount_percent");
                PreparedStatement tp=con.prepareStatement("SELECT SUM(c.quantity*p.price) as total FROM cart c JOIN products p ON c.product_id=p.product_id WHERE c.customer_id=?");
                tp.setInt(1,cid);ResultSet tr=tp.executeQuery(); double cartTotal=tr.next()?tr.getDouble("total"):0;
                if(cartTotal<minP){couponMsg.setForeground(Theme.DANGER);couponMsg.setText(String.format("  ✗ Min ₹%.0f required. Cart: ₹%.2f",minP,cartTotal));appliedCoupon[0]=null;return;}
                appliedCoupon[0]=code;couponF.setEditable(false);
                couponMsg.setForeground(Theme.SUCCESS);couponMsg.setText(String.format("  ✓ \"%s\" applied! %.0f%% off",code,disc));
            }catch(Exception ex){couponMsg.setForeground(Theme.DANGER);couponMsg.setText("  ✗ "+ex.getMessage());}
        });
        removeCouponBtn.addActionListener(e->{appliedCoupon[0]=null;couponF.setText("");couponF.setEditable(true);couponMsg.setForeground(DarkMode.textMuted());couponMsg.setText("  No coupon applied");});
        JPanel checkoutRow=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,6)); checkoutRow.setBackground(DarkMode.bgMain());
        SBtn checkoutBtn=new SBtn("  Proceed to Checkout →  ",Theme.SUCCESS,new Color(34,180,120));
        checkoutRow.add(msg);checkoutRow.add(checkoutBtn);
        JPanel bottomPanel=new JPanel(); bottomPanel.setBackground(DarkMode.bgMain()); bottomPanel.setLayout(new BoxLayout(bottomPanel,BoxLayout.Y_AXIS));
        bottomPanel.setBorder(new MatteBorder(1,0,0,0,DarkMode.border())); bottomPanel.add(couponRow); bottomPanel.add(checkoutRow);
        Runnable[] reloader={null};
        reloader[0]=()->{
            gridPanel.removeAll();
            try(Connection con=DBConnection.getConnection()){
                PreparedStatement ps=con.prepareStatement("SELECT p.product_id,p.name,c.quantity,p.price,p.stock FROM cart c JOIN products p ON c.product_id=p.product_id WHERE c.customer_id=?");
                ps.setInt(1,cid);ResultSet rs=ps.executeQuery();
                while(rs.next()){
                    int pid=rs.getInt("product_id");String pname=rs.getString("name");
                    int qty=rs.getInt("quantity");double price=rs.getDouble("price");int stk=rs.getInt("stock");
                    gridPanel.add(buildCartItemCard(cid,pid,pname,qty,price,stk,msg,reloader,totalLbl,appliedCoupon));
                }
            }catch(Exception ex){msg.setForeground(Theme.DANGER);msg.setText("✗ "+ex.getMessage());}
            updateCartTotal(cid,totalLbl);gridPanel.revalidate();gridPanel.repaint();
        };
        reloader[0].run();
        clearAllBtn.addActionListener(e->{
            int confirm=JOptionPane.showConfirmDialog(null,"Remove ALL items from your cart?","Clear Cart",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE);
            if(confirm==JOptionPane.YES_OPTION){
                try(Connection con=DBConnection.getConnection()){
                    PreparedStatement sel=con.prepareStatement("SELECT product_id,quantity FROM cart WHERE customer_id=?");sel.setInt(1,cid);ResultSet rs2=sel.executeQuery();
                    while(rs2.next()){PreparedStatement stk=con.prepareStatement("UPDATE products SET stock=stock+? WHERE product_id=?");stk.setInt(1,rs2.getInt("quantity"));stk.setInt(2,rs2.getInt("product_id"));stk.executeUpdate();}
                    con.prepareStatement("DELETE FROM cart WHERE customer_id="+cid).executeUpdate();
                    msg.setForeground(Theme.SUCCESS);msg.setText("✓ Cart cleared!");
                    appliedCoupon[0]=null;couponF.setText("");couponF.setEditable(true);
                    couponMsg.setForeground(DarkMode.textMuted());couponMsg.setText("  No coupon applied");
                    reloader[0].run();
                }catch(Exception ex){msg.setForeground(Theme.DANGER);msg.setText("✗ "+ex.getMessage());}
            }
        });
        DefaultTableModel dummyModel=new DefaultTableModel();
        checkoutBtn.addActionListener(e->{
            if(gridPanel.getComponentCount()==0){msg.setForeground(Theme.DANGER);msg.setText("✗ Cart is empty!");return;}
            showAddressConfirmDialog(cid, appliedCoupon[0], dummyModel, totalLbl, msg);
        });
        panel.add(topBar,BorderLayout.NORTH); panel.add(gridScroll,BorderLayout.CENTER); panel.add(bottomPanel,BorderLayout.SOUTH);
        return panel;
    }

    // =====================================================================
    // CHECKOUT STEP 1 — Address Confirm Dialog
    // ─ Progress indicator: Step 1 Address → Step 2 Payment
    // ─ Summary card shows saved address with type badge
    // ─ "✏️ Edit Address" toggle reveals an inline form (hidden by default)
    // ─ "Confirm & Continue" saves edits then opens payment dialog
    // =====================================================================
    // =====================================================================
    // CHECKOUT STEP 1 — Address Confirm Dialog
    // ALL fields visible at once — no scrolling required.
    // Dialog is resizable so it never clips on any screen size.
    // =====================================================================
    void showAddressConfirmDialog(int cid, String coupon,
                                   DefaultTableModel cartModel, JLabel totalLbl, JLabel msg) {

        // ── Load current address from DB first ────────────────────────────
        final String[] cName={""}, cMob={""}, cAddr={""}, cCity={""}, cState={""}, cPin={""};
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT name,mobile,address,pincode FROM customers WHERE customer_id=?");
            ps.setInt(1, cid); ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                cName[0] = safeCol(rs,"name","");    cMob[0]  = safeCol(rs,"mobile","");
                cAddr[0] = safeCol(rs,"address",""); cPin[0]  = safeCol(rs,"pincode","");
                try { cCity[0]  = safeCol(rs,"city","");  } catch (Exception ig) {}
                try { cState[0] = safeCol(rs,"state",""); } catch (Exception ig) {}
            }
        } catch (Exception ignored) {}

        boolean addrEmpty = cName[0].isEmpty() || cAddr[0].isEmpty() || cPin[0].isEmpty();

        // ── Dialog — resizable so it adapts to all screen sizes ───────────
        JDialog dialog = new JDialog(this, "Checkout — Confirm Delivery Address", true);
        dialog.setSize(600, 700);
        dialog.setMinimumSize(new Dimension(560, 650));
        dialog.setResizable(true);
        dialog.setLocationRelativeTo(this);

        // ── Outer panel ───────────────────────────────────────────────────
        JPanel outer = new JPanel(new BorderLayout(0, 0));
        outer.setBackground(DarkMode.bgMain());

        // ── Step progress bar (fixed at top) ──────────────────────────────
        JPanel stepBar = new JPanel(new GridLayout(1, 2, 0, 0));
        stepBar.setBackground(DarkMode.bgMain());
        stepBar.setPreferredSize(new Dimension(600, 40));

        JPanel step1Pnl = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 8)) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(DarkMode.accent());
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        step1Pnl.setOpaque(false);
        JLabel s1 = new JLabel("① Address");
        s1.setFont(new Font("Segoe UI", Font.BOLD, 13)); s1.setForeground(Color.WHITE);
        step1Pnl.add(s1);

        JPanel step2Pnl = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 8));
        step2Pnl.setBackground(DarkMode.isDark ? new Color(30,40,34) : new Color(220,240,230));
        JLabel s2 = new JLabel("② Payment");
        s2.setFont(new Font("Segoe UI", Font.PLAIN, 13)); s2.setForeground(DarkMode.textMuted());
        step2Pnl.add(s2);
        stepBar.add(step1Pnl); stepBar.add(step2Pnl);

        // ── Heading panel (fixed below step bar) ──────────────────────────
        JPanel headPnl = new JPanel();
        headPnl.setBackground(DarkMode.bgMain());
        headPnl.setLayout(new BoxLayout(headPnl, BoxLayout.Y_AXIS));
        headPnl.setBorder(new EmptyBorder(14, 24, 10, 24));

        JLabel dlgTitle = new JLabel("🏠  Confirm Delivery Address");
        dlgTitle.setFont(Theme.FONT_TITLE); dlgTitle.setForeground(DarkMode.textMain());
        dlgTitle.setAlignmentX(LEFT_ALIGNMENT);
        JLabel dlgSub = new JLabel("Fill all required fields (*) then click Confirm to continue");
        dlgSub.setFont(Theme.FONT_BODY); dlgSub.setForeground(DarkMode.textMuted());
        dlgSub.setAlignmentX(LEFT_ALIGNMENT);
        headPnl.add(dlgTitle); headPnl.add(Box.createVerticalStrut(4)); headPnl.add(dlgSub);

        JPanel fixedTop = new JPanel(new BorderLayout());
        fixedTop.setBackground(DarkMode.bgMain());
        fixedTop.add(stepBar, BorderLayout.NORTH);
        fixedTop.add(headPnl, BorderLayout.CENTER);

        // ── Warning banner (only shown if address incomplete) ─────────────
        if (addrEmpty) {
            JPanel warnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
            warnRow.setBackground(DarkMode.isDark ? new Color(55,28,14) : new Color(255,243,220));
            warnRow.setBorder(new MatteBorder(0, 0, 1, 0, Theme.WARNING));
            JLabel wl = new JLabel("⚠  Address incomplete — please fill all fields marked * below");
            wl.setFont(Theme.FONT_SMALL); wl.setForeground(Theme.WARNING);
            warnRow.add(wl);
            fixedTop.add(warnRow, BorderLayout.SOUTH);
        }

        // ── Main form — all fields shown flat, no scrolling ───────────────
        JPanel formCard = new JPanel();
        formCard.setBackground(DarkMode.bgCard());
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(DarkMode.border(), 1, true),
            new EmptyBorder(16, 20, 16, 20)));

        // Full Name (full width)
        SField eNameF = new SField(30);
        eNameF.setText(cName[0]);
        eNameF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        eNameF.setAlignmentX(LEFT_ALIGNMENT);

        // Mobile (full width)
        SField eMobF = new SField(20);
        eMobF.setText(cMob[0]);
        eMobF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        eMobF.setAlignmentX(LEFT_ALIGNMENT);

        // Street / Area textarea (full width, taller)
        JTextArea eAddrArea = new JTextArea(3, 40);
        eAddrArea.setBackground(DarkMode.bgInput()); eAddrArea.setForeground(DarkMode.textMain());
        eAddrArea.setCaretColor(DarkMode.textMain()); eAddrArea.setFont(Theme.FONT_BODY);
        eAddrArea.setLineWrap(true); eAddrArea.setWrapStyleWord(true);
        eAddrArea.setText(cAddr[0]);
        JScrollPane eAddrScroll = new JScrollPane(eAddrArea);
        eAddrScroll.setBorder(new LineBorder(DarkMode.border(), 1, true));
        eAddrScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        eAddrScroll.setAlignmentX(LEFT_ALIGNMENT);

        // City field
        SField eCityF = new SField(18);
        eCityF.setText(cCity[0]);
        eCityF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        eCityF.setAlignmentX(LEFT_ALIGNMENT);

        // State field
        SField eStateF = new SField(18);
        eStateF.setText(cState[0]);
        eStateF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        eStateF.setAlignmentX(LEFT_ALIGNMENT);

        // Pin Code field — ALWAYS VISIBLE, full width, highlighted
        SField ePinF = new SField(10);
        ePinF.setText(cPin[0]);
        ePinF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        ePinF.setAlignmentX(LEFT_ALIGNMENT);
        // Extra highlight border to make it stand out
        ePinF.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(DarkMode.accent(), 2, true),
            new EmptyBorder(6, 10, 6, 10)));

        // Error label
        JLabel editErrLbl = new JLabel(" ");
        editErrLbl.setFont(Theme.FONT_BODY);
        editErrLbl.setForeground(Theme.DANGER);
        editErrLbl.setAlignmentX(LEFT_ALIGNMENT);

        // Assemble form rows
        formCard.add(makeLblLeft("Full Name  *"));       formCard.add(Box.createVerticalStrut(4));
        formCard.add(eNameF);                            formCard.add(Box.createVerticalStrut(12));
        formCard.add(makeLblLeft("Mobile Number"));      formCard.add(Box.createVerticalStrut(4));
        formCard.add(eMobF);                             formCard.add(Box.createVerticalStrut(12));
        formCard.add(makeLblLeft("Street / Area  *"));   formCard.add(Box.createVerticalStrut(4));
        formCard.add(eAddrScroll);                       formCard.add(Box.createVerticalStrut(12));
        formCard.add(makeLblLeft("City"));               formCard.add(Box.createVerticalStrut(4));
        formCard.add(eCityF);                            formCard.add(Box.createVerticalStrut(12));
        formCard.add(makeLblLeft("State"));              formCard.add(Box.createVerticalStrut(4));
        formCard.add(eStateF);                          formCard.add(Box.createVerticalStrut(12));
        formCard.add(makeLblLeft("Pin Code  *"));        formCard.add(Box.createVerticalStrut(4));
        formCard.add(ePinF);                             formCard.add(Box.createVerticalStrut(10));
        formCard.add(editErrLbl);

        // ── Action buttons ────────────────────────────────────────────────
        SBtn confirmBtn = new SBtn("✔  Confirm Address & Proceed to Payment →",
            new Color(34, 197, 94), new Color(22, 163, 74));
        confirmBtn.setAlignmentX(LEFT_ALIGNMENT);
        confirmBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        confirmBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));

        SBtn cancelBtn = new SBtn("← Back to Cart",
            new Color(80, 95, 88), new Color(60, 74, 68));
        cancelBtn.setAlignmentX(LEFT_ALIGNMENT);
        cancelBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel dlgErr = new JLabel(" ");
        dlgErr.setFont(Theme.FONT_BODY); dlgErr.setForeground(Theme.DANGER);
        dlgErr.setAlignmentX(LEFT_ALIGNMENT);

        // ── Save & proceed logic ──────────────────────────────────────────
        confirmBtn.addActionListener(e -> {
            String finalName  = eNameF.getText().trim();
            String finalMob   = eMobF.getText().trim();
            String finalAddr  = eAddrArea.getText().trim();
            String finalCity  = eCityF.getText().trim();
            String finalState = eStateF.getText().trim();
            String finalPin   = ePinF.getText().trim();

            // Clear previous errors
            editErrLbl.setText(" "); dlgErr.setText(" ");

            // Validate
            if (finalName.isEmpty()) {
                editErrLbl.setForeground(Theme.DANGER);
                editErrLbl.setText("✗ Full Name is required."); return;
            }
            if (finalAddr.isEmpty()) {
                editErrLbl.setForeground(Theme.DANGER);
                editErrLbl.setText("✗ Street / Area is required."); return;
            }
            if (finalPin.isEmpty()) {
                editErrLbl.setForeground(Theme.DANGER);
                editErrLbl.setText("✗ Pin Code is required."); return;
            }

            // Save to DB
            String fullAddrFallback = finalAddr
                + (!finalCity.isEmpty()  ? ", " + finalCity  : "")
                + (!finalState.isEmpty() ? ", " + finalState : "");
            try (Connection con = DBConnection.getConnection()) {
                try {
                    PreparedStatement ps = con.prepareStatement(
                        "UPDATE customers SET name=?,mobile=?,address=?,city=?,state=?,pincode=? WHERE customer_id=?");
                    ps.setString(1,finalName); ps.setString(2,finalMob); ps.setString(3,finalAddr);
                    ps.setString(4,finalCity); ps.setString(5,finalState); ps.setString(6,finalPin);
                    ps.setInt(7, cid); ps.executeUpdate();
                } catch (SQLException sqlEx) {
                    PreparedStatement ps = con.prepareStatement(
                        "UPDATE customers SET name=?,mobile=?,address=?,pincode=? WHERE customer_id=?");
                    ps.setString(1,finalName); ps.setString(2,finalMob);
                    ps.setString(3,fullAddrFallback); ps.setString(4,finalPin);
                    ps.setInt(5, cid); ps.executeUpdate();
                }
            } catch (Exception ex) {
                dlgErr.setText("✗ Could not save: " + ex.getMessage()); return;
            }
            dialog.dispose();
            showPaymentModeDialog(cid, coupon, cartModel, totalLbl, msg);
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        // ── Center scrollable content panel ──────────────────────────────
        JPanel centerContent = new JPanel();
        centerContent.setBackground(DarkMode.bgMain());
        centerContent.setLayout(new BoxLayout(centerContent, BoxLayout.Y_AXIS));
        centerContent.setBorder(new EmptyBorder(12, 24, 16, 24));
        centerContent.add(formCard);
        centerContent.add(Box.createVerticalStrut(14));
        centerContent.add(dlgErr);
        centerContent.add(Box.createVerticalStrut(8));
        centerContent.add(confirmBtn);
        centerContent.add(Box.createVerticalStrut(8));
        centerContent.add(cancelBtn);
        centerContent.add(Box.createVerticalStrut(10));

        JScrollPane scroll = new JScrollPane(centerContent);
        scroll.setBackground(DarkMode.bgMain());
        scroll.getViewport().setBackground(DarkMode.bgMain());
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);

        outer.add(fixedTop, BorderLayout.NORTH);
        outer.add(scroll,   BorderLayout.CENTER);

        dialog.setContentPane(outer);
        dialog.setVisible(true);
    }

    // =====================================================================
    // Cart Item Card with +/- stepper
    // =====================================================================
    JPanel buildCartItemCard(int cid,int pid,String name,int qty,double price,int stock,
                              JLabel msg,Runnable[] reloader,JLabel totalLbl,String[] appliedCoupon){
        JPanel card=new JPanel(new BorderLayout()); card.setBackground(DarkMode.bgCard());
        card.setPreferredSize(new Dimension(230,440)); card.setMaximumSize(new Dimension(230,440));
        card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(DarkMode.border(),1,true),new EmptyBorder(0,0,0,0)));
        JPanel imgPanel=new JPanel(new BorderLayout()){protected void paintComponent(Graphics g){Graphics2D g2=(Graphics2D)g.create();if(DarkMode.isDark)g2.setPaint(new GradientPaint(0,0,new Color(20,40,30),0,getHeight(),new Color(15,30,22)));else g2.setPaint(new GradientPaint(0,0,new Color(209,250,229),0,getHeight(),new Color(167,243,208)));g2.fillRect(0,0,getWidth(),getHeight());g2.dispose();super.paintComponent(g);}};
        imgPanel.setOpaque(false); imgPanel.setPreferredSize(new Dimension(230,150));
        ImageIcon imgIcon=null;
        for(String ext:new String[]{"jpg","jpeg","png","gif"}){java.io.File f=new java.io.File("images/"+pid+"."+ext);if(f.exists()){Image sc=new ImageIcon(f.getAbsolutePath()).getImage().getScaledInstance(230,150,Image.SCALE_SMOOTH);imgIcon=new ImageIcon(sc);break;}}
        if(imgIcon!=null)imgPanel.add(new JLabel(imgIcon,SwingConstants.CENTER),BorderLayout.CENTER);
        else{JPanel ph=new JPanel(new GridBagLayout());ph.setOpaque(false);JLabel el=new JLabel(getProductEmoji(name));el.setFont(new Font("Segoe UI Emoji",Font.PLAIN,60));ph.add(el);imgPanel.add(ph,BorderLayout.CENTER);}
        JPanel info=new JPanel(); info.setBackground(DarkMode.bgCard()); info.setLayout(new BoxLayout(info,BoxLayout.Y_AXIS)); info.setBorder(new EmptyBorder(10,12,12,12));
        JLabel nameLbl=new JLabel("<html><div style='width:190px'><b>"+name+"</b></div></html>"); nameLbl.setForeground(DarkMode.textMain()); nameLbl.setFont(new Font("Segoe UI",Font.BOLD,14)); nameLbl.setAlignmentX(LEFT_ALIGNMENT);
        JLabel unitLbl=new JLabel(String.format("Unit Price:  ₹ %.2f",price)); unitLbl.setForeground(DarkMode.textMuted()); unitLbl.setFont(Theme.FONT_SMALL); unitLbl.setAlignmentX(LEFT_ALIGNMENT);
        final int[] currentQty={qty};
        JLabel qtyLbl=new JLabel("Qty in Cart:  "+currentQty[0]); qtyLbl.setForeground(DarkMode.textMain()); qtyLbl.setFont(Theme.FONT_BODY); qtyLbl.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subLbl=new JLabel(String.format("Subtotal:  ₹ %.2f",price*currentQty[0])); subLbl.setForeground(Theme.WARNING); subLbl.setFont(new Font("Segoe UI",Font.BOLD,15)); subLbl.setAlignmentX(LEFT_ALIGNMENT);
        JPanel stepperRow=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0)); stepperRow.setBackground(DarkMode.bgCard()); stepperRow.setAlignmentX(LEFT_ALIGNMENT); stepperRow.setMaximumSize(new Dimension(220,42));
        SBtn minusBtn=new SBtn("−",new Color(130,40,40),new Color(160,55,55)); minusBtn.setFont(new Font("Segoe UI",Font.BOLD,18)); minusBtn.setPreferredSize(new Dimension(38,36));
        JLabel qtyDisplay=new JLabel(String.valueOf(currentQty[0]),SwingConstants.CENTER); qtyDisplay.setFont(new Font("Segoe UI",Font.BOLD,14)); qtyDisplay.setForeground(DarkMode.textMain()); qtyDisplay.setOpaque(true); qtyDisplay.setBackground(DarkMode.bgInput());
        qtyDisplay.setBorder(BorderFactory.createCompoundBorder(new LineBorder(DarkMode.border(),1),new EmptyBorder(4,8,4,8))); qtyDisplay.setPreferredSize(new Dimension(52,36));
        SBtn plusBtn=new SBtn("+",new Color(25,90,50),new Color(35,120,68)); plusBtn.setFont(new Font("Segoe UI",Font.BOLD,18)); plusBtn.setPreferredSize(new Dimension(38,36));
        JLabel stepperHint=new JLabel("  adjust qty"); stepperHint.setFont(Theme.FONT_SMALL); stepperHint.setForeground(DarkMode.textMuted());
        plusBtn.addActionListener(e->{try{int av=getStock(pid);if(av<1){msg.setForeground(Theme.DANGER);msg.setText("✗ No more stock for \""+name+"\"!");return;}addToCart(cid,pid,1);currentQty[0]++;qtyDisplay.setText(String.valueOf(currentQty[0]));qtyLbl.setText("Qty in Cart:  "+currentQty[0]);subLbl.setText(String.format("Subtotal:  ₹ %.2f",price*currentQty[0]));updateCartTotal(cid,totalLbl);msg.setForeground(Theme.SUCCESS);msg.setText("✓ \""+name+"\" qty → "+currentQty[0]);}catch(Exception ex){msg.setForeground(Theme.DANGER);msg.setText("✗ "+ex.getMessage());}});
        minusBtn.addActionListener(e->{try{removeFromCart(cid,pid,1);currentQty[0]--;if(currentQty[0]<=0){msg.setForeground(Theme.SUCCESS);msg.setText("✓ \""+name+"\" removed from cart.");reloader[0].run();}else{qtyDisplay.setText(String.valueOf(currentQty[0]));qtyLbl.setText("Qty in Cart:  "+currentQty[0]);subLbl.setText(String.format("Subtotal:  ₹ %.2f",price*currentQty[0]));updateCartTotal(cid,totalLbl);msg.setForeground(Theme.SUCCESS);msg.setText("✓ \""+name+"\" qty → "+currentQty[0]);}}catch(Exception ex){msg.setForeground(Theme.DANGER);msg.setText("✗ "+ex.getMessage());}});
        stepperRow.add(minusBtn);stepperRow.add(qtyDisplay);stepperRow.add(plusBtn);stepperRow.add(stepperHint);
        SBtn removeAllBtn=new SBtn("🗑 Remove All",Theme.DANGER,new Color(220,80,80)); removeAllBtn.setFont(new Font("Segoe UI",Font.BOLD,12)); removeAllBtn.setAlignmentX(LEFT_ALIGNMENT); removeAllBtn.setMaximumSize(new Dimension(210,34));
        removeAllBtn.addActionListener(e->{try{removeFromCart(cid,pid,currentQty[0]);msg.setForeground(Theme.SUCCESS);msg.setText("✓ \""+name+"\" removed from cart.");reloader[0].run();}catch(Exception ex){msg.setForeground(Theme.DANGER);msg.setText("✗ "+ex.getMessage());}});
        info.add(nameLbl);info.add(Box.createVerticalStrut(5));info.add(unitLbl);info.add(Box.createVerticalStrut(4));info.add(qtyLbl);info.add(Box.createVerticalStrut(6));info.add(subLbl);info.add(Box.createVerticalStrut(10));info.add(stepperRow);info.add(Box.createVerticalStrut(8));info.add(removeAllBtn);
        card.add(imgPanel,BorderLayout.NORTH);card.add(info,BorderLayout.CENTER);
        return card;
    }

    // =====================================================================
    // PAYMENT DIALOGS (unchanged from original)
    // =====================================================================
    void showPaymentModeDialog(int cid, String coupon, DefaultTableModel cartModel, JLabel totalLbl, JLabel msg) {
        JDialog dialog=new JDialog(this,"Select Payment Method",true);
        dialog.setSize(500,330);dialog.setLocationRelativeTo(this);dialog.setResizable(false);
        JPanel panel=new JPanel(new BorderLayout());panel.setBackground(DarkMode.bgMain());panel.setBorder(new EmptyBorder(28,40,24,40));
        JLabel title=new JLabel("💳  How would you like to pay?");title.setFont(Theme.FONT_TITLE);title.setForeground(DarkMode.textMain());title.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel sub=new JLabel("Choose your payment method to continue");sub.setFont(Theme.FONT_BODY);sub.setForeground(DarkMode.textMuted());sub.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel topSec=new JPanel();topSec.setBackground(DarkMode.bgMain());topSec.setLayout(new BoxLayout(topSec,BoxLayout.Y_AXIS));
        title.setAlignmentX(CENTER_ALIGNMENT);sub.setAlignmentX(CENTER_ALIGNMENT);
        topSec.add(title);topSec.add(Box.createVerticalStrut(6));topSec.add(sub);
        JPanel btnPanel=new JPanel(new GridLayout(1,2,20,0));btnPanel.setBackground(DarkMode.bgMain());btnPanel.setBorder(new EmptyBorder(24,0,16,0));
        JPanel onlineCard=makePayCard("💳","Online Payment","Card / PhonePe / UPI",new LineBorder(DarkMode.accent(),2,true));
        JPanel codCard=makePayCard("💵","Cash on Delivery","Pay when delivered",new LineBorder(Theme.SUCCESS,2,true));
        onlineCard.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){dialog.dispose();showOnlineMethodSelector(cid,coupon,cartModel,totalLbl,msg);}public void mouseEntered(MouseEvent e){onlineCard.setBackground(DarkMode.isDark?new Color(20,35,28):new Color(230,255,245));repaintChildren(onlineCard,onlineCard.getBackground());}public void mouseExited(MouseEvent e){onlineCard.setBackground(DarkMode.bgCard());repaintChildren(onlineCard,DarkMode.bgCard());}});
        codCard.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){dialog.dispose();try{String result=placeOrder(cid,coupon,"Cash on Delivery");msg.setForeground(Theme.SUCCESS);msg.setText(result);showOrderSuccessDialog("🎉  Order Placed — Cash on Delivery",result+"\n\nPayment Method : Cash on Delivery\nYour order will arrive soon.");}catch(Exception ex){msg.setForeground(Theme.DANGER);msg.setText("✗ "+ex.getMessage());}}public void mouseEntered(MouseEvent e){codCard.setBackground(DarkMode.isDark?new Color(18,40,30):new Color(230,255,240));repaintChildren(codCard,codCard.getBackground());}public void mouseExited(MouseEvent e){codCard.setBackground(DarkMode.bgCard());repaintChildren(codCard,DarkMode.bgCard());}});
        btnPanel.add(onlineCard);btnPanel.add(codCard);
        SBtn cancelBtn=new SBtn("Cancel",new Color(40,44,68),new Color(55,60,90));cancelBtn.addActionListener(ev->dialog.dispose());
        JPanel botRow=new JPanel(new FlowLayout(FlowLayout.CENTER));botRow.setBackground(DarkMode.bgMain());botRow.add(cancelBtn);
        panel.add(topSec,BorderLayout.NORTH);panel.add(btnPanel,BorderLayout.CENTER);panel.add(botRow,BorderLayout.SOUTH);
        dialog.add(panel);dialog.setVisible(true);
    }

    void showOnlineMethodSelector(int cid,String coupon,DefaultTableModel cartModel,JLabel totalLbl,JLabel msg){
        JDialog dialog=new JDialog(this,"Choose Online Payment Method",true);dialog.setSize(580,360);dialog.setLocationRelativeTo(this);dialog.setResizable(false);
        JPanel panel=new JPanel(new BorderLayout());panel.setBackground(DarkMode.bgMain());panel.setBorder(new EmptyBorder(24,36,20,36));
        JLabel title=new JLabel("🌐  Select Online Payment Method");title.setFont(Theme.FONT_TITLE);title.setForeground(DarkMode.textMain());title.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel sub=new JLabel("How would you like to complete your payment?");sub.setFont(Theme.FONT_BODY);sub.setForeground(DarkMode.textMuted());sub.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel topSec=new JPanel();topSec.setBackground(DarkMode.bgMain());topSec.setLayout(new BoxLayout(topSec,BoxLayout.Y_AXIS));
        title.setAlignmentX(CENTER_ALIGNMENT);sub.setAlignmentX(CENTER_ALIGNMENT);
        topSec.add(title);topSec.add(Box.createVerticalStrut(6));topSec.add(sub);
        JPanel methodRow=new JPanel(new GridLayout(1,3,16,0));methodRow.setBackground(DarkMode.bgMain());methodRow.setBorder(new EmptyBorder(20,0,16,0));
        JPanel cardMethod=makePayCard("💳","Credit/Debit Card","Visa / MasterCard / RuPay",new LineBorder(new Color(99,60,180),2,true));
        JPanel phonepeMethod=makePayCard("📱","PhonePe","Fast & secure UPI wallet",new LineBorder(new Color(90,30,140),2,true));
        JPanel upiMethod=makePayCard("🏦","UPI","GPay / BHIM / Paytm & more",new LineBorder(new Color(30,130,80),2,true));
        cardMethod.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){dialog.dispose();showCardPaymentDialog(cid,coupon,cartModel,totalLbl,msg);}public void mouseEntered(MouseEvent e){cardMethod.setBackground(DarkMode.isDark?new Color(30,20,50):new Color(240,235,255));repaintChildren(cardMethod,cardMethod.getBackground());}public void mouseExited(MouseEvent e){cardMethod.setBackground(DarkMode.bgCard());repaintChildren(cardMethod,DarkMode.bgCard());}});
        phonepeMethod.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){dialog.dispose();showPhonePeDialog(cid,coupon,cartModel,totalLbl,msg);}public void mouseEntered(MouseEvent e){phonepeMethod.setBackground(DarkMode.isDark?new Color(28,14,44):new Color(235,225,255));repaintChildren(phonepeMethod,phonepeMethod.getBackground());}public void mouseExited(MouseEvent e){phonepeMethod.setBackground(DarkMode.bgCard());repaintChildren(phonepeMethod,DarkMode.bgCard());}});
        upiMethod.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){dialog.dispose();showUPIDialog(cid,coupon,cartModel,totalLbl,msg);}public void mouseEntered(MouseEvent e){upiMethod.setBackground(DarkMode.isDark?new Color(10,35,22):new Color(220,255,235));repaintChildren(upiMethod,upiMethod.getBackground());}public void mouseExited(MouseEvent e){upiMethod.setBackground(DarkMode.bgCard());repaintChildren(upiMethod,DarkMode.bgCard());}});
        methodRow.add(cardMethod);methodRow.add(phonepeMethod);methodRow.add(upiMethod);
        SBtn backBtn=new SBtn("← Back",new Color(40,44,68),new Color(55,60,90));backBtn.addActionListener(ev->{dialog.dispose();showPaymentModeDialog(cid,coupon,cartModel,totalLbl,msg);});
        JPanel botRow=new JPanel(new FlowLayout(FlowLayout.CENTER));botRow.setBackground(DarkMode.bgMain());botRow.add(backBtn);
        panel.add(topSec,BorderLayout.NORTH);panel.add(methodRow,BorderLayout.CENTER);panel.add(botRow,BorderLayout.SOUTH);
        dialog.add(panel);dialog.setVisible(true);
    }

    void showCardPaymentDialog(int cid,String coupon,DefaultTableModel cartModel,JLabel totalLbl,JLabel msg){
        JDialog dialog=new JDialog(this,"Credit / Debit Card Payment",true);dialog.setSize(500,540);dialog.setLocationRelativeTo(this);dialog.setResizable(false);
        JPanel panel=new JPanel(new BorderLayout());panel.setBackground(DarkMode.bgMain());panel.setBorder(new EmptyBorder(24,44,24,44));
        JPanel cardVis=new JPanel(){protected void paintComponent(Graphics g){Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g2.setPaint(new GradientPaint(0,0,new Color(99,60,180),getWidth(),getHeight(),new Color(50,120,200)));g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20);g2.dispose();super.paintComponent(g);}};
        cardVis.setOpaque(false);cardVis.setPreferredSize(new Dimension(400,78));cardVis.setMaximumSize(new Dimension(400,78));cardVis.setLayout(new BorderLayout());
        JLabel chip=new JLabel("  ████  SHOPNOW BANK  |  Secure Card Payment");chip.setForeground(new Color(255,220,100));chip.setFont(new Font("Segoe UI",Font.BOLD,13));cardVis.add(chip,BorderLayout.CENTER);
        JLabel heading=makeHeading("💳  Enter Card Details");heading.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel subLbl=new JLabel("256-bit encrypted & secure payment");subLbl.setFont(Theme.FONT_SMALL);subLbl.setForeground(DarkMode.textMuted());subLbl.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel topSec=new JPanel();topSec.setBackground(DarkMode.bgMain());topSec.setLayout(new BoxLayout(topSec,BoxLayout.Y_AXIS));
        heading.setAlignmentX(CENTER_ALIGNMENT);subLbl.setAlignmentX(CENTER_ALIGNMENT);cardVis.setAlignmentX(CENTER_ALIGNMENT);
        topSec.add(heading);topSec.add(Box.createVerticalStrut(2));topSec.add(subLbl);topSec.add(Box.createVerticalStrut(14));topSec.add(cardVis);
        JPanel form=new JPanel();form.setBackground(DarkMode.bgMain());form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));
        SField cardNumF=new SField(20);cardNumF.setMaximumSize(new Dimension(420,36));
        JPanel expCvvRow=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));expCvvRow.setBackground(DarkMode.bgMain());
        SField expiryF=new SField(6);expiryF.setPreferredSize(new Dimension(130,34));
        SPass cvvF=new SPass(4);cvvF.setPreferredSize(new Dimension(100,34));
        expCvvRow.add(makeLbl("Expiry (MM/YY):"));expCvvRow.add(expiryF);expCvvRow.add(Box.createHorizontalStrut(10));expCvvRow.add(makeLbl("CVV:"));expCvvRow.add(cvvF);
        SField nameCardF=new SField(20);nameCardF.setMaximumSize(new Dimension(420,36));
        JLabel errLbl=new JLabel(" ");errLbl.setFont(Theme.FONT_SMALL);errLbl.setForeground(Theme.DANGER);errLbl.setAlignmentX(CENTER_ALIGNMENT);
        SBtn payBtn=new SBtn("Pay & Confirm Order 💳",new Color(99,60,180),new Color(120,80,210));payBtn.setAlignmentX(CENTER_ALIGNMENT);payBtn.setMaximumSize(new Dimension(420,42));
        SBtn backBtn2=new SBtn("← Back",new Color(40,44,68),new Color(55,60,90));backBtn2.setAlignmentX(CENTER_ALIGNMENT);
        backBtn2.addActionListener(ev->{dialog.dispose();showOnlineMethodSelector(cid,coupon,cartModel,totalLbl,msg);});
        form.add(Box.createVerticalStrut(12));form.add(makeLbl("Card Number:"));form.add(Box.createVerticalStrut(4));form.add(cardNumF);
        form.add(Box.createVerticalStrut(10));form.add(expCvvRow);form.add(Box.createVerticalStrut(10));form.add(makeLbl("Name on Card:"));form.add(Box.createVerticalStrut(4));form.add(nameCardF);
        form.add(Box.createVerticalStrut(16));form.add(errLbl);form.add(Box.createVerticalStrut(8));form.add(payBtn);form.add(Box.createVerticalStrut(8));form.add(backBtn2);
        payBtn.addActionListener(e->{
            String cardNum=cardNumF.getText().trim(),expiry=expiryF.getText().trim(),cvv=new String(cvvF.getPassword()).trim(),cardName=nameCardF.getText().trim();
            if(cardNum.isEmpty()||expiry.isEmpty()||cvv.isEmpty()||cardName.isEmpty()){errLbl.setText("✗ Please fill all card details.");return;}
            if(cardNum.length()<12){errLbl.setText("✗ Card number must be at least 12 digits.");return;}
            if(cvv.length()<3){errLbl.setText("✗ CVV must be 3 or 4 digits.");return;}
            payBtn.setEnabled(false);errLbl.setForeground(Theme.WARNING);errLbl.setText("⏳ Processing payment...");
            javax.swing.Timer timer=new javax.swing.Timer(2000,ev->{try{String last4=cardNum.length()>=4?cardNum.substring(cardNum.length()-4):cardNum;String result=placeOrder(cid,coupon,"Online Payment (Card)");dialog.dispose();msg.setForeground(Theme.SUCCESS);msg.setText(result);showOrderSuccessDialog("✅  Payment Successful — Order Confirmed!",result+"\n\nPayment Method : Credit/Debit Card\nCard           : ****"+last4+"\n\nThank you for shopping with ShopEasy! 🛒");}catch(Exception ex){payBtn.setEnabled(true);errLbl.setForeground(Theme.DANGER);errLbl.setText("✗ "+ex.getMessage());}});
            timer.setRepeats(false);timer.start();
        });
        panel.add(topSec,BorderLayout.NORTH);panel.add(form,BorderLayout.CENTER);dialog.add(panel);dialog.setVisible(true);
    }

    void showPhonePeDialog(int cid,String coupon,DefaultTableModel cartModel,JLabel totalLbl,JLabel msg){
        JDialog dialog=new JDialog(this,"PhonePe Payment",true);dialog.setSize(460,400);dialog.setLocationRelativeTo(this);dialog.setResizable(false);
        JPanel panel=new JPanel(new BorderLayout());panel.setBackground(DarkMode.bgMain());panel.setBorder(new EmptyBorder(28,48,24,48));
        JPanel ppHeader=new JPanel(){protected void paintComponent(Graphics g){Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g2.setPaint(new GradientPaint(0,0,new Color(90,30,140),getWidth(),getHeight(),new Color(60,10,110)));g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);g2.dispose();super.paintComponent(g);}};
        ppHeader.setOpaque(false);ppHeader.setPreferredSize(new Dimension(380,60));ppHeader.setMaximumSize(new Dimension(380,60));ppHeader.setLayout(new BorderLayout());
        JLabel ppLabel=new JLabel("  📱  PhonePe  —  Fast & Secure Payments",SwingConstants.CENTER);ppLabel.setForeground(new Color(230,190,255));ppLabel.setFont(new Font("Segoe UI Emoji",Font.BOLD,14));ppHeader.add(ppLabel,BorderLayout.CENTER);
        JPanel form=new JPanel();form.setBackground(DarkMode.bgMain());form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));
        JLabel heading=makeHeading("📱  PhonePe Mobile Payment");heading.setAlignmentX(CENTER_ALIGNMENT);
        JLabel sub=new JLabel("Enter your registered PhonePe mobile number");sub.setFont(Theme.FONT_SMALL);sub.setForeground(DarkMode.textMuted());sub.setAlignmentX(CENTER_ALIGNMENT);
        ppHeader.setAlignmentX(CENTER_ALIGNMENT);
        SField mobileF2=new SField(14);mobileF2.setMaximumSize(new Dimension(360,36));
        JLabel pinLbl2=makeLbl("PhonePe UPI PIN (4 or 6 digits):");pinLbl2.setAlignmentX(LEFT_ALIGNMENT);
        SPass pinF2=new SPass(8);pinF2.setMaximumSize(new Dimension(360,36));
        JLabel errLbl=new JLabel(" ");errLbl.setFont(Theme.FONT_SMALL);errLbl.setForeground(Theme.DANGER);errLbl.setAlignmentX(CENTER_ALIGNMENT);
        SBtn payBtn=new SBtn("Pay via PhonePe 📱",new Color(90,30,140),new Color(110,50,170));payBtn.setAlignmentX(CENTER_ALIGNMENT);payBtn.setMaximumSize(new Dimension(360,42));
        SBtn backBtn=new SBtn("← Back",new Color(40,44,68),new Color(55,60,90));backBtn.setAlignmentX(CENTER_ALIGNMENT);
        backBtn.addActionListener(ev->{dialog.dispose();showOnlineMethodSelector(cid,coupon,cartModel,totalLbl,msg);});
        form.add(heading);form.add(Box.createVerticalStrut(4));form.add(sub);form.add(Box.createVerticalStrut(14));form.add(ppHeader);form.add(Box.createVerticalStrut(14));
        form.add(makeLbl("Registered Mobile Number:"));form.add(Box.createVerticalStrut(4));form.add(mobileF2);form.add(Box.createVerticalStrut(10));form.add(pinLbl2);form.add(Box.createVerticalStrut(4));form.add(pinF2);
        form.add(Box.createVerticalStrut(14));form.add(errLbl);form.add(Box.createVerticalStrut(8));form.add(payBtn);form.add(Box.createVerticalStrut(8));form.add(backBtn);
        payBtn.addActionListener(e->{
            String mobile=mobileF2.getText().trim(),pin=new String(pinF2.getPassword()).trim();
            if(mobile.isEmpty()||pin.isEmpty()){errLbl.setText("✗ Please enter mobile number and PIN.");return;}
            if(mobile.length()!=10){errLbl.setText("✗ Mobile number must be 10 digits.");return;}
            if(pin.length()<4){errLbl.setText("✗ PIN must be at least 4 digits.");return;}
            payBtn.setEnabled(false);errLbl.setForeground(Theme.WARNING);errLbl.setText("⏳ Connecting to PhonePe...");
            javax.swing.Timer timer=new javax.swing.Timer(2000,ev->{try{String result=placeOrder(cid,coupon,"Online Payment (PhonePe)");dialog.dispose();msg.setForeground(Theme.SUCCESS);msg.setText(result);showOrderSuccessDialog("✅  PhonePe Payment Successful!",result+"\n\nPayment Method : PhonePe\nMobile         : "+mobile.substring(0,6)+"****\n\nThank you for shopping with ShopEasy! 🛒");}catch(Exception ex){payBtn.setEnabled(true);errLbl.setForeground(Theme.DANGER);errLbl.setText("✗ "+ex.getMessage());}});
            timer.setRepeats(false);timer.start();
        });
        panel.add(form,BorderLayout.CENTER);dialog.add(panel);dialog.setVisible(true);
    }

    void showUPIDialog(int cid,String coupon,DefaultTableModel cartModel,JLabel totalLbl,JLabel msg){
        JDialog dialog=new JDialog(this,"UPI Payment",true);dialog.setSize(460,420);dialog.setLocationRelativeTo(this);dialog.setResizable(false);
        JPanel panel=new JPanel(new BorderLayout());panel.setBackground(DarkMode.bgMain());panel.setBorder(new EmptyBorder(28,48,24,48));
        JPanel upiHeader=new JPanel(){protected void paintComponent(Graphics g){Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g2.setPaint(new GradientPaint(0,0,new Color(20,120,70),getWidth(),getHeight(),new Color(10,80,50)));g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);g2.dispose();super.paintComponent(g);}};
        upiHeader.setOpaque(false);upiHeader.setPreferredSize(new Dimension(380,60));upiHeader.setMaximumSize(new Dimension(380,60));upiHeader.setLayout(new BorderLayout());
        JLabel upiLabel=new JLabel("  🏦  UPI  —  GPay • BHIM • Paytm & more",SwingConstants.CENTER);upiLabel.setForeground(new Color(180,255,210));upiLabel.setFont(new Font("Segoe UI Emoji",Font.BOLD,14));upiHeader.add(upiLabel,BorderLayout.CENTER);
        String[] upiApps={"Google Pay (GPay)","BHIM UPI","Paytm","Amazon Pay","Other"};
        JComboBox<String> appBox=new JComboBox<>(upiApps);appBox.setBackground(DarkMode.bgInput());appBox.setForeground(DarkMode.textMain());appBox.setFont(Theme.FONT_BODY);appBox.setMaximumSize(new Dimension(360,36));
        JPanel form=new JPanel();form.setBackground(DarkMode.bgMain());form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));
        JLabel heading=makeHeading("🏦  UPI Payment");heading.setAlignmentX(CENTER_ALIGNMENT);
        JLabel sub=new JLabel("Enter your UPI ID to complete payment");sub.setFont(Theme.FONT_SMALL);sub.setForeground(DarkMode.textMuted());sub.setAlignmentX(CENTER_ALIGNMENT);
        upiHeader.setAlignmentX(CENTER_ALIGNMENT);
        SField upiIdF=new SField(22);upiIdF.setMaximumSize(new Dimension(360,36));
        JLabel errLbl=new JLabel(" ");errLbl.setFont(Theme.FONT_SMALL);errLbl.setForeground(Theme.DANGER);errLbl.setAlignmentX(CENTER_ALIGNMENT);
        SBtn payBtn=new SBtn("Pay via UPI 🏦",new Color(20,120,70),new Color(30,150,90));payBtn.setAlignmentX(CENTER_ALIGNMENT);payBtn.setMaximumSize(new Dimension(360,42));
        SBtn backBtn=new SBtn("← Back",new Color(40,44,68),new Color(55,60,90));backBtn.setAlignmentX(CENTER_ALIGNMENT);
        backBtn.addActionListener(ev->{dialog.dispose();showOnlineMethodSelector(cid,coupon,cartModel,totalLbl,msg);});
        JLabel hint=new JLabel("e.g. yourname@okaxis  or  9876543210@ybl");hint.setFont(Theme.FONT_SMALL);hint.setForeground(DarkMode.textMuted());hint.setAlignmentX(LEFT_ALIGNMENT);
        form.add(heading);form.add(Box.createVerticalStrut(4));form.add(sub);form.add(Box.createVerticalStrut(14));form.add(upiHeader);form.add(Box.createVerticalStrut(14));
        form.add(makeLbl("Select UPI App:"));form.add(Box.createVerticalStrut(4));form.add(appBox);form.add(Box.createVerticalStrut(10));
        form.add(makeLbl("UPI ID (VPA):"));form.add(Box.createVerticalStrut(4));form.add(upiIdF);form.add(Box.createVerticalStrut(2));form.add(hint);
        form.add(Box.createVerticalStrut(14));form.add(errLbl);form.add(Box.createVerticalStrut(8));form.add(payBtn);form.add(Box.createVerticalStrut(8));form.add(backBtn);
        payBtn.addActionListener(e->{
            String upiId=upiIdF.getText().trim();String appName=(String)appBox.getSelectedItem();
            if(upiId.isEmpty()){errLbl.setText("✗ Please enter your UPI ID.");return;}
            if(!upiId.contains("@")){errLbl.setText("✗ UPI ID must contain '@' (e.g. name@okaxis).");return;}
            payBtn.setEnabled(false);errLbl.setForeground(Theme.WARNING);errLbl.setText("⏳ Sending request to "+appName+"...");
            javax.swing.Timer timer=new javax.swing.Timer(2000,ev->{try{String result=placeOrder(cid,coupon,"Online Payment (UPI)");dialog.dispose();msg.setForeground(Theme.SUCCESS);msg.setText(result);showOrderSuccessDialog("✅  UPI Payment Successful!",result+"\n\nPayment Method : UPI via "+appName+"\nUPI ID         : "+upiId+"\n\nThank you for shopping with ShopEasy! 🛒");}catch(Exception ex){payBtn.setEnabled(true);errLbl.setForeground(Theme.DANGER);errLbl.setText("✗ "+ex.getMessage());}});
            timer.setRepeats(false);timer.start();
        });
        panel.add(form,BorderLayout.CENTER);dialog.add(panel);dialog.setVisible(true);
    }

    JPanel makePayCard(String icon,String title,String subtitle,Border border){
        JPanel card=new JPanel();card.setBackground(DarkMode.bgCard());card.setBorder(BorderFactory.createCompoundBorder(border,new EmptyBorder(22,16,22,16)));card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JLabel ico=new JLabel(icon,SwingConstants.CENTER);ico.setFont(new Font("Segoe UI Emoji",Font.PLAIN,36));ico.setAlignmentX(CENTER_ALIGNMENT);
        JLabel ttl=new JLabel(title,SwingConstants.CENTER);ttl.setFont(Theme.FONT_HEADING);ttl.setForeground(DarkMode.textMain());ttl.setAlignmentX(CENTER_ALIGNMENT);
        JLabel sub=new JLabel(subtitle,SwingConstants.CENTER);sub.setFont(Theme.FONT_SMALL);sub.setForeground(DarkMode.textMuted());sub.setAlignmentX(CENTER_ALIGNMENT);
        card.add(ico);card.add(Box.createVerticalStrut(8));card.add(ttl);card.add(Box.createVerticalStrut(4));card.add(sub);
        return card;
    }

    void repaintChildren(JPanel p,Color bg){for(Component c:p.getComponents())c.setBackground(bg);p.repaint();}

    void showOrderSuccessDialog(String title,String message){
        JDialog d=new JDialog(this,title,true);d.setSize(480,300);d.setLocationRelativeTo(this);d.setResizable(false);
        JPanel p=new JPanel(new BorderLayout());p.setBackground(DarkMode.bgMain());p.setBorder(new EmptyBorder(24,36,24,36));
        JLabel icon=new JLabel("✅",SwingConstants.CENTER);icon.setFont(new Font("Segoe UI Emoji",Font.PLAIN,40));
        JLabel titleLbl=new JLabel(title,SwingConstants.CENTER);titleLbl.setFont(Theme.FONT_TITLE);titleLbl.setForeground(Theme.SUCCESS);
        JTextArea area=new JTextArea(message);area.setEditable(false);area.setBackground(DarkMode.bgCard());area.setForeground(DarkMode.textMuted());area.setFont(Theme.FONT_BODY);area.setLineWrap(true);area.setWrapStyleWord(true);area.setBorder(new EmptyBorder(10,12,10,12));
        JScrollPane sc=new JScrollPane(area);sc.setBorder(new LineBorder(DarkMode.border(),1,true));
        SBtn okBtn=new SBtn("OK  👍",Theme.SUCCESS,new Color(34,180,120));okBtn.addActionListener(ev->d.dispose());
        JPanel bot=new JPanel(new FlowLayout(FlowLayout.CENTER));bot.setBackground(DarkMode.bgMain());bot.add(okBtn);
        JPanel top=new JPanel();top.setBackground(DarkMode.bgMain());top.setLayout(new BoxLayout(top,BoxLayout.Y_AXIS));
        icon.setAlignmentX(CENTER_ALIGNMENT);titleLbl.setAlignmentX(CENTER_ALIGNMENT);
        top.add(icon);top.add(Box.createVerticalStrut(4));top.add(titleLbl);top.add(Box.createVerticalStrut(10));
        p.add(top,BorderLayout.NORTH);p.add(sc,BorderLayout.CENTER);p.add(bot,BorderLayout.SOUTH);
        d.add(p);d.setVisible(true);
    }

    // =====================================================================
    // --- My Orders ---
    // =====================================================================
    JPanel buildCustOrders(int cid){
        JPanel panel=new JPanel(new BorderLayout());panel.setBackground(DarkMode.bgMain());panel.setBorder(new EmptyBorder(24,28,16,28));
        JLabel heading=makeHeading("\uD83D\uDCE6 My Orders & Track Status");
        String[] cols={"Order ID","Total (₹)","Final (₹)","Payment","Status","Date"};
        DefaultTableModel model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        STable table=new STable(model);
        try(Connection con=DBConnection.getConnection()){
            PreparedStatement ps=con.prepareStatement("SELECT * FROM orders WHERE customer_id=?");
            ps.setInt(1,cid);ResultSet rs=ps.executeQuery();
            while(rs.next())model.addRow(new Object[]{rs.getInt("order_id"),String.format("₹%.2f",rs.getDouble("total_amount")),String.format("₹%.2f",rs.getDouble("final_amount")),safeCol(rs,"payment_mode","—"),safeCol(rs,"status","Pending"),rs.getTimestamp("order_date")});
        }catch(Exception e){showErr(e.getMessage());}
        JScrollPane scroll=styledScroll(table);
        JPanel ctrlPanel=new JPanel(new FlowLayout(FlowLayout.LEFT,10,8));ctrlPanel.setBackground(DarkMode.bgMain());
        SField oidF=new SField(8);oidF.setPreferredSize(new Dimension(100,34));
        SBtn cancelBtn=new SBtn("Cancel Order",Theme.DANGER,new Color(220,80,80));
        SBtn refreshBtn=new SBtn("↺ Refresh",new Color(40,55,70),new Color(50,70,90));
        JLabel msg=new JLabel(" ");msg.setFont(Theme.FONT_SMALL);
        table.getSelectionModel().addListSelectionListener(ev->{int r=table.getSelectedRow();if(r>=0)oidF.setText(model.getValueAt(r,0).toString());});
        Runnable reloadOrders=()->{
            model.setRowCount(0);
            try(Connection con=DBConnection.getConnection()){
                PreparedStatement ps=con.prepareStatement("SELECT * FROM orders WHERE customer_id=?");
                ps.setInt(1,cid);ResultSet rs=ps.executeQuery();
                while(rs.next())model.addRow(new Object[]{rs.getInt("order_id"),String.format("₹%.2f",rs.getDouble("total_amount")),String.format("₹%.2f",rs.getDouble("final_amount")),safeCol(rs,"payment_mode","—"),safeCol(rs,"status","Pending"),rs.getTimestamp("order_date")});
            }catch(Exception ex){showErr(ex.getMessage());}
        };
        cancelBtn.addActionListener(e->{
            try(Connection con=DBConnection.getConnection()){
                int oid=Integer.parseInt(oidF.getText().trim());
                PreparedStatement vp=con.prepareStatement("SELECT customer_id FROM orders WHERE order_id=?");vp.setInt(1,oid);ResultSet vr=vp.executeQuery();
                if(!vr.next()||vr.getInt("customer_id")!=cid){msg.setForeground(Theme.DANGER);msg.setText("✗ Not your order!");return;}
                restoreStock(oid);
                con.prepareStatement("DELETE FROM order_items WHERE order_id="+oid).executeUpdate();
                con.prepareStatement("DELETE FROM billing WHERE order_id="+oid).executeUpdate();
                con.prepareStatement("DELETE FROM orders WHERE order_id="+oid).executeUpdate();
                msg.setForeground(Theme.SUCCESS);msg.setText("✓ Order #"+oid+" cancelled!");reloadOrders.run();
            }catch(Exception ex){msg.setForeground(Theme.DANGER);msg.setText("✗ "+ex.getMessage());}
        });
        refreshBtn.addActionListener(e->reloadOrders.run());
        ctrlPanel.add(makeLbl("Order ID:"));ctrlPanel.add(oidF);ctrlPanel.add(cancelBtn);ctrlPanel.add(refreshBtn);ctrlPanel.add(msg);
        panel.add(heading,BorderLayout.NORTH);panel.add(scroll,BorderLayout.CENTER);panel.add(ctrlPanel,BorderLayout.SOUTH);
        return panel;
    }

    // =====================================================================
    // --- My Profile ---
    // =====================================================================
    JPanel buildCustProfile(int cid){
        JPanel outer=new JPanel(new GridBagLayout());outer.setBackground(DarkMode.bgMain());
        JPanel card=new JPanel();card.setBackground(DarkMode.bgCard());
        card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(DarkMode.border(),1,true),new EmptyBorder(32,44,32,44)));
        card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));
        JLabel heading=makeHeading("👤 My Profile");heading.setAlignmentX(CENTER_ALIGNMENT);
        JLabel[] labels=new JLabel[6];
        for(int i=0;i<6;i++){labels[i]=new JLabel("—");labels[i].setForeground(DarkMode.textMain());labels[i].setFont(Theme.FONT_BODY);}
        try(Connection con=DBConnection.getConnection()){
            PreparedStatement ps=con.prepareStatement("SELECT * FROM customers WHERE customer_id=?");
            ps.setInt(1,cid);ResultSet rs=ps.executeQuery();
            if(rs.next()){
                labels[0].setText("👤  Name:     "+safeCol(rs,"name","—"));
                labels[1].setText("📧  Email:    "+safeCol(rs,"email","—"));
                labels[2].setText("📱  Mobile:   "+safeCol(rs,"mobile","—"));
                labels[3].setText("🏠  Address:  "+safeCol(rs,"address","—"));
                labels[4].setText("📮  Pin Code: "+safeCol(rs,"pincode","—"));
                labels[5].setText("🔑  Username: "+safeCol(rs,"username","—"));
            }
        }catch(Exception e){showErr(e.getMessage());}
        card.add(heading);card.add(Box.createVerticalStrut(16));
        JSeparator s=new JSeparator();s.setForeground(DarkMode.border());s.setMaximumSize(new Dimension(340,1));s.setAlignmentX(CENTER_ALIGNMENT);
        card.add(s);card.add(Box.createVerticalStrut(16));
        for(JLabel l:labels){card.add(l);card.add(Box.createVerticalStrut(12));}
        outer.add(card);
        return outer;
    }

    // =====================================================================
    // --- Feedback ---
    // =====================================================================
    JPanel buildFeedbackPanel(int cid){
        JPanel outer=new JPanel(new GridBagLayout());outer.setBackground(DarkMode.bgMain());
        JPanel card=new JPanel();card.setBackground(DarkMode.bgCard());
        card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(DarkMode.border(),1,true),new EmptyBorder(30,44,30,44)));
        card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));
        JLabel heading=makeHeading("📩 Contact / Feedback");heading.setAlignmentX(CENTER_ALIGNMENT);
        JLabel sub=new JLabel("Send a message or feedback to the Admin");sub.setFont(Theme.FONT_SMALL);sub.setForeground(DarkMode.textMuted());sub.setAlignmentX(CENTER_ALIGNMENT);
        SField subjectF=new SField(30);subjectF.setMaximumSize(new Dimension(420,36));
        JTextArea msgArea=new JTextArea(6,30);msgArea.setBackground(DarkMode.bgInput());msgArea.setForeground(DarkMode.textMain());msgArea.setCaretColor(DarkMode.textMain());msgArea.setFont(Theme.FONT_BODY);msgArea.setLineWrap(true);msgArea.setWrapStyleWord(true);
        JScrollPane ms=new JScrollPane(msgArea);ms.setBorder(new LineBorder(DarkMode.border(),1,true));ms.setMaximumSize(new Dimension(420,120));ms.setAlignmentX(CENTER_ALIGNMENT);
        SBtn sendBtn=new SBtn("Send Feedback");sendBtn.setAlignmentX(CENTER_ALIGNMENT);sendBtn.setMaximumSize(new Dimension(420,40));
        JLabel res=new JLabel(" ");res.setFont(Theme.FONT_SMALL);res.setAlignmentX(CENTER_ALIGNMENT);
        sendBtn.addActionListener(e->{
            if(subjectF.getText().trim().isEmpty()||msgArea.getText().trim().isEmpty()){res.setForeground(Theme.DANGER);res.setText("✗ Please fill subject and message.");return;}
            try(Connection con=DBConnection.getConnection()){
                PreparedStatement ps=con.prepareStatement("INSERT INTO feedback(customer_id,subject,message) VALUES(?,?,?)");
                ps.setInt(1,cid);ps.setString(2,subjectF.getText().trim());ps.setString(3,msgArea.getText().trim());ps.executeUpdate();
                res.setForeground(Theme.SUCCESS);res.setText("✓ Feedback sent successfully!");subjectF.setText("");msgArea.setText("");
            }catch(Exception ex){res.setForeground(Theme.DANGER);res.setText("✗ "+ex.getMessage());}
        });
        card.add(heading);card.add(Box.createVerticalStrut(4));card.add(sub);card.add(Box.createVerticalStrut(20));
        card.add(makeLbl("Subject:"));card.add(Box.createVerticalStrut(4));card.add(subjectF);card.add(Box.createVerticalStrut(12));
        card.add(makeLbl("Message:"));card.add(Box.createVerticalStrut(4));card.add(ms);card.add(Box.createVerticalStrut(16));
        card.add(sendBtn);card.add(Box.createVerticalStrut(8));card.add(res);
        outer.add(card);
        return outer;
    }

    // =====================================================================
    // --- Coupons ---
    // =====================================================================
    JPanel buildCouponsView(){
        JPanel panel=new JPanel(new BorderLayout());panel.setBackground(DarkMode.bgMain());panel.setBorder(new EmptyBorder(24,28,16,28));
        JLabel heading=makeHeading("🏷 Available Coupons");
        String[] cols={"Code","Discount %","Min Purchase (₹)"};
        DefaultTableModel model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        STable table=new STable(model);
        try(Connection con=DBConnection.getConnection()){
            ResultSet rs=con.createStatement().executeQuery("SELECT * FROM coupons WHERE is_active=true");
            while(rs.next())model.addRow(new Object[]{rs.getString("coupon_code"),rs.getDouble("discount_percent")+"%","₹"+rs.getDouble("min_purchase_amount")});
        }catch(Exception e){showErr(e.getMessage());}
        JScrollPane scroll=styledScroll(table);
        JLabel hint=new JLabel("💡 Copy a coupon code and apply it in the Cart when placing your order.");
        hint.setFont(Theme.FONT_SMALL);hint.setForeground(DarkMode.textMuted());hint.setBorder(new EmptyBorder(10,0,0,0));
        panel.add(heading,BorderLayout.NORTH);panel.add(scroll,BorderLayout.CENTER);panel.add(hint,BorderLayout.SOUTH);
        return panel;
    }

    // =====================================================================
    // ADMIN DASHBOARD (unchanged)
    // =====================================================================
    JPanel buildAdminDashboard(){
        JPanel root=new JPanel(new BorderLayout());root.setBackground(DarkMode.bgMain());
        JPanel sidebar=new JPanel();
        sidebar.setBackground(DarkMode.isDark?new Color(16,12,28):new Color(245,243,255));
        sidebar.setPreferredSize(new Dimension(245,0));sidebar.setBorder(new MatteBorder(0,0,0,2,new Color(196,181,253)));
        sidebar.setLayout(new BoxLayout(sidebar,BoxLayout.Y_AXIS));
        JLabel logoLbl=new JLabel("\uD83D\uDECD\uFE0F ShopEasy");logoLbl.setFont(new Font("Segoe UI",Font.BOLD,18));logoLbl.setForeground(new Color(91,33,182));logoLbl.setBorder(new EmptyBorder(24,20,4,20));logoLbl.setAlignmentX(LEFT_ALIGNMENT);
        JLabel roleLbl=new JLabel("⚙ Administrator");roleLbl.setFont(Theme.FONT_SMALL);roleLbl.setForeground(new Color(124,58,237));roleLbl.setBorder(new EmptyBorder(0,20,16,20));roleLbl.setAlignmentX(LEFT_ALIGNMENT);
        CardLayout dc=new CardLayout();JPanel content=new JPanel(dc);content.setBackground(DarkMode.bgMain());
        content.add(buildAdminStats(),"STATS");content.add(buildAdminProducts(),"PRODUCTS");
        content.add(buildAdminOrders(),"ORDERS");content.add(buildAdminCoupons(),"COUPONS");
        content.add(buildAdminCustomers(),"CUSTOMERS");content.add(buildAdminFeedback(),"FEEDBACK");
        String[][] nav={{"📊","Dashboard","STATS"},{"🏪","Products","PRODUCTS"},{"📦","Orders & Shipping","ORDERS"},{"🏷","Coupons","COUPONS"},{"👥","Customers","CUSTOMERS"},{"📩","Customer Feedback","FEEDBACK"}};
        sidebar.add(logoLbl);sidebar.add(roleLbl);sidebar.add(makeSep());sidebar.add(Box.createVerticalStrut(8));
        for(String[] n:nav){JButton btn=makeSidebarBtn(n[0]+"  "+n[1]);btn.addActionListener(e->dc.show(content,n[2]));sidebar.add(btn);}
        sidebar.add(Box.createVerticalStrut(10));sidebar.add(makeSep());sidebar.add(Box.createVerticalStrut(6));
        SBtn dmToggle=new SBtn(DarkMode.isDark?"☀ Light Mode":"🌙 Dark Mode",new Color(50,60,80),new Color(70,85,110));
        dmToggle.setFont(new Font("Segoe UI Emoji",Font.BOLD,11));dmToggle.setAlignmentX(LEFT_ALIGNMENT);dmToggle.setMaximumSize(new Dimension(195,34));
        dmToggle.addActionListener(e->{DarkMode.isDark=!DarkMode.isDark;mainPanel.removeAll();mainPanel.add(buildHomeScreen(),"HOME");mainPanel.add(buildCustomerLoginScreen(),"CUST_LOGIN");mainPanel.add(buildRegisterScreen(),"REGISTER");mainPanel.add(buildAdminLoginScreen(),"ADMIN_LOGIN");JPanel nd=buildAdminDashboard();mainPanel.add(nd,"ADMIN_DASH");mainPanel.revalidate();mainPanel.repaint();cardLayout.show(mainPanel,"ADMIN_DASH");});
        JPanel dmRow=new JPanel(new FlowLayout(FlowLayout.LEFT,12,4));dmRow.setBackground(DarkMode.isDark?new Color(16,12,28):new Color(245,243,255));dmRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,46));dmRow.add(dmToggle);sidebar.add(dmRow);
        sidebar.add(Box.createVerticalGlue());
        SBtn logoutBtn=new SBtn("Logout 🚪",new Color(251,113,133),new Color(244,63,94));logoutBtn.setAlignmentX(CENTER_ALIGNMENT);logoutBtn.setMaximumSize(new Dimension(195,36));
        logoutBtn.addActionListener(e->cardLayout.show(mainPanel,"HOME"));
        sidebar.add(logoutBtn);sidebar.add(Box.createVerticalStrut(20));
        root.add(sidebar,BorderLayout.WEST);root.add(content,BorderLayout.CENTER);
        return root;
    }

    JPanel buildAdminStats(){
        JPanel panel=new JPanel(new BorderLayout());panel.setBackground(DarkMode.bgMain());panel.setBorder(new EmptyBorder(32,36,32,36));
        JLabel heading=makeHeading("📊 Admin Dashboard");heading.setBorder(new EmptyBorder(0,0,20,0));
        JPanel cards=new JPanel(new FlowLayout(FlowLayout.LEFT,20,10));cards.setBackground(DarkMode.bgMain());
        String ts="₹0",to="0",tp="0",tl=String.valueOf(SessionManager.getLoggedInCount());
        try(Connection con=DBConnection.getConnection()){
            ResultSet r1=con.createStatement().executeQuery("SELECT SUM(final_amount) as s FROM orders");if(r1.next())ts=String.format("₹%.2f",r1.getDouble("s"));
            ResultSet r2=con.createStatement().executeQuery("SELECT COUNT(*) as c FROM orders");if(r2.next())to=String.valueOf(r2.getInt("c"));
            ResultSet r3=con.createStatement().executeQuery("SELECT COUNT(*) as c FROM products");if(r3.next())tp=String.valueOf(r3.getInt("c"));
        }catch(Exception ignored){}
        cards.add(statCard("💰 Total Sales",ts,Theme.SUCCESS));cards.add(statCard("📦 Total Orders",to,Theme.ACCENT));
        cards.add(statCard("🏪 Products",tp,new Color(251,146,60)));cards.add(statCard("👥 Online Now",tl,Theme.WARNING));
        panel.add(heading,BorderLayout.NORTH);panel.add(cards,BorderLayout.CENTER);
        return panel;
    }

    JPanel statCard(String lbl,String val,Color accent){
        JPanel c=new JPanel();c.setBackground(DarkMode.bgCard());c.setPreferredSize(new Dimension(230,160));
        c.setBorder(BorderFactory.createCompoundBorder(new LineBorder(accent,1,true),new EmptyBorder(24,20,24,20)));c.setLayout(new BoxLayout(c,BoxLayout.Y_AXIS));
        JLabel l=new JLabel(lbl);l.setFont(Theme.FONT_SMALL);l.setForeground(DarkMode.textMuted());l.setAlignmentX(CENTER_ALIGNMENT);
        JLabel v=new JLabel(val);v.setFont(new Font("Segoe UI",Font.BOLD,24));v.setForeground(accent);v.setAlignmentX(CENTER_ALIGNMENT);
        c.add(l);c.add(Box.createVerticalStrut(8));c.add(v);return c;
    }

    JPanel buildAdminProducts(){
        JPanel panel=new JPanel(new BorderLayout());panel.setBackground(DarkMode.bgMain());panel.setBorder(new EmptyBorder(20,24,12,24));
        JLabel heading=makeHeading("🏪 Manage Products");
        JPanel sb3=new JPanel(new FlowLayout(FlowLayout.LEFT,8,6));sb3.setBackground(DarkMode.bgMain());
        SField sf3=new SField(20);sf3.setPreferredSize(new Dimension(220,34));
        SBtn ss3=new SBtn("Search",new Color(40,55,80),new Color(55,75,110));SBtn sc3=new SBtn("Clear",new Color(40,44,68),new Color(55,60,90));SBtn sr3=new SBtn("↺ Refresh",new Color(40,55,70),new Color(50,70,90));
        JLabel am=new JLabel(" ");am.setFont(Theme.FONT_SMALL);
        sb3.add(makeLbl("Search:"));sb3.add(sf3);sb3.add(ss3);sb3.add(sc3);sb3.add(sr3);sb3.add(am);
        String[] aCats={"All","Men","Women","Electronics","Other"};final String[] aAct={"All"};
        JPanel acb=new JPanel(new FlowLayout(FlowLayout.LEFT,6,4));acb.setBackground(DarkMode.bgMain());
        JButton[] acBtns=new JButton[aCats.length];
        JPanel gp3=new JPanel(new WrapLayout(FlowLayout.LEFT,16,16));gp3.setBackground(DarkMode.bgMain());
        JScrollPane gs3=new JScrollPane(gp3);gs3.getViewport().setBackground(DarkMode.bgMain());gs3.setBorder(new LineBorder(DarkMode.border(),1,true));gs3.getVerticalScrollBar().setUnitIncrement(20);
        JPanel form3=new JPanel(new GridBagLayout());form3.setBackground(DarkMode.bgCard());form3.setBorder(BorderFactory.createCompoundBorder(new LineBorder(DarkMode.border(),1),new EmptyBorder(10,14,10,14)));
        GridBagConstraints gbc=new GridBagConstraints();gbc.insets=new Insets(4,6,4,6);gbc.fill=GridBagConstraints.HORIZONTAL;
        SField iF=new SField(5);iF.setPreferredSize(new Dimension(60,32));SField nF=new SField(14);nF.setPreferredSize(new Dimension(160,32));
        SField pF=new SField(8);pF.setPreferredSize(new Dimension(95,32));SField stF=new SField(6);stF.setPreferredSize(new Dimension(75,32));
        String[] co={"Men","Women","Electronics","Other"};JComboBox<String> cb3=new JComboBox<>(co);
        cb3.setBackground(DarkMode.bgInput());cb3.setForeground(DarkMode.textMain());cb3.setFont(Theme.FONT_BODY);cb3.setPreferredSize(new Dimension(130,32));
        JLabel fm3=new JLabel(" ");fm3.setFont(Theme.FONT_SMALL);
        SBtn ab3=new SBtn("Add",Theme.SUCCESS,new Color(34,180,120));SBtn ub3=new SBtn("Update",DarkMode.accent(),DarkMode.accentH());SBtn db3=new SBtn("Delete",Theme.DANGER,new Color(220,80,80));
        gbc.gridx=0;gbc.gridy=0;
        form3.add(makeLbl("ID:"),gbc);gbc.gridx++;form3.add(iF,gbc);gbc.gridx++;form3.add(makeLbl("Name:"),gbc);gbc.gridx++;form3.add(nF,gbc);gbc.gridx++;
        form3.add(makeLbl("Price:"),gbc);gbc.gridx++;form3.add(pF,gbc);gbc.gridx++;form3.add(makeLbl("Stock:"),gbc);gbc.gridx++;form3.add(stF,gbc);gbc.gridx++;
        form3.add(makeLbl("Category:"),gbc);gbc.gridx++;form3.add(cb3,gbc);gbc.gridx++;form3.add(ab3,gbc);gbc.gridx++;form3.add(ub3,gbc);gbc.gridx++;form3.add(db3,gbc);gbc.gridx++;form3.add(fm3,gbc);
        Runnable[] al3={null};
        al3[0]=()->{gp3.removeAll();String k3=sf3.getText().trim();boolean aC=aAct[0].equals("All"),hK=!k3.isEmpty();
            try(Connection con=DBConnection.getConnection()){PreparedStatement ps;
                if(aC&&!hK)ps=con.prepareStatement("SELECT * FROM products ORDER BY category,product_id");
                else if(!aC&&!hK){ps=con.prepareStatement("SELECT * FROM products WHERE category=? ORDER BY product_id");ps.setString(1,aAct[0]);}
                else if(aC&&hK){ps=con.prepareStatement("SELECT * FROM products WHERE name LIKE ? ORDER BY product_id");ps.setString(1,"%"+k3+"%");}
                else{ps=con.prepareStatement("SELECT * FROM products WHERE category=? AND name LIKE ? ORDER BY product_id");ps.setString(1,aAct[0]);ps.setString(2,"%"+k3+"%");}
                ResultSet rs=ps.executeQuery();while(rs.next()){String c3="";try{c3=rs.getString("category");if(c3==null)c3="";}catch(Exception ig){}gp3.add(buildAdminProductCard2(rs.getInt("product_id"),rs.getString("name"),rs.getDouble("price"),rs.getInt("stock"),c3,iF,nF,pF,stF,cb3));}
            }catch(Exception ex){fm3.setForeground(Theme.DANGER);fm3.setText("✗ "+ex.getMessage());}
            gp3.revalidate();gp3.repaint();};
        for(int i=0;i<aCats.length;i++){final String ac=aCats[i];JButton ab=new JButton(ac);ab.setFont(new Font("Segoe UI",Font.BOLD,12));ab.setForeground(DarkMode.textMain());ab.setBackground(i==0?DarkMode.accent():DarkMode.bgCard());ab.setFocusPainted(false);ab.setBorderPainted(false);ab.setOpaque(true);ab.setPreferredSize(new Dimension(110,34));acBtns[i]=ab;acb.add(ab);ab.addActionListener(e->{aAct[0]=ac;for(JButton b:acBtns)if(b!=null)b.setBackground(DarkMode.bgCard());ab.setBackground(DarkMode.accent());al3[0].run();});}
        ss3.addActionListener(e->al3[0].run());sc3.addActionListener(e->{sf3.setText("");al3[0].run();});sr3.addActionListener(e->al3[0].run());
        ab3.addActionListener(e->{try(Connection con=DBConnection.getConnection()){PreparedStatement ps=con.prepareStatement("INSERT INTO products(name,price,stock,category) VALUES(?,?,?,?)");ps.setString(1,nF.getText());ps.setDouble(2,Double.parseDouble(pF.getText()));ps.setInt(3,Integer.parseInt(stF.getText()));ps.setString(4,(String)cb3.getSelectedItem());ps.executeUpdate();fm3.setForeground(Theme.SUCCESS);fm3.setText("✓ Added!");al3[0].run();}catch(Exception ex){fm3.setForeground(Theme.DANGER);fm3.setText("✗ "+ex.getMessage());}});
        ub3.addActionListener(e->{try(Connection con=DBConnection.getConnection()){PreparedStatement ps=con.prepareStatement("UPDATE products SET name=?,price=?,stock=?,category=? WHERE product_id=?");ps.setString(1,nF.getText());ps.setDouble(2,Double.parseDouble(pF.getText()));ps.setInt(3,Integer.parseInt(stF.getText()));ps.setString(4,(String)cb3.getSelectedItem());ps.setInt(5,Integer.parseInt(iF.getText()));ps.executeUpdate();fm3.setForeground(Theme.SUCCESS);fm3.setText("✓ Updated!");al3[0].run();}catch(Exception ex){fm3.setForeground(Theme.DANGER);fm3.setText("✗ "+ex.getMessage());}});
        db3.addActionListener(e->{try(Connection con=DBConnection.getConnection()){con.prepareStatement("DELETE FROM products WHERE product_id="+Integer.parseInt(iF.getText())).executeUpdate();fm3.setForeground(Theme.SUCCESS);fm3.setText("✓ Deleted!");al3[0].run();}catch(Exception ex){fm3.setForeground(Theme.DANGER);fm3.setText("✗ "+ex.getMessage());}});
        al3[0].run();
        JPanel tn3=new JPanel(new BorderLayout());tn3.setBackground(DarkMode.bgMain());tn3.add(heading,BorderLayout.NORTH);tn3.add(sb3,BorderLayout.CENTER);tn3.add(acb,BorderLayout.SOUTH);
        panel.add(tn3,BorderLayout.NORTH);panel.add(gs3,BorderLayout.CENTER);panel.add(form3,BorderLayout.SOUTH);
        return panel;
    }

    JPanel buildAdminProductCard2(int pid,String name,double price,int stock,String category,SField idF,SField nameF,SField priceF,SField stockF,JComboBox<String> catBox){
        JPanel card=new JPanel(new BorderLayout());card.setBackground(DarkMode.bgCard());card.setPreferredSize(new Dimension(210,370));card.setMaximumSize(new Dimension(210,370));
        card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(DarkMode.border(),1,true),new EmptyBorder(0,0,0,0)));card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JPanel imgP=new JPanel(new BorderLayout()){protected void paintComponent(Graphics g){Graphics2D g2=(Graphics2D)g.create();if(DarkMode.isDark)g2.setPaint(new GradientPaint(0,0,new Color(20,40,30),0,getHeight(),new Color(15,30,22)));else g2.setPaint(new GradientPaint(0,0,new Color(209,250,229),0,getHeight(),new Color(167,243,208)));g2.fillRect(0,0,getWidth(),getHeight());g2.dispose();super.paintComponent(g);}};
        imgP.setOpaque(false);imgP.setPreferredSize(new Dimension(210,138));
        ImageIcon ic=null;for(String ext:new String[]{"jpg","jpeg","png","gif"}){java.io.File f=new java.io.File("images/"+pid+"."+ext);if(f.exists()){Image sc=new ImageIcon(f.getAbsolutePath()).getImage().getScaledInstance(210,138,Image.SCALE_SMOOTH);ic=new ImageIcon(sc);break;}}
        if(ic!=null)imgP.add(new JLabel(ic,SwingConstants.CENTER),BorderLayout.CENTER);
        else{JPanel ph=new JPanel(new GridBagLayout());ph.setOpaque(false);JLabel el=new JLabel(getProductEmoji(name));el.setFont(new Font("Segoe UI Emoji",Font.PLAIN,52));ph.add(el);imgP.add(ph,BorderLayout.CENTER);}
        JLabel sb=new JLabel(stock>0?"  ✔ In Stock ("+stock+")  ":"  ✘ Out of Stock  ",SwingConstants.CENTER);sb.setFont(new Font("Segoe UI",Font.BOLD,10));sb.setForeground(Color.WHITE);sb.setOpaque(true);sb.setBackground(stock>0?new Color(30,110,65):new Color(140,40,40));sb.setPreferredSize(new Dimension(210,22));imgP.add(sb,BorderLayout.SOUTH);
        JPanel inf=new JPanel();inf.setBackground(DarkMode.bgCard());inf.setLayout(new BoxLayout(inf,BoxLayout.Y_AXIS));inf.setBorder(new EmptyBorder(8,10,10,10));
        JLabel cb=new JLabel(" "+(category.isEmpty()?"--":category)+" ");cb.setFont(new Font("Segoe UI",Font.BOLD,10));cb.setForeground(Color.WHITE);cb.setOpaque(true);cb.setBackground(getCategoryColor(category));cb.setAlignmentX(LEFT_ALIGNMENT);
        JLabel idL=new JLabel("ID: "+pid);idL.setForeground(DarkMode.textMuted());idL.setFont(Theme.FONT_SMALL);idL.setAlignmentX(LEFT_ALIGNMENT);
        JLabel nL=new JLabel("<html><div style='width:170px'><b>"+name+"</b></div></html>");nL.setForeground(DarkMode.textMain());nL.setFont(new Font("Segoe UI",Font.BOLD,13));nL.setAlignmentX(LEFT_ALIGNMENT);
        JLabel prL=new JLabel(String.format("₹ %.2f",price));prL.setForeground(Theme.WARNING);prL.setFont(new Font("Segoe UI",Font.BOLD,15));prL.setAlignmentX(LEFT_ALIGNMENT);
        SBtn selBtn=new SBtn("✏  Select to Edit/Delete",new Color(40,55,90),new Color(55,75,120));selBtn.setFont(new Font("Segoe UI",Font.BOLD,11));selBtn.setPreferredSize(new Dimension(188,32));selBtn.setAlignmentX(LEFT_ALIGNMENT);
        selBtn.addActionListener(e->{idF.setText(String.valueOf(pid));nameF.setText(name);priceF.setText(String.format("%.2f",price));stockF.setText(String.valueOf(stock));for(int i=0;i<catBox.getItemCount();i++)if(catBox.getItemAt(i).equalsIgnoreCase(category)){catBox.setSelectedIndex(i);break;}card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(DarkMode.accent(),2,true),new EmptyBorder(0,0,0,0)));});
        inf.add(cb);inf.add(Box.createVerticalStrut(3));inf.add(idL);inf.add(Box.createVerticalStrut(2));inf.add(nL);inf.add(Box.createVerticalStrut(4));inf.add(prL);inf.add(Box.createVerticalStrut(8));inf.add(selBtn);
        card.add(imgP,BorderLayout.NORTH);card.add(inf,BorderLayout.CENTER);
        return card;
    }

    JPanel buildAdminOrders(){
        JPanel panel=new JPanel(new BorderLayout());panel.setBackground(DarkMode.bgMain());panel.setBorder(new EmptyBorder(24,28,16,28));
        JLabel heading=makeHeading("📦 Orders — View & Ship");
        String[] cols={"Order ID","Customer ID","Total (₹)","Final (₹)","Payment","Status","Date"};
        DefaultTableModel model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        STable table=new STable(model);
        Runnable reload=()->{model.setRowCount(0);try(Connection con=DBConnection.getConnection()){ResultSet rs=con.createStatement().executeQuery("SELECT * FROM orders");while(rs.next())model.addRow(new Object[]{rs.getInt("order_id"),rs.getInt("customer_id"),String.format("₹%.2f",rs.getDouble("total_amount")),String.format("₹%.2f",rs.getDouble("final_amount")),safeCol(rs,"payment_mode","—"),safeCol(rs,"status","Pending"),rs.getTimestamp("order_date")});}catch(Exception ex){showErr(ex.getMessage());}};
        reload.run();JScrollPane scroll=styledScroll(table);
        JPanel ctrl=new JPanel(new FlowLayout(FlowLayout.LEFT,10,8));ctrl.setBackground(DarkMode.bgMain());
        SField oidF=new SField(8);oidF.setPreferredSize(new Dimension(100,34));
        SBtn cancelBtn=new SBtn("Cancel Order",Theme.DANGER,new Color(220,80,80));SBtn shipBtn=new SBtn("Mark Shipped ✈",new Color(30,100,60),new Color(40,130,80));SBtn refBtn=new SBtn("↺ Refresh",new Color(40,55,70),new Color(50,70,90));
        JLabel msg=new JLabel(" ");msg.setFont(Theme.FONT_SMALL);
        table.getSelectionModel().addListSelectionListener(ev->{int r=table.getSelectedRow();if(r>=0)oidF.setText(model.getValueAt(r,0).toString());});
        cancelBtn.addActionListener(e->{try{int oid=Integer.parseInt(oidF.getText().trim());restoreStock(oid);try(Connection con=DBConnection.getConnection()){con.prepareStatement("DELETE FROM order_items WHERE order_id="+oid).executeUpdate();con.prepareStatement("DELETE FROM billing WHERE order_id="+oid).executeUpdate();con.prepareStatement("DELETE FROM orders WHERE order_id="+oid).executeUpdate();}msg.setForeground(Theme.SUCCESS);msg.setText("✓ Order #"+oid+" cancelled!");reload.run();}catch(Exception ex){msg.setForeground(Theme.DANGER);msg.setText("✗ "+ex.getMessage());}});
        shipBtn.addActionListener(e->{try{int oid=Integer.parseInt(oidF.getText().trim());try(Connection con=DBConnection.getConnection()){PreparedStatement ps=con.prepareStatement("UPDATE orders SET status='Shipped' WHERE order_id=?");ps.setInt(1,oid);ps.executeUpdate();}msg.setForeground(Theme.SUCCESS);msg.setText("✓ Order #"+oid+" marked Shipped!");reload.run();}catch(Exception ex){msg.setForeground(Theme.DANGER);msg.setText("✗ "+ex.getMessage());}});
        refBtn.addActionListener(e->reload.run());
        ctrl.add(makeLbl("Order ID:"));ctrl.add(oidF);ctrl.add(cancelBtn);ctrl.add(shipBtn);ctrl.add(refBtn);ctrl.add(msg);
        panel.add(heading,BorderLayout.NORTH);panel.add(scroll,BorderLayout.CENTER);panel.add(ctrl,BorderLayout.SOUTH);
        return panel;
    }

    JPanel buildAdminCoupons(){
        JPanel panel=new JPanel(new BorderLayout());panel.setBackground(DarkMode.bgMain());panel.setBorder(new EmptyBorder(24,28,16,28));
        JLabel heading=makeHeading("🏷 Manage Coupons");
        String[] cols={"ID","Code","Discount %","Min Purchase","Active"};
        DefaultTableModel model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        STable table=new STable(model);loadCoupons(model);JScrollPane scroll=styledScroll(table);
        JPanel form=new JPanel(new GridBagLayout());form.setBackground(DarkMode.bgCard());form.setBorder(BorderFactory.createCompoundBorder(new LineBorder(DarkMode.border(),1),new EmptyBorder(12,16,12,16)));
        GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(4,6,4,6);g.fill=GridBagConstraints.HORIZONTAL;
        SField cidF=new SField(5);cidF.setPreferredSize(new Dimension(60,32));SField codeF=new SField(12);codeF.setPreferredSize(new Dimension(140,32));
        SField discF=new SField(5);discF.setPreferredSize(new Dimension(70,32));SField minF=new SField(8);minF.setPreferredSize(new Dimension(100,32));
        JCheckBox activeChk=new JCheckBox("Active");activeChk.setBackground(DarkMode.bgCard());activeChk.setForeground(DarkMode.textMain());activeChk.setFont(Theme.FONT_BODY);
        JLabel msg=new JLabel(" ");msg.setFont(Theme.FONT_SMALL);
        SBtn addBtn=new SBtn("Add",Theme.SUCCESS,new Color(34,180,120));SBtn updBtn=new SBtn("Update",DarkMode.accent(),DarkMode.accentH());SBtn delBtn=new SBtn("Delete",Theme.DANGER,new Color(220,80,80));
        g.gridx=0;g.gridy=0;
        form.add(makeLbl("ID:"),g);g.gridx++;form.add(cidF,g);g.gridx++;form.add(makeLbl("Code:"),g);g.gridx++;form.add(codeF,g);g.gridx++;
        form.add(makeLbl("Disc%:"),g);g.gridx++;form.add(discF,g);g.gridx++;form.add(makeLbl("MinPurchase:"),g);g.gridx++;form.add(minF,g);g.gridx++;
        form.add(activeChk,g);g.gridx++;form.add(addBtn,g);g.gridx++;form.add(updBtn,g);g.gridx++;form.add(delBtn,g);g.gridx++;form.add(msg,g);
        table.getSelectionModel().addListSelectionListener(ev->{int r=table.getSelectedRow();if(r>=0){cidF.setText(model.getValueAt(r,0).toString());codeF.setText(model.getValueAt(r,1).toString());discF.setText(model.getValueAt(r,2).toString().replace("%",""));minF.setText(model.getValueAt(r,3).toString().replace("₹",""));activeChk.setSelected(model.getValueAt(r,4).toString().equals("Yes"));}});
        addBtn.addActionListener(e->{try(Connection con=DBConnection.getConnection()){PreparedStatement ps=con.prepareStatement("INSERT INTO coupons(coupon_code,discount_percent,min_purchase_amount,is_active) VALUES(?,?,?,?)");ps.setString(1,codeF.getText());ps.setDouble(2,Double.parseDouble(discF.getText()));ps.setDouble(3,Double.parseDouble(minF.getText()));ps.setBoolean(4,activeChk.isSelected());ps.executeUpdate();msg.setForeground(Theme.SUCCESS);msg.setText("✓ Added!");model.setRowCount(0);loadCoupons(model);}catch(Exception ex){msg.setForeground(Theme.DANGER);msg.setText("✗ "+ex.getMessage());}});
        updBtn.addActionListener(e->{try(Connection con=DBConnection.getConnection()){PreparedStatement ps=con.prepareStatement("UPDATE coupons SET coupon_code=?,discount_percent=?,min_purchase_amount=?,is_active=? WHERE coupon_id=?");ps.setString(1,codeF.getText());ps.setDouble(2,Double.parseDouble(discF.getText()));ps.setDouble(3,Double.parseDouble(minF.getText()));ps.setBoolean(4,activeChk.isSelected());ps.setInt(5,Integer.parseInt(cidF.getText()));ps.executeUpdate();msg.setForeground(Theme.SUCCESS);msg.setText("✓ Updated!");model.setRowCount(0);loadCoupons(model);}catch(Exception ex){msg.setForeground(Theme.DANGER);msg.setText("✗ "+ex.getMessage());}});
        delBtn.addActionListener(e->{try(Connection con=DBConnection.getConnection()){PreparedStatement ps=con.prepareStatement("DELETE FROM coupons WHERE coupon_id=?");ps.setInt(1,Integer.parseInt(cidF.getText()));ps.executeUpdate();msg.setForeground(Theme.SUCCESS);msg.setText("✓ Deleted!");model.setRowCount(0);loadCoupons(model);}catch(Exception ex){msg.setForeground(Theme.DANGER);msg.setText("✗ "+ex.getMessage());}});
        panel.add(heading,BorderLayout.NORTH);panel.add(scroll,BorderLayout.CENTER);panel.add(form,BorderLayout.SOUTH);
        return panel;
    }

    JPanel buildAdminCustomers(){
        JPanel panel=new JPanel(new BorderLayout());panel.setBackground(DarkMode.bgMain());panel.setBorder(new EmptyBorder(24,28,16,28));
        JLabel heading=makeHeading("👥 Registered Customers");
        String[] cols={"ID","Name","Username","Email","Mobile"};
        DefaultTableModel model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        STable table=new STable(model);
        try(Connection con=DBConnection.getConnection()){ResultSet rs=con.createStatement().executeQuery("SELECT * FROM customers");while(rs.next())model.addRow(new Object[]{rs.getInt("customer_id"),safeCol(rs,"name","—"),safeCol(rs,"username","—"),safeCol(rs,"email","—"),safeCol(rs,"mobile","—")});}catch(Exception e){showErr(e.getMessage());}
        JScrollPane scroll=styledScroll(table);
        JLabel onlineLbl=new JLabel("  Currently online: "+SessionManager.getLoggedInCount()+" customer(s)");onlineLbl.setFont(Theme.FONT_SMALL);onlineLbl.setForeground(DarkMode.textMuted());onlineLbl.setBorder(new EmptyBorder(8,0,0,0));
        panel.add(heading,BorderLayout.NORTH);panel.add(scroll,BorderLayout.CENTER);panel.add(onlineLbl,BorderLayout.SOUTH);
        return panel;
    }

    JPanel buildAdminFeedback(){
        JPanel panel=new JPanel(new BorderLayout());panel.setBackground(DarkMode.bgMain());panel.setBorder(new EmptyBorder(24,28,16,28));
        JLabel heading=makeHeading("📩 Customer Feedback");
        String[] cols={"ID","Customer ID","Subject","Message","Date"};
        DefaultTableModel model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        STable table=new STable(model);
        try(Connection con=DBConnection.getConnection()){ResultSet rs=con.createStatement().executeQuery("SELECT * FROM feedback");while(rs.next())model.addRow(new Object[]{rs.getInt(1),rs.getInt(2),safeCol(rs,"subject","—"),safeCol(rs,"message","—"),safeCol(rs,"created_at","—")});}
        catch(Exception e){JLabel noTable=new JLabel("  No feedback table found.");noTable.setForeground(DarkMode.textMuted());noTable.setFont(Theme.FONT_SMALL);panel.add(heading,BorderLayout.NORTH);panel.add(noTable,BorderLayout.CENTER);return panel;}
        panel.add(heading,BorderLayout.NORTH);panel.add(styledScroll(table),BorderLayout.CENTER);
        return panel;
    }

    // ===================== HELPER METHODS =====================
    void loadProducts(DefaultTableModel m){
        try(Connection con=DBConnection.getConnection()){ResultSet rs=con.createStatement().executeQuery("SELECT * FROM products");while(rs.next())m.addRow(new Object[]{rs.getInt("product_id"),rs.getString("name"),String.format("₹%.2f",rs.getDouble("price")),rs.getInt("stock")});}catch(Exception e){showErr(e.getMessage());}
    }

    void loadCart(int cid,DefaultTableModel m){
        try(Connection con=DBConnection.getConnection()){PreparedStatement ps=con.prepareStatement("SELECT c.cart_id,p.product_id,p.name,c.quantity,p.price FROM cart c JOIN products p ON c.product_id=p.product_id WHERE c.customer_id=?");ps.setInt(1,cid);ResultSet rs=ps.executeQuery();while(rs.next())m.addRow(new Object[]{rs.getInt("cart_id"),rs.getInt("product_id"),rs.getString("name"),rs.getInt("quantity"),String.format("₹%.2f",rs.getDouble("price"))});}catch(Exception e){showErr(e.getMessage());}
    }

    void loadCoupons(DefaultTableModel m){
        try(Connection con=DBConnection.getConnection()){ResultSet rs=con.createStatement().executeQuery("SELECT * FROM coupons");while(rs.next())m.addRow(new Object[]{rs.getInt("coupon_id"),rs.getString("coupon_code"),rs.getDouble("discount_percent")+"%","₹"+rs.getDouble("min_purchase_amount"),rs.getBoolean("is_active")?"Yes":"No"});}catch(Exception e){showErr(e.getMessage());}
    }

    int getStock(int pid) throws SQLException{
        try(Connection con=DBConnection.getConnection()){PreparedStatement ps=con.prepareStatement("SELECT stock FROM products WHERE product_id=?");ps.setInt(1,pid);ResultSet rs=ps.executeQuery();return rs.next()?rs.getInt("stock"):0;}
    }

    void addToCart(int cid,int pid,int qty) throws SQLException{
        try(Connection con=DBConnection.getConnection()){
            PreparedStatement chk=con.prepareStatement("SELECT quantity FROM cart WHERE customer_id=? AND product_id=?");chk.setInt(1,cid);chk.setInt(2,pid);ResultSet cr=chk.executeQuery();
            if(cr.next()){PreparedStatement up=con.prepareStatement("UPDATE cart SET quantity=quantity+? WHERE customer_id=? AND product_id=?");up.setInt(1,qty);up.setInt(2,cid);up.setInt(3,pid);up.executeUpdate();}
            else{PreparedStatement ins=con.prepareStatement("INSERT INTO cart(customer_id,product_id,quantity) VALUES(?,?,?)");ins.setInt(1,cid);ins.setInt(2,pid);ins.setInt(3,qty);ins.executeUpdate();}
            PreparedStatement stk=con.prepareStatement("UPDATE products SET stock=stock-? WHERE product_id=?");stk.setInt(1,qty);stk.setInt(2,pid);stk.executeUpdate();
        }
    }

    void removeFromCart(int cid,int pid,int qty) throws SQLException{
        try(Connection con=DBConnection.getConnection()){
            PreparedStatement chk=con.prepareStatement("SELECT quantity FROM cart WHERE customer_id=? AND product_id=?");chk.setInt(1,cid);chk.setInt(2,pid);ResultSet cr=chk.executeQuery();
            if(!cr.next())throw new SQLException("Product not in cart");
            int cur=cr.getInt("quantity");
            if(qty>=cur){con.prepareStatement("DELETE FROM cart WHERE customer_id="+cid+" AND product_id="+pid).executeUpdate();PreparedStatement stk=con.prepareStatement("UPDATE products SET stock=stock+? WHERE product_id=?");stk.setInt(1,cur);stk.setInt(2,pid);stk.executeUpdate();}
            else{PreparedStatement up=con.prepareStatement("UPDATE cart SET quantity=quantity-? WHERE customer_id=? AND product_id=?");up.setInt(1,qty);up.setInt(2,cid);up.setInt(3,pid);up.executeUpdate();PreparedStatement stk=con.prepareStatement("UPDATE products SET stock=stock+? WHERE product_id=?");stk.setInt(1,qty);stk.setInt(2,pid);stk.executeUpdate();}
        }
    }

    String placeOrder(int cid,String couponCode,String paymentMode) throws SQLException{
        Connection con=DBConnection.getConnection();con.setAutoCommit(false);
        try{
            PreparedStatement cp=con.prepareStatement("SELECT product_id,quantity FROM cart WHERE customer_id=?");cp.setInt(1,cid);ResultSet cr=cp.executeQuery();
            java.util.List<int[]> items=new ArrayList<>();double total=0;
            while(cr.next()){int pid=cr.getInt("product_id"),qty=cr.getInt("quantity");items.add(new int[]{pid,qty});PreparedStatement pp=con.prepareStatement("SELECT price FROM products WHERE product_id=?");pp.setInt(1,pid);ResultSet pr=pp.executeQuery();if(pr.next())total+=pr.getDouble("price")*qty;}
            if(items.isEmpty())throw new SQLException("Cart is empty!");
            double baseDisc=total>2000?total*0.10:0;double couponDisc=0;
            if(couponCode!=null){PreparedStatement cup=con.prepareStatement("SELECT discount_percent,min_purchase_amount,is_active FROM coupons WHERE coupon_code=?");cup.setString(1,couponCode);ResultSet cur=cup.executeQuery();if(cur.next()&&cur.getBoolean("is_active")&&total>=cur.getDouble("min_purchase_amount"))couponDisc=total*(cur.getDouble("discount_percent")/100);}
            double finalAmt=total-baseDisc-couponDisc;
            PreparedStatement oi=con.prepareStatement("INSERT INTO orders(customer_id,total_amount,final_amount,payment_mode) VALUES(?,?,?,?)",Statement.RETURN_GENERATED_KEYS);
            oi.setInt(1,cid);oi.setDouble(2,total);oi.setDouble(3,finalAmt);oi.setString(4,paymentMode);oi.executeUpdate();
            ResultSet gk=oi.getGeneratedKeys();gk.next();int oid=gk.getInt(1);
            for(int[] item:items){PreparedStatement pp2=con.prepareStatement("SELECT price FROM products WHERE product_id=?");pp2.setInt(1,item[0]);ResultSet pr2=pp2.executeQuery();double price=pr2.next()?pr2.getDouble("price"):0;PreparedStatement iis=con.prepareStatement("INSERT INTO order_items(order_id,product_id,quantity,price) VALUES(?,?,?,?)");iis.setInt(1,oid);iis.setInt(2,item[0]);iis.setInt(3,item[1]);iis.setDouble(4,price);iis.executeUpdate();}
            con.prepareStatement("DELETE FROM cart WHERE customer_id="+cid).executeUpdate();
            PreparedStatement bill=con.prepareStatement("INSERT INTO billing(order_id,subtotal,discount,final_amount) VALUES(?,?,?,?)");bill.setInt(1,oid);bill.setDouble(2,total);bill.setDouble(3,baseDisc+couponDisc);bill.setDouble(4,finalAmt);bill.executeUpdate();
            con.commit();
            return String.format("✓ Order #%d placed! Total ₹%.2f | Disc ₹%.2f | Final ₹%.2f",oid,total,baseDisc+couponDisc,finalAmt);
        }catch(Exception ex){con.rollback();throw new SQLException(ex.getMessage());}
        finally{con.setAutoCommit(true);con.close();}
    }

    void restoreStock(int oid) throws SQLException{
        try(Connection con=DBConnection.getConnection()){PreparedStatement ps=con.prepareStatement("SELECT product_id,quantity FROM order_items WHERE order_id=?");ps.setInt(1,oid);ResultSet rs=ps.executeQuery();while(rs.next()){PreparedStatement up=con.prepareStatement("UPDATE products SET stock=stock+? WHERE product_id=?");up.setInt(1,rs.getInt("quantity"));up.setInt(2,rs.getInt("product_id"));up.executeUpdate();}}
    }

    void updateCartTotal(int cid,JLabel lbl){
        try(Connection con=DBConnection.getConnection()){PreparedStatement ps=con.prepareStatement("SELECT SUM(c.quantity*p.price) as total FROM cart c JOIN products p ON c.product_id=p.product_id WHERE c.customer_id=?");ps.setInt(1,cid);ResultSet rs=ps.executeQuery();double t=rs.next()?rs.getDouble("total"):0;lbl.setText(String.format("  Cart Total: ₹%.2f  (10%% discount applied if total > ₹2000)",t));}catch(Exception ignored){}
    }

    String safeCol(ResultSet rs,String col,String def){
        try{return rs.getString(col)!=null?rs.getString(col):def;}catch(Exception e){return def;}
    }

    JScrollPane styledScroll(JComponent c){
        JScrollPane s=new JScrollPane(c);s.getViewport().setBackground(DarkMode.bgCard());s.setBorder(new LineBorder(DarkMode.border(),1,true));return s;
    }

    JLabel makeLbl(String t){JLabel l=new JLabel(t);l.setForeground(DarkMode.textMuted());l.setFont(Theme.FONT_SMALL);return l;}
    JLabel makeHeading(String t){JLabel l=new JLabel(t);l.setFont(Theme.FONT_TITLE);l.setForeground(DarkMode.textMain());l.setBorder(new EmptyBorder(0,0,12,0));return l;}
    JSeparator makeSep(){JSeparator s=new JSeparator();s.setForeground(DarkMode.sep());s.setMaximumSize(new Dimension(Integer.MAX_VALUE,1));return s;}

    JButton makeSidebarBtn(String t){
        JButton b=new JButton(t);b.setFont(Theme.FONT_BODY);b.setForeground(DarkMode.textMain());b.setBackground(DarkMode.sidebar());b.setFocusPainted(false);b.setBorderPainted(false);b.setHorizontalAlignment(SwingConstants.LEFT);b.setBorder(new EmptyBorder(10,20,10,20));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        Color hoverBg=DarkMode.isDark?new Color(30,50,38):new Color(209,250,229);
        b.addMouseListener(new MouseAdapter(){public void mouseEntered(MouseEvent e){b.setBackground(hoverBg);b.setForeground(DarkMode.textMain());}public void mouseExited(MouseEvent e){b.setBackground(DarkMode.sidebar());b.setForeground(DarkMode.textMain());}});
        return b;
    }

    void showErr(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}

    public static void main(String[] args){
        try{UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());}catch(Exception ignored){}
        SwingUtilities.invokeLater(GUISwing::new);
    }
}