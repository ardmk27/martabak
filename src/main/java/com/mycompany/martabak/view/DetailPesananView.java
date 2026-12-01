package com.mycompany.martabak.view;

import com.mycompany.martabak.model.FormatRupiah;
import com.mycompany.martabak.model.ItemPesanan;
import com.mycompany.martabak.model.Pesanan;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Dialog detail pesanan bersifat read-only beserta tombol Bayar.
 */
public class DetailPesananView extends javax.swing.JDialog {

    private Runnable onBayar;

    public DetailPesananView(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }

    public void setOnBayar(Runnable onBayar) {
        this.onBayar = onBayar;
    }

    public void tampilkanDetail(Pesanan pesanan) {
        txtWaktu.setText(pesanan.getWaktu() != null ? pesanan.getWaktu() : "-");
        txtNama.setText(pesanan.getNamaPelanggan());
        txtTelepon.setText(pesanan.getNoTelepon() != null ? pesanan.getNoTelepon() : "-");
        txtPengambilan.setText(pesanan.getPengambilan().getLabel());
        txtAlamat.setText(pesanan.getAlamat() != null ? pesanan.getAlamat() : "-");

        int total = pesanan.getTotalTersimpan() > 0 ? pesanan.getTotalTersimpan() : pesanan.hitungTotal();
        int ongkir = pesanan.getOngkirTersimpan();
        int subtotal = total - ongkir;

        txtSubtotal.setText(FormatRupiah.rp(subtotal));
        txtOngkir.setText(FormatRupiah.rp(ongkir));
        txtTotal.setText(FormatRupiah.rp(total));

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"No", "Jenis", "Base", "Topping", "Catatan", "Harga"}, 0) {
            @Override
            public boolean isCellEditable(int r, int col) {
                return false;
            }
        };
        for (ItemPesanan item : pesanan.getItems()) {
            model.addRow(new Object[]{
                item.getNoItem(),
                item.getKategori() != null ? item.getKategori().getLabel() : "-",
                item.getBase() != null ? item.getBase().getNama() : "-",
                item.getRingkasanTopping(),
                item.getCatatan() != null ? item.getCatatan() : "-",
                FormatRupiah.rp(item.getHarga())
            });
        }
        tblItem.setModel(model);
        if (tblItem.getColumnModel().getColumnCount() > 0) {
            tblItem.getColumnModel().getColumn(0).setMaxWidth(45);
        }
        btnBayar.setEnabled(!pesanan.isSelesai());
    }

    public void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblNama = new javax.swing.JLabel();
        lblTelepon = new javax.swing.JLabel();
        lblPengambilan = new javax.swing.JLabel();
        lblAlamat = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        txtWaktu = new javax.swing.JTextField();
        txtTelepon = new javax.swing.JTextField();
        txtPengambilan = new javax.swing.JTextField();
        scrollAlamat = new javax.swing.JScrollPane();
        txtAlamat = new javax.swing.JTextArea();
        scrollItem = new javax.swing.JScrollPane();
        tblItem = new javax.swing.JTable();
        lblSubtotal = new javax.swing.JLabel();
        lblOngkir = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        txtSubtotal = new javax.swing.JTextField();
        txtOngkir = new javax.swing.JTextField();
        txtTotal = new javax.swing.JTextField();
        btnBayar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Detail Pesanan");
        setPreferredSize(new java.awt.Dimension(600, 420));
        setResizable(false);

        lblNama.setText("Nama");

        lblTelepon.setText("No. Telepon");

        lblPengambilan.setText("Pengambilan");

        lblAlamat.setText("Alamat");

        txtNama.setEditable(false);
        txtNama.setFocusable(false);

        txtWaktu.setEditable(false);
        txtWaktu.setFocusable(false);

        txtTelepon.setEditable(false);
        txtTelepon.setFocusable(false);

        txtPengambilan.setEditable(false);
        txtPengambilan.setFocusable(false);

        scrollAlamat.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        txtAlamat.setEditable(false);
        txtAlamat.setColumns(20);
        txtAlamat.setFocusable(false);
        txtAlamat.setLineWrap(true);
        txtAlamat.setRows(3);
        txtAlamat.setWrapStyleWord(true);
        scrollAlamat.setViewportView(txtAlamat);

        tblItem.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No", "Jenis", "Base", "Topping", "Catatan", "Harga"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollItem.setViewportView(tblItem);
        if (tblItem.getColumnModel().getColumnCount() > 0) {
            tblItem.getColumnModel().getColumn(0).setMaxWidth(45);
        }

        lblSubtotal.setText("Subtotal");

        lblOngkir.setText("Ongkir");

        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTotal.setText("TOTAL");

        txtSubtotal.setEditable(false);
        txtSubtotal.setFocusable(false);

        txtOngkir.setEditable(false);
        txtOngkir.setFocusable(false);

        txtTotal.setEditable(false);
        txtTotal.setFocusable(false);
        txtTotal.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N

        btnBayar.setText("Bayar");
        btnBayar.addActionListener(this::btnBayarActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtWaktu, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTelepon)
                            .addComponent(lblNama, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtNama)
                            .addComponent(txtTelepon, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblPengambilan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblAlamat, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(scrollAlamat)
                            .addComponent(txtPengambilan, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblSubtotal)
                            .addComponent(lblOngkir, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(12, 12, 12)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtSubtotal, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtOngkir, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(btnBayar, javax.swing.GroupLayout.Alignment.TRAILING)))
                    .addComponent(scrollItem, javax.swing.GroupLayout.PREFERRED_SIZE, 561, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(14, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(txtWaktu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblNama)
                    .addComponent(lblPengambilan)
                    .addComponent(txtPengambilan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblTelepon)
                        .addComponent(txtTelepon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblAlamat))
                    .addComponent(scrollAlamat, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(scrollItem, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSubtotal)
                    .addComponent(txtSubtotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTotal)
                    .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblOngkir)
                    .addComponent(txtOngkir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBayar))
                .addContainerGap(24, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBayarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBayarActionPerformed
        if (onBayar != null) {
            onBayar.run();
        }
    }//GEN-LAST:event_btnBayarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBayar;
    private javax.swing.JLabel lblAlamat;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblOngkir;
    private javax.swing.JLabel lblPengambilan;
    private javax.swing.JLabel lblSubtotal;
    private javax.swing.JLabel lblTelepon;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JScrollPane scrollAlamat;
    private javax.swing.JScrollPane scrollItem;
    private javax.swing.JTable tblItem;
    private javax.swing.JTextArea txtAlamat;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtOngkir;
    private javax.swing.JTextField txtPengambilan;
    private javax.swing.JTextField txtSubtotal;
    private javax.swing.JTextField txtTelepon;
    private javax.swing.JTextField txtTotal;
    private javax.swing.JTextField txtWaktu;
    // End of variables declaration//GEN-END:variables
}
