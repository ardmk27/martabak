package com.mycompany.martabak.view;

import com.mycompany.martabak.model.FormatRupiah;
import com.mycompany.martabak.model.ItemPesanan;
import com.mycompany.martabak.model.Kategori;
import com.mycompany.martabak.model.MenuItem;
import com.mycompany.martabak.model.Pengambilan;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.AbstractAction;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.table.DefaultTableModel;

/**
 * Dialog pembuatan pesanan baru dengan daftar topping dinamis dalam panel ber-scroll.
 */
public class TambahPesananView extends javax.swing.JDialog {

    private Runnable onPengambilanBerubah;
    private Runnable onKategoriBerubah;
    private Runnable onKomposisiItemBerubah;
    private Runnable onTambahItem;
    private IntConsumer onHapusItem;
    private Runnable onSimpanPesanan;

    private final List<JCheckBox> checkBoxToppings = new ArrayList<>();
    private final List<MenuItem> currentToppings = new ArrayList<>();

    public TambahPesananView(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        panelTopping.setLayout(new GridLayout(0, 3, 10, 6));
        setDeliveryMode(false);
        pasangShortcutHapusKeranjang();
    }

    public void setOnPengambilanBerubah(Runnable onPengambilanBerubah) {
        this.onPengambilanBerubah = onPengambilanBerubah;
    }

    public void setOnKategoriBerubah(Runnable onKategoriBerubah) {
        this.onKategoriBerubah = onKategoriBerubah;
    }

    public void setOnKomposisiItemBerubah(Runnable onKomposisiItemBerubah) {
        this.onKomposisiItemBerubah = onKomposisiItemBerubah;
    }

    public void setOnTambahItem(Runnable onTambahItem) {
        this.onTambahItem = onTambahItem;
    }

    public void setOnHapusItem(IntConsumer onHapusItem) {
        this.onHapusItem = onHapusItem;
    }

    public void setOnSimpanPesanan(Runnable onSimpanPesanan) {
        this.onSimpanPesanan = onSimpanPesanan;
    }

    public String getNamaPelanggan() {
        return txtNama.getText();
    }

    public String getNoTelepon() {
        return txtTelepon.getText();
    }

    public Pengambilan getPengambilanTerpilih() {
        return rbDelivery.isSelected() ? Pengambilan.DELIVERY : Pengambilan.PICK_UP;
    }

    public String getAlamat() {
        return txtAlamat.getText();
    }

    public String getCatatanPesanan() {
        return txtCatatan.getText();
    }

    public Kategori getKategoriTerpilih() {
        return rbManis.isSelected() ? Kategori.MANIS : Kategori.TELOR;
    }

    public MenuItem getBaseTerpilih() {
        return (MenuItem) cmbBase.getSelectedItem();
    }

    public List<MenuItem> getToppingTerpilih() {
        List<MenuItem> terpilih = new ArrayList<>();
        for (int i = 0; i < checkBoxToppings.size() && i < currentToppings.size(); i++) {
            if (checkBoxToppings.get(i).isSelected()) {
                terpilih.add(currentToppings.get(i));
            }
        }
        return terpilih;
    }

    public String getCatatanItem() {
        return txtCatatanItem.getText();
    }

    public void setDeliveryMode(boolean delivery) {
        panelAlamat.setVisible(delivery);
        txtAlamat.setEnabled(delivery);
        if (!delivery) {
            txtAlamat.setText("");
            txtCatatan.setText("");
        }
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    public void tampilkanOpsiMenu(List<MenuItem> bases, List<MenuItem> toppings) {
        DefaultComboBoxModel<MenuItem> comboModel = new DefaultComboBoxModel<>(bases.toArray(new MenuItem[0]));
        cmbBase.setModel(comboModel);

        panelTopping.removeAll();
        checkBoxToppings.clear();
        currentToppings.clear();
        currentToppings.addAll(toppings);

        for (MenuItem topping : toppings) {
            JCheckBox cb = new JCheckBox(topping.toString());
            cb.addActionListener(e -> {
                if (onKomposisiItemBerubah != null) {
                    onKomposisiItemBerubah.run();
                }
            });
            checkBoxToppings.add(cb);
            panelTopping.add(cb);
        }
        panelTopping.revalidate();
        panelTopping.repaint();
    }

    public void resetInputItem() {
        for (JCheckBox cb : checkBoxToppings) {
            cb.setSelected(false);
        }
        txtCatatanItem.setText("");
    }

    public void tampilkanSubtotalItem(int nominal) {
        txtSubtotalItem.setText(FormatRupiah.angka(nominal));
    }

    public void tampilkanKeranjang(List<ItemPesanan> items, int subtotal, int ongkir, int total) {
        DefaultTableModel model = (DefaultTableModel) tblKeranjang.getModel();
        model.setRowCount(0);
        int no = 1;
        for (ItemPesanan item : items) {
            model.addRow(new Object[]{
                no++,
                item.getKategori().getLabel(),
                item.getBase().getNama(),
                item.getRingkasanTopping(),
                FormatRupiah.rp(item.getHarga())
            });
        }
        txtSubtotalPesanan.setText(FormatRupiah.angka(subtotal));
        txtOngkir.setText(FormatRupiah.angka(ongkir));
        txtTotal.setText(FormatRupiah.angka(total));
    }

    public void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi", JOptionPane.WARNING_MESSAGE);
    }

