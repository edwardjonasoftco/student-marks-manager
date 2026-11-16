package main.java.ui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Application {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception exception) {
                throw new IllegalStateException("unable to configure the user interface", exception);
            }

            new StudentMarksFrame().setVisible(true);
        });
    }
}
