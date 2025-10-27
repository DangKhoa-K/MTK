
package com.tdmu.phonestore.report;

import com.tdmu.phonestore.domain.LineItem;
import com.tdmu.phonestore.domain.Order;

public class BillReport implements Report {
    private final Order order;
    public BillReport(Order order) { this.order = order; }

    @Override
    public String generate() {
        StringBuilder sb = new StringBuilder();
        sb.append("HÓA ĐƠN #").append(order.getId()).append("\n");
        sb.append("Ngày giờ: ").append(order.getCreatedAt()).append("\n");
        sb.append("--------------------------------------------------\n");
        sb.append(String.format("%-20s %5s %12s %12s\n", "Sản phẩm", "SL", "Đơn giá", "Thành tiền"));
        for (LineItem li : order.getItems()) {
            sb.append(String.format("%-20s %5d %12.0f %12.0f\n",
                    li.getProduct().getName(),
                    li.getQuantity(),
                    li.getProduct().getPrice(),
                    li.subTotal()));
        }
        sb.append("--------------------------------------------------\n");
        sb.append(String.format("%-20s %31.0f\n", "Tạm tính:", order.getTotalBeforeDiscount()));
        sb.append(String.format("%-20s %20s %10.0f\n", "Giảm giá:", "(" + order.getDiscountLabel() + ")", -order.getDiscountAmount()));
        sb.append(String.format("%-20s %31.0f\n", "Tổng sau giảm:", order.getTotalAfterDiscount()));
        sb.append("Phương thức: ").append(order.getPaymentMethod()).append("\n");
        return sb.toString();
    }
}