    private void pasangShortcutHapusKeranjang() {
        tblKeranjang.getInputMap(JComponent.WHEN_FOCUSED).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "hapusItem");
        tblKeranjang.getActionMap().put("hapusItem", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = tblKeranjang.getSelectedRow();
                if (row >= 0 && onHapusItem != null) {
                    onHapusItem.accept(row);
                }
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        bgPengambilan = new javax.swing.ButtonGroup();
        bgJenis = new javax.swing.ButtonGroup();
        scrollMain = new javax.swing.JScrollPane();
        mainPanel = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        panelPelanggan = new javax.swing.JPanel();
        lblNama = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        lblTelepon = new javax.swing.JLabel();
        txtTelepon = new javax.swing.JTextField();
        rbPickUp = new javax.swing.JRadioButton();
        rbDelivery = new javax.swing.JRadioButton();
        panelAlamat = new javax.swing.JPanel();
        lblAlamat = new javax.swing.JLabel();
        scrollAlamat = new javax.swing.JScrollPane();
        txtAlamat = new javax.swing.JTextArea();
        lblCatatanPesanan = new javax.swing.JLabel();
        scrollCatatanPesanan = new javax.swing.JScrollPane();
        txtCatatan = new javax.swing.JTextArea();
        panelOrder = new javax.swing.JPanel();
        lblJenis = new javax.swing.JLabel();
        rbManis = new javax.swing.JRadioButton();
        rbTelor = new javax.swing.JRadioButton();
        lblBase = new javax.swing.JLabel();
        cmbBase = new javax.swing.JComboBox<>();
        lblTopping = new javax.swing.JLabel();
        scrollTopping = new javax.swing.JScrollPane();
        panelTopping = new javax.swing.JPanel();
        lblCatatanItem = new javax.swing.JLabel();
        scrollCatatanItem = new javax.swing.JScrollPane();
        txtCatatanItem = new javax.swing.JTextArea();
        lblSubtotalItem = new javax.swing.JLabel();
        lblRpItem = new javax.swing.JLabel();
        txtSubtotalItem = new javax.swing.JTextField();
        btnTambahItem = new javax.swing.JButton();
        panelDaftar = new javax.swing.JPanel();
        scrollKeranjang = new javax.swing.JScrollPane();
        tblKeranjang = new javax.swing.JTable();
        panelRingkasan = new javax.swing.JPanel();
        lblSubtotalPesanan = new javax.swing.JLabel();
        txtSubtotalPesanan = new javax.swing.JTextField();
        lblRpSubtotal = new javax.swing.JLabel();
        lblRpOngkir = new javax.swing.JLabel();
        lblOngkir = new javax.swing.JLabel();
        txtOngkir = new javax.swing.JTextField();
        lblRpTotal = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        txtTotal = new javax.swing.JTextField();
        btnSelesai = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Tambah Pesanan");
        setPreferredSize(new java.awt.Dimension(830, 720));

        lblJudul.setFont(new java.awt.Font("Bakso Sapi", 0, 18)); // NOI18N
        lblJudul.setText("Tambah Pesanan");

        lblNama.setText("Nama:");

        lblTelepon.setText("No. Telepon:");

        bgPengambilan.add(rbPickUp);
        rbPickUp.setSelected(true);
        rbPickUp.setText("Pick Up");
        rbPickUp.addActionListener(this::rbPickUpActionPerformed);

        bgPengambilan.add(rbDelivery);
        rbDelivery.setText("Delivery");
        rbDelivery.addActionListener(this::rbDeliveryActionPerformed);

        javax.swing.GroupLayout panelPelangganLayout = new javax.swing.GroupLayout(panelPelanggan);
        panelPelanggan.setLayout(panelPelangganLayout);
        panelPelangganLayout.setHorizontalGroup(
            panelPelangganLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPelangganLayout.createSequentialGroup()
                .addGap(64, 64, 64)
                .addGroup(panelPelangganLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNama)
                    .addComponent(lblTelepon))
                .addGap(45, 45, 45)
                .addGroup(panelPelangganLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelPelangganLayout.createSequentialGroup()
                        .addComponent(rbPickUp, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(rbDelivery, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(txtTelepon, javax.swing.GroupLayout.PREFERRED_SIZE, 373, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 373, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelPelangganLayout.setVerticalGroup(
            panelPelangganLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPelangganLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelPelangganLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNama)
                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(panelPelangganLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTelepon)
                    .addComponent(txtTelepon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(panelPelangganLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rbPickUp)
                    .addComponent(rbDelivery))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblAlamat.setText("Alamat:");

        scrollAlamat.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        txtAlamat.setColumns(20);
        txtAlamat.setLineWrap(true);
        txtAlamat.setRows(3);
        txtAlamat.setWrapStyleWord(true);
        scrollAlamat.setViewportView(txtAlamat);

        lblCatatanPesanan.setText("Catatan:");

        scrollCatatanPesanan.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        txtCatatan.setColumns(20);
        txtCatatan.setLineWrap(true);
        txtCatatan.setRows(2);
        txtCatatan.setWrapStyleWord(true);
        scrollCatatanPesanan.setViewportView(txtCatatan);

        javax.swing.GroupLayout panelAlamatLayout = new javax.swing.GroupLayout(panelAlamat);
        panelAlamat.setLayout(panelAlamatLayout);
        panelAlamatLayout.setHorizontalGroup(
            panelAlamatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAlamatLayout.createSequentialGroup()
                .addGap(64, 64, 64)
                .addGroup(panelAlamatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblAlamat)
                    .addComponent(lblCatatanPesanan))
                .addGap(67, 67, 67)
                .addGroup(panelAlamatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(scrollAlamat, javax.swing.GroupLayout.DEFAULT_SIZE, 373, Short.MAX_VALUE)
                    .addComponent(scrollCatatanPesanan))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelAlamatLayout.setVerticalGroup(
            panelAlamatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAlamatLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(panelAlamatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollAlamat, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAlamat))
                .addGap(12, 12, 12)
                .addGroup(panelAlamatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblCatatanPesanan)
                    .addComponent(scrollCatatanPesanan, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        lblJenis.setText("Jenis Martabak:");

        bgJenis.add(rbManis);
        rbManis.setSelected(true);
        rbManis.setText("Manis");
        rbManis.addActionListener(this::rbManisActionPerformed);

        bgJenis.add(rbTelor);
        rbTelor.setText("Telor");
        rbTelor.addActionListener(this::rbTelorActionPerformed);

        lblBase.setText("Base:");

        cmbBase.addActionListener(this::cmbBaseActionPerformed);

        lblTopping.setText("Topping:");

        scrollTopping.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        javax.swing.GroupLayout panelToppingLayout = new javax.swing.GroupLayout(panelTopping);
        panelTopping.setLayout(panelToppingLayout);
        panelToppingLayout.setHorizontalGroup(
            panelToppingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 480, Short.MAX_VALUE)
        );
        panelToppingLayout.setVerticalGroup(
            panelToppingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 90, Short.MAX_VALUE)
        );

        scrollTopping.setViewportView(panelTopping);

        lblCatatanItem.setText("Catatan:");

        scrollCatatanItem.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        txtCatatanItem.setColumns(20);
        txtCatatanItem.setLineWrap(true);
        txtCatatanItem.setRows(2);
        txtCatatanItem.setWrapStyleWord(true);
        scrollCatatanItem.setViewportView(txtCatatanItem);

        lblSubtotalItem.setText("Subtotal Item:");

        lblRpItem.setText("Rp");

        txtSubtotalItem.setEditable(false);
        txtSubtotalItem.setFocusable(false);

        btnTambahItem.setText("+ Tambah Item");
        btnTambahItem.addActionListener(this::btnTambahItemActionPerformed);

        javax.swing.GroupLayout panelOrderLayout = new javax.swing.GroupLayout(panelOrder);
        panelOrder.setLayout(panelOrderLayout);
        panelOrderLayout.setHorizontalGroup(
            panelOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelOrderLayout.createSequentialGroup()
                .addGap(64, 64, 64)
                .addGroup(panelOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblJenis)
                    .addComponent(lblBase, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTopping)
                    .addComponent(lblCatatanItem, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblSubtotalItem))
                .addGap(30, 30, 30)
                .addGroup(panelOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelOrderLayout.createSequentialGroup()
                        .addComponent(lblRpItem)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtSubtotalItem, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnTambahItem))
                    .addComponent(scrollTopping, javax.swing.GroupLayout.DEFAULT_SIZE, 490, Short.MAX_VALUE)
                    .addGroup(panelOrderLayout.createSequentialGroup()
                        .addGroup(panelOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelOrderLayout.createSequentialGroup()
                                .addComponent(rbManis, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(rbTelor, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(cmbBase, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(scrollCatatanItem, javax.swing.GroupLayout.PREFERRED_SIZE, 373, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(80, 80, 80))
        );
        panelOrderLayout.setVerticalGroup(
            panelOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelOrderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJenis)
                    .addComponent(rbManis)
                    .addComponent(rbTelor))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbBase, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBase))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTopping)
                    .addComponent(scrollTopping, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollCatatanItem, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCatatanItem))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRpItem)
                    .addComponent(lblSubtotalItem)
                    .addComponent(txtSubtotalItem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTambahItem))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        tblKeranjang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No", "Jenis", "Base", "Topping", "Harga"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblKeranjang.setToolTipText("Klik dua kali atau tekan Delete untuk menghapus item");
        tblKeranjang.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblKeranjangMouseClicked(evt);
            }
        });
        scrollKeranjang.setViewportView(tblKeranjang);
        if (tblKeranjang.getColumnModel().getColumnCount() > 0) {
            tblKeranjang.getColumnModel().getColumn(0).setMaxWidth(45);
        }

        javax.swing.GroupLayout panelDaftarLayout = new javax.swing.GroupLayout(panelDaftar);
        panelDaftar.setLayout(panelDaftarLayout);
        panelDaftarLayout.setHorizontalGroup(
            panelDaftarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDaftarLayout.createSequentialGroup()
                .addGap(64, 64, 64)
                .addComponent(scrollKeranjang, javax.swing.GroupLayout.PREFERRED_SIZE, 604, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelDaftarLayout.setVerticalGroup(
            panelDaftarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDaftarLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(scrollKeranjang, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        lblSubtotalPesanan.setText("Subtotal:");

        txtSubtotalPesanan.setEditable(false);
        txtSubtotalPesanan.setFocusable(false);

        lblRpSubtotal.setText("Rp");

        lblRpOngkir.setText("Rp");

        lblOngkir.setText("Ongkir:");

        txtOngkir.setEditable(false);
        txtOngkir.setFocusable(false);

        lblRpTotal.setText("Rp");

        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTotal.setText("Total:");

        txtTotal.setEditable(false);
        txtTotal.setFocusable(false);
        txtTotal.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N

        javax.swing.GroupLayout panelRingkasanLayout = new javax.swing.GroupLayout(panelRingkasan);
        panelRingkasan.setLayout(panelRingkasanLayout);
        panelRingkasanLayout.setHorizontalGroup(
            panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRingkasanLayout.createSequentialGroup()
                .addGap(64, 64, 64)
                .addGroup(panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(panelRingkasanLayout.createSequentialGroup()
                        .addComponent(lblSubtotalPesanan)
                        .addGap(18, 18, 18)
                        .addComponent(lblRpSubtotal))
                    .addGroup(panelRingkasanLayout.createSequentialGroup()
                        .addComponent(lblOngkir, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblRpOngkir))
                    .addGroup(panelRingkasanLayout.createSequentialGroup()
                        .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblRpTotal)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtTotal, javax.swing.GroupLayout.DEFAULT_SIZE, 144, Short.MAX_VALUE)
                    .addComponent(txtOngkir)
                    .addComponent(txtSubtotalPesanan))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelRingkasanLayout.setVerticalGroup(
            panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRingkasanLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSubtotalPesanan)
                    .addComponent(txtSubtotalPesanan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblRpSubtotal))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtOngkir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblRpOngkir)
                    .addComponent(lblOngkir))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblRpTotal)
                    .addComponent(lblTotal))
                .addContainerGap(11, Short.MAX_VALUE))
        );

        btnSelesai.setText("Simpan Pesanan");
        btnSelesai.addActionListener(this::btnSelesaiActionPerformed);

        javax.swing.GroupLayout mainPanelLayout = new javax.swing.GroupLayout(mainPanel);
        mainPanel.setLayout(mainPanelLayout);
        mainPanelLayout.setHorizontalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(mainPanelLayout.createSequentialGroup()
                        .addGap(319, 319, 319)
                        .addComponent(lblJudul))
                    .addGroup(mainPanelLayout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnSelesai, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(panelPelanggan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(panelAlamat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(panelOrder, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(panelDaftar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(panelRingkasan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap(29, Short.MAX_VALUE))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblJudul)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(panelPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelAlamat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelOrder, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelDaftar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(panelRingkasan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnSelesai)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        scrollMain.setViewportView(mainPanel);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(scrollMain, javax.swing.GroupLayout.DEFAULT_SIZE, 788, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(scrollMain, javax.swing.GroupLayout.DEFAULT_SIZE, 680, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void rbPickUpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbPickUpActionPerformed
        if (onPengambilanBerubah != null) {
            onPengambilanBerubah.run();
        }
    }//GEN-LAST:event_rbPickUpActionPerformed

    private void rbDeliveryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbDeliveryActionPerformed
        if (onPengambilanBerubah != null) {
            onPengambilanBerubah.run();
        }
    }//GEN-LAST:event_rbDeliveryActionPerformed

    private void rbManisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbManisActionPerformed
        if (onKategoriBerubah != null) {
            onKategoriBerubah.run();
        }
    }//GEN-LAST:event_rbManisActionPerformed

    private void rbTelorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbTelorActionPerformed
        if (onKategoriBerubah != null) {
            onKategoriBerubah.run();
        }
    }//GEN-LAST:event_rbTelorActionPerformed

    private void cmbBaseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbBaseActionPerformed
        if (onKomposisiItemBerubah != null) {
            onKomposisiItemBerubah.run();
        }
    }//GEN-LAST:event_cmbBaseActionPerformed

    private void btnTambahItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahItemActionPerformed
        if (onTambahItem != null) {
            onTambahItem.run();
        }
    }//GEN-LAST:event_btnTambahItemActionPerformed

    private void btnSelesaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSelesaiActionPerformed
        if (onSimpanPesanan != null) {
            onSimpanPesanan.run();
        }
    }//GEN-LAST:event_btnSelesaiActionPerformed

    private void tblKeranjangMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblKeranjangMouseClicked
        if (evt.getClickCount() == 2 && onHapusItem != null) {
            int row = tblKeranjang.getSelectedRow();
            if (row >= 0) {
                onHapusItem.accept(row);
            }
        }
    }//GEN-LAST:event_tblKeranjangMouseClicked

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup bgJenis;
    private javax.swing.ButtonGroup bgPengambilan;
    private javax.swing.JButton btnSelesai;
    private javax.swing.JButton btnTambahItem;
    private javax.swing.JComboBox<MenuItem> cmbBase;
    private javax.swing.JLabel lblAlamat;
    private javax.swing.JLabel lblBase;
    private javax.swing.JLabel lblCatatanItem;
    private javax.swing.JLabel lblCatatanPesanan;
    private javax.swing.JLabel lblJenis;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblOngkir;
    private javax.swing.JLabel lblRpItem;
    private javax.swing.JLabel lblRpOngkir;
    private javax.swing.JLabel lblRpSubtotal;
    private javax.swing.JLabel lblRpTotal;
    private javax.swing.JLabel lblSubtotalItem;
    private javax.swing.JLabel lblSubtotalPesanan;
    private javax.swing.JLabel lblTelepon;
    private javax.swing.JLabel lblTopping;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel panelAlamat;
    private javax.swing.JPanel panelDaftar;
    private javax.swing.JPanel panelOrder;
    private javax.swing.JPanel panelPelanggan;
    private javax.swing.JPanel panelRingkasan;
    private javax.swing.JPanel panelTopping;
    private javax.swing.JRadioButton rbDelivery;
    private javax.swing.JRadioButton rbManis;
    private javax.swing.JRadioButton rbPickUp;
    private javax.swing.JRadioButton rbTelor;
    private javax.swing.JScrollPane scrollAlamat;
    private javax.swing.JScrollPane scrollCatatanItem;
    private javax.swing.JScrollPane scrollCatatanPesanan;
    private javax.swing.JScrollPane scrollKeranjang;
    private javax.swing.JScrollPane scrollMain;
    private javax.swing.JScrollPane scrollTopping;
    private javax.swing.JTable tblKeranjang;
    private javax.swing.JTextArea txtAlamat;
    private javax.swing.JTextArea txtCatatan;
    private javax.swing.JTextArea txtCatatanItem;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtOngkir;
    private javax.swing.JTextField txtSubtotalItem;
    private javax.swing.JTextField txtSubtotalPesanan;
    private javax.swing.JTextField txtTelepon;
    private javax.swing.JTextField txtTotal;
    // End of variables declaration//GEN-END:variables
}
