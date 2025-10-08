package com.canteen.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class AdminDashboard extends JFrame {
    public AdminDashboard() {
        setTitle("Admin Dashboard");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));

        Color headerBg = new Color(0x1565C0);
        JLabel title = new JLabel("Admin Dashboard", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setOpaque(true);
        title.setBackground(headerBg);
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));

        // header panel with logout button
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(headerBg);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        headerPanel.add(title, BorderLayout.WEST);
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(0xE53935));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(6,12,6,12));
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setOpaque(false);
        right.add(logoutBtn);
        headerPanel.add(right, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // action: go back to LoginPage
        logoutBtn.addActionListener(e -> {
            new LoginPage().setVisible(true);
            dispose();
        });

        // Tabbed admin panels: Items | Orders | Revenue
        JTabbedPane tabs = new JTabbedPane();

        // --- Items management tab ---
        JPanel itemsPanel = new JPanel(new BorderLayout(8,8));
        itemsPanel.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        itemsPanel.setBackground(new Color(0xF5F7FA));

        String[] cols = new String[]{"ID", "Name", "Price", "Stock"};
        DefaultTableModel itemsModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return column != 0; }
        };
        JTable itemsTable = new JTable(itemsModel);
        itemsTable.setFillsViewportHeight(true);
        // load items
        List<Item> items = DataStore.loadItems();
        for (Item it : items) {
            itemsModel.addRow(new Object[]{it.getId(), it.getName(), it.getPrice(), it.getStock()});
        }

        itemsPanel.add(new JScrollPane(itemsTable), BorderLayout.CENTER);
        JPanel itemsBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveItemsBtn = new JButton("Save Changes");
        itemsBottom.add(saveItemsBtn);
        itemsPanel.add(itemsBottom, BorderLayout.SOUTH);

        saveItemsBtn.addActionListener(e -> {
            // read table and persist
            int rowCount = itemsModel.getRowCount();
            java.util.List<Item> updated = new java.util.ArrayList<>();
            for (int r = 0; r < rowCount; r++) {
                String id = String.valueOf(itemsModel.getValueAt(r,0));
                String name = String.valueOf(itemsModel.getValueAt(r,1));
                int price = Integer.parseInt(String.valueOf(itemsModel.getValueAt(r,2)));
                int stock = Integer.parseInt(String.valueOf(itemsModel.getValueAt(r,3)));
                updated.add(new Item(id, name, price, stock));
            }
            DataStore.saveItems(updated);
            JOptionPane.showMessageDialog(this, "Items saved.");
        });

        // --- Orders tab ---
        JPanel ordersPanel = new JPanel(new BorderLayout(8,8));
        ordersPanel.setBackground(new Color(0xF5F7FA));
        String[] orderCols = new String[]{"Order ID", "User", "Items", "Total", "Payment", "OTP", "Timestamp"};
        DefaultTableModel ordersModel = new DefaultTableModel(orderCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable ordersTable = new JTable(ordersModel);
        ordersTable.setFillsViewportHeight(true);
        // load orders
        List<Order> orders = DataStore.loadOrders();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (Order o : orders) {
            String itemsStr = String.join(", ", o.items);
            ordersModel.addRow(new Object[]{o.orderId, o.userLabel, itemsStr, o.total, o.paymentMethod, o.otp, sdf.format(new Date(o.timestamp))});
        }
        ordersPanel.add(new JScrollPane(ordersTable), BorderLayout.CENTER);

        // --- Revenue summary tab ---
        JPanel revenuePanel = new JPanel(new BorderLayout(8,8));
        revenuePanel.setBackground(new Color(0xF5F7FA));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(new Color(0xF5F7FA));
        top.add(new JLabel("Select date (yyyy-MM-dd): "));
        JTextField dateField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new Date()), 12);
        top.add(dateField);
        JButton calcBtn = new JButton("Calculate Revenue");
        top.add(calcBtn);
        revenuePanel.add(top, BorderLayout.NORTH);

        JTextArea revArea = new JTextArea();
        revArea.setEditable(false);
        revArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        revenuePanel.add(new JScrollPane(revArea), BorderLayout.CENTER);

        calcBtn.addActionListener(ev -> {
            String d = dateField.getText().trim();
            try {
                // compute sum of orders whose timestamp date matches
                SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
                List<Order> all = DataStore.loadOrders();
                int total = 0;
                List<Order> filtered = all.stream().filter(o -> df.format(new Date(o.timestamp)).equals(d)).collect(Collectors.toList());
                for (Order o : filtered) total += o.total;
                revArea.setText("Revenue for " + d + ": \u20b9" + total + "\n\nOrders:\n");
                for (Order o : filtered) {
                    revArea.append(o.orderId + " - " + o.userLabel + " - \u20b9" + o.total + "\n");
                }
                if (filtered.isEmpty()) revArea.append("(no orders for this date)");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid date or error: " + ex.getMessage());
            }
        });

        tabs.addTab("Items", itemsPanel);
        tabs.addTab("Orders", ordersPanel);
        tabs.addTab("Revenue", revenuePanel);

        add(tabs, BorderLayout.CENTER);
    }
}
