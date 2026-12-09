package farmtrack.ui;

import farmtrack.data.AppData;
import farmtrack.model.Account;
import farmtrack.model.StaffAccount;
import farmtrack.util.Security;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Login screen with a "Create new account" form. */
public class LoginFrame extends JFrame {
    private final AppData data;
    private final CardLayout cards = new CardLayout();
    private final JPanel formHolder = new JPanel(cards);

    // login
    private final JTextField loginUser = Theme.field();
    private final JPasswordField loginPass = Theme.password();
    private final JLabel loginMsg = Theme.label(" ", Theme.SMALL, Theme.DANGER);

    // sign up
    private final JTextField suName = Theme.field();
    private final JTextField suUser = Theme.field();
    private final JPasswordField suPass = Theme.password();
    private final JPasswordField suConfirm = Theme.password();
    private final JLabel suMsg = Theme.label(" ", Theme.SMALL, Theme.DANGER);

    public LoginFrame(AppData data) {
        this.data = data;
        setTitle("FarmTrack - Farmer Inventory System");
        setSize(1000, 660);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(brandPanel());
        root.add(rightPanel());
        setContentPane(root);
    }

    // ---------- Left: green branding ----------
    private JPanel brandPanel() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(21, 128, 61), getWidth(), getHeight(), new Color(15, 47, 31)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillOval(-80, getHeight() - 260, 380, 380);
                g2.fillOval(getWidth() - 200, -100, 320, 320);
                g2.dispose();
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(70, 55, 40, 40));

        p.add(Theme.label("\uD83C\uDF3E", new Font("Segoe UI Emoji", Font.PLAIN, 46), Color.WHITE));
        p.add(Box.createVerticalStrut(14));
        p.add(Theme.label("FarmTrack", new Font("Segoe UI", Font.BOLD, 42), Color.WHITE));
        p.add(Box.createVerticalStrut(8));
        p.add(Theme.label("<html>Smart inventory for modern farmers.</html>", new Font("Segoe UI", Font.PLAIN, 18), new Color(187, 247, 208)));
        p.add(Box.createVerticalStrut(44));
        String[] points = {"Track crops, livestock, equipment and supplies",
                "Low stock and expiry alerts",
                "Admin control for every team member",
                "Your data is saved safely in local files"};
        for (String s : points) {
            p.add(Theme.label("\u2713   " + s, Theme.FONT, Color.WHITE));
            p.add(Box.createVerticalStrut(14));
        }
        p.add(Box.createVerticalGlue());
        p.add(Theme.label("\u00A9 FarmTrack", Theme.SMALL, new Color(134, 239, 172)));
        return p;
    }

    // ---------- Right: forms ----------
    private JPanel rightPanel() {
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Color.WHITE);

        formHolder.setOpaque(false);
        formHolder.setPreferredSize(new Dimension(370, 470));
        formHolder.add(loginForm(), "login");
        formHolder.add(signupForm(), "signup");
        right.add(formHolder);
        return right;
    }

    private JPanel column() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private JPanel loginForm() {
        JPanel p = column();
        JLabel title = Theme.label("Welcome back", Theme.H1, Theme.TEXT);
        JLabel sub = Theme.label("Log in to manage your farm.", Theme.FONT, Theme.MUTED);
        title.setAlignmentX(0f); sub.setAlignmentX(0f);
        p.add(title);
        p.add(Box.createVerticalStrut(4));
        p.add(sub);
        p.add(Box.createVerticalStrut(28));
        p.add(Theme.labeled("USERNAME", loginUser));
        p.add(Theme.labeled("PASSWORD", loginPass));

        JCheckBox show = new JCheckBox("Show password");
        show.setOpaque(false);
        show.setFont(Theme.SMALL);
        show.setForeground(Theme.MUTED);
        show.setAlignmentX(0f);
        char echo = loginPass.getEchoChar();
        show.addActionListener(e -> loginPass.setEchoChar(show.isSelected() ? (char) 0 : echo));
        p.add(show);
        p.add(Box.createVerticalStrut(6));

        loginMsg.setAlignmentX(0f);
        p.add(loginMsg);
        p.add(Box.createVerticalStrut(10));

        JButton login = Theme.button("Log in", Theme.PRIMARY);
        login.setAlignmentX(0f);
        login.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        login.addActionListener(e -> doLogin());
        loginPass.addActionListener(e -> doLogin());
        loginUser.addActionListener(e -> loginPass.requestFocus());
        p.add(login);
        p.add(Box.createVerticalStrut(18));

        JButton create = linkButton("New here? Create new account");
        create.addActionListener(e -> { loginMsg.setText(" "); cards.show(formHolder, "signup"); });
        p.add(create);
        return p;
    }

    private JPanel signupForm() {
        JPanel p = column();
        JLabel title = Theme.label("Create new account", Theme.H1, Theme.TEXT);
        JLabel sub = Theme.label("<html>The admin must approve your account before you can log in.</html>", Theme.FONT, Theme.MUTED);
        title.setAlignmentX(0f); sub.setAlignmentX(0f);
        p.add(title);
        p.add(Box.createVerticalStrut(4));
        p.add(sub);
        p.add(Box.createVerticalStrut(20));
        p.add(Theme.labeled("FULL NAME", suName));
        p.add(Theme.labeled("USERNAME", suUser));
        p.add(Theme.labeled("PASSWORD (6+ characters)", suPass));
        p.add(Theme.labeled("CONFIRM PASSWORD", suConfirm));

        suMsg.setAlignmentX(0f);
        p.add(suMsg);
        p.add(Box.createVerticalStrut(6));

        JButton sign = Theme.button("Sign up", Theme.PRIMARY);
        sign.setAlignmentX(0f);
        sign.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        sign.addActionListener(e -> doSignup());
        suConfirm.addActionListener(e -> doSignup());
        p.add(sign);
        p.add(Box.createVerticalStrut(12));

        JButton back = linkButton("\u2190 Back to log in");
        back.addActionListener(e -> { suMsg.setText(" "); cards.show(formHolder, "login"); });
        p.add(back);
        return p;
    }

    private JButton linkButton(String text) {
        JButton b = new JButton(text);
        b.setFont(Theme.BOLD);
        b.setForeground(Theme.PRIMARY_DARK);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(0f);
        return b;
    }

    // ---------- Actions ----------
    private void doLogin() {
        String user = loginUser.getText().trim();
        String pass = new String(loginPass.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            Theme.message(loginMsg, "Please enter your username and password.", false);
            return;
        }
        Account a = data.findAccount(user);
        if (a == null || !a.checkPassword(pass)) {
            Theme.message(loginMsg, "Wrong username or password.", false);
            return;
        }
        switch (a.getStatus()) {
            case PENDING:
                Theme.message(loginMsg, "Your account is waiting for admin approval.", false);
                return;
            case DISABLED:
                Theme.message(loginMsg, "Your account is disabled. Please contact the admin.", false);
                return;
            default:
                data.log(a, "Logged in");
                new DashboardFrame(data, a).setVisible(true);
                dispose();
        }
    }

    private void doSignup() {
        String name = suName.getText().trim();
        String user = suUser.getText().trim();
        String pass = new String(suPass.getPassword());
        String confirm = new String(suConfirm.getPassword());

        if (name.isEmpty() || user.isEmpty() || pass.isEmpty()) {
            Theme.message(suMsg, "Please fill in all fields.", false); return;
        }
        if (!user.matches("[A-Za-z0-9_]{3,20}")) {
            Theme.message(suMsg, "Username: 3-20 letters, numbers or _ only.", false); return;
        }
        if (pass.length() < 6) {
            Theme.message(suMsg, "Password must be at least 6 characters.", false); return;
        }
        if (!pass.equals(confirm)) {
            Theme.message(suMsg, "Passwords do not match.", false); return;
        }
        if (data.findAccount(user) != null) {
            Theme.message(suMsg, "That username is already taken.", false); return;
        }

        Account acc = new StaffAccount(user, Security.hash(pass), name, Account.Status.PENDING, null);
        data.addAccount(acc);
        data.log(acc, "Signed up (waiting for approval)");

        suName.setText(""); suUser.setText(""); suPass.setText(""); suConfirm.setText("");
        Theme.message(loginMsg, "Account created! Please wait for the admin to approve it.", true);
        cards.show(formHolder, "login");
    }
}
