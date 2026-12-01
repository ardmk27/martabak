package com.mycompany.martabak.view;

import com.mycompany.martabak.model.FormatRupiah;
import com.mycompany.martabak.model.RiwayatBaris;
import java.awt.Component;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Tampilan riwayat pesanan selesai dan total pendapatan harian per tanggal.
 */
public class RiwayatView extends javax.swing.JFrame {

    private Runnable onCariTanggal;

    public RiwayatView() {
        initComponents();
    }

    public void setOnCariTanggal(Runnable onCariTanggal) {
        this.onCariTanggal = onCariTanggal;
    }

    public String getTanggalTeks() {
        return txtTanggal.getText().trim();
    }

    public void setTanggalTeks(String tanggal) {
        txtTanggal.setText(tanggal);
    }

    public void tampilkanRiwayat(List<RiwayatBaris> baris, int totalPendapatan) {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"No", "Waktu", "Nama Pelanggan", "Pesanan", "Harga"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        int no = 1;
        for (RiwayatBaris r : baris) {
            model.addRow(new Object[]{
                no++,
                r.getWaktu(),
                r.getNamaPelanggan(),
                r.getRingkasanPesanan(),
                FormatRupiah.rp(r.getTotal())
            });
        }
        tblRiwayat.setModel(model);
        if (tblRiwayat.getColumnModel().getColumnCount() > 0) {
            tblRiwayat.getColumnModel().getColumn(0).setMaxWidth(45);
        }
        txtTotalPendapatan.setText(FormatRupiah.angka(totalPendapatan));
    }

    public void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(dialogParent(), pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    private Component dialogParent() {
        Component window = SwingUtilities.getWindowAncestor(getContentPane());
        return window != null ? window : getContentPane();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        scrollMain = new javax.swing.JScrollPane();
        mainPanel = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        panelKonten = new javax.swing.JPanel();
        txtTanggal = new javax.swing.JTextField();
        btnTampilkan = new javax.swing.JButton();
        scrollRiwayat = new javax.swing.JScrollPane();
        tblRiwayat = new javax.swing.JTable();
        lblTotalPendapatan = new javax.swing.JLabel();
        txtTotalPendapatan = new javax.swing.JTextField();
        lblRp = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblJudul.setFont(new java.awt.Font("Bakso Sapi", 0, 18)); // NOI18N
        lblJudul.setText("Riwayat Pesanan");

        txtTanggal.addActionListener(this::txtTanggalActionPerformed);

        btnTampilkan.setText("Tampilkan");
        btnTampilkan.addActionListener(this::btnTampilkanActionPerformed);

        tblRiwayat.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No", "Waktu", "Nama Pelanggan", "Pesanan", "Harga"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollRiwayat.setViewportView(tblRiwayat);

        lblTotalPendapatan.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblTotalPendapatan.setText("Total Pendapatan Harian");

        txtTotalPendapatan.setEditable(false);

        lblRp.setText("Rp");

        javax.swing.GroupLayout panelKontenLayout = new javax.swing.GroupLayout(panelKonten);
        panelKonten.setLayout(panelKontenLayout);
        panelKontenLayout.setHorizontalGroup(
            panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKontenLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelKontenLayout.createSequentialGroup()
                        .addComponent(txtTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnTampilkan))
                    .addGroup(panelKontenLayout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addGroup(panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(scrollRiwayat, javax.swing.GroupLayout.PREFERRED_SIZE, 709, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(panelKontenLayout.createSequentialGroup()
                                .addComponent(lblTotalPendapatan)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(lblRp)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtTotalPendapatan, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(15, Short.MAX_VALUE))
        );
        panelKontenLayout.setVerticalGroup(
            panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKontenLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTampilkan))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(scrollRiwayat, javax.swing.GroupLayout.PREFERRED_SIZE, 228, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTotalPendapatan)
                    .addComponent(txtTotalPendapatan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblRp))
                .addGap(8, 8, 8))
        );

        javax.swing.GroupLayout mainPanelLayout = new javax.swing.GroupLayout(mainPanel);
        mainPanel.setLayout(mainPanelLayout);
        mainPanelLayout.setHorizontalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, mainPanelLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblJudul)
                .addGap(312, 312, 312))
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(panelKonten, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(33, Short.MAX_VALUE))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblJudul)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(panelKonten, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(37, Short.MAX_VALUE))
        );

        scrollMain.setViewportView(mainPanel);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(scrollMain, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 800, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(scrollMain)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtTanggalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTanggalActionPerformed
        if (onCariTanggal != null) {
            onCariTanggal.run();
        }
    }//GEN-LAST:event_txtTanggalActionPerformed

    private void btnTampilkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTampilkanActionPerformed
        if (onCariTanggal != null) {
            onCariTanggal.run();
        }
    }//GEN-LAST:event_btnTampilkanActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnTampilkan;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblRp;
    private javax.swing.JLabel lblTotalPendapatan;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel panelKonten;
    private javax.swing.JScrollPane scrollMain;
    private javax.swing.JScrollPane scrollRiwayat;
    private javax.swing.JTable tblRiwayat;
    private javax.swing.JTextField txtTanggal;
    private javax.swing.JTextField txtTotalPendapatan;
    // End of variables declaration//GEN-END:variables
}
