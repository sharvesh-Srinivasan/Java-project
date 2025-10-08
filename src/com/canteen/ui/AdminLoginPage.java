package com.canteen.ui;

import javax.swing.*;
import java.awt.*;

public class AdminLoginPage extends JFrame {
    JTextField usernameField;
    JPasswordField passwordField;

    public AdminLoginPage() {
        setTitle("Admin Login");
        setSize(460, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        Color headerBg = new Color(0x1565C0);
        Color pageBg = new Color(0xF5F7FA);
        Font headerFont = new Font("Segoe UI", Font.BOLD, 18);

        JLabel header = new JLabel("Admin Login", SwingConstants.LEFT);
        header.setOpaque(true);
        header.setBackground(headerBg);
        header.setForeground(Color.WHITE);
        header.setFont(headerFont);
        header.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(pageBg);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Username:"), gbc);
        usernameField = new JTextField();
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("Password:"), gbc);
        passwordField = new JPasswordField();
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(passwordField, gbc);

        JButton back = new JButton("Back");
        back.setBackground(new Color(0xECEFF1));
        back.setForeground(new Color(0x37474F));
        JButton login = new JButton("Login");
        login.setBackground(new Color(0x37474F));
        login.setForeground(Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.5; gbc.gridwidth = 1;
        form.add(back, gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.5;
        form.add(login, gbc);

        add(form, BorderLayout.CENTER);

        login.addActionListener(e -> { new AdminDashboard().setVisible(true); dispose(); });
        back.addActionListener(e -> { new LoginPage().setVisible(true); dispose(); });
    }
}
