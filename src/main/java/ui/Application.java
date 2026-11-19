package main.java.ui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

// entry point for the application
public class Application {
    // launch the user interface on the event dispatch thread
    public static void main(String[] args) {
        // create swing components on the event dispatch thread.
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
