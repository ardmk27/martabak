package com.mycompany.martabak.view;

import com.mycompany.martabak.model.FormatRupiah;
import com.mycompany.martabak.model.Pesanan;
import java.awt.Component;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;

/**
 * Tampilan daftar pesanan aktif (status = 0).
 */
public class PesananView extends javax.swing.JFrame {

    private Runnable onTambahPesanan;
    private IntConsumer onBukaDetail;
    private BiConsumer<Integer, Integer> onUbahStatus;
    private boolean updatingModel;

    public PesananView() {
        initComponents();
        pasangListenerTabel();
    }

    public void setOnTambahPesanan(Runnable onTambahPesanan) {
        this.onTambahPesanan = onTambahPesanan;
    }

    public void setOnBukaDetail(IntConsumer onBukaDetail) {
        this.onBukaDetail = onBukaDetail;
    }

    public void setOnUbahStatus(BiConsumer<Integer, Integer> onUbahStatus) {
        this.onUbahStatus = onUbahStatus;
    }

    public void tampilkanPesanan(List<Pesanan> daftar) {
        updatingModel = true;
        try {
            DefaultTableModel model = (DefaultTableModel) tblPesanan.getModel();
            model.setRowCount(0);
            for (Pesanan p : daftar) {
                model.addRow(new Object[]{
                    p.getIdPesanan(),
                    p.getWaktu(),
                    p.getNamaPelanggan(),
                    p.getPengambilan().getLabel(),
                    FormatRupiah.rp(p.getTotalTersimpan()),
                    p.isSelesai()
                });
            }
        } finally {
            updatingModel = false;
        }
    }

    public void setStatusBaris(int row, boolean selesai) {
        updatingModel = true;
        try {
            DefaultTableModel model = (DefaultTableModel) tblPesanan.getModel();
            if (row >= 0 && row < model.getRowCount()) {
                model.setValueAt(selesai, row, 5);
            }
        } finally {
            updatingModel = false;
        }
    }

    public String getNamaPelangganBaris(int row) {
        DefaultTableModel model = (DefaultTableModel) tblPesanan.getModel();
        if (row >= 0 && row < model.getRowCount()) {
            return String.valueOf(model.getValueAt(row, 2));
        }
        return "";
    }

    public void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(dialogParent(), pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public boolean konfirmasi(String pesan, String judul) {
        int jawab = JOptionPane.showConfirmDialog(
                dialogParent(), pesan, judul, JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return jawab == JOptionPane.YES_OPTION;
    }

    private Component dialogParent() {
        Component window = SwingUtilities.getWindowAncestor(getContentPane());
        return window != null ? window : getContentPane();
    }

    private void pasangListenerTabel() {
        tblPesanan.getModel().addTableModelListener(ev -> {
            if (updatingModel) {
                return;
            }
            if (ev.getType() == TableModelEvent.UPDATE && ev.getColumn() == 5 && ev.getFirstRow() >= 0) {
                int row = ev.getFirstRow();
                DefaultTableModel model = (DefaultTableModel) tblPesanan.getModel();
                boolean selesai = Boolean.TRUE.equals(model.getValueAt(row, 5));
                if (!selesai) {
                    return;
                }
                int idPesanan = Integer.parseInt(model.getValueAt(row, 0).toString());
                if (onUbahStatus != null) {
                    onUbahStatus.accept(idPesanan, row);
                }
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblJudul = new javax.swing.JLabel();
        scrollPesanan = new javax.swing.JScrollPane();
        tblPesanan = new javax.swing.JTable();
        btnTambahPesanan = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblJudul.setFont(new java.awt.Font("Bakso Sapi", 0, 18)); // NOI18N
        lblJudul.setText("Pesanan Martabak");

        tblPesanan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nomor", "Waktu", "Nama", "Pengambilan", "Total", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Boolean.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, true
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPesanan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPesananMouseClicked(evt);
            }
        });
        scrollPesanan.setViewportView(tblPesanan);
        if (tblPesanan.getColumnModel().getColumnCount() > 0) {
            tblPesanan.getColumnModel().getColumn(0).setMaxWidth(60);
        }

        btnTambahPesanan.setText("+ Tambah Pesanan");
        btnTambahPesanan.addActionListener(this::btnTambahPesananActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(308, 308, 308)
                .addComponent(lblJudul)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(25, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(btnTambahPesanan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(scrollPesanan, javax.swing.GroupLayout.DEFAULT_SIZE, 750, Short.MAX_VALUE))
                .addGap(25, 25, 25))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblJudul)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnTambahPesanan)
                .addGap(10, 10, 10)
                .addComponent(scrollPesanan, javax.swing.GroupLayout.PREFERRED_SIZE, 269, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(30, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahPesananActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahPesananActionPerformed
        if (onTambahPesanan != null) {
            onTambahPesanan.run();
        }
    }//GEN-LAST:event_btnTambahPesananActionPerformed

    private void tblPesananMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPesananMouseClicked
        if (evt.getClickCount() == 2) {
            int row = tblPesanan.getSelectedRow();
            if (row >= 0 && onBukaDetail != null) {
                int modelRow = tblPesanan.convertRowIndexToModel(row);
                int id = Integer.parseInt(tblPesanan.getModel().getValueAt(modelRow, 0).toString());
                onBukaDetail.accept(id);
            }
        }
    }//GEN-LAST:event_tblPesananMouseClicked

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnTambahPesanan;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JScrollPane scrollPesanan;
    private javax.swing.JTable tblPesanan;
    // End of variables declaration//GEN-END:variables
}
