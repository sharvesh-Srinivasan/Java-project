package com.canteen.ui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

public class OrderConfirmationPage extends JFrame {
    private final String orderId;
    private final String otp;
    private JRadioButton gpay;
    private JRadioButton cod;
    private JButton confirmBtn;
    private Consumer<Order> onConfirm;

    public OrderConfirmationPage(List<String> items, String userLabel) {
        setTitle("Order Confirmation");
        setSize(520, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8,8));

        // Generate order id and OTP
        orderId = "ORD" + System.currentTimeMillis()%100000 + (new Random().nextInt(900)+100);
        otp = String.format("%06d", new Random().nextInt(1_000_000));

    Color headerBg = new Color(0x1565C0);
    JLabel header = new JLabel("Order Summary", SwingConstants.LEFT);
    header.setFont(new Font("Segoe UI", Font.BOLD, 18));
    header.setOpaque(true);
    header.setBackground(headerBg);
    header.setForeground(Color.WHITE);
    header.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
    add(header, BorderLayout.NORTH);

        JTextArea details = new JTextArea();
        details.setEditable(false);
        details.setFont(new Font("Segoe UI", Font.PLAIN, 14));

    int total = 0;
    StringBuilder sb = new StringBuilder();
    sb.append("Order ID: ").append(orderId).append("\n");
        if (!userLabel.isEmpty()) sb.append(userLabel).append("\n");
        sb.append("\nItems:\n");
        for (String it : items) {
            sb.append(" - ").append(it).append("\n");
            String price = it.replaceAll("[^0-9]", "");
            if (!price.isEmpty()) total += Integer.parseInt(price);
        }
        sb.append("\nTotal: \u20b9").append(total).append("\n\n");
        sb.append("OTP for pickup will be shown after payment/confirmation.\n");
        details.setText(sb.toString());

        add(new JScrollPane(details), BorderLayout.CENTER);

        // Payment options
        JPanel payPanel = new JPanel(new GridBagLayout());
        payPanel.setBorder(BorderFactory.createTitledBorder("Payment & Pickup"));
        payPanel.setBackground(new Color(0xF5F7FA));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gpay = new JRadioButton("GPay (online)");
        cod = new JRadioButton("Cash on Delivery");
        ButtonGroup group = new ButtonGroup();
        group.add(gpay); group.add(cod);
        gpay.setSelected(true);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        payPanel.add(gpay, gbc);
        gbc.gridy = 1;
        payPanel.add(cod, gbc);

        confirmBtn = new JButton("Confirm Payment / Place Order");
        gbc.gridy = 2; gbc.gridwidth = 2;
        payPanel.add(confirmBtn, gbc);

        add(payPanel, BorderLayout.SOUTH);

        // After confirmation show OTP and instructions
        final int finalTotal = total;

        confirmBtn.addActionListener(e -> {
            if (gpay.isSelected()) {
                // simulate payment flow
                int choice = JOptionPane.showConfirmDialog(this, "Simulate GPay payment of \u20b9" + finalTotal + " now?", "GPay", JOptionPane.YES_NO_OPTION);
                if (choice != JOptionPane.YES_OPTION) return;
                JOptionPane.showMessageDialog(this, "Payment successful via GPay.");
            } else {
                JOptionPane.showMessageDialog(this, "Cash on Delivery selected. Please pay at pickup.");
            }

            // Show final OTP and order id prominently
            JPanel panel = new JPanel(new BorderLayout(8,8));
            panel.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
            panel.setBackground(new Color(0xFFFFFF));
            JTextArea finalArea = new JTextArea();
            finalArea.setEditable(false);
            finalArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            finalArea.setText("Order confirmed!\n\nOrder ID: " + orderId + "\nPickup OTP: " + otp + "\n\nShow this OTP to canteen staff to collect your order.\nPayment method: " + (gpay.isSelected() ? "GPay" : "Cash on Delivery"));
            panel.add(finalArea, BorderLayout.CENTER);

            JButton done = new JButton("Finish");
            done.setBackground(new Color(0x0288D1)); done.setForeground(Color.WHITE);
            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            bottom.setBackground(new Color(0xFFFFFF));
            bottom.add(done);
            panel.add(bottom, BorderLayout.SOUTH);

            JFrame popup = new JFrame("Order Ready");
            popup.setSize(460, 300);
            popup.setLocationRelativeTo(this);
            popup.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            popup.add(panel);
            popup.setVisible(true);

            done.addActionListener(ev -> popup.dispose());

            // build Order object and call callback if present
            java.util.List<String> itemsCopy = new java.util.ArrayList<>(items);
            int totalCalc = 0;
            for (String it : items) {
                String price = it.replaceAll("[^0-9]", "");
                if (!price.isEmpty()) totalCalc += Integer.parseInt(price);
            }
            String paymentMethod = gpay.isSelected() ? "GPay" : "Cash on Delivery";
            Order order = new Order(orderId, userLabel, itemsCopy, totalCalc, paymentMethod, otp, System.currentTimeMillis());
            if (onConfirm != null) onConfirm.accept(order);
        });
    }

    // overload with callback when an Order is confirmed
    public OrderConfirmationPage(List<String> items, String userLabel, Consumer<Order> onConfirm) {
        this(items, userLabel);
        this.onConfirm = onConfirm;
    }
}
