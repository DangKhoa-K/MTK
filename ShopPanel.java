
package com.tdmu.phonestore.ui;

import com.tdmu.phonestore.domain.*;
import com.tdmu.phonestore.factory.Payment;
import com.tdmu.phonestore.factory.PaymentFactory;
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
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class ShopPanel extends JPanel {
    private final ProductService productService = AppContext.productService();

    // top bar
    private final JTextField txtSearch = new JTextField(30);
    private final JSpinner spMin = new JSpinner(new SpinnerNumberModel(0, 0, 1_000_000_000, 100_000));
    private final JSpinner spMax = new JSpinner(new SpinnerNumberModel(50_000_000, 0, 1_000_000_000, 100_000));
    private final JComboBox<String> cbSort = new JComboBox<>(new String[]{"Phổ biến", "Giá tăng dần", "Giá giảm dần", "Tên A→Z"});

    // products table
    private final DefaultTableModel prodModel = new DefaultTableModel(
            new Object[]{"Mã", "Tên sản phẩm", "Mô tả", "Giá (VND)", "Tồn"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable prodTable = new JTable(prodModel);

    // right cart
    private final DefaultTableModel cartModel = new DefaultTableModel(
            new Object[]{"Mã", "Tên", "SL", "Giá", "Thành tiền"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable cartTable = new JTable(cartModel);
    private final JSpinner spQty = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private final JComboBox<String> cbStrategy = new JComboBox<>(new String[]{"Không giảm", "SV -10%", "Mùa vụ -15%"});
    private final JComboBox<String> cbPayment = new JComboBox<>(new String[]{"Tiền mặt", "Thẻ"});
    private final JTextArea txtBill = new JTextArea(16, 50);

    public ShopPanel() {
        setLayout(new BorderLayout(10,10));

        // --- top bar (Shopee-like) ---
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Tìm kiếm:"));
        top.add(txtSearch);
        top.add(new JLabel("Giá từ:"));
        top.add(spMin);
        top.add(new JLabel("đến:"));
        top.add(spMax);
        top.add(new JLabel("Sắp xếp:"));
        top.add(cbSort);
        JButton btnApply = new JButton("Áp dụng");
        top.add(btnApply);
        add(top, BorderLayout.NORTH);

        // --- center split: left products, right cart ---
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setResizeWeight(0.6);

        // left (products + details)
        prodTable.setRowHeight(24);
        JTextArea detailsArea = new JTextArea(8, 60);
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        JSplitPane leftVert = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        leftVert.setResizeWeight(0.6);
        leftVert.setTopComponent(new JScrollPane(prodTable));
        JPanel detailPanel = new JPanel(new BorderLayout());
        detailPanel.add(new JLabel("Thông tin chi tiết"), BorderLayout.NORTH);
        detailPanel.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        leftVert.setBottomComponent(detailPanel);
        split.setLeftComponent(leftVert);

        // right (cart + actions + bill)
        JPanel right = new JPanel(new BorderLayout(6,6));

        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addPanel.add(new JLabel("Số lượng:"));
        addPanel.add(spQty);
        JButton btnAddCart = new JButton("Thêm vào giỏ");
        addPanel.add(btnAddCart);
        right.add(addPanel, BorderLayout.NORTH);

        JPanel mid = new JPanel(new BorderLayout());
        // thanh công cụ giỏ hàng: xóa dòng / xóa tất cả
        JPanel cartTools = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRemove = new JButton("Xóa dòng");
        JButton btnClear = new JButton("Xóa tất cả");
        cartTools.add(btnRemove); cartTools.add(btnClear);
        mid.add(cartTools, BorderLayout.NORTH);
        mid.add(new JScrollPane(cartTable), BorderLayout.CENTER);
JPanel opts = new JPanel(new FlowLayout(FlowLayout.LEFT));
        opts.add(new JLabel("Chiến lược giá:")); opts.add(cbStrategy);
        opts.add(new JLabel("Thanh toán:")); opts.add(cbPayment);
        JButton btnCheckout = new JButton("Thanh toán & Xuất hóa đơn");
        JButton btnSave = new JButton("Lưu hóa đơn...");
        opts.add(btnCheckout); opts.add(btnSave);
        mid.add(opts, BorderLayout.SOUTH);
        right.add(mid, BorderLayout.CENTER);

        txtBill.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        right.add(new JScrollPane(txtBill), BorderLayout.SOUTH);

        split.setRightComponent(right);

        add(split, BorderLayout.CENTER);

        // data & events
        reloadProducts();

        // cập nhật khu vực chi tiết khi chọn 1 dòng
        prodTable.getSelectionModel().addListSelectionListener(e -> {
            int row = prodTable.getSelectedRow();
            if (row >= 0) {
                String id = (String) prodModel.getValueAt(row, 0);
                productService.byId(id).ifPresent(p -> {
                    String text = p.getDescription();
                    if (text == null || text.isBlank()) {
                        text = "Chưa có mô tả chi tiết cho sản phẩm này.";
                    }
                    detailsArea.setText(text);
                    detailsArea.setCaretPosition(0);
                });
            }
        });
        btnApply.addActionListener(e -> reloadProducts());
        txtSearch.addActionListener(e -> reloadProducts());
        btnAddCart.addActionListener(e -> addToCart());
        btnCheckout.addActionListener(e -> checkout());
        
        // sự kiện xóa dòng / xóa tất cả
        btnRemove.addActionListener(e -> {
            int row = cartTable.getSelectedRow();
            if (row >= 0) {
                cartModel.removeRow(row);
            } else {
                JOptionPane.showMessageDialog(this, "Chọn 1 dòng trong giỏ để xóa");
            }
        });
        btnClear.addActionListener(e -> cartModel.setRowCount(0));
btnSave.addActionListener(e -> saveBill());
    }

    private void reloadProducts() {
        String q = txtSearch.getText().trim().toLowerCase(Locale.ROOT);
        long min = ((Number) spMin.getValue()).longValue();
        long max = ((Number) spMax.getValue()).longValue();
        String sort = (String) cbSort.getSelectedItem();

        List<Product> list = productService.all().stream()
                .filter(p -> (q.isEmpty() || p.getName().toLowerCase(Locale.ROOT).contains(q) ||
                        (p.getDescription() != null && p.getDescription().toLowerCase(Locale.ROOT).contains(q))))
                .filter(p -> p.getPrice() >= min && p.getPrice() <= max)
                .collect(Collectors.toList());

        Comparator<Product> cmp = switch (sort) {
            case "Giá tăng dần" -> Comparator.comparingDouble(Product::getPrice);
            case "Giá giảm dần" -> Comparator.comparingDouble(Product::getPrice).reversed();
            case "Tên A→Z" -> Comparator.comparing(Product::getName);
            default -> Comparator.comparing(Product::getId); // phổ biến (mặc định theo id)
        };
        list.sort(cmp);

        prodModel.setRowCount(0);
        for (Product p : list) {
            prodModel.addRow(new Object[]{p.getId(), p.getName(), p.getDescription(), (long)p.getPrice(), p.getStock()});
        }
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

    private void addToCart() {
        int row = prodTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Chọn 1 sản phẩm trong danh sách"); return; }
        String id = (String) prodModel.getValueAt(row, 0);
        String name = (String) prodModel.getValueAt(row, 1);
        long price = (long) prodModel.getValueAt(row, 3);
        int qty = ((Number) spQty.getValue()).intValue();
        long sub = price * qty;
        cartModel.addRow(new Object[]{id, name, qty, price, sub});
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

        cartModel.setRowCount(0);
        JOptionPane.showMessageDialog(this, "Đã thanh toán & xuất hóa đơn!");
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
