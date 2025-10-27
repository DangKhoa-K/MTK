
package com.tdmu.phonestore.ui;

import com.tdmu.phonestore.domain.Product;
import com.tdmu.phonestore.repository.InMemoryProductRepository;
import com.tdmu.phonestore.service.ProductService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class ProductsPanel extends JPanel {
    private final ProductService service = AppContext.productService();

    private final JTextField txtId = new JTextField(10);
    private final JTextField txtName = new JTextField(18);
    private final JTextArea  txtDesc = new JTextArea(3, 18);
    private final JSpinner   spPrice = new JSpinner(new SpinnerNumberModel(5000000, 0, 1000000000, 100000));
    private final JSpinner   spStock = new JSpinner(new SpinnerNumberModel(10, 0, 10000, 1));
    private final JTextField txtImage = new JTextField(20);
    private final JLabel     lblPreview = new JLabel();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Mã", "Tên", "Giá", "Tồn", "Ảnh"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public ProductsPanel() {
        setLayout(new BorderLayout(10,10));
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4,4,4,4);
        c.fill = GridBagConstraints.HORIZONTAL;

        int r = 0;
        c.gridx=0;c.gridy=r; form.add(new JLabel("Mã sản phẩm"), c);
        c.gridx=1; form.add(txtId, c);
        c.gridx=2; form.add(new JLabel("Tên sản phẩm"), c);
        c.gridx=3; form.add(txtName, c);

        r++; c.gridx=0;c.gridy=r; form.add(new JLabel("Giá (VND)"), c);
        c.gridx=1; form.add(spPrice, c);
        c.gridx=2; form.add(new JLabel("Tồn kho"), c);
        c.gridx=3; form.add(spStock, c);

        r++; c.gridx=0;c.gridy=r; form.add(new JLabel("Mô tả"), c);
        c.gridx=1; c.gridwidth=3;
        form.add(new JScrollPane(txtDesc), c);
        c.gridwidth=1;

        r++; c.gridx=0;c.gridy=r; form.add(new JLabel("Ảnh (đường dẫn hoặc classpath:/assets/..)"), c);
        c.gridx=1; form.add(txtImage, c);
        JButton btnBrowse = new JButton("Chọn ảnh…");
        c.gridx=2; form.add(btnBrowse, c);
        c.gridx=3; lblPreview.setPreferredSize(new Dimension(120,120)); form.add(lblPreview, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnNew = new JButton("Mới"); JButton btnAdd = new JButton("Thêm");
        JButton btnUpdate = new JButton("Sửa"); JButton btnDelete = new JButton("Xóa");
        buttons.add(btnNew); buttons.add(btnAdd); buttons.add(btnUpdate); buttons.add(btnDelete);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        // seed 2 products
        if (service.all().isEmpty()) {
            service.add(new Product("P001","Phone A","Mẫu cơ bản", 5000000, 5, "classpath:/assets/phone_a.png"));
            service.add(new Product("P002","Phone B","Mẫu cao cấp", 9000000, 8, "classpath:/assets/phone_b.png"));
        }
        reload();

        // events
        btnBrowse.addActionListener(e -> chooseImage());
        btnNew.addActionListener(e -> clearForm());
        btnAdd.addActionListener(e -> addProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        table.getSelectionModel().addListSelectionListener(e -> onTableSelected());
        txtImage.getDocument().addDocumentListener((SimpleDocumentListener) e -> updatePreview());
        updatePreview();
    }

    private void chooseImage() {
        JFileChooser fc = new JFileChooser(new File("."));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            txtImage.setText(fc.getSelectedFile().getAbsolutePath());
        }
    }

    private void clearForm() {
        txtId.setText(""); txtName.setText(""); txtDesc.setText("");
        spPrice.setValue(5000000); spStock.setValue(10);
        txtImage.setText("");
        lblPreview.setIcon(null);
        table.clearSelection();
    }

    private void addProduct() {
        try {
            Product p = toProduct();
            if (service.byId(p.getId()).isPresent()) {
                JOptionPane.showMessageDialog(this, "Mã đã tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            service.add(p); reload(); clearForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Dữ liệu không hợp lệ: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateProduct() {
        try {
            Product p = toProduct();
            service.update(p); reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Dữ liệu không hợp lệ: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProduct() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Chọn 1 dòng để xóa"); return; }
        String id = (String) model.getValueAt(row, 0);
        service.delete(id); reload(); clearForm();
    }

    private Product toProduct() {
        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String desc = txtDesc.getText();
        double price = ((Number) spPrice.getValue()).doubleValue();
        int stock = ((Number) spStock.getValue()).intValue();
        String img = txtImage.getText().trim();
        return new Product(id, name, desc, price, stock, img);
    }

    private void reload() {
        model.setRowCount(0);
        for (Product p : service.all()) {
            model.addRow(new Object[]{p.getId(), p.getName(), (long)p.getPrice(), p.getStock(), p.getImagePath()});
        }
    }

    private void onTableSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        txtId.setText((String) model.getValueAt(row, 0));
        txtName.setText((String) model.getValueAt(row, 1));
        spPrice.setValue((Number) ((long) model.getValueAt(row, 2)));
        spStock.setValue((Number) model.getValueAt(row, 3));
        txtImage.setText((String) model.getValueAt(row, 4));
        // description can't be retrieved from table; fetch full product
        service.byId(txtId.getText()).ifPresent(p -> txtDesc.setText(p.getDescription()));
        updatePreview();
    }

    private void updatePreview() {
        String path = txtImage.getText().trim();
        if (path.isEmpty()) {
            lblPreview.setIcon(null); return;
        }
        var icon = ImageUtil.loadScaled(path, 120, 120);
        lblPreview.setIcon(icon);
    }
}
