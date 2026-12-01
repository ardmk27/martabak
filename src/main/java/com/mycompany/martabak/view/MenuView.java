package com.mycompany.martabak.view;

import com.mycompany.martabak.model.JenisMenu;
import com.mycompany.martabak.model.Kategori;
import com.mycompany.martabak.model.MenuItem;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import javax.swing.AbstractAction;
import javax.swing.DefaultCellEditor;
import javax.swing.JComponent;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;

/**
 * Tampilan pengelolaan empat daftar menu: Base Manis, Topping Manis, Base Telor, Topping Telor.
 */
public class MenuView extends javax.swing.JFrame {

    @FunctionalInterface
    public interface EditMenuListener {
        void onEdit(JenisMenu jenis, Kategori kategori, int id, String namaBaru, String hargaBaru);
    }

    @FunctionalInterface
    public interface HapusMenuListener {
        void onHapus(JenisMenu jenis, Kategori kategori, int id, String nama);
    }

    private BiConsumer<JenisMenu, Kategori> onTambahMenu;
    private EditMenuListener onEditMenu;
    private HapusMenuListener onHapusMenu;

    private final Map<JenisMenu, Map<Kategori, JTable>> tableMap = new EnumMap<>(JenisMenu.class);
    private final Map<JTable, Boolean> updatingMap = new java.util.IdentityHashMap<>();

    public MenuView() {
        initComponents();
        petakanTabel();
        konfigurasiTabel(tblBaseManis, JenisMenu.BASE, Kategori.MANIS, "Base");
        konfigurasiTabel(tblToppingManis, JenisMenu.TOPPING, Kategori.MANIS, "Topping");
        konfigurasiTabel(tblBaseTelor, JenisMenu.BASE, Kategori.TELOR, "Base");
        konfigurasiTabel(tblToppingTelor, JenisMenu.TOPPING, Kategori.TELOR, "Topping");
    }

    public void setOnTambahMenu(BiConsumer<JenisMenu, Kategori> onTambahMenu) {
        this.onTambahMenu = onTambahMenu;
    }

    public void setOnEditMenu(EditMenuListener onEditMenu) {
        this.onEditMenu = onEditMenu;
    }

    public void setOnHapusMenu(HapusMenuListener onHapusMenu) {
        this.onHapusMenu = onHapusMenu;
    }

    /**
     * Mengisi ulang satu tabel menu spesifik tanpa mengganggu fokus/model ketiga tabel lainnya.
     */
    public void tampilkanTabel(JenisMenu jenis, Kategori kategori, List<MenuItem> items) {
        JTable tabel = tableMap.get(jenis).get(kategori);
        if (tabel.isEditing() && tabel.getCellEditor() != null) {
            tabel.getCellEditor().cancelCellEditing();
        }
        updatingMap.put(tabel, Boolean.TRUE);
        try {
            DefaultTableModel model = (DefaultTableModel) tabel.getModel();
            model.setRowCount(0);
            for (MenuItem item : items) {
                model.addRow(new Object[]{item.getId(), item.getNama(), item.getHarga()});
            }
        } finally {
            updatingMap.put(tabel, Boolean.FALSE);
        }
    }

