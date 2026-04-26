package com.dairy.main;

import com.dairy.ui.LoginFrame; // This imports your professional login screen
import javax.swing.SwingUtilities;

public class AppLauncher {
    public static void main(String[] args) {
        // SwingUtilities ensures the interface looks smooth and doesn't freeze
        SwingUtilities.invokeLater(() -> {
            // This creates and shows the LoginFrame window
            new LoginFrame().setVisible(true); 
        });
    }
}