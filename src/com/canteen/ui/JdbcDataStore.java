package com.canteen.ui;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple JDBC-backed DataStore using SQLite. Requires an SQLite JDBC driver on the classpath
 * (for example the org.xerial:sqlite-jdbc jar). The DB file used is data.db in the working directory.
 */
public class JdbcDataStore {
    private static final String SQLITE_URL = "jdbc:sqlite:data.db";

    private static boolean isMySQL() {
        String mysqlUrl = System.getenv("MYSQL_URL");
        return mysqlUrl != null && !mysqlUrl.isEmpty();
    }

    private static Connection getConn() throws SQLException {
        if (isMySQL()) {
            String url = System.getenv("MYSQL_URL");
            String user = System.getenv("MYSQL_USER");
            String pass = System.getenv("MYSQL_PASS");
            if (user == null) user = System.getProperty("mysql.user");
            if (pass == null) pass = System.getProperty("mysql.pass");
            return DriverManager.getConnection(url, user, pass);
        } else {
            return DriverManager.getConnection(SQLITE_URL);
        }
    }

    private static void ensureSchema() throws SQLException {
            try (Connection c = getConn(); Statement s = c.createStatement()) {
            if (isMySQL()) {
                s.execute("CREATE TABLE IF NOT EXISTS items (id VARCHAR(128) PRIMARY KEY, name VARCHAR(255), price INT, stock INT)");
                s.execute("CREATE TABLE IF NOT EXISTS orders (orderId VARCHAR(128) PRIMARY KEY, userLabel VARCHAR(255), items TEXT, total INT, paymentMethod VARCHAR(64), otp VARCHAR(64), timestamp BIGINT)");
                s.execute("CREATE TABLE IF NOT EXISTS users (roll VARCHAR(128) PRIMARY KEY, name VARCHAR(255), email VARCHAR(255), password VARCHAR(255))");
            } else {
                s.execute("CREATE TABLE IF NOT EXISTS items (id TEXT PRIMARY KEY, name TEXT, price INTEGER, stock INTEGER)");
                s.execute("CREATE TABLE IF NOT EXISTS orders (orderId TEXT PRIMARY KEY, userLabel TEXT, items TEXT, total INTEGER, paymentMethod TEXT, otp TEXT, timestamp INTEGER)");
                s.execute("CREATE TABLE IF NOT EXISTS users (roll TEXT PRIMARY KEY, name TEXT, email TEXT, password TEXT)");
            }
        }
    }

