package com.mycompany.martabak.app;

import com.mycompany.martabak.controller.BayarController;
import com.mycompany.martabak.controller.DetailPesananController;
import com.mycompany.martabak.controller.MenuController;
import com.mycompany.martabak.controller.PesananController;
import com.mycompany.martabak.controller.RiwayatController;
import com.mycompany.martabak.controller.TambahMenuController;
import com.mycompany.martabak.controller.TambahPesananController;
import com.mycompany.martabak.dao.MenuDao;
import com.mycompany.martabak.dao.PesananDao;
import com.mycompany.martabak.dao.RiwayatDao;
import com.mycompany.martabak.dao.jdbc.MenuDaoJdbc;
import com.mycompany.martabak.dao.jdbc.PesananDaoJdbc;
import com.mycompany.martabak.dao.jdbc.RiwayatDaoJdbc;
import com.mycompany.martabak.model.JenisMenu;
import com.mycompany.martabak.model.Kategori;
import com.mycompany.martabak.view.BayarView;
import com.mycompany.martabak.view.DetailPesananView;
import com.mycompany.martabak.view.MenuView;
import com.mycompany.martabak.view.PesananView;
import com.mycompany.martabak.view.RiwayatView;
import com.mycompany.martabak.view.TambahMenuView;
import com.mycompany.martabak.view.TambahPesananView;
import java.awt.CardLayout;
import java.awt.Color;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JPanel;
import javax.swing.MenuSelectionManager;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.event.MenuEvent;
import javax.swing.event.MenuListener;

/**
 * Pengelola navigasi terpusat dengan satu jendela utama dan satu menu bar bersama.
 */
public class Navigator {

    public enum Layar {
        PESANAN, MENU, RIWAYAT
    }

    private static final Color WARNA_AKTIF = new Color(0, 0, 153);

    private final MenuDao menuDao;
    private final PesananDao pesananDao;
    private final RiwayatDao riwayatDao;

    private final JFrame mainFrame;
    private final CardLayout cardLayout;
    private final JPanel cardContainer;

    private final JMenu menuPesanan;
    private final JMenu menuDaftarMenu;
    private final JMenu menuRiwayat;

    private final PesananController pesananController;
    private final MenuController menuController;
    private final RiwayatController riwayatController;

    private Layar layarAktif;

    public Navigator() {
        this(new MenuDaoJdbc(), new PesananDaoJdbc(), new RiwayatDaoJdbc());
    }

    public Navigator(MenuDao menuDao, PesananDao pesananDao, RiwayatDao riwayatDao) {
        this.menuDao = menuDao;
        this.pesananDao = pesananDao;
        this.riwayatDao = riwayatDao;

        this.mainFrame = new JFrame("Martabak - Kasir");
        this.mainFrame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        this.mainFrame.setSize(825, 460);
        this.mainFrame.setResizable(false);

        this.cardLayout = new CardLayout();
        this.cardContainer = new JPanel(cardLayout);

        PesananView pesananView = new PesananView();
        MenuView menuView = new MenuView();
        RiwayatView riwayatView = new RiwayatView();

        this.pesananController = new PesananController(
                pesananView,
                pesananDao,
                this::bukaTambahPesanan,
                this::bukaDetailPesanan
        );
        this.menuController = new MenuController(menuView, menuDao, this::bukaTambahMenu);
        this.riwayatController = new RiwayatController(riwayatView, riwayatDao);

        this.cardContainer.add(pesananView.getContentPane(), Layar.PESANAN.name());
        this.cardContainer.add(menuView.getContentPane(), Layar.MENU.name());
        this.cardContainer.add(riwayatView.getContentPane(), Layar.RIWAYAT.name());

        this.menuPesanan = buatMenuNavigasi("Pesanan", Layar.PESANAN);
        this.menuDaftarMenu = buatMenuNavigasi("Menu", Layar.MENU);
        this.menuRiwayat = buatMenuNavigasi("Riwayat", Layar.RIWAYAT);

        JMenuBar menuBar = new JMenuBar();
        menuBar.add(menuPesanan);
        menuBar.add(menuDaftarMenu);
        menuBar.add(menuRiwayat);
        this.mainFrame.setJMenuBar(menuBar);
        this.mainFrame.setContentPane(cardContainer);
    }

    public void mulai() {
        tampilkan(Layar.PESANAN);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
    }

    public void tampilkan(Layar layar) {
        if (layarAktif == layar) {
            return;
        }
        layarAktif = layar;
        cardLayout.show(cardContainer, layar.name());
        perbaruiWarnaMenu(layar);
        refreshLayar(layar);
    }

    private void refreshLayar(Layar layar) {
        switch (layar) {
            case PESANAN -> pesananController.refresh();
            case MENU -> menuController.refresh();
            case RIWAYAT -> riwayatController.refresh();
        }
    }

    private void perbaruiWarnaMenu(Layar aktif) {
        Color normal = UIManager.getColor("Menu.foreground");
        menuPesanan.setForeground(aktif == Layar.PESANAN ? WARNA_AKTIF : normal);
        menuDaftarMenu.setForeground(aktif == Layar.MENU ? WARNA_AKTIF : normal);
        menuRiwayat.setForeground(aktif == Layar.RIWAYAT ? WARNA_AKTIF : normal);
    }

    private JMenu buatMenuNavigasi(String label, Layar target) {
        JMenu item = new JMenu(label);
        item.addMenuListener(new MenuListener() {
            @Override
            public void menuSelected(MenuEvent e) {
                SwingUtilities.invokeLater(() -> {
                    MenuSelectionManager.defaultManager().clearSelectedPath();
                    tampilkan(target);
                });
            }

            @Override
            public void menuDeselected(MenuEvent e) {
            }

            @Override
            public void menuCanceled(MenuEvent e) {
            }
        });
        return item;
    }

    private void bukaTambahPesanan(Runnable onSaved) {
        TambahPesananView dialog = new TambahPesananView(mainFrame, true);
        new TambahPesananController(dialog, menuDao, pesananDao, onSaved);
        dialog.pack();
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setVisible(true);
    }

    private void bukaDetailPesanan(int idPesanan, Runnable onPaid) {
        DetailPesananView dialog = new DetailPesananView(mainFrame, true);
        DetailPesananController controller = new DetailPesananController(
                dialog, pesananDao, idPesanan, this::bukaBayar, onPaid);
        if (controller.muat()) {
            dialog.pack();
            dialog.setLocationRelativeTo(mainFrame);
            dialog.setVisible(true);
        } else {
            dialog.dispose();
        }
    }

    private void bukaBayar(DetailPesananView owner, int idPesanan, int total, Runnable onSuksesBayar) {
        BayarView dialog = new BayarView(owner, true);
        new BayarController(dialog, pesananDao, idPesanan, total, onSuksesBayar);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    private void bukaTambahMenu(JenisMenu jenis, Kategori kategori, Runnable onSaved) {
        TambahMenuView dialog = new TambahMenuView(mainFrame, true);
        new TambahMenuController(dialog, menuDao, jenis, kategori, onSaved);
        dialog.pack();
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setVisible(true);
    }

    public JFrame getMainFrame() {
        return mainFrame;
    }
}
