package farmtrack;

import farmtrack.data.AppData;
import farmtrack.ui.LoginFrame;
import farmtrack.ui.Theme;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new LoginFrame(new AppData()).setVisible(true);
        });
    }
}
