package com.mycompany.martabak.view;

import com.mycompany.martabak.model.FormatRupiah;
import javax.swing.JOptionPane;

/**
 * Dialog pembayaran QRIS beserta tombol Konfirmasi Pembayaran dan Batal.
 */
public class BayarView extends javax.swing.JDialog {

    private Runnable onKonfirmasi;

    public BayarView(java.awt.Dialog parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }

    public void setOnKonfirmasi(Runnable onKonfirmasi) {
        this.onKonfirmasi = onKonfirmasi;
    }

    public void setTotalNominal(int total) {
        txtTotal.setText(FormatRupiah.angka(total));
    }

    public boolean konfirmasiPembayaran(int total) {
        int jawab = JOptionPane.showConfirmDialog(
                this,
                "Pembayaran " + FormatRupiah.rp(total) + " sudah diterima?",
                "Konfirmasi Pembayaran",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        return jawab == JOptionPane.YES_OPTION;
    }

    public void tampilkanPesan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblQris = new javax.swing.JLabel();
        lblRp = new javax.swing.JLabel();
        txtTotal = new javax.swing.JTextField();
        btnBatal = new javax.swing.JButton();
        btnKonfirmasi = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Pembayaran QRIS");
        setResizable(false);

        lblQris.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/qris.jpg"))); // NOI18N

        lblRp.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblRp.setText("Rp");

        txtTotal.setEditable(false);
        txtTotal.setFocusable(false);
        txtTotal.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtTotal.setHorizontalAlignment(javax.swing.JTextField.RIGHT);

        btnBatal.setText("Batal");
        btnBatal.addActionListener(this::btnBatalActionPerformed);

        btnKonfirmasi.setText("Konfirmasi Pembayaran");
        btnKonfirmasi.addActionListener(this::btnKonfirmasiActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(80, 80, 80)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblRp)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblQris)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnBatal)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnKonfirmasi)))
                .addContainerGap(80, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRp)
                    .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(lblQris)
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBatal)
                    .addComponent(btnKonfirmasi))
                .addContainerGap(24, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        dispose();
    }//GEN-LAST:event_btnBatalActionPerformed

    private void btnKonfirmasiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKonfirmasiActionPerformed
        if (onKonfirmasi != null) {
            onKonfirmasi.run();
        }
    }//GEN-LAST:event_btnKonfirmasiActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnKonfirmasi;
    private javax.swing.JLabel lblQris;
    private javax.swing.JLabel lblRp;
    private javax.swing.JTextField txtTotal;
    // End of variables declaration//GEN-END:variables
}
