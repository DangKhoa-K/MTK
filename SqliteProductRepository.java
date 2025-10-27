
package com.tdmu.phonestore.repository;

import com.tdmu.phonestore.db.Db;
import com.tdmu.phonestore.domain.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteProductRepository implements ProductRepository {

    @Override
    public void add(Product p) {
        String sql = "INSERT INTO products(id,name,description,price,stock) VALUES(?,?,?,?,?)";
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getDescription());
            ps.setDouble(4, p.getPrice());
            ps.setInt(5, p.getStock());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm sản phẩm: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Product p) {
        String sql = "UPDATE products SET name=?, description=?, price=?, stock=? WHERE id=?";
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setDouble(3, p.getPrice());
            ps.setInt(4, p.getStock());
            ps.setString(5, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi sửa sản phẩm: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String productId) {
        String sql = "DELETE FROM products WHERE id=?";
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xóa sản phẩm: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Product> findAll() {
        String sql = "SELECT id,name,description,price,stock FROM products ORDER BY id";
        List<Product> list = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tải danh sách sản phẩm: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Optional<Product> findById(String productId) {
        String sql = "SELECT id,name,description,price,stock FROM products WHERE id=?";
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm sản phẩm: " + e.getMessage(), e);
        }
    }

    private Product map(ResultSet rs) throws SQLException {
        return new Product(
                rs.getString("id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getDouble("price"),
                rs.getInt("stock"),
                null
        );
    }
}
