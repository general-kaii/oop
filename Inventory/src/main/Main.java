package main;

import accountmanager.AccountManager;
import filemanager.FileManager;
import formpanel.FormPanel;
import inventoryitem.InventoryItem;
import inventorypanel.InventoryPanel;
import stockpanel.StockPanel;
import summarypanel.SummaryPanel;
import theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;






public class Main {
    private static final ArrayList<InventoryItem> items = new ArrayList<>();
    private static String currentRole = "USER";

    private static InventoryPanel inventoryPanel;
    private static SummaryPanel summaryPanel;
    private static StockPanel stockPanel;

    public static void main(String[] args) {
        
        SwingUtilities.invokeLater(Main::createWindow);
    }

    private static void createWindow() {
        Theme.applyToPopups();
        AccountManager.createAccountFile();

        if (!showLoginDialog()) {
            return;
        }

        
        JFrame frame = new JFrame("Farmer Inventory");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(800, 600));
        frame.setSize(1100, 720);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(Theme.LIGHT_ORANGE);

        
        FileManager.createFile();
        items.addAll(FileManager.loadItems());

        
        inventoryPanel = new InventoryPanel(items);
        summaryPanel = new SummaryPanel(frame, items, currentRole, Main::refreshAll);
        stockPanel = new StockPanel(frame, items, Main::refreshAll);
        FormPanel formPanel = new FormPanel(frame, items, Main::refreshAll);

        
        JPanel mainPanel = Theme.newPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(inventoryPanel, BorderLayout.CENTER);
        mainPanel.add(stockPanel, BorderLayout.SOUTH);

        
        frame.setLayout(new BorderLayout());
        frame.add(createHeaderPanel(), BorderLayout.NORTH);
        frame.add(summaryPanel, BorderLayout.WEST);
        frame.add(mainPanel, BorderLayout.CENTER);
        frame.add(createFooterPanel(), BorderLayout.SOUTH);

