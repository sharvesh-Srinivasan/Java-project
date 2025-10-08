package com.canteen.ui;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class LoginPage extends JFrame {
    public LoginPage() {
        setTitle("Canteen - Welcome");
        setSize(520, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Color headerBg = new Color(0x1565C0);
        Color pageBg = new Color(0xF5F7FA);
        Font headerFont = new Font("Segoe UI", Font.BOLD, 24);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(headerBg);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel title = new JLabel("Canteen Portal", SwingConstants.LEFT);
        title.setForeground(Color.WHITE);
        title.setFont(headerFont);
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Center Panel
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(pageBg);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Image (use the uploaded MIT gate image)
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        try {
            File imgFile = new File("assets/mit_gate.png"); // <--- updated image path
            if (imgFile.exists()) {
                ImageIcon icon = new ImageIcon(imgFile.getAbsolutePath());
                Image img = icon.getImage().getScaledInstance(420, 140, Image.SCALE_SMOOTH);
                JLabel imgLabel = new JLabel(new ImageIcon(img));
                imgLabel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
                center.add(imgLabel, gbc);
            } else {
                JLabel placeholder = new JLabel("Image not found", SwingConstants.CENTER);
                placeholder.setForeground(Color.GRAY);
                center.add(placeholder, gbc);
            }
        } catch (Exception ex) {
            JLabel placeholder = new JLabel("Error loading image", SwingConstants.CENTER);
            placeholder.setForeground(Color.RED);
            center.add(placeholder, gbc);
        }

        // Buttons
        JButton studentBtn = makePrimaryButton("Student");
        JButton adminBtn = makeSecondaryButton("Admin");

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        center.add(studentBtn, gbc);
        gbc.gridx = 1;
        center.add(adminBtn, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        JButton registerBtn = makeGhostButton("Register");
        center.add(registerBtn, gbc);

        add(center, BorderLayout.CENTER);

        // Actions
        studentBtn.addActionListener(e -> {
            new StudentLoginPage().setVisible(true);
            dispose();
        });
        adminBtn.addActionListener(e -> {
            new AdminLoginPage().setVisible(true);
            dispose();
        });
        registerBtn.addActionListener(e -> {
            new RegisterPage().setVisible(true);
            dispose();
        });
    }

    // Helper button styles
    private JButton makePrimaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(0x0288D1));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        return b;
    }

    private JButton makeSecondaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(0x37474F));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        return b;
    }

    private JButton makeGhostButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(0xE0E0E0));
        b.setForeground(new Color(0x37474F));
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setFocusPainted(false);
        return b;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginPage().setVisible(true));
    }
}