    public void tampilkanPesan(String pesan) {
        JOptionPane.showMessageDialog(dialogParent(), pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(dialogParent(), pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public boolean konfirmasiHapus(String nama) {
        int jawab = JOptionPane.showConfirmDialog(
                dialogParent(),
                "Hapus \"" + nama + "\" dari menu?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        return jawab == JOptionPane.YES_OPTION;
    }

    private Component dialogParent() {
        Component window = SwingUtilities.getWindowAncestor(getContentPane());
        return window != null ? window : getContentPane();
    }

    private void petakanTabel() {
        Map<Kategori, JTable> base = new EnumMap<>(Kategori.class);
        base.put(Kategori.MANIS, tblBaseManis);
        base.put(Kategori.TELOR, tblBaseTelor);
        tableMap.put(JenisMenu.BASE, base);

        Map<Kategori, JTable> topping = new EnumMap<>(Kategori.class);
        topping.put(Kategori.MANIS, tblToppingManis);
        topping.put(Kategori.TELOR, tblToppingTelor);
        tableMap.put(JenisMenu.TOPPING, topping);
    }

    private void konfigurasiTabel(JTable tabel, JenisMenu jenis, Kategori kategori, String judulKolom) {
        DefaultTableModel model = new DefaultTableModel(new Object[]{"ID", judulKolom, "Harga"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col != 0;
            }
        };
        model.addTableModelListener(ev -> {
            if (Boolean.TRUE.equals(updatingMap.get(tabel))) {
                return;
            }
            if (ev.getType() == TableModelEvent.UPDATE
                    && ev.getFirstRow() >= 0
                    && (ev.getColumn() == 1 || ev.getColumn() == 2 || ev.getColumn() == TableModelEvent.ALL_COLUMNS)) {
                int row = ev.getFirstRow();
                int id = Integer.parseInt(model.getValueAt(row, 0).toString());
                String nama = String.valueOf(model.getValueAt(row, 1));
                String harga = String.valueOf(model.getValueAt(row, 2));
                if (onEditMenu != null) {
                    SwingUtilities.invokeLater(() -> onEditMenu.onEdit(jenis, kategori, id, nama, harga));
                }
            }
        });

        tabel.setModel(model);
        tabel.removeColumn(tabel.getColumnModel().getColumn(0));
        tabel.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        if (tabel.getDefaultEditor(Object.class) instanceof DefaultCellEditor editor) {
            editor.setClickCountToStart(1);
        }

        pasangPopupHapus(tabel, jenis, kategori);
        pasangShortcutDelete(tabel, jenis, kategori);
    }

    private void pasangPopupHapus(JTable tabel, JenisMenu jenis, Kategori kategori) {
        JPopupMenu popup = new JPopupMenu();
        JMenuItem itemHapus = new JMenuItem("Hapus");
        popup.add(itemHapus);
        itemHapus.addActionListener(e -> picuHapusBarisTerpilih(tabel, jenis, kategori));

        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                tampilPopup(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                tampilPopup(e);
            }

            private void tampilPopup(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int baris = tabel.rowAtPoint(e.getPoint());
                    if (baris >= 0) {
                        tabel.setRowSelectionInterval(baris, baris);
                        popup.show(tabel, e.getX(), e.getY());
                    }
                }
            }
        });
    }

    private void pasangShortcutDelete(JTable tabel, JenisMenu jenis, Kategori kategori) {
        tabel.getInputMap(JComponent.WHEN_FOCUSED).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "hapusBaris");
        tabel.getActionMap().put("hapusBaris", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!tabel.isEditing()) {
                    picuHapusBarisTerpilih(tabel, jenis, kategori);
                }
            }
        });
    }

    private void picuHapusBarisTerpilih(JTable tabel, JenisMenu jenis, Kategori kategori) {
        int viewRow = tabel.getSelectedRow();
        if (viewRow < 0 || onHapusMenu == null) {
            return;
        }
        int modelRow = tabel.convertRowIndexToModel(viewRow);
        DefaultTableModel model = (DefaultTableModel) tabel.getModel();
        int id = Integer.parseInt(model.getValueAt(modelRow, 0).toString());
        String nama = String.valueOf(model.getValueAt(modelRow, 1));
        onHapusMenu.onHapus(jenis, kategori, id, nama);
    }

    private void picuTambah(JenisMenu jenis, Kategori kategori) {
        hentikanSemuaEdit();
        if (onTambahMenu != null) {
            onTambahMenu.accept(jenis, kategori);
        }
    }

    private void hentikanSemuaEdit() {
        for (Map<Kategori, JTable> perKat : tableMap.values()) {
            for (JTable t : perKat.values()) {
                if (t.isEditing() && t.getCellEditor() != null) {
                    t.getCellEditor().stopCellEditing();
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        layeredMenu = new javax.swing.JLayeredPane();
        lblJudul = new javax.swing.JLabel();
        lblManis = new javax.swing.JLabel();
        scrollBaseManis = new javax.swing.JScrollPane();
        tblBaseManis = new javax.swing.JTable();
        scrollToppingManis = new javax.swing.JScrollPane();
        tblToppingManis = new javax.swing.JTable();
        lblTelor = new javax.swing.JLabel();
        scrollBaseTelor = new javax.swing.JScrollPane();
        tblBaseTelor = new javax.swing.JTable();
        btnTambahBaseTelor = new javax.swing.JButton();
        scrollToppingTelor = new javax.swing.JScrollPane();
        tblToppingTelor = new javax.swing.JTable();
        btnTambahBaseManis = new javax.swing.JButton();
        btnTambahToppingManis = new javax.swing.JButton();
        btnTambahToppingTelor = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        layeredMenu.setPreferredSize(new java.awt.Dimension(800, 377));

        lblJudul.setFont(new java.awt.Font("Bakso Sapi", 0, 18)); // NOI18N
        lblJudul.setText("Daftar Menu");

        lblManis.setText("Martabak Manis");

        tblBaseManis.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Base", "Harga"
            }
        ));
        scrollBaseManis.setViewportView(tblBaseManis);

        tblToppingManis.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Topping", "Harga"
            }
        ));
        scrollToppingManis.setViewportView(tblToppingManis);

        lblTelor.setText("Martabak Telor");

        tblBaseTelor.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Base", "Harga"
            }
        ));
        scrollBaseTelor.setViewportView(tblBaseTelor);

        btnTambahBaseTelor.setText("+ Tambah Menu");
        btnTambahBaseTelor.addActionListener(this::btnTambahBaseTelorActionPerformed);

        tblToppingTelor.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Topping", "Harga"
            }
        ));
        scrollToppingTelor.setViewportView(tblToppingTelor);

        btnTambahBaseManis.setText("+ Tambah Menu");
        btnTambahBaseManis.addActionListener(this::btnTambahBaseManisActionPerformed);

        btnTambahToppingManis.setText("+ Tambah Menu");
        btnTambahToppingManis.addActionListener(this::btnTambahToppingManisActionPerformed);

        btnTambahToppingTelor.setText("+ Tambah Menu");
        btnTambahToppingTelor.addActionListener(this::btnTambahToppingTelorActionPerformed);

        layeredMenu.setLayer(lblJudul, javax.swing.JLayeredPane.DEFAULT_LAYER);
        layeredMenu.setLayer(lblManis, javax.swing.JLayeredPane.DEFAULT_LAYER);
        layeredMenu.setLayer(scrollBaseManis, javax.swing.JLayeredPane.DEFAULT_LAYER);
        layeredMenu.setLayer(scrollToppingManis, javax.swing.JLayeredPane.DEFAULT_LAYER);
        layeredMenu.setLayer(lblTelor, javax.swing.JLayeredPane.DEFAULT_LAYER);
        layeredMenu.setLayer(scrollBaseTelor, javax.swing.JLayeredPane.DEFAULT_LAYER);
        layeredMenu.setLayer(btnTambahBaseTelor, javax.swing.JLayeredPane.PALETTE_LAYER);
        layeredMenu.setLayer(scrollToppingTelor, javax.swing.JLayeredPane.DEFAULT_LAYER);
        layeredMenu.setLayer(btnTambahBaseManis, javax.swing.JLayeredPane.PALETTE_LAYER);
        layeredMenu.setLayer(btnTambahToppingManis, javax.swing.JLayeredPane.PALETTE_LAYER);
        layeredMenu.setLayer(btnTambahToppingTelor, javax.swing.JLayeredPane.PALETTE_LAYER);

        javax.swing.GroupLayout layeredMenuLayout = new javax.swing.GroupLayout(layeredMenu);
        layeredMenu.setLayout(layeredMenuLayout);
        layeredMenuLayout.setHorizontalGroup(
            layeredMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layeredMenuLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layeredMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layeredMenuLayout.createSequentialGroup()
                        .addComponent(btnTambahToppingManis, javax.swing.GroupLayout.PREFERRED_SIZE, 373, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnTambahToppingTelor, javax.swing.GroupLayout.PREFERRED_SIZE, 373, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layeredMenuLayout.createSequentialGroup()
                        .addComponent(scrollToppingManis, javax.swing.GroupLayout.PREFERRED_SIZE, 373, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(scrollToppingTelor, javax.swing.GroupLayout.PREFERRED_SIZE, 373, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layeredMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layeredMenuLayout.createSequentialGroup()
                            .addComponent(lblManis)
                            .addGap(306, 306, 306)
                            .addComponent(lblTelor))
                        .addGroup(layeredMenuLayout.createSequentialGroup()
                            .addComponent(scrollBaseManis, javax.swing.GroupLayout.PREFERRED_SIZE, 373, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(scrollBaseTelor, javax.swing.GroupLayout.PREFERRED_SIZE, 373, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(layeredMenuLayout.createSequentialGroup()
                            .addGap(321, 321, 321)
                            .addComponent(lblJudul)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layeredMenuLayout.createSequentialGroup()
                        .addComponent(btnTambahBaseManis, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(btnTambahBaseTelor, javax.swing.GroupLayout.PREFERRED_SIZE, 373, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(18, Short.MAX_VALUE))
        );
        layeredMenuLayout.setVerticalGroup(
            layeredMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layeredMenuLayout.createSequentialGroup()
                .addComponent(lblJudul)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layeredMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTelor)
                    .addComponent(lblManis))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layeredMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollBaseManis, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(scrollBaseTelor, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layeredMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambahBaseTelor, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTambahBaseManis, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                .addGroup(layeredMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(scrollToppingManis, javax.swing.GroupLayout.DEFAULT_SIZE, 125, Short.MAX_VALUE)
                    .addComponent(scrollToppingTelor, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layeredMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambahToppingManis, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTambahToppingTelor, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(19, 19, 19))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(layeredMenu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(layeredMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 380, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahBaseTelorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahBaseTelorActionPerformed
        picuTambah(JenisMenu.BASE, Kategori.TELOR);
    }//GEN-LAST:event_btnTambahBaseTelorActionPerformed

    private void btnTambahBaseManisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahBaseManisActionPerformed
        picuTambah(JenisMenu.BASE, Kategori.MANIS);
    }//GEN-LAST:event_btnTambahBaseManisActionPerformed

    private void btnTambahToppingManisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahToppingManisActionPerformed
        picuTambah(JenisMenu.TOPPING, Kategori.MANIS);
    }//GEN-LAST:event_btnTambahToppingManisActionPerformed

    private void btnTambahToppingTelorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahToppingTelorActionPerformed
        picuTambah(JenisMenu.TOPPING, Kategori.TELOR);
    }//GEN-LAST:event_btnTambahToppingTelorActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnTambahBaseManis;
    private javax.swing.JButton btnTambahBaseTelor;
    private javax.swing.JButton btnTambahToppingManis;
    private javax.swing.JButton btnTambahToppingTelor;
    private javax.swing.JLayeredPane layeredMenu;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblManis;
    private javax.swing.JLabel lblTelor;
    private javax.swing.JScrollPane scrollBaseManis;
    private javax.swing.JScrollPane scrollBaseTelor;
    private javax.swing.JScrollPane scrollToppingManis;
    private javax.swing.JScrollPane scrollToppingTelor;
    private javax.swing.JTable tblBaseManis;
    private javax.swing.JTable tblBaseTelor;
    private javax.swing.JTable tblToppingManis;
    private javax.swing.JTable tblToppingTelor;
    // End of variables declaration//GEN-END:variables
}