        frame.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                int sidebarWidth = Math.max(220, Math.min(320, frame.getWidth() / 5));
                summaryPanel.setPreferredSize(new Dimension(sidebarWidth, 0));
                frame.revalidate();
            }
        });

        refreshAll();
        frame.setVisible(true);
    }

    private static boolean showLoginDialog() {
        JDialog dialog = new JDialog((JFrame) null, "Sign in", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.SURFACE);
        card.setBorder(BorderFactory.createEmptyBorder(24, 28, 22, 28));

        JLabel title = new JLabel("Farmer Inventory");
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel("Sign in to manage your inventory");
        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.MUTED);

        JLabel usernameLabel = new JLabel("Username");
        JLabel passwordLabel = new JLabel("Password");
        Theme.styleLabel(usernameLabel);
        Theme.styleLabel(passwordLabel);

        JTextField usernameField = new JTextField(18);
        JPasswordField passwordField = new JPasswordField(18);
        Theme.styleTextField(usernameField);
        Theme.styleTextField(passwordField);

        JLabel hint = new JLabel("Demo account: admin / admin");
        hint.setFont(Theme.SMALL_FONT);
        hint.setForeground(Theme.MUTED);

        JButton createAccountButton = new JButton("Create Account");
        Theme.styleSecondaryButton(createAccountButton);
        createAccountButton.setPreferredSize(new Dimension(170, 38));

        JLabel error = new JLabel(" ");
        error.setFont(Theme.BODY_BOLD_FONT);
        error.setForeground(Theme.DANGER);

        JButton signInButton = new JButton("Sign In");
        Theme.styleButton(signInButton);
        signInButton.setPreferredSize(new Dimension(170, 38));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 6, 0);

        gbc.gridy = 0;
        card.add(title, gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 18, 0);
        card.add(subtitle, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 5, 0);
        card.add(usernameLabel, gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(usernameField, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 5, 0);
        card.add(passwordLabel, gbc);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(passwordField, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(error, gbc);

        gbc.gridy = 7;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(signInButton, gbc);

        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(hint, gbc);

        gbc.gridy = 9;
        gbc.insets = new Insets(8, 0, 0, 0);
        card.add(createAccountButton, gbc);

        final boolean[] authenticated = {false};
        Runnable attemptLogin = () -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            if (AccountManager.authenticate(username, password)) {
                authenticated[0] = true;
                currentRole = AccountManager.getRole(username);
                dialog.dispose();
            } else {
                error.setText("Invalid username or password.");
                passwordField.setText("");
                passwordField.requestFocusInWindow();
            }
        };

        signInButton.addActionListener(e -> attemptLogin.run());
        usernameField.addActionListener(e -> passwordField.requestFocusInWindow());
        passwordField.addActionListener(e -> attemptLogin.run());
        createAccountButton.addActionListener(e -> showCreateAccountDialog(dialog));

        dialog.setContentPane(card);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(360, dialog.getHeight()));
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);
        return authenticated[0];
    }

    private static void showCreateAccountDialog(JDialog owner) {
        JDialog dialog = new JDialog(owner, "Create Account", true);
        dialog.setResizable(false);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.SURFACE);
        card.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Create a User Account");
        title.setFont(Theme.HEADING_FONT);
        title.setForeground(Theme.TEXT);

        JLabel usernameLabel = new JLabel("Username");
        JLabel passwordLabel = new JLabel("Password");
        JLabel confirmLabel = new JLabel("Confirm password");
        Theme.styleLabel(usernameLabel);
        Theme.styleLabel(passwordLabel);
        Theme.styleLabel(confirmLabel);

        JTextField usernameField = new JTextField(18);
        JPasswordField passwordField = new JPasswordField(18);
        JPasswordField confirmField = new JPasswordField(18);
        Theme.styleTextField(usernameField);
        Theme.styleTextField(passwordField);
        Theme.styleTextField(confirmField);

        JLabel error = new JLabel(" ");
        error.setFont(Theme.BODY_BOLD_FONT);
        error.setForeground(Theme.DANGER);

        JButton createButton = new JButton("Create Account");
        Theme.styleButton(createButton);
        createButton.setPreferredSize(new Dimension(170, 38));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 6, 0);

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 14, 0);
        card.add(title, gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 5, 0);
        card.add(usernameLabel, gbc);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(usernameField, gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 5, 0);
        card.add(passwordLabel, gbc);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(passwordField, gbc);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 5, 0);
        card.add(confirmLabel, gbc);
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(confirmField, gbc);
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(error, gbc);
        gbc.gridy = 8;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(createButton, gbc);

        createButton.addActionListener(event -> {
            String result = AccountManager.createUser(
                    usernameField.getText(),
                    new String(passwordField.getPassword()),
                    new String(confirmField.getPassword()));
            if (result == null) {
                dialog.dispose();
                javax.swing.JOptionPane.showMessageDialog(owner,
                        "Account created. You can now sign in.",
                        "Account Created",
                        javax.swing.JOptionPane.INFORMATION_MESSAGE);
            } else {
                error.setText(result);
            }
        });

        dialog.setContentPane(card);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(380, dialog.getHeight()));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    
    private static void refreshAll() {
        inventoryPanel.refresh();
        summaryPanel.refresh();
        stockPanel.refreshItemBox();
    }

    
    private static JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JLabel title = new JLabel("Farmer Inventory");
        title.setFont(Theme.TITLE_FONT.deriveFont(Font.BOLD, 26f));
        title.setForeground(Theme.HEADER_TEXT);

        JLabel subtitle = new JLabel("Track your crops, livestock, and farm supplies");
        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.HEADER_TEXT);

        JPanel text = new JPanel(new BorderLayout(0, 3));
        text.setOpaque(false);
        text.add(title, BorderLayout.NORTH);
        text.add(subtitle, BorderLayout.SOUTH);
        panel.add(text, BorderLayout.WEST);
        return panel;
    }

    
    private static JPanel createFooterPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Theme.SURFACE);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));

        JLabel label = new JLabel("Farmer Inventory | Data is saved in data/inventory.txt");
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setForeground(Theme.MUTED);
        label.setFont(Theme.SMALL_FONT);
        panel.add(label);
        return panel;
    }
}
