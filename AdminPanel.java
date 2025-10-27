
package com.tdmu.phonestore.ui;

import com.tdmu.phonestore.domain.Product;
import com.tdmu.phonestore.service.ProductService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminPanel extends JPanel {
    private final ProductService service = AppContext.productService();

    private final JTextField txtId = new JTextField(10);
    private final JTextField txtName = new JTextField(18);
    private final JTextArea  txtDesc = new JTextArea(3, 18);
    private final JSpinner   spPrice = new JSpinner(new SpinnerNumberModel(5000000, 0, 1000000000, 100000));
    private final JSpinner   spStock = new JSpinner(new SpinnerNumberModel(10, 0, 10000, 1));

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Mã", "Tên", "Giá", "Tồn", "Mô tả"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public AdminPanel() {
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

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnNew = new JButton("Mới"); JButton btnAdd = new JButton("Thêm");
        JButton btnUpdate = new JButton("Sửa"); JButton btnDelete = new JButton("Xóa");
        buttons.add(btnNew); buttons.add(btnAdd); buttons.add(btnUpdate); buttons.add(btnDelete);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        
                // seed if empty
        if (service.all().isEmpty()) {
            service.add(new Product("IP15PM","iPhone 15 Pro Max",
                    """
Hãng: Apple
Model: iPhone 15 Pro Max
Chip: A17 Pro
RAM/ROM: 8GB/256GB
Màn hình: 6.7"
Độ phân giải: 2796x1290 (Super Retina XDR)
Camera: 48MP + 12MP + 12MP
Pin: ~4422 mAh
HĐH: iOS 17 (nâng cấp lâu dài)
""",
                    29990000, 8, null));
            service.add(new Product("S24U","Samsung Galaxy S24 Ultra",
                    """
Hãng: Samsung
Model: Galaxy S24 Ultra
Chip: Snapdragon 8 Gen 3 for Galaxy
RAM/ROM: 12GB/256GB
Màn hình: 6.8"
Độ phân giải: QHD+ 3120x1440 (LTPO)
Camera: 200MP + 12MP + 10MP + 50MP
Pin: 5000 mAh
HĐH: Android 14 (One UI)
""",
                    26990000, 10, null));
            service.add(new Product("P8P","Google Pixel 8 Pro",
                    """
Hãng: Google
Model: Pixel 8 Pro
Chip: Tensor G3
RAM/ROM: 12GB/256GB
Màn hình: 6.7"
Độ phân giải: 2992x1344 (LTPO)
Camera: 50MP + 48MP + 48MP
Pin: ~5050 mAh
HĐH: Android thuần
""",
                    22990000, 6, null));
            service.add(new Product("XM14U","Xiaomi 14 Ultra",
                    """
Hãng: Xiaomi
Model: 14 Ultra
Chip: Snapdragon 8 Gen 3
RAM/ROM: 16GB/512GB
Màn hình: 6.73"
Độ phân giải: 3200x1440 (LTPO)
Camera: 50MP quad Leica
Pin: ~5000 mAh, sạc nhanh
HĐH: HyperOS (Android)
""",
                    25990000, 7, null));
            service.add(new Product("OP12","OnePlus 12",
                    """
Hãng: OnePlus
Model: 12
Chip: Snapdragon 8 Gen 3
RAM/ROM: 16GB/512GB
Màn hình: 6.82"
Độ phân giải: 3168x1440 (LTPO)
Camera: 50MP + 64MP + 48MP (Hasselblad)
Pin: ~5400 mAh, sạc nhanh
HĐH: OxygenOS (Android)
""",
                    21990000, 9, null));
            service.add(new Product("OPFX7U","OPPO Find X7 Ultra",
                    """
Hãng: OPPO
Model: Find X7 Ultra
Chip: Snapdragon 8 Gen 3
RAM/ROM: 16GB/512GB
Màn hình: 6.82"
Độ phân giải: 3168x1440 (LTPO)
Camera: 50MP quad (Hasselblad)
Pin: 5000 mAh
HĐH: ColorOS (Android)
""",
                    24990000, 5, null));
            service.add(new Product("VXX100P","vivo X100 Pro",
                    """
Hãng: vivo
Model: X100 Pro
Chip: Dimensity 9300
RAM/ROM: 16GB/512GB
Màn hình: 6.78"
Độ phân giải: 2800x1260 (LTPO)
Camera: 50MP triple (ZEISS)
Pin: ~5400 mAh
HĐH: FuntouchOS/OriginOS (Android)
""",
                    20990000, 6, null));
            service.add(new Product("ROG8P","ASUS ROG Phone 8 Pro",
                    """
Hãng: ASUS
Model: ROG Phone 8 Pro
Chip: Snapdragon 8 Gen 3
RAM/ROM: 16GB/512GB
Màn hình: 6.78"
Độ phân giải: 2400x1080 (144Hz)
Camera: 50MP + ...
Pin: ~5500 mAh
HĐH: Android
""",
                    24990000, 4, null));
            service.add(new Product("RN13P+","Redmi Note 13 Pro+",
                    """
Hãng: Xiaomi
Model: Redmi Note 13 Pro+
Chip: Dimensity 7200-Ultra
RAM/ROM: 12GB/256GB
Màn hình: 6.67"
Độ phân giải: 2712x1220
Camera: 200MP
Pin: 5000 mAh
HĐH: MIUI/HyperOS (Android)
""",
                    9990000, 15, null));
            service.add(new Product("RGT6","realme GT 6",
                    """
Hãng: realme
Model: GT 6
Chip: Snapdragon 8s Gen 3
RAM/ROM: 12GB/256GB
Màn hình: 6.78"
Độ phân giải: 2780x1264
Camera: 50MP
Pin: ~5500 mAh
HĐH: realme UI (Android)
""",
                    12990000, 12, null));
        }

        reload();

        btnNew.addActionListener(e -> clearForm());
        btnAdd.addActionListener(e -> addProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        table.getSelectionModel().addListSelectionListener(e -> onTableSelected());
    }

    private void clearForm() {
        txtId.setText(""); txtName.setText(""); txtDesc.setText("");
        spPrice.setValue(5000000); spStock.setValue(10);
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
        return new Product(id, name, desc, price, stock, null);
    }

    private void reload() {
        model.setRowCount(0);
        for (Product p : service.all()) {
            model.addRow(new Object[]{p.getId(), p.getName(), (long)p.getPrice(), p.getStock(), p.getDescription()});
        }
    }

    private void onTableSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        txtId.setText((String) model.getValueAt(row, 0));
        txtName.setText((String) model.getValueAt(row, 1));
        spPrice.setValue((Number) ((long) model.getValueAt(row, 2)));
        spStock.setValue((Number) model.getValueAt(row, 3));
        txtDesc.setText((String) model.getValueAt(row, 4));
    }
}
