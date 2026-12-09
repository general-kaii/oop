package farmtrack.ui;

import farmtrack.data.AppData;
import farmtrack.factory.AccountFactory;
import farmtrack.model.Account;
import farmtrack.util.Security;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Admin-only page: approve sign-ups, enable/disable, reset password, change role, delete. */
public class UsersPanel extends BasePanel {
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Username", "Full name", "Role", "Status", "Joined"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JLabel count = Theme.label(" ", Theme.SMALL, Theme.MUTED);
    private List<Account> shown = new ArrayList<>();

    public UsersPanel(AppData data, Account user) {
        super(data, user);
        add(header("Manage Users", "Approve new sign-ups and control who can use the system."), BorderLayout.NORTH);

        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                l.setForeground(Theme.statusColor(String.valueOf(v)));
                l.setFont(Theme.BOLD);
                l.setText("\u25CF  " + v);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(241, 245, 249)),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                return l;
            }
        });

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tools.setOpaque(false);
        tools.add(action("+  New account", Theme.PRIMARY, this::createAccount));
        tools.add(action("Approve", Theme.PRIMARY_DARK, this::approve));
        tools.add(action("Disable / Enable", Theme.WARN, this::toggleDisabled));
        tools.add(action("Reset password", Theme.INFO, this::resetPassword));
        tools.add(action("Change role", new Color(124, 58, 237), this::changeRole));
        tools.add(action("Delete", Theme.DANGER, this::delete));

        center.add(tools, BorderLayout.NORTH);
        center.add(Theme.scroll(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
        add(count, BorderLayout.SOUTH);
    }

    private JButton action(String text, Color color, Runnable r) {
        JButton b = Theme.button(text, color);
        b.addActionListener(e -> r.run());
        return b;
    }

    @Override
    public void refresh() {
        shown = new ArrayList<>(data.getAccounts());
        model.setRowCount(0);
        for (Account a : shown) {
            model.addRow(new Object[]{a.getUsername(), a.getFullName(), a.getRole(), a.getStatus().name(), a.getCreatedDate()});
        }
        int pending = data.countByStatus(Account.Status.PENDING);
        count.setText(shown.size() + " users  \u2022  " + pending + " waiting for approval");
    }

    private Account selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user first.", "No user selected", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return shown.get(row);
    }

    private boolean isProtected(Account a, String what) {
        if (a == user || a.getUsername().equalsIgnoreCase("admin")) {
            JOptionPane.showMessageDialog(this, "You cannot " + what + " your own account or the main admin account.",
                    "Not allowed", JOptionPane.WARNING_MESSAGE);
            return true;
        }
        return false;
    }

    private void approve() {
        Account a = selected();
        if (a == null) return;
        if (a.getStatus() == Account.Status.ACTIVE) { info("That account is already active."); return; }
        a.setStatus(Account.Status.ACTIVE);
        data.saveAccounts();
        data.log(user, "Approved account " + a.getUsername());
        refresh();
    }

    private void toggleDisabled() {
        Account a = selected();
        if (a == null || isProtected(a, "disable")) return;
        boolean disabling = a.getStatus() != Account.Status.DISABLED;
        a.setStatus(disabling ? Account.Status.DISABLED : Account.Status.ACTIVE);
        data.saveAccounts();
        data.log(user, (disabling ? "Disabled " : "Enabled ") + "account " + a.getUsername());
        refresh();
    }

    private void resetPassword() {
        Account a = selected();
        if (a == null) return;
        JPasswordField pf = Theme.password();
        int ok = JOptionPane.showConfirmDialog(this, new Object[]{"New password for " + a.getUsername() + " (6+ characters):", pf},
                "Reset password", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            a.setPassword(new String(pf.getPassword()));
            data.saveAccounts();
            data.log(user, "Reset password of " + a.getUsername());
            info("Password updated.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid password", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void changeRole() {
        Account a = selected();
        if (a == null || isProtected(a, "change the role of")) return;
        String newRole = a.getRole().equals("ADMIN") ? "STAFF" : "ADMIN";
        int ok = JOptionPane.showConfirmDialog(this, "Change " + a.getUsername() + " from " + a.getRole() + " to " + newRole + "?",
                "Change role", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        Account replacement = AccountFactory.create(newRole, a.getUsername(), a.getPasswordHash(),
                a.getFullName(), a.getStatus(), a.getCreatedDate());
        data.replaceAccount(a, replacement);
        data.log(user, "Changed role of " + a.getUsername() + " to " + newRole);
        refresh();
    }

    private void delete() {
        Account a = selected();
        if (a == null || isProtected(a, "delete")) return;
        int ok = JOptionPane.showConfirmDialog(this, "Delete account \"" + a.getUsername() + "\"? This cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            data.removeAccount(a);
            data.log(user, "Deleted account " + a.getUsername());
            refresh();
        }
    }

    private void createAccount() {
        JTextField name = Theme.field(), username = Theme.field();
        JPasswordField pass = Theme.password();
        JComboBox<String> role = Theme.combo("STAFF", "ADMIN");
        int ok = JOptionPane.showConfirmDialog(this, new Object[]{"Full name:", name, "Username:", username,
                "Password (6+ characters):", pass, "Role:", role}, "Create account", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;
        String u = username.getText().trim();
        String p = new String(pass.getPassword());
        if (name.getText().isBlank() || !u.matches("[A-Za-z0-9_]{3,20}") || p.length() < 6) {
            JOptionPane.showMessageDialog(this, "Please fill all fields. Username: 3-20 letters/numbers/_. Password: 6+ characters.",
                    "Invalid data", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (data.findAccount(u) != null) {
            JOptionPane.showMessageDialog(this, "That username is already taken.", "Duplicate", JOptionPane.WARNING_MESSAGE);
            return;
        }
        data.addAccount(AccountFactory.create((String) role.getSelectedItem(), u, Security.hash(p),
                name.getText(), Account.Status.ACTIVE, null));
        data.log(user, "Created account " + u);
        refresh();
    }

    private void info(String m) { JOptionPane.showMessageDialog(this, m, "FarmTrack", JOptionPane.INFORMATION_MESSAGE); }
}
