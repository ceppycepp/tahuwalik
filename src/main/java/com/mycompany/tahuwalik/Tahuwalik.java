package com.mycompany.tahuwalik;

import com.mycompany.tahuwalik.view.LoginView;
import javax.swing.SwingUtilities;

public class Tahuwalik {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginView().setVisible(true); // Membuka form login dulu
        });
    }
}