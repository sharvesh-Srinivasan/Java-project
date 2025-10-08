package com.canteen.ui;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DataStore {
    private static final String ITEMS_FILE = "data_items.ser";
    private static final String ORDERS_FILE = "data_orders.ser";
    private static final String USERS_FILE = "data_users.ser";

    private static boolean useJdbc() {
        try {
            String env = System.getenv("USE_JDBC");
            if (env != null && (env.equalsIgnoreCase("1") || env.equalsIgnoreCase("true"))) return true;
            String prop = System.getProperty("useJdbc");
            if (prop != null && (prop.equalsIgnoreCase("1") || prop.equalsIgnoreCase("true"))) return true;
        } catch (Exception ignored) {}
        return false;
    }

    public static List<Item> loadItems() {
        if (useJdbc()) {
            List<Item> items = JdbcDataStore.loadItems();
            if (items == null || items.isEmpty()) {
                // populate defaults into JDBC DB
                List<Item> defaults = defaultItems();
                JdbcDataStore.saveItems(defaults);
                return defaults;
            }
            return items;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ITEMS_FILE))) {
            return (List<Item>) ois.readObject();
        } catch (Exception e) {
            // return default items if file not present
            List<Item> defaults = defaultItems();
            saveItems(defaults);
            return defaults;
        }
    }

    public static void saveItems(List<Item> items) {
        if (useJdbc()) {
            JdbcDataStore.saveItems(items);
            return;
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ITEMS_FILE))) {
            oos.writeObject(items);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<Order> loadOrders() {
        if (useJdbc()) return JdbcDataStore.loadOrders();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ORDERS_FILE))) {
            return (List<Order>) ois.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static void saveOrders(List<Order> orders) {
        if (useJdbc()) { JdbcDataStore.saveOrders(orders); return; }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ORDERS_FILE))) {
            oos.writeObject(orders);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- User helpers ---
    public static boolean userExists(String roll) {
        if (useJdbc()) return JdbcDataStore.userExists(roll);
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USERS_FILE))) {
            java.util.List<User> users = (java.util.List<User>) ois.readObject();
            for (User u : users) if (u.roll.equals(roll)) return true;
        } catch (Exception e) {
            // no users
        }
        return false;
    }

    public static boolean authenticateUser(String roll, String password) {
        if (useJdbc()) return JdbcDataStore.authenticateUser(roll, password);
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USERS_FILE))) {
            java.util.List<User> users = (java.util.List<User>) ois.readObject();
            for (User u : users) if (u.roll.equals(roll) && u.password.equals(password)) return true;
        } catch (Exception e) {
            // no users
        }
        return false;
    }

    public static void saveUser(User u) {
        if (useJdbc()) { JdbcDataStore.saveUser(u); return; }
        java.util.List<User> users = new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USERS_FILE))) {
            users = (java.util.List<User>) ois.readObject();
        } catch (Exception ignored) {}
        // replace or add
        boolean found = false;
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).roll.equals(u.roll)) { users.set(i, u); found = true; break; }
        }
        if (!found) users.add(u);
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USERS_FILE))) {
            oos.writeObject(users);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private static List<Item> defaultItems() {
        List<Item> defaults = new ArrayList<>();
        defaults.add(new Item("i1","Samosa",20,50));
        defaults.add(new Item("i2","Vada Pav",20,40));
        defaults.add(new Item("i3","Tea",10,100));
        defaults.add(new Item("i4","Coffee",25,80));
        defaults.add(new Item("i5","Sandwich",40,30));
        defaults.add(new Item("i6","Pasta",60,25));
        defaults.add(new Item("i7","Pizza Slice",80,20));
        defaults.add(new Item("i8","Burger",50,35));
        defaults.add(new Item("i9","Fries",30,45));
        defaults.add(new Item("i10","Noodles",40,30));
        defaults.add(new Item("i11","Juice",25,60));
        defaults.add(new Item("i12","Milkshake",60,20));
        defaults.add(new Item("i13","Paratha",35,40));
        defaults.add(new Item("i14","Idli",40,50));
        return defaults;
    }
}
