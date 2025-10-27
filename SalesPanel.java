
package com.tdmu.phonestore.ui;

import com.tdmu.phonestore.app.AppConfig;
import com.tdmu.phonestore.domain.*;
import com.tdmu.phonestore.factory.Payment;
import com.tdmu.phonestore.factory.PaymentFactory;
import com.tdmu.phonestore.observer.InventoryMonitor;
import com.tdmu.phonestore.report.*;
import com.tdmu.phonestore.service.OrderService;
import com.tdmu.phonestore.service.ProductService;
import com.tdmu.phonestore.strategy.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

public class SalesPanel extends JPanel {
    private final ProductService productService = AppContext.productService();
    private final InventoryMonitor monitor = AppContext.monitor();

    private final JComboBox<String> cbProduct = new JComboBox<>();
    private final JSpinner spQty = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private final DefaultTableModel cartModel = new DefaultTableModel(
            new Object[]{"Mã", "Tên", "SL", "Giá", "Thành tiền"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable cartTable = new JTable(cartModel);

    private final JComboBox<String> cbStrategy = new JComboBox<>(new String[]{"Không giảm", "SV -10%", "Mùa vụ -15%"});
    private final JComboBox<String> cbPayment = new JComboBox<>(new String[]{"Tiền mặt", "Thẻ"});
    private final JTextArea txtBill = new JTextArea(18, 70);

    public SalesPanel() {
        setLayout(new BorderLayout(10,10));

        JPanel north = new JPanel(new FlowLayout(FlowLayout.LEFT));
        north.add(new JLabel("Sản phẩm:"));
        north.add(cbProduct);
        north.add(new JLabel("Số lượng:"));
        north.add(spQty);
        JButton btnAdd = new JButton("Thêm vào giỏ");
        north.add(btnAdd);
        add(north, BorderLayout.NORTH);

        add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout());
        JPanel opts = new JPanel(new FlowLayout(FlowLayout.LEFT));
        opts.add(new JLabel("Chiến lược giá:")); opts.add(cbStrategy);
        opts.add(new JLabel("Thanh toán:")); opts.add(cbPayment);
        JButton btnCheckout = new JButton("Bán hàng & Xuất hóa đơn");
        JButton btnSave = new JButton("Lưu hóa đơn...");
        opts.add(btnCheckout); opts.add(btnSave);
        south.add(opts, BorderLayout.NORTH);

        txtBill.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        south.add(new JScrollPane(txtBill), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        // load products to combo
        reloadProducts();

        btnAdd.addActionListener(e -> addToCart());
        btnCheckout.addActionListener(e -> checkout());
        btnSave.addActionListener(e -> saveBill());
    }

    private void reloadProducts() {
        cbProduct.removeAllItems();
        for (Product p : productService.all()) {
            cbProduct.addItem(p.getId() + " - " + p.getName() + " (" + (long)p.getPrice() + " VND)");
        }
    }

    private void addToCart() {
        int idx = cbProduct.getSelectedIndex();
        if (idx < 0) return;
        String token = (String) cbProduct.getSelectedItem();
        String id = token.split(" - ")[0];
        Product p = productService.byId(id).orElse(null);
        if (p == null) return;
        int qty = ((Number) spQty.getValue()).intValue();
        long sub = (long)(p.getPrice() * qty);
        cartModel.addRow(new Object[]{p.getId(), p.getName(), qty, (long)p.getPrice(), sub});
    }

    private PricingStrategy currentStrategy() {
        String s = (String) cbStrategy.getSelectedItem();
        return switch (s) {
            case "SV -10%" -> new StudentDiscountStrategy();
            case "Mùa vụ -15%" -> new SeasonalDiscountStrategy();
            default -> new NoDiscountStrategy();
        };
    }

    private PaymentMethod currentPayment() {
        String s = (String) cbPayment.getSelectedItem();
        return "Thẻ".equals(s) ? PaymentMethod.CARD : PaymentMethod.CASH;
    }

    private void checkout() {
        List<LineItem> items = new ArrayList<>();
        for (int i=0; i<cartModel.getRowCount(); i++) {
            String id = (String) cartModel.getValueAt(i, 0);
            int qty = (int) cartModel.getValueAt(i, 2);
            Product p = productService.byId(id).orElse(null);
            if (p != null) items.add(new LineItem(p, qty));
        }
        if (items.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Giỏ hàng trống"); return;
        }

        OrderService orderService = AppContext.orderService(currentStrategy());
        Order order = orderService.createOrder(items, currentPayment());

        Payment payment = PaymentFactory.create(currentPayment());
        String payLine = payment.pay(order.getTotalAfterDiscount());

        Report bill = new FooterDecorator(new WatermarkDecorator(new HeaderDecorator(new BillReport(order))));
        String txt = bill.generate() + "\n" + payLine + "\n";
        txtBill.setText(txt);

        // clear cart
        cartModel.setRowCount(0);
        JOptionPane.showMessageDialog(this, "Đã bán hàng & xuất hóa đơn!");
        // refresh product combo text (giá không đổi, nhưng tồn kho thay đổi -> người dùng có thể muốn xem ngoài bảng Sản phẩm)
    }

    private void saveBill() {
        JFileChooser fc = new JFileChooser(new File("."));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (FileWriter fw = new FileWriter(fc.getSelectedFile())) {
                fw.write(txtBill.getText());
                JOptionPane.showMessageDialog(this, "Đã lưu hóa đơn!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Không thể lưu: " + ex.getMessage());
            }
        }
    }
}
