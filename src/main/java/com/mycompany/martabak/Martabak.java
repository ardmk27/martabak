package com.mycompany.martabak;

import com.mycompany.martabak.app.Navigator;
import java.awt.EventQueue;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.UIManager;

/**
 * Titik masuk aplikasi kasir Martabak.
 */
public class Martabak {

    private static final Logger LOGGER = Logger.getLogger(Martabak.class.getName());

    public static void main(String[] args) {
        pasangLookAndFeel();
        EventQueue.invokeLater(() -> new Navigator().mulai());
    }

    private static void pasangLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            LOGGER.log(Level.WARNING, "Gagal memasang Nimbus LookAndFeel, memakai default.", ex);
        }
    }
}
