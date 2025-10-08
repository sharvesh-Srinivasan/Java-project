package com.canteen.ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MenuPage extends JFrame {
    // cart stores itemId -> quantity
    Map<String, Integer> cart = new HashMap<>();
    String userLabel = "";
    String previous = "login"; // identifies which page to go back to
    private DefaultListModel<String> cartModelField;
    private JLabel totalLabelField;
    private List<Item> itemsList;
    private java.util.Map<String, JLabel> itemLabelMap = new java.util.HashMap<>();
    private java.util.Map<String, JButton> addButtonMap = new java.util.HashMap<>();

    private void refreshCartUI() {
        if (cartModelField == null || totalLabelField == null || itemsList == null) return;
        cartModelField.clear();
        int total = 0;
        for (Item it : itemsList) {
            int q = cart.getOrDefault(it.getId(), 0);
            if (q > 0) {
                String line = it.getName() + " - \u20b9" + it.getPrice() + " x " + q;
                cartModelField.addElement(line);
                total += it.getPrice() * q;
            }
            // update item label to show remaining stock
            JLabel lbl = itemLabelMap.get(it.getId());
            if (lbl != null) {
                int remaining = Math.max(0, it.getStock() - cart.getOrDefault(it.getId(), 0));
                lbl.setText(it.getName() + " - \u20b9" + it.getPrice() + " (Left: " + remaining + ")");
            }
            // enable/disable add button based on remaining
            JButton addBtn = addButtonMap.get(it.getId());
            if (addBtn != null) {
                int remaining = Math.max(0, it.getStock() - cart.getOrDefault(it.getId(), 0));
                addBtn.setEnabled(remaining > 0);
            }
        }
        totalLabelField.setText("Total: \u20b9" + total);
    }

    public MenuPage() { this("", "login"); }

    public MenuPage(String userLabel) { this(userLabel, "login"); }

    public MenuPage(String userLabel, String previous) {
        this.userLabel = userLabel;
        this.previous = previous;
    setTitle("Canteen Menu");
    setSize(860, 560);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLocationRelativeTo(null);
    setLayout(new BorderLayout(10,10));

    Color headerBg = new Color(0x1565C0);
    Color pageBg = new Color(0xF5F7FA);
    Font headerFont = new Font("Segoe UI", Font.BOLD, 20);

    JLabel header = new JLabel((userLabel.isEmpty() ? "Available Items" : userLabel + " - Menu"), SwingConstants.LEFT);
    header.setFont(headerFont);
    header.setOpaque(true);
    header.setBackground(headerBg);
    header.setForeground(Color.WHITE);
    header.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
    add(header, BorderLayout.NORTH);

        // Load items from DataStore
        itemsList = DataStore.loadItems();

        // Split: left = items, right = cart
        JSplitPane split = new JSplitPane();
        split.setResizeWeight(0.6);

        JPanel itemsPanel = new JPanel(new BorderLayout(6,6));
        itemsPanel.setBackground(pageBg);
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(pageBg);
        for (Item item : itemsList) {
            JPanel row = new JPanel(new BorderLayout(8,8));
            row.setBackground(Color.WHITE);
            row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,1,0,new Color(0xE0E0E0)),
                BorderFactory.createEmptyBorder(6,8,6,8)));
            JLabel name = new JLabel(item.toString());
            itemLabelMap.put(item.getId(), name);
            name.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            JButton addBtn = new JButton("Add");
            addButtonMap.put(item.getId(), addBtn);
            addBtn.setBackground(new Color(0x0288D1));
            addBtn.setForeground(Color.WHITE);
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            right.setOpaque(false);
            right.add(addBtn);
            row.add(name, BorderLayout.CENTER);
            row.add(right, BorderLayout.EAST);
            listPanel.add(row);
            addBtn.addActionListener(e -> {
                // check stock
                int currentQty = cart.getOrDefault(item.getId(), 0);
                if (currentQty < item.getStock()) {
                    cart.put(item.getId(), currentQty + 1);
                } else {
                    JOptionPane.showMessageDialog(this, item.getName() + " is out of stock.");
                }
                refreshCartUI();
            });
        }

        itemsPanel.add(new JScrollPane(listPanel), BorderLayout.CENTER);

        // Right side: cart UI
    JPanel cartPanel = new JPanel(new BorderLayout(6,6));
    cartPanel.setBorder(BorderFactory.createTitledBorder("Your Cart"));
    cartPanel.setBackground(pageBg);

    cartModelField = new DefaultListModel<>();
    JList<String> cartList = new JList<>(cartModelField);
    cartList.setVisibleRowCount(10);
    cartList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    cartPanel.add(new JScrollPane(cartList), BorderLayout.CENTER);

    JPanel cartControls = new JPanel();
    cartControls.setLayout(new BoxLayout(cartControls, BoxLayout.Y_AXIS));
    cartControls.setBackground(pageBg);
    totalLabelField = new JLabel("Total: \u20b90");
    totalLabelField.setFont(new Font("Segoe UI", Font.BOLD, 14));
    JButton removeBtn = new JButton("Remove");
    removeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
    JButton placeBtn = new JButton("Place Order");
    placeBtn.setBackground(new Color(0x388E3C)); placeBtn.setForeground(Color.WHITE);
    placeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
    JButton backBtn = new JButton("Back");
    backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
    cartControls.add(Box.createVerticalStrut(8));
    cartControls.add(totalLabelField);
    cartControls.add(Box.createVerticalStrut(8));
    cartControls.add(removeBtn);
    cartControls.add(Box.createVerticalStrut(6));
    cartControls.add(placeBtn);
    cartControls.add(Box.createVerticalStrut(6));
    cartControls.add(backBtn);
    cartControls.add(Box.createVerticalGlue());
    cartPanel.add(cartControls, BorderLayout.SOUTH);

    // Wire actions: keep the cartModel in sync with cart map using refreshCartUI

        // initial update of labels/buttons according to stock
        refreshCartUI();

        removeBtn.addActionListener(e -> {
            int idx = cartList.getSelectedIndex();
                if (idx >= 0) {
                // remove by selected index mapping to model
                String selected = cartModelField.getElementAt(idx);
                // parse id from display; we'll search itemsList for matching display
                // display format is "name - ₹price (Left: stock) x qty"
                String idToRemove = null;
                for (Item it : itemsList) {
                    if (selected.startsWith(it.getName())) { idToRemove = it.getId(); break; }
                }
                if (idToRemove != null) {
                    int q = cart.getOrDefault(idToRemove,0);
                    if (q <= 1) cart.remove(idToRemove); else cart.put(idToRemove, q-1);
                }
                refreshCartUI();
            }
        });

        placeBtn.addActionListener(e -> {
            if (cart.isEmpty()) { JOptionPane.showMessageDialog(this, "Cart is empty."); return; }
            // open order confirmation page which handles payment and OTP
            // build items snapshot as list of item name strings repeated by qty
            java.util.List<String> itemsSnapshot = new java.util.ArrayList<>();
            for (Item it : itemsList) {
                int q = cart.getOrDefault(it.getId(), 0);
                for (int i=0;i<q;i++) { itemsSnapshot.add(it.getName() + " - \u20b9" + it.getPrice()); }
            }
            // pass a callback to persist order when confirmed
            new OrderConfirmationPage(itemsSnapshot, userLabel, (order) -> {
                // decrement stock
                for (Item it : itemsList) {
                    int q = cart.getOrDefault(it.getId(), 0);
                    if (q>0) {
                        it.setStock(Math.max(0, it.getStock()-q));
                    }
                }
                DataStore.saveItems(itemsList);
                // save order
                java.util.List<Order> orders = DataStore.loadOrders();
                orders.add(order);
                DataStore.saveOrders(orders);
                cart.clear();
                refreshCartUI();
            }).setVisible(true);
        });

        backBtn.addActionListener(e -> {
            // navigate back based on 'previous'
            switch (previous) {
                case "login": new LoginPage().setVisible(true); break;
                case "studentLogin": new StudentLoginPage().setVisible(true); break;
                case "adminDashboard": new AdminDashboard().setVisible(true); break;
                default: new LoginPage().setVisible(true); break;
            }
            dispose();
        });

        split.setLeftComponent(itemsPanel);
        split.setRightComponent(cartPanel);
        add(split, BorderLayout.CENTER);

        // Refresh initially (empty)
        refreshCartUI();
    }
}
