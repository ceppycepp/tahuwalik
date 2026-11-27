package com.mycompany.tahuwalik;

import com.mycompany.tahuwalik.util.DatabaseConnection;
import com.mycompany.tahuwalik.view.LoginView;

import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Tahuwalik {

    public static void main(String[] args) {
        try {
            DatabaseConnection.initDatabase();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Gagal menyiapkan database.\n"
                    + "Pastikan MySQL pada XAMPP sudah berjalan.\n\n"
                    + "Detail: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> {
            new LoginView().setVisible(true);
        });
    }
}
