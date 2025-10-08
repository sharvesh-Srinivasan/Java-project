package com.canteen.ui;

import javax.swing.*;
import java.awt.*;
import java.util.*;

public class CartPage extends JFrame {
    public CartPage(ArrayList<String> cart) {
        setTitle("My Cart");
        setSize(460, 420);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8,8));

        Color headerBg = new Color(0x1565C0);
        JLabel title = new JLabel("Your Cart", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setOpaque(true);
        title.setBackground(headerBg);
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(new Color(0xF5F7FA));

        DefaultListModel<String> model = new DefaultListModel<>();
        int total = 0;
        for (String item : cart) {
            model.addElement(item);
            String price = item.replaceAll("[^0-9]", "");
            if (!price.isEmpty()) total += Integer.parseInt(price);
        }

        JList<String> list = new JList<>(model);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        center.add(new JScrollPane(list), BorderLayout.CENTER);

        JLabel totalLabel = new JLabel("Total: \u20b9" + total);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.setBackground(new Color(0xF5F7FA));
        JButton placeOrderBtn = new JButton("Place Order");
        placeOrderBtn.setBackground(new Color(0x388E3C)); placeOrderBtn.setForeground(Color.WHITE);
        south.add(totalLabel);
        south.add(placeOrderBtn);
        center.add(south, BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);

        placeOrderBtn.addActionListener(e -> { JOptionPane.showMessageDialog(this, "Order placed successfully!"); dispose(); });
    }
}
