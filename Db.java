package com.tdmu.phonestore.db;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;

public class Db {
    private static final String DATA_DIR = "data";
    private static final String DB_FILE = "phonestore.db";
    private static final String URL;

    static {
        try {
            Path dir = Paths.get(DATA_DIR);
            if (!Files.exists(dir)) Files.createDirectories(dir);
        } catch (Exception e) {
            throw new RuntimeException("Không thể tạo thư mục dữ liệu: " + e.getMessage(), e);
        }
        URL = "jdbc:sqlite:" + DATA_DIR + "/" + DB_FILE;
        initSchema();
    }

    public static Connection get() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    private static void initSchema() {
        try (Connection c = get(); Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS products(" +
                    "id TEXT PRIMARY KEY," +
                    "name TEXT NOT NULL," +
                    "description TEXT," +
                    "price REAL NOT NULL," +
                    "stock INTEGER NOT NULL" +
                    ");");
            st.execute("CREATE TABLE IF NOT EXISTS orders(" +
                    "id TEXT PRIMARY KEY," +
                    "created_at TEXT NOT NULL," +
                    "total_before REAL NOT NULL," +
                    "discount_amount REAL NOT NULL," +
                    "discount_label TEXT," +
                    "total_after REAL NOT NULL," +
                    "payment_method TEXT NOT NULL" +
                    ");");
            st.execute("CREATE TABLE IF NOT EXISTS order_items(" +
                    "order_id TEXT NOT NULL," +
                    "product_id TEXT NOT NULL," +
                    "quantity INTEGER NOT NULL," +
                    "unit_price REAL NOT NULL," +
                    "FOREIGN KEY(order_id) REFERENCES orders(id) ON DELETE CASCADE," +
                    "FOREIGN KEY(product_id) REFERENCES products(id)" +
                    ");");
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khởi tạo schema: " + e.getMessage(), e);
        }
    }
}