    // user methods
    public static boolean userExists(String roll) {
        try (Connection c = getConn(); PreparedStatement ps = c.prepareStatement("SELECT 1 FROM users WHERE roll = ?")) {
            ps.setString(1, roll);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (Exception ex) { ex.printStackTrace(); return false; }
    }

    public static boolean authenticateUser(String roll, String password) {
        try (Connection c = getConn(); PreparedStatement ps = c.prepareStatement("SELECT password FROM users WHERE roll = ?")) {
            ps.setString(1, roll);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String pw = rs.getString(1);
                    return pw != null && pw.equals(password);
                }
            }
        } catch (Exception ex) { ex.printStackTrace(); }
        return false;
    }

    public static void saveUser(User u) {
        try {
            ensureSchema();
            try (Connection c = getConn()) {
                if (isMySQL()) {
                    try (PreparedStatement ps = c.prepareStatement("INSERT INTO users(roll,name,email,password) VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE name=VALUES(name), email=VALUES(email), password=VALUES(password)")) {
                        ps.setString(1, u.roll); ps.setString(2, u.name); ps.setString(3, u.email); ps.setString(4, u.password); ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = c.prepareStatement("INSERT OR REPLACE INTO users(roll,name,email,password) VALUES(?,?,?,?)")) {
                        ps.setString(1, u.roll); ps.setString(2, u.name); ps.setString(3, u.email); ps.setString(4, u.password); ps.executeUpdate();
                    }
                }
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    public static List<Item> loadItems() {
        try {
            ensureSchema();
            List<Item> list = new ArrayList<>();
            try (Connection c = getConn(); PreparedStatement ps = c.prepareStatement("SELECT id,name,price,stock FROM items")) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(new Item(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getInt(4)));
                    }
                }
            }
            return list;
        } catch (Exception ex) {
            ex.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static void saveItems(List<Item> items) {
        try {
            ensureSchema();
            try (Connection c = getConn()) {
                c.setAutoCommit(false);
                try (Statement st = c.createStatement()) {
                    st.execute("DELETE FROM items");
                }
                if (isMySQL()) {
                    try (PreparedStatement ps = c.prepareStatement("INSERT INTO items(id,name,price,stock) VALUES (?,?,?,?) ON DUPLICATE KEY UPDATE name=VALUES(name), price=VALUES(price), stock=VALUES(stock)")) {
                        for (Item it : items) {
                            ps.setString(1, it.getId()); ps.setString(2, it.getName()); ps.setInt(3, it.getPrice()); ps.setInt(4, it.getStock()); ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                } else {
                    try (PreparedStatement ps = c.prepareStatement("INSERT INTO items(id,name,price,stock) VALUES (?,?,?,?)")) {
                        for (Item it : items) {
                            ps.setString(1, it.getId()); ps.setString(2, it.getName()); ps.setInt(3, it.getPrice()); ps.setInt(4, it.getStock()); ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }
                c.commit();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static List<Order> loadOrders() {
        try {
            ensureSchema();
            List<Order> list = new ArrayList<>();
            try (Connection c = getConn(); PreparedStatement ps = c.prepareStatement("SELECT orderId,userLabel,items,total,paymentMethod,otp,timestamp FROM orders ORDER BY timestamp")) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String orderId = rs.getString(1);
                        String userLabel = rs.getString(2);
                        String itemsStr = rs.getString(3);
                        List<String> items = new ArrayList<>();
                        if (itemsStr != null && !itemsStr.isEmpty()) {
                            for (String part : itemsStr.split("\\|\\|\\|")) items.add(part);
                        }
                        int total = rs.getInt(4);
                        String payment = rs.getString(5);
                        String otp = rs.getString(6);
                        long ts = rs.getLong(7);
                        list.add(new Order(orderId, userLabel, items, total, payment, otp, ts));
                    }
                }
            }
            return list;
        } catch (Exception ex) {
            ex.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static void saveOrders(List<Order> orders) {
        try {
            ensureSchema();
            try (Connection c = getConn()) {
                c.setAutoCommit(false);
                try (Statement st = c.createStatement()) {
                    st.execute("DELETE FROM orders");
                }
                if (isMySQL()) {
                    try (PreparedStatement ps = c.prepareStatement("INSERT INTO orders(orderId,userLabel,items,total,paymentMethod,otp,timestamp) VALUES (?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE userLabel=VALUES(userLabel), items=VALUES(items), total=VALUES(total), paymentMethod=VALUES(paymentMethod), otp=VALUES(otp), timestamp=VALUES(timestamp)")) {
                        for (Order o : orders) {
                            ps.setString(1, o.orderId);
                            ps.setString(2, o.userLabel);
                            ps.setString(3, String.join("|||", o.items));
                            ps.setInt(4, o.total);
                            ps.setString(5, o.paymentMethod);
                            ps.setString(6, o.otp);
                            ps.setLong(7, o.timestamp);
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                } else {
                    try (PreparedStatement ps = c.prepareStatement("INSERT INTO orders(orderId,userLabel,items,total,paymentMethod,otp,timestamp) VALUES (?,?,?,?,?,?,?)")) {
                        for (Order o : orders) {
                            ps.setString(1, o.orderId);
                            ps.setString(2, o.userLabel);
                            ps.setString(3, String.join("|||", o.items));
                            ps.setInt(4, o.total);
                            ps.setString(5, o.paymentMethod);
                            ps.setString(6, o.otp);
                            ps.setLong(7, o.timestamp);
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }
                c.commit();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
