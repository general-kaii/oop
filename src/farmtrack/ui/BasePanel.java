package farmtrack.ui;

import farmtrack.data.AppData;
import farmtrack.model.Account;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** ABSTRACTION: every page in the dashboard extends this and must write its own refresh(). */
public abstract class BasePanel extends JPanel {
    protected final AppData data;
    protected final Account user;

    protected BasePanel(AppData data, Account user) {
        super(new BorderLayout(0, 18));
        this.data = data;
        this.user = user;
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(26, 30, 26, 30));
    }

    public abstract void refresh();

    protected JPanel header(String title, String subtitle) {
        JPanel h = new JPanel();
        h.setOpaque(false);
        h.setLayout(new BoxLayout(h, BoxLayout.Y_AXIS));
        JLabel t = Theme.label(title, Theme.H1, Theme.TEXT);
        JLabel s = Theme.label(subtitle, Theme.FONT, Theme.MUTED);
        t.setAlignmentX(0f); s.setAlignmentX(0f);
        h.add(t);
        h.add(Box.createVerticalStrut(2));
        h.add(s);
        return h;
    }
}
