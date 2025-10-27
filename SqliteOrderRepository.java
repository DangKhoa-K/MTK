
package com.tdmu.phonestore.repository;

import com.tdmu.phonestore.db.Db;
import com.tdmu.phonestore.domain.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteOrderRepository extends OrderRepository {

    @Override
    public void add(Order o) {
        String insOrder = "INSERT INTO orders(id,created_at,total_before,discount_amount,discount_label,total_after,payment_method) VALUES(?,?,?,?,?,?,?)";
        String insItem  = "INSERT INTO order_items(order_id,product_id,quantity,unit_price) VALUES(?,?,?,?)";
        try (Connection c = Db.get()) {
            c.setAutoCommit(false);
            try (PreparedStatement psO = c.prepareStatement(insOrder);
                 PreparedStatement psI = c.prepareStatement(insItem)) {
                psO.setString(1, o.getId());
                psO.setString(2, o.getCreatedAt().toString());
                psO.setDouble(3, o.getTotalBeforeDiscount());
                psO.setDouble(4, o.getDiscountAmount());
                psO.setString(5, o.getDiscountLabel());
                psO.setDouble(6, o.getTotalAfterDiscount());
                psO.setString(7, o.getPaymentMethod());
                psO.executeUpdate();

                for (LineItem li : o.getItems()) {
                    psI.setString(1, o.getId());
                    psI.setString(2, li.getProduct().getId());
                    psI.setInt(3, li.getQuantity());
                    psI.setDouble(4, li.getProduct().getPrice());
                    psI.addBatch();
                }
                psI.executeBatch();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lưu đơn hàng: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Order> findById(String id) {
        String qOrder = "SELECT * FROM orders WHERE id=?";
        String qItems = "SELECT oi.product_id, oi.quantity, oi.unit_price, p.name, p.description, p.stock FROM order_items oi JOIN products p ON p.id=oi.product_id WHERE oi.order_id=?";
        try (Connection c = Db.get();
             PreparedStatement psO = c.prepareStatement(qOrder);
             PreparedStatement psI = c.prepareStatement(qItems)) {
            psO.setString(1, id);
            try (ResultSet rs = psO.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                Order o = new Order(rs.getString("id"));
                o.setTotalBeforeDiscount(rs.getDouble("total_before"));
                o.setDiscountAmount(rs.getDouble("discount_amount"));
                o.setDiscountLabel(rs.getString("discount_label"));
                o.setTotalAfterDiscount(rs.getDouble("total_after"));
                o.setPaymentMethod(rs.getString("payment_method"));

                psI.setString(1, id);
                try (ResultSet ri = psI.executeQuery()) {
                    while (ri.next()) {
                        Product p = new Product(
                                ri.getString("product_id"),
                                ri.getString("name"),
                                ri.getString("description"),
                                ri.getDouble("unit_price"),
                                ri.getInt("stock"),
                                null
                        );
                        o.addItem(new LineItem(p, ri.getInt("quantity")));
                    }
                }
                return Optional.of(o);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đọc đơn hàng: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Order> findAll() {
        String q = "SELECT id FROM orders ORDER BY created_at DESC";
        List<Order> list = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(q); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                findById(rs.getString("id")).ifPresent(list::add);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đọc danh sách đơn hàng: " + e.getMessage(), e);
        }
        return list;
    }
}
